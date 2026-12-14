# SlotMuse

![SlotMuse](slotmuse.jpg)

10 akun Muse, satu aplikasi.

SlotMuse adalah aplikasi Android pribadi untuk membuka beberapa akun
Muse (muse.ai) dari satu aplikasi. Setiap akun punya slot sendiri yang
berjalan di proses WebView tersendiri, jadi login, cookie, dan data
antar-slot terpisah total dan tidak saling tercampur.

## Fitur

- **10 slot akun terpisah** — tiap slot login sendiri, muncul sebagai
  tugas sendiri di layar recent
- **Nama slot bebas** — ketuk lama kartu slot, misalnya "Sekolah",
  "Pribadi", "Blog"
- **Jaga slot tetap hidup** — sakelar keep-alive agar slot yang dibuka
  tetap berjalan di latar belakang (foreground service per slot)
- **Reset per slot** — hapus login/cookie/cache satu slot saja tanpa
  mengganggu slot lain
- **Upload & unduh berkas** — pemilih berkas dari halaman web, unduhan
  masuk ke folder Download
- **Kamera & mikrofon** — izin diteruskan untuk fitur suara di halaman web
- Ringan: APK ±61 KB, tanpa iklan, tanpa library tambahan

## Unduh

Unduh APK terbaru dari halaman
[Releases](https://github.com/gezyt/museku/releases) repo ini, lalu pasang
di Android (minimal Android 9). Android mungkin meminta izin memasang
aplikasi dari sumber ini; izinkan untuk melanjutkan. Play Protect mungkin
menampilkan peringatan karena aplikasi bukan dari Play Store — pilih
*Detail selengkapnya → Tetap instal*.

## Versi Desktop Linux

Ada juga **SlotMuse Desktop** untuk Linux Mint dan sekeluarga, fungsinya
sama: 10 slot Muse, login terpisah tiap slot. Unduh `.deb` atau
`.AppImage` dari halaman Releases (tag `desktop-v*`), source-nya di
folder [`desktop/`](desktop/).

## Catatan

- SlotMuse membuka muse.ai di dalam slot akun masing-masing. Akun Muse
  disiapkan oleh pengguna sendiri.
- Login Google di dalam WebView kadang ditolak Google; bila itu terjadi,
  gunakan login email/kode di muse.ai.
- Aplikasi pribadi, bukan aplikasi resmi Meta, dan tidak berafiliasi
  dengan FNATIX/Musenatix. Ditulis dari nol (Java native).
- Data login tersimpan hanya di HP pengguna, per slot.

## Build dari source

Butuh JDK 17+ dan Android SDK (build-tools 35, platform android-35):

    ANDROID_SDK=~/workspace/android-sdk ./build.sh

Hasil: `SlotMuse-v<versi>.apk` sesuai `versionName` di manifest. Rilis baru dibuat dengan mendorong tag
versi (mis. `v1.0.1`); GitHub Actions otomatis membuat Release berisi APK
dari repo. Ilustrasi banner digambar ulang dengan
`python3 tools/make-banner.py`.
