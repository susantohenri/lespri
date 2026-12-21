# Keputusan Sebelum Execution Plan — lespri

Dokumen ini hanya memuat **butir yang belum diputuskan** sebelum rencana eksekusi (implementation plan) ditulis dan dijalankan. Keputusan yang sudah diambil telah dihapus dari dokumen ini dan dipindahkan ke [README.md](README.md), [TEST_CASES.md](TEST_CASES.md), [FAQ.md](FAQ.md), dan [wireframe.html](wireframe.html) bila relevan, sesuai kriteria di README bagian 14.

**Status:** butir terbuka tinggal **G4** (stack dan arsitektur final) dan **G5** (definisi "selesai" dan deliverable).

## Cara pakai

- Jawab tiap butir dengan memilih opsi, menulis "terbuka" beserta alasan/batas waktunya, atau memberi perubahan pada rekomendasi.
- Keputusan yang mengubah cakupan, aturan data, atau arsitektur harus ditulis ulang ke [README.md](README.md) (dan [TEST_CASES.md](TEST_CASES.md), [FAQ.md](FAQ.md), [wireframe.html](wireframe.html) bila relevan) pada commit yang sama.
- Setelah diputuskan, hapus butir tersebut dari dokumen ini dan pindahkan keputusannya ke dokumen acuan.

## 1. Gate sebelum execution plan

### G4 — Stack dan arsitektur final

README 13 masih berlabel "Rekomendasi stack". Konfirmasi:

- Kotlin + Jetpack Compose + Room/SQLite + MVVM + WorkManager + DataStore.
- Tanpa server dan tanpa API key; nominal integer Rupiah; tanggal ISO 8601; format ID `SIS-xxxx` untuk murid, `TUT-xxxx`, `INV-YYYY-xxxx`.

**Rekomendasi:** konfirmasi sesuai README 13; tambahkan min/target SDK dan versi library. Tidak perlu pembaca Excel (Apache POI) atau klien AI import karena Import Excel AI dikeluarkan dari cakupan. Jangan masukkan backend, API key, atau layanan AI kunci ke aplikasi.

Keputusan: ______________________

### G5 — Definisi "selesai" dan deliverable

Apa yang dianggap execution plan selesai?

- Source code dan build/app bundle yang diinstal di perangkat uji.
- Test otomatis/unit/integration/E2E sesuai TEST_CASES, dengan P0 100% lulus dan P1 lulus atau pengecualian tertulis.
- Dokumen diperbarui dan keputusan tercatat.
- Sign-off product owner/QA.

**Rekomendasi:** pakai kriteria exit di TEST_CASES 2.6, tambahkan syarat "build berhasil di perangkat low-end" dan "tidak ada defect S1/S2". Tanpa ini, kata "selesai" menjadi opini.

Keputusan: ______________________

## 2. Lembar jawaban

| ID | Keputusan | Status | Catatan |
|---|---|---|---|
| G4 | Stack final | Belum diputuskan | Perlu konfirmasi min/target SDK dan versi library; tanpa POI/AI import |
| G5 | Definisi selesai | Belum diputuskan | |
