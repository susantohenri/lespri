# User Journey Lengkap — lespri (Aplikasi Android untuk Pengelola)

Dokumen ini menjelaskan seluruh alur pengguna (user journey) dalam aplikasi **lespri**, yang hanya digunakan oleh **Pengelola Les/Admin**. Semua data tersimpan lokal di perangkat Android dan dapat diekspor/diimpor dalam bentuk CSV. Aplikasi dibuka langsung tanpa login; pengelola yang memegang perangkat dapat menggunakan seluruh fitur.

> Acuan utama rencana produk adalah [README.md](README.md). Jika ada perbedaan istilah atau status dengan dokumen ini, README.md yang berlaku.

---

## 0. Ringkasan Peran dan Akses

| Aspek | Detail |
|-------|--------|
| **Platform** | Android (mobile-first, offline-first) |
| **Pengguna aplikasi** | Hanya Pengelola Les/Admin |
| **Login** | Tidak ada; aplikasi dibuka langsung |
| **Cadangan data** | Export-Import CSV |
| **Role lain** | Tutor dan Orang tua/Murid tidak memiliki akun di aplikasi |
| **Model pendapatan** | Margin per pertemuan (tarif murid − honor tutor) |

---

## 1. Membuka Aplikasi dan Dashboard

**Aktor:** Pengelola Les  
**Tujuan:** Melihat ringkasan operasional dan keuangan hari ini.

1. Pengelola membuka aplikasi lespri di Android.
2. Aplikasi menampilkan layar **Dashboard** karena tidak ada login.
3. Ringkasan operasional ditampilkan:
   - Jumlah murid aktif dan tutor aktif.
   - Sesi hari ini, minggu ini, dan bulan ini.
   - Sesi yang belum diisi presensi atau menunggu verifikasi.
   - Sesi terverifikasi yang belum masuk tagihan.
   - Tutor dengan beban mengajar tinggi atau jadwal penuh.
4. Ringkasan keuangan ditampilkan:
   - Piutang orang tua (tagihan belum lunas).
   - Pendapatan diterima bulan ini.
   - Honor tutor terutang dan sudah dibayar.
   - Margin kotor bulan ini.
   - Biaya operasional dan laba bersih sederhana (*Fase 2*).
5. Peringatan otomatis muncul jika ada:
   - Konflik jadwal tutor atau murid.
   - Tagihan jatuh tempo atau menunggak.
   - Laporan sesi belum diverifikasi lebih dari 3 hari.
   - Honor tutor belum dibayar.
   - Backup terakhir lebih dari 7 hari.
   - Murid berisiko berhenti (jarang hadir, tagihan menunggak, tidak ada sesi baru).
6. Pengelola dapat melakukan aksi cepat: jadwalkan sesi, tambah murid, catat pembayaran, hitung honor tutor, atau export backup.

---

## 2. Mengelola Data Murid

**Aktor:** Pengelola Les  
**Tujuan:** Menyimpan dan memantau data murid les (termasuk alamat, telepon, dan catatan).

1. Pengelola memilih menu **Murid** dari navigasi bawah.
2. Layar menampilkan daftar murid dengan nama, jenjang, kelas, telepon, dan status.
3. Pengelola dapat:
   - Mencari murid berdasarkan nama atau telepon.
   - Filter berdasarkan status (Calon, Aktif, Cuti, Berhenti), jenjang, dan kelas.
   - Menambah murid baru: nama, tanggal lahir, jenjang, kelas, sekolah, alamat/lokasi belajar, telepon/WhatsApp, catatan (kebutuhan belajar, preferensi jadwal/tutor), status, dan tanggal pendaftaran.
   - Mengubah data murid yang sudah ada.
   - Melihat detail murid: biodata, alamat, telepon, penugasan tutor per mata pelajaran (beserta tarif dan honor per sesi), jadwal mendatang, riwayat pertemuan dan laporan belajar, tagihan, dan riwayat pembayaran.
   - Mengarsipkan murid. Data yang sudah memiliki transaksi tidak dihapus permanen; sistem menampilkan peringatan sebelum penghapusan.
4. Jika status murid diubah menjadi **Berhenti**, pengelola mencatat alasan berhenti.
5. Di halaman detail murid, pengelola dapat dengan cepat: jadwalkan sesi, buat tagihan, atau tugaskan tutor.
6. Setelah menyimpan murid baru, sistem menawarkan untuk membuat jadwal baru dengan murid yang baru saja diinput sudah terisi (*prefilled*). Pengelola dapat memilih untuk langsung melanjutkan ke penjadwalan sesi atau menunda.

---

## 3. Mengelola Data Tutor

**Aktor:** Pengelola Les  
**Tujuan:** Menyimpan data tutor, keahlian, dan ketersediaan.

1. Pengelola memilih menu **Tutor** dari navigasi bawah.
2. Layar menampilkan daftar tutor dengan nama, telepon, domisili, dan status.
3. Pengelola dapat:
   - Mencari dan filter tutor berdasarkan mata pelajaran, jenjang, area, dan status.
   - Menambah tutor baru: nama, telepon, catatan, pendidikan terakhir, pengalaman mengajar, domisili, area layanan, rekening bank, tanggal bergabung, dan status.
   - Mengubah data tutor yang sudah ada.
   - Mengelola kompetensi tutor per mata pelajaran dan jenjang.
   - Mengatur ketersediaan tutor: slot rutin mingguan (hari, jam mulai, jam selesai), tanggal libur/tidak tersedia (cuti, ujian, dsb.), serta batas beban mengajar per minggu (opsional).
   - Melihat detail tutor: kompetensi, penugasan aktif, jadwal mendatang, riwayat honor, dan riwayat pergantian.
   - Mengarsipkan tutor yang sudah tidak aktif (riwayat honor dan sesi tetap tersimpan).
4. Saat mencocokkan tutor, sistem menampilkan tutor yang kompeten, area terdekat dengan lokasi murid, memiliki slot kosong, dan beban mengajarnya masih wajar.

---

## 4. Mengelola Mata Pelajaran

**Aktor:** Pengelola Les  
**Tujuan:** Mengelola katalog mata pelajaran.

1. Pengelola memilih menu **Mata Pelajaran** dari bagian Lainnya.
2. Layar menampilkan katalog mata pelajaran dengan nama dan jenjang. Durasi tidak disimpan di katalog; formulir pembuatan jadwal memakai nilai default input yang dapat diubah.
3. Pengelola dapat menambah, mengubah, melihat detail, dan mengarsipkan mata pelajaran.
4. Pencarian berdasarkan nama mata pelajaran dan jenjang.
5. Mata pelajaran tidak memiliki tarif atau honor default; kedua nilai tersebut diisi saat membuat jadwal.

---

## 5. Penugasan Tutor

**Aktor:** Pengelola Les  
**Tujuan:** Menghubungkan murid, mata pelajaran, dan tutor dalam satu perjanjian kerja yang jelas.

1. Pengelola membuka menu penugasan untuk murid dan mata pelajaran tertentu.
2. Sistem menampilkan tutor yang kompeten, area terdekat, slot tersedia, dan beban mengajar.
3. Pengelola memilih tutor dan menetapkan siklus penagihan, tanggal mulai, tanggal selesai, serta catatan kesepakatan.
4. Tarif murid dan honor tutor **tidak** ditetapkan di sini; keduanya diisi saat pembuatan jadwal sesi.
5. Penugasan aktif muncul di detail murid dan detail tutor.
6. Satu murid dapat memiliki beberapa tutor untuk mata pelajaran berbeda.
7. Pergantian tutor dilakukan dengan menutup penugasan lama dan membuat penugasan baru (tidak mengubah riwayat), dengan alur:
   1. Pilih penugasan yang akan diakhiri.
   2. Isi alasan penggantian.
   3. Pilih tutor pengganti berdasarkan kompetensi, area, dan ketersediaan.
   4. Tentukan tanggal mulai berlaku penggantian.
   5. Sesi mendatang dialihkan ke tutor baru; sesi yang sudah selesai tetap menjadi tanggung jawab tutor lama.
   6. Riwayat pergantian tersimpan di detail murid dan detail tutor.

---

## 6. Menjadwalkan Sesi Les

**Aktor:** Pengelola Les  
**Tujuan:** Membuat jadwal pertemuan les dan mencatat kehadiran.

1. Pengelola memilih menu **Jadwal** dari navigasi bawah.
2. Tampilan default adalah agenda harian; pengelola dapat beralih ke tampilan mingguan atau daftar sesi.
3. Pengelola dapat memfilter sesi berdasarkan tanggal, tutor, murid, mata pelajaran, dan status.
4. Untuk membuat sesi baru:
   - Pilih murid dan mata pelajaran. Tutor boleh dipilih dari penugasan aktif atau tutor pengganti, atau dikosongkan untuk diisi nanti.
   - Tentukan hari, jam, dan durasi (dalam menit); durasi sudah terisi nilai default (misalnya 60 menit) dan dapat diubah.
   - Masukkan lokasi belajar, tarif yang dibayar murid per sesi, dan honor yang diberikan tutor per sesi.
   - Untuk jadwal rutin, pengelola mengisi pola jadwal berulang (hari, jam, frekuensi, sampai tanggal tertentu) dan sistem menghasilkan beberapa sesi sekaligus.
   - Sistem mendeteksi konflik jadwal tutor dan murid; jika ada konflik, pengelola dapat memilih waktu lain atau memberikan alasan override.
   - Sistem memperingatkan jika sesi berada di luar slot ketersediaan tutor.
5. Sesi disimpan dengan status **Dijadwalkan** dan muncul di dashboard serta agenda harian.
6. Pengelola dapat mengubah jadwal (dengan catatan alasan perubahan), membatalkan, atau mengganti tutor pada sesi tertentu.

---

## 7. Presensi dan Verifikasi Laporan Belajar

**Aktor:** Pengelola Les  
**Tujuan:** Memastikan laporan belajar telah diverifikasi sebelum dihitung sebagai honor dan ditagihkan.

1. Pengelola membuka menu **Jadwal**, lalu pilih sesi yang akan diisi presensinya.
2. Karena tutor tidak memiliki akun, pengelola mengisi laporan berdasarkan informasi dari tutor (WhatsApp, buku, atau form manual).
3. Pengelola mencatat:
   - Kehadiran tutor dan murid.
   - Jam mulai dan jam selesai aktual.
   - Materi/topik yang diajarkan.
   - Pekerjaan rumah atau tugas (opsional).
   - Catatan evaluasi belajar.
4. Jika tutor pengganti yang mengajar, tutor tersebut dicatat pada sesi; honor mengikuti tutor yang benar-benar mengajar.
5. Pengelola memverifikasi laporan; status verifikasi bergerak dari **Belum Diisi → Menunggu Verifikasi → Terverifikasi** (atau **Perlu Revisi** bila laporan belum lengkap).
6. Setelah diverifikasi:
   - Status sesi berubah menjadi **Selesai**.
   - Sesi menjadi layak ditagihkan (*billable*).
   - Sesi masuk ke dasar perhitungan honor tutor.
   - Sesi tidak dapat diverifikasi dua kali.
7. Jika sesi batal atau tidak hadir, secara default tidak menghasilkan honor dan tidak masuk tagihan (kebijakan khusus dapat diaktifkan dengan alasan tercatat). Status **Tidak Hadir** tetap mencatat pihak yang tidak hadir (tutor atau murid).

---

## 8. Siklus Penagihan dan Tagihan Murid

**Aktor:** Pengelola Les  
**Tujuan:** Menagih orang tua berdasarkan sesi yang telah diverifikasi.

1. Pengelola membuka menu **Keuangan**, lalu pilih **Sesi siap ditagih**.
2. Sistem menampilkan daftar sesi terverifikasi yang belum masuk tagihan.
3. Pengelola memilih siklus penagihan: per sesi, mingguan, bulanan, atau manual.
4. Sistem menghitung subtotal dari tarif sesi dan total tagihan setelah diskon/penyesuaian.
5. Pengelola menerbitkan invoice (tagihan) dengan nomor invoice, murid, jenis tagihan, periode layanan, tanggal terbit, jatuh tempo, dan total.
6. Status tagihan: **Belum Bayar**, **Sebagian**, **Lunas**, atau **Batal**.
7. Satu sesi hanya boleh masuk ke satu tagihan aktif. Jika tagihan dibatalkan sebelum ada pembayaran, sesi dilepas agar dapat ditagih ulang.
8. Perubahan tarif hanya berlaku untuk sesi baru; sesi dan tagihan yang sudah ada tidak berubah.

---

## 9. Pencatatan Pembayaran Murid

**Aktor:** Pengelola Les  
**Tujuan:** Mencatat penerimaan pembayaran dari orang tua/murid.

1. Pengelola membuka menu **Keuangan**, lalu pilih **Tagihan dan pembayaran murid**.
2. Pilih tagihan yang ingin dicatat pembayarannya.
3. Masukkan: tanggal, nominal, metode (tunai/transfer), nomor referensi, dan catatan.
4. Sistem mendukung pembayaran cicilan; status **Sebagian** muncul jika sudah ada pembayaran tetapi belum menutup total.
5. Setelah seluruh total dibayar, status berubah menjadi **Lunas**.
6. Pembayaran yang sudah tercatat tidak dihapus; koreksi dilakukan dengan penyesuaian yang tercatat.
7. Pengelola dapat melihat daftar tagihan jatuh tempo dan aging piutang untuk menentukan prioritas penagihan.
8. Tagihan hanya dapat dibatalkan dengan alasan selama belum ada pembayaran.
9. Kwitansi sederhana dapat dibagikan melalui share sheet Android (*Fase 2*).

---

## 10. Perhitungan dan Pembayaran Honor Tutor

**Aktor:** Pengelola Les  
**Tujuan:** Menghitung dan membayar honor tutor secara adil, transparan, dan tidak berulang.

1. Pengelola memilih menu **Keuangan**, lalu pilih **Honor dan pembayaran tutor**.
2. Pilih tutor dan periode (tanggal awal sampai akhir).
3. Sistem menampilkan sesi terverifikasi yang belum masuk rekap.
4. Sistem menghitung honor:
   - `jumlah_sesi_terverifikasi × honor_tutor_per_sesi`.
5. Pengelola dapat menambahkan bonus/potongan jika perlu.
6. Pengelola menyetujui rekap; status rekap: **Draft → Disetujui → Dibayar**.
7. Setelah honor dibayar, rekap dikunci dan sesi tidak dapat dihitung lagi. Koreksi setelah pembayaran dicatat sebagai penyesuaian pada periode berikutnya.
8. Rekap menampilkan rincian per sesi: tanggal, murid, mata pelajaran, tarif murid, dan honor tutor.
9. Data rekening tutor ditampilkan pada layar pembayaran; pembayaran mencatat tanggal, metode, referensi, dan status.

---

## 11. Biaya Operasional dan Laba Rugi (Fase 2)

**Aktor:** Pengelola Les  
**Tujuan:** Mencatat biaya operasional dan melihat profitabilitas.

1. Pengelola memilih menu **Keuangan**, lalu pilih **Biaya operasional**.
2. Catat biaya manual: tanggal, kategori, nominal, deskripsi, dan lampiran opsional.
3. Kategori biaya yang disediakan: administrasi, customer service, operasional dan komunikasi, penggantian tutor, materi pembelajaran, dan biaya lain-lain.
4. Honor tutor **tidak dicatat ulang** sebagai biaya operasional (diambil otomatis dari modul honor untuk mencegah double counting).
5. Lihat laporan laba rugi sederhana per bulan, termasuk perbandingan dengan bulan sebelumnya, dengan ringkasan unit economics:
   - Jumlah murid aktif.
   - Jumlah sesi terverifikasi.
   - Rata-rata sesi per murid.
   - Rata-rata margin per sesi.
   - Margin kotor.
   - Biaya operasional.
   - Laba bersih.
6. Lihat dua sudut pandang: basis akrual (operasional) dan basis kas.
7. Laporan ini adalah laporan operasional sederhana, bukan laporan akuntansi pajak.

---

## 12. Laporan (Fase 2)

**Aktor:** Pengelola Les  
**Tujuan:** Melihat rekap operasional, keuangan, dan kinerja tutor.

1. Pengelola memilih menu **Laporan** dari bagian Lainnya.
2. Laporan operasional: rekap sesi per periode, tutor, murid, dan mata pelajaran; tingkat kehadiran dan pembatalan; beban mengajar tutor; sesi yang belum diverifikasi.
3. Laporan keuangan: piutang dan aging tagihan, nilai sesi terverifikasi yang belum ditagih, pendapatan diterima, honor terutang dan dibayar, biaya operasional per kategori, margin per murid/mapel/tutor, laba rugi bulanan.
4. Laporan kinerja tutor: jumlah sesi terverifikasi, tingkat kehadiran dan keterlambatan, kecepatan penyampaian laporan, riwayat pergantian.
5. Output: tampilan ringkas di aplikasi, export laporan ke CSV, atau ringkasan teks yang dapat dibagikan (*Fase 3*).

---

## 13. Export-Import Data CSV

**Aktor:** Pengelola Les  
**Tujuan:** Membuat cadangan data lokal atau memindahkan data ke perangkat lain.

1. Pengelola memilih menu **Export-Import CSV** dari bagian Lainnya.
2. Untuk **Export**:
   - Sistem menghasilkan arsip backup berisi satu file CSV per entitas (murid, tutor, kompetensi_tutor, ketersediaan_tutor, mata_pelajaran, riwayat_tarif, penugasan, sesi, presensi, tagihan, detail_tagihan, pembayaran_tagihan, rekap_honor, detail_honor, biaya_operasional, pengaturan).
   - File disertakan `metadata.csv` dengan versi skema, versi aplikasi, waktu export, jumlah baris, dan checksum.
   - File dibungkus dalam satu ZIP atau folder backup agar relasi antar entitas tetap utuh.
   - Format CSV: UTF-8, pemisah koma, tanggal ISO 8601, angka Rupiah tanpa desimal, teks di-escape dengan benar.
   - Backup dapat disimpan ke penyimpanan perangkat atau dibagikan ke aplikasi lain.
3. Untuk **Import**:
   - Pilih file backup dari penyimpanan perangkat.
   - Sistem menampilkan pratinjau: jumlah data, versi, dan potensi masalah.
   - Sistem memvalidasi struktur kolom dan versi skema, nilai wajib, format tanggal/angka, duplikasi ID, integritas relasi, dan nilai status yang tidak dikenal.
   - Pilih mode: **Gabung** (tambah data baru, lewati atau perbarui data yang sama) atau **Restore** (ganti seluruh database setelah konfirmasi dan backup otomatis).
   - Import dijalankan dalam satu transaksi; jika gagal, database tidak berubah.
   - Hasil import menampilkan ringkasan berhasil/gagal beserta file laporan error jika ada.
4. Setelah import, dashboard dan seluruh relasi dihitung ulang.
5. Keamanan: file backup mengandung data pribadi sehingga harus disimpan di lokasi aman; sistem memperingatkan jika file tidak dikenal atau versi tidak cocok, serta menyaring sel CSV yang berpotensi menjadi formula berbahaya.

---

## 14. Pengaturan Aplikasi

**Aktor:** Pengelola Les  
**Tujuan:** Mengonfigurasi preferensi aplikasi dan keamanan.

1. Pengelola memilih menu **Pengaturan** dari bagian Lainnya.
2. Pengelola dapat mengatur:
   - Jatuh tempo tagihan default (misalnya 7 hari).
   - Pengingat backup.
   - Preferensi tampilan tanggal dan mata uang (IDR).
   - Reset data dengan konfirmasi ganda dan backup otomatis.
   - Informasi versi aplikasi dan skema database.

---

## 15. Reset Data

**Aktor:** Pengelola Les  
**Tujuan:** Mengosongkan seluruh data aplikasi ke kondisi awal, setelah membuat cadangan CSV lengkap lebih dulu.

1. Pengelola membuka **Pengaturan**, lalu memilih **Reset data**.
2. Sistem mengekspor seluruh data ke arsip ZIP berisi CSV (murid, tutor, penugasan, sesi, presensi, tagihan, pembayaran, rekap honor, biaya operasional, pengaturan, dan entitas lainnya). Pengelola mengunduh file tersebut.
3. Pengelola menyimpan file ZIP ke penyimpanan perangkat atau membagikannya ke aplikasi lain (Google Drive, email, dll.). Tombol lanjut baru aktif setelah backup tersedia.
4. Sistem menampilkan peringatan bahwa data akan dihapus permanen. Pengelola mengetik kata konfirmasi (misalnya "RESET") atau menekan konfirmasi dua kali.
5. Setelah dikonfirmasi, semua murid, tutor, mata pelajaran, penugasan, sesi, presensi, tagihan, pembayaran, rekap honor, dan biaya operasional dihapus; pengaturan kembali ke default dan nomor urut ID direset.
6. Aplikasi kembali ke kondisi kosong siap digunakan. Reset tidak dapat dibatalkan; tanpa file backup, data tidak dapat dipulihkan.

---

## 16. Alur Operasional End-to-End (Siklus Bulanan)

**Aktor:** Pengelola Les  
**Tujuan:** Menyelesaikan satu siklus operasional bulanan tanpa spreadsheet.

1. **Registrasi murid:** Tambah data murid (nama, tanggal lahir, jenjang, kelas, sekolah, alamat, telepon, catatan, status), catat mata pelajaran yang diminati, preferensi jadwal, dan siklus penagihan yang diinginkan. Sistem menawarkan penjadwalan sesi dengan murid sudah terisi (*prefilled*).
2. **Penugasan tutor:** Pilih tutor berdasarkan kompetensi, area, ketersediaan, dan beban mengajar; tetapkan siklus penagihan serta tanggal mulai/selesai. Tarif dan honor ditetapkan saat pembuatan jadwal.
3. **Penjadwalan sesi:** Buat jadwal sesi tunggal atau berulang, isi tarif murid dan honor tutor; sistem mendeteksi konflik dan memeriksa ketersediaan tutor.
4. **Pelaksanaan dan verifikasi:** Sesi berlangsung di rumah murid; tutor menyampaikan laporan secara manual, pengelola mengisi presensi dan memverifikasi laporan.
5. **Penagihan dan pembayaran murid:** Buat tagihan dari sesi terverifikasi; catat pembayaran orang tua (termasuk cicilan).
6. **Perhitungan dan pembayaran honor:** Hitung honor tutor per periode; bayar honor dan kunci rekap.
7. **Pergantian tutor (bila perlu):** Akhiri penugasan dengan alasan, pilih tutor pengganti, alihkan sesi mendatang; sesi selesai tetap dihitung untuk tutor lama.
8. **Tutup bulan:** Periksa sesi belum diverifikasi, tagihan belum lunas, hitung honor, catat biaya operasional, lihat laporan laba rugi dan margin, lalu export backup CSV dan simpan di penyimpanan terpisah.

---

## 17. Status Utama dalam Aplikasi

| Entitas | Status |
|---------|--------|
| Murid | Calon, Aktif, Cuti, Berhenti |
| Tutor | Aktif, Nonaktif |
| Penugasan | Aktif, Selesai, Diganti |
| Sesi | Dijadwalkan, Selesai, Dibatalkan, Tidak Hadir |
| Verifikasi | Belum Diisi, Menunggu Verifikasi, Terverifikasi, Perlu Revisi |
| Tagihan | Belum Bayar, Sebagian, Lunas, Batal |
| Rekap honor | Draft, Disetujui, Dibayar |

Catatan: status **Tidak Hadir** pada sesi tetap mencatat pihak yang tidak hadir (tutor atau murid) di data presensi.

---

## 18. Navigasi Aplikasi

```
Bottom Navigation
├─ Dashboard
├─ Murid
│  └─ Detail Murid
│     ├─ Penugasan dan sesi
│     ├─ Riwayat sesi
│     ├─ Tagihan dan pembayaran
├─ Tutor
│  └─ Detail Tutor
│     ├─ Kompetensi
│     ├─ Ketersediaan
│     ├─ Penugasan aktif
│     ├─ Riwayat honor
├─ Jadwal
│  └─ Detail Sesi
│     ├─ Presensi dan laporan
│     ├─ Verifikasi
│     ├─ Ubah jadwal
│     ├─ Batalkan sesi
│     └─ Ganti tutor
├─ Keuangan
│  ├─ Sesi siap ditagih
│  ├─ Tagihan dan pembayaran murid
│  ├─ Honor dan pembayaran tutor
│  ├─ Biaya operasional
│  └─ Laba rugi
└─ Lainnya
   ├─ Mata pelajaran
   ├─ Laporan
   ├─ Export-import CSV
   └─ Pengaturan
      └─ Reset data
```

---

## 19. Kriteria Keberhasilan Produk

- Pengelola dapat menyelesaikan satu bulan operasional penuh di aplikasi.
- Seluruh sesi memiliki status kehadiran dan verifikasi yang jelas.
- Tidak ada sesi yang ditagih lebih dari sekali.
- Tidak ada sesi yang dihitung honor lebih dari sekali.
- Piutang orang tua dan honor terutang dapat dilihat kapan saja.
- Margin per sesi, per murid, per mata pelajaran, dan per tutor dapat dihitung.
- Laporan laba rugi sederhana tersedia setiap bulan.
- Jadwal bentrok dapat dideteksi sebelum sesi disimpan.
- Export CSV menghasilkan backup lengkap dan import dapat memulihkannya.
- Aplikasi tetap dapat digunakan tanpa koneksi internet.
