# Panduan Pengembangan APK NitiKopi

Dokumen ini adalah peta kerja untuk siapa pun yang akan membaca, memperbaiki, atau mengembangkan APK NitiKopi. Tujuannya supaya tidak salah mengedit file, tidak membangun APK dari sumber yang keliru, dan tidak merusak fungsi yang sudah berjalan.

## 1. Sumber resmi APK

**Gunakan project ini sebagai satu-satunya sumber build APK aktif:**

`baseline-apk-v1.0/android-app/`

File dashboard yang benar-benar dimasukkan ke dalam APK:

`baseline-apk-v1.0/android-app/app/src/main/assets/dashboard.html`

Workflow build resmi:

`.github/workflows/build-baseline-apk.yml`

Jangan membangun APK dari folder `android-app/` di root (folder duplikat tersebut sudah dibersihkan), dan jangan memakai workflow lama `build-nitikopi-apk.yml` (sudah dihapus).

> Nama folder `baseline-apk-v1.0` dipertahankan dari sejarah snapshot awal. Folder Android di dalamnya sekarang merupakan sumber kerja APK aktif V1.1, bukan berarti isinya masih APK V1.0.

## 2. Isi project dan fungsi setiap file

| Lokasi | Fungsi |
|---|---|
| `android-app/app/src/main/assets/dashboard.html` | **Dashboard utama di dalam APK.** Tampilan, grafik roasting, koneksi WebSocket, pencatatan fase/aroma, GAS/AIRFLOW, Demo Roast, dan pembuatan laporan PDF berada di halaman ini. |
| `android-app/app/src/main/java/id/co/nitikopi/croaster/MainActivity.kt` | Pembungkus Android berbasis WebView. Memuat dashboard lokal, mengaktifkan JavaScript dan penyimpanan DOM, serta menyediakan jembatan JavaScript untuk menyimpan PDF lewat pemilih lokasi Android. |
| `android-app/app/src/main/AndroidManifest.xml` | Identitas aplikasi, izin jaringan, orientasi portrait, activity utama, dan konfigurasi akses HTTP lokal yang dibutuhkan komunikasi LAN. |
| `android-app/app/src/main/res/` | Resource Android: ikon aplikasi, logo, warna ikon, dan tema. |
| `android-app/app/build.gradle.kts` | Konfigurasi modul aplikasi, dua product flavor (`demo` dan `real`), application ID terpisah, SDK, versi APK, dan target Java/Kotlin. |
| `android-app/build.gradle.kts` | Versi plugin Android Gradle dan Kotlin. |
| `android-app/settings.gradle.kts` | Nama project dan konfigurasi repository/plugin Gradle. |
| `android-app/gradle.properties` | Pengaturan JVM/Gradle dan AndroidX. |
| `.github/workflows/build-baseline-apk.yml` | Otomatis memeriksa JavaScript dashboard, membangun APK debug, memberi nama APK, lalu mengunggahnya sebagai artifact GitHub Actions. |

Path pada tabel ditulis relatif dari folder `baseline-apk-v1.0/`, kecuali path workflow.

## 3. Cara kerja aplikasi

1. Android menjalankan `MainActivity.kt`.
2. WebView membuka file lokal `file:///android_asset/dashboard.html`. Dashboard sudah dibundel di APK, jadi tidak perlu web hosting.
3. Dashboard berjalan di ponsel dan berkomunikasi dengan ESP32 melalui Wi-Fi/LAN menggunakan WebSocket port **81**.
4. Fitur antarmuka, pencatatan roasting, Demo Roast, serta pembentukan isi PDF terutama dikerjakan oleh JavaScript di `dashboard.html`.
5. Ketika PDF disimpan, JavaScript memanggil jembatan `NitiKopiAndroid.savePdf(...)`; Android menampilkan pemilih lokasi dokumen dan menulis file PDF ke lokasi yang dipilih pengguna.

**Penting:** dashboard yang dibuka dari APK adalah salinan lokal di folder `assets`. Mengubah file HTML lain di root atau di `next-project/dashboard/` tidak otomatis mengubah APK. Untuk perubahan APK, edit file asset yang disebut pada bagian 1.

## 4. Software dan kebutuhan untuk mengembangkan

### Build di komputer

- Git untuk mengambil dan mengelola repository.
- JDK **17**.
- Gradle **8.9** (workflow memasangnya otomatis).
- Android Gradle Plugin **8.7.3** dan Kotlin plugin **2.0.21** (didefinisikan di project).
- Android SDK dengan **compile SDK 35**.
- Koneksi internet saat Gradle mengunduh dependency dari Google Maven/Maven Central/Gradle Plugin Portal.
- Editor teks/kode seperti VS Code atau Android Studio.

### Build melalui GitHub Actions

Pengembangan normal dapat dilakukan dengan mengubah file di branch `fix/apk-v1-auto-connect`, lalu push perubahan. Workflow otomatis berjalan jika perubahan mengenai:

- `baseline-apk-v1.0/android-app/**`
- `.github/workflows/build-baseline-apk.yml`

Workflow memeriksa sintaks JavaScript inline dengan Node.js, lalu membangun dua varian: `assembleDemoDebug` dan `assembleRealDebug`. Hasilnya diunggah sebagai dua artifact terpisah: **NitiKopi-Demo-APK-V1.1-20261118** dan **NitiKopi-Real-APK-V1.1-20261118**. Unduh masing-masing dari halaman **Actions → Build NitiKopi Demo and Real APKs → Artifacts**.

### Perangkat untuk pengujian nyata

- Ponsel Android **API 23 atau lebih baru**.
- ESP32 dan ponsel berada pada jaringan Wi-Fi/LAN yang saling terjangkau untuk pengujian koneksi langsung.
- Untuk uji koneksi roasting: alamat IP ESP32 yang benar dan WebSocket port 81.
- Untuk uji PDF: pilih lokasi penyimpanan pada dialog Android, kemudian periksa file hasilnya dapat dibuka.

Build berhasil bukan berarti semua fungsi sudah lolos uji perangkat. Selalu uji pemasangan, koneksi ESP32, penyimpanan data, Demo Roast, dan PDF pada ponsel sebelum menyatakan rilis stabil.

## 5. Langkah build manual

Dari folder project Android:

```bash
cd baseline-apk-v1.0/android-app
gradle --no-daemon assembleDemoDebug assembleRealDebug
```

Hasil build:

- Demo: `app/build/outputs/apk/demo/debug/app-demo-debug.apk`
- Real: `app/build/outputs/apk/real/debug/app-real-debug.apk`

Kedua APK memakai basis kode yang sama, tetapi application ID berbeda sehingga dapat dipasang bersamaan dan penyimpanan WebView/localStorage keduanya terpisah. Nama aplikasi pada launcher juga dibedakan: **NitiKopi Demo** dan **NitiKopi Real**.

## 6. Aturan saat mengubah versi APK

Sebelum mengubah kode:

1. Pastikan branch yang digunakan benar: `fix/apk-v1-auto-connect`.
2. Baca panduan ini dan periksa perubahan terakhir pada file yang akan diedit.
3. Buat commit/backup sebelum perubahan besar.
4. Pertahankan fitur yang sudah ada kecuali pengguna secara eksplisit meminta penghapusan.
5. Setelah mengubah dashboard, jalankan pemeriksaan JavaScript dan build APK.
6. Instal APK hasil build di ponsel dan uji fungsi yang terdampak.

Saat menyiapkan versi baru, naikkan `versionCode` (harus selalu lebih besar dari versi sebelumnya) dan ubah `versionName` di:

`android-app/app/build.gradle.kts`

Sesuaikan juga nama workflow/artifact/APK di `.github/workflows/build-baseline-apk.yml` supaya label versinya tidak menyesatkan.

APK yang dibuat workflow saat ini adalah **debug build**, bukan paket release produksi bertanda tangan khusus. Untuk distribusi publik/produksi, siapkan konfigurasi signing release yang aman; jangan menyimpan password atau keystore privat di repository.

## 7. Batasan integrasi — jangan salah mengubah

- **ESP32 firmware bukan bagian dari project Android ini.** Jangan mengubah firmware hanya untuk memperbaiki tampilan APK, kecuali memang ada permintaan dan pekerjaan firmware yang terpisah.
- Dashboard memakai koneksi WebSocket ESP32 pada port **81**. Pertahankan kompatibilitas protokol dan format pesan yang sudah ada.
- GAS dan AIRFLOW di aplikasi adalah nilai setting/operator yang ditampilkan dan dicatat, **bukan kendali aktuator fisik**. Jangan menambahkan GPIO, relay, atau kendali hardware untuk keduanya.
- Tidak ada fitur Igniter pada APK aktif ini. Jangan menambahkan kembali tombol, protokol, heartbeat, session ID, sequence, atau kontrol relay Igniter tanpa instruksi baru.
- Mode aplikasi dipisah melalui product flavor Android. **NitiKopi Demo** menampilkan tombol Demo Roast, menyembunyikan tombol START monitoring, dan tidak membuka koneksi WebSocket ke ESP32. **NitiKopi Real** menampilkan START untuk monitoring ESP32 dan menyembunyikan tombol Demo Roast. Jangan menggabungkan kembali kedua alur tersebut atau menghapus jalur penyimpanan PDF.
- Jangan menganggap file dashboard lain sebagai sumber APK aktif.

## 8. File lain di repository

File berikut tetap ada untuk referensi atau pekerjaan terpisah, tetapi **bukan sumber build APK aktif**:

- `next-project/dashboard/nitikopi-dashboard-v1.0.5.html` dan `nitikopi-dashboard-v1.0.6.html`: arsip/referensi dashboard untuk pekerjaan berikutnya.
- `nitikopi-dashboard.html`: dashboard mandiri di root; tidak disalin oleh workflow APK aktif.
- `next-project/`: catatan perencanaan pekerjaan lanjutan, bukan project Android aktif.
- `scripts/nitikopi-assistant.mjs` dan `.github/workflows/nitikopi-assistant.yml`: otomasi assistant repository, tidak membangun APK.
- `baseline-apk-v1.0/APK-SHA256.txt` dan `BUILD-AND-REFERENCE.md`: catatan checksum dan referensi snapshot APK awal.

## 9. Ringkasan cepat

Jika tugasnya **mengubah isi aplikasi APK**, mulai dari:

`baseline-apk-v1.0/android-app/app/src/main/assets/dashboard.html`

Jika tugasnya **mengubah perilaku Android, WebView, atau penyimpanan PDF**, periksa:

`baseline-apk-v1.0/android-app/app/src/main/java/id/co/nitikopi/croaster/MainActivity.kt`

Jika tugasnya **mengubah versi atau konfigurasi build**, periksa:

`baseline-apk-v1.0/android-app/app/build.gradle.kts` dan `.github/workflows/build-baseline-apk.yml`

Jika tugasnya **mengubah firmware ESP32**, itu pekerjaan terpisah. Jangan mengedit project APK ini sebagai pengganti firmware.
