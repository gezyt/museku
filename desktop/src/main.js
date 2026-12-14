const { app, BrowserWindow, ipcMain, session, shell, Tray, Menu, Notification, nativeImage } = require('electron');
const path = require('path');
const fs = require('fs');

const SLOT_COUNT = 10;
const HOME_URL = 'https://muse.ai';

let mainWindow = null;
let tray = null;
const slotWindows = new Map(); // slot -> BrowserWindow

// ---------- penyimpanan sederhana (nama slot, terakhir dibuka, tray) ----------
const storeFile = () => path.join(app.getPath('userData'), 'slots.json');
let store = { names: {}, lastOpened: {}, tray: false };

function loadStore() {
  try {
    store = { ...store, ...JSON.parse(fs.readFileSync(storeFile(), 'utf8')) };
  } catch (_) { /* berkas belum ada */ }
}
function saveStore() {
  try { fs.writeFileSync(storeFile(), JSON.stringify(store, null, 2)); } catch (_) {}
}
const slotName = (slot) => store.names[slot] || `Akun ${slot}`;
const partition = (slot) => `persist:slot${slot}`;

function state() {
  return {
    tray: !!store.tray,
    slots: Array.from({ length: SLOT_COUNT }, (_, i) => {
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
    title: 'SlotMuse',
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
  tray.setToolTip('SlotMuse');
  tray.setContextMenu(Menu.buildFromTemplate([
    { label: 'Buka SlotMuse', click: showMain },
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
    title: `${slotName(slot)} — SlotMuse`,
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
      if (!w.isDestroyed()) w.setTitle(`${slotName(slot)} — SlotMuse`);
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
    if (win && !win.isDestroyed()) win.setTitle(`${clean} — SlotMuse`);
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
