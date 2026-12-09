# lespri

Catatan hasil eksplorasi aplikasi demo **BimbelPrivat** di `tes.bitwizeapp.com`.

## Gambaran Aplikasi

BimbelPrivat adalah aplikasi manajemen les privat dengan alur operasional:

```text
Murid → Paket Les → Jadwal Sesi → Presensi → Honor Tutor → Tagihan
```

Aplikasi ini menyediakan tiga area utama berdasarkan role pengguna:

- **Pengelola Les/Admin** — mengelola murid, tutor, paket, jadwal, presensi, honor, tagihan, dan pengguna.
- **Tutor** — melihat jadwal mengajar, mengisi presensi dan laporan belajar, serta melihat rekap/slip honor.
- **Murid/Wali** — didaftarkan sebagai pengguna, tetapi fitur dari role ini belum dapat diuji langsung pada sesi eksplorasi ini.

## Fitur dari Sisi Pengelola

### Dashboard

- Ringkasan murid aktif, tutor aktif, sesi bulan ini, dan estimasi honor belum dibayar.
- Aksi cepat untuk menjadwalkan sesi, menambah murid, dan menghitung honor tutor.
- Informasi versi **1.0 (Bitwize)** dan status koneksi server.

### Data Murid

- Menampilkan nama, orang tua/wali, jenjang, kelas, telepon, dan status.
- Mendukung pencarian, filter status, penambahan, perubahan, detail, dan penghapusan murid.
- Halaman detail menampilkan biodata, paket aktif, riwayat pertemuan, dan sisa sesi.

### Data Tutor

- Menampilkan nama, keahlian, tarif honor per sesi, rekening bank, dan status.
- Mendukung pencarian, penambahan, perubahan, detail, dan penghapusan tutor.

### Mata Pelajaran dan Paket Les

- Mengelola katalog mata pelajaran beserta tarif dasar per sesi.
- Mengelola paket les per murid.
- Form pendaftaran paket meminta murid, mata pelajaran, dan jumlah sesi.
- Total biaya dihitung dari jumlah sesi dan tarif paket.
- Pendaftaran paket dapat otomatis menghasilkan tagihan belum bayar.

### Jadwal Sesi

- Menampilkan tanggal, waktu, murid, mata pelajaran, tutor, dan status sesi.
- Mendukung pencarian serta filter tanggal dan status.
- Pengelola dapat membuat, melihat, mengubah, membatalkan, dan mengisi presensi sesi.
- Status sesi meliputi `Dijadwalkan` dan `Selesai`.

### Presensi dan Laporan Belajar

- Menampilkan tanggal sesi, murid, tutor, materi, status kehadiran, dan status verifikasi.
- Tutor dapat mencatat kehadiran tutor dan murid, topik/materi, serta catatan evaluasi.
- Setelah laporan dikirim, status dapat menunggu verifikasi pengelola.

### Honor Tutor

- Menghitung honor berdasarkan tutor dan rentang periode.
- Sistem menghitung sesi yang selesai dan terverifikasi dalam rentang tanggal.
- Rekap menampilkan periode, jumlah sesi, total honor, rekening, dan status pembayaran.

### Tagihan Les

- Menampilkan nomor invoice, murid/wali, mata pelajaran, nominal, dan status pembayaran.
- Mendukung penerbitan tagihan manual untuk paket murid.
- Contoh status yang ditemukan meliputi `Belum Bayar`, `Lunas`, dan `Selesai`.

### Pengaturan Pengguna

- Mengelola nama, username, email, peran, telepon, dan password.
- Peran yang tersedia meliputi Murid/Wali, Tutor, dan Pengelola Les.

## Fitur dari Sisi Tutor

Tutor memiliki empat area utama:

1. **Dashboard Tutor** — total sesi mengajar, jadwal mendatang, estimasi honor, dan honor yang sudah dibayar.
2. **Jadwal Mengajar** — melihat jadwal, detail sesi, serta mengisi presensi dan laporan belajar.
3. **Presensi dan Laporan** — mengubah laporan yang belum diverifikasi dan melihat status verifikasi pengelola.
4. **Rekap Honor** — melihat periode, jumlah sesi, total honor, status pembayaran, rekening, dan mengunduh slip PDF.

## Contoh Alur Penggunaan

### Membuat Paket Les

1. Pengelola memilih murid.
2. Pengelola memilih mata pelajaran.
3. Pengelola menentukan jumlah sesi.
4. Sistem menghitung total biaya.
5. Paket didaftarkan dan invoice/tagihan dapat dibuat.

### Menjalankan Sesi

1. Pengelola menjadwalkan sesi.
2. Tutor mengisi kehadiran, materi, dan catatan evaluasi.
3. Sesi berubah menjadi menunggu verifikasi.
4. Pengelola memverifikasi laporan melalui halaman presensi.
5. Sisa sesi berkurang dan sesi dapat dihitung sebagai honor.

### Menghitung dan Membayar Honor

1. Pengelola memilih tutor.
2. Pengelola menentukan periode awal dan akhir.
3. Sistem menghitung sesi yang selesai dan terverifikasi.
4. Total honor dihitung dari jumlah sesi dikalikan tarif tutor per sesi.
5. Rekap ditampilkan kepada tutor beserta status pembayaran dan slip PDF.

## Temuan dan Jawaban Eksplorasi

| No. | Pertanyaan | Status | Kesimpulan |
|---:|---|---|---|
| 1 | Halaman dan fitur role Murid/Wali | Belum diuji langsung | Akun Murid/Wali ditemukan, tetapi eksplorasi hanya mencakup role Pengelola dan Tutor. |
| 2 | Apakah sisa sesi berkurang setelah presensi diverifikasi? | Terverifikasi | Paket dengan total 8 sesi tersisa 6 setelah 2 sesi terverifikasi. Sisa sesi tampaknya berkurang pada tahap verifikasi, bukan saat Tutor mengirim presensi. |
| 3 | Bagaimana mekanisme verifikasi presensi Admin? | Terverifikasi sebagian | Tutor mengirim laporan menjadi status `Menunggu`. Pengelola dapat mengubah laporan/verifikasi melalui halaman Presensi. Status terverifikasi kemudian dapat memengaruhi sisa sesi dan perhitungan honor. |
| 4 | Bagaimana status tagihan berubah setelah pembayaran? | Tampak konsisten | Contoh invoice berstatus `Lunas` disertai tanggal pelunasan dan status akhir `Selesai`. Alur operasional yang terlihat: dibuat → belum bayar → lunas → selesai. |
| 5 | Apakah honor dihitung otomatis berdasarkan tarif tutor per sesi? | Terverifikasi | Contoh tarif Rp75.000/sesi dengan 4 sesi menghasilkan Rp300.000. |
| 6 | Apakah edit dan hapus benar-benar menyimpan perubahan? | Belum diuji submit | Tombol dan form edit/hapus ditemukan, tetapi submit perubahan tidak dilakukan pada sesi eksplorasi awal. |
| 7 | Bagaimana pembayaran honor ditandai sudah dibayar? | Belum terverifikasi penuh | Rekap Tutor menampilkan status `Dibayar 17/10/2026` dan slip PDF. Tampilan pengelola untuk tindakan penandaan pembayaran belum dapat diakses pada sesi eksplorasi. |

## Endpoint yang Teramati

- `/api/students`
- `/api/tutors`
- `/api/packages/options`
- `/api/sessions`
- `/api/attendance`
- `/api/invoices`
- `/api/users`
- `/api/students/{id}`

## Teknologi dan Integrasi yang Terlihat

- Aplikasi berbasis web dengan navigasi SPA atau hash routing.
- Komunikasi data menggunakan API dengan pola REST.
- Status server ditampilkan sebagai terhubung.
- Versi antarmuka: **1.0 (Bitwize)**.

> Informasi ini berasal dari pengamatan antarmuka dan request aplikasi demo, bukan dari analisis source code repository.

## Perbandingan Akses Pengelola dan Tutor

| Fitur | Pengelola | Tutor |
|---|---|---|
| Dashboard operasional | ✅ | Terbatas pada dashboard Tutor |
| Kelola murid | ✅ | ❌ |
| Kelola tutor | ✅ | ❌ |
| Kelola mata pelajaran dan paket | ✅ | ❌ |
| Susun atau batalkan jadwal | ✅ | ❌ |
| Isi presensi dan laporan | ✅ | ✅ |
| Verifikasi presensi | ✅ | ❌ |
| Hitung rekap honor | ✅ | ❌ |
| Lihat dan unduh slip honor | ✅ | ✅ |
| Kelola pengguna | ✅ | ❌ |
| Kelola tagihan | ✅ | ❌ |

## Batasan Pengujian

- Eksplorasi dilakukan pada aplikasi demo yang sudah terautentikasi.
- Tidak ada halaman login atau mekanisme perpindahan role yang dapat diakses pada sesi tersebut.
- Role Murid/Wali belum diuji langsung.
- Pengujian perubahan data melalui submit edit/hapus belum dilakukan.
- Mekanisme pembayaran dan pencatatan honor sudah dibayar belum diuji hingga klik tindakan pembayaran.
- Kesimpulan yang bersifat dugaan harus divalidasi melalui hasil submit atau source code sebenarnya.

## Pertanyaan Pengujian Berikutnya

1. Halaman apa saja yang dapat diakses oleh role Murid/Wali?
2. Apakah murid dapat melihat jadwal, riwayat presensi, sisa sesi, dan tagihan?
3. Apakah pembayaran tagihan dapat dikonfirmasi langsung di aplikasi?
4. Apakah penghapusan data menggunakan konfirmasi dan menghapus relasi terkait secara aman?
5. Apakah perubahan data murid, tutor, paket, atau pengguna tersimpan tanpa refresh ulang?
6. Apakah verifikasi presensi dapat dibatalkan oleh Admin?
7. Apakah pembayaran honor dapat ditandai satu per satu atau dalam bentuk batch?
8. Apakah penghitungan ulang honor menghasilkan duplikasi untuk periode yang sama?
9. Bagaimana sistem menangani pembayaran honor yang masih pending atau dibatalkan?
10. Apakah hak akses API dibatasi berdasarkan role di backend?

## Catatan Pengembangan

Repository ini saat ini berisi inisialisasi README dan belum memiliki source code aplikasi yang dapat dianalisis. Analisis pada README ini merupakan dokumentasi hasil eksplorasi aplikasi demo, bukan hasil reverse engineering repository.
