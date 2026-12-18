# lespri

**Lespri** adalah aplikasi Android **offline-first** untuk mengelola operasional **agen les privat / bimbel rumahan** dengan model bisnis *Managed Tutoring Agency*. Aplikasi membantu pengelola mempertemukan murid dengan tutor freelance, mengatur jadwal, mencatat presensi pertemuan, menagih orang tua, membayar honor tutor, serta memantau margin per pertemuan.

Seluruh data inti tersimpan **lokal di perangkat** dan aplikasi dapat berjalan tanpa internet. Data dapat dicadangkan dan dipindahkan melalui **export-import CSV**. Untuk onboarding bimbel yang sudah berjalan dengan spreadsheet, tersedia **import Excel berbantuan AI** (kilo.ai, fallback duck.ai) yang bersifat opsional dan membutuhkan internet. Aplikasi hanya digunakan oleh **Pengelola Les/Admin**; murid/orang tua dan tutor tidak memiliki akun di aplikasi ini.

Aplikasi dibuka langsung tanpa login atau akun admin. Pengelola yang memegang perangkat dapat menggunakan seluruh fitur.

> Istilah: **murid** = siswa, **tutor** = tentor.

---

## Daftar Isi

1. [Ringkasan Model Bisnis](#1-ringkasan-model-bisnis)
2. [Tujuan Aplikasi](#2-tujuan-aplikasi)
3. [Prinsip dan Batasan](#3-prinsip-dan-batasan)
4. [Aktor dan Peran](#4-aktor-dan-peran)
5. [Peta Modul](#5-peta-modul)
6. [Detail Modul](#6-detail-modul)
7. [Alur Operasional End-to-End](#7-alur-operasional-end-to-end)
8. [Aturan Bisnis dan Perhitungan](#8-aturan-bisnis-dan-perhitungan)
9. [Model Data](#9-model-data)
10. [Navigasi Aplikasi](#10-navigasi-aplikasi)
11. [Roadmap Pengembangan](#11-roadmap-pengembangan)
12. [Risiko Bisnis dan Mitigasi](#12-risiko-bisnis-dan-mitigasi)
13. [Teknologi dan Arsitektur](#13-teknologi-dan-arsitektur)
14. [Kriteria Keberhasilan](#14-kriteria-keberhasilan)
15. [Dokumen Terkait](#15-dokumen-terkait)

---

## 1. Ringkasan Model Bisnis

Lembaga berperan sebagai **operator layanan pendidikan**, bukan pemilik gedung atau guru tetap. Lembaga menjual layanan les privat kepada orang tua, lalu menugaskan tutor freelance untuk mengajar di rumah murid.

| Pihak | Peran | Interaksi dengan aplikasi |
|---|---|---|
| **Lembaga / Pengelola** | Menentukan tarif, mengelola murid dan tutor, jadwal, pembayaran, kualitas layanan | Satu-satunya pengguna aplikasi |
| **Orang tua / Murid** | Pelanggan yang membayar layanan les | Data dicatat di murid (alamat, telepon, catatan); tidak login |
| **Tutor freelance** | Pelaksana les sesuai jadwal | Data master, jadwal, honor; tidak login |

**Satu model pendapatan: margin per pertemuan.**

- Tarif yang dibayar murid dan honor yang diberikan tutor ditetapkan terpisah saat membuat jadwal; selisihnya menjadi margin lembaga.

**Implikasi utama untuk aplikasi:**

1. Aplikasi harus mengelola **dua arah transaksi**: piutang orang tua dan utang honor tutor.
2. **Sesi terlaksana** (jadwal memiliki presensi) adalah dasar pengakuan pendapatan, tagihan, dan kelayakan honor - bukan sekadar jadwal. Honor tutor dihitung dari honor yang sudah tercatat pada jadwal yang memiliki presensi, tidak bergantung pada pembayaran orang tua.
3. Margin per pertemuan harus terlihat jelas.
4. Data harus saling terhubung: murid - tutor - jadwal - presensi - tagihan - honor.
5. Keputusan operasional harus cepat karena pengelola sering bekerja sendiri.

---

## 2. Tujuan Aplikasi

- Menjadi **satu sumber kebenaran** untuk seluruh data operasional bimbel.
- Mengurangi administrasi manual di buku, spreadsheet, dan WhatsApp.
- Mencegah **sengketa honor** melalui pencatatan jadwal yang memiliki presensi dan pembayaran honor per sesi yang tidak dapat dibayar ganda.
- Memantau **piutang orang tua** dan **kewajiban honor tutor** secara akurat.
- Menampilkan **margin per pertemuan** secara jelas untuk setiap murid, tutor, dan mata pelajaran.
- Membantu **pencocokan tutor** berdasarkan kompetensi, domisili, dan ketersediaan.
- Menjaga **kontinuitas layanan**: tutor berhalangan, jadwal bentrok, dan tagihan menunggak.
- Menyediakan **cadangan data mandiri** melalui CSV yang tervalidasi.
- Mempermudah **onboarding** bimbel yang sudah berjalan dengan spreadsheet melalui import Excel berbantuan AI.

**Indikator keberhasilan produk:**

- Siklus operasional bulanan dapat diselesaikan tanpa spreadsheet tambahan.
- Semua jadwal memiliki status jelas dan dapat ditelusuri.
- Tidak ada honor yang dihitung ganda.
- Pengelola dapat mengetahui margin per pertemuan pada bulan berjalan.
- Backup dan restore CSV berhasil tanpa kehilangan relasi data.
- Import Excel dari spreadsheet lama berhasil dipetakan, dipratinjau, dan diimpor tanpa duplikat.

---

## 3. Prinsip dan Batasan

- **Offline-first** — seluruh fitur inti berjalan tanpa internet. Aplikasi tidak membutuhkan server atau sinkronisasi cloud. Import Excel berbantuan AI adalah fitur opsional yang membutuhkan internet; tanpa internet, import tetap dapat dilakukan lewat CSV atau input manual.
- **Admin-only** — hanya pengelola yang menggunakan aplikasi. Tutor dan orang tua tidak memiliki akun.
- **Single source of truth** — semua data operasional dan keuangan berasal dari database lokal yang sama.
- **Traceable money** — setiap tagihan, pembayaran, dan honor memiliki jejak waktu, nominal, dan relasi ke jadwal/tagihan.
- **Penetapan tarif** — tarif dan honor ditetapkan langsung saat membuat jadwal, tidak melalui mekanisme default atau snapshot terpisah.
- **CSV sebagai cadangan** — export-import CSV adalah mekanisme backup dan restore. Import Excel berbantuan AI adalah jalur onboarding dari spreadsheet, bukan pengganti backup.
- **Local privacy** — data sensitif tidak dikirim otomatis ke luar perangkat. Pada import Excel AI, hanya file yang dipilih yang dikirim setelah pengguna menyetujui; pada pesan WhatsApp (pengingat, tagihan, konfirmasi pembayaran, konfirmasi honor), pesan hanya dibuka melalui tautan `wa.me` saat pengelola menekannya. Fitur inti tetap berjalan tanpa internet.
- **Mobile-first** — antarmuka dioptimalkan untuk penggunaan cepat di ponsel Android.

---

## 4. Aktor dan Peran

| Aktor | Akses | Keterangan |
|---|---|---|
| **Pengelola Les/Admin** | Penuh | Mengelola seluruh data, transaksi, dan pengaturan |
| **Orang tua / Murid** | Tidak ada akun | Datanya dicatat di murid oleh pengelola; menerima tagihan dan laporan secara manual |
| **Tutor** | Tidak ada akun | Datanya dicatat oleh pengelola; menyampaikan laporan pertemuan secara manual kepada pengelola |

Karena aplikasi hanya untuk pengelola dan tidak menggunakan login, aksi tidak dikaitkan dengan akun admin tertentu.

---

## 5. Peta Modul

| Modul                            | Fungsi bisnis                                              | Prioritas |
| -------------------------------- | ---------------------------------------------------------- | --------- |
| Dashboard                        | Daftar kerja hari ini, tagihan/honor yang perlu ditindaklanjuti, peringatan dasar | MVP       |
| Murid                          | Database pelanggan, lokasi, status, riwayat                | MVP       |
| Tutor dan Kompetensi           | Database tutor, keahlian, ketersediaan                     | MVP       |
| Mata Pelajaran                 | Katalog layanan (nama)                                     | MVP       |
| Jadwal dan Ketersediaan          | Penjadwalan, deteksi konflik, reschedule                   | MVP       |
| Presensi dan Catatan Pertemuan | Presensi pascasesi, catatan pertemuan, dasar sesi terlaksana   | MVP       |
| Penagihan dan Pembayaran         | Tagihan dari sesi terlaksana untuk satu murid, piutang, cicilan | MVP       |
| Honor Tutor                      | Daftar sesi terlaksana belum dibayar, pembayaran honor per sesi | MVP       |
| Export-Import Data               | Backup/restore CSV, import Excel berbantuan AI untuk onboarding | MVP       |
| Pesan WhatsApp                   | Template pengingat, tagihan, konfirmasi pembayaran, konfirmasi honor | MVP       |
| Pengaturan                       | Versi aplikasi, privacy policy, reset data                 | MVP       |

Rincian menu **Keuangan** dan isinya tersedia di [KEUANGAN.md](KEUANGAN.md).

---

## 6. Detail Modul

### 6.1 Dashboard

**Tujuan:** Menunjukkan apa yang perlu dikerjakan pengelola hari ini dan masalah uang yang mendesak. Dashboard MVP adalah layar aksi, bukan layar analitik: hanya menampilkan data yang langsung memicu tindakan.

**Prioritas pain point yang ditangani:**

1. Jadwal yang sudah lewat tetapi belum ditutup (belum diisi presensi atau belum dinonaktifkan).
2. Piutang orang tua (tagihan belum lunas).
3. Honor tutor terutang.
4. Risiko kehilangan data jika backup lama.

**Isi Dashboard MVP (urutan dari atas):**

1. **Aksi cepat (paling atas):** buat jadwal, tambah murid, catat pembayaran, bayar honor tutor, export backup.
2. **Jadwal hari ini:** daftar jadwal hari ini (jam, murid, **nama tutor**, mapel, status) dengan aksi langsung untuk mengisi presensi setelah sesi berakhir, menonaktifkan jadwal, atau tombol **Kirim pengingat WA**. Nama tutor wajib tampil pada setiap baris (misalnya **Belum ada tutor** bila kosong). Tombol ini membuka WhatsApp tutor dengan pesan pengingat siap kirim bila notifikasi otomatis terlewat atau tertutup.
3. **Perlu ditindaklanjuti:** tiga angka ringkas yang masing-masing menaut ke daftar kerjanya:
   - Sesi terlaksana (jadwal memiliki presensi) yang belum ditagihkan → buat tagihan.
   - Tagihan belum lunas (total piutang) → catat pembayaran / kirim tagihan.
   - Honor tutor terutang (sesi terlaksana yang belum dibayar honor-nya) → bayar honor.
4. **Peringatan dasar:** setiap peringatan memiliki CTA yang dapat diklik:
   - Jadwal lewat lebih dari 3 hari yang masih **Aktif** dan belum memiliki presensi (belum diisi presensi atau belum dinonaktifkan) → CTA **Lihat jadwal** membuka daftar jadwal terfilter.
   - Backup terakhir lebih dari 7 hari → CTA **Export backup** membuka layar Export-Import Data.
5. **Kondisi kosong (deteksi otomatis):** teks **Belum ada data?** hanya tampil bila sistem mendeteksi database benar-benar kosong (belum ada data aktif yang tersimpan), bukan sekadar satu daftar kosong. Saat itu Dashboard menampilkan ajakan **Impor dari spreadsheet** yang membuka alur Import Excel (AI), di samping pilihan menambah data manual.

---

### 6.2 Murid

**Data murid:**

- Nama, jenjang (dipilih dari data master jenjang hasil seeder: SD, SMP, SMA), kelas.
- Alamat dan lokasi belajar.
- Telepon/WhatsApp dan catatan (kebutuhan belajar, preferensi jadwal/tutor, dll).
- Status: **Aktif, Nonaktif**.


Menonaktifkan murid otomatis menonaktifkan semua jadwal miliknya. Menonaktifkan jadwal tidak mengubah status murid.

Form **Tambah Murid** dan **Ubah Murid** tidak menampilkan input status. Murid baru otomatis berstatus **Aktif**; status hanya diubah lewat aksi eksplisit **Nonaktifkan** atau **Aktifkan** pada detail/daftar murid.

**Fitur:**

- Pencarian berdasarkan nama murid atau telepon.
- Filter berdasarkan status, jenjang, dan kelas.
- Tambah, ubah, lihat detail, dan hapus murid.
- Hapus murid: jika belum memiliki relasi, data di-hard delete permanen; jika sudah memiliki relasi/transaksi, data di-soft-delete (`deleted_at`) dan disimpan sebagai arsip.

**Halaman detail murid:**

- Biodata, alamat, dan telepon.
- Daftar jadwal per mata pelajaran beserta tutor, tarif, dan honor per pertemuan.
- Jadwal mendatang.
- Riwayat pertemuan dan catatan pertemuan.
- Tagihan dan riwayat pembayaran.
- Tombol cepat: **Buat Jadwal**, **Buat Tagihan**, dan **Atur Tutor** (menggantikan label lama **Atur Jadwal**).

---

### 6.3 Tutor dan Kompetensi

**Data tutor:**

- Nama, telepon, catatan, dan domisili.
- Kompetensi per mata pelajaran dan jenjang.
- Rekening bank untuk pembayaran honor.
- Status: **Aktif** atau **Nonaktif**.

Tanggal bergabung tidak diinput pengguna; memakai waktu pembuatan data (`created_at`).

**Ketersediaan:**

- Slot rutin mingguan (hari, jam mulai, jam selesai).

**Halaman detail tutor:**

- Biodata, kompetensi, ketersediaan, jadwal mendatang, dan riwayat honor.
- Aksi **Bayar honor** membuka halaman pembayaran honor dengan tutor ini sudah dipilih (prefilled), agar pengelola langsung dapat memfilter rentang tanggal dan memilih sesi yang akan dibayar.
- Tabel **Jadwal cocok diassign**: daftar jadwal mendatang berstatus **Aktif** yang belum memiliki tutor dan lolos kriteria kecocokan. Setiap baris memiliki tombol **Assign** untuk menetapkan tutor pada jadwal tersebut. Tabel ini menyatu di halaman detail tutor; tidak ada layar atau menu terpisah untuk Jadwal Cocok diAssign.
- Kriteria kecocokan, urutan prioritas, dan aksi Assign dijelaskan pada bagian 7.2.

**Fitur:**

- Pencarian dan filter berdasarkan mapel, jenjang, dan status. Tidak ada filter domisili pada daftar tutor.
- Pencocokan tutor: tampilkan tutor yang kompeten, domisili yang cocok, dan memiliki slot kosong.
- Detail tutor: jadwal mendatang, jadwal cocok diassign, dan riwayat honor.
- Pada pemilih mapel di form Kompetensi Tutor dan form buat/ubah Jadwal tersedia aksi **+ Tambah mata pelajaran** untuk membuat mapel baru tanpa keluar dari form. Detail alur ada di bagian 6.4.
- Hapus tutor yang sudah tidak aktif: tanpa relasi di-hard delete; dengan relasi di-soft-delete tanpa menghapus riwayat honor dan jadwal.

---

### 6.4 Mata Pelajaran

**Katalog mata pelajaran:**

- Nama mapel.

Mata pelajaran tidak menyimpan durasi. Formulir pembuatan jadwal meminta **jam mulai** dan **jam selesai** secara langsung; tidak ada durasi default.

**Fitur:**

- Tambah, ubah, lihat detail, dan hapus mata pelajaran. Mata pelajaran tidak memiliki field status maupun jenjang.
- Pencarian berdasarkan nama mata pelajaran.
- Mapel tanpa relasi di-hard delete permanen; mapel yang masih dirujuk jadwal atau kompetensi **tidak dapat dihapus**, baik hard maupun soft delete.

**Tambah mapel cepat dari form Kompetensi Tutor atau Jadwal:**

1. Pengguna memilih **+ Tambah mata pelajaran** pada pemilih Mata Pelajaran di form Kompetensi Tutor atau form buat/ubah Jadwal.
2. Aplikasi menampilkan form ringkas berisi **Nama** (wajib). Tidak ada pilihan jenjang maupun status.
3. Saat pengguna mengetik nama, sistem menampilkan mapel yang sudah ada dengan nama mirip. Jika nama sama persis (tidak peka huruf besar/kecil dan spasi di awal/akhir), mapel yang ada langsung dipilih dan tidak membuat duplikat; jika hanya mirip, pengguna dapat memilih mapel yang ada atau tetap membuat baru.
4. Setelah disimpan, pengguna kembali ke form asal dengan isian sebelumnya tetap utuh dan mapel baru sudah terpilih. Di form Kompetensi Tutor, pengguna tinggal memilih jenjang lalu menyimpan kompetensi; di form Jadwal, pengguna melanjutkan pengisian jadwal. Jika dibatalkan, isi form asal tetap seperti sebelumnya.

---

### 6.5 Jadwal dan Ketersediaan

**Data jadwal:**

- Tanggal, jam mulai, dan jam selesai.
- Jam selesai harus setelah jam mulai.
- Murid, mata pelajaran, dan tutor.
- Tarif yang dibayar murid per pertemuan dan honor yang diberikan tutor per pertemuan.
- Lokasi belajar berupa teks bebas; default alamat rumah murid.
- Status jadwal: **Aktif, Nonaktif**.
- Status jadwal mengikuti status murid saat murid dinonaktifkan; perubahan status jadwal tidak mengubah status murid.
- Catatan jadwal dan alasan perubahan.

**Pembuatan jadwal:**

- Satu jadwal untuk satu sesi; cukup tanggal, jam mulai, dan jam selesai (jam dan menit). Tidak ada jadwal berulang.
- Field **Tanggal \*** memakai **pemilihan hari**, bukan input tanggal mentah: pengelola memilih hari pada kontrol pemilihan yang menampilkan nama hari dan tanggal konkret (misalnya **Senin, 15 Juni 2026**). Nilai yang disimpan tetap tanggal ISO 8601 sehingga periode tagihan dan pengingat akurat; hari hasil pilihan dipakai untuk mencocokkan ketersediaan tutor.
- Field **Lokasi Belajar** berupa **teks bebas** (bukan pilihan preset) dengan default **alamat rumah murid**; pengelola dapat mengubahnya bila lokasi berbeda.
- Pilih tutor untuk jadwal tertentu (opsional, boleh dikosongkan dan diisi nanti).
- Saat memilih tutor, semua tutor aktif tetap tampil. Tutor yang tidak memiliki slot ketersediaan yang mencakup hari/tanggal, jam mulai, dan jam selesai jadwal ditampilkan **disabled** dengan keterangan **Tidak tersedia pada waktu ini**, sehingga tetap terlihat tetapi tidak dapat dipilih.
- Status ketersediaan pada pilihan tutor dihitung ulang setiap tanggal, jam mulai, atau jam selesai jadwal berubah.
- Pengelola memasukkan tarif yang dibayar murid dan honor yang diberikan tutor per pertemuan langsung pada formulir pembuatan jadwal.

**Deteksi konflik dan ketersediaan:**

- Tutor tidak boleh memiliki dua jadwal yang tumpang tindih.
- Murid tidak boleh memiliki dua jadwal yang tumpang tindih.
- Ketersediaan tutor adalah syarat wajib jika tutor dipilih: harus ada `KetersediaanTutor` pada hari yang sama dengan tanggal jadwal dan `KetersediaanTutor.jam_mulai ≤ Jadwal.jam_mulai` serta `KetersediaanTutor.jam_selesai ≥ Jadwal.jam_selesai`.
- Jika perubahan tanggal, jam mulai, atau jam selesai membuat tutor terpilih tidak lagi tersedia, jadwal tidak dapat disimpan; muncul pesan **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.**
- Konflik bentrok jadwal dapat di-override dengan alasan yang tercatat untuk kondisi darurat. Ketidakcocokan ketersediaan tutor tidak dapat di-override.

**Tampilan:**

- Agenda harian, tampilan mingguan, dan daftar jadwal.
- Filter berdasarkan tanggal, tutor, murid, mapel, dan status.
- Aksi cepat: isi presensi (hanya setelah sesi berakhir), ubah jadwal, nonaktifkan/aktifkan jadwal, ganti tutor.

**Pengingat WhatsApp:**

- Setiap jadwal **Aktif** yang memiliki tutor dan nomor WhatsApp valid memiliki dua pengingat lokal:
  - **30 menit sebelum jam mulai** — pesan: `halo kak {nama_tutor}, jangan lupa hari ini jam {jam:menit} ada jadwal mengajar {nama_murid} di {lokasi}`.
  - **Saat jam selesai** — pesan: `halo kak {nama_tutor}, setelah selesai sesi, jangan lupa absen sesuai format`.
- Notifikasi menampilkan pesan yang sudah dirender dan aksi **Chat tutor** ke `https://wa.me/{nomor}?text={pesan}` dengan pesan yang di-URL-encode. Tersedia juga aksi **Salin pesan** jika WhatsApp atau internet tidak tersedia.
- Nomor WhatsApp diambil dari field telepon tutor, hanya digit, dan dinormalisasi ke format internasional tanpa `+` dan tanpa angka 0 di depan (misalnya `0812-3456-7890` menjadi `6281234567890`). Jika tutor belum diisi atau nomor tidak valid, pengingat tidak dijadwalkan, tautan dinonaktifkan, dan detail jadwal menampilkan peringatan.
- Template pesan diisi seeder dan dapat diubah di menu **Pesan WhatsApp** (item overflow tersendiri, bukan submenu Pengaturan). Placeholder yang didukung: `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, dan `{jam:menit}` yang diisi jam mulai jadwal dalam format 24 jam `HH:mm` (misalnya `15:30`). `{lokasi}` memakai teks Lokasi Belajar jadwal (default alamat murid bila tidak diubah). Halaman edit menampilkan daftar placeholder tersebut beserta artinya.
- Pengingat dijadwalkan ulang saat jadwal diubah, tutor diganti, jadwal dinonaktifkan, atau dihapus.
- Jika jadwal dibuat setelah batas 30 menit sebelum jam mulai, pengingat pertama dilewati dan pengingat akhir sesi tetap dijadwalkan. Jadwal yang waktunya sudah lewat tidak mendapat pengingat.
- Aplikasi tidak mengirim pesan WhatsApp otomatis. Pengelola menekan aksi **Chat tutor**, lalu mengirim pesan dari WhatsApp.
- Setiap jadwal hari ini di Dashboard memiliki tombol **Kirim pengingat WA** untuk mengirim ulang pengingat secara manual: tombol membuka `wa.me` tutor dengan template pengingat 30 menit yang sudah dirender beserta jam mulai jadwal. Karena pesan menyebut jam mulai, tombol aman dipakai kapan pun pada hari jadwal.
- Tombol **Kirim pengingat WA** aktif hanya untuk jadwal **Aktif** dengan tutor dan nomor WhatsApp valid; jika tidak, tombol disabled dengan alasan. Tombol ini tidak mengubah jadwal pengingat otomatis dan pesan tetap dikirim oleh pengelola dari WhatsApp.
- Pengingat dijadwalkan lewat WorkManager sehingga dapat muncul saat aplikasi tidak sedang dibuka, selama izin notifikasi Android aktif dan aplikasi tidak di-force-stop. Tanpa izin, notifikasi tidak muncul; Android dapat menunda pengingat sedikit karena penghemat daya.

---

### 6.6 Presensi dan Catatan Pertemuan

Karena tutor tidak memiliki akun, pengelola mengisi presensi dan Catatan pertemuan **setelah sesi berakhir** berdasarkan laporan tutor (WhatsApp, buku, atau form manual).

**Aturan waktu input:**

- Presensi hanya dapat diisi setelah sesi berakhir, yaitu setelah waktu selesai jadwal terlewati. Sebelum itu, aksi isi presensi belum tersedia.
- Presensi hanya diisi untuk sesi yang terselenggara. Jika sesi tidak terselenggara, presensi tidak diisi; pengelola dapat menonaktifkan jadwal agar tidak muncul di agenda aktif.

**Data presensi:**

- Jam mulai dan jam selesai aktual.
- Catatan (opsional), misalnya materi/topik yang diajarkan, pekerjaan rumah atau tugas, dan catatan evaluasi belajar.

**Efek presensi:**

- Menyimpan presensi menandai sesi sebagai **terlaksana**; status jadwal tidak berubah dan tetap **Aktif/Nonaktif**.
- Jadwal yang memiliki presensi menjadi layak ditagihkan (*billable*) dan masuk ke dasar perhitungan honor tutor.

**Penanganan sesi tidak terselenggara:**

- Sesi yang tidak terselenggara tidak memiliki presensi; tidak ada status batal atau tidak hadir. Pengelola dapat menonaktifkan jadwal.
- Secara default, sesi tanpa presensi tidak menghasilkan honor dan tidak masuk tagihan.
- Tutor pengganti dicatat pada jadwal tersebut; honor mengikuti tutor yang benar-benar mengajar.

---

### 6.7 Pembuatan Tagihan

**Tujuan:** Menagih orang tua dari sesi yang sudah terlaksana, tanpa paket prabayar dan tanpa tagihan manual.

**Cara kerja:**

1. Pengelola membuka **Keuangan → Buat Tagihan**.
2. Pengelola memilih murid. Satu tagihan hanya berisi sesi milik satu murid.
3. Pengelola dapat mengatur filter **Sejak** dan **Sampai**; filter opsional dan tidak disimpan.
4. Sistem menampilkan jadwal murid yang memiliki presensi dan belum masuk tagihan.
5. Pengelola memilih satu atau beberapa jadwal, lalu menerbitkan tagihan.
6. Subtotal dihitung dari `Σ tarif_murid`; total tagihan sama dengan subtotal.
7. Periode tagihan diisi otomatis dari tanggal absen pertama dan terakhir pada jadwal terpilih.
8. Nomor invoice dan `created_at` dibuat otomatis; status awal **Belum Bayar**.

**Aturan:**

- Hanya sesi terlaksana (jadwal yang memiliki presensi) yang dapat ditagihkan.
- Satu jadwal hanya boleh masuk ke satu tagihan.
- Satu tagihan hanya untuk satu murid.
- Tidak ada jenis tagihan, jatuh tempo, diskon, penyesuaian, atau tagihan manual.
- Tagihan memuat rincian per pertemuan: tanggal, mapel, tutor, tarif, dan subtotal.
- Tagihan tidak memiliki field status; status bayar diturunkan dari record pembayaran.
- Perubahan tarif hanya berlaku untuk jadwal baru; jadwal dan tagihan yang sudah ada tidak berubah.

---

### 6.8 Tagihan Murid

**Data tagihan:**

- Nomor invoice dan murid.
- Periode tagihan: tanggal absen pertama dan terakhir, dihitung otomatis dari jadwal yang ditagihkan.
- Subtotal dan total; total sama dengan subtotal karena tidak ada diskon atau penyesuaian.
- Waktu pembuatan (`created_at`) sebagai tanggal tagihan; tidak ada input tanggal terbit.
- Status bayar tidak disimpan sebagai field; diturunkan dari record `PembayaranTagihan`: **Belum Bayar** (belum ada pembayaran), **Sebagian** (total pembayaran < total tagihan), **Lunas** (total pembayaran ≥ total tagihan).
- Catatan.

**Detail tagihan:**

- Rincian per pertemuan: tanggal, mapel, tutor, tarif, dan subtotal.
- Satu jadwal hanya boleh masuk ke satu tagihan.
- Tidak ada baris manual atau alokasi diskon.

**Pembayaran:**

- Field: tagihan, nominal, tanggal, dan catatan.
- Mendukung pembayaran cicilan.
- Status tampilan **Sebagian** diturunkan dari record pembayaran bila total pembayaran belum menutup total tagihan.
- Tidak ada metode pembayaran atau nomor referensi.
- **Pembayaran yang sudah tercatat tidak dapat dihapus.** Alasannya:
  - Menjaga **jejak audit** penerimaan uang: setiap rupiah yang tercatat harus memiliki riwayat yang tidak hilang diam-diam.
  - **Akuntabilitas:** konfirmasi pembayaran bisa sudah dikirim ke murid/wali, sehingga menghapus record membuat riwayat dan pesan tidak cocok.
  - Status dan sisa tagihan dihitung dari seluruh record pembayaran; menghapus record akan menulis ulang sejarah piutang.
  - Mencegah penghapusan bukti untuk menyembunyikan selisih kas.
- **Wayout salah input:** pengelola mencatat **pembayaran koreksi** sebagai record baru (nominal koreksi, tanggal, dan catatan alasan, misalnya "koreksi salah input nominal"). Record asli tetap tersimpan; sistem menghitung ulang total pembayaran, sisa, dan status dari seluruh record. Jika perlu, kirim konfirmasi pembayaran WA untuk record koreksi.
- Halaman detail tagihan/riwayat pembayaran menampilkan tombol **Catat pembayaran koreksi** dan teks bantuan yang menjelaskan alasan larangan hapus serta jalur koreksi ini, bukan sekadar larangan.

**Kirim tagihan WhatsApp:**

- Setiap tagihan memiliki tombol **Kirim tagihan WA** yang membuka `wa.me` murid dengan template tagihan yang sudah dirender.
- Template default: `halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.`
- Placeholder: `{nama_murid}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, dan `{total}`.
- Template diisi seeder, dapat diubah di menu **Pesan WhatsApp**, memiliki pratinjau, info **Placeholder tersedia**, dan tombol **Kembalikan default**.
- Aplikasi tidak mengirim pesan otomatis; tombol aktif hanya jika murid memiliki nomor WhatsApp valid.

**Kirim konfirmasi pembayaran WhatsApp:**

- Setiap record pembayaran pada riwayat pembayaran tagihan memiliki tombol **Kirim konfirmasi pembayaran WA** yang membuka `wa.me` murid dengan template yang sudah dirender.
- Template default: `halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.`
- Placeholder: `{nama_murid}`, `{nomor_invoice}`, `{nominal}`, `{tanggal_bayar}`, dan `{sisa_tagihan}`.
- Template diisi seeder, dapat diubah di menu **Pesan WhatsApp**, memiliki pratinjau, info **Placeholder tersedia**, dan tombol **Kembalikan default**.
- Aplikasi tidak mengirim pesan otomatis; tombol aktif hanya jika murid memiliki nomor WhatsApp valid. Mengirim konfirmasi tidak mengubah nominal, status tagihan, atau data pembayaran.
- Jika pembayaran membuat tagihan **Lunas**, `{sisa_tagihan}` bernilai `Rp0`.

**Fitur:**

- Penerbitan tagihan dari **Keuangan → Buat Tagihan** untuk satu murid.
- Daftar tagihan belum lunas.
- Riwayat pembayaran per murid dan per tagihan.
- Status bayar otomatis dari record pembayaran (Belum Bayar/Sebagian/Lunas).
- Pengiriman tagihan dan konfirmasi pembayaran lewat WhatsApp.

---

### 6.9 Honor Tutor

**Tujuan:** Membayar honor tutor per sesi secara transparan tanpa rekap atau penguncian periode.

**Cara kerja:**

- Pengelola memilih tutor, lalu mengatur filter rentang tanggal (tanggal awal–akhir; default bulan berjalan).
- Sistem menampilkan sesi terlaksana (jadwal memiliki presensi) dalam rentang tersebut yang belum dibayar honor-nya.
- Setiap baris menampilkan centang, tanggal, jam, murid, mata pelajaran, dan honor tutor.
- Total honor sesi terpilih dihitung otomatis: `Σ honor_tutor` dari jadwal yang dicentang.
- Data rekening tutor ditampilkan pada layar pembayaran.

**Alur pembayaran:**

1. Pengelola mencentang sesi mana saja yang ingin dibayar; tidak harus semua sesi dalam rentang tanggal.
2. Pengelola menekan **Bayar honor**, mengisi tanggal bayar (default hari ini), lalu mengonfirmasi.
3. Sistem menyimpan satu `PembayaranHonor` beserta `DetailPembayaranHonor` untuk setiap sesi terpilih.
4. Sesi terpilih hilang dari daftar belum dibayar dan tampil di riwayat honor tutor.
5. Setiap pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA**.

**Aturan penting:**

- Hanya sesi terlaksana (jadwal yang memiliki presensi) yang dapat dibayar.
- Satu jadwal hanya boleh masuk ke satu pembayaran honor; relasi unik mencegah pembayaran ganda.
- Tidak ada rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode.
- Pembayaran honor yang sudah disimpan tidak dapat dihapus.
- Tidak ada metode pembayaran atau nomor referensi.
- Honor dihitung dari `honor_tutor` pada masing-masing jadwal dan tidak bergantung pada pembayaran murid.

**Kirim konfirmasi honor WhatsApp:**

- Setiap record `PembayaranHonor` pada riwayat honor tutor memiliki tombol **Kirim konfirmasi honor WA** yang membuka `wa.me` tutor dengan template yang sudah dirender.
- Template default: `halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.`
- Placeholder: `{nama_tutor}`, `{jumlah_sesi}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`, dan `{tanggal_bayar}`.
- Template diisi seeder, dapat diubah di menu **Pesan WhatsApp**, memiliki pratinjau, info **Placeholder tersedia**, dan tombol **Kembalikan default**.
- Aplikasi tidak mengirim pesan otomatis; tombol aktif hanya jika tutor memiliki nomor WhatsApp valid. Mengirim konfirmasi tidak mengubah data pembayaran honor.

---

### 6.10 Export-Import Data (CSV dan Excel)

**Export:**

- Menghasilkan arsip backup berisi satu file CSV per entitas:
  - murid, tutor, kompetensi_tutor, ketersediaan_tutor.
  - mata_pelajaran, jadwal, presensi.
  - tagihan, detail_tagihan, pembayaran_tagihan, pembayaran_honor, detail_pembayaran_honor.
  - pengaturan.
- Setiap CSV entitas yang dapat dihapus (murid, tutor, kompetensi_tutor, ketersediaan_tutor, jadwal) menyertakan kolom `deleted_at` agar status soft delete dapat dipulihkan. Mata pelajaran tidak memiliki `deleted_at`.
- Data `jenjang` berasal dari seeder (SD, SMP, SMA) dan tidak diekspor karena selalu tersedia di setiap instalasi.
- Record soft-deleted selalu masih memiliki relasi sehingga tetap disertakan dalam export untuk menjaga keutuhan relasi. Record tanpa relasi sudah di-hard delete dan tidak ada di database.
- `metadata.csv` mencatat jumlah record soft-deleted yang ikut diekspor.
- Menyertakan `metadata.csv` berisi versi skema, versi aplikasi, waktu export, jumlah baris, dan checksum.
- File dibungkus dalam satu ZIP atau folder backup agar relasi antar entitas tetap utuh.
- Format CSV: UTF-8, pemisah koma, tanggal ISO 8601, angka Rupiah tanpa desimal, teks di-escape dengan benar.
- Tidak ada kredensial admin yang diekspor karena aplikasi tidak menggunakan login.
- Backup dapat disimpan ke penyimpanan perangkat atau dibagikan ke aplikasi lain.

**Import:**

- Pilih file backup, lalu sistem menampilkan pratinjau: jumlah data, versi, dan potensi masalah.
- Validasi sebelum impor:
  - Struktur kolom dan versi skema.
  - Nilai wajib dan format tanggal/angka.
  - Duplikasi ID.
  - Integritas relasi (misalnya jadwal harus memiliki murid dan mapel yang valid; tutor bila diisi harus valid).
  - Nilai status yang tidak dikenal.
  - Nilai `deleted_at` yang valid dan konsisten dengan relasi antar record.
- Mode import:
  - **Gabung** — tambah data baru, lewati atau perbarui data dengan ID yang sama.
  - **Restore** — ganti seluruh database setelah konfirmasi dan backup otomatis.
- Import dijalankan dalam satu transaksi; jika gagal, database tidak berubah.
- Hasil import menampilkan ringkasan berhasil/gagal dan file laporan error jika ada.
- Setelah import, dashboard dan seluruh relasi dihitung ulang.

**Import Excel (AI) — onboarding dari spreadsheet:**

- **Penjelasan onboarding:** layar pengantar menjelaskan dalam bahasa pemakaian umum: data les yang sudah ada di Excel/CSV bisa dipindahkan tanpa mengetik ulang; cukup pilih file (.xlsx/.xls/.csv); aplikasi membaca dan mencocokkan data secara otomatis; pengguna meninjau ringkasan sebelum menyimpan; isi file dikirim ke layanan bantu AI (kilo.ai, cadangan duck.ai) **hanya setelah persetujuan**; fitur ini **opsional** dan **membutuhkan internet**; jika AI/internet tidak tersedia, tersedia jalur **Import CSV** atau input manual. Nama penyedia dan detail teknis (sheet, range, pemetaan kolom) tidak ditampilkan ke pengguna.
- Menerima file Excel `.xlsx`/`.xls` dan CSV dengan struktur bebas; nama kolom tidak harus sama dengan skema aplikasi.
- Pengguna cukup memilih file. Aplikasi membaca workbook secara lokal; **sheet, baris header, dan pemetaan kolom dideteksi otomatis** — tidak ada field **Sheet / Range**, tidak ada input baris header, dan tidak ada section **Pratinjau Pemetaan Kolom** yang harus dikerjakan pengelola.
- AI memetakan kolom ke field aplikasi. Urutan penyedia: **kilo.ai**, lalu **duck.ai** jika kilo.ai gagal atau melewati batas waktu. Tidak memakai API key atau akun.
- Jika kedua penyedia tidak tersedia, pengguna diarahkan ke **Import CSV** atau input manual; import tetap dapat diselesaikan tanpa AI.
- AI hanya menghasilkan usulan data terstruktur. Tidak ada data yang ditulis ke database sebelum pengguna melihat hasil pratinjau dan mengonfirmasi.
- Pratinjau hasil menampilkan entitas target, jumlah baris valid/gagal, peringatan, dan baris yang perlu dikoreksi — tanpa meminta pengguna memetakan kolom secara manual.
- Normalisasi: jenjang dicocokkan ke data master seeder (SD/SMP/SMA); mapel dicocokkan berdasarkan nama dan dapat ditambahkan lewat aksi tambah cepat; tanggal dan angka mengikuti format aplikasi; duplikat murid/tutor dideteksi dari nama dan telepon.
- Mode onboarding memakai **Gabung**: data baru ditambahkan, data yang cocok dapat dilewati atau diperbarui setelah konfirmasi. Restore penuh tetap hanya lewat backup CSV.
- Cakupan: murid, tutor, mata pelajaran, kompetensi tutor, ketersediaan tutor, jadwal, serta entitas keuangan bila kolomnya tersedia.
- Import dijalankan dalam satu transaksi; hasil menampilkan ringkasan berhasil/gagal dan file laporan error.
- Hanya file yang dipilih dan setelah persetujuan pengguna yang dikirim ke layanan AI; data tidak dikirim otomatis.

**Keamanan:**

- File backup mengandung data pribadi; pengelola harus menyimpannya di lokasi yang aman.
- Backup otomatis sebelum restore.
- Peringatan jika file tidak dikenal atau versi tidak cocok.
- Sanitasi sel CSV/Excel yang berpotensi menjadi formula berbahaya.
- Import Excel AI mengirim isi file terpilih ke layanan AI publik; gunakan sesuai ketentuan layanan dan kirim data seperlunya.
- Karena layanan AI publik tanpa API key, ketersediaan, batas pemakaian, dan format respons dapat berubah; kegagalan harus ditangani dengan fallback manual.
- Hasil AI diperlakukan sebagai data tidak tepercaya; validasi ulang sebelum disimpan.

---

### 6.11 Pengaturan

**Isi menu Pengaturan (hanya):**

- **Versi aplikasi** — menampilkan versi aplikasi dan versi skema database.
- **Privacy policy** — tautan ke `https://susantohenri.github.io/privacy-policy`.
- **Reset data** — membuka alur Reset Data (bagian 6.12).

Tidak ada pengaturan lain di dalam menu Pengaturan: tidak ada pengingat backup, format tanggal, mata uang, maupun template WhatsApp. Format tanggal Indonesia dan mata uang Rupiah (IDR) adalah perilaku tetap aplikasi.

**Pesan WhatsApp (menu overflow tersendiri):**

Template WhatsApp dikelola di layar **Pesan WhatsApp**, yaitu item menu overflow tersendiri (bukan submenu Pengaturan). Urutan menu overflow di pojok kanan atas: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**.

Layar **Pesan WhatsApp** memuat lima template:

- Pengingat 30 menit sebelum sesi.
- Pengingat saat sesi selesai.
- Tagihan.
- Konfirmasi pembayaran murid.
- Konfirmasi honor tutor.

Setiap template memiliki pratinjau dan tombol **Kembalikan default**. Template disimpan di penyimpanan pengaturan key-value (`pengingat_30_menit_template`, `pengingat_akhir_sesi_template`, `tagihan_template`, `konfirmasi_pembayaran_template`, `pembayaran_honor_template`), diisi seeder, dibaca saat pesan ditampilkan sehingga perubahan berlaku untuk pesan yang belum dikirim, ikut export-import CSV, dan dikembalikan ke default saat Reset Data. Template tidak boleh kosong.

Halaman **Pesan WhatsApp** menampilkan info **Placeholder tersedia** di dekat field template, berisi daftar placeholder beserta artinya:

- Template pengingat:
  - `{nama_tutor}` — nama tutor pada jadwal.
  - `{nama_murid}` — nama murid pada jadwal.
  - `{lokasi}` — teks Lokasi Belajar jadwal (default alamat murid bila tidak diubah).
  - `{jam:menit}` — jam mulai jadwal format 24 jam `HH:mm`, misalnya `15:30`.
- Template tagihan:
  - `{nama_murid}` — nama murid pada tagihan.
  - `{nomor_invoice}` — nomor invoice tagihan.
  - `{tanggal_awal}` — tanggal absen pertama pada tagihan, format tanggal Indonesia.
  - `{tanggal_akhir}` — tanggal absen terakhir pada tagihan, format tanggal Indonesia.
  - `{total}` — total tagihan dalam Rupiah, misalnya `Rp1.200.000`.
- Template konfirmasi pembayaran murid:
  - `{nama_murid}` — nama murid pada tagihan.
  - `{nomor_invoice}` — nomor invoice tagihan.
  - `{nominal}` — nominal pembayaran yang dicatat, dalam Rupiah, misalnya `Rp500.000`.
  - `{tanggal_bayar}` — tanggal pembayaran pada record, format tanggal Indonesia.
  - `{sisa_tagihan}` — sisa tagihan setelah pembayaran ini, dalam Rupiah; `Rp0` jika sudah lunas atau lebih bayar.
- Template konfirmasi honor tutor:
  - `{nama_tutor}` — nama tutor pada pembayaran honor.
  - `{jumlah_sesi}` — jumlah sesi dalam pembayaran honor.
  - `{tanggal_awal}` — tanggal sesi paling awal dalam pembayaran, format tanggal Indonesia.
  - `{tanggal_akhir}` — tanggal sesi paling akhir dalam pembayaran, format tanggal Indonesia.
  - `{total}` — total pembayaran honor dalam Rupiah, misalnya `Rp900.000`.
  - `{tanggal_bayar}` — tanggal pembayaran honor, format tanggal Indonesia.

Placeholder ditulis persis seperti daftar tersebut; teks lain di sekitarnya ditampilkan apa adanya.

---

### 6.12 Reset Data

**Tujuan:** Mengosongkan seluruh data aplikasi ke kondisi awal (seperti saat pertama kali diinstal), setelah terlebih dahulu membuat cadangan CSV lengkap sebagai jaminan data tidak hilang permanen.

**Alur reset data:**

1. **Download CSV backup terakhir** — Sistem mengekspor semua data aplikasi ke file CSV (murid, tutor, jadwal, presensi, tagihan, pembayaran, pembayaran honor, pengaturan, dan entitas lainnya) dalam satu arsip ZIP.
2. **Simpan file cadangan** — Pengelola menyimpan file ZIP ke penyimpanan perangkat atau membagikannya ke aplikasi lain (Google Drive, email, dll.) sebelum melanjutkan.
3. **Konfirmasi ganda** — Sistem menampilkan peringatan bahwa semua data akan dihapus permanen dan tidak dapat dikembalikan tanpa file cadangan. Pengelola harus mengetik kata konfirmasi (misalnya "RESET") atau menekan tombol konfirmasi dua kali.
4. **Eksekusi reset** — Setelah konfirmasi, semua data aplikasi dikosongkan:
   - Semua murid, tutor, dan mata pelajaran dihapus.
   - Data jenjang dikosongkan lalu diisi ulang oleh seeder (SD, SMP, SMA).
   - Semua jadwal dan presensi dihapus.
   - Semua tagihan, pembayaran, dan pembayaran honor dihapus.
   - Pengaturan dikembalikan ke nilai default.
   - ID dan nomor urut direset ke awal.
   - Reset adalah hard delete dan menghapus juga record yang sudah soft-deleted.
5. **Selesai** — Aplikasi kembali ke kondisi kosong siap digunakan untuk data baru.

**Data yang aman (tidak dihapus):**

- File CSV cadangan yang sudah diunduh/disimpan di luar aplikasi tetap aman.
- Aplikasi itu sendiri dan pengaturan sistem Android tidak terpengaruh.

**Peringatan:**

- Reset tidak dapat dibatalkan setelah dieksekusi.
- Tanpa file CSV cadangan, data yang dihapus tidak dapat dipulihkan.
- Pastikan backup selesai terdownload dan tersimpan dengan aman sebelum mengonfirmasi reset.
- Reset hanya boleh dilakukan oleh pengelola yang memegang perangkat.

**Kapan menggunakan reset:**

- Memulai periode baru dengan data nol tetapi ingin menyimpan catatan historis di CSV.
- Menguji aplikasi dengan data dummy lalu ingin kembali ke kondisi awal.
- Memindahkan aplikasi ke perangkat lain dan ingin mulai dari nol di perangkat lama.

### 6.13 Pedoman Input Formulir (Wajib vs Opsional)

Rincian lengkap per field dan per entitas tersedia di [INPUT_FIELDS.md](INPUT_FIELDS.md).

**Prinsip:**

- **Minimal wajib** — master data cukup nama; transaksi cukup kunci bisnis inti dan nominal. Field lain opsional atau terisi otomatis.
- **Default pintar** — tanggal hari ini, status, dan total diisi otomatis; pengelola hanya mengubah bila perlu.
- **Tandai yang wajib saja** — label "(opsional)" tidak perlu ditampilkan; semua field yang tidak bertanda wajib boleh dikosongkan dan dilengkapi nanti.
- **Pilihan untuk data terstruktur** — field yang difilter/dicocokkan memakai pilihan dari data master (P). Teks bebas (T) hanya untuk narasi dan data yang tidak terstruktur.
- **Wajib bersyarat** — field hanya menjadi wajib saat kondisi tertentu dipicu (K), dan tidak menghalangi langkah sebelumnya.

Keterangan: **W** = wajib, **O** = opsional, **K** = wajib bersyarat; **P** = pilihan, **T** = teks bebas, **N** = angka, **D** = tanggal/jam.

**A. Master Data**

| Formulir | Field | Jenis | Wajib | Default / Catatan |
|---|---|---|---|---|
| Murid | Nama | T | W | — |
| Murid | Jenjang | P (data master jenjang hasil seeder: SD/SMP/SMA) | O | — |
| Murid | Kelas | T | O | — |

| Murid | Alamat / lokasi belajar | T | O | — |
| Murid | Telepon/WhatsApp | T | O | — |
| Murid | Catatan (kebutuhan belajar, preferensi jadwal/tutor) | T | O | — |

> Form Tambah/Ubah Murid tidak menampilkan input status; status murid hanya diubah lewat aksi eksplisit **Nonaktifkan**/**Aktifkan**.

| Tutor | Nama | T | W | — |
| Tutor | Status | P (Aktif/Nonaktif) | O | Aktif |
| Tutor | Telepon | T | O | — |
| Tutor | Domisili | T | O | — |
| Tutor | Rekening bank | T | O | — |
| Tutor | Catatan | T | O | — |
| Tutor | Kompetensi (baris mapel + jenjang) | P | O* | *Wajib saat menambah baris; tutor tetap bisa disimpan tanpa kompetensi |
| Tutor | Slot ketersediaan (hari, jam mulai, jam selesai) | P + D | O | Hari P; jam D |
| Mata pelajaran | Nama | T | W | — |

**B. Operasional dan Keuangan**

| Formulir | Field | Jenis | Wajib | Default / Catatan |
|---|---|---|---|---|
| Jadwal | Murid | P | W | Prefilled bila dari detail murid |
| Jadwal | Mata pelajaran | P | W | — |
| Jadwal | Tutor | P | O | Boleh kosong; pilih dari data tutor atau tutor pengganti |
| Jadwal | Tanggal | P (pemilihan hari) | W | Hari ini; memilih hari via kontrol pemilihan hari (menampilkan nama hari dan tanggal konkret), bukan input tanggal mentah |
| Jadwal | Jam mulai | D | W | — |
| Jadwal | Jam selesai | D | W | Harus setelah jam mulai |
| Jadwal | Tarif dibayar murid per pertemuan | N | W | — |
| Jadwal | Honor tutor per pertemuan | N | W | — |
| Jadwal | Lokasi belajar | T | O | Teks bebas; default alamat rumah murid |
| Jadwal | Catatan | T | O | — |
| Jadwal | Alasan override konflik | T | K | Muncul jika konflik di-override |
| Jadwal | Alasan perubahan jadwal | T | K | Muncul saat ubah jadwal |
| Presensi | Jam mulai aktual | D | O | Prefill jam jadwal, dapat diubah; diisi setelah sesi berakhir |
| Presensi | Jam selesai aktual | D | O | Prefill jam selesai jadwal, dapat diubah; diisi setelah sesi berakhir |
| Presensi | Catatan | T | O | Contoh: materi/topik, pekerjaan rumah/tugas, atau evaluasi belajar; diisi setelah sesi berakhir |
| Tagihan | Murid | P | W | Satu tagihan hanya untuk satu murid |
| Tagihan | Filter Sejak | D | O | Opsional; tidak disimpan |
| Tagihan | Filter Sampai | D | O | Opsional; tidak disimpan |
| Tagihan | Pilih sesi terlaksana (jadwal dengan presensi) | P | W | Minimal satu; jadwal hanya bisa dipilih sekali |
| Tagihan | Catatan | T | O | — |
| Pembayaran | Nominal | N | W | Prefill sisa tagihan |
| Pembayaran | Tanggal | D | O | Hari ini |
| Pembayaran | Catatan | T | O | — |
| Pembayaran koreksi | Nominal koreksi | N | W | Record baru; record asli tetap |
| Pembayaran koreksi | Catatan alasan | T | O | Misalnya: koreksi salah input nominal |
| Pembayaran honor | Tutor | P | W | — |
| Pembayaran honor | Rentang tanggal (filter) | D | O | Bulan berjalan; bukan field tersimpan |
| Pembayaran honor | Sesi belum dibayar (centang) | P (multi-pilih) | W | Minimal satu sesi terlaksana (jadwal dengan presensi) yang belum dibayar |
| Pembayaran honor | Tanggal bayar | D | O | Hari ini |

> Presensi hanya diisi untuk sesi yang terselenggara setelah sesi berakhir; jadwal tanpa presensi tidak layak ditagih atau dihitung honor. Status jadwal tetap **Aktif/Nonaktif**.

**C. Field yang tidak diinput (dihitung/otomatis):**

- Nomor invoice.
- Total tagihan dan sisa tagihan.
- Total pembayaran honor dan detail sesi terpilih.
- Status bayar tagihan diturunkan dari record pembayaran (Belum Bayar/Sebagian/Lunas); status jadwal hanya Aktif/Nonaktif (ditetapkan pengguna atau cascade dari murid).
- Ringkasan margin per pertemuan.

**D. Ringkasan jenis input:**

- **Pilihan (P):** status Tutor/Jadwal (status Murid diubah lewat aksi eksplisit, bukan input form), jenjang, murid, tutor, mata pelajaran, pemilihan hari untuk Tanggal jadwal.
- **Teks bebas (T):** nama, alamat, kelas, telepon, rekening, catatan, alasan, lokasi belajar.
- **Angka (N):** tarif, honor, nominal.
- **Tanggal/jam (D):** jam mulai/selesai, tanggal bayar. Tanggal jadwal dipilih lewat kontrol pemilihan hari dan disimpan sebagai tanggal ISO.

**E. Aturan UX input:**

1. Form master data (murid, tutor, mapel) hanya mewajibkan nama.
2. Form transaksi hanya mewajibkan pilihan inti dan nominal; sisanya default atau opsional.
3. Simpan parsial diizinkan: field opsional tidak memblokir simpan dan dapat dilengkapi dari halaman detail.
4. Data yang sudah dipilih sebelumnya (murid, mapel, tutor, jadwal, tagihan) diwariskan otomatis ke formulir berikutnya, bukan diinput ulang.
5. Validasi format dilakukan saat field ditinggalkan/di-submit, bukan per ketikan; pesan error spesifik di field terkait.
6. Wajib bersyarat hanya tampil saat kondisinya aktif.
7. Nominal memakai input angka dengan pemisah ribuan; nilai disimpan sebagai integer Rupiah.
8. Pilihan harus berasal dari data master aktif yang belum soft-deleted; jangan meminta pengguna mengetik ulang nama mapel atau tutor.

---

## 7. Alur Operasional End-to-End

### 7.1 Registrasi Murid

1. Pengelola menambahkan data murid: nama, jenjang, kelas, alamat, telepon, dan catatan.
2. Pengelola mencatat mata pelajaran yang diminati dan preferensi jadwal.
3. Setelah data tersimpan, aplikasi langsung menampilkan halaman detail murid. Pembuatan jadwal dilakukan terpisah dari halaman tersebut.

### 7.2 Pencocokan Tutor

Pencocokan dipakai dua arah: memilih tutor saat membuat atau mengubah jadwal, dan melihat jadwal yang cocok untuk tutor dari halaman detail tutor.

**A. Memilih tutor untuk jadwal**

1. Saat membuat atau mengubah jadwal, pengelola menentukan tanggal, jam mulai, dan jam selesai lebih dulu, lalu memilih tutor (opsional).
2. Semua tutor aktif tetap tampil pada pilihan tutor. Tutor yang tidak memiliki slot ketersediaan yang mencakup tanggal, jam mulai, dan jam selesai jadwal ditampilkan **disabled** dengan keterangan **Tidak tersedia pada waktu ini**; tutor tetap terlihat tetapi tidak dapat dipilih.
3. Jika tutor sudah dipilih lalu tanggal, jam mulai, atau jam selesai diubah sehingga tidak lagi cocok, sistem menandai tutor tersebut tidak valid dan menolak menyimpan dengan pesan **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.**
4. Pengelola memilih tutor untuk jadwal tersebut atau membiarkannya kosong untuk diisi nanti.
5. Pilihan tutor disimpan langsung pada jadwal; tarif dan honor ditetapkan saat pembuatan jadwal.

**B. Jadwal cocok diassign di detail tutor**

Halaman detail tutor menampilkan tabel **Jadwal cocok diassign**. Tabel hanya memuat jadwal yang lolos semua syarat wajib berikut, sehingga setiap baris memang layak di-assign.

Syarat wajib (jika satu saja gagal, jadwal tidak ditampilkan):

| # | Syarat | Pemeriksaan |
|---|---|---|
| 1 | Tutor aktif | `tutor.status = Aktif` |
| 2 | Kompetensi cocok | Ada `KompetensiTutor` dengan `mapel_id` = mapel jadwal dan `jenjang_id` = `jenjang_id` murid |
| 3 | Slot ketersediaan tersedia | Ada `KetersediaanTutor` pada hari yang sama dengan tanggal jadwal, dengan `KetersediaanTutor.jam_mulai ≤ Jadwal.jam_mulai` dan `KetersediaanTutor.jam_selesai ≥ Jadwal.jam_selesai` |
| 4 | Tidak bentrok | Tidak ada jadwal lain milik tutor berstatus **Aktif** pada tanggal yang sama yang waktunya tumpang tindih |
| 5 | Jadwal siap ditugaskan | `jadwal.tutor_id` kosong, `status = Aktif`, dan waktu mulai belum lewat |

Prioritas / skor (semua baris di tabel sudah lolos syarat wajib):

| Komponen | Nilai | Cara menilai |
|---|---|---|
| Dasar | 100 | Semua syarat wajib terpenuhi |
| Domisili cocok | +20 | `domisili` tutor cocok secara teks (tidak peka huruf besar/kecil) dengan `alamat` murid atau `lokasi` jadwal |
| Domisili belum terverifikasi | +0 | Tidak ada kecocokan teks; tetap ditampilkan karena domisili bebas ketik dan bukan syarat wajib |

Urutan baris: skor tertinggi lebih dulu, lalu waktu jadwal paling dekat, lalu nama murid. Catatan: domisili dinilai dari kemiripan teks karena aplikasi tidak memakai peta atau koordinat.

Kolom tabel:

- Tanggal, jam mulai, dan jam selesai.
- Murid (nama dan jenjang).
- Mata pelajaran.
- Lokasi.
- Alasan kecocokan (kompeten, slot tersedia, tidak bentrok, domisili cocok/belum terverifikasi) dan skor.
- Tombol **Assign**.

Aksi Assign:

1. Pengelola menekan **Assign**; muncul konfirmasi berisi jadwal, murid, mapel, waktu, tutor, dan alasan kecocokan.
2. Saat dikonfirmasi, sistem memeriksa ulang syarat wajib.
3. Jika masih valid, `jadwal.tutor_id` diisi tutor tersebut; jadwal hilang dari tabel dan muncul di **Jadwal mendatang** tutor.
4. Jika tidak lagi valid (misalnya slot terpakai atau jadwal berubah), assign dibatalkan dan alasan ditampilkan; daftar dihitung ulang.
5. Jika tidak ada jadwal yang cocok, tampilkan pesan kosong. Tutor berstatus **Nonaktif** tidak memiliki daftar rekomendasi sampai diaktifkan.

### 7.3 Pembuatan Jadwal

1. Pengelola membuat jadwal untuk satu sesi.
2. Form pembuatan jadwal mencakup murid, mata pelajaran, dan tutor (opsional, boleh dikosongkan), serta tanggal, jam mulai, dan jam selesai. Ketiganya menentukan tutor mana yang tampil aktif pada pilihan tutor.
3. Sistem memeriksa konflik jadwal tutor, konflik jadwal murid, ketersediaan tutor, dan kelengkapan tarif serta honor pada formulir. Tutor yang tidak tersedia pada waktu jadwal tampil disabled dan tidak dapat dipilih.
4. Jika terjadi bentrok jadwal, pengelola dapat memilih waktu lain atau memberikan alasan override. Jika tutor terpilih tidak tersedia pada tanggal/jam mulai/jam selesai tersebut, jadwal tidak dapat disimpan; pengelola harus mengubah waktu atau memilih tutor lain.
5. Jadwal tersimpan dengan status **Aktif**.
6. Jadwal muncul di agenda harian, daftar jadwal, dan detail murid; jadwal untuk hari ini tampil di dashboard.
7. Jadwal yang belum memiliki tutor tampil pada tabel **Jadwal cocok diassign** di detail tutor yang memenuhi kriteria bagian 7.2 dan dapat di-assign dari sana.
8. Sistem menjadwalkan pengingat WhatsApp 30 menit sebelum jam mulai dan saat jam selesai jika tutor dan nomor WhatsApp valid.

### 7.4 Pelaksanaan dan Presensi Jadwal

1. Jadwal berlangsung sesuai lokasi belajar jadwal (default alamat rumah murid).
2. Setelah sesi berakhir, tutor menyampaikan Catatan pertemuan kepada pengelola.
3. Pengelola membuka jadwal tersebut, lalu mengisi presensi (jam mulai/selesai aktual dan Catatan). Presensi belum dapat diisi sebelum sesi berakhir.
4. Menyimpan presensi menandai sesi sebagai terlaksana; jadwal menjadi siap ditagih dan honor tutor masuk ke dasar perhitungan. Status jadwal tetap **Aktif/Nonaktif**.
5. Jika sesi tidak terselenggara, pengelola tidak mengisi presensi; jadwal dapat dinonaktifkan.

### 7.5 Pembuatan Tagihan dan Pembayaran Murid

1. Pengelola membuka **Keuangan → Buat Tagihan**, memilih murid, lalu dapat mengatur filter **Sejak–Sampai**.
2. Sistem menampilkan jadwal murid tersebut yang memiliki presensi dan belum ditagihkan.
3. Pengelola memilih satu atau beberapa jadwal; subtotal dihitung dari tarif jadwal dan total tagihan sama dengan subtotal.
4. Periode tagihan diisi otomatis dari tanggal absen pertama dan terakhir; nomor invoice dan `created_at` dibuat otomatis.
5. Saat pembayaran diterima, pengelola membuka **Keuangan → Tagihan Murid** dan mencatat nominal, tanggal, serta catatan.
6. Status tampilan tagihan otomatis menjadi **Sebagian** atau **Lunas** berdasarkan record pembayaran, dan riwayat pembayaran tersimpan.
7. Pengelola dapat mengirim tagihan lewat tombol **Kirim tagihan WA** yang membuka WhatsApp murid dengan template tagihan.
8. Setiap record pembayaran pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi pembayaran WA** yang membuka WhatsApp murid dengan template konfirmasi pembayaran.

### 7.6 Pembayaran Honor Tutor

1. Pengelola membuka **Keuangan → Honor Tutor**, atau menekan **Bayar honor** dari halaman detail tutor.
2. Jika halaman dibuka dari detail tutor, tutor sudah terpilih (prefilled); jika dibuka dari menu Keuangan, pengelola memilih tutor. Lalu atur filter rentang tanggal.
3. Sistem menampilkan sesi terlaksana (jadwal memiliki presensi) pada rentang tanggal tersebut yang belum dibayar honor-nya.
4. Pengelola mencentang sesi yang ingin dibayar; total honor sesi terpilih dihitung otomatis.
5. Pengelola menekan **Bayar honor**, mengisi tanggal bayar, lalu mengonfirmasi.
6. Sistem menyimpan pembayaran honor beserta detail sesi terpilih; sesi tersebut tidak muncul lagi di daftar belum dibayar.
7. Setiap pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA** yang membuka WhatsApp tutor dengan template konfirmasi honor.

### 7.7 Pergantian Tutor

1. Pengelola memilih jadwal mendatang yang akan diganti tutornya.
2. Pengelola memilih tutor pengganti berdasarkan kompetensi, domisili, dan ketersediaan. Tutor yang tidak tersedia pada waktu jadwal tampil disabled dan tidak dapat dipilih.
3. Jika tidak ada tutor pengganti yang tersedia pada waktu tersebut, pergantian tidak dapat disimpan; jadwal tetap memakai tutor lama atau waktu jadwal diubah lebih dulu.
4. Tutor baru disimpan pada jadwal mendatang; jadwal yang sudah memiliki presensi tetap tercatat pada tutor lama.
5. Honor mengikuti tutor yang tercatat mengajar pada jadwal.
6. Perubahan tutor tercatat pada riwayat jadwal.

### 7.8 Tutup Bulan dan Backup

1. Periksa jadwal yang sudah lewat, masih **Aktif**, dan belum memiliki presensi.
2. Periksa tagihan yang belum lunas.
3. Bayar honor tutor dari daftar sesi terlaksana yang belum dibayar.
4. Export backup CSV dan simpan di penyimpanan terpisah.

---

## 8. Aturan Bisnis dan Perhitungan

### 8.1 Formula Utama

| Perhitungan | Rumus |
|---|---|
| Nilai jadwal | `tarif_murid` yang ditetapkan saat pembuatan jadwal |
| Subtotal tagihan | `Σ nilai_pertemuan` dari jadwal yang ditagihkan |
| Nilai jadwal terbayar | Porsi pembayaran murid yang dialokasikan ke jadwal |
| Total tagihan | `subtotal_tagihan` |
| Piutang | `total_tagihan - total_pembayaran` |
| Honor tutor per sesi | `honor_tutor` pada jadwal |
| Honor terutang | `Σ honor_tutor` jadwal yang memiliki presensi dan belum memiliki `DetailPembayaranHonor` |
| Total pembayaran honor | `Σ honor` pada detail pembayaran honor |
| Pendapatan terlaksana | `Σ nilai_pertemuan_terlaksana` (jadwal yang memiliki presensi) |
| Kas masuk | `Σ pembayaran murid` |
| Skor kecocokan tutor–jadwal | `100 + (domisili_cocok ? 20 : 0)` |

Catatan: honor dihitung dari `honor_tutor` pada jadwal yang memiliki presensi.

### 8.2 Aturan Penting

1. **Tarif dan honor ditetapkan saat pembuatan jadwal** — tarif murid dan honor tutor dimasukkan langsung pada formulir pembuatan jadwal dan disimpan bersama data jadwal.
2. **Presensi sebagai dasar** - hanya sesi terlaksana (jadwal yang memiliki presensi) yang dapat ditagihkan dan dihitung honor. Presensi hanya diisi setelah sesi berakhir untuk sesi yang terselenggara; menyimpan presensi langsung mengaktifkan kelayakan tagihan dan honor.
3. **Satu jadwal, satu pembayaran honor** — satu jadwal hanya boleh masuk ke satu `DetailPembayaranHonor` untuk mencegah pembayaran ganda.
4. **Satu jadwal, satu tagihan** — jadwal yang sudah masuk tagihan tidak dapat dimasukkan ke tagihan lain. Tagihan tidak memiliki field status; status bayar diturunkan dari record pembayaran.
5. **Pembayaran honor final** — pembayaran honor yang sudah disimpan tidak dapat dihapus; sesi yang sudah dibayar tidak muncul lagi di daftar belum dibayar.
6. **Sesi tidak terselenggara** - sesi tanpa presensi tidak menghasilkan honor dan tidak ditagihkan; jadwal dapat dinonaktifkan. Tidak ada status batal atau tidak hadir pada jadwal.
7. **Tutor pengganti** — honor mengikuti tutor yang benar-benar mengajar, bukan tutor yang tercantum sebelumnya.
8. **Konflik jadwal** — sistem memblokir atau memberi peringatan keras saat tutor/murid memiliki jadwal tumpang tindih.
9. **Tagihan tanpa diskon** — tidak ada diskon, penyesuaian, atau alokasi diskon; total tagihan sama dengan subtotal.
10. **Hapus data** - record tanpa relasi di-hard delete permanen; record yang masih memiliki relasi di-soft-delete dengan mengisi `deleted_at` dan tetap tersedia untuk relasi historis. Soft-deleted selalu berelasi sehingga ikut diekspor. Pengecualian: MataPelajaran tanpa relasi di-hard delete, sedangkan mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus (hard maupun soft delete).
11. **Status murid dan jadwal** — keduanya hanya **Aktif/Nonaktif**. Menonaktifkan murid membuat semua jadwalnya ikut **Nonaktif**; menonaktifkan jadwal tidak mengubah status murid. Saat murid diaktifkan kembali, jadwal tidak otomatis aktif dan dapat diaktifkan manual selama murid **Aktif**.
12. **Uang dalam Rupiah** — nominal disimpan sebagai bilangan bulat tanpa desimal untuk menghindari pembulatan floating point.
13. **Zona waktu** — tanggal dan waktu mengikuti zona waktu perangkat; tanggal transaksi disimpan dalam format ISO 8601.
14. **Input minimum** - master data cukup nama; transaksi cukup pilihan inti dan nominal. Field lain opsional, memakai default, atau dihitung otomatis (lihat 6.13).

### 8.3 Status Utama

| Entitas | Status |
|---|---|
| Murid | Aktif, Nonaktif |
| Tutor | Aktif, Nonaktif |
| Jadwal | Aktif, Nonaktif |

Catatan: status **Jadwal** mengikuti status **Murid** saat murid dinonaktifkan (semua jadwal murid ikut **Nonaktif**); menonaktifkan jadwal tidak mengubah status murid. Saat murid diaktifkan kembali, jadwal tetap **Nonaktif** dan dapat diaktifkan manual selama murid **Aktif**. Status jadwal hanya untuk siklus hidup/agenda aktif; sesi yang terselenggara dicatat lewat **Presensi**, bukan lewat status jadwal. Pembayaran honor tidak memakai field status; sesi dianggap belum dibayar bila belum memiliki `DetailPembayaranHonor` dan sudah dibayar bila sudah memiliki. **MataPelajaran** tidak memiliki field status maupun aksi soft delete; mapel tanpa relasi di-hard delete, sedangkan mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus. Tagihan tidak memiliki field status; status bayar diturunkan dari record `PembayaranTagihan` (Belum Bayar bila belum ada pembayaran, Sebagian bila total pembayaran < total tagihan, Lunas bila total pembayaran ≥ total tagihan).

### 8.4 Hapus Data (Hard Delete dan Soft Delete)

- Aksi hapus tersedia untuk **Murid, Tutor, KompetensiTutor, KetersediaanTutor, dan Jadwal**.
- Record yang **tidak memiliki relasi** dengan record lain langsung di-**hard delete** permanen dan tidak ikut diekspor.
- Record yang **masih memiliki relasi** di-**soft delete**: sistem mengisi `deleted_at` (timestamp ISO 8601). Record tetap disimpan untuk relasi historis dan menjadi arsip.
- **Pengecualian MataPelajaran:** mapel tanpa relasi di-hard delete permanen; mapel yang masih dirujuk jadwal atau kompetensi **tidak dapat dihapus**, baik hard maupun soft delete, dan tidak memiliki field `deleted_at`.
- Presensi, tagihan, pembayaran tagihan, dan pembayaran honor tidak memiliki aksi hapus pengguna; mengikuti aturan transaksi masing-masing. Soft delete tidak mengubah nilai status.
- Record soft-deleted tidak tampil di daftar, pencarian, filter, pilihan formulir, rekomendasi tutor, dashboard, dan perhitungan aktif.
- **Aturan export:** record soft-deleted tetap disertakan saat export karena masih dirujuk record lain; record tanpa relasi sudah di-hard delete sehingga tidak ada di database.
- Import mempertahankan nilai `deleted_at`; record yang diimpor tetap tersembunyi dari daftar aktif.
- Reset Data adalah hard delete seluruh database, termasuk record soft-deleted.

---

## 9. Model Data

| Entitas               | Field utama                                                                                                                                                  | Relasi                                                               |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------- |
| **Jenjang**           | id, nama                                                                                    | Data master hasil seeder (SD, SMP, SMA); tidak dikelola pengguna     |
| **Murid**             | id, nama, jenjang_id, kelas, alamat, telepon, catatan, status, created_at, deleted_at                                          | Tidak memiliki orang tua terpisah; semua data pelanggan ada di murid; merujuk satu jenjang |
| **Tutor**             | id, nama, telepon, catatan, domisili, rekening, status, created_at, deleted_at                          | Memiliki banyak kompetensi, ketersediaan, dan jadwal                    |
| **KompetensiTutor**   | id, tutor_id, mapel_id, jenjang_id, deleted_at                                                                           | Milik satu tutor; merujuk satu jenjang                                                     |
| **KetersediaanTutor** | id, tutor_id, hari, jam_mulai, jam_selesai, deleted_at                                                                                     | Milik satu tutor                                                     |
| **MataPelajaran**     | id, nama                                                                       | Direferensikan jadwal                                                  |
| **Jadwal**              | id, tutor_id, murid_id, mapel_id, tanggal, jam_mulai, jam_selesai, tarif_murid, honor_tutor, lokasi, status, deleted_at, catatan                                             | Milik murid, tutor, dan mapel                                        |
| **Presensi**          | id, jadwal_id, jam_mulai_aktual, jam_selesai_aktual, catatan | Satu-satu dengan jadwal (hanya untuk sesi terselenggara)                                                |
| **Tagihan**           | id, nomor, murid_id, periode_mulai, periode_akhir, subtotal, total, catatan, created_at                 | Milik satu murid                                                     |
| **DetailTagihan**     | id, tagihan_id, jadwal_id, nilai_pertemuan, subtotal                                                                          | Satu jadwal hanya boleh masuk ke satu tagihan                    |
| **PembayaranTagihan** | id, tagihan_id, tanggal, nominal, catatan                                                                                                 | Milik satu tagihan                                                   |
| **PembayaranHonor**   | id, tutor_id, tanggal, total                                                                                                                  | Milik satu tutor; membayar banyak sesi                               |
| **DetailPembayaranHonor** | id, pembayaran_honor_id, jadwal_id, honor                                                                                                                    | Satu jadwal hanya boleh muncul sekali                                |
| **Pengaturan**        | key, value                                                                                                                                                   | Preferensi aplikasi                                                  |

**Catatan hapus data:** entitas **Murid, Tutor, KompetensiTutor, KetersediaanTutor, dan Jadwal** memiliki field `deleted_at` (nullable; `null` = belum dihapus, terisi = soft-deleted). Record tanpa relasi di-hard delete; record yang masih berelasi di-soft-delete. Soft delete tidak mengubah nilai `status`. **MataPelajaran** tidak memiliki field `status` maupun `deleted_at`: mapel tanpa relasi di-hard delete, mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus. Presensi dan entitas transaksi tidak memiliki aksi hapus pengguna.

**Catatan relasi:**

- Satu murid dapat memiliki banyak jadwal dan tagihan.
- `Jenjang` adalah data master hasil seeder berisi SD, SMP, dan SMA. Jenjang dipilih dari daftar tersebut pada data murid dan kompetensi tutor, tidak memiliki menu pengelolaan, status, atau aksi hapus, dan diisi ulang oleh seeder saat Reset Data.
- Satu jadwal merujuk ke satu murid, satu mapel, dan satu tutor (bila sudah diisi).
- Tutor pada jadwal dapat diganti sebelum jadwal berlangsung; honor mengikuti tutor yang tercatat mengajar.
- Satu tagihan memiliki banyak detail jadwal; satu jadwal hanya boleh masuk ke satu tagihan. Status bayar tagihan (Belum Bayar/Sebagian/Lunas) diturunkan dari record `PembayaranTagihan`, bukan field tersimpan.
- Satu tagihan dapat memiliki banyak pembayaran (cicilan).
- Satu pembayaran honor memiliki banyak detail sesi; satu jadwal tidak boleh masuk ke lebih dari satu pembayaran honor.

---

## 10. Navigasi Aplikasi

```text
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

## 11. Roadmap Pengembangan

### Cakupan MVP

Fokus: menggantikan pencatatan manual untuk operasional harian.

- Master data: murid, tutor, kompetensi, ketersediaan, dan jenjang hasil seeder (SD, SMP, SMA).
- Katalog mata pelajaran (nama).
- Tagihan dari sesi terlaksana (jadwal dengan presensi) untuk satu murid, filter tanggal, dan pembayaran cicilan, tanpa jenis tagihan/jatuh tempo/diskon.
- Jadwal dengan input tarif murid dan honor tutor, deteksi konflik, dan tutor pengganti.
- Presensi dan catatan pertemuan; sesi terlaksana langsung siap ditagih dan dihitung honor.
- Status murid dan jadwal Aktif/Nonaktif dengan cascade saat murid dinonaktifkan.
- Hapus data: record tanpa relasi di-hard delete; record berelasi di-soft-delete tanpa menghapus relasi historis dan tetap ikut diekspor. Mapel yang masih dirujuk tidak dapat dihapus.
- Pembayaran honor tutor per sesi: daftar sesi terlaksana belum dibayar dengan filter rentang tanggal dan pilihan sesi lewat centang.
- Dashboard aksi: Aksi Cepat paling atas, jadwal hari ini dengan nama tutor, tagihan/honor yang perlu ditindaklanjuti, peringatan dasar dengan CTA, dan empty state otomatis **Belum ada data?**.
- Pengingat WhatsApp 30 menit sebelum sesi dan saat sesi selesai dengan tautan `wa.me` tutor; template pesan diisi seeder dan dapat diubah di menu **Pesan WhatsApp**. Pengingat juga dapat dikirim ulang manual lewat tombol **Kirim pengingat WA** di jadwal hari ini pada Dashboard.
- Pengiriman manual lewat WhatsApp untuk tagihan, konfirmasi pembayaran murid, dan konfirmasi pembayaran honor tutor melalui tombol di masing-masing record; semua template dapat diubah di menu **Pesan WhatsApp**.
- Export-import CSV dengan validasi dan backup otomatis, serta import Excel berbantuan AI (kilo.ai, fallback duck.ai) untuk onboarding dari spreadsheet: pengguna cukup memilih file, sedangkan sheet/header/pemetaan kolom dideteksi otomatis; tersedia penjelasan onboarding dan fallback CSV/input manual.
- Pengaturan hanya berisi versi aplikasi, privacy policy, dan reset data.

**Definisi selesai:** pengelola dapat menyelesaikan satu siklus bulan penuh — dari pendaftaran murid sampai honor tutor dibayar — tanpa spreadsheet.

---

## 12. Risiko Bisnis dan Mitigasi

| Risiko                                    | Dampak                               | Mitigasi di aplikasi                                                                         |
| ----------------------------------------- | ------------------------------------ | -------------------------------------------------------------------------------------------- |
| Tutor berhalangan                         | Jadwal kosong, murid kecewa            | Ganti tutor, pencocokan tutor pengganti, jadwal dapat dinonaktifkan                          |
| Tutor lupa jadwal atau absen              | Sesi terlambat, presensi tidak tercatat | Pengingat lokal 30 menit sebelum sesi dan saat sesi selesai dengan tautan WhatsApp tutor |
| Sesi tidak terselenggara                  | Layanan terganggu, honor tidak jelas | Sesi tanpa presensi tidak ditagih dan tidak dihitung honor, jadwal dapat dinonaktifkan       |
| Jadwal murid dan tutor bentrok            | Jadwal gagal                           | Deteksi konflik otomatis dan validasi ketersediaan tutor                                     |
| Sulit mencari tutor pengganti             | Layanan terhenti                     | Pencarian berbasis kompetensi, domisili, dan ketersediaan                                      |
| Pembayaran orang tua terlambat            | Arus kas terganggu                   | Daftar tagihan belum lunas, riwayat pembayaran/cicilan, pengiriman tagihan dan konfirmasi pembayaran WhatsApp |
| Perselisihan perhitungan honor            | Kepercayaan tutor turun              | Tarif dan honor yang ditetapkan saat pembuatan jadwal, rincian sesi, pembayaran per sesi yang tercatat, dan konfirmasi honor WhatsApp |
| Data hilang atau perangkat rusak          | Operasional lumpuh                   | Backup CSV terjadwal, validasi restore, peringatan backup                                    |

---

## 13. Teknologi dan Arsitektur

**Rekomendasi stack Android:**

- **Kotlin** dengan **Jetpack Compose** untuk antarmuka.
- **Room/SQLite** untuk database lokal dengan foreign key dan transaksi.
- **MVVM** dengan repository dan use case untuk logika bisnis.
- **WorkManager** untuk pengingat WhatsApp 30 menit sebelum sesi dan saat sesi selesai, pemantauan backup >7 hari, tagihan belum lunas, dan jadwal hari ini.
- **NotificationManager** dengan izin notifikasi Android 13+ untuk menampilkan pengingat; aksi notifikasi membuka tautan `wa.me` tutor atau menyalin pesan.
- **Storage Access Framework (SAF)** untuk export-import CSV/Excel tanpa izin penyimpanan yang berlebihan.
- **Pembaca Excel lokal** (misalnya Apache POI) untuk membaca `.xlsx`/`.xls` sebelum pemetaan.
- **Klien AI opsional** ke kilo.ai dengan fallback duck.ai, tanpa API key; dipakai hanya untuk mendeteksi struktur dan memetakan kolom dari file yang dipilih setelah persetujuan pengguna.
- **DataStore** untuk preferensi aplikasi.

**Prinsip teknis:**

- Tanpa server dan tanpa API key. Fitur inti berjalan tanpa internet; izin internet hanya dibutuhkan untuk import Excel berbantuan AI yang bersifat opsional.
- Semua nominal disimpan sebagai integer Rupiah.
- Tanggal disimpan dalam format ISO 8601; tampilan disesuaikan locale Indonesia.
- ID transaksi menggunakan format yang mudah dibaca, misalnya `MUR-0001`, `TUT-0001`, `INV-2026-0001`.
- Semua operasi yang mengubah tagihan dan honor dijalankan dalam transaksi database.
- Logika perhitungan honor dan margin diuji dengan unit test.
- Validasi import diuji dengan file valid, duplikat, relasi rusak, versi lama, kolom Excel yang tidak seragam, serta kegagalan AI (fallback ke duck.ai lalu arahan ke Import CSV/input manual).

**Struktur modul aplikasi:**

```text
data/        entity, dao, database, csv
domain/      model, repository interface, use case
ui/          screen, component, navigation, viewmodel
util/        format tanggal, format rupiah, validasi, id generator
```

---

## 14. Kriteria Keberhasilan

- Pengelola dapat menyelesaikan satu bulan operasional penuh di aplikasi.
- Seluruh jadwal memiliki status yang jelas (Aktif/Nonaktif) dan status jadwal mengikuti status murid saat murid dinonaktifkan; sesi terselenggara memiliki presensi dan catatan, sesi tidak terselenggara tidak memiliki presensi.
- Tidak ada jadwal yang ditagih lebih dari sekali.
- Tidak ada jadwal yang dihitung honor lebih dari sekali.
- Piutang orang tua dan honor terutang dapat dilihat kapan saja.
- Tagihan dapat dikirim ke murid lewat WhatsApp dengan template yang dapat diubah di menu **Pesan WhatsApp**.
- Margin per pertemuan dapat dihitung dengan jelas.
- Jadwal bentrok dapat dideteksi sebelum jadwal disimpan.
- Pengingat 30 menit sebelum sesi dan saat sesi selesai muncul dengan tautan WhatsApp tutor yang benar, dan dapat dikirim ulang manual dari Dashboard.
- Export CSV menghasilkan backup lengkap dan import dapat memulihkannya.
- Record tanpa relasi di-hard delete; record berelasi di-soft-delete dan tetap ikut diekspor sehingga relasi data tetap utuh.
- Aplikasi tetap dapat digunakan tanpa koneksi internet.
- Menu overflow berurutan **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**; Pengaturan hanya memuat versi aplikasi, privacy policy, dan reset data.
- Pembayaran yang sudah tercatat tidak dapat dihapus dan koreksi salah input tercatat sebagai pembayaran koreksi.

---

## Catatan

Repository ini saat ini berisi dokumentasi rencana produk. README ini menjadi acuan utama rencana aplikasi; dokumen pendukung merinci alur jadwal, pain point, dan model margin per pertemuan. Konsep paket les prabayar sengaja tidak dipakai karena bukan kebutuhan inti model bisnis; penagihan dilakukan dari sesi terlaksana untuk satu murid. Jika terdapat perbedaan status atau istilah dengan dokumen pendukung, README ini adalah versi rencana terbaru. Implementasi difokuskan pada **MVP** dengan fokus pada operasional inti, pencatatan keuangan dua arah, dan backup CSV yang dapat diandalkan.
