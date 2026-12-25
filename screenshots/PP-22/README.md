# PP-22 — Tidak selalu online dan data sensitif tidak boleh keluar

Kategori: Data dan kepercayaan
Sumber: [PAIN_POINTS.md](../PAIN_POINTS.md) — bagian **PP-22** (dokumen v1.2, 25 Desember 2026)

## Layar dan state yang perlu diambil

**Dashboard** dan tab **Murid**/**Tutor**/**Jadwal**/**Keuangan** dalam kondisi normal tanpa layar login; **Detail Murid** dengan tombol **Kirim WA** (atau **Detail Tagihan** dengan **Kirim tagihan WA**) yang hanya membuka `wa.me`; layar **Asisten Lespri** saat offline dengan gelembung **"Anda sedang offline..."**, tombol **Kirim** nonaktif, dan **Buka FAQ**; layar **FAQ** dengan **Cari di FAQ** dan hasil pencarian tanpa internet; opsional tangkapan layar status bar mode pesawat sebagai konteks.

## Konvensi file

- Nama file: `PP-22-01-<keterangan>.png`, `PP-22-02-<keterangan>.png`, dan seterusnya (nomor urut dari 01).
- Simpan tangkapan layar asli (PNG, potret ponsel Android) dari aplikasi yang benar-benar berjalan.
- Ambil state yang disebut di atas, bukan hanya layar utama: filter aktif, dialog, badge, banner, dan notifikasi.

## Berkas

- `PP-22-01-dashboard-normal-tanpa-login.png` — 1080x1920
- `PP-22-02-asisten-offline-bubble.png` — 1080x1920
- `PP-22-03-faq-cari-di-faq.png` — 1080x1920
