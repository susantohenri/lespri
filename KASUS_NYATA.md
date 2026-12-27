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
| **Bayar Honor Tutor** (Aksi Cepat) | Tombol | Akhir pekan, Bu Rina membayar honor Pak Budi. Tekan **Bayar Honor Tutor**. | Keuangan → Honor Tutor dengan filter semua tutor belum dibayar. Hanya tampil bila ada honor terutang. |
| **Export Backup** (Aksi Cepat) | Tombol | Sebelum reset/ganti HP. Tekan **Export Backup**. | Layar Export-Import Data terbuka. Hanya tampil bila ada data. |
| **Isi Presensi** (Jadwal Hari Ini) | Tombol | Les Andi jam 15:00–16:00 sudah selesai. Tekan **Isi Presensi**. | Form presensi terbuka dengan snapshot sesi. Sebelum jam mulai, tombol **Belum dimulai**; selama sesi berjalan **Belum selesai** (keduanya nonaktif). |
| **Nonaktifkan** (Jadwal Hari Ini) | Tombol | Andi berhenti les mulai bulan depan. Tekan **Nonaktifkan**, lalu konfirmasi. | Dialog konfirmasi muncul; **Batal** tidak mengubah apa pun; setelah konfirmasi status jadwal jadi **Nonaktif**, jadwal hilang dari Jadwal Hari Ini, pengingat dibatalkan. |
| **Kirim pengingat WA** (Jadwal Hari Ini) | Tombol | Pengingat otomatis tidak muncul. Tekan **Kirim pengingat WA**. | WhatsApp tutor terbuka dengan pesan pengingat siap kirim. Nonaktif bila tutor kosong/nomor tidak valid. |
| **Kelola** (per baris Perlu Ditindaklanjuti) | Tombol | Angka "Presensi belum ditagih" 12. Tekan **Kelola**. | Keuangan → Buat Tagihan terbuka dengan filter awal dan semua sesi belum ditagih. |
| **Export backup** (Peringatan) | Tombol | Backup terakhir >7 hari. Tekan **Export backup**. | Layar Export-Import Data terbuka. |
| **Tambah Murid** / **Import CSV** (kondisi kosong) | Tombol | Baru instal aplikasi. Tekan **Tambah Murid** atau **Import CSV**. | Form murid baru atau layar import terbuka. |
| **⋮** | Menu overflow | Mau buka Mata Pelajaran/Jenjang/Kelas/Pesan WhatsApp/Export-Import Data/Pengaturan. | Pilih salah satu item menu. |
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
| **Tutup tujuan** | Tombol | Selesai menindaklanjuti murid tanpa jadwal. | Banner tujuan Dashboard ditutup. |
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
| **Assign** (di Jadwal Cocok diassign) | Tombol | Pak Budi cocok mengajar jadwal Selasa 10:00 tanpa tutor. Tekan **Assign**, konfirmasi. | Tutor ditetapkan ke jadwal tersebut. |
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
| **Hapus filter** / **Tutup tujuan** | Tombol | Bersihkan filter dari Dashboard. | Filter direset / banner tujuan ditutup. |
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
| **Hapus filter** / **Tutup tujuan** | Tombol | Kembalikan filter dari Dashboard. | Filter direset / banner ditutup. |

### Tagihan Murid

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| Chip **Status bayar** | Tombol chip | Lihat tagihan belum lunas saja. Pilih **Belum Lunas**. | Daftar menyaring status bayar. |
| **Murid** | Dropdown | Lihat tagihan satu murid. | Daftar menyaring murid. |
| **Cari nomor invoice/nama murid** | Input teks | Cari `INV-2026-0001` atau `andi`. | Daftar menyaring invoice atau nama. |
| Baris tagihan | Tombol baris | Buka tagihan Andi. | Detail Tagihan terbuka. |
| **+** | Floating button | Mau membuat tagihan baru. | Pindah ke tab **Buat Tagihan**. |
| **Hapus filter** / **Tutup tujuan** | Tombol | Reset filter dari Dashboard. | Filter direset / banner ditutup. |

### Detail Tagihan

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
| **Kembalikan default** | Tombol | Kembali ke template bawaan. Tekan **Kembalikan default**, lalu konfirmasi. | Dialog konfirmasi muncul; **Batal** mempertahankan isi editor; konfirmasi mengembalikan template ke bawaan. |

### ⋮ → Export-Import Data

| Kontrol | Jenis | Contoh nyata | Hasil |
|---|---|---|---|
| **Export Backup CSV** | Tombol | Backup akhir bulan. | Pilih lokasi file; file ZIP backup dibuat. |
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
| **Buka Privacy Policy** | Tombol | Lihat kebijakan privasi. | Browser membuka tautan privacy policy. |
| **Reset data** | Tombol | Mulai periode baru setelah backup. | Layar Reset Data terbuka. |
| **Buat file backup CSV** | Tombol | Siapkan backup sebelum reset. | File backup dibuat di memori, ukuran tampil. |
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
| Keuangan → Tagihan Murid | **Total sisa piutang** | Teks | Filter Belum Lunas aktif. | Total sisa dari hasil filter tampil di atas daftar. |
| Keuangan → Tagihan Murid | **Kirim WA** | Tombol | Pengingat tagihan untuk baris belum lunas. | WhatsApp murid terbuka dengan template tagihan; nonaktif bila nomor tidak valid. |
| Keuangan → Honor Tutor | **Pilih semua** | Tombol | Bayar 8 sesi satu tutor. | Semua sesi tutor aktif tercentang; tombol berubah **Kosongkan pilihan**. |
| Detail Tagihan | **Bagikan teks tagihan** | Tombol | Kirim ringkasan ke aplikasi lain. | Menu bagikan Android terbuka dengan teks tagihan. |
| Export-Import Data | **Export Backup (ZIP)** / **Gabungkan data (tambahkan/perbarui)** / **Ganti semua data dengan isi backup** | Tombol | Backup atau pulihkan data. | Label ramah pengguna; pratinjau memakai **Data terarsip**, bukan "soft-deleted". |
| Pengaturan | **Buka Privacy Policy** | Tombol | Buka kebijakan privasi. | Browser terbuka; URL mentah tidak ditampilkan. |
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

## 8. Catatan

- Semua contoh disusun dari membaca kode; belum diuji langsung di perangkat.
- Beberapa tombol nonaktif sesuai kondisi data: misalnya **Isi Presensi** sebelum sesi selesai, **Kirim ... WA** bila nomor tidak valid, dan **Reset Sekarang** sebelum teks `RESET` benar.
- Perubahan perilaku atau label baru wajib memperbarui dokumen ini bersama FAQ dan CHANGELOG.
