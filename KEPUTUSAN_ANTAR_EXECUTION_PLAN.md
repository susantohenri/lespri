# Keputusan Sebelum Execution Plan — lespri

Dokumen ini mencatat gate keputusan sebelum rencana eksekusi (implementation plan) ditulis dan dijalankan. Keputusan yang sudah diambil telah dipindahkan ke [README.md](README.md), [TEST_CASES.md](TEST_CASES.md), [FAQ.md](FAQ.md), [wireframe.html](wireframe.html), dan [EXECUTION_PLAN.md](EXECUTION_PLAN.md) bila relevan, sesuai kriteria di README bagian 14.

**Status:** **tidak ada butir terbuka.** Gate **G4** dan **G5** sudah disetujui pada 22 Desember 2026.

## Cara pakai

- Jawab tiap butir dengan memilih opsi, menulis "terbuka" beserta alasan/batas waktunya, atau memberi perubahan pada rekomendasi.
- Keputusan yang mengubah cakupan, aturan data, atau arsitektur harus ditulis ulang ke [README.md](README.md) (dan [TEST_CASES.md](TEST_CASES.md), [FAQ.md](FAQ.md), [wireframe.html](wireframe.html) bila relevan) pada commit yang sama.
- Setelah diputuskan, pindahkan keputusannya ke dokumen acuan dan perbarui status di lembar jawaban.

## 1. Gate sebelum execution plan

### G4 — Stack dan arsitektur final — **DISETUJUI 22 Desember 2026**

Keputusan:

- **Kotlin** + **Jetpack Compose** + **Room/SQLite** + **MVVM** + **WorkManager** + **DataStore** + **Storage Access Framework (SAF)** + **NotificationManager** + klien **Bantuan**.
- Tanpa server dan tanpa API key; nominal integer Rupiah; tanggal ISO 8601; format ID `SIS-xxxx` untuk murid, `TUT-xxxx`, `INV-YYYY-xxxx`.
- **minSdk 29 (Android 10)**, **targetSdk 35 (Android 15)**, **compileSdk 35**.
- Versi library memakai rilis stabil yang kompatibel dengan `compileSdk 35` dan dikunci di Gradle version catalog (`gradle/libs.versions.toml`) pada EP-01: Kotlin 2.x, Compose BOM, Room 2.6+, WorkManager 2.9+, DataStore 1.1+. Tidak memakai alpha/beta.
- Tidak perlu pembaca Excel (Apache POI) atau klien AI import karena Import Excel AI tidak dikerjakan. Tidak ada backend, API key, atau layanan AI kunci di aplikasi.

### G5 — Definisi "selesai" dan deliverable — **DISETUJUI 22 Desember 2026**

Keputusan:

- Source code dan build/app bundle yang terpasang di perangkat uji.
- Test otomatis/unit/integration/E2E sesuai [TEST_CASES.md](TEST_CASES.md): **P0 100% lulus**, **P1 lulus atau penyimpangan disetujui tertulis**, regression suite dan E2E utama lulus.
- **Tidak ada open defect S1/S2.**
- **Build berhasil dan terpasang di perangkat low-end** (2 GB RAM, Android 10) selain perangkat uji lain.
- Mitigasi risiko dan wayout TEST_CASES bagian 5–6 diverifikasi.
- Dokumen produk diperbarui, keputusan tercatat, dan `FAQ.md` diperbarui pada commit yang sama dengan perubahan aplikasi.
- Sign-off QA dan product owner.

## 2. Lembar jawaban

| ID | Keputusan | Status | Catatan |
|---|---|---|---|
| G4 | Stack final | **Disetujui 22 Desember 2026** | Kotlin + Compose + Room/SQLite + MVVM + WorkManager + DataStore + SAF + NotificationManager + klien Bantuan; minSdk 29, targetSdk/compileSdk 35; versi library stabil dikunci di version catalog EP-01; tanpa POI/AI import |
| G5 | Definisi selesai | **Disetujui 22 Desember 2026** | Exit criteria TEST_CASES 2.6 + build/instal di perangkat low-end + tidak ada open defect S1/S2 + dokumen/FAQ diperbarui + sign-off QA/PO |
