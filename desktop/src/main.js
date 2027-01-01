const { app, BrowserWindow, ipcMain, session, shell, Tray, Menu, Notification, nativeImage } = require('electron');
const path = require('path');
const fs = require('fs');

const DEFAULT_SLOTS = 10;
const MAX_SLOTS = 99;
const HOME_URL = 'https://muse.ai';

let mainWindow = null;
let tray = null;
const slotWindows = new Map(); // slot -> BrowserWindow

// Nama aplikasi kini Museku; folder data dipatok ke SlotMuse. Versi lama
// ternyata menyimpan data di folder slotmuse-desktop, jadi bila folder
// baru masih kosong, salin data lama ke sini sekali jalan supaya nama
// slot dan login tidak hilang saat update.
const userDataDir = path.join(app.getPath('appData'), 'SlotMuse');
try {
  const lama = path.join(app.getPath('appData'), 'slotmuse-desktop');
  if (!fs.existsSync(path.join(userDataDir, 'slots.json'))
      && fs.existsSync(path.join(lama, 'slots.json'))) {
    fs.cpSync(lama, userDataDir, { recursive: true });
  }
} catch (_) { /* abaikan; aplikasi tetap jalan dengan data apa adanya */ }
app.setPath('userData', userDataDir);

// ---------- penyimpanan sederhana (nama slot, terakhir dibuka, tray) ----------
const storeFile = () => path.join(app.getPath('userData'), 'slots.json');
let store = { names: {}, lastOpened: {}, tray: false, slotCount: DEFAULT_SLOTS };

function loadStore() {
  try {
    store = { ...store, ...JSON.parse(fs.readFileSync(storeFile(), 'utf8')) };
  } catch (_) { /* berkas belum ada */ }
}
function saveStore() {
  try { fs.writeFileSync(storeFile(), JSON.stringify(store, null, 2)); } catch (_) {}
}
const slotName = (slot) => store.names[slot] || `Akun ${slot}`;
const slotCount = () => Math.max(DEFAULT_SLOTS,
  Math.min(MAX_SLOTS, store.slotCount || DEFAULT_SLOTS));
const partition = (slot) => `persist:slot${slot}`;

function state() {
  return {
    tray: !!store.tray,
    slotCount: slotCount(),
    maxSlots: MAX_SLOTS,
    slots: Array.from({ length: slotCount() }, (_, i) => {
      const slot = i + 1;
      return {
        slot,
        name: slotName(slot),
        lastOpened: store.lastOpened[slot] || 0,
        open: slotWindows.has(slot),
      };
    }),
  };
}
function pushState() {
  if (mainWindow && !mainWindow.isDestroyed()) {
    mainWindow.webContents.send('state', state());
  }
}

// ---------- jendela utama ----------
function createMainWindow() {
  mainWindow = new BrowserWindow({
    width: 560,
    height: 900,
    minWidth: 440,
    minHeight: 600,
    title: 'Museku',
    icon: path.join(__dirname, '..', 'assets', 'icon.png'),
    autoHideMenuBar: true,
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false,
    },
  });
  mainWindow.loadFile(path.join(__dirname, 'index.html'));
  mainWindow.on('close', (e) => {
    if (store.tray && !app.isQuitting) {
      e.preventDefault();
      mainWindow.hide();
    }
  });
  mainWindow.on('closed', () => { mainWindow = null; });
}

function setupTray() {
  if (tray) return;
  const icon = nativeImage.createFromPath(
    path.join(__dirname, '..', 'assets', 'icon.png')).resize({ width: 24, height: 24 });
  tray = new Tray(icon);
  tray.setToolTip('Museku');
  tray.setContextMenu(Menu.buildFromTemplate([
    { label: 'Buka Museku', click: showMain },
    { type: 'separator' },
    { label: 'Keluar', click: () => { app.isQuitting = true; app.quit(); } },
  ]));
  tray.on('click', showMain);
}
function showMain() {
  if (!mainWindow) createMainWindow();
  mainWindow.show();
  mainWindow.focus();
}

// ---------- jendela slot ----------
function configureSession(slot) {
  const ses = session.fromPartition(partition(slot));
  ses.setPermissionRequestHandler((_wc, permission, callback) => {
    callback(['media', 'geolocation', 'notifications', 'clipboard-read'].includes(permission));
  });
  ses.removeAllListeners('will-download');
  ses.on('will-download', (_e, item) => {
    const dir = app.getPath('downloads');
    let name = item.getFilename() || 'unduhan';
    let dest = path.join(dir, name);
    let n = 1;
    while (fs.existsSync(dest)) {
      const ext = path.extname(name);
      dest = path.join(dir, `${path.basename(name, ext)} (${n++})${ext}`);
    }
    item.setSavePath(dest);
    item.once('done', (_ev, st) => {
      if (st === 'completed' && Notification.isSupported()) {
        new Notification({ title: 'Unduhan selesai', body: path.basename(dest) }).show();
      }
    });
  });
  return ses;
}

function openSlot(slot) {
  const existing = slotWindows.get(slot);
  if (existing && !existing.isDestroyed()) {
    existing.show();
    existing.focus();
    return;
  }
  configureSession(slot);
  const win = new BrowserWindow({
    width: 1180,
    height: 820,
    title: `${slotName(slot)} — Museku`,
    icon: path.join(__dirname, '..', 'assets', 'icon.png'),
    autoHideMenuBar: true,
    webPreferences: {
      partition: partition(slot),
      contextIsolation: true,
      nodeIntegration: false,
    },
  });
  slotWindows.set(slot, win);
  // Judul jendela harus tetap nama slot, jangan tertimpa judul halaman
  // muse.ai, supaya tiap slot mudah dibedakan di taskbar / Alt-Tab.
  const keepTitle = (w) => {
    w.on('page-title-updated', (e) => {
      e.preventDefault();
      if (!w.isDestroyed()) w.setTitle(`${slotName(slot)} — Museku`);
    });
  };
  keepTitle(win);
  win.webContents.on('did-create-window', keepTitle);
  store.lastOpened[slot] = Date.now();
  saveStore();
  pushState();

  win.webContents.setWindowOpenHandler(({ url }) => {
    if (/^https?:/i.test(url)) {
      return {
        action: 'allow',
        overrideBrowserWindowOptions: {
          width: 1000, height: 760, autoHideMenuBar: true,
          webPreferences: { partition: partition(slot), contextIsolation: true },
        },
      };
    }
    shell.openExternal(url);
    return { action: 'deny' };
  });
  win.webContents.on('will-navigate', (e, url) => {
    if (!/^https?:/i.test(url)) {
      e.preventDefault();
      shell.openExternal(url);
    }
  });
  win.on('closed', () => {
    slotWindows.delete(slot);
    pushState();
  });
  win.loadURL(HOME_URL);
}

// ---------- IPC ----------
ipcMain.handle('get-state', () => state());
ipcMain.handle('open-slot', (_e, slot) => { openSlot(slot); return state(); });
ipcMain.handle('rename-slot', (_e, slot, name) => {
  const clean = String(name || '').trim();
  if (clean) {
    store.names[slot] = clean;
    saveStore();
    const win = slotWindows.get(slot);
    if (win && !win.isDestroyed()) win.setTitle(`${clean} — Museku`);
  }
  return state();
});
ipcMain.handle('reset-slot', async (_e, slot) => {
  const win = slotWindows.get(slot);
  if (win && !win.isDestroyed()) win.close();
  const ses = session.fromPartition(partition(slot));
  await ses.clearStorageData();
  await ses.clearCache();
  delete store.lastOpened[slot];
  saveStore();
  return state();
});
ipcMain.handle('add-slot', () => {
  if (slotCount() < MAX_SLOTS) {
    store.slotCount = slotCount() + 1;
    saveStore();
  }
  return state();
});
ipcMain.handle('remove-slot', async (_e, slot) => {
  // Hanya slot terakhir tambahan yang bisa dihapus dari daftar.
  if (slot === slotCount() && slot > DEFAULT_SLOTS) {
    const win = slotWindows.get(slot);
    if (win && !win.isDestroyed()) win.close();
    const ses = session.fromPartition(partition(slot));
    await ses.clearStorageData();
    await ses.clearCache();
    delete store.names[slot];
    delete store.lastOpened[slot];
    store.slotCount = slot - 1;
    saveStore();
  }
  return state();
});
ipcMain.handle('set-tray', (_e, on) => {
  store.tray = !!on;
  saveStore();
  if (store.tray) {
    setupTray();
  } else if (tray) {
    tray.destroy();
    tray = null;
  }
  return state();
});

// ---------- siklus hidup ----------
if (!app.requestSingleInstanceLock()) {
  app.quit();
} else {
  app.on('second-instance', showMain);
  app.whenReady().then(() => {
    loadStore();
    if (store.tray) setupTray();
    createMainWindow();
  });
  app.on('window-all-closed', () => {
    if (!store.tray) app.quit();
  });
  app.on('activate', showMain);
}
