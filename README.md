# lespri

**Lespri** adalah aplikasi Android **offline-first** untuk mengelola operasional **agen les privat / bimbel rumahan** dengan model bisnis *Managed Tutoring Agency*. Aplikasi membantu pengelola mempertemukan murid dengan tutor freelance, mengatur penugasan dan jadwal, memverifikasi pertemuan, menagih orang tua, membayar honor tutor, serta memantau margin dan profitabilitas.

Seluruh data tersimpan **lokal di perangkat**, tanpa server, API, atau koneksi internet. Data dapat dicadangkan dan dipindahkan melalui **export-import CSV**. Aplikasi hanya digunakan oleh **Pengelola Les/Admin**; murid/orang tua dan tutor tidak memiliki akun di aplikasi ini.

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
| **Lembaga / Pengelola** | Menentukan tarif, mengelola murid dan tutor, penugasan, jadwal, pembayaran, kualitas layanan | Satu-satunya pengguna aplikasi |
| **Orang tua / Murid** | Pelanggan yang membayar layanan les | Data dicatat di murid (alamat, telepon, catatan); tidak login |
| **Tutor freelance** | Pelaksana les berdasarkan penugasan | Data master, penugasan, honor; tidak login |

**Satu model pendapatan: margin per pertemuan.**

- Tarif yang dibayar murid dan honor yang diberikan tutor ditetapkan terpisah saat membuat jadwal; selisihnya menjadi margin lembaga.

**Implikasi utama untuk aplikasi:**

1. Aplikasi harus mengelola **dua arah transaksi**: piutang orang tua dan utang honor tutor.
2. **Sesi terverifikasi** adalah dasar pengakuan pendapatan, tagihan, dan kelayakan honor — bukan sekadar jadwal. Honor tutor dihitung dari honor yang sudah tercatat pada sesi terverifikasi, tidak bergantung pada pembayaran orang tua.
3. Margin harus terlihat per sesi, per murid, per mata pelajaran, dan per tutor.
4. Data harus saling terhubung: murid - orang tua - penugasan - jadwal - presensi - tagihan - honor.
5. Keputusan operasional harus cepat karena pengelola sering bekerja sendiri.

---

## 2. Tujuan Aplikasi

- Menjadi **satu sumber kebenaran** untuk seluruh data operasional bimbel.
- Mengurangi administrasi manual di buku, spreadsheet, dan WhatsApp.
- Mencegah **sengketa honor** melalui pencatatan sesi yang terverifikasi dan terkunci per periode.
- Memantau **piutang orang tua** dan **kewajiban honor tutor** secara akurat.
- Menampilkan **profitabilitas nyata**: margin per sesi, per murid, per tutor, dan laba bersih bulanan.
- Membantu **pencocokan tutor** berdasarkan kompetensi, area, ketersediaan, dan beban mengajar.
- Menjaga **kontinuitas layanan**: deteksi risiko murid berhenti, tutor tidak hadir, jadwal bentrok, dan tagihan menunggak.
- Menyediakan **cadangan data mandiri** melalui CSV yang tervalidasi.

**Indikator keberhasilan produk:**

- Siklus operasional bulanan dapat diselesaikan tanpa spreadsheet tambahan.
- Semua sesi memiliki status jelas dan dapat ditelusuri.
- Tidak ada honor yang dihitung ganda.
- Pengelola dapat mengetahui margin dan laba bersih bulan berjalan.
- Backup dan restore CSV berhasil tanpa kehilangan relasi data.

---

## 3. Prinsip dan Batasan

- **Offline-first** — seluruh fitur inti berjalan tanpa internet. Aplikasi tidak membutuhkan server, sinkronisasi cloud, atau API eksternal.
- **Admin-only** — hanya pengelola yang menggunakan aplikasi. Tutor dan orang tua tidak memiliki akun.
- **Single source of truth** — semua data operasional dan keuangan berasal dari database lokal yang sama.
- **Traceable money** — setiap tagihan, pembayaran, honor, dan biaya memiliki jejak waktu, status, dan relasi ke sesi/tagihan.
- **Penetapan tarif** — tarif dan honor ditetapkan langsung saat membuat jadwal sesi, tidak melalui mekanisme default atau snapshot terpisah.
- **CSV sebagai cadangan** — export-import adalah mekanisme backup dan migrasi, bukan sinkronisasi real-time.
- **Local privacy** — data sensitif tidak dikirim ke luar perangkat; aplikasi dapat berjalan tanpa izin internet.
- **Mobile-first** — antarmuka dioptimalkan untuk penggunaan cepat di ponsel Android.

---

## 4. Aktor dan Peran

| Aktor | Akses | Keterangan |
|---|---|---|
| **Pengelola Les/Admin** | Penuh | Mengelola seluruh data, transaksi, laporan, dan pengaturan |
| **Orang tua / Murid** | Tidak ada akun | Datanya dicatat di murid oleh pengelola; menerima tagihan dan laporan secara manual |
| **Tutor** | Tidak ada akun | Datanya dicatat oleh pengelola; menyampaikan laporan sesi secara manual untuk diverifikasi admin |

Karena aplikasi hanya untuk pengelola dan tidak menggunakan login, aksi tidak dikaitkan dengan akun admin tertentu.

---

## 5. Peta Modul

| Modul                            | Fungsi bisnis                                              | Prioritas |
| -------------------------------- | ---------------------------------------------------------- | --------- |
| Dashboard                        | Ringkasan operasional, keuangan, dan peringatan            | MVP       |
| Murid                          | Database pelanggan, lokasi, status, riwayat                | MVP       |
| Tutor dan Kompetensi           | Database tutor, keahlian, ketersediaan                     | MVP       |
| Mata Pelajaran                 | Katalog layanan (nama dan jenjang)                         | MVP       |
| Penugasan Tutor                  | Pencocokan tutor dengan murid dan mapel                    | MVP       |
| Jadwal dan Ketersediaan          | Penjadwalan, deteksi konflik, reschedule                   | MVP       |
| Presensi dan Verifikasi          | Laporan sesi, kehadiran, verifikasi                        | MVP       |
| Penagihan dan Pembayaran         | Siklus tagihan per sesi/mingguan/bulanan, piutang, cicilan | MVP       |
| Honor dan Pembayaran Tutor       | Utang honor, rekap periode, pembayaran                     | MVP       |
| Biaya Operasional dan Laba Rugi  | Beban usaha, margin, laba bersih                           | Fase 2    |
| Laporan                          | Rekap operasional, keuangan, kinerja tutor                 | Fase 2    |
| Export-Import CSV                | Backup, restore, migrasi data                              | MVP       |
| Pengaturan                       | Preferensi aplikasi                                        | MVP       |

---

## 6. Detail Modul

### 6.1 Dashboard

**Tujuan:** Memberi gambaran cepat kondisi operasional dan keuangan hari ini.

**Ringkasan operasional:**

- Jumlah murid aktif dan tutor aktif.
- Sesi hari ini, sesi minggu ini, dan sesi bulan ini.
- Sesi yang belum diisi presensi atau menunggu verifikasi.
- Sesi terverifikasi yang belum masuk tagihan.
- Tutor dengan beban mengajar tinggi atau jadwal penuh.

**Ringkasan keuangan:**

- Piutang orang tua (tagihan belum lunas).
- Pendapatan diterima bulan ini.
- Honor tutor terutang dan honor yang sudah dibayar.
- Margin kotor bulan ini.
- Biaya operasional dan laba bersih sederhana (Fase 2).

**Peringatan otomatis:**

- Konflik jadwal tutor atau murid.
- Tagihan jatuh tempo atau menunggak.
- Laporan sesi belum diverifikasi lebih dari 3 hari.
- Honor tutor belum dibayar.
- Backup terakhir lebih dari 7 hari.
- Murid berisiko berhenti (jarang hadir, tagihan menunggak, tidak ada sesi baru).

**Aksi cepat:**

- Jadwalkan sesi.
- Tambah murid.
- Catat pembayaran.
- Hitung honor tutor.
- Export backup.

---

### 6.2 Murid

**Data murid:**

- Nama, tanggal lahir, jenjang (SD/SMP/SMA), kelas, sekolah.
- Alamat dan lokasi belajar.
- Telepon/WhatsApp dan catatan (kebutuhan belajar, preferensi jadwal/tutor, dll).
- Status: **Calon, Aktif, Cuti, Berhenti**.
- Tanggal pendaftaran dan alasan berhenti (jika ada).

**Fitur:**

- Pencarian berdasarkan nama murid atau telepon.
- Filter berdasarkan status, jenjang, dan kelas.
- Tambah, ubah, lihat detail, dan arsipkan murid.
- Peringatan sebelum menghapus data yang sudah memiliki transaksi; gunakan arsip, bukan hapus permanen.

**Halaman detail murid:**

- Biodata, alamat, dan telepon.
- Penugasan tutor per mata pelajaran dan daftar sesi beserta tarif serta honor per sesi.
- Jadwal mendatang.
- Riwayat pertemuan dan laporan belajar.
- Tagihan dan riwayat pembayaran.
- Tombol cepat: jadwalkan sesi, buat tagihan, tugaskan tutor.

---

### 6.3 Tutor dan Kompetensi

**Data tutor:**

- Nama, telepon, catatan, domisili, dan area layanan.
- Pendidikan terakhir dan pengalaman mengajar.
- Kompetensi per mata pelajaran dan jenjang.
- Rekening bank untuk pembayaran honor.
- Status: **Aktif** atau **Nonaktif**.
- Tanggal bergabung.

**Ketersediaan:**

- Slot rutin mingguan (hari, jam mulai, jam selesai).
- Tanggal libur atau tidak tersedia (cuti, ujian, dsb).
- Batas beban mengajar per minggu (opsional).

**Fitur:**

- Pencarian dan filter berdasarkan mapel, jenjang, area, dan status.
- Pencocokan tutor: tampilkan tutor yang kompeten, dekat dengan lokasi murid, memiliki slot kosong, dan beban mengajarnya masih wajar.
- Detail tutor: penugasan aktif, jadwal mendatang, riwayat honor, dan riwayat pergantian.
- Arsip tutor yang sudah tidak aktif tanpa menghapus riwayat honor dan sesi.

---

### 6.4 Mata Pelajaran

**Katalog mata pelajaran:**

- Nama mapel dan jenjang yang dilayani.

Durasi tidak disimpan pada data mata pelajaran. Formulir pembuatan jadwal memakai nilai default input (misalnya 60 menit) yang dapat diubah sebelum sesi disimpan.

**Fitur:**

- Tambah, ubah, lihat detail, dan arsipkan mata pelajaran.
- Pencarian berdasarkan nama mata pelajaran dan jenjang.

---

### 6.5 Penugasan Tutor

**Tujuan:** Menghubungkan murid, mata pelajaran, dan tutor dalam satu perjanjian kerja yang jelas.

**Data penugasan:**

- Murid, mata pelajaran, dan tutor.
- Siklus penagihan.
- Tanggal mulai dan tanggal selesai.
- Status: **Aktif, Selesai, Diganti**.
- Catatan kesepakatan.

**Aturan:**

- Satu murid dapat memiliki beberapa tutor untuk mata pelajaran berbeda.
- Satu tutor dapat menangani beberapa murid selama jadwal dan bebannya memungkinkan.
- Pergantian tutor dilakukan dengan menutup penugasan lama dan membuat penugasan baru, bukan mengubah riwayat.

**Alur pergantian tutor:**

1. Pilih penugasan yang akan diakhiri.
2. Isi alasan penggantian.
3. Pilih tutor pengganti berdasarkan kompetensi, area, dan ketersediaan.
4. Tentukan mulai berlaku penggantian.
5. Sesi mendatang dialihkan; sesi yang sudah selesai tetap menjadi tanggung jawab tutor lama.
6. Riwayat penggantian tersimpan di detail murid dan tutor.

---

### 6.6 Jadwal dan Ketersediaan

**Data sesi:**

- Hari, jam, dan durasi (dalam menit).
- Murid, mata pelajaran, dan tutor.
- Tarif yang dibayar murid per sesi dan honor yang diberikan tutor per sesi.
- Lokasi belajar (rumah murid atau lokasi lain).
- Status sesi: **Dijadwalkan, Selesai, Dibatalkan, Tidak Hadir**.
- Catatan jadwal dan alasan perubahan.

**Pembuatan jadwal:**

- Sesi tunggal atau jadwal berulang (hari, jam, frekuensi, sampai tanggal tertentu).
- Generate beberapa sesi sekaligus dari pola jadwal.
- Pilih tutor dari penugasan aktif atau tutor pengganti untuk sesi tertentu (opsional, boleh dikosongkan).
- Pengelola memasukkan tarif yang dibayar murid dan honor yang diberikan tutor per sesi langsung pada formulir pembuatan jadwal.

**Deteksi konflik:**

- Tutor tidak boleh memiliki dua sesi yang tumpang tindih.
- Murid tidak boleh memiliki dua sesi yang tumpang tindih.
- Peringatan jika sesi berada di luar slot ketersediaan tutor.
- Konflik dapat di-override dengan alasan yang tercatat, untuk kondisi darurat.

**Tampilan:**

- Agenda harian, tampilan mingguan, dan daftar sesi.
- Filter berdasarkan tanggal, tutor, murid, mapel, dan status.
- Aksi cepat: isi presensi, ubah jadwal, batalkan, ganti tutor.

---

### 6.7 Presensi, Laporan Belajar, dan Verifikasi

Karena tutor tidak memiliki akun, pengelola mengisi laporan berdasarkan laporan tutor (WhatsApp, buku, atau form manual).

**Data presensi:**

- Kehadiran tutor dan murid.
- Jam mulai dan jam selesai aktual.
- Materi/topik yang diajarkan.
- Pekerjaan rumah atau tugas (opsional).
- Status verifikasi: **Belum Diisi, Menunggu Verifikasi, Terverifikasi, Perlu Revisi**.

**Efek verifikasi:**

- Status sesi berubah menjadi **Selesai**.
- Sesi menjadi layak ditagihkan (*billable*) dan masuk ke dasar perhitungan honor tutor.
- Sesi tidak dapat diverifikasi dua kali.

**Penanganan pembatalan dan ketidakhadiran:**

- Secara default, sesi batal atau tidak hadir tidak menghasilkan honor dan tidak masuk tagihan.
- Pengelola dapat mengaktifkan kebijakan khusus (misalnya pembatalan mendadak tetap ditagihkan atau tutor tetap dihonor) dengan alasan yang tercatat.
- Tutor pengganti dicatat pada sesi tersebut; honor mengikuti tutor yang benar-benar mengajar.

---

### 6.8 Siklus Penagihan

**Tujuan:** Menagih orang tua secara fleksibel tanpa mengharuskan pembelian paket prabayar. Tagihan dapat dibuat per sesi, mingguan, bulanan, atau manual.

**Pilihan siklus:**

| Siklus | Cara kerja |
|---|---|
| Per sesi | Invoice dibuat untuk setiap sesi terverifikasi. |
| Mingguan | Invoice mencakup sesi terverifikasi dalam satu minggu. |
| Bulanan | Invoice mencakup sesi terverifikasi dalam satu bulan. |
| Manual | Pengelola memilih sesi tertentu atau menambahkan layanan lain. |

**Aturan:**

- Hanya sesi **Terverifikasi** yang dapat ditagihkan.
- Tarif dan honor per sesi ditetapkan pada saat pembuatan jadwal.
- Satu sesi hanya boleh masuk ke satu tagihan aktif.
- Tagihan memuat rincian per sesi: tanggal, mapel, tutor, tarif, dan subtotal.
- Diskon dan penyesuaian dicatat di level tagihan.
- Jika tagihan dibatalkan sebelum ada pembayaran, sesi di dalamnya kembali berstatus siap ditagih.
- Perubahan tarif hanya berlaku untuk sesi baru; sesi dan tagihan yang sudah ada tidak berubah.

---

### 6.9 Tagihan dan Pembayaran Murid

**Data tagihan:**

- Nomor invoice, murid, dan wali.
- Jenis tagihan: per sesi, mingguan, bulanan, atau manual.
- Periode layanan atau daftar sesi yang ditagihkan.
- Tanggal terbit, jatuh tempo, subtotal, diskon/penyesuaian, dan total.
- Status: **Belum Bayar, Sebagian, Lunas, Batal**.
- Catatan.

**Detail tagihan:**

- Rincian per sesi: tanggal, mapel, tutor, tarif, dan subtotal.
- Satu sesi hanya boleh masuk ke satu tagihan aktif.
- Invoice yang dibatalkan sebelum pembayaran melepaskan sesi agar dapat ditagih ulang.

**Pembayaran:**

- Tanggal, nominal, metode (tunai/transfer), nomor referensi, dan catatan.
- Mendukung pembayaran cicilan.
- Status **Sebagian** muncul jika sudah ada pembayaran tetapi belum menutup total.
- Pembayaran yang sudah tercatat tidak dihapus; koreksi dilakukan dengan penyesuaian yang tercatat.

**Fitur:**

- Penerbitan tagihan dari sesi terverifikasi yang belum ditagih, baik per periode maupun pilihan manual.
- Daftar sesi siap ditagih.
- Daftar tagihan jatuh tempo dan aging piutang.
- Riwayat pembayaran per murid dan per tagihan.
- Kwitansi sederhana yang dapat dibagikan melalui Android share sheet (Fase 2).
- Pembatalan tagihan dengan alasan, hanya jika belum ada pembayaran.

---

### 6.10 Honor dan Pembayaran Tutor

**Tujuan:** Menghitung dan membayar honor tutor secara adil, transparan, dan tidak berulang.

**Input rekap:**

- Tutor dan periode (tanggal awal sampai akhir).
- Sesi terverifikasi dalam periode.
- Setiap sesi memiliki tarif yang dibayar murid dan honor yang diberikan tutor yang telah ditetapkan saat pembuatan jadwal.

**Rumus honor:**

- **Total honor:** `jumlah_sesi_terverifikasi × honor_per_sesi`.

**Status rekap:** **Draft, Disetujui, Dibayar**.

**Aturan penting:**

- Hanya sesi berstatus **Terverifikasi** yang dihitung.
- Satu sesi hanya boleh masuk ke satu rekap honor. Sistem menyimpan relasi sesi-rekap untuk mencegah pembayaran ganda.
- Setelah rekap dibayar, rekap dikunci. Koreksi setelah pembayaran dicatat sebagai penyesuaian pada periode berikutnya.
- Rekap menampilkan rincian per sesi: tanggal, murid, mata pelajaran, tarif murid, honor tutor.
- Data rekening tutor ditampilkan pada layar pembayaran.
- Pembayaran honor mencatat tanggal, metode, referensi, dan status.

---

### 6.11 Biaya Operasional dan Laba Rugi

**Komponen biaya:**

- Honor tutor (otomatis dari modul honor, tidak diinput manual).
- Administrasi.
- Customer service.
- Operasional dan komunikasi.
- Penggantian tutor.
- Materi pembelajaran.
- Biaya lain-lain.

**Fitur:**

- Pencatatan biaya manual: tanggal, kategori, nominal, deskripsi, dan lampiran opsional.
- Honor tutor dihitung dari modul honor dan **tidak dicatat ulang** sebagai biaya operasional agar tidak terjadi double counting.
- Laporan laba rugi sederhana per bulan.
- Ringkasan unit economics:
  - Jumlah murid aktif.
  - Jumlah sesi terverifikasi.
  - Rata-rata sesi per murid.
  - Rata-rata margin per sesi.
  - Margin kotor.
  - Biaya operasional.
  - Laba bersih.
- Perbandingan bulan berjalan dengan bulan sebelumnya.
- Catatan: laporan ini adalah laporan operasional sederhana, bukan laporan akuntansi pajak.

**Dua sudut pandang laporan:**

- **Basis akrual (operasional):** nilai sesi terverifikasi dikurangi honor sesi terverifikasi.
- **Basis kas:** pembayaran murid diterima dikurangi pembayaran honor dan biaya operasional yang sudah dibayar.

---

### 6.13 Laporan

**Laporan operasional:**

- Rekap sesi per periode, tutor, murid, dan mata pelajaran.
- Tingkat kehadiran dan pembatalan.
- Beban mengajar tutor.
- Sesi yang belum diverifikasi.

**Laporan keuangan:**

- Piutang dan aging tagihan.
- Nilai sesi terverifikasi yang belum ditagih.
- Pendapatan diterima.
- Honor terutang dan honor dibayar.
- Biaya operasional per kategori.
- Margin per murid, mapel, dan tutor.
- Laba rugi bulanan.

**Laporan kinerja tutor:**

- Jumlah sesi terverifikasi.
- Tingkat kehadiran dan keterlambatan.
- Kecepatan penyampaian laporan.
- Riwayat pergantian.

**Output:**

- Tampilan ringkas di aplikasi.
- Export laporan ke CSV.
- Ringkasan teks yang dapat dibagikan (Fase 3).

---

### 6.14 Export-Import CSV

**Export:**

- Menghasilkan arsip backup berisi satu file CSV per entitas:
  - murid, tutor, kompetensi_tutor, ketersediaan_tutor.
  - mata_pelajaran, riwayat_tarif, penugasan, sesi, presensi.
  - tagihan, detail_tagihan, pembayaran_tagihan, rekap_honor, detail_honor, biaya_operasional.
  - pengaturan.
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
  - Integritas relasi (misalnya sesi harus memiliki murid dan tutor yang valid).
  - Nilai status yang tidak dikenal.
- Mode import:
  - **Gabung** — tambah data baru, lewati atau perbarui data dengan ID yang sama.
  - **Restore** — ganti seluruh database setelah konfirmasi dan backup otomatis.
- Import dijalankan dalam satu transaksi; jika gagal, database tidak berubah.
- Hasil import menampilkan ringkasan berhasil/gagal dan file laporan error jika ada.
- Setelah import, dashboard dan seluruh relasi dihitung ulang.

**Keamanan:**

- File backup mengandung data pribadi; pengelola harus menyimpannya di lokasi yang aman.
- Backup otomatis sebelum restore.
- Peringatan jika file tidak dikenal atau versi tidak cocok.
- Sanitasi sel CSV yang berpotensi menjadi formula berbahaya.

---

### 6.15 Pengaturan

**Pengaturan aplikasi:**

- Jatuh tempo tagihan default (misalnya 7 hari).
- Pengingat backup.
- Preferensi tampilan tanggal dan mata uang (IDR).
- Reset data dengan konfirmasi ganda dan backup otomatis.
- Informasi versi aplikasi dan skema database.

---

### 6.16 Reset Data

**Tujuan:** Mengosongkan seluruh data aplikasi ke kondisi awal (seperti saat pertama kali diinstal), setelah terlebih dahulu membuat cadangan CSV lengkap sebagai jaminan data tidak hilang permanen.

**Alur reset data:**

1. **Download CSV backup terakhir** — Sistem mengekspor semua data aplikasi ke file CSV (murid, tutor, penugasan, sesi, presensi, tagihan, pembayaran, rekap honor, biaya operasional, pengaturan, dan entitas lainnya) dalam satu arsip ZIP.
2. **Simpan file cadangan** — Pengelola menyimpan file ZIP ke penyimpanan perangkat atau membagikannya ke aplikasi lain (Google Drive, email, dll.) sebelum melanjutkan.
3. **Konfirmasi ganda** — Sistem menampilkan peringatan bahwa semua data akan dihapus permanen dan tidak dapat dikembalikan tanpa file cadangan. Pengelola harus mengetik kata konfirmasi (misalnya "RESET") atau menekan tombol konfirmasi dua kali.
4. **Eksekusi reset** — Setelah konfirmasi, semua data aplikasi dikosongkan:
   - Semua murid, tutor, mata pelajaran, dan penugasan dihapus.
   - Semua sesi, presensi, dan verifikasi dihapus.
   - Semua tagihan, pembayaran, dan rekap honor dihapus.
   - Semua biaya operasional dihapus.
   - Pengaturan dikembalikan ke nilai default.
   - ID dan nomor urut direset ke awal.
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

---

## 7. Alur Operasional End-to-End

### 7.1 Registrasi Murid

1. Pengelola menambahkan data murid: nama, tanggal lahir, jenjang, kelas, sekolah, alamat, telepon, dan catatan.
2. Pengelola mencatat mata pelajaran yang diminati, preferensi jadwal, dan siklus penagihan yang diinginkan.
3. Data tersimpan dan sistem menawarkan untuk membuat jadwal baru dengan murid yang baru saja diinput sudah terisi (*prefilled*).
4. Jika diterima, sistem membuka layar penjadwalan sesi dengan field murid sudah terisi.
5. Data siap dilanjutkan ke penugasan tutor; tarif dan honor ditetapkan saat pembuatan jadwal.

### 7.2 Penugasan Tutor

1. Pengelola membuka penugasan untuk murid dan mapel tertentu.
2. Sistem menampilkan tutor yang kompeten, area terdekat, slot tersedia, dan beban mengajar.
3. Pengelola memilih tutor dan menetapkan tanggal mulai serta tanggal selesai penugasan.
4. Sistem menyimpan penugasan dan tanggal mulai; tarif serta honor ditetapkan saat pembuatan jadwal.
5. Penugasan aktif muncul di detail murid dan tutor.

### 7.3 Penjadwalan Sesi

1. Pengelola membuat sesi tunggal atau jadwal berulang.
2. Form pembuatan sesi mencakup murid, mata pelajaran, dan tutor (opsional, boleh dikosongkan), serta hari, jam, dan durasi (durasi terisi nilai default input dan dapat diubah).
3. Sistem memeriksa konflik jadwal tutor, konflik jadwal murid, ketersediaan tutor, dan kelengkapan tarif serta honor pada formulir.
4. Jika ada konflik, pengelola dapat memilih waktu lain atau memberikan alasan override.
5. Sesi tersimpan dengan status **Dijadwalkan**.
6. Sesi muncul di dashboard dan agenda harian.

### 7.4 Pelaksanaan dan Verifikasi Sesi

1. Sesi berlangsung di rumah murid.
2. Tutor menyampaikan kehadiran, materi, dan catatan belajar kepada pengelola.
3. Pengelola mengisi presensi dan laporan belajar.
4. Pengelola memverifikasi laporan.
5. Status sesi menjadi **Selesai**, sesi menjadi siap ditagih, dan honor tutor masuk ke dasar perhitungan.

### 7.5 Penagihan dan Pembayaran Murid

1. Pengelola membuka daftar sesi terverifikasi yang belum ditagih.
2. Pengelola memilih siklus penagihan: per sesi, periode mingguan/bulanan, atau pilihan manual.
3. Sistem menghitung subtotal dari tarif sesi dan total tagihan setelah diskon/penyesuaian.
4. Pengelola menerbitkan invoice.
5. Saat pembayaran diterima, pengelola mencatat nominal dan metode pembayaran.
6. Status tagihan berubah menjadi **Sebagian** atau **Lunas**, dan riwayat pembayaran tersimpan.

### 7.6 Perhitungan dan Pembayaran Honor Tutor

1. Pengelola memilih tutor dan periode.
2. Sistem menampilkan sesi terverifikasi yang belum masuk rekap.
3. Sistem menghitung honor dari `honor_tutor` pada setiap sesi terverifikasi.
4. Pengelola menambahkan bonus/potongan jika perlu.
5. Pengelola menyetujui rekap.
6. Setelah honor dibayar, rekap dikunci dan sesi tidak dapat dihitung lagi.

### 7.7 Pergantian Tutor

1. Pengelola mengakhiri penugasan dengan alasan.
2. Pengelola memilih tutor pengganti.
3. Sesi mendatang dialihkan ke tutor baru.
4. Sesi yang sudah selesai tetap dihitung untuk tutor lama.
5. Riwayat pergantian tersimpan.

### 7.8 Tutup Bulan dan Backup

1. Periksa sesi yang belum diverifikasi.
2. Periksa tagihan yang belum lunas.
3. Hitung dan bayar honor tutor.
4. Catat biaya operasional.
5. Lihat laporan laba rugi dan margin bulanan.
6. Export backup CSV dan simpan di penyimpanan terpisah.

---

## 8. Aturan Bisnis dan Perhitungan

### 8.1 Formula Utama

| Perhitungan | Rumus |
|---|---|
| Nilai sesi | `tarif_murid` yang ditetapkan saat pembuatan jadwal |
| Subtotal tagihan | `Σ nilai_sesi` dari sesi yang ditagihkan |
| Alokasi diskon per sesi | `diskon_tagihan / jumlah_sesi_dalam_tagihan` |
| Nilai sesi net | `nilai_sesi - alokasi_diskon_per_sesi` |
| Nilai sesi terbayar | Porsi pembayaran murid yang dialokasikan ke sesi |
| Total tagihan | `subtotal_tagihan - diskon_tagihan + penyesuaian` |
| Piutang | `total_tagihan - total_pembayaran` |
| Honor tutor | `jumlah_sesi_terverifikasi × honor_tutor_per_sesi` |
| Honor terutang | `total_honor_terverifikasi - total_honor_dibayar` |
| Pendapatan terverifikasi | `Σ nilai_sesi_net_terverifikasi` |
| Laba kotor operasional | `pendapatan_terverifikasi - honor_terverifikasi` |
| Kas masuk | `Σ pembayaran murid` |
| Laba bersih sederhana | `kas_masuk - pembayaran_honor - biaya_operasional` |
| Rata-rata margin per sesi | `margin_kotor / jumlah_sesi_terverifikasi` |
| Rata-rata sesi per murid | `jumlah_sesi_terverifikasi / jumlah_murid_aktif` |

Catatan: Diskon yang diberikan setelah rekap honor dikunci dicatat sebagai penyesuaian periode berikutnya.

### 8.2 Aturan Penting

1. **Tarif dan honor ditetapkan saat pembuatan jadwal** — tarif murid dan honor tutor dimasukkan langsung pada formulir pembuatan jadwal dan disimpan bersama data sesi.
2. **Verifikasi sebagai dasar** — hanya sesi **Terverifikasi** yang dapat ditagihkan. Honor dihitung setelah verifikasi.
3. **Satu sesi, satu honor** — relasi sesi ke rekap honor bersifat unik untuk mencegah pembayaran ganda.
4. **Satu sesi, satu tagihan aktif** — sesi yang sudah masuk tagihan tidak dapat dimasukkan ke tagihan lain. Jika tagihan dibatalkan sebelum ada pembayaran, sesi dilepas agar dapat ditagih ulang.
5. **Rekap terkunci** — rekap yang sudah dibayar tidak boleh diedit. Koreksi dilakukan sebagai penyesuaian periode berikutnya.
6. **Pembatalan** — sesi batal atau tidak hadir tidak menghasilkan honor dan tidak ditagihkan, kecuali kebijakan khusus dengan alasan tercatat.
7. **Tutor pengganti** — honor mengikuti tutor yang benar-benar mengajar, bukan pemilik penugasan.
8. **Konflik jadwal** — sistem memblokir atau memberi peringatan keras saat tutor/murid memiliki sesi tumpang tindih.
9. **Diskon** — diskon tagihan dialokasikan proporsional per sesi; nilai sesi net digunakan untuk menghitung margin.
10. **Hapus data** — data yang sudah memiliki transaksi tidak dihapus permanen; gunakan arsip/soft delete.
11. **Uang dalam Rupiah** — nominal disimpan sebagai bilangan bulat tanpa desimal untuk menghindari pembulatan floating point.
12. **Zona waktu** — tanggal dan waktu mengikuti zona waktu perangkat; tanggal transaksi disimpan dalam format ISO 8601.

### 8.3 Status Utama

| Entitas | Status |
|---|---|
| Murid | Calon, Aktif, Cuti, Berhenti |
| Tutor | Aktif, Nonaktif |
| Penugasan | Aktif, Selesai, Diganti |
| Sesi | Dijadwalkan, Selesai, Dibatalkan, Tidak Hadir |
| Verifikasi | Belum Diisi, Menunggu Verifikasi, Terverifikasi, Perlu Revisi |
| Tagihan | Belum Bayar, Sebagian, Lunas, Batal |
| Rekap honor | Draft, Disetujui, Dibayar |

Catatan: status **Tidak Hadir** pada sesi tetap mencatat pihak yang tidak hadir (tutor atau murid) di data presensi.

---

## 9. Model Data

| Entitas               | Field utama                                                                                                                                                  | Relasi                                                               |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------- |
| **Murid**             | id, nama, tanggal_lahir, jenjang, kelas, sekolah, alamat, telepon, catatan, status, tanggal_daftar, alasan_berhenti                                          | Tidak memiliki orang tua terpisah; semua data pelanggan ada di murid |
| **Tutor**             | id, nama, telepon, catatan, pendidikan, domisili, area_layanan, rekening, status                          | Memiliki banyak kompetensi dan penugasan                             |
| **KompetensiTutor**   | id, tutor_id, mapel_id, jenjang                                                                           | Milik satu tutor                                                     |
| **KetersediaanTutor** | id, tutor_id, hari, jam_mulai, jam_selesai                                                                                     | Milik satu tutor                                                     |
| **MataPelajaran**     | id, nama, jenjang, status                                                                       | Direferensikan sesi dan penugasan                                    |
| **Penugasan**         | id, murid_id, mapel_id, tutor_id, siklus_tagihan, tanggal_mulai, tanggal_selesai, status, alasan_selesai        | Menghubungkan murid, tutor, dan mapel                                |
| **Sesi**              | id, penugasan_id, tutor_id, murid_id, mapel_id, hari, jam, durasi, tarif_murid, honor_tutor, status, catatan                                             | Merujuk penugasan                                                    |
| **Presensi**          | id, sesi_id, hadir_tutor, hadir_murid, jam_mulai_aktual, jam_selesai_aktual, materi, tugas, catatan, status_verifikasi, diverifikasi_oleh, diverifikasi_pada | Satu-satu dengan sesi                                                |
| **Tagihan**           | id, nomor, murid_id, periode_mulai, periode_akhir, jenis, tanggal_terbit, jatuh_tempo, subtotal, diskon, penyesuaian, total, status, catatan                 | Milik satu murid                                                     |
| **DetailTagihan**     | id, tagihan_id, sesi_id (opsional), deskripsi, nilai_sesi, alokasi_diskon, subtotal                                                                          | Satu sesi hanya boleh masuk ke satu tagihan aktif                    |
| **PembayaranTagihan** | id, tagihan_id, tanggal, nominal, metode, referensi, catatan                                                                                                 | Milik satu tagihan                                                   |
| **RekapHonor**        | id, nomor, tutor_id, periode_mulai, periode_akhir, jumlah_sesi, honor_dasar, bonus, potongan, total, status, tanggal_bayar, metode, referensi                | Milik satu tutor                                                     |
| **DetailHonor**       | id, rekap_id, sesi_id, nilai_sesi, honor                                                                                                                     | Satu sesi hanya boleh muncul sekali                                  |
| **BiayaOperasional**  | id, tanggal, kategori, nominal, deskripsi, lampiran                                                                                                          | Bebas, terkait periode                                               |
| **Pengaturan**        | key, value                                                                                                                                                   | Preferensi aplikasi                                                  |

**Catatan relasi:**

- Satu murid dapat memiliki banyak penugasan dan tagihan.
- Satu sesi merujuk ke satu penugasan; tutor pada sesi dapat berbeda dari tutor penugasan jika menggunakan tutor pengganti.
- Satu tagihan memiliki banyak detail sesi; satu sesi hanya boleh masuk ke satu tagihan aktif.
- Satu tagihan dapat memiliki banyak pembayaran (cicilan).
- Satu rekap honor memiliki banyak detail sesi; satu sesi tidak boleh masuk ke lebih dari satu rekap.

---

## 10. Navigasi Aplikasi

```text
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
```

---

## 11. Roadmap Pengembangan

### Fase 1 — Fondasi Operasional (MVP)

Fokus: menggantikan pencatatan manual untuk operasional harian.

- Master data: murid, tutor, kompetensi, ketersediaan.
- Katalog mata pelajaran (nama dan jenjang).
- Penugasan tutor.
- Tagihan dari sesi terverifikasi (per sesi, mingguan, atau bulanan) dan pembayaran cicilan.
- Jadwal sesi dengan input tarif murid dan honor tutor, deteksi konflik, dan tutor pengganti.
- Presensi, laporan belajar, verifikasi, dan penandaan sesi siap ditagih.
- Rekap honor tutor dengan penguncian periode.
- Dashboard ringkas dan peringatan dasar.
- Export-import CSV dengan validasi dan backup otomatis.

**Definisi selesai:** pengelola dapat menyelesaikan satu siklus bulan penuh — dari pendaftaran murid sampai honor tutor dibayar — tanpa spreadsheet.

### Fase 2 — Kendali Bisnis

Fokus: visibilitas keuangan dan kualitas layanan.

- Biaya operasional dan laporan laba rugi.
- Laporan piutang aging dan margin per murid/mapel/tutor.
- Audit trail perubahan data keuangan.
- Pengingat backup dan tagihan jatuh tempo.
- Kwitansi dan rekap honor yang dapat dibagikan.

**Definisi selesai:** pengelola dapat melihat margin, laba bersih, piutang, dan risiko retensi dalam satu dashboard.

---

## 12. Risiko Bisnis dan Mitigasi

| Risiko                                    | Dampak                               | Mitigasi di aplikasi                                                                         |
| ----------------------------------------- | ------------------------------------ | -------------------------------------------------------------------------------------------- |
| Tutor membatalkan penugasan               | Sesi kosong, murid kecewa            | Riwayat pembatalan, status penugasan, alur pergantian tutor, rekomendasi tutor pengganti     |
| Tutor tidak hadir                         | Layanan terganggu, honor tidak jelas | Status kehadiran, sesi tidak hadir, kebijakan honor, riwayat kedisiplinan tutor              |
| Jadwal murid dan tutor bentrok            | Sesi gagal                           | Deteksi konflik otomatis dan peringatan ketersediaan                                         |
| Sulit mencari tutor pengganti             | Layanan terhenti                     | Pencarian berbasis kompetensi, area, ketersediaan, dan beban mengajar                        |
| Pembayaran orang tua terlambat            | Arus kas terganggu                   | Jatuh tempo, status cicilan, aging piutang, daftar penagihan                                 |
| Perselisihan perhitungan honor            | Kepercayaan tutor turun              | Tarif dan honor yang ditetapkan saat pembuatan jadwal, rincian per sesi, rekap terkunci                         |
| Data hilang atau perangkat rusak          | Operasional lumpuh                   | Backup CSV terjadwal, validasi restore, peringatan backup                                    |

---

## 13. Teknologi dan Arsitektur

**Rekomendasi stack Android:**

- **Kotlin** dengan **Jetpack Compose** untuk antarmuka.
- **Room/SQLite** untuk database lokal dengan foreign key dan transaksi.
- **MVVM** dengan repository dan use case untuk logika bisnis.
- **WorkManager** untuk pengingat backup, tagihan jatuh tempo, dan sesi hari ini.
- **Storage Access Framework (SAF)** untuk export-import CSV tanpa izin penyimpanan yang berlebihan.
- **DataStore** untuk preferensi aplikasi.

**Prinsip teknis:**

- Tanpa server, tanpa izin internet, dan tanpa API eksternal.
- Semua nominal disimpan sebagai integer Rupiah.
- Tanggal disimpan dalam format ISO 8601; tampilan disesuaikan locale Indonesia.
- ID transaksi menggunakan format yang mudah dibaca, misalnya `MUR-0001`, `TUT-0001`, `INV-2026-0001`.
- Semua operasi yang mengubah tagihan dan honor dijalankan dalam transaksi database.
- Logika perhitungan honor dan margin diuji dengan unit test.
- Validasi import diuji dengan file valid, duplikat, relasi rusak, dan versi lama.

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
- Seluruh sesi memiliki status kehadiran dan verifikasi yang jelas.
- Tidak ada sesi yang ditagih lebih dari sekali.
- Tidak ada sesi yang dihitung honor lebih dari sekali.
- Piutang orang tua dan honor terutang dapat dilihat kapan saja.
- Margin per sesi, per murid, per mapel, dan per tutor dapat dihitung.
- Laporan laba rugi sederhana tersedia setiap bulan.
- Jadwal bentrok dapat dideteksi sebelum sesi disimpan.
- Export CSV menghasilkan backup lengkap dan import dapat memulihkannya.
- Aplikasi tetap dapat digunakan tanpa koneksi internet.

---

## Catatan

Repository ini saat ini berisi dokumentasi rencana produk. README ini menjadi acuan utama rencana aplikasi; dokumen pendukung merinci alur jadwal, pain point, dan model margin per sesi. Konsep paket les prabayar sengaja tidak dipakai karena bukan kebutuhan inti model bisnis; penagihan dilakukan per sesi, mingguan, bulanan, atau manual. Jika terdapat perbedaan status atau istilah dengan dokumen pendukung, README ini adalah versi rencana terbaru. Implementasi dimulai dari **Fase 1 (MVP)** dengan fokus pada operasional inti, pencatatan keuangan dua arah, dan backup CSV yang dapat diandalkan.
