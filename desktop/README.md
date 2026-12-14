# SlotMuse Desktop (Linux)

Versi desktop Linux dari SlotMuse, untuk Linux Mint dan distro sekeluarga.
Fungsinya sama dengan versi Android: 10 slot akun Muse (muse.ai),
tiap slot berjalan dengan partisi Chromium tersendiri sehingga login,
cookie, dan data antar-slot terpisah total.

## Fitur

- 10 slot akun, tiap slot jendela sendiri, login terpisah
- Ganti nama slot (klik ✎), reset slot (klik ↺, hapus login slot itu saja)
- "Terakhir dibuka ..." bahasa Indonesia
- Opsi tetap berjalan di tray saat jendela utama ditutup
- Unduhan masuk folder Downloads, upload berkas, kamera/mikrofon
- Mode gelap mengikuti tema sistem

## Pasang di Linux Mint

Pilih salah satu dari halaman Releases:

- **`.deb`** (disarankan): unduh `slotmuse-desktop_1.0.1_amd64.deb`,
  klik dua kali, lalu *Install Package*. Aplikasi muncul di menu
  sebagai **SlotMuse**.
- **`.AppImage`**: unduh `SlotMuse-Desktop-1.0.1.AppImage`, klik kanan →
  *Properties → Permissions → Allow executing file as program*, lalu
  klik dua kali. Tanpa instalasi.

Catatan: ukuran berkas ±108 MB karena membawa mesin Chromium sendiri
(Electron) — itu yang membuat login tiap slot benar-benar terpisah dan
halaman Muse tampil persis seperti di Chrome.

## Build dari source

Butuh Node.js 18+:

    npm install
    npm start        # jalankan untuk pengembangan
    npm run dist     # hasilkan .deb + AppImage di dist/

## Catatan

Aplikasi pribadi, bukan aplikasi resmi Meta. Data login tersimpan hanya
di komputer pengguna (`~/.config/SlotMuse`), per slot.
