# PP-03 — Jadwal bentrok dan tutor tidak tersedia

Kategori: Operasional harian
Sumber: [PAIN_POINTS.md](../PAIN_POINTS.md) — bagian **PP-03** (dokumen v1.2, 25 Desember 2026)

## Layar dan state yang perlu diambil

form **Tambah Jadwal**/**Ubah Jadwal** dengan field wajib dan chip hari; dialog **Pilih Tutor** yang menampilkan tutor cocok di atas serta tutor nonaktif lengkap dengan alasannya; pesan penolakan simpan berupa snackbar bentrok/tutor tidak tersedia atau **AlertBanner** **"Jadwal belum disimpan"** pada form batch; detail jadwal setelah jadwal tersimpan.

## Konvensi file

- Nama file: `PP-03-01-<keterangan>.png`, `PP-03-02-<keterangan>.png`, dan seterusnya (nomor urut dari 01).
- Simpan tangkapan layar asli (PNG, potret ponsel Android) dari aplikasi yang benar-benar berjalan.
- Ambil state yang disebut di atas, bukan hanya layar utama: filter aktif, dialog, badge, banner, dan notifikasi.

## Berkas

- `PP-03-01-form-tambah-jadwal.png` — 1080x1920
- `PP-03-02-form-ubah-jadwal.png` — 1080x1920
- `PP-03-03-dialog-pilih-tutor.png` — 1080x1920
