# SlotMuse

Aplikasi Android pribadi: 10 slot akun Muse (muse.ai) dalam satu aplikasi.
Tiap slot berjalan di proses WebView tersendiri dengan direktori data
tersendiri, jadi login/cookie antar-slot terpisah total.

Ditulis dari nol (Java native, tanpa library tambahan) untuk Pak Gunanto.
Bukan aplikasi resmi Meta dan tidak berafiliasi dengan FNATIX/Musenatix.

## Fitur v1.0.0
- 10 slot akun, masing-masing login sendiri
- Ganti nama slot (ketuk lama kartu slot)
- Reset slot: hapus login/cookie/cache satu slot saja
- Sakelar "Jaga slot tetap hidup" (foreground service per slot, opsional)
- Upload berkas dari halaman web, unduhan ke folder Download
- Izin kamera/mikrofon untuk fitur suara di halaman web
- Tombol beranda, muat ulang, tutup di tiap slot; tombol Back mengikuti riwayat web

## Build
Butuh JDK 17+ dan Android SDK (build-tools 35, platform android-35):

    ANDROID_SDK=~/workspace/android-sdk ./build.sh

Hasil: `SlotMuse-v1.0.0.apk`, ditandatangani dengan `keystore/slotmuse.keystore`.
Simpan keystore itu baik-baik: update berikutnya harus memakai kunci yang sama
agar bisa menimpa instalasi lama tanpa menghapus data login.

## Catatan
- Minimal Android 9 (API 28), target Android 15 (API 35).
- Karena dipasang dari luar Play Store, Android akan meminta izin
  "instal aplikasi dari sumber ini" saat pertama kali memasang.
- Login Google di dalam WebView kadang ditolak Google; bila itu terjadi,
  gunakan login email/kode di muse.ai.
