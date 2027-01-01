const list = document.getElementById('list');
const trayBox = document.getElementById('tray');
let currentSlot = null;

function waktuRelatif(waktu) {
  const detik = Math.max(0, Math.floor((Date.now() - waktu) / 1000));
  if (detik < 60) return 'Baru saja dibuka';
  const menit = Math.floor(detik / 60);
  if (menit < 60) return `Terakhir dibuka ${menit} menit lalu`;
  const jam = Math.floor(menit / 60);
  if (jam < 24) return `Terakhir dibuka ${jam} jam lalu`;
  const hari = Math.floor(jam / 24);
  if (hari === 1) return 'Terakhir dibuka kemarin';
  if (hari < 7) return `Terakhir dibuka ${hari} hari lalu`;
  if (hari < 30) return `Terakhir dibuka ${Math.floor(hari / 7)} minggu lalu`;
  if (hari < 365) return `Terakhir dibuka ${Math.floor(hari / 30)} bulan lalu`;
  return `Terakhir dibuka ${Math.floor(hari / 365)} tahun lalu`;
}

function render(state) {
  trayBox.checked = !!state.tray;
  document.getElementById('addSlot').style.display =
    state.slotCount < state.maxSlots ? '' : 'none';
  list.innerHTML = '';
  for (const s of state.slots) {
    const card = document.createElement('div');
    card.className = 'card';

    const badge = document.createElement('div');
    badge.className = 'badge';
    badge.textContent = s.slot;

    const texts = document.createElement('div');
    texts.className = 'texts';
    const name = document.createElement('div');
    name.className = 'name';
    name.textContent = s.name;
    const status = document.createElement('div');
    status.className = 'status';
    if (s.open) status.innerHTML = '<span class="dot">●</span> Sedang terbuka';
    else status.textContent = s.lastOpened ? waktuRelatif(s.lastOpened) : 'Belum pernah dibuka';
    texts.append(name, status);

    const rename = document.createElement('button');
    rename.className = 'icon-btn';
    rename.title = 'Ganti nama slot';
    rename.textContent = '✎';
    rename.onclick = () => {
      currentSlot = s.slot;
      document.getElementById('renameTitle').textContent = `Nama slot ${s.slot}`;
      const input = document.getElementById('renameInput');
      input.value = s.name;
      document.getElementById('renameDialog').showModal();
      input.select();
    };

    const reset = document.createElement('button');
    reset.className = 'icon-btn';
    reset.title = 'Reset slot (hapus login)';
    reset.textContent = '↺';
    reset.onclick = () => {
      currentSlot = s.slot;
      document.getElementById('resetTitle').textContent = `Reset ${s.name}?`;
      document.getElementById('resetDialog').showModal();
    };

    if (s.slot === state.slotCount && s.slot > 10) {
      const remove = document.createElement('button');
      remove.className = 'icon-btn';
      remove.title = 'Hapus slot ini dari daftar';
      remove.textContent = '✕';
      remove.onclick = () => {
        currentSlot = s.slot;
        document.getElementById('removeTitle').textContent =
          `Hapus ${s.name} dari daftar?`;
        document.getElementById('removeDialog').showModal();
      };
      card.appendChild(remove);
    }

    const open = document.createElement('button');
    open.className = 'open';
    open.textContent = s.open ? 'Tampilkan' : 'Buka';
    open.onclick = async () => render(await window.slotmuse.openSlot(s.slot));

    card.append(badge, texts, rename, reset, open);
    list.appendChild(card);
  }
}

document.getElementById('renameSave').onclick = async () => {
  const name = document.getElementById('renameInput').value;
  document.getElementById('renameDialog').close();
  render(await window.slotmuse.renameSlot(currentSlot, name));
};
document.getElementById('renameCancel').onclick = () =>
  document.getElementById('renameDialog').close();
document.getElementById('renameInput').addEventListener('keydown', (e) => {
  if (e.key === 'Enter') document.getElementById('renameSave').click();
});
document.getElementById('resetOk').onclick = async () => {
  document.getElementById('resetDialog').close();
  render(await window.slotmuse.resetSlot(currentSlot));
};
document.getElementById('resetCancel').onclick = () =>
  document.getElementById('resetDialog').close();
document.getElementById('addSlot').onclick = async () =>
  render(await window.slotmuse.addSlot());
document.getElementById('removeOk').onclick = async () => {
  document.getElementById('removeDialog').close();
  render(await window.slotmuse.removeSlot(currentSlot));
};
document.getElementById('removeCancel').onclick = () =>
  document.getElementById('removeDialog').close();
trayBox.onchange = async () => render(await window.slotmuse.setTray(trayBox.checked));

window.slotmuse.onState(render);
window.slotmuse.getState().then(render);
