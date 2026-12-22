# Dataset Uji — lespri (DS-01 … DS-10)

Dataset untuk uji manual dan E2E. Isi lewat UI aplikasi atau import CSV. Tanggal relatif memakai bulan berjalan.

| ID | Isi |
|---|---|
| DS-01 | Database kosong (hanya seeder jenjang SD/SMP/SMA). |
| DS-02 | 1 murid Aktif (SIS-0001), jenjang SMP, alamat Bandung. Tanpa jadwal dan tanpa presensi. |
| DS-03 | 5 murid: 3 Aktif, 2 Nonaktif; 1 murid punya jadwal Nonaktif; kelas berbeda (7A/8B); telepon valid dan tidak valid. |
| DS-04 | 3 tutor: 2 Aktif, 1 Nonaktif; kompetensi berbeda mapel/jenjang; slot ketersediaan Senin 14:00–18:00 dan Rabu 15:00–17:00; domisili Bandung/Jakarta. |
| DS-05 | 5 mata pelajaran: Matematika, Fisika, Bahasa Inggris, Kimia, Biologi. Satu mapel dirujuk jadwal; satu mapel tanpa relasi. |
| DS-06 | 4 jadwal rutin mingguan: 1 jadwal Aktif bertutor, 1 jadwal Aktif tanpa tutor, 1 jadwal Nonaktif, 1 jadwal berkonflik waktu dengan jadwal pertama. |
| DS-07 | 10 Presensi pada 2 murid dan 2 tutor: honor 0, tarif berbeda (Rp150.000–Rp250.000), 1 presensi sudah ditagih, 1 presensi sudah dibayar honor, catatan berisi `<script>` dan emoji. |
| DS-08 | 3 tagihan: Belum Bayar, Sebagian (cicilan), Lunas (lebih bayar Rp20.000 + 1 pembayaran koreksi negatif). |
| DS-09 | 3 pembayaran honor: lunas, kurang bayar, lebih bayar final; 1 koreksi honor negatif dan 1 positif; 1 sesi berhonor 0 dibayar Rp0. |
| DS-10 | Data soft-deleted: 1 murid berelasi, 1 tutor berelasi, 1 jadwal berpresensi; data tanpa relasi sudah di-hard delete. Dipakai untuk uji export/import. |

Catatan: dataset dibuat sebagai berkas CSV di perangkat uji oleh QA saat eksekusi; tidak disertakan di repo agar ukuran repo tetap kecil.
