# Pusat Bantuan lespri (FAQ)

> Dokumen ini adalah **satu-satunya sumber jawaban** untuk fitur **Bantuan** di aplikasi lespri. Jika sebuah pertanyaan tidak terjawab di sini, fitur Bantuan harus mengatakan bahwa informasinya belum tersedia di Pusat Bantuan — bukan mengarang fitur atau aturan baru.
>
> Dokumen ini menjelaskan **cara memakai aplikasi**, bukan spesifikasi teknis. Acuan produk utama tetap [README.md](README.md). Jika ada perbedaan, README.md yang berlaku.
>
> **Pemeliharaan:** setiap perubahan pada aplikasi wajib memperbarui dokumen ini pada commit yang sama (naikkan **Versi dokumen** dan **Terakhir diperbarui**).

**Versi dokumen:** 1.3 · **Terakhir diperbarui:** 20 Desember 2026 · **Berlaku untuk:** rencana produk MVP lespri · **Bahasa:** Indonesia

---

## Daftar Isi

1. [Tentang Aplikasi](#1-tentang-aplikasi)
2. [Memulai dan Data Dasar](#2-memulai-dan-data-dasar)
3. [Dashboard](#3-dashboard)
4. [Murid](#4-murid)
5. [Tutor, Kompetensi, dan Ketersediaan](#5-tutor-kompetensi-dan-ketersediaan)
6. [Mata Pelajaran](#6-mata-pelajaran)
7. [Jadwal](#7-jadwal)
8. [Presensi dan Catatan Pertemuan](#8-presensi-dan-catatan-pertemuan)
9. [Tagihan dan Pembayaran Murid](#9-tagihan-dan-pembayaran-murid)
10. [Honor Tutor](#10-honor-tutor)
11. [Pesan WhatsApp](#11-pesan-whatsapp)
12. [Backup, Restore, dan Import](#12-backup-restore-dan-import)
13. [Pengaturan dan Reset Data](#13-pengaturan-dan-reset-data)
14. [Hapus Data](#14-hapus-data)
15. [Bantuan di Aplikasi](#15-bantuan-di-aplikasi)
16. [Masalah Umum dan Solusinya](#16-masalah-umum-dan-solusinya)
17. [Yang Tidak Didukung Aplikasi](#17-yang-tidak-didukung-aplikasi)
18. [Aturan Inti Ringkas](#18-aturan-inti-ringkas)
19. [Dokumen Terkait](#19-dokumen-terkait)

---

## 1. Tentang Aplikasi

### 1.1 Apa itu lespri?

Lespri adalah aplikasi Android **offline-first** untuk mengelola operasional agen les privat / bimbel rumahan dengan model *Managed Tutoring Agency*. Aplikasi membantu pengelola mempertemukan murid dengan tutor freelance, mengatur jadwal, mencatat presensi, menagih orang tua, membayar honor tutor, dan memantau margin per pertemuan.

### 1.2 Siapa yang memakai aplikasi ini?

Hanya **Pengelola Les/Admin**. Aplikasi dibuka langsung tanpa login atau akun. Murid/orang tua dan tutor **tidak memiliki akun** di aplikasi; data mereka dicatat oleh pengelola.

### 1.3 Apakah aplikasi butuh internet?

Tidak untuk fitur inti. Seluruh data tersimpan lokal dan aplikasi berjalan tanpa internet. Internet hanya dibutuhkan untuk dua fitur opsional:

- **Import Excel** saat onboarding dari spreadsheet.
- **Bantuan** untuk bertanya cara memakai aplikasi.

### 1.4 Di mana data saya disimpan?

Di database lokal perangkat Android. Tidak ada server, sinkronisasi cloud, atau akun admin. Karena itu, **backup CSV adalah tanggung jawab pengelola**.

### 1.5 Apakah aplikasi mengirim data saya ke luar?

Tidak otomatis. Data hanya keluar jika pengelola sendiri memilih file untuk Import Excel setelah menyetujui, atau mengetik pertanyaan di Bantuan. Pesan WhatsApp dibuka lewat tautan `wa.me` saat pengelola menekan tombol; aplikasi tidak mengirim pesan otomatis.

### 1.6 Format uang dan tanggal apa yang dipakai?

Mata uang Rupiah (IDR) tanpa desimal, disimpan sebagai bilangan bulat. Tanggal disimpan dalam format ISO 8601 dan ditampilkan dengan format Indonesia. Format ini tetap dan tidak dapat diubah di Pengaturan.

### 1.7 Apa arti istilah murid, tutor, jadwal, dan presensi?

- **Murid** = siswa. **Tutor** = tentor.
- **Jadwal** = pola rutin mingguan (hari + jam), bukan satu tanggal.
- **Presensi** = catatan satu kemunculan sesi yang benar-benar terselenggara.

---

## 2. Memulai dan Data Dasar

### 2.1 Bagaimana cara membuka aplikasi?

Instal seperti aplikasi Android biasa, lalu buka. Aplikasi langsung menampilkan **Dashboard**; tidak ada layar login.

### 2.2 Bagaimana cara memasukkan data bimbel yang sudah ada di Excel?

Buka **menu overflow ⋮ → Export-Import Data → Import Excel**, setujui penjelasan, lalu pilih file `.xlsx`, `.xls`, atau `.csv`. Aplikasi membaca file, mencocokkan kolom secara otomatis, dan pengelola meninjau pratinjau sebelum menyimpan.

### 2.3 Apakah Import Excel bisa dipakai tanpa internet?

Tidak. Import Excel bersifat opsional dan membutuhkan internet. Tanpa internet atau jika layanan bantuan otomatis gagal, gunakan **Import CSV** atau input manual; import tetap dapat diselesaikan.

### 2.4 Apakah Import Excel menimpa data yang sudah ada?

Tidak. Mode onboarding memakai **Gabung**: data baru ditambahkan, data yang cocok dapat dilewati atau diperbarui setelah konfirmasi. Restore penuh (mengganti seluruh database) hanya lewat backup CSV.

### 2.5 Apakah data ditulis sebelum saya menyetujui?

Tidak. Aplikasi hanya memberi usulan. Tidak ada data yang ditulis ke database sebelum pengelola melihat pratinjau dan menekan konfirmasi.

### 2.6 Apakah saya bisa memakai aplikasi tanpa menyiapkan apa pun?

Bisa. Data jenjang **SD, SMP, SMA** sudah tersedia otomatis. Pengelola dapat langsung menambah murid, tutor, mata pelajaran, lalu jadwal.

### 2.7 Apakah ada batas jumlah data?

Tidak ada batas keras di rencana MVP, tetapi perangkat kelas bawah dapat melambat pada ribuan record. Gunakan filter, export arsip, lalu reset setelah backup untuk memulai periode baru.

---

## 3. Dashboard

### 3.1 Apa isi Dashboard?

Dashboard adalah daftar kerja, bukan layar analitik. Urutannya: **Aksi Cepat**, **Jadwal Hari Ini**, **Perlu Ditindaklanjuti**, lalu **Peringatan Dasar** dengan tombol aksi.

### 3.2 Apa saja Aksi Cepat di Dashboard?

Buat jadwal, tambah murid, catat pembayaran, bayar honor tutor, dan export backup.

### 3.3 Bagaimana jadwal hari ini ditentukan?

Dari **pola `hari` + jam** jadwal berstatus **Aktif**, bukan dari kolom tanggal. Jadwal pola hari ini tampil dengan jam, murid, nama tutor (atau **Belum ada tutor**), mapel, dan status.

### 3.4 Apa arti angka di "Perlu Ditindaklanjuti"?

- **Sesi belum ditagih** → record Presensi (sesi terlaksana) yang belum masuk tagihan.
- **Tagihan belum lunas** → total piutang murid.
- **Honor terutang** → record Presensi yang belum dibayar honor-nya.
- **Jadwal Aktif tanpa tutor** → jadwal yang perlu diisi tutornya.
- **Murid Aktif tanpa jadwal** → murid yang perlu dibuat jadwalnya.

Masing-masing menaut ke daftar kerjanya.

### 3.5 Kapan peringatan "jadwal lewat belum ditutup" muncul?

Jika kemunculan terjadwal sudah lewat **lebih dari 3 hari** sejak `created_at` jadwal, belum memiliki Presensi pada tanggal kemunculan itu, dan jadwal masih **Aktif**. Tombol **Lihat Jadwal** membuka daftar jadwal terfilter.

### 3.6 Kapan peringatan backup muncul?

Jika backup terakhir **lebih dari 7 hari**. Tombol **Export backup** membuka layar Export-Import Data.

### 3.7 Kapan tulisan "Belum ada data?" muncul?

Hanya jika sistem mendeteksi database **benar-benar kosong**, bukan karena satu daftar kosong. Saat itu tersedia ajakan **Impor dari spreadsheet** dan pilihan menambah data manual.

### 3.8 Mengapa jadwal saya tidak muncul di Dashboard hari ini?

Periksa: status jadwal harus **Aktif**, pola `hari` harus sama dengan hari ini, dan muridnya tidak nonaktif (nonaktif murid membuat semua jadwalnya nonaktif).

---

## 4. Murid

### 4.1 Data apa saja yang disimpan untuk murid?

Nama, jenjang (SD/SMP/SMA), kelas, alamat/lokasi belajar, telepon/WhatsApp, catatan, dan status **Aktif/Nonaktif**. Hanya **nama** yang wajib.

### 4.2 Mengapa tidak ada input status di form tambah/ubah murid?

Murid baru otomatis **Aktif**. Status hanya diubah lewat aksi eksplisit **Nonaktifkan** atau **Aktifkan** pada detail/daftar murid.

### 4.3 Apa yang terjadi jika murid dinonaktifkan?

Semua jadwal milik murid tersebut ikut menjadi **Nonaktif**. Riwayat presensi, tagihan, dan pembayaran tetap ada.

### 4.4 Jika murid diaktifkan kembali, apakah jadwalnya otomatis aktif?

Tidak. Jadwal tetap **Nonaktif** dan harus diaktifkan manual selama murid berstatus **Aktif**.

### 4.5 Bagaimana cara mencari murid?

Cari berdasarkan nama atau telepon, lalu filter berdasarkan status, jenjang, dan kelas.

### 4.6 Apa isi halaman detail murid?

Biodata, alamat, telepon, daftar jadwal per mata pelajaran (pola mingguan), jadwal mendatang (dihitung dari pola), riwayat pertemuan (Presensi), tagihan, dan riwayat pembayaran. Riwayat pembayaran diakhiri **baris selisih bayar** (`total pembayaran − total tagihan`).

### 4.7 Apa tombol cepat di detail murid?

**Buat Jadwal**, **Buat Tagihan**, dan **Atur Tutor**.

### 4.8 Apa yang terjadi jika murid dihapus?

Jika belum punya relasi, data di-**hard delete** permanen. Jika sudah punya relasi/transaksi, data di-**soft delete** (`deleted_at`) dan disimpan sebagai arsip agar riwayat tetap utuh.

### 4.9 Apakah saya bisa mengubah data jenjang?

Tidak. Jenjang adalah data master hasil seeder (**SD, SMP, SMA**); tidak ada menu tambah, ubah, atau hapus.

### 4.10 Bagaimana menandai murid yang perlu perhatian khusus?

Belum ada penanda khusus. Untuk sementara, tulis kebutuhan/preferensi di **catatan** murid.

---

## 5. Tutor, Kompetensi, dan Ketersediaan

### 5.1 Data apa saja yang disimpan untuk tutor?

Nama, telepon, catatan, domisili, rekening bank, status **Aktif/Nonaktif**, kompetensi per mata pelajaran dan jenjang, serta slot ketersediaan rutin mingguan. Hanya **nama** yang wajib.

### 5.2 Bagaimana menambah kompetensi tutor?

Buka detail tutor → **Kompetensi** → pilih mata pelajaran dan jenjang. Jika mapel belum ada, gunakan **+ Tambah mata pelajaran** di pemilih mapel; setelah disimpan, mapel baru langsung terpilih dan isian lain tetap.

### 5.3 Bagaimana mengatur ketersediaan tutor?

Tambahkan slot rutin mingguan: hari, jam mulai, dan jam selesai. Slot inilah yang dipakai untuk memvalidasi jadwal dan mencocokkan tutor.

### 5.4 Mengapa tutor tampil disabled saat membuat jadwal?

Tutor ditampilkan **disabled** dengan keterangan **Tidak tersedia pada waktu ini** jika tidak punya slot ketersediaan pada hari yang sama yang mencakup jam mulai sampai jam selesai jadwal. Tutor tetap terlihat tetapi tidak dapat dipilih.

### 5.5 Bisakah ketersediaan tutor di-override?

Tidak. Ketidakcocokan ketersediaan tidak dapat di-override. Ubah hari/jam jadwal, pilih tutor lain, atau perbarui ketersediaan tutor. Yang boleh di-override (dengan alasan tercatat) hanyalah **konflik jadwal**.

### 5.6 Apa itu tabel "Jadwal cocok diassign"?

Tabel di halaman detail tutor yang menampilkan jadwal mendatang **Aktif** yang belum punya tutor dan lolos syarat: tutor aktif, kompetensi mapel+jenjang cocok, slot ketersediaan mencakup jam jadwal, dan tidak bentrok. Tidak ada layar terpisah untuk fitur ini.

### 5.7 Bagaimana skor kecocokan dihitung?

**100** jika semua syarat wajib terpenuhi, **+20** jika domisili tutor cocok secara teks dengan alamat murid atau lokasi jadwal. Domisili bukan syarat wajib karena alamat berupa teks bebas dan aplikasi tidak memakai peta.

### 5.8 Bagaimana cara meng-assign tutor ke jadwal?

Tekan **Assign** pada baris jadwal, lalu konfirmasi. Sistem memeriksa ulang syarat wajib; jika masih valid, tutor disimpan pada jadwal. Jika tidak valid, assign dibatalkan beserta alasannya.

### 5.9 Mengapa filter domisili tidak ada di daftar tutor?

Memang tidak disediakan. Filter tutor hanya mata pelajaran, jenjang, dan status. Domisili hanya menjadi nilai tambah pada skor kecocokan.

### 5.10 Bagaimana cara membayar honor tutor dari detail tutor?

Tekan **Bayar honor**; halaman Honor Tutor terbuka dengan tutor sudah terpilih. Atur rentang tanggal, centang sesi, lalu isi nominal dan tanggal bayar.

### 5.11 Apa yang terjadi jika tutor dihapus?

Tanpa relasi → hard delete. Dengan relasi → soft delete tanpa menghapus riwayat honor dan jadwal. Tutor nonaktif tidak muncul di rekomendasi sampai diaktifkan.

---

## 6. Mata Pelajaran

### 6.1 Di mana mengelola mata pelajaran?

Di menu overflow **⋮ → Mata Pelajaran**. Katalog hanya berisi **nama**; tidak ada status, jenjang, durasi, tarif, atau honor default.

### 6.2 Mengapa mata pelajaran tidak bisa dihapus?

Mapel yang masih dirujuk jadwal atau kompetensi tutor **tidak dapat dihapus**, baik hard maupun soft delete. Hapus dulu relasinya, atau biarkan mapel tersebut. Mapel tanpa relasi di-hard delete permanen.

### 6.3 Bagaimana menambah mapel tanpa keluar dari form?

Di form Kompetensi Tutor atau form buat/ubah Jadwal, pilih **+ Tambah mata pelajaran**, isi nama, simpan, lalu kembali ke form asal dengan mapel baru sudah terpilih.

### 6.4 Bagaimana mencegah mapel duplikat?

Saat mengetik nama, sistem menampilkan mapel yang mirip. Nama yang sama persis (tanpa peka huruf besar/kecil dan spasi tepi) langsung dipilih dan tidak membuat duplikat.

### 6.5 Apakah tarif dan honor diatur per mata pelajaran?

Tidak. Tarif murid dan honor tutor diisi langsung saat membuat atau mengubah **jadwal**.

---

## 7. Jadwal

### 7.1 Apa bentuk data jadwal?

Satu jadwal adalah **pola rutin mingguan**: satu hari (Senin–Minggu) + jam mulai + jam selesai. Tidak ada input tanggal, tanggal mulai/akhir, frekuensi, jadwal satu kali (*one-off*), atau jadwal ad-hoc.

### 7.2 Field apa saja yang diisi saat membuat jadwal?

Murid (wajib), mata pelajaran (wajib), tutor (opsional), hari (wajib), jam mulai dan selesai (wajib), tarif murid per pertemuan (wajib), honor tutor per pertemuan (wajib), lokasi belajar (opsional, default alamat murid), dan catatan.

### 7.3 Apakah jadwal boleh tanpa tutor?

Boleh. Tutor dapat dikosongkan dan diisi kemudian lewat **Assign** atau **Ganti tutor**.

### 7.4 Apa yang terjadi jika tutor/murid punya jadwal bentrok?

Sistem memblokir atau memberi peringatan keras. Konflik jadwal dapat di-override dengan **alasan yang tercatat** untuk kondisi darurat.

### 7.5 Apa arti "mengubah jadwal = reschedule"?

Perubahan berlaku untuk **semua kemunculan berikutnya**. Tidak ada pembatalan satu kemunculan dan tidak ada jadwal pengganti ad-hoc.

### 7.6 Bagaimana jika satu tanggal libur?

Cukup **tidak mengisi presensi** pada kemunculan itu. Pengingat tetap muncul sesuai pola, dan kemunculan minggu berikutnya tetap berjalan. Tidak ada status batal/tidak hadir.

### 7.7 Bagaimana menghentikan les yang sudah selesai?

**Nonaktifkan jadwal**. Ini menyembunyikan pola dari agenda aktif dan menghentikan kemunculan serta pengingat berikutnya, tanpa mengubah status murid dan tanpa menghapus Presensi lampau.

### 7.8 Kapan jadwal tidak bisa diaktifkan?

Saat murid berstatus **Nonaktif**. Aktifkan muridnya lebih dulu.

### 7.9 Bagaimana mengganti tutor?

Buka detail jadwal → **Ganti tutor**. Tutor yang tidak tersedia pada hari/jam tersebut tampil disabled. Presensi lampau tetap memakai snapshot tutor lama.

### 7.10 Apakah nama tutor selalu tampil di jadwal hari ini?

Ya. Jika belum ada tutor, tampil **Belum ada tutor**.

### 7.11 Apakah jadwal bisa difilter berdasarkan tanggal?

Tidak. Filter memakai hari, tutor, murid, mapel, dan status. Tanggal hanya ada pada Presensi.

### 7.12 Apakah perubahan tarif/honor mengubah transaksi lama?

Tidak. Presensi menyimpan snapshot `tarif_murid` dan `honor_tutor`; perubahan jadwal hanya berlaku untuk Presensi berikutnya.

### 7.13 Bagaimana pengingat WhatsApp bekerja?

Setiap jadwal **Aktif** dengan tutor dan nomor WhatsApp valid mendapat dua pengingat lokal per kemunculan mingguan: **30 menit sebelum jam mulai** dan **saat jam selesai**. Pengingat dijadwalkan dengan WorkManager dan tidak dobel saat aplikasi dibuka ulang atau perangkat reboot.

### 7.14 Mengapa pengingat tidak muncul?

Periksa izin notifikasi Android, pastikan aplikasi tidak di-*force stop*, dan matikan optimasi baterai yang agresif. Android dapat menunda pengingat sedikit. Sebagai wayout, gunakan tombol **Kirim pengingat WA** pada jadwal hari ini di Dashboard.

### 7.15 Apakah aplikasi mengirim WhatsApp otomatis?

Tidak. Notifikasi dan tombol hanya membuka `wa.me` dengan pesan siap kirim; pengelola tetap menekan kirim di WhatsApp. Tersedia juga aksi **Salin pesan** jika WhatsApp/internet tidak tersedia.

### 7.16 Bagaimana nomor WhatsApp tutor diolah?

Hanya digit, dinormalisasi ke format internasional tanpa `+` dan tanpa angka 0 di depan. Contoh `0812-3456-7890` menjadi `6281234567890`. Jika nomor kosong/tidak valid, pengingat tidak dijadwalkan dan tombol dinonaktifkan dengan alasan.

### 7.17 Apakah pengingat tetap muncul di hari libur?

Ya, karena dihitung dari pola. Pengelola cukup tidak mengisi presensi.

---

## 8. Presensi dan Catatan Pertemuan

### 8.1 Kapan presensi boleh diisi?

Setelah kemunculan sesi **berakhir** (setelah jam selesai pada hari jadwal terlewati). Sebelum itu, aksi isi presensi belum tersedia.

### 8.2 Apakah presensi diisi untuk semua kemunculan?

Tidak. Hanya untuk sesi yang **terselenggara**. Jika sesi tidak jadi, jangan isi presensi; tidak ada status batal/tidak hadir.

### 8.3 Data apa saja yang dicatat di presensi?

Tanggal sesi (otomatis dari kemunculan), jam mulai dan selesai aktual, catatan, serta snapshot murid, mapel, tutor, `tarif_murid`, dan `honor_tutor` yang diambil otomatis dari jadwal.

### 8.4 Mengapa snapshot penting?

Karena tagihan dan honor memakai nilai saat presensi disimpan. Perubahan jadwal setelahnya tidak mengubah transaksi lampau.

### 8.5 Apakah satu kemunculan bisa punya dua presensi?

Tidak. Kombinasi `(jadwal_id, tanggal)` unik. Kemunculan minggu berbeda punya presensi terpisah.

### 8.6 Bagaimana mengoreksi presensi yang salah?

Selama presensi **belum masuk tagihan** dan **belum dibayar honor**, presensi dapat diubah (jam aktual dan catatan) atau dihapus. Hapus Presensi adalah koreksi salah input, bukan pembatalan sesi; kemunculan dapat diisi ulang.

### 8.7 Mengapa presensi tidak bisa diubah/dihapus?

Setelah presensi dirujuk tagihan atau pembayaran honor, presensi **terkunci**. Wayout: koreksi sisi tagihan lewat **pembayaran koreksi**, selesaikan honor secara manual, dan catat penjelasan di luar aplikasi. Jangan menghapus transaksi.

### 8.8 Bagaimana jika snapshot salah karena jadwal salah?

Jika belum dirujuk: hapus presensi, perbaiki jadwal, lalu isi ulang. Jika sudah dirujuk: presensi terkunci.

### 8.9 Bagaimana jika tutor pengganti yang mengajar?

Catat presensi dengan tutor pengganti; honor mengikuti tutor pada snapshot presensi (tutor yang benar-benar mengajar).

### 8.10 Apakah menyimpan presensi mengubah status jadwal?

Tidak. Status jadwal tetap **Aktif/Nonaktif**. Presensi hanya menandai kemunculan itu terlaksana.

---

## 9. Tagihan dan Pembayaran Murid

### 9.1 Bagaimana cara membuat tagihan?

**Keuangan → Buat Tagihan** → pilih murid → (opsional) atur filter **Sejak–Sampai** → centang satu atau beberapa record Presensi yang belum ditagih → simpan. Minimal satu sesi.

### 9.2 Mengapa sesi saya tidak muncul di Buat Tagihan?

Kemungkinan: belum ada Presensi, presensi sudah masuk tagihan lain, atau berada di luar rentang filter. Hanya sesi terlaksana yang bisa ditagih, dan satu Presensi hanya boleh masuk satu tagihan.

### 9.3 Apakah satu tagihan bisa berisi beberapa murid?

Tidak. Satu tagihan hanya untuk **satu murid**.

### 9.4 Bagaimana total tagihan dihitung?

Subtotal = `Σ tarif_murid` dari snapshot Presensi terpilih. Total tagihan = subtotal. Tidak ada diskon, penyesuaian, jenis tagihan, atau jatuh tempo.

### 9.5 Dari mana periode tagihan diambil?

Otomatis dari tanggal sesi pertama dan terakhir pada Presensi terpilih. Tanggal tagihan memakai `created_at`; tidak ada input tanggal terbit.

### 9.6 Bagaimana status bayar ditentukan?

Status tidak disimpan sebagai field, tetapi diturunkan dari record pembayaran: **Belum Bayar** (belum ada pembayaran), **Sebagian** (total pembayaran < total tagihan), **Lunas** (total pembayaran ≥ total tagihan).

### 9.7 Bagaimana mencatat pembayaran?

Buka **Keuangan → Tagihan Murid** → pilih tagihan → catat pembayaran. Form terisi otomatis dengan sisa tagihan; nominal boleh diubah lebih kecil atau lebih besar.

### 9.8 Apakah pembayaran cicilan didukung?

Ya. Satu tagihan dapat memiliki banyak pembayaran.

### 9.9 Apa yang terjadi jika saya membayar lebih dari sisa tagihan?

Muncul peringatan. Jika disetujui, kelebihan tercatat sebagai **selisih bayar positif**, status **Lunas**, sisa `Rp0`, dan kelebihan **tidak dapat dikoreksi atau dikembalikan lewat aplikasi**; selesaikan manual di luar aplikasi.

### 9.10 Apa yang terjadi jika saya membayar kurang?

Sisa tagihan tetap ada dan status tetap **Sebagian**; kekurangan dapat dibayar pada pembayaran berikutnya.

### 9.11 Mengapa pembayaran tidak bisa dihapus?

Untuk menjaga jejak audit penerimaan uang, akuntabilitas setelah konfirmasi mungkin sudah dikirim, konsistensi status turunan, dan mencegah penghapusan bukti selisih kas.

### 9.12 Bagaimana mengoreksi pembayaran yang salah input?

Gunakan **Catat pembayaran koreksi**: record baru berisi nominal koreksi, tanggal, dan catatan alasan (mis. "koreksi salah input nominal"). Record asli tetap tersimpan; sistem menghitung ulang total, sisa, dan status dari seluruh record. Verifikasi status dan sisa, lalu jika perlu kirim **Kirim konfirmasi pembayaran WA** untuk record koreksi. Jika koreksi membuat lebih bayar, status **Lunas**, sisa `Rp0`, dan kelebihan diselesaikan manual.

### 9.13 Bagaimana mengirim tagihan ke orang tua?

Tekan **Kirim tagihan WA**; aplikasi membuka WhatsApp murid dengan template tagihan yang sudah dirender. Tombol aktif hanya jika nomor WhatsApp valid. Aplikasi tidak mengirim otomatis.

### 9.14 Bagaimana mengirim konfirmasi pembayaran?

Setiap record pembayaran punya tombol **Kirim konfirmasi pembayaran WA**. Jika tagihan sudah lunas/lebih bayar, placeholder `{sisa_tagihan}` bernilai `Rp0`.

### 9.15 Di mana melihat piutang dan selisih bayar?

Daftar **Tagihan Murid** menampilkan tagihan belum lunas. Detail murid menampilkan riwayat pembayaran yang diakhiri **baris selisih bayar** per tagihan.

---

## 10. Honor Tutor

### 10.1 Bagaimana cara membayar honor tutor?

**Keuangan → Honor Tutor** (atau **Bayar honor** dari detail tutor) → pilih tutor → atur rentang tanggal sesi → centang record Presensi yang belum dibayar → isi nominal dan tanggal bayar.

### 10.2 Dari mana honor dihitung?

Dari `Presensi.honor_tutor` (snapshot saat presensi disimpan), bukan dari nilai jadwal saat ini. Honor **tidak bergantung** pada pembayaran murid; tagihan murid yang belum lunas tidak menahan honor.

### 10.3 Apakah semua sesi dalam rentang harus dibayar?

Tidak. Centang sesi mana saja yang ingin dibayar.

### 10.4 Apakah satu sesi bisa dibayar dua kali?

Tidak. Satu record Presensi hanya boleh masuk ke satu pembayaran honor; relasi unik mencegah pembayaran ganda.

### 10.5 Apakah honor bisa dibayar kurang atau lebih?

Bisa. Form terisi otomatis dengan total honor sesi terpilih. Kurang bayar menampilkan selisih negatif; lebih bayar memunculkan peringatan dan tercatat sebagai **selisih bayar positif** yang tidak dapat dikoreksi/dikembalikan lewat aplikasi.

### 10.6 Apakah pembayaran honor bisa dihapus?

Tidak. Pembayaran honor bersifat final. Verifikasi kesalahan dari riwayat honor, detail sesi, dan bukti **Kirim konfirmasi honor WA**. Jika keliru, selesaikan selisih secara manual di luar aplikasi dengan bukti tertulis (misalnya percakapan WhatsApp). Jangan menghapus atau mengubah record lama; catat kebutuhan fitur koreksi honor sebagai umpan balik produk karena MVP belum menyediakan alur koreksi honor.

### 10.7 Apakah ada rekap atau status approval honor?

Tidak. Tidak ada rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode. Pembayaran dilakukan per record Presensi.

### 10.8 Bagaimana mengirim konfirmasi honor?

Setiap pembayaran honor di riwayat punya tombol **Kirim konfirmasi honor WA** ke WhatsApp tutor. Tombol aktif hanya jika nomor valid.

### 10.9 Mengapa sesi yang sudah dibayar hilang dari daftar?

Karena sudah memiliki `DetailPembayaranHonor`. Sesi tersebut pindah ke riwayat honor tutor.

---

## 11. Pesan WhatsApp

### 11.1 Di mana mengubah template WhatsApp?

Menu overflow **⋮ → Pesan WhatsApp** (item tersendiri, bukan submenu Pengaturan). Ada lima template: pengingat 30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran murid, dan konfirmasi honor tutor.

### 11.2 Apakah template bisa dikembalikan ke default?

Ya. Setiap template punya pratinjau, info **Placeholder tersedia**, dan tombol **Kembalikan default**. Template tidak boleh kosong.

### 11.3 Placeholder apa yang didukung?

- Template pengingat: `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, `{jam:menit}`.
- Template tagihan: `{nama_murid}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`.
- Konfirmasi pembayaran: `{nama_murid}`, `{nomor_invoice}`, `{nominal}`, `{tanggal_bayar}`, `{sisa_tagihan}`.
- Konfirmasi honor: `{nama_tutor}`, `{jumlah_sesi}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`, `{tanggal_bayar}`.

Placeholder ditulis persis seperti itu; teks lain ditampilkan apa adanya.

### 11.4 Mengapa tombol WhatsApp tidak aktif?

Karena penerima (murid/tutor) tidak punya nomor WhatsApp valid. Perbaiki nomor di data murid/tutor. Sebagai wayout, gunakan **Salin pesan** lalu kirim manual.

### 11.5 Apakah template ikut backup?

Ya. Template disimpan di pengaturan key-value, ikut export-import CSV, dan dikembalikan ke default saat Reset Data.

### 11.6 Apakah perubahan template berlaku untuk pesan lama?

Template dibaca saat pesan ditampilkan, sehingga perubahan berlaku untuk pesan yang **belum dikirim**. Pesan yang sudah terkirim di WhatsApp tidak berubah.

---

## 12. Backup, Restore, dan Import

### 12.1 Bagaimana cara backup data?

**⋮ → Export-Import Data → Export**. Aplikasi menghasilkan arsip berisi satu CSV per entitas (murid, tutor, kompetensi, ketersediaan, mapel, jadwal, presensi, tagihan, detail tagihan, pembayaran tagihan, pembayaran honor, detail pembayaran honor, pengaturan), plus `metadata.csv` berisi versi skema, versi aplikasi, waktu export, jumlah baris, dan checksum.

### 12.2 Apakah data yang sudah dihapus ikut ter-backup?

Record **soft-deleted** tetap diekspor karena masih dirujuk record lain; kolom `deleted_at` disertakan. Record yang sudah **hard delete** tidak ada di database sehingga tidak ikut.

### 12.3 Bagaimana cara restore?

**Export-Import Data → Import**, pilih file backup, tinjau pratinjau, lalu pilih mode. **Restore** mengganti seluruh database setelah konfirmasi dan backup otomatis. **Gabung** menambah data baru serta melewati/memperbarui data dengan ID sama.

### 12.4 Apakah import aman jika gagal di tengah?

Import dijalankan dalam satu transaksi. Jika gagal, database tidak berubah dan hasil menampilkan ringkasan serta file laporan error bila ada.

### 12.5 Apakah Import CSV sama dengan Import Excel?

Tidak. **Import CSV** adalah jalur backup/restore data aplikasi dengan struktur kolom yang dikenal. **Import Excel** adalah jalur onboarding dari spreadsheet bebas; aplikasi membantu memetakan kolom, lalu pengelola meninjau pratinjau.

### 12.6 Data apa yang diproses saat Import Excel?

Data dari file yang dipilih, dan hanya setelah pengelola menyetujui. File diproses oleh layanan bantuan otomatis; aplikasi tidak memproses atau mengirim data secara otomatis. Gunakan fitur ini sesuai ketentuan layanan dan kirim data seperlunya.

### 12.7 Bagaimana jika layanan bantuan gagal atau saya sedang offline?

Pengelola diarahkan ke **Import CSV** atau input manual. Import tetap dapat diselesaikan tanpa layanan bantuan.

### 12.8 Apakah hasil Import Excel langsung masuk database?

Tidak. Aplikasi hanya menghasilkan usulan. Pengelola melihat pratinjau (entitas, jumlah valid/gagal, peringatan, baris yang perlu dikoreksi) dan mengonfirmasi sebelum data disimpan. Hasil ini diperlakukan sebagai data tidak tepercaya dan divalidasi ulang.

### 12.9 Apakah file backup aman?

File backup berisi data pribadi. Simpan di lokasi aman, jangan bagikan tanpa perlindungan, dan jangan unggah ke tempat publik.

---

## 13. Pengaturan dan Reset Data

### 13.1 Apa isi menu Pengaturan?

Hanya **Versi aplikasi** (versi aplikasi + versi skema database), **Privacy policy** (`https://susantohenri.github.io/privacy-policy`), dan **Reset Data**. Tidak ada pengaturan pengingat backup, format tanggal, mata uang, atau template WhatsApp di dalamnya.

### 13.2 Bagaimana cara reset data?

Buka **Pengaturan → Reset Data**. Alurnya: unduh backup CSV lengkap → simpan file → konfirmasi ganda/ketik `RESET` → eksekusi. Aplikasi kembali ke kondisi kosong seperti pertama kali diinstal.

### 13.3 Apa saja yang dihapus saat reset?

Semua murid, tutor, mapel, jadwal, presensi, tagihan, pembayaran, pembayaran honor, dan pengaturan. Termasuk record soft-deleted. ID dan nomor urut direset; jenjang SD/SMP/SMA diisi ulang oleh seeder; template kembali default.

### 13.4 Apakah reset bisa dibatalkan?

Tidak. Tanpa file backup, data yang dihapus tidak dapat dipulihkan. Pastikan backup selesai terunduh dan tersimpan sebelum konfirmasi.

### 13.5 Kapan sebaiknya reset?

Saat memulai periode baru dengan data nol tetapi ingin menyimpan catatan historis di CSV, setelah menguji dengan data dummy, atau saat memindahkan aplikasi ke perangkat lain.

---

## 14. Hapus Data

### 14.1 Apa bedanya hard delete dan soft delete?

**Hard delete** menghapus record permanen dan record tidak ikut export. **Soft delete** mengisi `deleted_at`; record tetap disimpan untuk relasi historis, tidak tampil di daftar/pencarian/pilihan/dashboard, tetapi tetap ikut export.

### 14.2 Entitas mana yang bisa dihapus?

Murid, tutor, kompetensi tutor, ketersediaan tutor, dan jadwal. Mapel hanya bisa di-hard delete jika tidak dirujuk. Presensi bisa diubah/dihapus terbatas. Transaksi (tagihan, pembayaran, honor) tidak punya aksi hapus pengguna.

### 14.3 Mengapa data lama masih ada setelah dihapus?

Karena masih memiliki relasi transaksi, sehingga di-soft-delete sebagai arsip. Ini menjaga riwayat tagihan, pembayaran, dan honor tetap dapat diaudit.

### 14.4 Apakah data soft-deleted bisa muncul lagi?

Tidak di daftar aktif. Saat export-import, nilai `deleted_at` dipertahankan sehingga record tetap tersembunyi. Reset Data menghapusnya permanen.

### 14.5 Mengapa tagihan/pembayaran tidak punya tombol hapus?

Untuk menjaga jejak audit dan konsistensi keuangan. Salah input diselesaikan lewat **pembayaran koreksi** (tagihan) atau penyelesaian manual (honor).

---

## 15. Bantuan di Aplikasi

### 15.1 Apa itu fitur Bantuan?

Fitur bantuan di dalam aplikasi untuk menjawab pertanyaan tentang cara memakai lespri. Jawaban diambil dari dokumen Pusat Bantuan (FAQ) ini.

### 15.2 Di mana tombol Bantuan?

Buka **menu overflow ⋮ → Bantuan** di pojok kanan atas aplikasi. Bantuan bukan submenu Pengaturan, sehingga urutan menu **Mata Pelajaran, Pesan WhatsApp, Export-Import Data, Bantuan, Pengaturan** tetap.

### 15.3 Apakah Bantuan butuh internet?

Ya. Fitur ini opsional dan membutuhkan internet. Tanpa internet, gunakan pencarian Pusat Bantuan lokal atau buka FAQ lengkap di dalam aplikasi.

### 15.4 Apa sumber jawaban Bantuan?

Dokumen Pusat Bantuan lespri ini. Bantuan hanya menjawab berdasarkan dokumen tersebut. Jika jawabannya tidak ada di FAQ, Bantuan harus mengatakan informasinya belum tersedia, bukan mengarang.

### 15.5 Apakah Bantuan bisa mengubah data saya?

Tidak. Bantuan hanya menjawab pertanyaan. Fitur ini tidak dapat membuat jadwal, mencatat pembayaran, menghapus data, atau menjalankan aksi apa pun.

### 15.6 Data apa yang dikirim saat saya bertanya?

Hanya teks pertanyaan yang Anda ketik (dan dokumen FAQ publik). Data murid, tutor, tagihan, atau database lokal tidak dikirim. **Jangan mengetik data pribadi** (nama murid, nomor HP, nominal tagihan) ke kolom pertanyaan.

### 15.7 Bagaimana jika jawaban terasa salah?

FAQ adalah acuan. Periksa menu terkait di aplikasi atau buka FAQ lengkap di dalam aplikasi. Jika jawaban Bantuan bertentangan dengan FAQ, anggap FAQ yang benar dan laporkan sebagai masalah.

### 15.8 Apakah riwayat pertanyaan disimpan?

Tidak disimpan permanen. Riwayat percakapan hanya ada selama layar Bantuan terbuka dan dibersihkan saat ditutup.

### 15.9 Bisakah saya bertanya dalam bahasa selain Indonesia?

Sebaiknya gunakan bahasa Indonesia agar cocok dengan dokumen sumber. Bantuan diarahkan menjawab dalam bahasa Indonesia.

### 15.10 Apa yang harus saya lakukan jika Bantuan tidak tersedia?

Gunakan tombol **Cari di FAQ lokal** (pencarian kata kunci pada salinan FAQ di aplikasi) atau **Buka FAQ lengkap** di dalam aplikasi. Untuk masalah operasional mendesak, gunakan panduan di bagian 16.

---

## 16. Masalah Umum dan Solusinya

| Gejala | Kemungkinan penyebab | Solusi |
|---|---|---|
| Pengingat WhatsApp tidak muncul | Izin notifikasi ditolak, aplikasi di-force stop, atau optimasi baterai | Aktifkan izin notifikasi, buka aplikasi, matikan optimasi baterai; kirim pengingat manual **Kirim pengingat WA** dari Dashboard atau **Salin pesan**; pengingat manual tidak mengubah jadwal pengingat otomatis |
| Tombol WhatsApp disabled | Nomor murid/tutor kosong atau tidak valid | Perbaiki nomor di data murid/tutor; gunakan **Salin pesan** lalu kirim manual lewat SMS/telepon/perangkat lain |
| WhatsApp tidak terpasang atau offline | Aplikasi tidak dapat membuka `wa.me` | Gunakan **Salin pesan** lalu kirim manual lewat SMS/telepon/perangkat lain; cek koneksi; aplikasi tidak pernah mengirim pesan otomatis |
| Tutor tidak bisa dipilih | Tidak ada slot ketersediaan yang mencakup hari dan jam jadwal | Ubah hari/jam, pilih tutor lain, atau perbarui ketersediaan tutor; jadwal boleh tanpa tutor atau dinonaktifkan sementara |
| Muncul "Tutor tidak tersedia pada waktu jadwal" | Hari/jam diubah sehingga keluar dari slot ketersediaan | Kembalikan waktu, pilih tutor lain, atau perbarui ketersediaan; nonaktifkan jadwal bila perlu; ketersediaan tidak dapat di-override |
| Jadwal bentrok | Tutor atau murid sudah punya jadwal pada hari dan jam yang tumpang tindih | Ubah waktu jadwal atau pilih tutor lain; jika darurat isi **Alasan override konflik** agar alasan tercatat; atau nonaktifkan salah satu jadwal |
| Sesi tidak terselenggara (murid berhalangan) | Sesi batal, misalnya murid sakit | Jangan isi presensi; biarkan jadwal untuk kemunculan berikutnya, nonaktifkan sementara, atau ubah pola hari/jam; tidak ada jadwal pengganti ad-hoc |
| Sesi tidak muncul di Buat Tagihan | Belum ada Presensi, sudah masuk tagihan lain, atau di luar filter | Isi Presensi setelah sesi berakhir; cek tagihan yang sudah ada dan filter Sejak–Sampai |
| Presensi tidak bisa diubah/dihapus | Sudah dirujuk tagihan atau pembayaran honor | Sebelum dirujuk: ubah atau hapus lalu isi ulang. Setelah dirujuk: gunakan pembayaran koreksi untuk sisi tagihan, selesaikan honor manual, dan catat penjelasan di luar aplikasi; jangan hapus transaksi |
| Sesi sudah dibayar honor tetapi salah | Honor bersifat final dan tidak punya aksi hapus | Verifikasi riwayat honor, detail sesi, dan bukti **Kirim konfirmasi honor WA**; selesaikan selisih manual di luar aplikasi dengan bukti tertulis; usulkan fitur koreksi honor; MVP belum menyediakan alur koreksi honor |
| Nominal pembayaran salah input | Salah ketik nominal atau salah pilih tagihan | Jangan cari tombol hapus; pilih **Catat pembayaran koreksi**, isi nominal koreksi, tanggal, dan catatan alasan; verifikasi status dan sisa; kirim konfirmasi pembayaran untuk record koreksi |
| Tagihan tetap "Sebagian" (pembayaran terlambat) | Total pembayaran masih kurang | Catat pembayaran berikutnya (cicilan); kirim tagihan ulang lewat **Kirim tagihan WA**; follow-up manual; jangan hapus pembayaran |
| Kelebihan bayar tidak bisa dikembalikan | Aturan aplikasi: kelebihan bersifat final | Selesaikan manual di luar aplikasi dengan bukti tertulis; jangan hapus record; **pembayaran koreksi** hanya untuk salah input, bukan untuk membatalkan kelebihan; tunjukkan **selisih bayar** di detail Murid/Tutor |
| Salah tarif atau honor | Tarif/honor keliru diisi, transaksi sudah terbit | Edit jadwal untuk kemunculan berikutnya; transaksi lama tidak berubah karena snapshot Presensi; koreksi pembayaran untuk murid; eskalasi honor |
| Salah pilih murid/tutor bernama sama | Ada dua murid/tutor dengan nama mirip | Verifikasi telepon, kelas, atau domisili di detail sebelum transaksi; tambahkan pembeda di catatan |
| Tagihan atau honor ganda | Tombol ditekan dua kali atau dua perangkat mencatat bersamaan | Refresh daftar, verifikasi record; jangan hapus transaksi; gunakan pembayaran koreksi untuk sisi tagihan; eskalasi honor; laporkan bila tetap ganda |
| Tidak bisa menghapus mapel | Masih dirujuk jadwal atau kompetensi | Hapus/ubah relasinya lebih dulu |
| Data hilang setelah ganti perangkat atau perangkat rusak | Belum restore backup | Restore backup CSV terakhir ke perangkat baru; jika belum ada backup, input ulang dari catatan manual/WhatsApp |
| Import Excel gagal atau hasilnya aneh | Offline, layanan bantuan otomatis gangguan, file bermasalah, atau kolom salah dipetakan | Jika hasil aneh, jangan konfirmasi: perbaiki baris di pratinjau atau batalkan; coba lagi saat jaringan stabil; file besar diulang; fallback ke Import CSV atau input manual |
| Backup/restore CSV gagal atau file korup | File terpotong, versi skema beda, atau ruang penyimpanan kurang | Gunakan backup sebelumnya; cek versi aplikasi/skema dan file; jangan restore paksa; perbaiki CSV manual lalu import ulang; import yang gagal tidak mengubah database |
| Data ganda setelah import | File berisi ID atau baris duplikat (mis. nama+telepon sama) | Pilih skip/update pada mode Gabung; bersihkan spreadsheet; import ulang; restore backup sebelum import bila perlu; jangan hapus transaksi dengan edit manual |
| Data yang sudah dihapus muncul kembali | Record diimpor tanpa `deleted_at` | Import ulang dengan `deleted_at`; verifikasi export; jangan pakai arsip untuk transaksi baru |
| File spreadsheet mencurigakan atau berisi formula | File dari sumber tidak aman | Tolak file mencurigakan; buka file hanya di lingkungan aman; gunakan CSV bersih |
| Aplikasi lambat | Data besar / perangkat kelas bawah | Gunakan filter hari/status/tanggal sesi, export arsip, reset setelah backup untuk memulai periode baru |
| Tanggal atau pengingat bergeser setelah zona waktu berubah | Perangkat pindah zona waktu | Periksa tanggal setelah perubahan zona; ubah jadwal/pengingat bila perlu; samakan zona waktu perangkat |
| Riwayat terasa hilang setelah menghapus data | Record masih dirujuk transaksi sehingga di-soft-delete | Riwayat tetap di arsip; jangan edit database langsung; restore backup/import bila perlu; gunakan arsip untuk audit |
| Reset data tidak sengaja | Merasa tombol reset hanya menghapus filter | Batalkan bila belum konfirmasi; jika sudah terjadi, restore backup otomatis yang dibuat sebelum reset atau backup terakhir; tanpa backup data tidak dapat dipulihkan |
| Aplikasi tertutup atau crash saat menyimpan | Proses berhenti di tengah transaksi | Buka ulang aplikasi, verifikasi data, ulangi aksi; restore backup jika database rusak |
| Export/import/reset ditolak: penyimpanan penuh | Ruang tidak cukup | Kosongkan ruang atau simpan backup ke penyimpanan eksternal; ulangi aksi; jangan hapus database manual |
| Tidak bisa mengirim data ke layanan bantuan otomatis (data pribadi) | Data pribadi tidak boleh dikirim | Batalkan pengiriman; gunakan Import CSV lokal atau input manual; simpan backup di lokasi aman dan jangan bagikan tanpa perlindungan |
| "Belum ada data?" tidak muncul | Database tidak benar-benar kosong | Ini perilaku benar; empty state hanya untuk database kosong |
| Jadwal tidak tampil di agenda hari ini | Jadwal Nonaktif atau pola hari berbeda | Aktifkan jadwal manual dan cek pola hari; cek daftar jadwal murid |
| Tidak bisa mengaktifkan jadwal | Murid berstatus Nonaktif | Aktifkan murid lebih dulu; setelah itu aktifkan jadwal secara manual (tidak auto-aktif) |
| Pengingat dobel | Seharusnya tidak terjadi (nama pekerjaan unik) | Buka ulang aplikasi agar rekonsiliasi berjalan; laporkan jika tetap dobel |
| Bantuan menjawab salah atau tidak tersedia | Cache FAQ kedaluwarsa, offline, atau jawaban di luar FAQ | Buka **Buka FAQ lengkap** di aplikasi dan cocokkan; offline gunakan **Cari di FAQ lokal**; jangan bertransaksi berdasarkan jawaban yang tidak ada di FAQ; laporkan pertanyaan + jawaban tanpa data pribadi |

---

## 17. Yang Tidak Didukung Aplikasi

Hal berikut **sengaja tidak ada** di MVP:

- Login, multi-user, role/permission, dan akun tutor/orang tua.
- Sinkronisasi cloud, server pusat, dan multi-perangkat realtime.
- WhatsApp otomatis (bot/API resmi); aplikasi hanya membuka `wa.me`.
- Tagihan manual, jenis tagihan, jatuh tempo, diskon, penyesuaian, dan data wali.
- Metode pembayaran dan nomor referensi.
- Rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, dan period lock.
- Laporan laba-rugi, grafik, dan analitik keuangan.
- Paket les prabayar.
- Pembatalan satu kemunculan sesi, jadwal ad-hoc/one-off, dan frekuensi selain mingguan.
- Status batal/tidak hadir.
- Penghapusan pembayaran yang sudah tercatat.
- Pengembalian/koreksi kelebihan bayar di dalam aplikasi.
- Database nilai/rapor, bank soal, dan inventaris.

Jika kebutuhan Anda di luar daftar ini, catat sebagai umpan balik produk; jangan memaksakan alur yang tidak didukung.

---

## 18. Aturan Inti Ringkas

| Topik | Aturan |
|---|---|
| Dasar keuangan | Hanya **Presensi** (sesi terlaksana) yang bisa ditagih dan dihitung honor |
| Snapshot | Presensi menyimpan murid, mapel, tutor, `tarif_murid`, `honor_tutor`; transaksi lama tidak berubah saat jadwal diubah |
| Satu sesi | Satu Presensi = satu tagihan = satu pembayaran honor |
| Tagihan | Satu tagihan hanya untuk satu murid; total = subtotal; tanpa diskon |
| Status tagihan | Turunan dari pembayaran: Belum Bayar / Sebagian / Lunas |
| Pembayaran | Boleh kurang/lebih; lebih bayar final dan tidak dapat dikembalikan lewat aplikasi |
| Koreksi pembayaran | Lewat **pembayaran koreksi** (record baru); record asli tidak dihapus |
| Honor | Dari snapshot `Presensi.honor_tutor`; tidak tergantung pembayaran murid; final |
| Jadwal | Pola mingguan hari + jam; tanpa tanggal; ubah = reschedule semua kemunculan berikutnya |
| Libur | Jangan isi Presensi; tidak ada status batal |
| Ketersediaan tutor | Wajib cocok jika tutor dipilih; tidak dapat di-override |
| Konflik jadwal | Dapat di-override dengan alasan tercatat |
| Status | Murid/tutor/jadwal hanya Aktif/Nonaktif; nonaktif murid → semua jadwal nonaktif |
| Hapus | Tanpa relasi hard delete; berelasi soft delete; mapel dirujuk tidak bisa dihapus |
| Presensi terkunci | Setelah masuk tagihan atau pembayaran honor |
| Backup | CSV lengkap + metadata; soft-deleted ikut; restore mengganti seluruh database |
| Reset | Backup dulu, konfirmasi ganda, hard delete semua, seeder jenjang diisi ulang |
| Import Excel | Opsional, butuh internet, hanya usulan, tidak menulis sebelum konfirmasi |
| Bantuan | Hanya menjawab dari FAQ; tidak mengubah data; sumber Pusat Bantuan lespri |

---

## 19. Dokumen Terkait

- [README.md](README.md) — acuan produk utama (termasuk menu Keuangan, navigasi, field wajib/opsional, dan alur end-to-end).
- [TEST_CASES.md](TEST_CASES.md) — test case dan wayout.
- [FITUR_DISKUSI.md](FITUR_DISKUSI.md) — fitur dan usulan yang masih perlu didiskusikan.
