# User Journey Lengkap — lespri (Aplikasi Android untuk Pengelola)

Dokumen ini menjelaskan seluruh alur pengguna (user journey) dalam aplikasi **lespri**, yang hanya digunakan oleh **Pengelola Les/Admin**. Semua data inti tersimpan lokal di perangkat Android dan dapat diekspor/diimpor dalam bentuk CSV. Untuk onboarding dari spreadsheet, tersedia import Excel berbantuan AI yang bersifat opsional. Aplikasi dibuka langsung tanpa login; pengelola yang memegang perangkat dapat menggunakan seluruh fitur.

> Acuan utama rencana produk adalah [README.md](README.md). Jika ada perbedaan istilah atau status dengan dokumen ini, README.md yang berlaku. Rincian menu **Keuangan** ada di [KEUANGAN.md](KEUANGAN.md).

---

## 0. Ringkasan Peran dan Akses

| Aspek                 | Detail                                                    |
| --------------------- | --------------------------------------------------------- |
| **Platform**          | Android (mobile-first, offline-first)                     |
| **Pengguna aplikasi** | Hanya Pengelola Les/Admin                                 |
| **Login**             | Tidak ada; aplikasi dibuka langsung                       |
| **Cadangan data**     | Export-Import Data (CSV dan Excel)                        |
| **Role lain**         | Tutor dan Orang tua/Murid tidak memiliki akun di aplikasi |
| **Model pendapatan**  | Margin per pertemuan (tarif murid − honor tutor)          |

---

## 1. Membuka Aplikasi dan Dashboard

**Aktor:** Pengelola Les  
**Tujuan:** Melihat apa yang perlu dikerjakan hari ini dan masalah uang yang mendesak.

1. Pengelola membuka aplikasi lespri di Android.
2. Aplikasi menampilkan layar **Dashboard** karena tidak ada login.
3. **Aksi Cepat** tampil paling atas: buat jadwal, tambah murid, catat pembayaran, bayar honor tutor, dan export backup.
4. **Jadwal Hari Ini** ditampilkan di bawahnya: daftar jadwal hari ini (jam, murid, **nama tutor**, mapel, status) dengan aksi langsung untuk mengisi presensi setelah sesi berakhir, menonaktifkan jadwal, atau tombol **Kirim pengingat WA** yang membuka WhatsApp tutor dengan pesan pengingat siap kirim. Jika jadwal belum memiliki tutor, tampil **Belum ada tutor**.
5. **Perlu Ditindaklanjuti** ditampilkan sebagai tiga angka ringkas yang masing-masing menaut ke daftar kerjanya:
   - Sesi terlaksana (jadwal memiliki presensi) yang belum ditagihkan → buat tagihan.
   - Tagihan belum lunas (total piutang) → catat pembayaran / kirim tagihan.
   - Honor tutor terutang (sesi terlaksana yang belum dibayar honor-nya) → bayar honor.
6. **Peringatan Dasar** muncul jika ada, dan setiap peringatan memiliki CTA yang dapat diklik:
   - Jadwal lewat lebih dari 3 hari yang masih **Aktif** dan belum memiliki presensi (belum diisi presensi atau belum dinonaktifkan) → CTA **Lihat Jadwal**.
   - Backup terakhir lebih dari 7 hari → CTA **Export Backup**.
7. Teks **Belum ada data?** hanya tampil lewat deteksi otomatis saat database benar-benar kosong (bukan karena satu daftar kosong). Saat itu Dashboard menampilkan ajakan **Impor dari spreadsheet** yang membuka alur Import Excel (AI), di samping pilihan menambah data manual.


---

## 2. Mengelola Data Murid

**Aktor:** Pengelola Les  
**Tujuan:** Menyimpan dan memantau data murid les (termasuk alamat, telepon, dan catatan).

1. Pengelola memilih menu **Murid** dari navigasi bawah.
2. Layar menampilkan daftar murid dengan nama, jenjang, kelas, telepon, dan status.
3. Pengelola dapat:
   - Mencari murid berdasarkan nama atau telepon.
   - Filter berdasarkan status (Aktif, Nonaktif), jenjang, dan kelas.
   - Menambah murid baru: nama, jenjang, kelas, alamat/lokasi belajar, telepon/WhatsApp, dan catatan (kebutuhan belajar, preferensi jadwal/tutor). Form Tambah/Ubah Murid **tidak menampilkan input status**.
   - Mengubah data murid yang sudah ada (tanpa input status).
   - Melihat detail murid: biodata, alamat, telepon, daftar jadwal per mata pelajaran (beserta tutor, tarif, dan honor per pertemuan), jadwal mendatang, riwayat pertemuan dan catatan pertemuan, tagihan, dan riwayat pembayaran.
   - Hapus murid: jika belum memiliki relasi, data di-hard delete permanen; jika masih memiliki relasi transaksi, data di-soft-delete (arsip) dan tetap tersimpan.
4. Murid baru otomatis berstatus **Aktif**. Status hanya diubah lewat aksi eksplisit **Nonaktifkan** atau **Aktifkan** pada detail/daftar murid. Jika status murid diubah menjadi **Nonaktif**, semua jadwal milik murid tersebut ikut menjadi **Nonaktif**. Menonaktifkan jadwal tidak mengubah status murid. Saat murid diaktifkan kembali, jadwal tetap **Nonaktif** dan dapat diaktifkan manual selama murid berstatus **Aktif**.
5. Di halaman detail murid, pengelola dapat dengan cepat: **Buat Jadwal**, **Buat Tagihan**, atau **Atur Tutor** (label ini menggantikan **Atur Jadwal**).
6. Setelah data murid baru disimpan, aplikasi langsung menampilkan halaman detail murid tersebut. Tidak ada tawaran atau perpindahan otomatis ke pembuatan jadwal.

**Data master jenjang:** jenjang pada data murid dan kompetensi tutor dipilih dari data master hasil seeder yang berisi SD, SMP, dan SMA. Jenjang tidak memiliki menu pengelolaan, status, atau aksi hapus.

---

## 3. Mengelola Data Tutor

**Aktor:** Pengelola Les  
**Tujuan:** Menyimpan data tutor, keahlian, dan ketersediaan.

1. Pengelola memilih menu **Tutor** dari navigasi bawah.
2. Layar menampilkan daftar tutor dengan nama, telepon, domisili, dan status.
3. Pengelola dapat:
   - Mencari dan filter tutor berdasarkan mata pelajaran, jenjang, dan status (tidak ada filter domisili).
   - Menambah tutor baru: nama, telepon, catatan, domisili, rekening bank, dan status.
   - Mengubah data tutor yang sudah ada.
   - Mengelola kompetensi tutor per mata pelajaran dan jenjang. Bila mapel yang akan dipilih belum ada, gunakan aksi **+ Tambah mata pelajaran** di pemilih mapel: isi form ringkas berisi Nama, lalu setelah disimpan pengguna kembali ke form kompetensi dengan tutor dan mapel baru sudah terpilih.
   - Mengatur ketersediaan tutor: slot rutin mingguan (hari, jam mulai, jam selesai).
   - Melihat detail tutor: kompetensi, ketersediaan, jadwal mendatang, riwayat honor, dan tabel **Jadwal cocok diassign** dengan tombol **Assign**.
   - Menekan **Bayar honor** dari detail tutor untuk membuka halaman pembayaran dengan tutor tersebut sudah terpilih (prefilled).
   - Hapus tutor yang sudah tidak aktif: tanpa relasi di-hard delete; dengan relasi di-soft-delete (arsip) sehingga riwayat honor dan jadwal tetap tersimpan.
4. Saat mencocokkan tutor, sistem menampilkan tutor yang kompeten, domisili yang cocok dengan lokasi murid, dan memiliki slot kosong. Tabel **Jadwal cocok diassign** menyatu di halaman Detail Tutor; tidak ada layar atau menu terpisah.
5. Di halaman detail tutor, tabel **Jadwal cocok diassign** menampilkan jadwal mendatang berstatus **Aktif** yang belum memiliki tutor dan lolos syarat wajib: tutor aktif, kompetensi mapel dan jenjang cocok, slot ketersediaan mencakup tanggal, jam mulai, dan jam selesai jadwal, serta tidak bentrok dengan jadwal tutor lain.
6. Setiap baris tabel menampilkan tanggal, jam mulai, jam selesai, murid, mapel, lokasi, alasan kecocokan, skor, dan tombol **Assign**. Baris diurutkan dari skor tertinggi, lalu waktu jadwal terdekat.
7. Skor kecocokan: 100 untuk semua jadwal yang lolos syarat wajib, ditambah 20 jika domisili tutor cocok secara teks dengan lokasi/alamat murid. Domisili bukan syarat wajib karena teks alamat bebas dan aplikasi tidak memakai peta.
8. Pengelola menekan **Assign** dan mengonfirmasi. Sistem memeriksa ulang syarat wajib; jika masih valid, tutor disimpan pada jadwal, baris hilang dari tabel, dan jadwal muncul di **Jadwal mendatang** tutor. Jika tidak lagi valid, sistem menampilkan alasan dan memperbarui daftar.

---

## 4. Mengelola Mata Pelajaran

**Aktor:** Pengelola Les  
**Tujuan:** Mengelola katalog mata pelajaran.

1. Pengelola membuka menu overflow **⋮** di pojok kanan atas, lalu memilih **Mata Pelajaran**.
2. Layar menampilkan katalog mata pelajaran dengan nama. Formulir pembuatan jadwal meminta jam mulai dan jam selesai secara langsung, tanpa durasi default.
3. Pengelola dapat menambah, mengubah, melihat detail, dan menghapus mata pelajaran. Mata pelajaran tidak memiliki status maupun jenjang; mapel tanpa relasi di-hard delete permanen, sedangkan mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus (baik hard maupun soft delete).
4. Pencarian berdasarkan nama mata pelajaran.
5. Mata pelajaran juga dapat ditambahkan langsung dari form Kompetensi Tutor maupun form buat/ubah Jadwal melalui aksi **+ Tambah mata pelajaran** pada pemilih mapel. Form ringkas hanya meminta Nama; nama yang sama persis tidak dibuat ulang, dan nama yang mirip ditampilkan lebih dulu. Setelah disimpan, pengguna kembali ke form asal dengan mapel baru sudah terpilih dan isian lainnya tetap.
6. Mata pelajaran tidak memiliki tarif atau honor default; kedua nilai tersebut diisi saat membuat jadwal.

---

## 5. Menjadwalkan Les

**Aktor:** Pengelola Les  
**Tujuan:** Membuat dan mengelola jadwal pertemuan les.

1. Pengelola memilih menu **Jadwal** dari navigasi bawah.
2. Tampilan default adalah agenda harian; pengelola dapat beralih ke tampilan mingguan atau daftar jadwal.
3. Pengelola dapat memfilter jadwal berdasarkan tanggal, tutor, murid, mata pelajaran, dan status.
4. Untuk membuat jadwal baru:
   - Pilih murid dan mata pelajaran. Bila mapel belum ada, gunakan aksi **+ Tambah mata pelajaran** pada pemilih mapel; setelah disimpan, isian jadwal tetap dan mapel baru langsung terpilih.
   - Pilih **Tanggal** lewat kontrol pemilihan hari (menampilkan nama hari dan tanggal konkret, misalnya Senin, 15 Juni 2026), bukan input tanggal mentah. Nilai yang disimpan tetap tanggal ISO 8601; hari hasil pilihan dipakai untuk mencocokkan ketersediaan tutor. Lalu tentukan jam mulai dan jam selesai (jam dan menit).
   - Pilih tutor dari data tutor atau kosongkan untuk diisi nanti. Semua tutor aktif tetap tampil; tutor yang ketersediaannya tidak mencakup hari/tanggal, jam mulai, dan jam selesai jadwal tampil nonaktif (disabled) dengan keterangan **Tidak tersedia pada waktu ini** dan tidak dapat dipilih. Status ini dihitung ulang saat tanggal, jam mulai, atau jam selesai berubah.
   - Isi **Lokasi Belajar** berupa teks bebas dengan default alamat rumah murid (dapat diubah), lalu masukkan tarif yang dibayar murid per pertemuan dan honor yang diberikan tutor per pertemuan.
   - Sistem mendeteksi konflik jadwal tutor dan murid; jika terjadi bentrok, pengelola dapat memilih waktu lain atau memberikan alasan override.
   - Jika tutor sudah dipilih lalu waktu diubah sehingga tidak cocok, sistem menolak menyimpan dan menampilkan pesan **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.** Ketidakcocokan ketersediaan tidak dapat di-override.
5. Jadwal disimpan dengan status **Aktif** dan muncul di agenda harian, daftar jadwal, dan detail murid; jadwal untuk hari ini tampil di dashboard. Jadwal yang belum memiliki tutor muncul di tabel **Jadwal cocok diassign** pada detail tutor yang memenuhi kriteria.
6. Pengelola dapat mengubah jadwal (dengan catatan alasan perubahan), menonaktifkan/mengaktifkan jadwal, mengganti tutor, atau menghapus jadwal tertentu (hard delete jika tanpa relasi, soft delete jika masih dirujuk). Menonaktifkan jadwal tidak mengubah status murid. Saat mengubah jadwal, perubahan tanggal/jam mulai/jam selesai divalidasi terhadap ketersediaan tutor terpilih; jika tidak cocok, penyimpanan ditolak dan pengelola harus mengubah waktu atau memilih tutor lain. Saat mengganti tutor, tutor yang tidak tersedia pada waktu jadwal tampil disabled.

**Pengingat WhatsApp setelah jadwal disimpan:**

- Sistem menjadwalkan dua pengingat lokal: 30 menit sebelum jam mulai dan saat jam selesai.
- Pengingat hanya dibuat untuk jadwal **Aktif** dengan tutor dan nomor WhatsApp valid. Nomor dinormalisasi ke format `62...`.
- Notifikasi berisi pesan yang sudah dirender dengan aksi **Chat tutor** ke `wa.me` beserta pesan siap kirim, serta aksi **Salin pesan**.
- Template default diisi seeder dan dapat diubah di menu **Pesan WhatsApp** (item overflow tersendiri). Aplikasi tidak mengirim pesan otomatis.
- Jika notifikasi tertutup atau terlewat, pengelola dapat menekan tombol **Kirim pengingat WA** pada jadwal hari ini di Dashboard. Tombol membuka `wa.me` tutor dengan template pengingat 30 menit yang sudah dirender beserta jam mulai, dan tetap aman dipakai kapan pun pada hari jadwal.
- Tombol **Kirim pengingat WA** hanya aktif untuk jadwal **Aktif** dengan tutor dan nomor WhatsApp valid; jika tidak, tombol disabled dengan alasan. Tombol ini tidak mengubah jadwal pengingat otomatis.
- Pengingat dijadwalkan ulang saat jadwal diubah, tutor diganti, jadwal dinonaktifkan, atau dihapus. Jika jadwal dibuat kurang dari 30 menit sebelum mulai, pengingat pertama dilewati. Pengingat dijadwalkan lewat WorkManager sehingga dapat muncul saat aplikasi tidak dibuka, selama izin notifikasi Android aktif dan aplikasi tidak di-force-stop.

---

## 6. Presensi dan Catatan Pertemuan

**Aktor:** Pengelola Les  
**Tujuan:** Mencatat presensi sesi yang terselenggara dan Catatan pertemuan sebagai dasar tagihan dan honor.

1. Presensi hanya diisi setelah sesi berakhir. Sebelum waktu selesai jadwal terlewati, aksi isi presensi belum tersedia.
2. Pengelola membuka menu **Jadwal**, lalu memilih jadwal yang sudah berakhir dan terselenggara.
3. Karena tutor tidak memiliki akun, pengelola mengisi presensi berdasarkan informasi dari tutor (WhatsApp, buku, atau form manual).
4. Pengelola mencatat:
   - Jam mulai dan jam selesai aktual.
   - Catatan pertemuan (opsional), misalnya materi/topik, pekerjaan rumah/tugas, atau evaluasi belajar.
5. Jika tutor pengganti yang mengajar, tutor tersebut dicatat pada jadwal; honor mengikuti tutor yang benar-benar mengajar.
6. Setelah presensi disimpan:
   - Sesi tercatat sebagai terlaksana; status jadwal tetap **Aktif/Nonaktif**.
   - Jadwal menjadi layak ditagihkan (*billable*).
   - Jadwal masuk ke dasar perhitungan honor tutor.
7. Jika sesi tidak terselenggara, presensi tidak diisi. Pengelola dapat menonaktifkan jadwal agar tidak muncul di agenda aktif. Tidak ada status batal atau tidak hadir pada jadwal.
8. Secara default, sesi tanpa presensi tidak menghasilkan honor dan tidak masuk tagihan.

---

## 7. Pembuatan Tagihan

**Aktor:** Pengelola Les  
**Tujuan:** Menagih orang tua berdasarkan sesi yang telah terlaksana.

1. Pengelola membuka menu **Keuangan**, lalu pilih **Buat Tagihan**.
2. Pengelola memilih murid. Satu tagihan hanya untuk satu murid.
3. Pengelola dapat mengatur filter **Sejak** dan **Sampai** (opsional).
4. Sistem menampilkan jadwal murid tersebut yang memiliki presensi dan belum masuk tagihan.
5. Pengelola memilih satu atau beberapa sesi.
6. Sistem menghitung subtotal dari tarif jadwal; total tagihan sama dengan subtotal (tanpa diskon atau penyesuaian).
7. Sistem mengisi periode tagihan dari tanggal absen pertama dan terakhir; nomor invoice dan `created_at` dibuat otomatis.
8. Tagihan tidak memiliki field status; status bayar diturunkan dari record pembayaran: **Belum Bayar** (belum ada pembayaran), **Sebagian** (total pembayaran < total tagihan), atau **Lunas** (total pembayaran ≥ total tagihan).
9. Satu jadwal hanya boleh masuk ke satu tagihan.
10. Perubahan tarif hanya berlaku untuk jadwal baru; jadwal dan tagihan yang sudah ada tidak berubah.
11. Pengelola dapat mengirim tagihan lewat tombol **Kirim tagihan WA**; aplikasi membuka WhatsApp murid dengan template tagihan yang sudah dirender.

---

## 8. Pencatatan Pembayaran Murid

**Aktor:** Pengelola Les  
**Tujuan:** Mencatat penerimaan pembayaran dari orang tua/murid.

1. Pengelola membuka menu **Keuangan**, lalu pilih **Tagihan Murid**.
2. Pilih tagihan yang ingin dicatat pembayarannya.
3. Masukkan: tanggal, nominal, dan catatan.
4. Sistem mendukung pembayaran cicilan; status tampilan **Sebagian** diturunkan dari record pembayaran bila total pembayaran belum menutup total tagihan.
5. Setelah seluruh total dibayar, status tampilan otomatis menjadi **Lunas** berdasarkan record pembayaran.
6. **Pembayaran yang sudah tercatat tidak dapat dihapus.** Alasannya: menjaga jejak audit penerimaan uang, akuntabilitas setelah konfirmasi pembayaran mungkin sudah dikirim ke murid/wali, status turunan dihitung dari seluruh record pembayaran, dan mencegah penghapusan bukti selisih kas. Halaman detail tagihan menampilkan teks bantuan berisi alasan ini dan tombol **Catat pembayaran koreksi**.
7. **Wayout salah input:** pengelola menekan **Catat pembayaran koreksi**, mengisi nominal koreksi, tanggal, dan catatan alasan (misalnya "koreksi salah input nominal"), lalu menyimpan. Record asli tetap tersimpan; sistem menghitung ulang total pembayaran, sisa, dan status dari seluruh record. Jika perlu, konfirmasi pembayaran untuk record koreksi dikirim lewat **Kirim konfirmasi pembayaran WA**.
8. Pengelola dapat melihat daftar tagihan belum lunas untuk menentukan prioritas penagihan.
9. Setiap pembayaran pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi pembayaran WA**; aplikasi membuka WhatsApp murid dengan template yang sudah dirender. Tombol aktif hanya jika murid memiliki nomor WhatsApp valid, dan pengiriman tidak mengubah nominal, status tagihan, atau data pembayaran.

---

## 9. Honor Tutor

**Aktor:** Pengelola Les  
**Tujuan:** Membayar honor tutor per sesi secara transparan dan tidak berulang, tanpa rekap.

1. Pengelola membuka **Keuangan → Honor Tutor**, atau menekan **Bayar honor** dari halaman detail tutor.
2. Jika dibuka dari detail tutor, tutor tersebut sudah terpilih (prefilled); jika dibuka dari menu Keuangan, pengelola memilih tutor. Lalu atur filter rentang tanggal (tanggal awal–akhir; default bulan berjalan).
3. Sistem menampilkan sesi terlaksana (jadwal yang memiliki presensi) pada rentang tanggal tersebut yang belum dibayar honor-nya.
4. Setiap baris menampilkan checkbox, tanggal, jam, murid, mata pelajaran, dan honor tutor.
5. Pengelola mencentang sesi mana saja yang ingin dibayar; tidak harus semua sesi dalam rentang tanggal. Total honor sesi terpilih dihitung otomatis.
6. Data rekening tutor ditampilkan pada layar pembayaran.
7. Pengelola menekan **Bayar honor**, mengisi tanggal bayar (default hari ini), lalu mengonfirmasi.
8. Sistem menyimpan pembayaran honor beserta detail sesi terpilih; sesi tersebut hilang dari daftar belum dibayar dan tampil di riwayat honor tutor.
9. Satu jadwal hanya dapat dibayar sekali. Tidak ada metode pembayaran atau nomor referensi, rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode.
10. Setiap pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA**; aplikasi membuka WhatsApp tutor dengan template yang sudah dirender. Tombol aktif hanya jika tutor memiliki nomor WhatsApp valid, dan pengiriman tidak mengubah data pembayaran honor.

---

## 10. Export-Import Data (CSV dan Excel)

**Aktor:** Pengelola Les  
**Tujuan:** Membuat cadangan data lokal, memindahkan data ke perangkat lain, atau onboarding dari spreadsheet yang sudah berjalan.

1. Pengelola membuka menu overflow **⋮** di pojok kanan atas, lalu memilih **Export-Import Data**.
2. Untuk **Export**:
   - Sistem menghasilkan arsip backup berisi satu file CSV per entitas (murid, tutor, kompetensi_tutor, ketersediaan_tutor, mata_pelajaran, jadwal, presensi, tagihan, detail_tagihan, pembayaran_tagihan, pembayaran_honor, detail_pembayaran_honor, pengaturan).
   - CSV entitas yang dapat dihapus (murid, tutor, kompetensi_tutor, ketersediaan_tutor, jadwal) menyertakan kolom `deleted_at`. Mata pelajaran tidak memiliki `deleted_at`.
   - Data jenjang berasal dari seeder (SD, SMP, SMA) dan tidak diekspor karena selalu tersedia di setiap instalasi.
   - Record soft-deleted selalu masih memiliki relasi sehingga tetap disertakan saat export; record tanpa relasi sudah di-hard delete dan tidak ada di database.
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
   - Import mempertahankan nilai `deleted_at`; record yang diimpor tetap tersembunyi dari daftar aktif.
4. Untuk **Import Excel (AI)** — onboarding bimbel yang sudah berjalan dengan spreadsheet:
   - Layar/section onboarding menjelaskan fungsi fitur (memindahkan data spreadsheet ke aplikasi tanpa mengetik ulang), file yang didukung, kebutuhan internet, sifat opsional, pengiriman isi file ke layanan AI hanya setelah persetujuan, peninjauan hasil sebelum simpan, serta fallback **Import CSV**/input manual jika AI gagal.
   - Pengelola cukup memilih file `.xlsx`, `.xls`, atau `.csv`. Aplikasi membaca workbook secara lokal; **sheet, baris header, dan pemetaan kolom dideteksi otomatis**. Tidak ada field **Sheet / Range**, tidak ada input baris header, dan tidak ada section **Pratinjau Pemetaan Kolom**.
   - Setelah file diproses, AI memetakan kolom ke field aplikasi. Urutan penyedia: **kilo.ai**, lalu **duck.ai** bila kilo.ai gagal atau melewati batas waktu. Tidak memakai API key.
   - Jika kedua penyedia tidak tersedia, pengelola diarahkan ke **Import CSV** atau input manual; import tetap dapat diselesaikan tanpa AI.
   - Sistem menampilkan hasil pratinjau: entitas target, jumlah baris valid/gagal, peringatan, dan data yang perlu dikoreksi — tanpa meminta pengelola memetakan kolom secara manual.
   - Normalisasi otomatis: jenjang ke data master seeder (SD/SMP/SMA), mapel berdasarkan nama, tanggal/angka sesuai format aplikasi, serta deteksi duplikat murid/tutor dari nama/telepon.
   - Mode onboarding memakai **Gabung**: data baru ditambahkan dan data yang cocok dapat dilewati atau diperbarui setelah konfirmasi. Restore penuh tetap hanya lewat backup CSV.
   - Import dijalankan dalam satu transaksi dan hasilnya menampilkan ringkasan berhasil/gagal.
5. Setelah import, dashboard dan seluruh relasi dihitung ulang.
6. Keamanan: file backup mengandung data pribadi sehingga harus disimpan di lokasi aman; sistem memperingatkan jika file tidak dikenal atau versi tidak cocok, serta menyaring sel CSV/Excel yang berpotensi menjadi formula berbahaya. Import Excel AI hanya mengirim isi file terpilih setelah persetujuan pengelola; layanan AI publik tanpa API key dapat berubah ketersediaannya, dan hasil AI selalu divalidasi ulang sebelum disimpan.

---

## 11. Pengaturan Aplikasi dan Pesan WhatsApp

**Aktor:** Pengelola Les  
**Tujuan:** Melihat informasi aplikasi, membuka privacy policy, dan mereset data; serta mengelola template pesan WhatsApp dari menu tersendiri.

### 11.1 Pengaturan

1. Pengelola membuka menu overflow **⋮** di pojok kanan atas, lalu memilih **Pengaturan**. Urutan menu overflow: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**.
2. Layar **Pengaturan** hanya memuat:
   - **Versi aplikasi** (beserta versi skema database).
   - **Privacy policy** dengan tautan `https://susantohenri.github.io/privacy-policy`.
   - **Reset data** dengan konfirmasi ganda dan backup otomatis.
3. Tidak ada pengaturan lain di layar ini: tidak ada pengingat backup, format tanggal, mata uang, atau template WhatsApp. Format tanggal Indonesia dan Rupiah (IDR) adalah perilaku tetap aplikasi.

### 11.2 Pesan WhatsApp

1. Pengelola memilih **Pesan WhatsApp** pada menu overflow **⋮** (item tersendiri, bukan submenu Pengaturan).
2. Layar **Pesan WhatsApp** memuat lima template:
   - Template pengingat 30 menit sebelum sesi.
   - Template pengingat saat sesi selesai.
   - Template tagihan.
   - Template konfirmasi pembayaran murid.
   - Template konfirmasi honor tutor.
3. Pengelola dapat mengubah:
   - Pesan 30 menit sebelum sesi. Default: `halo kak {nama_tutor}, jangan lupa hari ini jam {jam:menit} ada jadwal mengajar {nama_murid} di {lokasi}`.
   - Pesan saat sesi selesai. Default: `halo kak {nama_tutor}, setelah selesai sesi, jangan lupa absen sesuai format`.
   - Pesan tagihan. Default: `halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.`
   - Pesan konfirmasi pembayaran murid. Default: `halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.`
   - Pesan konfirmasi honor tutor. Default: `halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.`
4. Di dekat field template, halaman **Pesan WhatsApp** menampilkan info **Placeholder tersedia**:
   - Template pengingat: `{nama_tutor}` (nama tutor), `{nama_murid}` (nama murid), `{lokasi}` (teks Lokasi Belajar jadwal; default alamat murid bila tidak diubah), dan `{jam:menit}` (jam mulai jadwal format 24 jam `HH:mm`).
   - Template tagihan: `{nama_murid}` (nama murid), `{nomor_invoice}` (nomor tagihan), `{tanggal_awal}` dan `{tanggal_akhir}` (tanggal absen pertama dan terakhir, format tanggal Indonesia), serta `{total}` (total tagihan dalam Rupiah).
   - Template konfirmasi pembayaran murid: `{nama_murid}` (nama murid), `{nomor_invoice}` (nomor tagihan), `{nominal}` (nominal pembayaran dalam Rupiah), `{tanggal_bayar}` (tanggal pembayaran, format tanggal Indonesia), dan `{sisa_tagihan}` (sisa tagihan setelah pembayaran dalam Rupiah; `Rp0` jika lunas atau lebih bayar).
   - Template konfirmasi honor tutor: `{nama_tutor}` (nama tutor), `{jumlah_sesi}` (jumlah sesi dalam pembayaran), `{tanggal_awal}` dan `{tanggal_akhir}` (tanggal sesi paling awal dan paling akhir dalam pembayaran, format tanggal Indonesia), `{total}` (total pembayaran honor dalam Rupiah), serta `{tanggal_bayar}` (tanggal pembayaran honor, format tanggal Indonesia).
   Setiap template memiliki pratinjau dan tombol **Kembalikan default**. Template tidak boleh kosong. Setelah disimpan, template berlaku untuk pesan yang belum dikirim dan ikut backup CSV; Reset Data mengembalikan template ke default seeder.

---

## 12. Reset Data

**Aktor:** Pengelola Les  
**Tujuan:** Mengosongkan seluruh data aplikasi ke kondisi awal, setelah membuat cadangan CSV lengkap lebih dulu.

1. Pengelola membuka **Pengaturan**, lalu memilih **Reset data**.
2. Sistem mengekspor seluruh data ke arsip ZIP berisi CSV (murid, tutor, jadwal, presensi, tagihan, pembayaran, pembayaran honor, pengaturan, dan entitas lainnya). Pengelola mengunduh file tersebut.
3. Pengelola menyimpan file ZIP ke penyimpanan perangkat atau membagikannya ke aplikasi lain (Google Drive, email, dll.). Tombol lanjut baru aktif setelah backup tersedia.
4. Sistem menampilkan peringatan bahwa data akan dihapus permanen. Pengelola mengetik kata konfirmasi (misalnya "RESET") atau menekan konfirmasi dua kali.
5. Setelah dikonfirmasi, semua murid, tutor, mata pelajaran, jadwal, presensi, tagihan, pembayaran, dan pembayaran honor dihapus; data jenjang dikosongkan lalu diisi ulang oleh seeder (SD, SMP, SMA); pengaturan kembali ke default dan nomor urut ID direset. Reset adalah hard delete dan menghapus juga record yang sudah soft-deleted.
6. Aplikasi kembali ke kondisi kosong siap digunakan. Reset tidak dapat dibatalkan; tanpa file backup, data tidak dapat dipulihkan.

---

## 13. Alur Operasional End-to-End (Siklus Bulanan)

**Aktor:** Pengelola Les  
**Tujuan:** Menyelesaikan satu siklus operasional bulanan tanpa spreadsheet.

1. **Registrasi murid:** Tambah data murid (nama, jenjang, kelas, alamat, telepon, catatan; status otomatis Aktif dan tidak diinput di form), catat mata pelajaran yang diminati dan preferensi jadwal.
2. **Pemilihan tutor:** Saat membuat jadwal, pilih tutor berdasarkan kompetensi, domisili, dan ketersediaan; tutor boleh diisi kemudian. Tarif dan honor ditetapkan saat pembuatan jadwal.
3. **Penjadwalan:** Buat jadwal untuk satu sesi, isi tarif murid dan honor tutor; sistem mendeteksi konflik dan memeriksa ketersediaan tutor.
4. **Pelaksanaan dan presensi:** Jadwal berlangsung sesuai lokasi belajar jadwal (default alamat rumah murid); setelah sesi berakhir, tutor menyampaikan Catatan pertemuan secara manual, lalu pengelola mengisi presensi (jam aktual dan Catatan pertemuan) sehingga sesi tercatat terlaksana dan layak ditagih. Jika sesi tidak terselenggara, presensi tidak diisi; jadwal dapat dinonaktifkan.
5. **Penagihan dan pembayaran murid:** Buat tagihan di **Keuangan → Buat Tagihan** untuk satu murid dari sesi terlaksana (jadwal dengan presensi), catat pembayaran orang tua (termasuk cicilan) di **Tagihan Murid**, lalu kirim tagihan lewat tombol **Kirim tagihan WA** dan kirim konfirmasi tiap pembayaran lewat tombol **Kirim konfirmasi pembayaran WA** bila perlu.
6. **Pembayaran honor:** Buka **Keuangan → Honor Tutor**, pilih tutor dan filter rentang tanggal, centang sesi terlaksana yang belum dibayar, lalu catat pembayaran honor. Konfirmasi pembayaran honor dapat dikirim lewat tombol **Kirim konfirmasi honor WA**.
7. **Pergantian tutor (bila perlu):** Ganti tutor pada jadwal mendatang; sesi yang sudah memiliki presensi tetap dihitung untuk tutor lama.
8. **Tutup bulan:** Periksa jadwal yang sudah lewat, masih Aktif, dan belum memiliki presensi, tagihan belum lunas, bayar honor dari sesi terlaksana yang belum dibayar, export backup CSV dan simpan di penyimpanan terpisah.

---

## 14. Status Utama dalam Aplikasi

| Entitas | Status |
|---------|--------|
| Murid | Aktif, Nonaktif |
| Tutor | Aktif, Nonaktif |
| Jadwal | Aktif, Nonaktif |

Catatan: status jadwal mengikuti status murid saat murid dinonaktifkan (semua jadwal murid ikut **Nonaktif**); menonaktifkan jadwal tidak mengubah status murid. Sesi terselenggara dicatat lewat presensi, bukan lewat status jadwal. Pembayaran honor tidak memakai status rekap; sesi dianggap belum dibayar bila belum memiliki `DetailPembayaranHonor` dan sudah dibayar bila sudah memiliki. MataPelajaran tidak memiliki status maupun aksi soft delete; mapel tanpa relasi di-hard delete, sedangkan mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus. Tagihan juga tidak memiliki field status; status bayar diturunkan dari record `PembayaranTagihan` (Belum Bayar/Sebagian/Lunas).

---

## 15. Navigasi Aplikasi

```
Bottom Navigation
├─ Dashboard
├─ Murid
│  └─ Detail Murid
│     ├─ Daftar jadwal
│     ├─ Riwayat jadwal
│     ├─ Tagihan dan pembayaran
├─ Tutor
│  └─ Detail Tutor
│     ├─ Kompetensi
│     ├─ Ketersediaan
│     ├─ Jadwal cocok diassign (tabel + tombol Assign)
│     ├─ Jadwal mendatang
│     ├─ Bayar honor (tutor prefilled)
│     ├─ Riwayat honor
├─ Jadwal
│  └─ Detail jadwal
│     ├─ Presensi dan Catatan pertemuan (setelah sesi berakhir)
│     ├─ Ubah jadwal
│     ├─ Aktifkan jadwal
│     ├─ Nonaktifkan jadwal
│     └─ Ganti tutor
└─ Keuangan
   ├─ Buat Tagihan
   ├─ Tagihan Murid
   └─ Honor Tutor

Menu overflow (pojok kanan atas)
├─ Mata Pelajaran
├─ Pesan WhatsApp
│  ├─ Template pengingat 30 menit sebelum sesi
│  ├─ Template pengingat saat sesi selesai
│  ├─ Template tagihan
│  ├─ Template konfirmasi pembayaran murid
│  └─ Template konfirmasi honor tutor
├─ Export-Import Data
└─ Pengaturan
   ├─ Versi aplikasi
   ├─ Privacy policy
   └─ Reset data
```

---

## 16. Hapus Data (Hard Delete dan Soft Delete)

**Aktor:** Pengelola Les  
**Tujuan:** Menghapus data yang tidak dipakai tanpa menghilangkan riwayat relasi yang masih dibutuhkan.

1. Aksi hapus tersedia pada murid, tutor, kompetensi, ketersediaan, dan jadwal. Khusus mata pelajaran: tanpa relasi di-hard delete; yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus, baik hard maupun soft delete.
2. Record yang tidak memiliki relasi dengan record lain di-hard delete permanen dan tidak ikut diekspor.
3. Record yang masih memiliki relasi di-soft-delete: sistem mengisi `deleted_at` dan data tidak dihapus permanen. Mata pelajaran tidak memiliki `deleted_at`.
4. Record soft-deleted tidak muncul di daftar, pencarian, filter, pilihan formulir, rekomendasi tutor, dashboard, dan perhitungan aktif.
5. Relasi historis tetap utuh. Record soft-deleted tetap disertakan saat export karena masih dirujuk record lain.
6. Import mempertahankan `deleted_at`; record yang diimpor tetap tersembunyi dari daftar aktif.
7. Presensi dan transaksi keuangan tidak memiliki aksi hapus pengguna; mengikuti aturan transaksi masing-masing. Soft delete tidak mengubah nilai status.

---

## 17. Kriteria Keberhasilan Produk

- Pengelola dapat menyelesaikan satu bulan operasional penuh di aplikasi.
- Seluruh jadwal memiliki status yang jelas (Aktif/Nonaktif) dan mengikuti status murid saat murid dinonaktifkan; sesi terselenggara memiliki presensi dan catatan, sesi tidak terselenggara tidak memiliki presensi.
- Tidak ada jadwal yang ditagih lebih dari sekali.
- Tidak ada jadwal yang dihitung honor lebih dari sekali.
- Piutang orang tua dan honor terutang dapat dilihat kapan saja.
- Margin per pertemuan dapat dihitung dengan jelas.
- Jadwal bentrok dapat dideteksi sebelum jadwal disimpan.
- Pengingat 30 menit sebelum sesi dan saat sesi selesai muncul dengan tautan WhatsApp tutor yang benar, dan dapat dikirim ulang manual dari Dashboard.
- Export CSV menghasilkan backup lengkap dan import dapat memulihkannya.
- Import Excel dari spreadsheet lama dapat dipetakan ke data aplikasi, dipratinjau, dan diimpor tanpa duplikat.
- Record tanpa relasi di-hard delete; record berelasi di-soft-delete dan tetap ikut diekspor sehingga relasi data tetap utuh. Mapel yang masih dirujuk tidak dapat dihapus.
- Pembayaran yang sudah tercatat tidak dapat dihapus; salah input dikoreksi lewat **pembayaran koreksi** sebagai record baru.
- Aplikasi tetap dapat digunakan tanpa koneksi internet.
