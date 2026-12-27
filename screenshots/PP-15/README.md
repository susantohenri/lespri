# PP-15 — Mengetik ulang pesan tagihan dan konfirmasi pembayaran

Kategori: Penagihan
Sumber: [PAIN_POINTS.md](../PAIN_POINTS.md) — bagian **PP-15** (dokumen v1.2, 25 Desember 2026)

## Layar dan state yang perlu diambil

menu **⋮** → **Pesan WhatsApp** dengan kartu template **Tagihan** dan **Konfirmasi pembayaran murid** (field **Template**, **Pratinjau**, **Kode yang bisa dipakai**, tombol **Simpan**/**Kembalikan ke bawaan**); **Detail Tagihan** dengan tombol **Kirim tagihan WA** dan tombol per record **Kirim konfirmasi pembayaran WA**; **Tagihan Murid** dengan tombol **Kirim WA**; banner **Nomor WhatsApp murid tidak valid. Aksi WhatsApp dinonaktifkan sampai nomor diperbaiki.** dengan tombol nonaktif; opsional layar compose WhatsApp setelah tautan `wa.me` terbuka (di luar aplikasi).

## Konvensi file

- Nama file: `PP-15-01-<keterangan>.png`, `PP-15-02-<keterangan>.png`, dan seterusnya (nomor urut dari 01).
- Simpan tangkapan layar asli (PNG, potret ponsel Android) dari aplikasi yang benar-benar berjalan.
- Ambil state yang disebut di atas, bukan hanya layar utama: filter aktif, dialog, badge, banner, dan notifikasi.

## Berkas

- `PP-15-01-menu-pesan-whatsapp-template.png` — 1080x1920
- `PP-15-02-detail-tagihan-kirim-tagihan-wa.png` — 1080x1920
- `PP-15-03-tagihan-murid-kirim-wa.png` — 1080x1920
