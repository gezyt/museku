const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('slotmuse', {
  getState: () => ipcRenderer.invoke('get-state'),
  openSlot: (slot) => ipcRenderer.invoke('open-slot', slot),
  renameSlot: (slot, name) => ipcRenderer.invoke('rename-slot', slot, name),
  resetSlot: (slot) => ipcRenderer.invoke('reset-slot', slot),
  setTray: (on) => ipcRenderer.invoke('set-tray', on),
  onState: (cb) => ipcRenderer.on('state', (_e, s) => cb(s)),
});
