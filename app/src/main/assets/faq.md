# Pusat Bantuan lespri (FAQ)

> Dokumen ini adalah **satu-satunya sumber jawaban** untuk **Asisten Lespri** (fitur Bantuan) di aplikasi lespri untuk cara memakai, menu, aturan, dan troubleshooting. Untuk pertanyaan kondisi data, Asisten Lespri juga dapat memakai ringkasan data lokal read-only untuk topik whitelist. Jika sebuah pertanyaan tidak terjawab di sini atau tidak ada datanya di konteks, Asisten Lespri harus mengatakan bahwa informasinya belum tersedia di Pusat Bantuan — bukan mengarang fitur atau aturan baru.
>
> Dokumen ini menjelaskan **cara memakai aplikasi**, bukan spesifikasi teknis. Acuan produk utama tetap [README.md](README.md). Jika ada perbedaan, README.md yang berlaku.
>
> **Pemeliharaan:** setiap perubahan pada aplikasi wajib memperbarui dokumen ini pada commit yang sama (naikkan **Versi dokumen** dan **Terakhir diperbarui**).

**Versi dokumen:** 2.30 · **Terakhir diperbarui:** 27 Desember 2026 · **Berlaku untuk:** aplikasi lespri MVP · **Bahasa:** Indonesia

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

---

## 1. Tentang Aplikasi

### 1.1 Apa itu lespri?

Lespri adalah aplikasi Android **offline-first** untuk mengelola operasional agen les privat / bimbel rumahan dengan model *Managed Tutoring Agency*. Aplikasi membantu pengelola mempertemukan murid dengan tutor freelance, mengatur jadwal, mencatat presensi, menagih orang tua, membayar honor tutor, dan memantau margin per pertemuan.

### 1.2 Siapa yang memakai aplikasi ini?

Hanya **Pengelola Les/Admin**. Aplikasi dibuka langsung tanpa login atau akun. Murid/orang tua dan tutor **tidak memiliki akun** di aplikasi; data mereka dicatat oleh pengelola.

### 1.3 Apakah aplikasi butuh internet?

Tidak untuk fitur inti. Seluruh data tersimpan lokal dan aplikasi berjalan tanpa internet. Internet hanya dibutuhkan untuk fitur opsional **Asisten Lespri** (chatbot bantuan di Dashboard).

### 1.4 Di mana data saya disimpan?

Di database lokal perangkat Android. Tidak ada server, sinkronisasi cloud, atau akun admin. Karena itu, **backup ZIP adalah tanggung jawab pengelola**.

### 1.5 Apakah aplikasi mengirim data saya ke luar?

Tidak otomatis. Data hanya keluar jika pengelola mengetik pertanyaan di **Asisten Lespri** lalu menekan **Kirim**. Pesan WhatsApp dibuka lewat tautan `wa.me` saat pengelola menekan tombol; aplikasi tidak mengirim pesan otomatis.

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

### 2.2 Bagaimana cara menambah data pertama?

Buka menu sesuai data yang ingin ditambahkan (misalnya **Murid** atau **Tutor**), lalu tekan tombol bulat **+** di kanan bawah layar. Tombol **+** yang sama ada di daftar **Murid**, **Tutor**, **Jadwal**, dan **Tagihan Murid** (membuka **Buat Tagihan**). Jika sudah punya file backup ZIP (berisi CSV per entitas), gunakan **menu overflow ⋮ → Backup & Pulihkan Data → Pulihkan dari Backup** untuk restore.

### 2.3 Apakah saya bisa memakai aplikasi tanpa menyiapkan apa pun?

Bisa. Data jenjang **SD, SMP, SMA** sudah tersedia otomatis. Pengelola dapat langsung menambah murid, tutor, mata pelajaran, lalu jadwal.

### 2.4 Apakah ada batas jumlah data?

Tidak ada batas keras di rencana MVP, tetapi perangkat kelas bawah dapat melambat pada ribuan record. Gunakan filter, export backup ZIP, lalu reset setelah backup untuk memulai periode baru.

### 2.5 Bagaimana cara mengosongkan filter teks dengan cepat?

Setiap kolom pencarian atau filter teks bebas punya tombol **✕** di sisi kanan kolom saat berisi teks. Tekan **✕** untuk langsung mengosongkan kata kunci tanpa menghapus huruf satu per satu. Tombol ini ada di pencarian **Murid**, **Tutor**, **Tagihan Murid**, **Mata Pelajaran**, **Jenjang**, **Kelas**, dan **FAQ**. Setiap halaman yang memiliki filter (Murid, Tutor, Jadwal, Tagihan Murid, Buat Tagihan, Honor Tutor) juga punya tombol **Hapus filter** untuk mengembalikan semua filter dan pencarian ke tampilan awal. Filter tanggal dan field tanggal juga punya ikon **✕** di sisi kanan field saat tanggal sudah terisi; ketuk ikon itu untuk mengosongkan tanggal tanpa membuka pemilih tanggal.

### 2.6 Bagaimana perilaku tombol back dan navigasi bawah?

Tab navigasi bawah selalu membuka halaman tab yang ditekan. Saat Anda membuka detail atau form, tab bagian itu tetap tersorot: **Murid** untuk detail/form murid, **Tutor** untuk detail/form tutor, **Jadwal** untuk detail/form jadwal dan presensi, serta **Keuangan** untuk detail tagihan. Tab **Dashboard** selalu membuka Dashboard, termasuk setelah membuka halaman dari **Aksi Cepat** atau menu overflow. Halaman yang dibuka dari menu overflow **⋮** (Mata Pelajaran, Jenjang, Kelas, Pesan WhatsApp, Backup & Pulihkan Data, Pengaturan) berdiri sendiri dan tidak ikut tersimpan di state tab. Tombol back dari halaman overflow kembali ke **Dashboard**.

---

## 3. Dashboard

### 3.1 Apa isi Dashboard?

Dashboard adalah daftar kerja, bukan layar analitik. Urutannya: **Aksi Cepat**, **Jadwal Hari Ini**, **Perlu Dikerjakan**, lalu **Peringatan Dasar** dengan tombol aksi. Keempat bagian itu berupa kartu **accordion** yang bisa dibuka/ditutup dengan mengetuk header; hanya satu yang terbuka pada satu waktu dan ringkasan tiap bagian tetap tampil di header saat tertutup sehingga outline Dashboard terlihat sejak awal. Saat dibuka, **Aksi Cepat** (paling atas) otomatis terbuka; bagian lain tertutup.

### 3.2 Apa saja Aksi Cepat di Dashboard?

Buat jadwal, tambah murid, catat pembayaran, bayar honor tutor, dan export backup.

### 3.3 Bagaimana jadwal hari ini ditentukan?

Dari **pola `hari` + jam** jadwal berstatus **Aktif**, bukan dari kolom tanggal, dikurangi **pengecualian** yang berlaku hari ini. Jadwal yang sudah ditandai **Libur** atau **Batal** pada tanggal itu tidak tampil. Bila ada **Pindah**, sesi **Sesi Pengganti** tampil pada tanggal pengganti dengan jam pengganti dan penanda **[Sesi Pengganti]** beserta tanggal asal (lihat 7.19–7.21). Jadwal pola hari ini tampil dengan jam, murid, nama tutor (atau **Belum ada tutor** berwarna merah bila kosong), mapel, dan status. Status **Izin**, **Sakit**, **Alpa**, dan **Terlewat** pada badge juga tampil merah agar cepat terlihat.

Di atas daftar tampil ringkasan jumlah sesi dan jumlah yang belum presensi (mis. "12 sesi · 3 belum presensi"). Mengetuk kartu jadwal membuka **Detail Jadwal**. Badge **Sedang berlangsung** tampil saat sesi sedang berjalan, dan **Terlewat** tampil saat sesi sudah berakhir tanpa presensi hari ini. Bila presensi kemunculan hari ini sudah diisi, tombol presensi menjadi **Sudah diisi** dan nonaktif.

### 3.8 Bagaimana mencari data dengan cepat?

Tekan ikon **cari** di bagian atas **Dashboard**. Layar **Pencarian** mencari murid (nama, telepon, nama wali), tutor (nama), tagihan (nomor invoice), dan mata pelajaran (nama). Setiap kategori menampilkan maksimal 10 hasil dengan tombol **Lihat semua**. Hasil murid, tutor, dan tagihan membuka halaman detailnya; hasil mata pelajaran membuka daftar **Jadwal** dengan filter Mapel tersebut.

### 3.4 Apa arti angka di "Perlu Dikerjakan"?

Lima angka ringkas yang masing-masing menaut ke halaman kerja dengan tujuan dan filter awal yang jelas. Saat dibuka dari Dashboard, filter tampil sebagai chip aktif yang dapat diubah atau dihapus; jumlah baris hasil filter sama dengan angka di Dashboard.

- **Presensi belum ditagih** → **Keuangan → Buat Tagihan** (tujuan: menagih sesi terlaksana yang belum masuk tagihan). Filter awal: **Murid: Semua murid**, **Status sesi: Belum ditagih**, **Sejak–Hingga kosong**.
- **Tagihan belum lunas** → **Keuangan → Tagihan Murid** (tujuan: menindaklanjuti tagihan terbit yang belum lunas). Filter awal: **Status bayar: Belum Lunas** (Belum Bayar + Sebagian), **Murid: Semua murid**, **Cari kosong**.
- **Honor tutor belum dibayar** → **Keuangan → Honor Tutor** (tujuan: membayar honor tutor per sesi terlaksana yang belum dibayar). Filter awal: **Status honor: Belum dibayar**, **Tutor: Semua tutor** (daftar dikelompokkan per tutor), **Tanggal sesi awal–akhir kosong**.
- **Jadwal Aktif tanpa tutor** → halaman **Jadwal** (tujuan: mengelola pola jadwal rutin mingguan dan melengkapi tutor pada jadwal aktif). Filter awal: **Status: Aktif**, **Tutor: Belum ada tutor**.
- **Murid Aktif tanpa jadwal** → halaman **Murid** (tujuan: mengelola data murid dan memastikan setiap murid aktif punya jadwal). Filter awal: **Status: Aktif**, **Jadwal: Belum punya jadwal**.

Setiap halaman tujuan menampilkan baris tujuan di bagian atas dan aksi penyelesai item: **Terbitkan Tagihan**, **Catat Pembayaran**, **Bayar honor**, **Atur Tutor**, atau **Buat Jadwal**.

### 3.9 Bagaimana tombol presensi di Dashboard bekerja?

Tombol kehadiran memakai status: **Belum mulai** (belum jam mulai), **Sesi belum selesai** (sesi berjalan), dan **Catat Kehadiran** (sesi sudah berakhir dan belum ada status kehadiran hari ini); hanya **Catat Kehadiran** yang aktif dan membuka form. Form memilih status **Hadir / Izin / Sakit / Alpa** (Alpa = tidak hadir tanpa keterangan). Bila kehadiran sudah tersimpan, tombol berubah menjadi **Sudah diisi** (Hadir) atau **Sudah dicatat** (Izin/Sakit/Alpa) dan nonaktif. Badge **Terlewat** dan angka **belum presensi** tidak menghitung sesi yang berstatus Izin/Sakit/Alpa.

Untuk **Sesi Pengganti**, kartu juga punya aksi **Catat Kehadiran** (setelah jam pengganti selesai) serta **Ubah Pengganti / Batalkan Sesi** untuk mengubah pengganti atau membatalkannya (lihat 7.23).

Kartu **Cuti Sudah Berakhir** muncul di Dashboard bila tanggal kembali les murid berstatus **Cuti** sudah tiba atau lewat, dengan tombol **Aktifkan Lagi**.

### 3.5 Kapan peringatan backup muncul?

Jika backup terakhir **lebih dari 7 hari**. Tombol **Backup sekarang** membuka layar Backup & Pulihkan Data.

### 3.6 Kapan tulisan "Belum ada data?" muncul?

Hanya jika sistem mendeteksi database **benar-benar kosong**, bukan karena satu daftar kosong. Saat itu tersedia ajakan menambah data pertama (misalnya **Tambah Murid**) dan pilihan **Pulihkan dari Backup** untuk restore backup.

### 3.7 Mengapa jadwal saya tidak muncul di Dashboard hari ini?

Periksa: status jadwal harus **Aktif**, pola `hari` harus sama dengan hari ini, dan muridnya tidak nonaktif (nonaktif murid membuat semua jadwalnya nonaktif).

---

## 4. Murid

### 4.1 Data apa saja yang disimpan untuk murid?

Nama, jenjang (SD/SMP/SMA), kelas (dropdown dari data master kelas), alamat/lokasi belajar, telepon/WhatsApp, catatan, nama wali (opsional), dan status **Aktif/Cuti/Nonaktif**. Hanya **nama** yang wajib. Telepon boleh disimpan meskipun formatnya tidak valid; data tetap tersimpan, tetapi tombol WhatsApp dinonaktifkan sampai nomor diperbaiki. Pengiriman WA memakai nomor utama murid.

### 4.2 Mengapa tidak ada input status di form tambah/ubah murid?

Murid baru otomatis **Aktif**. Status hanya diubah lewat aksi eksplisit pada detail murid: **Nonaktifkan**/**Aktifkan**, atau **Mulai Cuti** (khusus murid **Aktif**).

### 4.3 Apa yang terjadi jika murid dinonaktifkan?

Semua jadwal milik murid tersebut ikut menjadi **Nonaktif**. Murid **Nonaktif** tidak muncul di dropdown pembuatan jadwal dan tidak dapat dibuatkan jadwal baru. Riwayat presensi, tagihan, dan pembayaran tetap ada.

### 4.4 Jika murid diaktifkan kembali, apakah jadwalnya otomatis aktif?

Tidak. Jadwal tetap **Nonaktif** dan harus diaktifkan manual selama murid berstatus **Aktif**.

### 4.4a Bagaimana cara mencatat cuti sementara murid?

Buka detail murid **Aktif** → **Mulai Cuti** → pilih **Tanggal kembali les** (wajib setelah hari ini) → **Mulai Cuti**. Semua jadwal **Aktif** murid dinonaktifkan sementara; jadwal yang sudah nonaktif sebelumnya tidak ikut aktif lagi. Selama cuti, murid tidak dapat dibuatkan jadwal baru dan jadwalnya tidak dapat diaktifkan. Tombol **Aktifkan Lagi** (dari detail murid atau kartu **Cuti Sudah Berakhir** di Dashboard) mengembalikan murid ke **Aktif** dan hanya mengaktifkan jadwal yang dinonaktifkan karena cuti. Tombol **Ubah Tanggal Kembali Les** mengubah tanggal kembali selama cuti; **Nonaktifkan** mengakhiri cuti dan menjadikan murid **Nonaktif**. Aplikasi juga menjadwalkan notifikasi lokal **Cuti sudah berakhir** pada pukul 08.00 tanggal kembali bila izin notifikasi aktif. Riwayat kehadiran, tagihan, dan pembayaran lampau tidak berubah.

### 4.4b Apa beda Cuti dan Nonaktif?

**Cuti** adalah jeda sementara dengan tanggal kembali les; jadwal yang dinonaktifkan karena cuti aktif lagi otomatis saat murid diaktifkan lagi. **Nonaktif** adalah status tanpa tanggal kembali les; saat murid diaktifkan, jadwal tetap **Nonaktif** dan harus diaktifkan satu per satu.

### 4.5 Bagaimana cara mencari murid?

Cari berdasarkan nama, telepon, nama wali, atau nama mata pelajaran jadwal murid, lalu filter berdasarkan status (**Semua/Aktif/Cuti/Nonaktif**), jenjang, kelas (dropdown), dan kepemilikan jadwal (**Semua/Sudah punya/Belum punya jadwal**). Tombol **✕** di kolom cari langsung mengosongkan kata kunci.

### 4.6 Apa isi halaman detail murid?

Biodata, alamat, telepon, nama wali (bila diisi), status cuti (bila ada), daftar jadwal per mata pelajaran (pola mingguan), ringkasan kehadiran (**Hadir/Izin/Sakit/Alpa**), riwayat kehadiran gabungan (Presensi dan Ketidakhadiran), tagihan, dan riwayat pembayaran. Halaman detail (Detail Murid, Detail Tutor, Detail Jadwal, dan Detail Tagihan) memakai kartu **accordion** yang bisa dibuka/ditutup dengan ringkasan di header (bagian pertama terbuka default, tombol aksi utama tetap terlihat di luar accordion). Pada daftar dan detail, tulisan **Belum ada tutor** serta status ketidakhadiran **Izin/Sakit/Alpa** disorot merah agar mudah dikenali. Riwayat pembayaran diakhiri **baris selisih bayar** (`total pembayaran − total tagihan`). Tersedia tombol **Telepon** (membuka pemanggil) dan **Kirim WA** (membuka WhatsApp murid; nonaktif bila nomor tidak valid).

### 4.7 Apa tombol cepat di detail murid?

**Buat Jadwal** dan **Buat Tagihan** (hanya tampil bila ada sesi Presensi murid yang belum ditagih).

### 4.8 Apa yang terjadi jika murid dihapus?

Jika belum punya relasi, data di-**hard delete** permanen. Jika sudah punya relasi/transaksi, data di-**soft delete** (`deleted_at`) dan disimpan sebagai arsip agar riwayat tetap utuh.

### 4.9 Apakah saya bisa mengubah data jenjang?

Bisa. Buka **menu overflow ⋮ → Jenjang** untuk menambah, mengubah, atau menghapus data jenjang (SD, SMP, SMA, dan kustom). Jenjang baru akan otomatis muncul di pilihan jenjang pada form Murid dan dialog Kompetensi Tutor. Jenjang yang sudah dipakai murid atau kompetensi tutor **tidak dapat dihapus** hingga relasinya diubah atau dihapus terlebih dahulu.

### 4.10 Apakah saya bisa mengubah data kelas?

Bisa. Buka **menu overflow ⋮ → Kelas** untuk menambah, mengubah, atau menghapus data kelas. Secara default tersedia kelas **1** sampai **12**. Nama kelas bebas dan tidak harus angka (misalnya `TK A`, `7A`, `Alumni`, `4A`, `Mahasiswa`, `IELTS`, atau `CPNS`). Form Kelas dan form Murid menampilkan catatan contoh nama bebas ini. Kelas baru otomatis muncul di dropdown kelas pada form Murid dan filter daftar Murid. Mengubah nama kelas ikut mengubah data murid yang memakainya. Kelas yang sudah dipakai murid **tidak dapat dihapus** hingga murid tersebut diubah atau dihapus.

### 4.11 Bagaimana menandai murid yang perlu perhatian khusus?

Belum ada penanda khusus. Untuk sementara, tulis kebutuhan/preferensi di **catatan** murid.

---

## 5. Tutor, Kompetensi, dan Ketersediaan

### 5.1 Data apa saja yang disimpan untuk tutor?

Nama, telepon, catatan, domisili, rekening bank, status **Aktif/Nonaktif**, kompetensi per mata pelajaran dan jenjang, serta slot ketersediaan rutin mingguan. Hanya **nama** yang wajib. Setelah tutor baru disimpan, aplikasi menawarkan dialog **Tambah Kompetensi** (pilih mapel dan jenjang) atau **Lewati**.

### 5.2 Bagaimana menambah kompetensi tutor?

Buka detail tutor → **Kompetensi** → pilih mata pelajaran dan jenjang. Jika mapel belum ada, gunakan **Mapel tidak ada di daftar? Tambah** di pemilih mapel; setelah disimpan, mapel baru langsung terpilih dan isian lain tetap. Untuk menghapus kompetensi, tekan **Hapus** lalu konfirmasi; pilih **Batal** bila tidak jadi.

### 5.3 Bagaimana mengatur ketersediaan tutor?

Tambahkan slot rutin mingguan: hari, jam mulai, dan jam selesai. Jam mulai dan jam selesai dipilih lewat pemilih jam 24 jam (bukan ketik teks). Saat jam mulai dipilih dan jam selesai masih kosong, jam selesai terisi otomatis satu jam setelah jam mulai dan tetap dapat diubah. Jika jam selesai tidak setelah jam mulai, field menampilkan pesan. Slot inilah yang dipakai untuk memvalidasi jadwal dan mencocokkan tutor. Untuk menghapus slot, tekan **Hapus** lalu konfirmasi; pilih **Batal** bila tidak jadi.

### 5.4 Mengapa tutor tampil disabled saat membuat jadwal?

Semua tutor selalu tampil pada pilihan tutor. Tutor yang cocok tampil paling atas. Tutor yang tidak cocok tetap tampil di bawahnya dengan satu alasan ketidakcocokan pertama sesuai urutan: **status** (Tutor nonaktif), **kompetensi** (Tidak berkompetensi pada mapel/jenjang ini), **ketersediaan** (Tidak tersedia pada waktu ini), lalu **jadwal** (Bentrok jadwal lain pada waktu ini). Hanya tutor yang cocok yang dapat dipilih; tutor lain tampil nonaktif.

### 5.5 Bisakah ketersediaan tutor atau konflik jadwal di-override?

Tidak. Ketidakcocokan ketersediaan dan konflik jadwal (tutor atau murid bentrok) sama-sama tidak dapat di-override. Ubah hari/jam jadwal, pilih tutor lain, perbarui ketersediaan tutor, atau nonaktifkan salah satu jadwal.

### 5.6 Apa itu tabel "Jadwal yang Cocok"?

Tabel di halaman detail tutor yang menampilkan jadwal mendatang **Aktif** yang belum punya tutor dan lolos syarat: tutor aktif, kompetensi mapel+jenjang cocok, slot ketersediaan mencakup jam jadwal, dan tidak bentrok. Tidak ada layar terpisah untuk fitur ini.

### 5.7 Bagaimana skor kecocokan dihitung?

**100** jika semua syarat wajib terpenuhi, **+20** jika domisili tutor cocok secara teks dengan alamat murid atau lokasi jadwal. Domisili bukan syarat wajib karena alamat berupa teks bebas dan aplikasi tidak memakai peta.

### 5.8 Bagaimana cara menetapkan tutor ke jadwal?

Tekan **Tetapkan** pada baris jadwal, lalu konfirmasi. Sistem memeriksa ulang syarat wajib; jika masih valid, tutor disimpan pada jadwal. Jika tidak valid, penetapan dibatalkan beserta alasannya.

### 5.9 Mengapa filter domisili tidak ada di daftar tutor?

Memang tidak disediakan. Filter tutor hanya mata pelajaran, jenjang, dan status. Domisili hanya menjadi nilai tambah pada skor kecocokan.

### 5.10 Bagaimana cara membayar honor tutor dari detail tutor?

Tekan **Bayar honor**; halaman Honor Tutor terbuka dengan tutor sudah terpilih. Atur rentang tanggal, centang sesi, lalu isi nominal dan tanggal bayar.

### 5.11 Apa yang terjadi jika tutor dihapus?

Tanpa relasi → hard delete. Dengan relasi → soft delete tanpa menghapus riwayat honor dan jadwal. Tutor nonaktif tidak muncul di rekomendasi/picker sampai diaktifkan. Menonaktifkan tutor otomatis **melepas semua jadwalnya** (`tutor_id` dikosongkan) tanpa mengubah status jadwal; jadwal tampil sebagai **Belum ada tutor**, pengingatnya dibatalkan, dan jadwal masuk hitungan Dashboard **Jadwal Aktif tanpa tutor**.

---

## 6. Mata Pelajaran

### 6.1 Di mana mengelola mata pelajaran?

Di menu overflow **⋮ → Mata Pelajaran**. Katalog hanya berisi **nama**; tidak ada status, jenjang, durasi, tarif, atau honor default.

### 6.2 Mengapa mata pelajaran tidak bisa dihapus?

Mapel yang masih dirujuk jadwal atau kompetensi tutor **tidak dapat dihapus**, baik hard maupun soft delete. Hapus dulu relasinya, atau biarkan mapel tersebut. Mapel tanpa relasi di-hard delete permanen.

### 6.3 Bagaimana menambah mapel tanpa keluar dari form?

Di form Kompetensi Tutor atau form buat/ubah Jadwal, pilih **Mapel tidak ada di daftar? Tambah**, isi nama, simpan, lalu kembali ke form asal dengan mapel baru sudah terpilih.

### 6.4 Bagaimana mencegah mapel duplikat?

Saat mengetik nama, sistem menampilkan mapel yang mirip. Nama yang sama persis (tanpa peka huruf besar/kecil dan spasi tepi) langsung dipilih dan tidak membuat duplikat.

### 6.5 Apakah tarif dan honor diatur per mata pelajaran?

Tidak. Tarif murid dan honor tutor diisi langsung saat membuat atau mengubah **jadwal**.

---

## 7. Jadwal

### 7.1 Apa bentuk data jadwal?

Satu jadwal adalah **pola rutin mingguan**: satu hari (Senin–Minggu) + jam mulai + jam selesai. Tidak ada input tanggal, tanggal mulai/akhir, frekuensi, jadwal satu kali (*one-off*), atau jadwal ad-hoc. Meskipun begitu, form **Tambah Jadwal** dapat memilih beberapa hari sekaligus dan membuat satu jadwal per hari. Lihat 7.18.

### 7.2 Field apa saja yang diisi saat membuat jadwal?

Murid (wajib; hanya murid **Aktif** yang muncul di dropdown; pilihan murid menampilkan **Nama (SD Kelas 4)**, dan bagian yang datanya kosong tidak ditampilkan sehingga jika jenjang dan kelas kosong cukup nama), mata pelajaran (wajib), tutor (opsional), hari (wajib; di form **Tambah Jadwal** boleh pilih beberapa hari sekaligus), jam mulai dan selesai (wajib; dipilih lewat pemilih jam 24 jam, bukan ketik teks), tarif murid per pertemuan (wajib), honor tutor per pertemuan (wajib, boleh 0), lokasi belajar (opsional, default alamat murid), dan catatan.

### 7.3 Apakah jadwal boleh tanpa tutor?

Boleh. Tutor dapat dikosongkan dan diisi kemudian lewat **Tetapkan** atau **Ganti tutor**.

### 7.4 Apa yang terjadi jika tutor/murid punya jadwal bentrok?

Sistem memblokir simpan. Konflik jadwal tidak dapat di-override; ubah hari/jam jadwal, pilih tutor lain, atau nonaktifkan salah satu jadwal. Bila Anda membuat beberapa hari sekaligus, satu hari yang bentrok membatalkan seluruh batch: tidak ada jadwal yang tersimpan dan pesan menyebut nama harinya.

### 7.5 Apa arti "mengubah jadwal = reschedule"?

Perubahan berlaku untuk **semua sesi berikutnya**. Untuk mengatur **satu pertemuan** tanpa mengubah pola, buka detail jadwal → **Atur Libur / Batal / Pindah** (lihat 7.6 dan 7.19).

### 7.6 Bagaimana jika satu tanggal libur?

Buka **Jadwal** → buka detail jadwal → **Atur Libur / Batal / Pindah** → pilih tanggal → pilih **Libur** → **Simpan**. Sesi pada tanggal itu hilang dari Dashboard, daftar jadwal, dan hitungan belum presensi, pengingatnya dibatalkan, dan pola mingguan tidak berubah. Untuk meliburkan banyak tanggal sekaligus, pakai **Libur Beberapa Tanggal** (lihat 7.24). Tidak ada catatan kehadiran, tagihan, atau honor untuk tanggal libur.

### 7.7 Bagaimana menghentikan les yang sudah selesai?

**Nonaktifkan jadwal** (dengan konfirmasi lebih dulu dari detail jadwal). Ini menghentikan kemunculan serta pengingat berikutnya dan membuat jadwal hilang dari **Dashboard** (Jadwal Hari Ini), tanpa mengubah status murid dan tanpa menghapus Presensi lampau. Jadwal tetap tampil di halaman **Jadwal** dan dapat dilihat dengan filter **Status: Nonaktif**. Pada jadwal **Nonaktif**, tombol isi presensi **tidak ditampilkan** (bukan nonaktif); begitu juga bila belum ada sesi yang berakhir atau presensi sesi terakhir sudah ada. Jadwal dan Presensi lampau tetap tampil di riwayat murid dan tutor.

### 7.8 Kapan jadwal tidak bisa diaktifkan?

Saat murid berstatus **Nonaktif**. Aktifkan muridnya lebih dulu.

### 7.9 Bagaimana mengganti tutor?

Buka detail jadwal → **Ubah**, lalu pilih tutor baru di form Ubah Jadwal. Tutor ditampilkan urut dari yang cocok beserta alasan ketidakcocokan; tutor yang tidak cocok tampil nonaktif. Presensi lampau tetap memakai snapshot tutor lama. Pada form **Tambah Jadwal** dengan beberapa hari, ketersediaan tutor dicek untuk semua hari terpilih, dan alasan menyebut hari yang gagal (mis. **Tidak tersedia pada Jumat**).

### 7.10 Apakah nama tutor selalu tampil di jadwal hari ini?

Ya. Jika belum ada tutor, tampil **Belum ada tutor**.

### 7.11 Apakah jadwal bisa difilter berdasarkan tanggal?

Tidak. Filter memakai hari, tutor (termasuk **Belum ada tutor**), murid, mapel, dan status. Tanggal hanya ada pada Presensi.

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

Tidak. Setelah kemunculan ditandai **Libur** atau **Batal**, pengingat 30 menit dan pengingat akhir untuk tanggal itu dibatalkan, sedangkan kemunculan minggu berikutnya tetap dijadwalkan. Untuk **Pindah**, pengingat mengikuti tanggal dan jam pengganti. Jika pengecualian dihapus, pengingat dijadwalkan lagi. Lihat 7.25.

### 7.19 Bagaimana meliburkan atau membatalkan satu pertemuan?

Buka detail jadwal → **Atur Libur / Batal / Pindah** → pilih tanggal → pilih **Libur** (mis. tanggal merah) atau **Batal** (mis. murid/orang tua membatalkan) → isi catatan bila perlu → **Simpan**. Catatan tampil di daftar pengaturan sesi dan riwayat. Libur dan Batal sama-sama menghapus sesi pada tanggal itu tanpa mengubah pola jadwal, tetapi riwayatnya menyimpan jenis masing-masing. Tanggal yang sudah lewat, sudah punya catatan kehadiran, atau sudah masuk tagihan/honor ditolak.

### 7.20 Bagaimana memindah satu pertemuan ke tanggal/jam lain?

Buka detail jadwal → **Atur Libur / Batal / Pindah** → pilih tanggal asal → pilih **Pindah** → isi **Tanggal pengganti**, **Jam mulai**, dan **Jam selesai**, lalu **Simpan**. Tanggal asal tidak menghasilkan sesi; sesi pengganti tampil pada tanggal/jam pengganti di Dashboard dan daftar jadwal dengan penanda **Sesi Pengganti**. Tanggal pengganti harus setelah hari ini, tidak sama dengan tanggal asal, jam selesai harus setelah jam mulai, dan tidak boleh bentrok dengan jadwal tutor atau murid lain. Bila jam pengganti tidak bentrok dengan sesi rutin di hari itu, tanggal pengganti boleh jatuh di hari yang sama dengan jadwal rutin. Bila bentrok, simpan ditolak dan tidak ada data yang berubah.

### 7.21 Bagaimana jika sesi pengganti jatuh di hari yang sama dengan jadwal rutin (dua sesi di hari sama)?

Diperbolehkan selama jam pengganti tidak bentrok dengan jam rutin. Contoh: jadwal rutin Senin 16:00–17:30, sesi Senin 5 Jan dipindah ke Senin 12 Jan 14:00–15:00. Pada 12 Jan, Dashboard menampilkan **dua** sesi: rutin 16:00–17:30 dan Sesi Pengganti 14:00–15:00. Masing-masing diisi kehadirannya sendiri dan disimpan terpisah; tagihan, honor, serta pengingat keduanya juga terpisah dan tidak saling menimpa.

### 7.22 Kapan saya boleh memakai tutor, tarif, honor, atau lokasi pengganti?

Saat membuat **Pindah**, bagian **Pengaturan Sesi Pengganti (opsional)** boleh diisi: tutor pengganti, tarif murid pengganti, honor tutor pengganti, dan lokasi pengganti. Isian yang dikosongkan mengikuti nilai jadwal. Tutor pengganti harus tutor **Aktif**, mengajar mapel dan jenjang murid tersebut, tersedia pada jam pengganti, dan tidak bentrok dengan jadwal lain. Tarif/honor pengganti tidak boleh negatif dan tidak boleh diisi untuk **Libur** atau **Batal**. Nilai ini dipakai untuk pengingat, catatan kehadiran, tagihan, dan honor sesi pengganti; tanggal asal tetap tanpa tagihan/honor.

### 7.23 Bagaimana memindah lagi atau membatalkan sesi pengganti?

Pada kartu **Sesi Pengganti** di Dashboard atau daftar jadwal, tekan **Ubah Pengganti / Batalkan Sesi**. Form pengaturan sesi asal terbuka; ubah tanggal/jam pengganti, atau ganti jenis menjadi **Libur** atau **Batal**. Perubahan tersimpan dan pengingat disesuaikan. Perubahan atau hapus ditolak bila sesi pengganti sudah punya catatan kehadiran atau pengaturan sesi terkunci. Bila sudah dicatat Hadir, hapus catatan kehadiran dulu selama belum masuk tagihan/honor.

### 7.24 Bagaimana meliburkan semua kelas seorang tutor?

Buka **Jadwal** → **Libur Beberapa Tanggal** → pilih tanggal mulai dan selesai → pada **Berlaku untuk** pilih **Pilih jadwal tertentu** → pilih **Pilih tutor** → tekan **Pilih semua jadwal tutor ini** (atau centang jadwal satu per satu) → periksa pratinjau jumlah dibuat dan dilewati → **Simpan**. Aplikasi membuat **Libur** untuk semua pertemuan jadwal terpilih pada rentang itu, melewati tanggal yang sudah punya catatan kehadiran atau pengaturan sesi, dan membatalkan pengingat terkait. Pilihan **Semua jadwal aktif** berlaku untuk semua jadwal aktif. Pengaturan hasil simpan sekaligus ini tetap dapat diubah atau dihapus satu per satu.

### 7.25 Bagaimana pengingat bekerja untuk pengaturan sesi?

Tanggal **Libur/Batal** tidak mendapat pengingat. **Pindah** mendapat pengingat 30 menit sebelum jam pengganti dan pengingat saat jam pengganti selesai; bila tutor pengganti diisi, pengingat dikirim ke tutor pengganti. Saat tanggal pengganti sama dengan jadwal rutin, pengingat rutin dan pengganti memakai antrean berbeda sehingga tidak saling menimpa. Mengubah atau menghapus jadwal atau pengaturan sesi langsung membatalkan antrean lama dan menyesuaikan ulang.

### 7.26 Bagaimana mengubah atau menghapus pengaturan sesi?

Buka detail jadwal, pilih pengaturan sesi yang ada, lalu ubah atau hapus (tombol **Hapus Pengaturan Sesi**). Setelah dihapus, sesi rutin kembali muncul dan pengingat disesuaikan lagi. Pengaturan sesi tidak bisa diubah atau dihapus setelah ada catatan kehadiran pada sesi pengganti, atau setelah sesi pengganti masuk tagihan atau pembayaran honor. Pengaturan sesi tetap tersimpan di riwayat bila jadwal dihapus.

### 7.27 Apakah pengaturan sesi memengaruhi tagihan dan honor?

Ya. Tanggal **Libur/Batal/Pindah** tidak menghasilkan tagihan atau honor untuk sesi rutinnya. Tagihan dan honor hanya berasal dari catatan kehadiran **Hadir** pada sesi yang benar-benar terlaksana, termasuk **Sesi Pengganti** yang memakai data sesi (diambil otomatis dari jadwal) atau nilai pengganti bila diisi. Karena pengaturan sesi tidak mengubah pola, tagihan dan honor bulan berikutnya otomatis kembali normal.

### 7.18 Bisakah membuat jadwal untuk beberapa hari sekaligus?

Bisa, lewat **+ Tambah Jadwal**. Pilih beberapa chip hari (mis. Senin, Rabu, Jumat), isi field lain satu kali, lalu tekan **Simpan**. Aplikasi membuat satu jadwal per hari terpilih dengan jam, tarif, honor, tutor, dan lokasi yang sama. Bila satu hari bentrok atau tutornya tidak tersedia, **tidak ada** jadwal yang disimpan dan pesan menyebut harinya (mis. **Rabu: Jadwal bentrok...**). Setelah berhasil, satu hari langsung membuka detail jadwal, sedangkan beberapa hari membuka daftar **Jadwal** dengan pesan seperti **3 jadwal disimpan (Senin, Rabu, Jumat).**. Untuk mengubah satu jadwal, tetap buka detailnya → **Ubah**; form Ubah hanya mengubah satu hari.

---

## 8. Presensi dan Catatan Pertemuan

### 8.1 Kapan presensi boleh diisi?

Setelah kemunculan sesi **berakhir** (setelah jam selesai pada hari jadwal terlewati), hanya untuk jadwal **Aktif**, dan hanya untuk kemunculan setelah jadwal dibuat. Contoh: jadwal Jumat baru dibuat hari Kamis, maka tombol presensi menunggu Jumat berikutnya; Jumat sebelum jadwal dibuat tidak ditawarkan. Jika syarat ini belum terpenuhi, tombol presensi **belum ditampilkan** (disembunyikan), bukan hanya nonaktif. Lihat 8.11 untuk daftar lengkap alasannya.

### 8.2 Apakah presensi diisi untuk semua kemunculan?

Tidak. Sesi yang **terselenggara** dicatat sebagai **Hadir** (Presensi). Jika sesi tidak jadi, tandai tanggal itu **Libur** atau **Batal** lewat pengecualian. Jika sesi tetap berjalan tetapi murid tidak hadir, catat status **Izin**, **Sakit**, atau **Alpa** di form **Catat Kehadiran**; status ini tidak ditagih dan tidak dihitung honor. Tanggal yang bertanda **Libur/Batal/Pindah** tidak dapat diisi presensi maupun ketidakhadiran rutin. Untuk sesi yang diganti, catat kehadiran pada **Sesi Pengganti** (lihat 8.12).

### 8.3 Data apa saja yang dicatat di presensi?

Tanggal sesi (otomatis dari kemunculan), jam mulai dan selesai aktual (dipilih lewat pemilih jam 24 jam; jika jam selesai tidak setelah jam mulai, field menampilkan pesan), catatan, serta snapshot murid, mapel, tutor, `tarif_murid`, dan `honor_tutor` yang diambil otomatis dari jadwal.

### 8.4 Mengapa snapshot penting?

Karena tagihan dan honor memakai nilai saat presensi disimpan. Perubahan jadwal setelahnya tidak mengubah transaksi lampau.

### 8.5 Apakah satu kemunculan bisa punya dua presensi?

Tidak. Satu kemunculan hanya punya satu presensi. Kuncinya `(jadwal_id, tanggal, sesi_key)`: sesi rutin memakai `sesi_key = reguler`, sedangkan sesi pengganti memakai ID pengecualian. Karena itu, saat **rapel** (sesi rutin dan sesi pengganti pada tanggal sama), keduanya punya presensi sendiri-sendiri.

### 8.6 Bagaimana mengoreksi presensi yang salah?

Selama presensi **belum masuk tagihan** dan **belum dibayar honor**, presensi dapat diubah (status, jam aktual, dan catatan) atau dihapus. Hapus Presensi adalah koreksi salah input, bukan pembatalan sesi; sesi dapat diisi ulang. Untuk mengubah **Hadir** menjadi **Izin/Sakit/Alpa** (atau sebaliknya), cukup pilih status baru di form kehadiran lalu tekan **Simpan Perubahan** (selama belum masuk tagihan/honor). Status **Izin/Sakit/Alpa** dapat diubah status/catatannya atau dihapus kapan saja (bukan transaksi keuangan).

### 8.7 Mengapa presensi tidak bisa diubah/dihapus?

Setelah presensi dirujuk tagihan atau pembayaran honor, presensi **terkunci**. Wayout: koreksi sisi tagihan lewat **pembayaran koreksi**, koreksi sisi honor lewat **pembayaran koreksi honor**, dan catat penjelasan di luar aplikasi. Jangan menghapus transaksi.

### 8.8 Bagaimana jika snapshot salah karena jadwal salah?

Jika belum dirujuk: hapus presensi, perbaiki jadwal, lalu isi ulang. Jika sudah dirujuk: presensi terkunci.

### 8.9 Bagaimana jika tutor pengganti yang mengajar?

Bila pertemuan dipindah dan diajar tutor lain, buat **Pindah** dengan **Tutor pengganti** (lihat 7.22), lalu isi presensi sesi pengganti. Honor mengikuti tutor pada snapshot presensi (tutor yang benar-benar mengajar).

### 8.10 Apakah menyimpan presensi mengubah status jadwal?

Tidak. Status jadwal tetap **Aktif/Nonaktif**. Presensi hanya menandai kemunculan itu terlaksana.

### 8.11 Tombol isi presensi tidak muncul, kenapa?

Tombol sengaja tidak ditampilkan bila ada satu dari kondisi ini:

1. **Jadwal Nonaktif.** Aktifkan jadwal lebih dulu di detail jadwal (**Aktifkan**).
2. **Sesi hari ini belum berakhir.** Tombol baru muncul setelah jam selesai sesi terlewat, di hari jadwal itu.
3. **Presensi sesi itu sudah diisi.** Tombol berubah menjadi **Sudah diisi** (nonaktif) di Dashboard dan daftar Jadwal; di detail jadwal tombolnya tidak tampil.
4. **Jadwal dibuat setelah sesi hari ini berakhir.** Sesi sebelum jadwal dibuat memang tidak bisa diisi; tunggu kemunculan berikutnya sesuai pola hari.
5. **Tanggal itu dikecualikan.** Kemunculan bertanda **Libur**, **Batal**, atau **Pindah** tidak menampilkan tombol presensi rutin. Isi presensi lewat **Sesi Pengganti** bila jenisnya Pindah.

Di Dashboard dan daftar **Jadwal**, tombol juga memakai label status **Belum dimulai** dan **Belum selesai** (nonaktif) sebelum sesi berakhir. Bila tombol tetap tidak ada padahal keempat kondisi di atas tidak berlaku, buka detail jadwal untuk memastikan hari dan jam jadwal benar, lalu isi ulang lewat halaman **Jadwal**.

Di form presensi, tombol **Simpan Presensi / Simpan Perubahan** nonaktif bila jam mulai atau jam selesai belum diisi, atau jam selesai tidak setelah jam mulai. Perbaiki jam aktual lebih dulu agar tombol aktif.

### 8.12 Bagaimana mengisi presensi sesi pengganti?

Setelah jam pengganti berakhir, buka kartu **Sesi Pengganti** di Dashboard atau daftar jadwal, lalu tekan **Isi Presensi**. Form menampilkan keterangan **Sesi pengganti dari (tanggal asal)** serta nilai pengganti (tutor, tarif, honor, lokasi) bila diisi. Tanggal dan jam default memakai tanggal/jam pengganti; simpan seperti presensi biasa. Sesi pengganti yang sudah ber-presensi tidak bisa diisi dua kali, dan tanggal asal tetap tanpa tagihan/honor.

---

## 9. Tagihan dan Pembayaran Murid

### 9.1 Bagaimana cara membuat tagihan?

**Keuangan → Buat Tagihan** → pilih murid → (opsional) atur filter **Sejak–Hingga** → centang satu atau beberapa record Presensi yang belum ditagih atau tekan **Pilih semua** pada kelompok murid yang sedang aktif dipilih (tombol berubah menjadi **Kosongkan pilihan** bila semua terpilih) → simpan. Minimal satu sesi. Dari Dashboard, angka **Presensi belum ditagih** membuka halaman ini dengan filter **Murid: Semua murid**, **Status sesi: Belum ditagih**, dan **Sejak–Hingga** kosong; daftar sesi dikelompokkan per murid dan pengelola memilih satu murid sebelum mencentang sesi. Setelah tagihan terbit, dialog menawarkan **Lanjut ke murid berikutnya** (bila ada murid lain dengan sesi belum ditagih) atau **Selesai**.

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

Buka **Keuangan → Tagihan Murid** → pilih tagihan → catat pembayaran. Form terisi otomatis dengan sisa tagihan; nominal boleh diubah lebih kecil atau lebih besar. Tanggal pembayaran bebas diisi (lampau, hari ini, atau akan datang); default hari ini dan tanggal tidak mengubah status tagihan.

### 9.8 Apakah pembayaran cicilan didukung?

Ya. Satu tagihan dapat memiliki banyak pembayaran.

### 9.9 Apa yang terjadi jika saya membayar lebih dari sisa tagihan?

Muncul peringatan. Jika disetujui, kelebihan tercatat sebagai **kelebihan bayar**, status **Lunas**, sisa `Rp0`, dan kelebihan **tidak dapat dikoreksi atau dikembalikan lewat aplikasi**; selesaikan manual di luar aplikasi.

### 9.10 Apa yang terjadi jika saya membayar kurang?

Sisa tagihan tetap ada dan status tetap **Sebagian**; kekurangan dapat dibayar pada pembayaran berikutnya.

### 9.11 Mengapa pembayaran tidak bisa dihapus?

Untuk menjaga jejak audit penerimaan uang, akuntabilitas setelah konfirmasi mungkin sudah dikirim, konsistensi status turunan, dan mencegah penghapusan bukti selisih kas.

### 9.12 Bagaimana mengoreksi pembayaran yang salah input?

Buka detail tagihan, tekan **Catat Pembayaran**, lalu isi nominal **negatif** (mis. `-50000`). Tidak perlu memilih menu koreksi dan tidak perlu mengisi alasan; catatan tetap opsional. Koreksi disimpan sebagai record baru, record asli tetap tersimpan, dan sistem menghitung ulang total, sisa, dan status dari seluruh record. Verifikasi status dan sisa, lalu jika perlu kirim **Kirim konfirmasi pembayaran WA** untuk record koreksi. Nominal `0` ditolak. Jika koreksi membuat lebih bayar, status **Lunas**, sisa `Rp0`, dan kelebihan diselesaikan manual.

### 9.13 Bagaimana mengirim tagihan ke orang tua?

Tekan **Kirim tagihan WA**; aplikasi membuka WhatsApp murid dengan template tagihan yang sudah dirender. Tombol aktif hanya jika nomor WhatsApp valid. Aplikasi tidak mengirim otomatis.

### 9.14 Bagaimana mengirim konfirmasi pembayaran?

Setiap record pembayaran punya tombol **Kirim konfirmasi pembayaran WA**. Jika tagihan sudah lunas/lebih bayar, placeholder `{sisa_tagihan}` bernilai `Rp0`.

### 9.15 Di mana melihat piutang dan selisih bayar?

Daftar **Tagihan Murid** memakai filter **Status bayar** (**Belum Lunas** default = Belum Bayar + Sebagian, serta pilihan **Belum Bayar**, **Sebagian**, **Lunas**, **Semua**), filter **Murid**, dan pencarian nomor invoice/nama murid. Di atas daftar tampil **Total sisa tagihan** dari hasil filter. Setiap baris tagihan belum lunas memiliki tombol **Kirim WA** yang membuka WhatsApp murid dengan template tagihan (aktif hanya bila nomor valid). Detail murid menampilkan riwayat pembayaran yang diakhiri **baris selisih bayar** per tagihan. Detail tagihan memiliki tombol **Bagikan teks tagihan** untuk membagikan ringkasan sebagai teks.

---

## 10. Honor Tutor

### 10.1 Bagaimana cara membayar honor tutor?

**Keuangan → Honor Tutor** (atau **Bayar honor** dari detail tutor, atau angka **Honor tutor belum dibayar** di Dashboard) → pilih tutor → atur rentang tanggal sesi → centang record Presensi yang belum dibayar atau tekan **Pilih semua** pada kelompok tutor yang sedang aktif dipilih (tombol berubah menjadi **Kosongkan pilihan** bila semua terpilih) → isi nominal dan tanggal bayar. Dari Dashboard, filter awal **Status honor: Belum dibayar**, **Tutor: Semua tutor**, dan tanggal sesi kosong; daftar dikelompokkan per tutor dan pembayaran dilakukan untuk sesi milik satu tutor.

### 10.2 Dari mana honor dihitung?

Dari `Presensi.honor_tutor` (snapshot saat presensi disimpan), bukan dari nilai jadwal saat ini. Honor **tidak bergantung** pada pembayaran murid; tagihan murid yang belum lunas tidak menahan honor.

### 10.3 Apakah semua sesi dalam rentang harus dibayar?

Tidak. Centang sesi mana saja yang ingin dibayar, atau gunakan **Pilih semua** pada kelompok tutor yang sedang dipilih untuk mencentang seluruh sesi tutor tersebut. Tombol berubah menjadi **Kosongkan pilihan** bila semua sesi terpilih. Tombol hanya tampil untuk kelompok tutor yang sedang dipilih dan tidak untuk sesi tanpa tutor.

### 10.4 Apakah satu sesi bisa dibayar dua kali?

Tidak. Satu record Presensi hanya boleh masuk ke satu pembayaran honor; relasi unik mencegah pembayaran ganda.

### 10.5 Apakah honor bisa dibayar kurang atau lebih?

Bisa. Form terisi otomatis dengan total honor sesi terpilih. Kurang bayar menampilkan selisih negatif; lebih bayar memunculkan peringatan dan tercatat sebagai **kelebihan bayar** yang tidak dapat dikembalikan lewat aplikasi. **Pembayaran koreksi honor** hanya untuk memperbaiki salah input, bukan untuk membatalkan kelebihan bayar yang sudah dikonfirmasi.

### 10.6 Apakah pembayaran honor bisa dihapus?

Tidak. Pembayaran honor yang sudah tercatat tidak dapat dihapus agar jejak audit, akuntabilitas setelah konfirmasi honor WA mungkin dikirim, total dan selisih bayar honor tetap akurat, dan bukti selisih kas tidak hilang. Jika salah input, gunakan **Catat pembayaran koreksi honor** (record baru); record asli dan detail sesi tetap tersimpan.

### 10.7 Apakah ada rekap atau status approval honor?

Tidak. Tidak ada rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode. Pembayaran dilakukan per record Presensi.

### 10.8 Bagaimana mengirim konfirmasi honor?

Setiap pembayaran honor dan record koreksi honor di riwayat punya tombol **Kirim konfirmasi honor WA** ke WhatsApp tutor. Tombol aktif hanya jika nomor valid. Untuk record koreksi, data sesi diambil dari pembayaran yang dikoreksi, `{total}` memakai total setelah koreksi, dan `{tanggal_bayar}` memakai tanggal record koreksi.

### 10.9 Mengapa sesi yang sudah dibayar hilang dari daftar?

Karena sudah memiliki `DetailPembayaranHonor`. Sesi tersebut pindah ke riwayat honor tutor.

### 10.10 Bagaimana mengoreksi pembayaran honor yang salah input?

Buka riwayat honor, pilih **Catat pembayaran koreksi honor**, lalu isi nominal koreksi, tanggal, dan catatan alasan (mis. "koreksi salah input nominal"). Sistem menyimpan record `PembayaranHonorKoreksi` baru; record asli dan detail sesi tetap tersimpan, sesi tidak kembali ke daftar belum dibayar, dan total pembayaran honor serta selisih bayar honor dihitung ulang dari seluruh record pembayaran beserta koreksinya. Nominal koreksi dapat positif atau negatif sesuai arah koreksi. Jika perlu, kirim **Kirim konfirmasi honor WA** dengan total setelah koreksi.

### 10.11 Bagaimana dengan sesi yang honor tutor-nya 0?

Honor sesi boleh 0. Sesi berhonor 0 tetap dapat dipilih dan dibayar dengan nominal **Rp0** untuk menandai sesi tersebut sudah dibayar; detail pembayaran honor bernilai 0 tersimpan dan sesi hilang dari daftar belum dibayar. Tanggal bayar honor bebas diisi (lampau, hari ini, atau akan datang) dan tidak mengubah status sesi.

---

## 11. Pesan WhatsApp

### 11.1 Di mana mengubah template WhatsApp?

Menu overflow **⋮ → Pesan WhatsApp** (item tersendiri, bukan submenu Pengaturan). Ada lima template: pengingat 30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran murid, dan konfirmasi honor tutor.

### 11.2 Apakah template bisa dikembalikan ke default?

Ya. Setiap template punya pratinjau, info **Kode yang bisa dipakai**, dan tombol **Kembalikan ke bawaan**. Tombol itu meminta konfirmasi lebih dulu; pilih **Batal** agar suntingan tetap. Pesan **Pesan tidak boleh kosong** hanya tampil saat isi template kosong. Pesan tidak boleh kosong.

### 11.3 Placeholder apa yang didukung?

- Template pengingat: `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, `{jam:menit}`.
- Template tagihan: `{nama_murid}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`.
- Konfirmasi pembayaran: `{nama_murid}`, `{nomor_invoice}`, `{nominal}`, `{tanggal_bayar}`, `{sisa_tagihan}`.
- Konfirmasi honor: `{nama_tutor}`, `{jumlah_sesi}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`, `{tanggal_bayar}`.

Placeholder ditulis persis seperti itu; teks lain ditampilkan apa adanya.

### 11.4 Mengapa tombol WhatsApp tidak aktif?

Karena penerima (murid/tutor) tidak punya nomor WhatsApp valid. Perbaiki nomor di data murid/tutor. Sebagai wayout, gunakan **Salin pesan** lalu kirim manual.

### 11.5 Apakah template ikut backup?

Ya. Template disimpan di pengaturan key-value, ikut backup ZIP sebagai CSV pengaturan, dan dikembalikan ke default saat Reset Data.

### 11.6 Apakah perubahan template berlaku untuk pesan lama?

Template dibaca saat pesan ditampilkan, sehingga perubahan berlaku untuk pesan yang **belum dikirim**. Pesan yang sudah terkirim di WhatsApp tidak berubah.

---

## 12. Backup, Restore, dan Import

### 12.1 Bagaimana cara backup data?

**⋮ → Backup & Pulihkan Data → Backup Data**. Aplikasi menghasilkan arsip ZIP berisi satu CSV per entitas (murid, tutor, kompetensi, ketersediaan, mapel, jadwal, presensi, tagihan, detail tagihan, pembayaran tagihan, pembayaran honor, detail pembayaran honor, pengaturan), plus `pengecualian_sesi.csv` (libur/batal/pindah), `ketidakhadiran.csv` (izin/sakit/alpa), `metadata.csv` berisi versi skema, versi aplikasi, waktu export, jumlah baris, dan checksum. CSV `presensi.csv` memuat kolom `sesi_key`; `murid.csv` memuat `cuti_mulai`, `cuti_kembali`; `jadwal.csv` memuat `nonaktif_karena_cuti`. Versi skema saat ini 6.

### 12.2 Apakah data yang sudah dihapus ikut ter-backup?

Data terarsip (record **soft-deleted**) tetap diekspor karena masih dirujuk record lain; kolom `deleted_at` disertakan. Record yang sudah **hard delete** tidak ada di database sehingga tidak ikut. CSV murid di dalam ZIP juga memuat kolom `nama_wali` (opsional); backup ZIP lama tanpa kolom itu tetap dapat diimpor, dan kolom `telepon_wali` pada backup lama diabaikan.

### 12.3 Bagaimana cara restore?

**Backup & Pulihkan Data → Pulihkan dari Backup**, pilih arsip ZIP backup yang berisi CSV per entitas, tinjau pratinjau, lalu pilih mode: **Gabungkan data** menambah data baru serta melewati/memperbarui data dengan ID sama, atau **Ganti semua data dengan isi backup** mengganti seluruh database setelah konfirmasi dan backup otomatis. Nilai `deleted_at` yang kosong pada file backup dianggap record aktif dan disimpan sebagai `NULL`; nilai berisi harus tanggal valid. Backup dengan skema di bawah 5 ditolak dengan pesan yang jelas. Backup skema 5 tetap dapat diimpor: file `ketidakhadiran.csv` boleh tidak ada dan kolom cuti/penanda cuti dianggap kosong. Status murid **Cuti** wajib punya tanggal mulai dan tanggal kembali yang valid (`cuti_kembali` setelah `cuti_mulai`).

### 12.4 Apakah import aman jika gagal di tengah?

Import dijalankan dalam satu transaksi. Jika gagal, database tidak berubah dan hasil menampilkan ringkasan serta file laporan error bila ada.

### 12.5 Apakah file backup aman?

File backup berisi data pribadi. Simpan di lokasi aman, jangan bagikan tanpa perlindungan, dan jangan unggah ke tempat publik.

### 12.6 Apakah update aplikasi bisa menghilangkan data?

Pada skema database 5 (pengecualian sesi), database lokal lama dibuat ulang otomatis. Artinya data lokal lama di perangkat **tidak terbawa** ke skema baru, dan backup CSV skema lama (di bawah 5) ditolak saat import. **Export backup dulu** sebelum memasang update ke skema 5. Update skema 6 (ketidakhadiran dan cuti murid) memakai migrasi `5 → 6` yang menjaga data lama; backup CSV skema 5 tetap dapat diimpor. Semua update tetap membuat backup otomatis sebelum migrasi dan me-restore-nya bila migrasi gagal.

---

## 13. Pengaturan dan Reset Data

### 13.1 Apa isi menu Pengaturan?

Hanya **Versi aplikasi** (versi aplikasi + versi data), **Kebijakan Privasi** (tombol **Buka Kebijakan Privasi**), dan **Reset Data**. Tidak ada pengaturan pengingat backup, format tanggal, mata uang, atau template WhatsApp di dalamnya.

### 13.2 Bagaimana cara reset data?

Buka **Pengaturan → Reset Data**. Alurnya: unduh backup ZIP lengkap (berisi CSV per entitas) → simpan file → konfirmasi ganda/ketik `RESET` → eksekusi. Aplikasi kembali ke kondisi kosong seperti pertama kali diinstal. Jika database sudah kosong, reset langsung dijalankan tanpa backup dan tanpa konfirmasi.

### 13.3 Apa saja yang dihapus saat reset?

Semua data murid, tutor, mapel, jadwal, kehadiran, pengaturan sesi, tagihan, pembayaran, honor, koreksi honor, dan pengaturan. Data yang tersimpan di riwayat juga dihapus. Nomor urut direset; jenjang SD/SMP/SMA dan kelas 1–12 diisi ulang otomatis; pesan WhatsApp kembali ke bawaan.

### 13.4 Apakah reset bisa dibatalkan?

Tidak. Tanpa file backup, data yang dihapus tidak dapat dipulihkan. Pastikan backup selesai terunduh dan tersimpan sebelum konfirmasi.

### 13.5 Kapan sebaiknya reset?

Saat memulai periode baru dengan data nol tetapi ingin menyimpan catatan historis di backup ZIP, setelah menguji dengan data dummy, atau saat memindahkan aplikasi ke perangkat lain.

---

## 14. Hapus Data

### 14.1 Apa bedanya hard delete dan soft delete?

**Hard delete** menghapus record permanen dan record tidak ikut export. **Soft delete** mengisi `deleted_at`; record tetap disimpan untuk relasi historis, tidak tampil di daftar/pencarian/pilihan/dashboard, tetapi tetap ikut export.

### 14.2 Entitas mana yang bisa dihapus?

Murid, tutor, kompetensi tutor, ketersediaan tutor, dan jadwal. Mapel hanya bisa di-hard delete jika tidak dirujuk. Presensi bisa diubah/dihapus terbatas. Transaksi (tagihan, pembayaran, honor, dan koreksi pembayaran) tidak punya aksi hapus pengguna.

### 14.3 Mengapa data lama masih ada setelah dihapus?

Karena masih memiliki relasi transaksi, sehingga di-soft-delete sebagai arsip. Ini menjaga riwayat tagihan, pembayaran, dan honor tetap dapat diaudit.

### 14.4 Apakah data soft-deleted bisa muncul lagi?

Tidak di daftar aktif. Saat export-import, nilai `deleted_at` dipertahankan sehingga record tetap tersembunyi. Reset Data menghapusnya permanen.

### 14.5 Mengapa tagihan/pembayaran tidak punya tombol hapus?

Untuk menjaga jejak audit dan konsistensi keuangan. Pembayaran tagihan dikoreksi lewat record baru bernominal negatif di **Catat Pembayaran**; pembayaran honor lewat **Catat pembayaran koreksi honor**. Record asli tidak dihapus.

---

## 15. Bantuan di Aplikasi

### 15.1 Apa itu Asisten Lespri?

**Asisten Lespri** adalah chatbot bantuan di dalam aplikasi. Ia membantu mengatasi masalah yang Anda hadapi saat memakai lespri. Jawaban diambil dari dokumen Pusat Bantuan (FAQ) ini dan, untuk pertanyaan kondisi data, dari ringkasan data lokal read-only yang disusun aplikasi; jawaban ditampilkan sebagai percakapan gelembung.

### 15.2 Di mana tombol Asisten Lespri?

Di kanan bawah layar **Dashboard**, tekan **floating button ikon chat**. Tombol ini hanya tampil di Dashboard. Tidak ada item **Bantuan** di menu overflow **⋮**; urutan menu overflow: **Mata Pelajaran, Jenjang, Kelas, Pesan WhatsApp, Backup & Pulihkan Data, Pengaturan**. Tidak ada item **FAQ** terpisah.

### 15.3 Apakah Asisten Lespri butuh internet?

Ya untuk jawaban otomatis. Saat layar dibuka, hanya muncul **1 greeting awal** sesuai kondisi jaringan: greeting online bila terkoneksi, atau greeting offline bila tidak terkoneksi (layanan otomatis tidak tersedia dan tombol Kirim nonaktif). Saat offline atau layanan gagal, gelembung bot memberi pesan bahwa layanan tidak tersedia dan menyediakan tombol **Buka FAQ** untuk mencari di Pusat Bantuan lokal tanpa mengirim data. Aplikasi dapat menyusun ringkasan kondisi data secara lokal, tetapi jawaban otomatis tetap memerlukan layanan; bila layanan tidak tersedia, Asisten tidak mengarang angka dan jalur tetap FAQ lokal.

### 15.4 Apa sumber jawaban Asisten Lespri?

Ada dua sumber:

1. **Dokumen Pusat Bantuan lespri ini** untuk cara memakai aplikasi, menu, aturan, dan troubleshooting.
2. **Blok KONDISI DATA APLIKASI** yang disusun aplikasi dari query `SELECT` tetap pada DAO read-only, untuk kondisi data nyata di perangkat (jumlah, status, tagihan, honor, jadwal, presensi). Angka dihitung di perangkat memakai logika domain yang sama dengan UI (`Billing`, `ScheduleLogic`, `Formats`); model tidak menghitung ulang, hanya menjelaskan angka/status yang ada di blok.

Bila pertanyaan kondisi data dan blok konteks tersedia, jawab berdasarkan blok itu. Bila blok tidak tersedia atau tidak cukup, Asisten mengatakan data kondisi tidak tersedia dalam konteks dan mengarahkan ke menu/FAQ terkait; ia tidak menebak. Jika pertanyaan adalah permintaan aksi, Asisten menolak sopan dan arahkan ke menu.

### 15.5 Apakah Asisten Lespri bisa mengubah data saya?

Tidak. Asisten Lespri read-only: ia dapat membaca ringkasan kondisi data untuk topik yang diizinkan, tetapi tidak dapat membuat jadwal, mencatat pembayaran, mengubah data, menghapus data, mengirim WhatsApp, atau menjalankan aksi apa pun. Jika pertanyaan Anda berupa permintaan aksi (mis. "hapus tagihan Ani" atau "catat pembayaran"), Asisten menolak sopan dan mengarahkan Anda ke menu aplikasi. Database tidak berubah.

### 15.6 Data apa yang dikirim saat saya bertanya?

Saat Anda mengirim pertanyaan, Asisten mengirim: teks pertanyaan Anda, dokumen FAQ publik, dan ringkasan kondisi data yang relevan untuk topik yang diizinkan (maksimal 10 baris per topik dan 4 KB). Nama murid/tutor hanya dikirim bila Anda menyebut nama itu; selain itu Asisten memakai alias netral (mis. **Murid 1**, **Tutor 1**). Bila ada nama yang ambigu (lebih dari satu kandidat), Asisten meminta klarifikasi dan tidak mengirim detail keuangan/jadwal.

Yang **tidak pernah** dikirim: nomor HP, alamat, rekening, nama wali, email, catatan/lokasi bebas, database penuh, riwayat transaksi, template WhatsApp, atau file backup. Data tidak disimpan sebagai riwayat dan tidak diubah. **Jangan mengetik data pribadi** (nama murid, nomor HP, nominal tagihan) ke kolom pertanyaan; bila pola telepon/email terdeteksi, muncul konfirmasi sebelum kirim.

### 15.7 Bagaimana jika jawaban terasa salah?

FAQ adalah acuan untuk cara/menu/aturan. Untuk angka kondisi data, periksa ulang di menu terkait (Dashboard, Keuangan → Tagihan Murid, atau Keuangan → Honor Tutor) karena data bisa berubah setelah pertanyaan Anda. Jika jawaban Asisten bertentangan dengan FAQ atau dengan angka di aplikasi, anggap FAQ/aplikasi yang benar dan laporkan sebagai masalah. Laporkan pertanyaan dan jawaban tanpa data pribadi.

### 15.8 Apakah riwayat pertanyaan disimpan?

Tidak disimpan permanen. Riwayat percakapan hanya ada selama layar Asisten Lespri terbuka dan dibersihkan saat ditutup. Blok kondisi data dan jawaban tidak ditulis ke database, log, analytics, atau backup ZIP.

### 15.9 Bisakah saya bertanya dalam bahasa selain Indonesia?

Sebaiknya gunakan bahasa Indonesia agar cocok dengan dokumen sumber. Asisten Lespri diarahkan menjawab dalam bahasa Indonesia.

### 15.10 Apa yang harus saya lakukan jika Asisten Lespri tidak tersedia?

Tekan tombol **Buka FAQ** di chat atau di gelembung gagal. Tombol **Coba lagi** hanya tampil pada gelembung bot yang gagal, bukan pada jawaban yang sudah berhasil. Setelah pertanyaan dijawab, tombol **Kirim** berganti menjadi **`Ajukan pertanyaan lain`** di bagian bawah; menekannya mereset layar ke **1 greeting awal** dengan cek ulang status online/offline. Jika pertanyaan Anda tentang kondisi data dan layanan gagal/timeout/offline, Asisten tidak menebak angka; gunakan **Buka FAQ** atau buka menu terkait. Layanan tidak menampilkan data pribadi atau mengubah database; untuk masalah mendesak, gunakan panduan di bagian 16.

### 15.11 Di mana FAQ lengkap?

Tekan floating button **Asisten Lespri** di Dashboard, lalu tekan **Buka FAQ** di chat. FAQ lengkap tersimpan di perangkat dan dapat dibaca tanpa internet. FAQ tidak mengirim data dan tidak dapat mengubah data.

### 15.12 Bisa saya tanya kondisi data? Apa contohnya?

Bisa, untuk topik yang diizinkan. Contoh:

- "Murid yang belum punya jadwal siapa?"
- "Total tagihan belum lunas bulan ini berapa?"
- "Kenapa honor Pak Budi belum dibayar?"
- "Presensi yang belum ditagih berapa?"

Asisten akan menjawab dengan angka/status yang sama dengan aplikasi dan menyebut periode yang dipakai. Batasnya: maksimal 10 baris per topik, hanya topik whitelist (ringkasan Dashboard, murid perhatian, tagihan, presensi belum ditagih, honor, jadwal, dan kandidat nama). Jika data kosong, Asisten menjawab "belum ada data" secara jujur. Jika nama muncul lebih dari sekali, Asisten meminta klarifikasi dan tidak menebak. Jika pertanyaan berupa permintaan aksi, Asisten menolak dan arahkan ke menu. Jika konteks data gagal/timeout/terlalu besar, Asisten jatuh ke FAQ dan tidak mengarang angka.

### 15.13 Bagaimana angka kondisi data dihitung?

Aplikasi menghitung angka di perangkat memakai logika domain yang sama dengan UI (`Billing`, `ScheduleLogic`, `Formats`) dari query `SELECT` tetap. Model hanya menerima potongan konteks yang sudah dihitung dan menjelaskannya; ia tidak menerima SQL, tidak bisa meminta query, dan tidak menghitung ulang. Jadi angka yang Anda lihat seharusnya sama dengan Dashboard/Keuangan/Honor Tutor untuk periode dan filter yang sama.

### 15.14 Apa bila nama saya atau murid muncul dua kali?

Asisten akan menampilkan daftar kandidat (nama, status, dan jenjang/kelas bila tersedia) tanpa detail keuangan atau jadwal, lalu meminta Anda memastikan mana yang dimaksud. Asisten tidak memilih secara otomatis dan tidak membocorkan data kandidat lain. Jika nama tidak ditemukan, Asisten mengatakan data tidak tersedia dan arahkan ke menu pencarian/terkait.

---

## 16. Masalah Umum dan Solusinya

| Gejala | Kemungkinan penyebab | Solusi |
|---|---|---|
| Pengingat WhatsApp tidak muncul | Izin notifikasi ditolak, aplikasi di-force stop, atau optimasi baterai | Aktifkan izin notifikasi, buka aplikasi, matikan optimasi baterai; kirim pengingat manual **Kirim pengingat WA** dari Dashboard atau **Salin pesan**; pengingat manual tidak mengubah jadwal pengingat otomatis |
| Tombol WhatsApp disabled | Nomor murid/tutor kosong atau tidak valid | Perbaiki nomor di data murid/tutor; gunakan **Salin pesan** lalu kirim manual lewat SMS/telepon/perangkat lain |
| WhatsApp tidak terpasang atau offline | Aplikasi tidak dapat membuka `wa.me` | Gunakan **Salin pesan** lalu kirim manual lewat SMS/telepon/perangkat lain; cek koneksi; aplikasi tidak pernah mengirim pesan otomatis |
| Tutor tidak bisa dipilih | Tidak ada slot ketersediaan yang mencakup hari dan jam jadwal | Ubah hari/jam, pilih tutor lain, atau perbarui ketersediaan tutor; jadwal boleh tanpa tutor atau dinonaktifkan sementara |
| Muncul "Tutor tidak tersedia pada waktu jadwal" | Hari/jam diubah sehingga keluar dari slot ketersediaan | Kembalikan waktu, pilih tutor lain, atau perbarui ketersediaan; nonaktifkan jadwal bila perlu; ketersediaan tidak dapat di-override |
| Jadwal bentrok | Tutor atau murid sudah punya jadwal pada hari dan jam yang tumpang tindih | Ubah waktu jadwal atau pilih tutor lain, atau nonaktifkan salah satu jadwal; konflik tidak dapat di-override |
| Sesi tidak terselenggara (murid berhalangan) | Sesi batal, misalnya murid sakit | Buka detail jadwal → **Atur Libur / Batal / Pindah** → pilih tanggal → **Libur** atau **Batal** (lihat 7.19). Jangan isi kehadiran tanggal itu; pola jadwal tidak berubah |
| Pertemuan perlu dipindah ke tanggal/jam lain | Murid berhalangan pada hari jadwal, atau perlu dua sesi di hari yang sama | Buka detail jadwal → **Atur Libur / Batal / Pindah** → pilih tanggal asal → **Pindah** → isi tanggal/jam pengganti (lihat 7.20). Sesi pengganti muncul di Dashboard dan bisa diisi kehadiran (8.12) |
| Tidak bisa simpan Pindah: bentrok atau tanggal lampau | Tanggal/jam pengganti tidak valid, bentrok dengan jadwal tutor/murid lain, atau tutor tidak tersedia | Pilih tanggal setelah hari ini, jam setelah jam mulai, dan jam yang tidak bentrok dengan jadwal lain; bila di hari yang sama dengan jadwal rutin, pilih jam yang tidak bentrok; atau pilih tutor pengganti lain |
| Kehadiran ditolak pada tanggal libur | Tanggal itu sudah ditandai Libur/Batal/Pindah | Isi kehadiran lewat **Sesi Pengganti** bila jenisnya Pindah; untuk Libur/Batal tidak perlu kehadiran. Hapus pengaturan sesi dulu hanya bila sesi sebenarnya terlaksana |
| Kehadiran tidak bisa diisi dua kali di hari yang sama | Sesi rutin dan sesi pengganti tampil bersamaan | Isi masing-masing lewat kartu/barisnya sendiri; keduanya punya catatan kehadiran terpisah (lihat 7.21) |
| Pengaturan sesi tidak bisa diubah atau dihapus | Sudah ada catatan kehadiran sesi pengganti, atau datanya terkunci karena masuk tagihan/honor | Hapus catatan kehadiran sesi pengganti lebih dulu selama belum masuk tagihan/honor; setelah masuk tagihan/honor, data terkunci dan koreksi lewat pembayaran koreksi |
| Backup lama ditolak saat import | Versi skema backup lebih rendah dari skema aplikasi (di bawah 5) | Backup tidak bisa diimpor ke skema baru. Buat backup baru dari aplikasi versi ini; data lama perlu dimasukkan ulang |
| Sesi tidak muncul di Buat Tagihan | Belum ada Presensi, sudah masuk tagihan lain, atau di luar filter | Isi Presensi setelah sesi berakhir; cek tagihan yang sudah ada dan filter Sejak–Hingga |
| Presensi tidak bisa diubah/dihapus | Sudah dirujuk tagihan atau pembayaran honor | Sebelum dirujuk: ubah atau hapus lalu isi ulang. Setelah dirujuk: gunakan pembayaran koreksi untuk sisi tagihan, pembayaran koreksi honor untuk sisi honor, dan catat penjelasan di luar aplikasi; jangan hapus transaksi |
| Sesi sudah dibayar honor tetapi salah | Pembayaran honor tidak punya aksi hapus; salah input nominal perlu dikoreksi | Buka riwayat honor → **Catat pembayaran koreksi honor**; isi nominal koreksi, tanggal, dan catatan alasan; verifikasi total dan selisih bayar honor; sesi tetap dianggap sudah dibayar dan tidak kembali ke daftar belum dibayar; kirim konfirmasi honor WA dengan total terbaru |
| Nominal pembayaran salah input | Salah ketik nominal atau salah pilih tagihan/pembayaran honor | Jangan cari tombol hapus. Untuk tagihan: tekan **Catat Pembayaran**, isi nominal negatif (catatan opsional, alasan tidak diperiksa); verifikasi status dan sisa; kirim konfirmasi pembayaran untuk record koreksi. Untuk honor: pilih **Catat pembayaran koreksi honor**; verifikasi total dan selisih bayar honor |
| Tagihan tetap "Sebagian" (pembayaran terlambat) | Total pembayaran masih kurang | Catat pembayaran berikutnya (cicilan); kirim tagihan ulang lewat **Kirim tagihan WA**; follow-up manual; jangan hapus pembayaran |
| Kelebihan bayar tidak bisa dikembalikan | Aturan aplikasi: kelebihan bersifat final | Selesaikan manual di luar aplikasi dengan bukti tertulis; jangan hapus record; tunjukkan **selisih bayar** di detail Murid/Tutor |
| Salah tarif atau honor | Tarif/honor keliru diisi, transaksi sudah terbit | Edit jadwal untuk kemunculan berikutnya; transaksi lama tidak berubah karena snapshot Presensi; koreksi pembayaran untuk murid; koreksi pembayaran honor untuk sisi honor |
| Salah pilih murid/tutor bernama sama | Ada dua murid/tutor dengan nama mirip | Verifikasi telepon, kelas, atau domisili di detail sebelum transaksi; tambahkan pembeda di catatan |
| Tagihan atau honor ganda | Tombol ditekan dua kali cepat pada satu ponsel (aplikasi hanya dipakai di satu perangkat) | Refresh daftar, verifikasi record; jangan hapus transaksi; gunakan pembayaran koreksi untuk sisi tagihan atau pembayaran koreksi honor untuk sisi honor; laporkan bila tetap ganda |
| Tidak bisa menghapus mapel | Masih dirujuk jadwal atau kompetensi | Hapus/ubah relasinya lebih dulu |
| Data hilang setelah ganti perangkat atau perangkat rusak | Belum restore backup | Restore backup ZIP terakhir (berisi CSV per entitas) ke perangkat baru; jika belum ada backup, input ulang dari catatan manual/WhatsApp |
| Backup ZIP gagal dipindahkan atau arsip rusak | File ZIP terpotong, versi skema beda, atau ruang penyimpanan kurang | Gunakan backup ZIP sebelumnya; cek versi aplikasi/skema dan file; jangan restore paksa; pastikan CSV di dalam arsip tidak rusak; import yang gagal tidak mengubah database |
| Data ganda setelah import | CSV di dalam arsip berisi ID atau baris duplikat (mis. nama+telepon sama) | Pilih skip/update pada mode Gabung; koreksi CSV di dalam arsip bila perlu lalu kemas ulang sebelum import; restore backup sebelum import bila perlu; jangan hapus transaksi dengan edit manual |
| Data yang sudah dihapus muncul kembali | Record diimpor tanpa `deleted_at` | Import ulang dengan `deleted_at`; verifikasi export; jangan pakai arsip untuk transaksi baru |
| File CSV di dalam arsip mencurigakan atau berisi formula | File dari sumber tidak aman | Tolak file mencurigakan; buka file hanya di lingkungan aman; gunakan CSV bersih di dalam arsip ZIP |
| Aplikasi lambat | Data besar / perangkat kelas bawah | Gunakan filter hari/status/tanggal sesi, export backup ZIP, reset setelah backup untuk memulai periode baru |
| Tanggal atau pengingat bergeser setelah zona waktu berubah | Perangkat pindah zona waktu | Periksa tanggal setelah perubahan zona; ubah jadwal/pengingat bila perlu; samakan zona waktu perangkat |
| Riwayat terasa hilang setelah menghapus data | Record masih dirujuk transaksi sehingga di-soft-delete | Riwayat tetap di arsip; jangan edit database langsung; restore backup/import bila perlu; gunakan arsip untuk audit |
| Reset data tidak sengaja | Merasa tombol reset hanya menghapus filter | Batalkan bila belum konfirmasi; jika sudah terjadi, restore backup otomatis yang dibuat sebelum reset atau backup terakhir; tanpa backup data tidak dapat dipulihkan |
| Aplikasi tertutup atau crash saat menyimpan | Proses berhenti di tengah transaksi | Buka ulang aplikasi, verifikasi data, ulangi aksi; restore backup jika database rusak |
| Export/import/reset ditolak: penyimpanan penuh | Ruang tidak cukup | Aplikasi menampilkan error dan membatalkan operasi; database tidak berubah dan tidak ada file parsial. Kosongkan ruang lalu ulangi aksi; jangan hapus database manual |
| Tidak bisa mengirim data ke layanan bantuan otomatis (data pribadi) | Data pribadi tidak boleh dikirim | Batalkan pengiriman; gunakan Pulihkan dari Backup lokal atau input manual; simpan backup di lokasi aman dan jangan bagikan tanpa perlindungan |
| "Belum ada data?" tidak muncul | Database tidak benar-benar kosong | Ini perilaku benar; empty state hanya untuk database kosong |
| Jadwal tidak tampil di daftar jadwal | Filter Status/Hari/Tutor/Murid/Mapel masih aktif | Hapus filter di halaman Jadwal atau pilih **Semua**; cek status jadwal |
| Tidak bisa mengaktifkan jadwal | Murid berstatus Nonaktif atau Cuti | Bila Nonaktif: aktifkan murid lebih dulu lalu aktifkan jadwal satu per satu. Bila Cuti: akhiri cuti lewat **Aktifkan Lagi**; jadwal yang dinonaktifkan karena cuti aktif otomatis |
| Jadwal tidak bisa dibuat saat murid Cuti | Selama cuti murid tidak dapat dibuatkan jadwal baru | Akhiri cuti lebih dulu lewat **Aktifkan Lagi** atau pilih murid berstatus Aktif |
| Kehadiran Izin/Sakit/Alpa tidak bisa disimpan | Sesi sudah dicatat Hadir, tanggal diliburkan/dibatalkan, atau sesi belum berakhir | Hapus catatan Hadir lebih dulu untuk mengganti status, isi setelah sesi berakhir, atau hapus pengaturan sesi tanggal tersebut |
| Status kehadiran tidak ditemukan di Dashboard | Sesi sudah berstatus Izin/Sakit/Alpa | Badge **Terlewat** tidak muncul dan tombol menjadi **Sudah dicatat**; buka riwayat kehadiran di detail jadwal/murid untuk mengubah atau menghapus |
| Notifikasi **Cuti sudah berakhir** tidak muncul | Izin notifikasi ditolak atau tanggal kembali les masih di masa depan | Kartu **Cuti Sudah Berakhir** di Dashboard tetap muncul saat tanggal kembali tiba; buka Dashboard untuk mengaktifkan lagi |
| Murid nonaktif tidak muncul di pembuatan jadwal | Hanya murid Aktif yang tampil di dropdown | Aktifkan murid lebih dulu; murid nonaktif tidak dapat dibuatkan jadwal baru |
| Tutor nonaktif membuat jadwal jadi tanpa tutor | Menonaktifkan tutor melepas semua jadwalnya | Jadwal tampil **Belum ada tutor** dan masuk Dashboard **Jadwal Aktif tanpa tutor**; aktifkan tutor atau assign tutor pengganti |
| Tombol kehadiran tidak muncul atau nonaktif | Jadwal Nonaktif, sesi hari ini belum berakhir, kehadiran sudah dicatat (Hadir/Izin/Sakit/Alpa), atau jadwal dibuat setelah sesi berakhir | Buka detail jadwal: aktifkan jadwal bila Nonaktif, tunggu jam selesai sesi, atau cek riwayat presensi. Penjelasan lengkap di FAQ 8.11; jadwal dan Presensi lampau tetap tampil di riwayat murid dan tutor |
| Data hilang setelah update ke skema 5 | Database lama dibuat ulang karena skema berubah (tanpa migrasi data lama) | Data lokal lama tidak terbawa; restore backup format baru bila ada, atau input ulang. Export backup selalu sebelum update besar |
| Sesi honor 0 tidak bisa dibayar | Honor sesi 0 tetap dapat ditandai sudah dibayar | Pilih sesi lalu bayar dengan nominal Rp0; detail pembayaran honor bernilai 0 tersimpan dan sesi hilang dari daftar belum dibayar |
| Data hilang setelah update aplikasi | Migrasi gagal atau terhenti | Aplikasi otomatis me-restore backup sebelum migrasi; pastikan ruang cukup lalu update ulang; jika perlu restore backup ZIP terakhir |
| Pengingat dobel | Seharusnya tidak terjadi (nama pekerjaan unik) | Buka ulang aplikasi agar rekonsiliasi berjalan; laporkan jika tetap dobel |
| Asisten Lespri menjawab salah atau tidak tersedia | Cache FAQ kedaluwarsa, offline, layanan gagal, data tidak ada di konteks, topik di luar whitelist, nama ambigu, atau pertanyaan aksi | Buka **Buka FAQ** di chat **Asisten Lespri** dan cocokkan; untuk angka kondisi data, buka menu terkait (Dashboard/Keuangan → Tagihan Murid/Honor Tutor) dan verifikasi periode/filter; jangan bertransaksi berdasarkan jawaban yang tidak ada di FAQ/konteks; untuk permintaan aksi, ikuti arahan menu; laporkan pertanyaan + jawaban tanpa data pribadi |

---

## 17. Yang Tidak Didukung Aplikasi

Hal berikut **sengaja tidak ada** di MVP:

- Login, multi-user, role/permission, dan akun tutor/orang tua.
- Sinkronisasi cloud, server pusat, multi-perangkat realtime, dan pembayaran simultan dari dua perangkat; aplikasi dipakai pada satu ponsel pengelola.
- Tablet dan orientasi landscape; antarmuka dioptimalkan untuk ponsel portrait.
- WhatsApp otomatis (bot/API resmi); aplikasi hanya membuka `wa.me`.
- Tagihan manual, jenis tagihan, jatuh tempo, diskon, penyesuaian, dan data wali.
- Metode pembayaran dan nomor referensi.
- Rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, dan period lock.
- Laporan laba-rugi, grafik, dan analitik keuangan.
- Paket les prabayar.
- Frekuensi selain mingguan, jadwal berulang lebih dari sekali, dan jadwal ad-hoc tanpa jadwal rutin.
- Laporan rekap bulanan atau persentase kehadiran per periode (ringkasan kehadiran hanya jumlah seluruh riwayat murid).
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
| Koreksi pembayaran | Tagihan: record baru bernominal negatif lewat **Catat Pembayaran**. Honor: **Catat pembayaran koreksi honor**. Record asli tidak dihapus |
| Honor | Dari snapshot `Presensi.honor_tutor`; tidak tergantung pembayaran murid; tidak dapat dihapus, koreksi nominal lewat **pembayaran koreksi honor** tanpa mengubah status sesi sudah dibayar; honor sesi 0 boleh dibayar Rp0 untuk menandai sudah dibayar |
| Tanggal bayar | Bebas (lampau, hari ini, akan datang) untuk tagihan maupun honor; status hanya dari nominal |
| Jadwal | Pola mingguan hari + jam; tanpa tanggal; ubah = reschedule semua kemunculan berikutnya |
| Pengecualian | Libur/Batal/Pindah hanya untuk satu tanggal tanpa mengubah pola; pengingat, tagihan, dan honor mengikuti pengecualian |
| Sesi pengganti | Pindah menghasilkan sesi pengganti dengan jam (dan opsional tutor/tarif/honor/lokasi) pengganti; presensi terpisah lewat `sesi_key`; rapel di hari pola sama diperbolehkan bila jam tidak beririsan |
| Ketersediaan tutor | Wajib cocok jika tutor dipilih; tidak dapat di-override |
| Konflik jadwal | Tidak dapat di-override; ubah waktu/tutor atau nonaktifkan salah satu jadwal |
| Status | Murid Aktif/Cuti/Nonaktif; tutor dan jadwal Aktif/Nonaktif. Nonaktif murid → semua jadwal nonaktif; Cuti murid → jadwal Aktif nonaktif sementara dan hanya jadwal berpenanda cuti yang aktif kembali saat Aktifkan Kembali. Nonaktif tutor → semua jadwal dilepas; jadwal nonaktif → tombol kehadiran disabled, tetap di riwayat |
| Kehadiran | Hadir dicatat di Presensi dan ditagih/dihitung honor; Izin/Sakit/Alpa dicatat di Ketidakhadiran, tidak ditagih, tidak dihitung honor; satu kemunculan hanya satu status |
| ID siswa | Prefix `SIS` (mis. `SIS-0001`), bukan `MUR` |
| Hapus | Tanpa relasi hard delete; berelasi soft delete; mapel dirujuk tidak bisa dihapus |
| Presensi terkunci | Setelah masuk tagihan atau pembayaran honor |
| Backup | Arsip ZIP berisi CSV per entitas + metadata; soft-deleted ikut; restore mengganti seluruh database |
| Migrasi | Update menjaga data; backup otomatis sebelum migrasi dan restore otomatis bila migrasi gagal |
| Penyimpanan penuh | Tampilkan error, batalkan operasi, database tidak berubah, tidak ada file parsial |
| Reset | Backup dulu, konfirmasi ganda, hard delete semua, seeder jenjang dan kelas diisi ulang; database kosong tanpa konfirmasi |
| Asisten Lespri | Menjawab dari FAQ dan ringkasan kondisi data lokal read-only untuk topik whitelist; tidak mengubah data; footer sesuai sumber (FAQ atau data+FAQ) |

---

