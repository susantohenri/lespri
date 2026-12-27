# Contoh Nyata Penggunaan Tombol, Dropdown, dan Input

**Tanggal:** 23 Desember 2026
**Sumber:** kode UI aplikasi lespri (`MainActivity.kt`, `ui/Common.kt`, `ui/screens/*.kt`). Aplikasi belum dijalankan di perangkat saat dokumen ini dibuat; semua contoh disusun dari alur kode.
**Gambaran usaha:** bimbel rumahan, 15 tutor, 50 murid (SD sampai mahasiswa/CPNS). Pengelola bekerja dari HP.

> Cara baca: **Kontrol** = nama tombol/dropdown/input di layar. **Contoh nyata** = situasi kerja yang lazim. **Hasil** = yang terjadi setelah dipakai.

---

## 1. Kontrol Umum (dipakai di banyak layar)

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| Kolom **Cari** | Input teks | Pagi hari Bu Rina ingin cek murid "Andi". Ketik `andi` di daftar Murid. | Daftar langsung menyaring; tombol **✕** muncul di kanan kolom. |
| Tombol **✕** (di kolom cari) | Tombol kecil | Setelah menemukan Andi, Bu Rina ingin lihat semua murid lagi. Tekan **✕**. | Kolom kosong, daftar kembali penuh. |
| **DateField** (Sejak, Hingga, Tanggal bayar, Tanggal koreksi) | Input tanggal (dialog kalender) | Menagih les bulan November: tap **Sejak**, pilih 1 Nov 2026; tap **Hingga**, pilih 30 Nov 2026. | Filter tanggal terisi; daftar mengikuti rentang. Tanggal disimpan ISO, tampil format Indonesia. |
| **TimeField** (Jam mulai, Jam selesai, Jam aktual) | Input jam (dialog 24 jam) | Membuat jadwal les sore: tap **Jam mulai**, pilih 15:30; **Jam selesai** otomatis 16:30. | Jam tersimpan 24 jam; tampil `15:30–16:30`. Tidak bisa mengetik jam bebas. |
| **DropdownField** | Dropdown | Saat tambah jadwal, tap **Murid**, pilih `Andi Saputra (SD Kelas 4)`. | Nilai terpilih tampil di field; form memakai ID murid. |
| **ConfirmDialog** (dialog konfirmasi) | Dialog | Salah tap **Hapus** pada murid? Tekan **Batal** di dialog. | Data tidak berubah. Tekan **Hapus** baru data dihapus/diarsipkan. |
| Tombol **+** bulat | Floating action button kanan bawah | Di daftar Murid, tekan **+** untuk menambah murid baru. | Layar **Tambah Murid** terbuka. |
| **Menu overflow ⋮** | Ikon kanan atas | Mau ubah template WA: tap **⋮** → **Pesan WhatsApp**. | Layar Pesan WhatsApp terbuka; halaman yang sedang dibuka diganti. |
| **Simpan** | Tombol | Setelah mengisi form murid, tekan **Simpan**. | Data disimpan; aplikasi pindah ke layar detail/data sebelumnya. |
| **Batal** | Tombol | Saat mengisi form lalu berubah pikiran. | Form ditutup/dibatalkan tanpa menyimpan. |

---

## 2. Dashboard

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Buat Jadwal** (Aksi Cepat) | Tombol | Andi baru daftar les Matematika tiap Senin. Tekan **Buat Jadwal**. | Form jadwal baru terbuka. Tombol hanya muncul bila ada murid Aktif. |
| **Tambah Murid** (Aksi Cepat) | Tombol | Ada murid baru dari rekomendasi tetangga. Tekan **Tambah Murid**. | Form murid baru terbuka. Selalu tampil. |
| **Tambah Tutor** (Aksi Cepat) | Tombol | Bu Sari (tutor baru) siap mengajar. Tekan **Tambah Tutor**. | Form tutor baru terbuka. Selalu tampil. |
| **Catat Pembayaran** (Aksi Cepat) | Tombol | Orang tua Andi transfer cicilan Rp100.000. Tekan **Catat Pembayaran**. | Keuangan → Tagihan Murid terbuka dengan filter **Belum Lunas**. Hanya tampil bila ada tagihan belum lunas. |
| **Bayar Honor Tutor** (Aksi Cepat) | Tombol | Akhir pekan, Bu Rina membayar honor Pak Budi. Tekan **Bayar Honor Tutor**. | Keuangan → Honor Tutor dengan filter semua tutor belum dibayar. Hanya tampil bila ada honor belum dibayar. |
| **Backup Data** (Aksi Cepat) | Tombol | Sebelum reset/ganti HP. Tekan **Backup Data**. | Layar Backup & Pulihkan Data terbuka. Hanya tampil bila ada data. |
| **Isi Presensi** (Jadwal Hari Ini) | Tombol | Les Andi jam 15:00–16:00 sudah selesai. Tekan **Isi Presensi**. | Form presensi terbuka dengan snapshot sesi. Sebelum jam mulai, tombol **Belum dimulai**; selama sesi berjalan **Belum selesai** (keduanya nonaktif). |
| **Nonaktifkan** (Jadwal Hari Ini) | Tombol | Andi berhenti les mulai bulan depan. Tekan **Nonaktifkan**, lalu konfirmasi. | Dialog konfirmasi muncul; **Batal** tidak mengubah apa pun; setelah konfirmasi status jadwal jadi **Nonaktif**, jadwal hilang dari Jadwal Hari Ini, pengingat dibatalkan. |
| **Kirim pengingat WA** (Jadwal Hari Ini) | Tombol | Pengingat otomatis tidak muncul. Tekan **Kirim pengingat WA**. | WhatsApp tutor terbuka dengan pesan pengingat siap kirim. Nonaktif bila tutor kosong/nomor tidak valid. |
| **Kelola** (per baris Perlu Dikerjakan) | Tombol | Angka "Presensi belum ditagih" 12. Tekan **Kelola**. | Keuangan → Buat Tagihan terbuka dengan filter awal dan semua sesi belum ditagih. |
| **Backup sekarang** (Peringatan) | Tombol | Backup terakhir >7 hari. Tekan **Backup sekarang**. | Layar Backup & Pulihkan Data terbuka. |
| **Tambah Murid** / **Pulihkan dari Backup** (kondisi kosong) | Tombol | Baru instal aplikasi. Tekan **Tambah Murid** atau **Pulihkan dari Backup**. | Form murid baru atau layar import terbuka. |
| **⋮** | Menu overflow | Mau buka Mata Pelajaran/Jenjang/Kelas/Pesan WhatsApp/Backup & Pulihkan Data/Pengaturan. | Pilih salah satu item menu. |
| **Asisten Lespri** (floating button ikon chat) | Floating button | Mau bertanya cara memakai atau mengatasi kendala di aplikasi. Tekan ikon chat di kanan bawah Dashboard. | Layar chat **Asisten Lespri** terbuka dengan greeting dan tombol **Buka FAQ**. Hanya tampil di Dashboard. |

---

## 3. Murid

### Daftar Murid

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Cari nama/telepon** | Input teks | Cari `0812` untuk menemukan murid dari nomor telepon. | Daftar menyaring nama atau telepon. |
| Chip **Status** (Semua/Aktif/Nonaktif) | Tombol chip | Tampilkan hanya murid Aktif. | Filter status berubah. |
| Chip **Kepemilikan jadwal** (Semua/Sudah punya/Belum punya) | Tombol chip | Cari murid yang sudah terdaftar tapi belum punya jadwal. Pilih **Belum punya**. | Daftar hanya murid tanpa jadwal. |
| **Jenjang** | Dropdown | Tampilkan murid SD saja. Pilih `SD`. | Daftar hanya murid jenjang SD. |
| **Kelas** | Dropdown | Cari murid kelas 4. Pilih `4`. | Daftar hanya murid kelas 4. |
| **Hapus filter** | Tombol | Kembali lihat semua murid. | Semua filter dan pencarian di halaman itu dihapus (bukan hanya filter dari Dashboard). |
| **Tutup** | Tombol | Selesai menindaklanjuti murid tanpa jadwal. | Banner tujuan Dashboard ditutup. |
| **Buat Jadwal** (di baris murid, saat dibuka dari Dashboard) | Tombol | Andi belum punya jadwal. Tekan **Buat Jadwal**. | Form jadwal terbuka dengan murid Andi sudah terpilih. |
| Baris murid | Tombol baris | Lihat biodata dan riwayat Andi. | Layar Detail Murid terbuka. |
| **+** | Floating button | Tambah murid baru. | Form Tambah Murid terbuka. |

### Form Tambah/Ubah Murid

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Nama** | Input teks (wajib) | Isi `Andi Saputra`. | Wajib diisi; kosong membuat simpan ditolak. |
| **Jenjang** | Dropdown | Pilih `SD`. | Tersimpan sebagai jenjang Andi. |
| **Kelas** | Dropdown | Pilih `4`. | Tersimpan; tampil `SD Kelas 4`. |
| **Alamat / lokasi belajar** | Input teks (banyak baris) | Isi `Jl. Merdeka No. 10`. | Dipakai sebagai lokasi default jadwal nanti. |
| **Telepon/WhatsApp** | Input teks | Isi nomor orang tua `081234567890`. | Dipakai untuk aksi WA (tagihan/pengingat). |
| **Catatan** | Input teks (banyak baris) | Tulis `Perlu fokus matematika`. | Tersimpan di biodata. |
| **Simpan** | Tombol | Simpan murid baru. | Murid tersimpan Aktif; layar pindah ke detail murid. |

### Detail Murid

Bagian pada Detail Murid memakai kartu **accordion** (**Biodata** terbuka default; bagian lain tertutup dengan ringkasan di header), sementara tombol aksi utama **Buat Jadwal** dan **Buat Tagihan** tetap terlihat di luar accordion. Teks **Belum ada tutor** dan status **Izin/Sakit/Alpa** disorot merah.

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Ubah** | Tombol | Nomor WA Andi ganti. Tekan **Ubah**, edit, simpan. | Form Ubah Murid terbuka. |
| **Nonaktifkan** / **Aktifkan** | Tombol | Andi cuti sekolah 2 bulan. Tekan **Nonaktifkan**, konfirmasi. | Murid Nonaktif; semua jadwalnya ikut Nonaktif. Setelah cuti selesai, **Aktifkan** murid, lalu aktifkan jadwal manual. |
| **Hapus** | Tombol | Murid pindah kota. Tekan **Hapus**, konfirmasi. | Tanpa relasi: dihapus permanen. Ada relasi: diarsipkan (soft delete). |
| **Buat Jadwal** | Tombol | Tambah jadwal les baru untuk Andi. | Form jadwal terbuka dengan murid terpilih. Nonaktif untuk murid Nonaktif. |
| **Buat Tagihan** | Tombol | Menagih sesi Andi bulan ini. | Hanya tampil bila Andi punya sesi belum ditagih; membuka Keuangan → Buat Tagihan dengan Murid = Andi. |
| **Atur Tutor** | Tombol | Cari tutor untuk jadwal Andi yang belum bertutor. | Halaman Jadwal dengan filter Murid = Andi (semua status). |
| Baris jadwal / presensi / tagihan | Tombol baris | Tekan baris tagihan untuk melihat rincian. | Layar detail terkait terbuka. |

---

## 4. Tutor

### Daftar Tutor

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Cari nama/telepon** | Input teks | Cari `budi`. | Daftar menyaring tutor. |
| Chip **Status** | Tombol chip | Tampilkan tutor Nonaktif saja. | Filter status berubah. |
| **Mapel** | Dropdown | Cari tutor yang mengajar Matematika. | Daftar hanya tutor berkompetensi Matematika. |
| **Jenjang** | Dropdown | Cari tutor yang bisa mengajar SD. | Daftar hanya tutor berkompetensi jenjang SD. |
| Baris tutor | Tombol baris | Buka profil Pak Budi. | Layar Detail Tutor terbuka. |
| **+** | Floating button | Tambah tutor baru. | Form Tambah Tutor terbuka. |

### Form Tambah/Ubah Tutor

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Nama** | Input teks (wajib) | `Budi Santoso`. | Wajib diisi. |
| **Telepon** | Input teks | `081234567890`. | Dipakai untuk pengingat WA. |
| **Domisili** | Input teks | `Jakarta Selatan`. | Dipakai untuk skor kecocokan tutor. |
| **Rekening bank** | Input teks | `1234567890 BCA`. | Tampil saat membayar honor. |
| **Catatan** | Input teks (banyak baris) | `Bisa mengajar sore`. | Tersimpan di biodata. |
| **Simpan** | Tombol | Simpan tutor baru. | Tutor tersimpan Aktif; layar pindah ke detail tutor. |

### Detail Tutor

Bagian pada Detail Tutor memakai kartu **accordion** (**Biodata** terbuka default; bagian lain tertutup dengan ringkasan di header), sementara tombol **Bayar honor** tetap terlihat di luar accordion.

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Ubah** | Tombol | Ganti nomor WA Pak Budi. | Form Ubah Tutor terbuka. |
| **Nonaktifkan** / **Aktifkan** | Tombol | Pak Budi berhenti mengajar. Konfirmasi. | Tutor Nonaktif; semua jadwalnya dilepas menjadi **Belum ada tutor**. |
| **Hapus** | Tombol | Tutor keluar dari daftar. Konfirmasi. | Tanpa relasi: permanen; ada relasi: diarsipkan. |
| **Bayar honor** | Tombol | Bayar honor Pak Budi bulan ini. | Keuangan → Honor Tutor dengan tutor Pak Budi terpilih. |
| **Tambah Kompetensi** | Tombol | Pak Budi bisa mengajar Fisika SMA. | Dialog: pilih **Mata pelajaran** Fisika, **Jenjang** SMA, **Simpan**. |
| **Mapel tidak ada di daftar? Tambah** (di dialog kompetensi) | Tombol | Mapel "Koding" belum ada. Tekan tombol ini, isi Nama, **Simpan mapel**. | Mapel baru dibuat dan langsung terpilih. |
| **Hapus** (di baris kompetensi) | Tombol teks | Kompetensi salah input. | Kompetensi dihapus. |
| **Tambah Ketersediaan** | Tombol | Pak Budi bisa mengajar Senin 14:00–17:00. | Dialog: pilih **Hari** Senin, **Jam mulai** 14:00, **Jam selesai** otomatis 15:00 lalu ubah ke 17:00, **Simpan**. |
| **Hapus** (di baris ketersediaan) | Tombol teks | Slot Senin sudah tidak dipakai. | Slot ketersediaan dihapus. |
| **Tetapkan** (di Jadwal yang Cocok) | Tombol | Pak Budi cocok mengajar jadwal Selasa 10:00 tanpa tutor. Tekan **Tetapkan**, konfirmasi. | Tutor ditetapkan ke jadwal tersebut. |
| **Kirim konfirmasi honor WA** / **(koreksi)** | Tombol teks | Kirim bukti pembayaran honor ke Pak Budi. | WhatsApp Pak Budi terbuka dengan pesan konfirmasi. |
| **Catat pembayaran koreksi honor** | Tombol | Nominal honor sebelumnya salah ketik. | Dialog: isi **Nominal koreksi (boleh negatif)** dan **Catatan alasan**, **Simpan**. Record asli tetap. |

---

## 5. Jadwal

Halaman Jadwal kini satu daftar untuk semua jadwal (Aktif dan Nonaktif), urut hari lalu jam. Tidak ada tombol Agenda/Mingguan/Daftar.

### Daftar Jadwal

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Hari** | Dropdown | Lihat jadwal hari Senin saja. | Daftar menyaring hari Senin. |
| **Status** | Dropdown | Lihat jadwal yang sudah dinonaktifkan. Pilih `Nonaktif`. | Daftar menampilkan jadwal Nonaktif. |
| **Tutor** | Dropdown | Cari jadwal yang belum punya tutor. Pilih `Belum ada tutor`. | Daftar hanya jadwal tanpa tutor. |
| **Murid** | Dropdown | Lihat semua jadwal Andi. Pilih `Andi Saputra`. | Daftar hanya jadwal Andi. |
| **Mapel** | Dropdown | Lihat jadwal Matematika. | Daftar hanya jadwal Matematika. |
| **Hapus filter** / **Tutup** | Tombol | Bersihkan filter dari Dashboard. | Filter direset / banner tujuan ditutup. |
| **Atur Tutor** (di baris) | Tombol | Jadwal Selasa belum ada tutor. Tekan **Atur Tutor**. | Form ubah jadwal terbuka. |
| **Isi Presensi** / **Sudah diisi** / **Belum selesai** / **Belum dimulai** | Tombol | Jadwal aktif hari ini. Setelah sesi selesai, tekan **Isi Presensi**. | Form presensi terbuka. Bila sudah diisi, tombol **Sudah diisi** nonaktif; bila sesi belum dimulai, tombol **Belum dimulai**; selama berjalan **Belum selesai** (keduanya nonaktif). Di halaman daftar jadwal, baris hari ini yang juga butuh **Atur Tutor** menampilkan kedua tombol. |
| Baris jadwal | Tombol baris | Lihat margin dan detail jadwal. | Layar Detail Jadwal terbuka. |
| **Libur Rentang Tanggal** | Tombol | Sekolah libur seminggu; semua kelas tidak jalan. | Layar **Libur Rentang Tanggal** terbuka (lihat bagian 7b). |
| **Sesi Pengganti Hari Ini** | Kartu baris | Ada sesi pindahan yang jatuh hari ini. | Kartu sesi pengganti tampil dengan jam pengganti, tombol **Isi Presensi** (setelah jam pengganti selesai), **Kirim pengingat WA**, dan **Pindah lagi / Batal**. |
| **+** | Floating button | Tambah jadwal baru. | Form Tambah Jadwal terbuka. |

### Form Tambah/Ubah Jadwal

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Murid** | Dropdown (wajib) | Pilih `Andi Saputra (SD Kelas 4)`. | Lokasi belajar otomatis terisi alamat Andi. |
| **Mata pelajaran** | Dropdown (wajib) | Pilih `Matematika`. | Mapel jadwal terisi. |
| **Mapel tidak ada di daftar? Tambah** | Tombol | Mapel baru belum ada. Tekan, isi **Nama mata pelajaran baru**, tekan **Simpan mapel**. | Mapel baru dibuat dan terpilih; isian form lain tidak hilang. |
| **Hari** | Chip multi-pilih (wajib, form **Tambah**) / Dropdown satu hari (form **Ubah**) | Les Senin, Rabu, Jumat: ketuk chip `Senin`, `Rabu`, `Jumat`. | Tiga hari terpilih (teks bantuan **Boleh pilih lebih dari satu hari**); satu kali **Simpan** membuat tiga jadwal, satu per hari. Di form **Ubah** hanya satu hari yang dapat dipilih. |
| **Jam mulai** | TimeField | Pilih `15:00`. | **Jam selesai** otomatis `16:00`. |
| **Jam selesai** | TimeField | Les 90 menit: ubah ke `16:30`. | Rentang jam tersimpan; bila tidak setelah jam mulai muncul **Harus setelah jam mulai**. |
| **Tarif murid** | Input angka (wajib) | Isi `200000`. | Tampil `Rp200.000` di bawah field. |
| **Honor tutor** | Input angka (wajib, boleh 0) | Isi `150000`. | Tampil `Rp150.000`; margin dihitung Rp50.000. |
| **Tutor: ...** | Tombol pembuka dialog | Pilih Pak Budi. | Dialog **Pilih Tutor**: semua tutor tampil, yang cocok paling atas; yang tidak cocok menampilkan alasan pertama (status, kompetensi, ketersediaan, jadwal) dan nonaktif; pilihan **Belum ada tutor (kosongkan)** mengosongkan tutor. Bila beberapa hari terpilih, ketersediaan dicek untuk semua hari dan alasan menyebut hari yang gagal (mis. **Tidak tersedia pada Jumat**). |
| **Lokasi belajar** | Input teks | Les dipindah ke rumah nenek: ubah alamat. | Lokasi khusus jadwal tersimpan; tidak menimpa alamat murid. |
| **Catatan** | Input teks (banyak baris) | `Bawa modul latihan`. | Catatan jadwal tersimpan. |
| **Alasan perubahan jadwal** | Input teks (hanya saat Ubah) | Tutor berhalangan pindah jam. | Alasan tercatat saat simpan. |
| **Simpan** | Tombol | Simpan jadwal. | Bila bentrok, simpan ditolak dengan pesan **Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama. Ubah hari atau jam jadwal.**; tidak ada opsi override. Bila tidak bentrok, jadwal tersimpan. Beberapa hari: satu hari gagal → seluruh batch ditolak, banner **Jadwal belum disimpan** berisi baris per hari (mis. **Rabu: Jadwal bentrok ...**); semua valid → satu jadwal per hari dan daftar **Jadwal** dengan snackbar **3 jadwal disimpan (Senin, Rabu, Jumat).**. Satu jadwal tetap satu hari; tombol **Simpan** nonaktif selama proses. |

### Detail Jadwal

Bagian pada Detail Jadwal memakai kartu **accordion** (**Detail Jadwal** terbuka default; bagian lain tertutup dengan ringkasan di header), sementara tombol aksi utama tetap terlihat di luar accordion. Teks **Belum ada tutor** dan status **Izin/Sakit/Alpa** disorot merah.

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Isi Presensi ...** | Tombol | Sesi terakhir sudah lewat. | Form presensi terbuka untuk kemunculan terakhir. Tombol hanya tampil bila bisa diisi (Aktif, ada sesi berakhir, belum ada presensi); jika tidak, tersembunyi. |
| **Ubah** | Tombol | Ganti jam atau tarif. | Form Ubah Jadwal terbuka. |
| **Atur Pengecualian** | Tombol | Murid libur satu tanggal atau minta pindah. | Form **Atur Pengecualian** terbuka untuk jadwal ini (hanya jadwal **Aktif**). |
| **Pengecualian & Sesi Pengganti** | Bagian | Lihat riwayat pengecualian dan sesi pengganti. | Daftar pengecualian per tanggal beserta jenis, catatan, riwayat perubahan, dan aksi ubah. |
| **Nonaktifkan** / **Aktifkan** | Tombol | Hentikan pola les sementara. Konfirmasi. | Status jadwal berubah; pengingat dijadwalkan ulang atau dibatalkan. |
| **Hapus** | Tombol | Jadwal tidak dipakai lagi. Konfirmasi. | Tanpa presensi dan tanpa pengecualian: permanen; ada presensi atau pengecualian: diarsipkan (soft delete), riwayat pengecualian tetap ada. |
| Baris presensi | Tombol baris | Lihat/koreksi presensi. | Form presensi terbuka (terkunci bila sudah ditagih/dibayar honor). |

### Form Presensi

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Jam mulai aktual** | TimeField | Les mulai 15:10, bukan 15:00. | Jam aktual tercatat. |
| **Jam selesai aktual** | TimeField | Selesai 16:35. | Jam aktual tercatat; harus setelah jam mulai. |
| **Catatan** | Input teks | `Bab pecahan, PR halaman 12`. | Catatan pertemuan tersimpan. |
| **Simpan Presensi** / **Simpan Perubahan** | Tombol | Simpan presensi sesi. | Presensi tersimpan; layar kembali. |
| **Hapus Presensi** | Tombol | Salah input tanggal/jam sebelum ditagih. Konfirmasi. | Record presensi dihapus, kemunculan bisa diisi ulang. |

---

## 6. Keuangan

Tab memakai chip: **Buat Tagihan**, **Tagihan Murid**, **Honor Tutor**.

### Buat Tagihan

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Murid** | Dropdown | Tagih Andi bulan ini. Pilih `Andi Saputra`. | Hanya sesi belum ditagih milik Andi yang tampil. |
| **Sejak** / **Hingga** | DateField | Batasi ke sesi 1–30 November 2026. | Daftar sesi mengikuti rentang tanggal. |
| Checkbox sesi | Kotak centang | Centang 4 sesi Matematika Andi. | Subtotal, total, dan periode terisi otomatis. Bila pindah murid, pilihan murid sebelumnya dikosongkan. |
| **Catatan** | Input teks | `Tagihan November`. | Catatan tersimpan di tagihan. |
| **Terbitkan Tagihan** | Tombol | Terbitkan tagihan untuk sesi terpilih. | Tagihan baru dibuat (status Belum Bayar); layar pindah ke Detail Tagihan. |
| **Hapus filter** / **Tutup** | Tombol | Kembalikan filter dari Dashboard. | Filter direset / banner ditutup. |

### Tagihan Murid

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| Chip **Status bayar** | Tombol chip | Lihat tagihan belum lunas saja. Pilih **Belum Lunas**. | Daftar menyaring status bayar. |
| **Murid** | Dropdown | Lihat tagihan satu murid. | Daftar menyaring murid. |
| **Cari nomor invoice/nama murid** | Input teks | Cari `INV-2026-0001` atau `andi`. | Daftar menyaring invoice atau nama. |
| Baris tagihan | Tombol baris | Buka tagihan Andi. | Detail Tagihan terbuka. |
| **+** | Floating button | Mau membuat tagihan baru. | Pindah ke tab **Buat Tagihan**. |
| **Hapus filter** / **Tutup** | Tombol | Reset filter dari Dashboard. | Filter direset / banner ditutup. |

### Detail Tagihan

Bagian pada Detail Tagihan memakai kartu **accordion** (**Tagihan {nomor}** terbuka default; bagian lain tertutup dengan ringkasan di header), sementara tombol **Catat Pembayaran**, **Kirim tagihan WA**, dan **Bagikan teks tagihan** tetap terlihat di luar accordion.

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Catat Pembayaran** | Tombol | Orang tua bayar Rp250.000. | Dialog: **Nominal (boleh negatif)** (otomatis sisa), **Tanggal pembayaran**, **Catatan (opsional)**, **Simpan**. Nominal > sisa memunculkan peringatan dan wajib centang **Saya memahami kelebihan bersifat final.** |
| **Kirim tagihan WA** | Tombol | Kirim tagihan ke orang tua Andi. | WhatsApp terbuka dengan template tagihan. Nonaktif bila nomor tidak valid. |
| **Kirim konfirmasi pembayaran WA** (di tiap baris pembayaran) | Tombol teks | Kirim bukti terima pembayaran. | WhatsApp terbuka dengan konfirmasi dan sisa tagihan. |
| **Nominal negatif** (di dialog **Catat Pembayaran**) | Input angka | Salah ketik nominal; tulis `-50000`. | Tersimpan sebagai record koreksi baru; catatan opsional dan alasan tidak diperiksa; record asli tetap; status dan sisa dihitung ulang. Nominal `0` ditolak. |
| **Simpan** / **Batal** (di dialog) | Tombol | Simpan atau batalkan pembayaran. | Tersimpan / dialog ditutup tanpa perubahan. |

### Honor Tutor

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Tutor** | Dropdown | Bayar honor Pak Budi minggu ini. Pilih `Budi Santoso`. | Hanya sesi Pak Budi yang tampil. |
| **Tanggal sesi awal** / **Tanggal sesi akhir** | DateField | Batasi ke sesi 1–7 Desember 2026. | Daftar sesi mengikuti rentang. |
| Checkbox sesi | Kotak centang | Centang 3 sesi Pak Budi. | Ringkasan honor terpilih muncul. Sesi tanpa tutor tidak bisa dicentang. |
| **Bayar honor** | Tombol | Buka form pembayaran. | Dialog: **Nominal** (otomatis total), **Tanggal bayar**, **Simpan**. Kelebihan nominal wajib centang **Saya memahami kelebihan bersifat final.** |
| **Simpan** / **Batal** | Tombol | Simpan pembayaran honor. | Honor tersimpan; sesi hilang dari daftar belum dibayar. |

---

## 7. Master dan Menu Overflow

### ⋮ → Mata Pelajaran / Jenjang / Kelas

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Cari ...** | Input teks | Cari mapel `Fisika`. | Daftar menyaring nama. |
| **Nama ... baru** + **Tambah** | Input teks + tombol | Tambah mapel `Koding`. | Data baru tersimpan dan tampil di daftar. |
| **Ubah** | Tombol teks | Ganti nama kelas `7A` menjadi `7 Alfa`. | Dialog **Nama** + **Simpan**; murid yang memakai kelas ikut berubah. |
| **Hapus** | Tombol teks | Hapus jenjang kustom yang salah. | Dialog konfirmasi; ditolak bila masih dirujuk jadwal/kompetensi/murid. |

### ⋮ → Pesan WhatsApp

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Template** (kolom teks) | Input teks (banyak baris) | Ubah kata-kata pesan tagihan. | Pratinjau di bawah ikut berubah. |
| **Simpan** | Tombol | Simpan perubahan template. | Template tersimpan untuk pesan berikutnya. |
| **Kembalikan ke bawaan** | Tombol | Kembali ke template bawaan. Tekan **Kembalikan ke bawaan**, lalu konfirmasi. | Dialog konfirmasi muncul; **Batal** mempertahankan isi editor; konfirmasi mengembalikan template ke bawaan. |

### ⋮ → Backup & Pulihkan Data

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Backup Data** | Tombol | Backup akhir bulan. | Pilih lokasi file; file ZIP backup dibuat. |
| **Bagikan Backup** | Tombol | Kirim backup ke laptop lewat aplikasi lain. | Menu bagikan Android terbuka. |
| **Pilih File Backup** | Tombol | Restore data di HP baru. | Pilih file; dialog **Pratinjau Import** muncul. |
| **Gabung** | Tombol | Tambahkan data baru dari backup ke data sekarang. | Import digabung; data dengan ID sama dilewati/diperbarui. |
| **Restore** | Tombol | Ganti semua data dengan isi backup. | Dialog konfirmasi kedua; setelah setuju, backup otomatis dibuat lalu data diganti. |

### Asisten Lespri (floating button Dashboard) dan FAQ

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Asisten Lespri** | Floating button ikon chat | Mau bertanya cara membuat tagihan, mengatasi pengingat yang tidak muncul, atau memeriksa kondisi data. Tekan ikon chat di kanan bawah Dashboard. | Layar chat **Asisten Lespri** terbuka dengan greeting dan tombol **Buka FAQ**. |
| **Pertanyaan kondisi data** | Pertanyaan | `Total tagihan belum lunas bulan ini berapa?` | Jawaban angka/status sama dengan Dashboard/Keuangan untuk periode bulan berjalan; periode disebut; footer **Sumber: data lespri & Pusat Bantuan lespri**. |
| **Pertanyaan aksi** | Pertanyaan | `Hapus tagihan Ani` | Asisten menolak sopan dan mengarahkan ke menu terkait; data tidak berubah; tidak ada klaim aksi. |
| **Nama ambigu** | Pertanyaan | Dua murid bernama "Andi"; tanya `tagihan Andi`. | Asisten meminta klarifikasi dan menampilkan kandidat tanpa detail keuangan/jadwal; tidak menebak. |
| **Pertanyaan cara** | Pertanyaan | `Cara backup data` | Jawaban FAQ-only dengan footer **Sumber: Pusat Bantuan lespri**; tidak ada konteks data. |
| **Tulis pertanyaan atau kondisi data yang ingin dicek…** | Input teks | `Bagaimana cara membuat tagihan?` atau `Berapa total tagihan belum lunas bulan ini?` | Teks siap dikirim; penghitung karakter tampil. |
| **Kirim** | Tombol | Kirim pertanyaan ke Asisten Lespri. | Pertanyaan tampil sebagai gelembung kanan; jawaban dari Pusat Bantuan dan/atau ringkasan kondisi data lokal tampil sebagai gelembung kiri; bila teks memuat data pribadi, muncul dialog **Data pribadi terdeteksi** dengan pilihan **Kirim**/ **Batal**. |
| **Batalkan** | Tombol | Hentikan pencarian jawaban. | Proses berhenti; gelembung loading dihapus. |
| **Coba lagi** | Tombol | Ulangi pertanyaan saat jawaban gagal. | Hanya tampil pada gelembung bot yang gagal; pertanyaan dikirim ulang. |
| **Buka FAQ** | Tombol | Baca Pusat Bantuan offline. | Layar FAQ terbuka; tersedia di greeting, jawaban, gelembung gagal, dan area input. |
| **Cari topik...** (FAQ) | Input teks | Cari `honor`. | Bagian FAQ yang cocok tampil. |

### ⋮ → Pengaturan dan Reset Data

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Buka Kebijakan Privasi** | Tombol | Lihat kebijakan privasi. | Browser membuka tautan privacy policy. |
| **Reset data** | Tombol | Mulai periode baru setelah backup. | Layar Reset Data terbuka. |
| **Buat Backup** | Tombol | Siapkan backup sebelum reset. | File backup ZIP dibuat di memori, ukuran tampil. |
| **Simpan file cadangan** | Tombol | Simpan file backup ke penyimpanan HP. | Pilih lokasi; status tersimpan tampil. |
| **Lanjut** | Tombol | Lanjut ke konfirmasi reset. | Langkah konfirmasi tampil. |
| **Konfirmasi** (ketik `RESET`) | Input teks | Pengelola mengetik `RESET`. | Tombol **Reset Sekarang** aktif hanya bila teks tepat. |
| **Reset Sekarang** | Tombol | Menghapus semua data. | Data direset; jenjang/kelas bawaan diisi ulang; tombol **Kembali ke Dashboard**. |
| **Kembali** / **Kembali ke Dashboard** | Tombol | Batalkan atau kembali. | Kembali ke langkah sebelumnya / Dashboard. |

---

## 7. Kontrol Baru Gelombang 1–5 UX (24 Des 2026)

| Layar | Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|---|
| Dashboard | Ikon **Cari** di TopBar | Tombol | Cari "Rina" atau nomor invoice. | Layar Pencarian terbuka; hasil murid/tutor/tagihan/mapel dikelompokkan, maksimal 10 + **Lihat semua**. |
| Dashboard | Ringkasan & badge sesi | Teks | Hari ini 12 sesi, 3 belum presensi. | Ringkasan "12 sesi · 3 belum presensi"; badge **Sedang berlangsung** / **Terlewat** tampil di baris sesi. |
| Dashboard | **Sudah diisi** | Tombol | Presensi jadwal hari ini sudah diisi. | Tombol nonaktif; form presensi kedua tidak bisa dibuka dari Dashboard. |
| Murid | **Filter (N)** | Tombol | Sembunyikan filter agar daftar murid lega. | Filter dilipat; ringkasan filter aktif tetap terlihat; buka lagi dengan **Tutup filter**. |
| Murid | **Tunggakan** | Teks | Murid punya sisa tagihan Rp300.000. | Nominal merah tampil di bawah subtitle baris murid. |
| Murid | Cari nama/telepon/wali/mapel | Input teks | Ketik nama wali atau "Matematika". | Daftar menyaring murid yang cocok. |
| Form Murid | **Nama wali** | Input teks | Isi nama orang tua murid SD. | Tersimpan opsional; tampil di detail; tidak dipakai untuk pengiriman WA. |
| Detail Murid | **Telepon** / **Kirim WA** | Tombol | Hubungi murid/wali dari biodata. | Telepon membuka pemanggil; Kirim WA membuka WhatsApp murid (nonaktif bila nomor tidak valid); tidak ada tombol **Lihat Jadwal**. |
| Form Tutor | Dialog **Tambah Kompetensi** | Dialog | Tutor baru disimpan. | Pilih mapel dan jenjang lalu **Simpan**, atau **Lewati**; detail tutor terbuka. |
| Jadwal | Pemilih **Murid** / **Tutor** | Dropdown | Pilih satu murid dari 50 murid. | Dialog berisi kotak **Cari**; ketik nama untuk menyaring lalu pilih. |
| Jadwal | **Filter (N)** | Tombol | Sembunyikan filter jadwal. | Filter dilipat dengan ringkasan; filter dari Dashboard tetap diterapkan. |
| Form Jadwal | **DateField** & **TimeField** | Input | Pilih tanggal 23 Des 2026 dan jam 15:30. | Tanggal tampil "23 Des 2026" (data tetap ISO); field jam menampilkan "Format 24 jam, mis. 15:30". |
| Keuangan → Buat Tagihan | **Pilih semua** | Tombol | Murid punya 10 sesi belum ditagih. | Semua sesi murid aktif tercentang; tombol berubah **Kosongkan pilihan**; tombol tidak tampil untuk murid lain saat satu murid aktif dipilih. |
| Keuangan → Buat Tagihan | Dialog **Tagihan diterbitkan** | Dialog | Tagihan satu murid berhasil terbit. | Pilih **Lanjut ke murid berikutnya** (filter Murid pindah) atau **Selesai** (buka detail tagihan). |
| Keuangan → Tagihan Murid | **Total sisa tagihan** | Teks | Filter Belum Lunas aktif. | Total sisa dari hasil filter tampil di atas daftar. |
| Keuangan → Tagihan Murid | **Kirim WA** | Tombol | Pengingat tagihan untuk baris belum lunas. | WhatsApp murid terbuka dengan template tagihan; nonaktif bila nomor tidak valid. |
| Keuangan → Honor Tutor | **Pilih semua** | Tombol | Bayar 8 sesi satu tutor. | Semua sesi tutor aktif tercentang; tombol berubah **Kosongkan pilihan**. |
| Detail Tagihan | **Bagikan teks tagihan** | Tombol | Kirim ringkasan ke aplikasi lain. | Menu bagikan Android terbuka dengan teks tagihan. |
| Backup & Pulihkan Data | **Backup Data** / **Gabungkan data** / **Ganti semua data dengan isi backup** | Tombol | Backup atau pulihkan data. | Label ramah pengguna; pratinjau memakai **Data terarsip**, bukan "soft-deleted". |
| Pengaturan | **Buka Kebijakan Privasi** | Tombol | Buka kebijakan privasi. | Browser terbuka; URL mentah tidak ditampilkan. |
| Pesan WhatsApp | **Simpan semua** | Tombol | Ubah dua template lalu simpan sekaligus. | Kartu berubah menampilkan **Belum disimpan**; **Simpan semua** menyimpan semua perubahan. |

---

## 7b. Pengecualian Sesi dan Sesi Pengganti (GAP-05, 26 Des 2026)

Kontrol baru:

| Layar | Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|---|
| Form Pengecualian | **Jenis** | Pilihan | Pilih `Libur`, `Batal`, atau `Pindah`. | Field pengganti hanya muncul untuk **Pindah**; teks penjelasan jenis tampil di bawah pilihan. |
| Form Pengecualian | **Tanggal pengganti**, **Jam mulai**, **Jam selesai** | DateField + TimeField | Pindah Senin 5 Jan ke Selasa 6 Jan 17:00–18:30. | Wajib untuk Pindah; divalidasi (setelah hari ini, tidak sama dengan tanggal asal, jam selesai setelah mulai, tidak bentrok). |
| Form Pengecualian | **Pengaturan Pengganti (opsional)** | Input | Tutor pengganti Bu Sari, tarif 100000, honor 80000, lokasi rumah nenek. | Field kosong memakai nilai jadwal; tutor pengganti divalidasi (Aktif, kompeten, tersedia, tidak bentrok). |
| Form Pengecualian | **Simpan** / **Hapus Pengecualian** | Tombol | Simpan pengecualian atau hapus sebelum ada presensi. | Tersimpan dan pengingat direkonsiliasi; hapus mengembalikan kemunculan rutin. Ditolak bila sudah ada Presensi atau terkunci. |
| Libur Rentang Tanggal | **Tanggal Mulai** / **Tanggal Selesai** | DateField | 5–11 Jan 2027. | Maksimal 90 hari per simpan; pratinjau jumlah pertemuan dibuat dan dilewati. |
| Libur Rentang Tanggal | **Cakupan Jadwal** | Chip | **Semua Jadwal Aktif** atau **Pilih Sebagian**. | **Pilih Sebagian** menampilkan **Filter Tutor**, tombol **Pilih semua jadwal tutor ini**, dan centang per jadwal. |
| Form Presensi sesi pengganti | Keterangan **Sesi pengganti dari ...** | Teks | Sesi pengganti dari Senin 5 Jan 2027. | Tanggal dan jam default memakai nilai pengganti; snapshot tarif/honor memakai override atau nilai jadwal. |
| Dashboard | **Pindah lagi / Batal** | Tombol | Sesi pengganti ternyata tidak jadi. | Form pengecualian asal terbuka; ubah tanggal/jam atau ganti jenis menjadi Libur/Batal. |

Kasus lapangan (seluruh kasus GAP-05 bagian 5.6):

### Kasus 1 — Libur satu pertemuan (tanggal merah)

- **Situasi:** Senin 5 Jan sekolah libur; jadwal rutin Senin 16:00–17:30 tidak berangkat.
- **Langkah:** Detail Jadwal → **Atur Pengecualian** → tanggal Senin 5 Jan → **Libur** → **Simpan**.
- **Hasil:** Kemunculan 5 Jan hilang dari Dashboard dan daftar jadwal, tidak dihitung "belum presensi"/**Terlewat**, pengingat tanggal itu dibatalkan, pola Senin tidak berubah, tidak ada tagihan/honor.
- **Batasan:** Tidak ada status izin/sakit/alpa (GAP-06); tanggal yang sudah lewat atau ber-presensi tidak dapat ditandai.

### Kasus 2 — Batal satu pertemuan (murid berhalangan mendadak)

- **Situasi:** Murid demam H-1; les Rabu 7 Jan dibatalkan, bukan libur sekolah.
- **Langkah:** Detail Jadwal → **Atur Pengecualian** → tanggal Rabu 7 Jan → **Batal** → isi catatan `Murid demam` → **Simpan**.
- **Hasil:** Efek sama dengan Libur; riwayat menyimpan jenis **Batal** dan catatan; pengingat dibatalkan; tidak ada tagihan/honor.
- **Batasan:** Tidak ada pengembalian dana atau status sakit; catatan hanya teks riwayat.

### Kasus 3 — Pindah ke tanggal/jam lain

- **Situasi:** Les Senin 5 Jan dipindah ke Selasa 6 Jan 17:00–18:30.
- **Langkah:** Detail Jadwal → **Atur Pengecualian** → tanggal Senin 5 Jan → **Pindah** → isi tanggal pengganti Selasa 6 Jan, jam 17:00–18:30 → **Simpan**.
- **Hasil:** Tanggal 5 Jan tidak menghasilkan sesi; 6 Jan menampilkan **Sesi Pengganti** dengan jam pengganti; pengingat mengikuti 6 Jan 17:00–18:30; setelah sesi selesai, presensi diisi dari kartu sesi pengganti dan masuk tagihan/honor. Tanggal asal tetap tanpa tagihan/honor.
- **Batasan:** Hanya satu sesi pengganti per tanggal asal; tanggal pengganti harus setelah hari ini dan tidak bentrok dengan jadwal tutor/murid lain.

### Kasus 4 — Pindah ke hari yang sama dengan jadwal rutin lain

- **Situasi:** Murid minta tambahan hari Rabu; jadwal rutin Rabu 15:00–16:30 tetap ada. Sesi Senin dipindah ke Rabu 17:00–18:00.
- **Langkah:** Buat **Pindah** dari Senin ke Rabu 17:00–18:00.
- **Hasil:** Diterima karena jam tidak beririsan; pada Rabu tampil dua sesi terpisah (rutin 15:00–16:30 dan sesi pengganti 17:00–18:00), masing-masing dapat diisi presensi.
- **Batasan:** Jam yang beririsan dengan kemunculan rutin di hari pola yang sama ditolak.

### Kasus 5 — Validasi tanggal/jam pengganti dan tutor bentrok

- **Situasi:** Pengelola salah mengetik tanggal lampau atau jam bentrok dengan jadwal tutor lain.
- **Langkah:** Coba simpan **Pindah** dengan tanggal sama dengan tanggal asal, tanggal lampau, jam selesai ≤ mulai, atau tutor yang bentrok/nonaktif/tidak tersedia.
- **Hasil:** Simpan ditolak dengan pesan jelas; tidak ada record berubah. Pilihan tutor yang valid tetap bisa disimpan.
- **Batasan:** Ketersediaan tutor pengganti dan bentrok jadwal tidak dapat di-override (sama dengan aturan jadwal rutin).

### Kasus 6 — Rapel dua sesi di hari pola yang sama

- **Situasi:** Jadwal rutin Senin 16:00–17:30; sesi Senin 5 Jan dipindah ke Senin 12 Jan 14:00–15:00 (rapel sebelum sesi rutin).
- **Langkah:** Buat **Pindah** ke Senin 12 Jan 14:00–15:00. Pada 12 Jan, buka Dashboard/Daftar Jadwal; isi presensi kedua sesi setelah masing-masing selesai.
- **Hasil:** Dua sesi tampil: rutin 16:00–17:30 (`sesi_key = reguler`) dan Sesi Pengganti 14:00–15:00 (`sesi_key` ID pengecualian). Keduanya punya presensi, tagihan, honor, dan pengingat sendiri; tidak saling menimpa.
- **Batasan:** Sesi pengganti harus selesai sebelum sesi rutin dimulai agar tidak beririsan; tidak ada penggabungan tagihan otomatis (tagihan tetap memilih presensi per sesi).

### Kasus 7 — Tutor/tarif/honor/lokasi pengganti

- **Situasi:** Tutor utama berhalangan; Bu Sari menggantikan dengan tarif dan honor berbeda, di rumah nenek.
- **Langkah:** Saat membuat **Pindah**, isi **Tutor pengganti** Bu Sari, tarif `100000`, honor `80000`, lokasi `Rumah nenek`.
- **Hasil:** Pengingat dikirim ke Bu Sari pada jam pengganti; form presensi dan snapshot memakai nilai pengganti; tagihan/honor mengikuti nilai tersebut. Field yang dikosongkan memakai nilai jadwal.
- **Batasan:** Tutor pengganti harus lulus validasi Aktif/kompetensi/ketersediaan/bentrok; override hanya berlaku untuk sesi pengganti itu, bukan mengubah jadwal.

### Kasus 8 — Pindah lagi atau batal dari kartu Sesi Pengganti

- **Situasi:** Sesi pengganti Rabu 7 Jan ternyata tidak bisa; murid minta Jumat 9 Jan, lalu akhirnya batal.
- **Langkah:** Buka kartu **Sesi Pengganti** → **Pindah lagi / Batal** → ubah tanggal/jam ke Jumat 9 Jan (atau ganti jenis menjadi **Batal**) → **Simpan**.
- **Hasil:** Perubahan tersimpan, riwayat perubahan lama tampil di **Detail Jadwal**, pengingat lama dibatalkan dan dijadwalkan ulang. Bila sudah ada presensi, perubahan ditolak lebih dulu; setelah presensi masuk tagihan/honor, pengecualian terkunci.
- **Batasan:** Tidak dapat membuat pengecualian berantai (pengganti dari pengganti); ubah pengecualian asal, satu sesi pengganti per pengecualian.

### Kasus 9 — Libur semua kelas seorang tutor lewat filter Tutor

- **Situasi:** Tutor Pak Budi cuti 3 hari; semua kelasnya libur, kelas tutor lain tetap jalan.
- **Langkah:** Halaman **Jadwal** → **Libur Rentang Tanggal** → pilih rentang 3 hari → **Pilih Sebagian** → **Filter Tutor** pilih Pak Budi → **Pilih semua jadwal tutor ini** → periksa pratinjau → **Simpan**.
- **Hasil:** Hanya jadwal Pak Budi pada rentang itu yang dibuatkan **Libur**; pratinjau menunjukkan jumlah dibuat dan dilewati (tanggal sudah ber-presensi/ber-pengecualian); pengingat terkait dibatalkan; jadwal tutor lain tidak berubah. Baris hasil batch tetap bisa diedit/dihapus satu per satu.
- **Batasan:** Libur rentang selalu berjenis **Libur**, bukan Pindah; batas 90 hari per simpan; tanggal yang sudah ber-presensi dilewati.

Kasus #10 rencana GAP-05 (aksi cepat pengecualian dari Dashboard) tidak dicakup.

### Kasus 10 — Mencatat murid izin/sakit/alpa

- **Situasi:** Andi tidak hadir karena demam, tetapi jadwal tetap berjalan dan tutor sudah datang.
- **Langkah:** Buka **Catat Kehadiran** dari Dashboard/Detail Jadwal → pilih **Sakit** → isi catatan `demam` → **Simpan Ketidakhadiran**.
- **Hasil:** Status **Sakit** tersimpan; Dashboard/daftar Jadwal menampilkan status dan tombol **Sudah dicatat**; badge **Terlewat** hilang; sesi tidak masuk **Buat Tagihan** dan tidak dihitung honor. Untuk mengganti menjadi Hadir, hapus status di riwayat lalu isi Presensi.
- **Batasan:** Satu kemunculan hanya satu status; ketidakhadiran hanya dapat diisi setelah sesi berakhir; tanggal yang dikecualikan tidak bisa diberi status kehadiran.

### Kasus 11 — Melihat ringkasan kehadiran murid

- **Situasi:** Bu Rina ingin tahu berapa kali Andi hadir, izin, sakit, dan alpa.
- **Langkah:** Buka daftar **Murid** → pilih Andi → lihat **Ringkasan Kehadiran** dan **Riwayat Kehadiran**.
- **Hasil:** Jumlah **Hadir/Izin/Sakit/Alpa** dihitung dari seluruh riwayat; item riwayat dapat dibuka untuk mengubah atau menghapus ketidakhadiran. Presensi yang sudah masuk tagihan/honor tetap terkunci.

### Kasus 12 — Murid cuti sementara lalu kembali

- **Situasi:** Dina cuti dua minggu karena ujian sekolah; dua jadwalnya harus berhenti sementara, satu jadwal lain memang sudah Nonaktif.
- **Langkah:** Detail Murid **Aktif** → **Cuti Sementara** → pilih tanggal kembali H+14 → **Mulai Cuti**. Saat tanggal kembali tiba, buka Dashboard → kartu **Cuti Berakhir** → **Aktifkan Kembali** → konfirmasi.
- **Hasil:** Status Dina **Cuti**; dua jadwal Aktif menjadi Nonaktif berpenanda cuti; jadwal Nonaktif manual tetap Nonaktif; pengingat jadwal dibatalkan. Setelah **Aktifkan Kembali**, hanya dua jadwal berpenanda cuti yang aktif kembali; riwayat dan transaksi lampau tidak berubah.
- **Batasan:** Tanggal kembali harus setelah hari ini saat mulai cuti; selama cuti jadwal baru tidak dapat dibuat dan jadwal tidak dapat diaktifkan; notifikasi **Cuti berakhir** muncul pada pukul 08.00 bila izin notifikasi aktif.

---

## 8. Mitigasi Risiko dan Wayout Operasional

Tabel dan panduan berikut merangkum **risiko operasional, contoh kasus nyata, mitigasi di aplikasi, serta langkah wayout** saat alur normal gagal.

### 8.1 Matriks Risiko, Mitigasi, dan Wayout

| ID | Risiko | Contoh kasus nyata | Dampak | Mitigasi di produk | Wayout operasional |
| --- | --- | --- | --- | --- | --- |
| R-01 | Tutor berhalangan/tidak tersedia | Tutor sakit mendadak H-1, padahal jadwal Selasa 16.00 sudah dibuat dan wali murid sudah diberi tahu. | Jadwal kosong, layanan terganggu | Cek ketersediaan saat memilih tutor; tutor tidak cocok disabled; jadwal boleh tanpa tutor; tabel Jadwal yang Cocok; ganti tutor | Pilih tutor lain, ubah pola hari/jam jadwal, nonaktifkan jadwal bila perlu, atau koordinasi manual dengan tutor |
| R-02 | Tutor lupa jadwal atau pengingat gagal | Tutor tidak datang karena tidak melihat jadwal; pengingat 30 menit tidak muncul akibat notifikasi diblokir. | Sesi terlambat, presensi tidak tercatat | Dua pengingat WorkManager; aksi notifikasi **Chat tutor** dan **Salin pesan**; tombol **Kirim pengingat WA** di Dashboard | Buka Dashboard, tekan **Kirim pengingat WA**, atau salin pesan lalu kirim manual; cek izin notifikasi/battery optimization |
| R-03 | Sesi tidak terselenggara | Murid demam dan sesi dibatalkan; presensi sengaja tidak diisi agar tidak masuk tagihan/honor. | Tagihan/honor tidak jelas | Presensi hanya untuk sesi terselenggara dan setelah kemunculan berakhir; tanpa presensi tidak ditagih dan tidak dihitung honor; tidak ada status batal; kemunculan berikutnya tetap mengikuti pola | Jangan isi presensi; nonaktifkan jadwal atau ubah pola jadwal (hari/jam) untuk jadwal berikutnya; tidak ada jadwal pengganti ad-hoc |
| R-04 | Jadwal murid/tutor bentrok | Pengelola membuat jadwal murid A dan murid B pada jam yang sama untuk tutor yang sama. | Layanan gagal, tutor/murid tidak datang | Deteksi konflik otomatis; simpan ditolak; konflik tidak dapat di-override; pada batch multi-hari satu bentrok membatalkan seluruh batch dan pesan menyebut hari | Ubah waktu/tutor atau nonaktifkan salah satu jadwal |
| R-05 | Ketersediaan tutor tidak cocok | Tutor hanya tersedia Senin 08.00-12.00, lalu pengelola mengubah jadwal menjadi Selasa 08.00-09.00. | Jadwal tidak dapat dipenuhi | Validasi hari dan jam; tutor disabled **Tidak tersedia pada waktu ini** (multi-hari: **Tidak tersedia pada <hari>**); edit mismatch diblokir dengan pesan exact; tidak dapat override; batch multi-hari all-or-nothing | Ubah hari/jam jadwal atau pilih tutor lain; perbarui ketersediaan tutor bila jadwal rutin memang berubah |
| R-06 | Pembayaran murid terlambat | Wali murid baru membayar Rp200.000 dari tagihan Rp450.000; sisa Rp250.000 ditagih bertahap. | Arus kas terganggu | Daftar tagihan belum lunas; cicilan; **Kirim tagihan WA**; **Kirim konfirmasi pembayaran WA** | Catat cicilan, kirim tagihan ulang lewat WA, follow-up manual; jangan hapus pembayaran |
| R-07 | Salah input pembayaran | Pengelola mengetik nominal Rp50.000 padahal transfer Rp500.000, dan konfirmasi WA sudah terkirim ke wali. | Saldo/status salah, sengketa | Pembayaran tidak dapat dihapus; koreksi lewat nominal negatif di **Catat Pembayaran**; status dihitung ulang dari seluruh record; audit trail | Catat pembayaran koreksi, verifikasi sisa/status, kirim konfirmasi baru; jangan menghapus record asli |
| R-08 | Sengketa atau salah honor | Tutor mengklaim 4 sesi, padahal hanya 3 sesi berpresensi pada periode yang dibayarkan. | Kepercayaan tutor turun | Rincian sesi, pembayaran per sesi, rekening tampil, konfirmasi honor WA, pembayaran tidak dapat dihapus + **pembayaran koreksi honor** | Verifikasi sebelum simpan; jika sudah terlanjur, tunjukkan riwayat + bukti WA; catat **pembayaran koreksi honor** untuk salah input nominal; jangan hapus record; eskalasi bila sengketa sesi |
| R-09 | Data hilang/perangkat rusak | HP pengelola hilang/rusak dan backup terakhir sudah lebih dari dua minggu. | Operasional lumpuh | Export CSV lengkap, metadata/checksum, pengingat backup, restore tervalidasi, migrasi dengan backup-restore otomatis | Restore backup terakhir ke perangkat baru; jika belum ada backup, input ulang dari catatan manual/WhatsApp |
| R-10 | Backup/restore gagal atau korup | File backup CSV terpotong saat dipindah ke laptop, lalu import gagal di tengah proses. | Data tidak dapat dipulihkan | Pratinjau, validasi skema/relasi, rollback transaksi, backup otomatis sebelum restore | Gunakan backup sebelumnya; cek versi/file; jangan restore paksa; perbaiki CSV secara manual lalu import ulang |
| R-11 | Layanan Bantuan gagal/timeout | kilo.ai timeout saat pengelola mengirim pertanyaan ke Asisten Lespri. | Asisten Lespri tidak menjawab | kilo.ai adalah satu-satunya penyedia; fallback Pusat Bantuan lokal lewat **Buka FAQ**; tanpa API key; tidak ada data selain pertanyaan + FAQ publik + ringkasan whitelist yang dikirim | Coba lagi saat jaringan stabil; gunakan **Buka FAQ** |
| R-13 | Nomor WhatsApp tidak valid | Nomor wali ditulis "0812 abc" atau kosong, sehingga tombol konfirmasi pembayaran tidak bisa dibuka. | Pesan tidak terkirim | Normalisasi nomor; tombol WA disabled dengan alasan; placeholder nomor | Perbaiki nomor di data murid/tutor; salin pesan manual; kirim melalui WhatsApp dari perangkat lain |
| R-14 | WhatsApp tidak terpasang/offline | Ponsel pengelola tidak memasang WhatsApp, sehingga tautan wa.me gagal dibuka. | Komunikasi gagal | Tidak auto-send; aksi **Salin pesan**; error jelas | Salin pesan lalu kirim manual via SMS/telepon/perangkat lain; cek koneksi |
| R-15 | Izin notifikasi ditolak/Doze/force-stop | Izin notifikasi ditolak saat instalasi, sehingga pengingat 30 menit tidak pernah muncul. | Pengingat tidak muncul | Penjelasan izin; Dashboard tetap punya **Kirim pengingat WA**; WorkManager dijadwalkan ulang | Aktifkan izin notifikasi, matikan battery optimization, buka aplikasi, gunakan pengingat manual Dashboard |
| R-16 | Storage penuh | Sisa penyimpanan 90 MB saat Reset Data, sehingga backup otomatis gagal dibuat. | Export/import/reset gagal | Pemeriksaan ruang sebelum operasi; tampilkan error jelas dan batalkan operasi; database tidak berubah; tidak ada file parsial; tidak ada solusi otomatis lain | Kosongkan ruang lalu coba lagi |
| R-17 | Zona waktu/tanggal berubah | Perangkat dibawa ke WITA; jadwal 08.00 WIB terlihat bergeser saat dibuka di zona waktu baru. | Tanggal/tagihan/pengingat bergeser | Simpan ISO 8601; tampilan lokal; pengingat dijadwalkan ulang saat jadwal diubah | Periksa tanggal setelah perubahan zona; ubah jadwal/pengingat bila perlu; samakan timezone perangkat |
| R-18 | Duplikasi tagihan/honor | Tombol terbitkan tagihan tertekan dua kali cepat, sehingga dua tagihan dibuat dari record Presensi yang sama. | Piutang/honor ganda | Constraint unik satu Presensi satu tagihan dan satu Presensi satu honor (`presensi_id`); keunikan `(jadwal_id, tanggal)`; transaksi; idempotensi | Audit daftar; jangan hapus transaksi; untuk pembayaran gunakan koreksi; eskalasi honor |
| R-19 | Duplikasi data saat import | File backup CSV berisi dua baris "Budi" dengan nomor telepon sama; import menggandakan murid. | Database ganda | Validasi ID, deteksi duplikat, pratinjau, mode Gabung | Pilih skip/update; bersihkan CSV; import ulang; restore backup bila perlu |
| R-20 | Soft-deleted muncul kembali | Murid lama yang sudah dihapus muncul lagi di daftar setelah restore backup. | Data arsip tercampur data aktif | Query hanya record aktif; export menyertakan `deleted_at`; import mempertahankan `deleted_at` | Import ulang dengan `deleted_at`; verifikasi export; jangan pakai arsip untuk transaksi baru |
| R-21 | Formula injection/file berbahaya | Sel CSV dari ekspor sistem lain berisi "=HYPERLINK(...)" lalu ikut diimpor. | Eksekusi perintah di spreadsheet | Sanitasi sel CSV; validasi file | Tolak file mencurigakan; buka file hanya di lingkungan aman; gunakan CSV bersih |
| R-22 | Privasi data bocor | File backup berisi nomor HP dan tagihan dibagikan ke grup WhatsApp tanpa perlindungan; atau pertanyaan data memuat data pribadi. | Data murid/tutor/keuangan terekspos | Data lokal; Bantuan hanya mengirim pertanyaan + FAQ publik + ringkasan kondisi data relevan untuk topik whitelist; nomor HP/alamat/rekening/nama wali/email/catatan/lokasi/database penuh tidak pernah dikirim; alias untuk nama tanpa penyebutan; konfirmasi data pribadi; WA manual; tanpa auto-send; tanpa kredensial admin | Batalkan permintaan Bantuan; gunakan CSV lokal/manual; simpan backup di lokasi aman; jangan bagikan file tanpa perlindungan |
| R-23 | Reset data tidak sengaja | Pengelola menekan Reset Data karena mengira tombol itu hanya menghapus filter daftar. | Data hilang permanen | Backup otomatis, konfirmasi ganda, ketik `RESET`, peringatan tidak dapat dibatalkan | Batalkan; jika sudah terjadi, restore backup otomatis/terakhir; tanpa backup data tidak dapat dipulihkan |
| R-24 | Aplikasi crash saat transaksi | Aplikasi tertutup saat menyimpan tagihan 40 sesi, sehingga proses berhenti di tengah. | Data setengah masuk | Semua operasi transaksi dalam database transaction; rollback | Buka ulang aplikasi, verifikasi data, ulangi aksi; restore backup jika database rusak |
| R-25 | Volume data besar | Bimbel memiliki 2.000 jadwal mingguan dan ribuan Presensi setahun; daftar dan filter terasa lambat di perangkat low-end. | Aplikasi lambat | Indeks, transaksi, filter hari/rentang tanggal sesi, pemrosesan bertahap untuk import/export | Gunakan filter hari/status/tanggal sesi, export CSV, reset setelah backup untuk memulai periode baru |
| R-26 | Double submit satu perangkat | Pengelola menekan tombol simpan pembayaran dua kali cepat pada ponsel yang sama; pembayaran simultan dari dua perangkat tidak berlaku karena aplikasi satu perangkat. | Tagihan/pembayaran/honor ganda | Unique constraint, transaksi, tombol dinonaktifkan saat proses | Refresh daftar, verifikasi record, ulangi hanya jika belum tercatat; eskalasi bila ganda |
| R-27 | Salah tarif/honor | Tarif murid diisi Rp200.000 padahal seharusnya Rp250.000; tagihan sudah terbit dan dikirim. | Margin dan tagihan salah | Input tarif/honor saat buat jadwal; Presensi menyimpan snapshot tarif/honor; validasi nominal | Edit jadwal untuk kemunculan berikutnya; transaksi lama tidak berubah karena snapshot Presensi; koreksi pembayaran untuk murid; koreksi pembayaran honor untuk sisi honor |
| R-28 | Nama murid/tutor duplikat | Ada dua murid bernama "Budi" di jenjang berbeda; pengelola salah pilih saat membuat tagihan. | Salah pilih data | Pencarian nama/telepon; detail menampilkan jenjang/kelas/domisili | Verifikasi telepon/kelas/domisili pada detail sebelum transaksi; tambahkan pembeda di catatan |
| R-29 | Status/cascade tidak konsisten | Murid dinonaktifkan, tetapi jadwalnya masih tampil sebagai aktif di agenda; tutor dinonaktifkan tetapi jadwalnya masih menunjuk tutor tersebut. | Jadwal aktif untuk murid nonaktif atau tutor nonaktif | Status hanya Aktif/Nonaktif; nonaktif murid cascade ke jadwal dan murid tidak dapat dibuatkan jadwal baru; nonaktif tutor melepas semua jadwal (`tutor_id` kosong); aktivasi jadwal butuh murid aktif | Nonaktifkan/aktifkan jadwal manual; cek daftar jadwal murid; assign tutor pengganti |
| R-30 | Kehilangan relasi saat hapus | Tutor dihapus padahal memiliki riwayat honor; riwayat pembayaran harus tetap dapat diaudit. | Riwayat/keuangan rusak | Hard delete hanya tanpa relasi; soft delete dengan relasi; mapel dirujuk diblokir; export menyertakan arsip | Restore backup/import; jangan edit database langsung; gunakan arsip untuk audit |
| R-31 | Kelebihan/kekurangan bayar tidak sengaja | Pengelola mengetik nominal lebih besar dari sisa tagihan atau total honor, lalu menyetujui peringatan; kelebihan tidak dapat dikembalikan lewat aplikasi dan koreksi hanya untuk salah input. | Selisih kas dan sengketa | Form prefill jumlah seharusnya; konfirmasi peringatan eksplisit sebelum simpan; selisih bayar ditampilkan di akhir riwayat detail Murid/Tutor | Selesaikan selisih manual di luar aplikasi dengan bukti tertulis; jangan menghapus record; gunakan pembayaran koreksi tagihan/honor hanya untuk salah input |
| R-32 | Salah input Presensi | Pengelola memilih kemunculan/tanggal yang salah atau mengisi jam aktual keliru; Presensi terlanjur menjadi dasar tagihan/honor. | Data presensi, tagihan, atau honor salah | Presensi dapat diubah (jam aktual/Catatan) atau dihapus hanya sebelum dirujuk `DetailTagihan`/`DetailPembayaranHonor`; setelah dirujuk terkunci; hapus bukan pembatalan sesi; koreksi uang lewat pembayaran koreksi tagihan/honor | Sebelum dirujuk: ubah atau hapus lalu isi ulang dari kemunculan yang benar; setelah dirujuk: koreksi sisi tagihan lewat pembayaran koreksi, koreksi sisi honor lewat pembayaran koreksi honor, jangan hapus transaksi |
| R-33 | Jawaban Bantuan salah/kedaluwarsa | FAQ berubah, cache lama dipakai; layanan menjawab fitur yang tidak ada; data berubah setelah snapshot; konteks data gagal/timeout; nama ambigu; atau pertanyaan aksi. | Pengelola salah langkah/angka | Sumber kanonik tunggal; cache 24 jam + refresh; aset FAQ bawaan per rilis; instruksi FAQ + data context dihitung di perangkat; footer sesuai sumber; validasi output dan penolakan klaim aksi; fallback FAQ-only; UI tanpa URL/AI; read-only; setiap perubahan aplikasi memperbarui FAQ.md | Buka **Buka FAQ** di chat **Asisten Lespri** dan cocokkan dengan menu aplikasi; untuk angka kondisi data, buka menu terkait dan verifikasi periode/filter; jangan melakukan transaksi berdasarkan jawaban Asisten Lespri; laporkan pertanyaan+jawaban tanpa data pribadi |
| R-34 | Migrasi database gagal saat update | Versi baru mengubah skema; migrasi berhenti di tengah atau kolom hilang. | Data hilang setelah update | Backup database otomatis sebelum migrasi; migrasi transaksional sekali jalan; restore otomatis bila gagal; versi skema dicatat; data/relasi diverifikasi | Update ulang setelah ruang cukup; jika tetap gagal, data kembali ke versi lama; restore backup CSV bila diperlukan |

### 8.2 Wayout Playbook Operasional

- **Pembayaran tagihan salah input:** Jangan hapus pembayaran (demi audit trail, kesesuaian konfirmasi WA, dan status turunan). Buka detail tagihan → **Catat Pembayaran** → isi **nominal negatif** (atau nominal penyesuaian) + catatan alasan → simpan agar sisa & status dihitung ulang.
- **Honor tutor sudah dibayar tetapi salah:** Jangan hapus record pembayaran honor. Buka riwayat honor tutor → **Catat pembayaran koreksi honor** (record `PembayaranHonorKoreksi` baru, positif/negatif) + catatan alasan. `DetailPembayaranHonor` dan status sesi tetap; kirim **Kirim konfirmasi honor WA** dengan total terbaru.
- **Tutor tidak tersedia saat mengubah jadwal:** Ubah hari/jam agar masuk slot ketersediaan, pilih tutor lain, perbarui data **Ketersediaan** tutor, atau kosongkan tutor / nonaktifkan jadwal sementara. Ketersediaan tidak dapat di-override.
- **Jadwal bentrok:** Ubah waktu jadwal, pilih tutor lain, ubah pola hari/jam, atau nonaktifkan salah satu jadwal. Konflik tidak dapat di-override.
- **Sesi tidak terselenggara:** Jangan mengisi presensi. Biarkan jadwal aktif untuk minggu berikutnya (atau nonaktifkan sementara / ubah pola jadwal).
- **Pengingat tidak muncul:** Cek izin notifikasi & battery optimization, pastikan tidak di-force-stop, atau gunakan tombol **Kirim pengingat WA** di **Jadwal Hari Ini** pada Dashboard.
- **Nomor WA invalid / WhatsApp tidak terpasang:** Perbaiki nomor di data murid/tutor (`0812...`, `+62...`, `62...`), atau gunakan **Salin pesan** lalu kirim manual lewat SMS/telepon/perangkat lain.
- **Backup/restore gagal atau duplikasi import:** Jangan menimpa backup baik terakhir; cek ruang penyimpanan; periksa pratinjau duplikat dan pilih mode **Gabung** atau bersihkan CSV sebelum import ulang.
- **Reset data tidak sengaja:** Restore backup otomatis yang dibuat sebelum reset atau backup manual terakhir; tanpa backup data tidak dapat dipulihkan.
- **Storage penuh:** Kosongkan ruang penyimpanan terlebih dahulu lalu ulangi aksi; operasi dibatalkan tanpa mengubah database dan tanpa file parsial.
- **Soft-deleted muncul kembali:** Pastikan file backup mempertahankan `deleted_at`; perbaiki CSV dan import ulang; jangan aktifkan arsip untuk transaksi baru.
- **Kelebihan bayar (tagihan atau honor):** Jika konfirmasi lebih bayar sudah disetujui, jangan hapus record; selesaikan kelebihan manual di luar aplikasi dengan bukti tertulis. Pembayaran koreksi hanya untuk salah input.
- **Salah input Presensi:** Sebelum dirujuk tagihan/honor: **Ubah** jam/catatan atau **Hapus Presensi** lalu isi ulang. Setelah dirujuk: Presensi terkunci; koreksi uang lewat pembayaran koreksi tagihan/honor.
- **Bantuan salah atau tidak tersedia:** Tekan **Buka FAQ** di chat **Asisten Lespri** untuk membaca Pusat Bantuan lokal; untuk data aktual, verifikasi langsung di menu terkait (mis. **Keuangan → Tagihan Murid**).
- **Update aplikasi atau migrasi gagal:** Aplikasi otomatis membuat backup sebelum migrasi dan me-restore bila migrasi gagal; pastikan ruang cukup sebelum update, atau restore backup CSV terakhir bila perlu.

---

## 9. Catatan

- Semua contoh disusun dari membaca kode; belum diuji langsung di perangkat.
- Beberapa tombol nonaktif sesuai kondisi data: misalnya **Isi Presensi** sebelum sesi selesai, **Kirim ... WA** bila nomor tidak valid, dan **Reset Sekarang** sebelum teks `RESET` benar.
- Perubahan perilaku atau label baru wajib memperbarui dokumen ini bersama FAQ dan CHANGELOG.
