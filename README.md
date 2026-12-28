# NitiKopi repository

Repository ini menyimpan sumber aplikasi Android NitiKopi, dashboard referensi, serta catatan pengembangan.

## Mulai dari sini

**Panduan lengkap pengembangan APK:** [baseline-apk-v1.0/DEVELOPMENT-GUIDE.md](baseline-apk-v1.0/DEVELOPMENT-GUIDE.md)

**Satu-satunya sumber build APK aktif:**

`baseline-apk-v1.0/android-app/`

Dashboard yang dibundel ke APK:

`baseline-apk-v1.0/android-app/app/src/main/assets/dashboard.html`

Workflow build:

`.github/workflows/build-baseline-apk.yml`

Jangan membangun APK dari project duplikat atau dashboard referensi lain. Baca panduan pengembangan sebelum mengubah file.

## Folder lain

- `next-project/`: rencana dan referensi pengembangan lanjutan, bukan sumber build APK aktif.
- `nitikopi-dashboard.html`: dashboard mandiri/referensi, bukan asset APK aktif.
- `scripts/` dan `.github/workflows/nitikopi-assistant.yml`: otomasi assistant repository, tidak terkait build APK.

Firmware ESP32 adalah bagian terpisah. Perubahan aplikasi Android tidak otomatis mengubah firmware.


## Status build terbaru — 18 November 2026

Build APK V1.1 terbaru menggunakan workflow **Build NitiKopi Demo and Real APKs**.

- Commit fitur EDIT hasil roasting: `c236248` — `Add roastbean yield-only edit for saved batches`.
- Fitur EDIT pada Saved Batches memungkinkan perubahan **Roastbean Weight / Yield** saja.
- Green Bean Weight, Moisture, dan Density tetap read-only.
- Yield, susut berat (gram dan persen), serta estimasi profil roast dihitung ulang otomatis.
- Hasil perhitungan tersimpan pada batch dan digunakan untuk pembaruan PDF.

### Hasil pengujian

- Validasi JavaScript dashboard: lulus.
- Build varian Demo dan Real: lulus.
- Simulator Demo dengan tiga siklus roasting: lulus.
- Uji langsung oleh pengguna pada APK Demo: fitur EDIT Yield dan hasil PDF dinyatakan sesuai.
- Uji langsung pada perangkat untuk APK Real belum dikonfirmasi.

### Artefak APK

APK disediakan melalui GitHub Actions Artifacts, bukan disimpan di dalam repository.

- [Build workflow #44290441687](https://github.com/aksarakopilawu-spec/NitiKopi-Croaster-Clean/actions/runs/44290441687)
- Artifact Demo: `NitiKopi-Demo-APK-V1.1-20261118`
- Artifact Real: `NitiKopi-Real-APK-V1.1-20261118`

Untuk mengambil APK, buka halaman workflow di atas, unduh artifact yang diperlukan, lalu ekstrak file ZIP.


## Pengaturan GAS PSI

- Rentang GAS PRESSURE pada slider dan input angka: **0–10 PSI**.
- Resolusi pengaturan tetap **0,1 PSI**.
- Nilai awal saat dashboard di-reset tetap **4 PSI**.
- Simulator Demo juga menerima nilai GAS di bawah 4 PSI, termasuk 2–3 PSI dan 0 PSI.
