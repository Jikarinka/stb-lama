# STB dari HP lama (Android + iPhone)

HP dicolok ke TV lewat HDMI. Layar TV menampilkan antarmuka ala Google TV,
layar HP menjadi remote. HP lain juga bisa jadi remote lewat browser.

## Android  (folder `android/`)
1. Buka folder `android/` di Android Studio (Hedgehog atau lebih baru), tunggu Gradle sync
   (wrapper dibuat otomatis).
2. Run ke HP, atau Build > Build APK.
3. Colok HP ke TV (USB-C DisplayPort Alt Mode / MHL / SlimPort -> HDMI).
4. Buka app. Jika layar HDMI terdeteksi, TV menampilkan beranda.
5. Remote: tombol di HP, atau buka URL yang tampil di layar HP dari HP lain (satu Wi-Fi).
6. Opsional: aktifkan Accessibility (supaya Back menutup app lain) dan set app sebagai Home/launcher.

Batasan: membuka app lain (Netflix dll.) di layar TV sering ditolak Android pada HP biasa;
app dibuka di layar HP / mirror. Shortcut web (YouTube TV dll.) selalu tampil di TV.

## iPhone  (folder `ios/`)
Butuh Mac + Xcode (Apple ID gratis cukup, tanda tangan berlaku 7 hari).
1. `brew install xcodegen`, lalu di folder `ios/` jalankan `xcodegen`  -> membuat `STB.xcodeproj`.
2. Buka di Xcode, pilih Team di Signing, Run ke iPhone.
3. Colok adaptor Digital AV (Lightning) atau kabel USB-C ke HDMI (iPhone 15+).
4. Remote: layar iPhone (D-pad / touchpad) atau URL web yang tampil.

Batasan: iOS tidak bisa menampilkan app lain di TV. Isi TV hanya: shortcut web,
video dari URL (.mp4/.m3u8). Server remote berhenti jika app ke background.

Catatan: kode ini belum dikompilasi/diuji di perangkat. Kemungkinan perlu perbaikan kecil saat build pertama.
