# Pain Point Target User — lespri

> Dokumen ini mendaftar **pain point target user yang diselesaikan aplikasi lespri** dan disiapkan sebagai bahan konten promosi: satu pain point dapat dijadikan satu konten pendek, carousel, landing page, atau skrip video.
>
> Dokumen ini **bukan pengganti dokumentasi fitur**. Sumber kebenaran fitur tetap [README.md](README.md), sedangkan bahasa pengguna dan batasan fitur mengacu pada [FAQ.md](FAQ.md). Jika ada perbedaan, README.md yang berlaku.
>
> **Pemeliharaan:** setiap perubahan pada aplikasi (fitur, menu, alur, aturan, teks tombol, atau batasan) wajib meninjau ulang dokumen ini dan bukti visual di [screenshots/](screenshots/) pada commit yang sama. Setiap perubahan pada daftar ini—termasuk tambah, ubah, atau hapus pain point—wajib mencocokkan layar/state yang disyaratkan dengan README folder dan screenshot terkait; perbarui atau ambil ulang screenshot bila bukti visual berubah atau tidak lagi sesuai. Untuk setiap pain point baru, buat folder `screenshots/PP-nn/` baru dengan README dan screenshot PNG aktual untuk layar/state yang disyaratkan, lalu perbarui indeks serta inventaris di [DOKUMENTASI_SCREENSHOT.md](DOKUMENTASI_SCREENSHOT.md) dan [screenshots/README.md](screenshots/README.md). Penambahan belum lengkap sebelum bukti screenshot tersebut tersedia.
>
> **Versi dokumen:** 1.5 · **Terakhir diperbarui:** 27 Desember 2026 · **Berlaku untuk:** aplikasi lespri MVP
>
> **Catatan tinjauan 27 Desember 2026:** GAP-06 (kehadiran Izin/Sakit/Alpa dan ringkasan kehadiran murid) serta GAP-10 (cuti sementara murid dengan tanggal kembali, pengingat Dashboard, dan pengaktifan ulang jadwal) sudah tersedia di aplikasi. Klaim pain point terkait sudah didukung fitur; workaround manual tidak dicatat sebagai fitur.

---

## 1. Target User

**Pengguna aplikasi:** pengelola/owner les privat atau bimbel rumahan yang merangkap admin, bendahara, dan koordinator tutor. Skala referensi: puluhan tutor freelance dan puluhan hingga ratusan murid, dengan segmen SD–SMA, persiapan ujian/beasiswa, serta CPNS/PPPK.

**Konteks kerja:**

- Bekerja dari ponsel Android, sering di sela kesibukan.
- Tidak selalu memiliki admin khusus atau koneksi internet stabil.
- Menjadi satu-satunya orang yang mencatat jadwal, presensi, tagihan, pembayaran murid, honor tutor, dan backup data.
- Ingin tahu apa yang harus dikerjakan hari ini, siapa yang belum membayar, honor siapa yang belum dibayar, dan berapa margin tiap pertemuan.

**Bukan pengguna aplikasi:** murid, orang tua/wali, dan tutor. Mereka tidak memiliki akun di lespri; interaksi dengan mereka dilakukan pengelola melalui WhatsApp atau komunikasi manual. Konten promosi tidak boleh menggambarkan tutor atau orang tua memakai aplikasi ini.

---

## 2. Cara Memakai Daftar Ini untuk Konten Promosi

1. Pilih **satu ID** untuk satu konten agar pesan tetap fokus.
2. Gunakan bagian **Pain point** sebagai hook atau kalimat pembuka.
3. Jelaskan **Solusi lespri** dengan nama menu/tombol yang persis.
4. Kutip **Bukti atau aturan** secukupnya sebagai alasan percaya, bukan sekadar klaim.
5. Gunakan **Langkah di aplikasi** sebagai panduan demo atau langkah nyata di perangkat, mulai dari navigasi menu.
6. Tutup dengan **Angle konten** dan ajakan mencoba alur terkait.
7. Gunakan **Halaman yang perlu di-screenshot** sebagai daftar layar dan state yang diambil untuk konten; ambil state yang disebut (mis. filter aktif, dialog, badge, atau banner) agar klaim terlihat di layar.
8. Baca **Batas klaim** sebelum publikasi. Jangan menambah janji yang tidak ada di README/FAQ.

---

## 3. Indeks Pain Point

| ID | Kategori | Pain point | Solusi singkat |
|---|---|---|---|
| PP-01 | Operasional harian | Data tercecer, tidak tahu prioritas hari ini | Dashboard aksi dan daftar tindak lanjut |
| PP-02 | Operasional harian | Sesi sudah lewat tetapi belum dicatat | Deteksi jadwal lewat tanpa presensi dan akses isi presensi |
| PP-03 | Operasional harian | Jadwal bentrok dan tutor tidak tersedia | Validasi konflik dan ketersediaan tutor |
| PP-04 | Operasional harian | Cari tutor pengganti lambat | Kompetensi, ketersediaan, domisili, dan Tetapkan |
| PP-05 | Operasional harian | Tutor lupa jadwal atau lupa lapor absen | Pengingat lokal dan tautan Chat tutor |
| PP-06 | Jadwal dan sesi | Tarif/honor berubah mengacaukan tagihan lama | Snapshot Presensi |
| PP-07 | Jadwal dan sesi | Salah input presensi | Ubah/hapus Presensi selama belum dirujuk transaksi |
| PP-08 | Jadwal dan sesi | Sesi libur atau tidak terselenggara | Cukup tanpa presensi; tidak ditagih dan tanpa honor |
| PP-09 | Jadwal dan sesi | Murid berhenti les | Nonaktifkan murid dan cascading jadwal |
| PP-10 | Jadwal dan sesi | Tutor berhenti atau nonaktif | Deassign otomatis jadwal dan pembatalan pengingat |
| PP-11 | Penagihan | Lupa atau malas menagih sesi terlaksana | Buat Tagihan dari Presensi |
| PP-12 | Penagihan | Tidak tahu siapa yang menunggak | Dashboard piutang dan filter tagihan belum lunas |
| PP-13 | Penagihan | Pembayaran bertahap atau cicilan | Pembayaran sebagian dan status otomatis |
| PP-14 | Penagihan | Salah input pembayaran dan takut riwayat hilang | Record pembayaran koreksi tanpa hapus |
| PP-15 | Penagihan | Mengetik ulang pesan tagihan dan konfirmasi | Template Pesan WhatsApp dan tautan `wa.me` |
| PP-16 | Honor dan margin | Rekap honor banyak tutor manual dan rawan dobel | Honor Tutor per sesi dan pencegahan bayar ganda |
| PP-17 | Honor dan margin | Sengketa honor saat tutor pengganti mengajar | Snapshot tutor pada Presensi |
| PP-18 | Honor dan margin | Honor Rp0, kurang/lebih bayar, salah input honor | Honor 0, koreksi honor, dan selisih bayar |
| PP-19 | Honor dan margin | Tutor menanyakan konfirmasi honor | Kirim konfirmasi honor WA |
| PP-20 | Honor dan margin | Margin per pertemuan tidak terlihat | Ringkasan margin di detail jadwal |
| PP-21 | Data dan kepercayaan | Takut data hilang saat HP rusak atau ganti perangkat | Backup ZIP berisi CSV per entitas dan pengingat backup |
| PP-22 | Data dan kepercayaan | Tidak selalu online dan data sensitif | Offline-first, data lokal, tanpa akun |
| PP-23 | Data dan kepercayaan | Bingung cara memakai aplikasi | Bantuan dan FAQ lokal |

---

## 4. Detail Pain Point

### A. Operasional Harian dan Prioritas

#### PP-01 — Data tercecer, tidak tahu prioritas hari ini

- **Momen:** Pagi atau sore sibuk; pengelola harus mengecek jadwal, buku catatan, spreadsheet, dan chat untuk mengetahui apa yang belum beres.
- **Pain point:** "Data ada di banyak tempat. Saya tidak tahu hari ini harus mengerjakan apa dulu."
- **Solusi lespri:** Dashboard aksi menampilkan **Aksi Cepat**, **Jadwal hari ini**, angka **Perlu Dikerjakan** (presensi belum ditagih, tagihan belum lunas, honor tutor belum dibayar, jadwal aktif tanpa tutor, murid aktif tanpa jadwal), serta peringatan dasar. Semua bagian berupa accordion dengan ringkasan di header sehingga outline Dashboard terlihat sejak awal; **Aksi Cepat** (paling atas) terbuka default.
- **Langkah di aplikasi:** 1) Buka aplikasi dan pilih tab **Dashboard**; **Aksi Cepat** terbuka sementara **Jadwal Hari Ini**, **Perlu Dikerjakan**, dan **Peringatan** tampil sebagai outline accordion. 2) Ketuk header **Perlu Dikerjakan** untuk membukanya (bagian lain otomatis menutup), lalu tekan **Kelola** pada baris yang ingin dibereskan (mis. **Presensi belum ditagih**, **Tagihan belum lunas**, **Honor tutor belum dibayar**, **Jadwal Aktif tanpa tutor**, **Murid Aktif tanpa jadwal**). 3) Halaman tujuan terbuka dengan filter awal dan banner tujuan; selesaikan aksi di halaman itu. 4) Kembali ke **Dashboard** untuk melihat angka terbaru. Untuk data kosong, gunakan **Aksi Cepat** (mis. **Tambah Murid**, **Tambah Tutor**, **Pulihkan dari Backup**, **Backup Data**).
- **Bukti atau aturan:** Setiap angka menaut ke halaman kerja dengan filter awal yang sesuai, dan aksi di halaman tersebut menghitung ulang angka Dashboard. Tombol Aksi Cepat hanya tampil bila kondisinya relevan. Dashboard memakai accordion eksklusif (hanya satu bagian terbuka) dengan **Aksi Cepat** sebagai accordion pertama yang terbuka default; header tertutup tetap menampilkan ringkasan.
- **Angle konten:** "Buka satu aplikasi, langsung tahu apa yang harus dibereskan hari ini."
- **Batas klaim:** Dashboard adalah layar aksi, bukan laporan analitik. Tidak menampilkan grafik omzet, arus kas, atau laba-rugi bulanan.
- **Halaman yang perlu di-screenshot:** **Dashboard** penuh dari atas (accordion **Aksi Cepat** terbuka dengan tombolnya, serta header tertutup **Jadwal Hari Ini**, **Perlu Dikerjakan**, dan **Peringatan** dengan ringkasan masing-masing); salah satu bagian terbuka selain Aksi Cepat untuk memperlihatkan perilaku accordion; salah satu halaman tujuan dari tombol **Kelola**, mis. **Keuangan → Tagihan Murid** dengan banner **Dari Dashboard: Keuangan → Tagihan Murid** dan filter awal **Belum Lunas**; opsional **Dashboard** kondisi database kosong dengan kartu **Belum ada data?**.

#### PP-02 — Sesi sudah lewat tetapi belum ditutup atau dicatat

- **Momen:** Sesi hari ini sudah selesai, tetapi pengelola lupa mengisi presensi atau lupa menonaktifkan jadwal yang bermasalah.
- **Pain point:** "Saya baru sadar sesi minggu lalu belum tercatat setelah menghitung tagihan."
- **Solusi lespri:** Dashboard menampilkan daftar jadwal hari ini dan peringatan untuk jadwal Aktif yang kemunculannya sudah lewat tetapi belum memiliki presensi. Pengelola dapat langsung membuka aksi isi presensi atau menonaktifkan jadwal.
- **Langkah di aplikasi:** 1) Buka tab **Dashboard** → bagian **Jadwal hari ini**. 2) Setelah sesi berakhir, tekan **Isi Presensi** pada baris jadwal (badge **Terlewat** membantu menandai sesi lewat tanpa presensi). 3) Periksa snapshot, isi jam aktual dan **Catatan**, lalu tekan **Simpan Presensi**. 4) Jika sesi tidak jadi berlangsung, tekan **Nonaktifkan** pada baris atau buka **Jadwal** → pilih jadwal → **Nonaktifkan**. Alternatif: tab **Jadwal** → buka jadwal → **Isi Presensi**.
- **Bukti atau aturan:** Presensi hanya dapat diisi setelah jam selesai sesi terlewati dan hanya untuk jadwal Aktif. Jadwal Nonaktif tidak dapat diisi presensi baru.
- **Angle konten:** "Jangan biarkan sesi terlaksana hilang dari catatan."
- **Batas klaim:** Sesi yang tidak terselenggara ditandai **Libur** atau **Batal** lewat **Atur Pengecualian** (atau **Pindah** bila ada sesi pengganti), sedangkan murid tidak hadir saat jadwal berjalan dicatat dengan status **Izin**, **Sakit**, atau **Alpa**.
- **Halaman yang perlu di-screenshot:** **Dashboard** → **Jadwal Hari Ini** dengan badge **Terlewat** dan tombol **Catat Kehadiran** (serta badge **Sedang berlangsung** bila ada); form **Kehadiran** dengan **Data Sesi (diambil otomatis dari Jadwal)** terisi; dialog **Nonaktifkan jadwal?** dari tombol **Nonaktifkan**; detail jadwal dengan tombol **Catat Kehadiran [tanggal]** dan bagian **Presensi dan Catatan Pertemuan**.

#### PP-03 — Jadwal bentrok dan tutor tidak tersedia

- **Momen:** Pengelola membuat atau mengubah jadwal rutin, lalu ada tutor atau murid yang sudah memiliki jadwal di jam yang sama.
- **Pain point:** "Bentrok baru ketahuan setelah tutor sudah dijadwalkan, lalu harus minta maaf ke murid."
- **Solusi lespri:** Form Jadwal memeriksa konflik jadwal tutor dan murid, serta ketersediaan tutor. Semua tutor tampil; yang cocok paling atas, yang tidak cocok menampilkan alasan pertama sesuai urutan status, kompetensi, ketersediaan, jadwal.
- **Langkah di aplikasi:** 1) Buka tab **Jadwal** → tekan tombol bulat **+** (atau **Buat Jadwal** dari detail murid). 2) Isi **Murid**, **Mata pelajaran**, **Hari**, **Jam mulai**, **Jam selesai**, **Tarif murid**, dan **Honor tutor**. 3) Tekan tombol **Tutor: ...** → dialog **Pilih Tutor** menampilkan semua tutor; pilih yang cocok di bagian atas, tutor yang tidak cocok tampil nonaktif dengan alasan. 4) Tekan **Simpan**. Bila bentrok atau tutor tidak cocok, simpan ditolak dengan pesan; ubah hari/jam, pilih tutor lain, atau nonaktifkan salah satu jadwal. Untuk jadwal lama, buka **Jadwal** → pilih jadwal → **Ubah**.
- **Bukti atau aturan:** Tutor wajib memiliki slot ketersediaan yang mencakup hari dan jam jadwal. Perubahan hari/jam yang membuat tutor tidak lagi tersedia ditolak dengan pesan yang jelas. Konflik jadwal dan ketidakcocokan ketersediaan sama-sama tidak dapat di-override; simpan ditolak dan pengelola harus mengubah waktu, memilih tutor lain, atau menonaktifkan salah satu jadwal.
- **Angle konten:** "Ketahui bentrok jadwal sebelum jadwal disimpan."
- **Batas klaim:** Jadwal adalah pola rutin mingguan (hari + jam), bukan kalender satu tanggal atau jadwal ad-hoc. Konflik jadwal tidak dapat di-override secara diam-diam.
- **Halaman yang perlu di-screenshot:** form **Tambah Jadwal**/**Ubah Jadwal** dengan field wajib dan chip hari; dialog **Pilih Tutor** yang menampilkan tutor cocok di atas serta tutor nonaktif lengkap dengan alasannya; pesan penolakan simpan berupa snackbar bentrok/tutor tidak tersedia atau **AlertBanner** **"Jadwal belum disimpan"** pada form batch; detail jadwal setelah jadwal tersimpan.

#### PP-04 — Cari tutor pengganti lambat

- **Momen:** Tutor berhalangan jangka panjang atau mengundurkan diri; pengelola harus cepat mencari tutor yang kompeten, dekat, dan punya slot kosong.
- **Pain point:** "Saya harus mengingat-ingat siapa yang bisa mengajar mapel ini, di jenjang ini, dan jam ini."
- **Solusi lespri:** Data tutor menyimpan kompetensi (mapel + jenjang), ketersediaan mingguan, dan domisili. Detail tutor memiliki tabel **Jadwal yang Cocok** berisi jadwal yang memenuhi syarat, lengkap dengan alasan kecocokan, skor, dan tombol **Tetapkan**.
- **Langkah di aplikasi:** 1) Siapkan data tutor: tab **Tutor** → buka tutor → **Tambah Kompetensi** (pilih mapel dan jenjang → **Simpan**) dan **Tambah Ketersediaan** (pilih hari, jam mulai, jam selesai → **Simpan**). 2) Masih di detail tutor, gulir ke **Jadwal yang Cocok**. 3) Pilih jadwal yang sesuai → tekan **Tetapkan** → konfirmasi **Tetapkan**. Jika detail jadwal belum punya tutor, alternatifnya dari **Dashboard** → **Jadwal Aktif tanpa tutor** → **Kelola** → **Atur Tutor** → pilih tutor → **Simpan**.
- **Bukti atau aturan:** Jadwal hanya masuk tabel bila tutor aktif, kompetensinya cocok dengan mapel dan jenjang murid, slot ketersediaan mencakup jam jadwal, tidak bentrok dengan jadwal tutor lain, dan jadwal aktif tanpa tutor. Skor dasar 100 ditambah 20 bila domisili tutor cocok secara teks dengan alamat/lokasi. Syarat diperiksa ulang saat menetapkan tutor.
- **Angle konten:** "Cari tutor pengganti dari ponsel, bukan dari ingatan."
- **Batas klaim:** Kecocokan domisili memakai kemiripan teks, bukan peta atau radius jarak. Menetapkan tutor mengisi tutor pada jadwal untuk kemunculan berikutnya; untuk satu pertemuan gunakan **Pindah** dengan **Tutor pengganti**.
- **Halaman yang perlu di-screenshot:** detail tutor dengan kartu **Kompetensi**, **Ketersediaan**, dan **Jadwal yang Cocok** (menampilkan alasan, **Skor**, tanggal berikutnya, tombol **Tetapkan**); dialog **Tetapkan tutor?**; dialog **Tambah Kompetensi**/**Tambah Ketersediaan**; **Dashboard** → **Jadwal Aktif tanpa tutor** → **Kelola** yang membuka tab **Jadwal** dengan banner **Filter awal dari Dashboard** dan tombol **Atur Tutor**.

#### PP-05 — Tutor lupa jadwal atau lupa lapor absen

- **Momen:** Pengelola harus mengingatkan tutor satu per satu sebelum sesi dan menagih laporan setelah sesi selesai.
- **Pain point:** "Tutor sering lupa jadwal sore atau lupa mengabari setelah mengajar."
- **Solusi lespri:** Pengingat lokal otomatis 30 menit sebelum jam mulai dan saat sesi selesai untuk setiap kemunculan jadwal Aktif yang memiliki tutor dan nomor WhatsApp valid. Notifikasi menyediakan aksi **Chat tutor** ke WhatsApp dengan pesan yang sudah dirender. Dashboard juga memiliki tombol **Kirim pengingat WA** untuk mengirim ulang manual.
- **Langkah di aplikasi:** 1) Pastikan jadwal **Aktif** punya tutor dengan nomor valid: tab **Jadwal** → buka jadwal, atau tab **Tutor** → buka tutor → isi **Telepon**. 2) Tunggu notifikasi pengingat; tekan aksi **Chat tutor** di notifikasi. 3) Untuk mengirim ulang manual: tab **Dashboard** → **Jadwal hari ini** → **Kirim pengingat WA**. 4) Ubah isi pesan: menu **⋮** → **Pesan WhatsApp** → pilih template → ubah teks → **Simpan**. 5) Lihat waktu pengingat berikutnya di tab **Jadwal** → buka jadwal.
- **Bukti atau aturan:** Pengingat dijadwalkan dengan WorkManager one-shot bernama unik sehingga tidak ganda saat aplikasi dibuka ulang, reboot, atau jadwal diubah. Template pesan dapat diatur di menu **Pesan WhatsApp**.
- **Angle konten:** "Tutor dapat pengingat; pengelola tidak perlu chat satu per satu."
- **Batas klaim:** Aplikasi tidak mengirim WhatsApp otomatis; pengelola menekan aksi Chat tutor lalu mengirim dari WhatsApp. Notifikasi membutuhkan izin notifikasi Android dan dapat tertunda oleh penghemat daya atau tidak muncul bila aplikasi di-force-stop.
- **Halaman yang perlu di-screenshot:** notifikasi Android pengingat lokal (isi pesan dan aksi **Chat tutor**); **Dashboard** → **Jadwal Hari Ini** dengan tombol **Kirim pengingat WA**; detail jadwal bagian **Pengingat berikutnya** atau banner **Pengingat WhatsApp tidak dijadwalkan: ...** untuk tutor/nomor tidak valid; menu **⋮** → **Pesan WhatsApp** dengan template **Pengingat 30 menit sebelum sesi** dan **Pengingat saat sesi selesai** beserta **Pratinjau**.

### B. Jadwal, Perubahan, dan Sesi

#### PP-06 — Tarif atau honor berubah dan mengacaukan tagihan lama

- **Momen:** Tarif les dinaikkan atau honor tutor diganti di tengah bulan; riwayat sesi yang sudah terjadi harus tetap memakai nilai saat sesi itu.
- **Pain point:** "Kalau tarif diubah, takut tagihan dan honor sesi minggu lalu ikut berubah."
- **Solusi lespri:** Tarif murid dan honor tutor ditetapkan saat membuat jadwal. Saat presensi disimpan, murid, mapel, tutor, tarif murid, dan honor tutor dicatat sebagai **snapshot** pada record Presensi.
- **Langkah di aplikasi:** 1) Tarif awal: tab **Jadwal** → **+** → isi **Tarif murid** dan **Honor tutor** → **Simpan**. 2) Setelah sesi berakhir: tab **Jadwal** → buka jadwal → **Isi Presensi** (atau **Dashboard** → **Jadwal hari ini** → **Isi Presensi**) → **Simpan Presensi**. 3) Bulan berikutnya ubah tarif lewat tab **Jadwal** → buka jadwal → **Ubah** → ubah **Tarif murid**/**Honor tutor** → **Simpan**. Presensi dan tagihan lama tetap memakai snapshot lamanya.
- **Bukti atau aturan:** Tagihan dan honor dihitung dari snapshot Presensi, bukan nilai jadwal saat ini. Perubahan jadwal setelah presensi tersimpan hanya memengaruhi kemunculan berikutnya.
- **Angle konten:** "Naikkan tarif bulan depan tanpa mengacaukan tagihan bulan lalu."
- **Batas klaim:** Snapshot tidak dapat diubah lewat form koreksi presensi. Jika snapshot salah karena jadwal salah, hapus Presensi selama belum dirujuk transaksi, perbaiki jadwal, lalu isi ulang.
- **Halaman yang perlu di-screenshot:** form **Ubah Jadwal** dengan **Tarif murid**/**Honor tutor** yang sudah diubah; form **Isi Presensi** dengan **Data Sesi (diambil otomatis dari Jadwal)**; detail jadwal bagian **Presensi dan Catatan Pertemuan** yang menampilkan tarif/honor snapshot lama; opsional **Detail Tagihan** dan detail tutor bagian **Riwayat Honor** yang memakai nilai snapshot lama.

#### PP-07 — Salah input presensi

- **Momen:** Salah mengetik jam aktual atau catatan pertemuan setelah presensi disimpan.
- **Pain point:** "Salah catat presensi, tetapi sudah terlanjur tersimpan."
- **Solusi lespri:** Presensi yang belum masuk tagihan dan belum dibayar honor dapat diubah (jam aktual dan catatan) atau dihapus lalu diisi ulang. Setelah masuk tagihan atau pembayaran honor, Presensi terkunci.
- **Langkah di aplikasi:** 1) Buka tab **Jadwal** → pilih jadwal → bagian **Presensi dan Catatan Pertemuan**. 2) Ketuk baris presensi yang salah → ubah jam aktual atau **Catatan** → **Simpan Perubahan**. 3) Bila perlu hapus lalu isi ulang: di form yang sama tekan **Hapus Presensi** → konfirmasi; kembali ke detail jadwal → **Isi Presensi** → **Simpan Presensi**. 4) Jika sudah terkunci, koreksi sisi tagihan lewat **Keuangan** → **Tagihan Murid** → buka tagihan → **Catat Pembayaran** dengan nominal negatif, atau koreksi sisi honor lewat tab **Tutor** → buka tutor → riwayat honor → **Catat pembayaran koreksi honor**.
- **Bukti atau aturan:** Hapus Presensi adalah koreksi salah input, bukan pembatalan sesi. Koreksi keuangan setelah Presensi terkunci dilakukan lewat **pembayaran koreksi** (tagihan, berupa **Catat Pembayaran** bernominal negatif) atau **pembayaran koreksi honor**.
- **Angle konten:** "Salah catat masih bisa dibetulkan sebelum masuk transaksi; setelah masuk, jejaknya terkunci."
- **Batas klaim:** Presensi yang sudah dirujuk tagihan atau honor tidak dapat diubah atau dihapus. Tidak ada status batal atau tidak hadir.
- **Halaman yang perlu di-screenshot:** detail jadwal bagian **Presensi dan Catatan Pertemuan**; form presensi yang bisa diubah dengan tombol **Simpan Perubahan** dan **Hapus Presensi**; dialog **Hapus presensi?**; form presensi terkunci dengan banner **Presensi ini sudah dipakai di tagihan atau pembayaran honor, jadi tidak bisa diubah...** dan teks **Data ini tidak bisa diubah.**; untuk koreksi setelah terkunci: **Detail Tagihan** dengan dialog **Catat Pembayaran** bernominal negatif, dan detail tutor bagian **Riwayat Honor** dengan **Catat pembayaran koreksi honor**.

#### PP-08 — Sesi libur, ujian sekolah, atau tidak terselenggara

- **Momen:** Murid libur, sekolah ujian, atau sesi minggu ini tidak jadi berlangsung.
- **Pain point:** "Bingung cara membatalkan satu tanggal tanpa merusak jadwal mingguan."
- **Solusi lespri:** Tandai satu tanggal **Libur** atau **Batal** lewat **Pengecualian**; kemunculan itu hilang dari Dashboard, tidak diingatkan, tidak ditagih, dan tidak dihitung honor, sementara pola mingguan tidak berubah. Untuk sesi yang perlu diganti, pilih **Pindah** dan isi tanggal/jam pengganti (opsional tutor, tarif, honor, lokasi pengganti). **Libur Rentang Tanggal** meliburkan banyak tanggal sekaligus, dengan filter Tutor untuk meliburkan semua kelas satu tutor.
- **Langkah di aplikasi:** 1) Tab **Jadwal** → buka jadwal → **Atur Pengecualian** → pilih tanggal → pilih **Libur**, **Batal**, atau **Pindah** → **Simpan**. 2) Untuk libur beberapa hari: tab **Jadwal** → **Libur Rentang Tanggal** → pilih rentang → **Semua Jadwal Aktif** atau **Pilih Sebagian** + **Filter Tutor** → **Simpan**. 3) Untuk sesi pengganti: buka kartu **Sesi Pengganti** di Dashboard/daftar Jadwal setelah jam pengganti selesai → **Isi Presensi**. 4) Untuk menghentikan pola seterusnya: **Nonaktifkan** atau **Ubah** jadwal.
- **Bukti atau aturan:** Pengecualian disimpan per `jadwal_id` + `tanggal` dan tidak mengubah pola; pengingat tanggal Libur/Batal dibatalkan dan pengingat Pindah memakai jam pengganti; tanggal asal tidak menghasilkan tagihan/honor; sesi pengganti memakai `sesi_key` terpisah sehingga rapel di hari pola yang sama tersimpan terpisah.
- **Angle konten:** "Libur seminggu? Tandai Libur, minggu depan jadwal tetap jalan. Mau pindah? Tinggal Pindah."
- **Batas klaim:** Tidak ada status izin/sakit/alpa per pertemuan dan tidak ada jadwal berulang lebih dari sekali; pengecualian hanya untuk satu tanggal (atau rentang Libur) pada jadwal yang sudah ada. Pengingat tanggal Libur/Batal tidak muncul; pengingat pengganti mengikuti jam pengganti.
- **Halaman yang perlu di-screenshot:** detail jadwal status **Aktif** dengan bagian **Pengecualian & Sesi Pengganti** dan tombol **Atur Pengecualian** (perlu diambil ulang); form **Atur Pengecualian** (jenis Libur/Batal/Pindah, **Pengaturan Pengganti**); layar **Libur Rentang Tanggal** dengan **Filter Tutor**; Dashboard dengan kartu **Sesi Pengganti**; detail jadwal status **Nonaktif** dengan tombol **Aktifkan**; **Keuangan → Buat Tagihan** yang hanya menampilkan sesi berpresensi (sesi libur tidak muncul).

#### PP-09 — Murid berhenti les

- **Momen:** Murid berhenti les, tetapi jadwal lamanya masih muncul di agenda.
- **Pain point:** "Murid sudah berhenti, jadwalnya masih mengganggu daftar dan pengingat."
- **Solusi lespri:** Nonaktifkan murid. Semua jadwal milik murid ikut berstatus Nonaktif, murid tidak muncul di pemilih jadwal, dan tidak dapat dibuatkan jadwal baru. Riwayat jadwal dan presensi tetap tersedia.
- **Langkah di aplikasi:** 1) Buka tab **Murid**. 2) Cari dan ketuk nama murid → halaman detail murid. 3) Tekan **Nonaktifkan** → konfirmasi. Semua jadwal murid ikut **Nonaktif**. 4) Bila murid kembali les: buka detail murid → **Aktifkan**, lalu tab **Jadwal** → buka jadwal lama → **Aktifkan** (jadwal tidak aktif otomatis).
- **Bukti atau aturan:** Saat murid diaktifkan kembali, jadwal tidak otomatis aktif; jadwal dapat diaktifkan manual selama murid Aktif. Status murid diubah lewat aksi eksplisit, bukan field status di form.
- **Angle konten:** "Murid berhenti, agenda langsung bersih tanpa menghapus riwayat."
- **Batas klaim:** Tidak ada pemindahan otomatis ke tutor lain dan jadwal tidak otomatis aktif kembali saat murid diaktifkan.
- **Halaman yang perlu di-screenshot:** detail murid **Aktif** dengan tombol **Nonaktifkan**; dialog **Nonaktifkan murid?**; detail murid status **Nonaktif** dengan tombol **Aktifkan** dan daftar jadwal berstatus **Nonaktif**; tab **Murid** dengan filter **Status: Nonaktif**; detail jadwal murid dengan tombol **Aktifkan**.

#### PP-10 — Tutor berhenti atau nonaktif

- **Momen:** Tutor berhenti mendadak; jadwal-jadwalnya masih tercatat atas namanya dan pengingatnya masih berjalan.
- **Pain point:** "Tutor resign, tetapi saya harus satu per satu melepas jadwalnya."
- **Solusi lespri:** Nonaktifkan tutor. Semua jadwal miliknya otomatis dilepas (`tutor_id` dikosongkan) tanpa mengubah status jadwal, dan seluruh pengingat jadwal tersebut dibatalkan. Tutor Nonaktif tidak muncul di pemilih maupun rekomendasi.
- **Langkah di aplikasi:** 1) Buka tab **Tutor** → ketuk nama tutor → halaman detail tutor. 2) Tekan **Nonaktifkan** → konfirmasi. 3) Jadwal tutor kini tampil **Belum ada tutor**; dari **Dashboard** → **Jadwal Aktif tanpa tutor** → **Kelola**, atau tab **Jadwal** dengan filter **Tutor: Belum ada tutor** → **Atur Tutor** → pilih tutor pengganti → **Simpan**. 4) Riwayat honor tetap dilihat di detail tutor lama.
- **Bukti atau aturan:** Jadwal yang dilepas tampil sebagai **Belum ada tutor** dan dihitung di Dashboard pada angka **Jadwal Aktif tanpa tutor**. Riwayat jadwal dan honor tutor tetap tersimpan.
- **Angle konten:** "Tutor resign? Semua jadwalnya langsung dilepas, riwayatnya tetap aman."
- **Batas klaim:** Aplikasi tidak memilih tutor pengganti otomatis; pengelola tetap memilih tutor. Perubahan tutor pada jadwal berlaku untuk kemunculan berikutnya, bukan mengubah Presensi lampau.
- **Halaman yang perlu di-screenshot:** detail tutor **Aktif** dengan tombol **Nonaktifkan**; dialog **Nonaktifkan tutor?**; detail tutor **Nonaktif** dengan **Jadwal yang Cocok** berisi **"Tutor Nonaktif tidak memiliki rekomendasi."** dan **Riwayat Honor** tetap tampil; **Dashboard** → **Jadwal Aktif tanpa tutor** → **Kelola** yang membuka tab **Jadwal** dengan banner filter dan tombol **Atur Tutor**; detail jadwal dengan tutor **Belum ada tutor** dan banner pengingat tidak dijadwalkan.

### C. Penagihan dan Pembayaran Murid

#### PP-11 — Lupa atau malas menagih sesi yang sudah terlaksana

- **Momen:** Akhir bulan; pengelola harus mencocokkan sesi mana yang sudah ditagih dan belum.
- **Pain point:** "Sesi sudah berjalan, tetapi lupa mana yang belum ditagihkan ke orang tua."
- **Solusi lespri:** **Keuangan → Buat Tagihan** menampilkan record Presensi yang belum ditagih. Pengelola memilih murid (atau semua murid dari Dashboard), mengatur filter tanggal opsional, mencentang sesi, lalu menerbitkan tagihan.
- **Langkah di aplikasi:** 1) Buka tab **Keuangan** → sub-tab **Buat Tagihan** (atau **Dashboard** → **Presensi belum ditagih** → **Kelola**). 2) Pilih **Murid** lewat pemilih (opsional atur **Sejak** dan **Hingga**). 3) Centang sesi yang akan ditagih, atau tekan **Pilih semua** pada kelompok murid aktif; isi **Catatan** bila perlu. 4) Tekan **Terbitkan Tagihan**. Setelah terbit, pilih **Lanjut ke murid berikutnya** atau **Selesai**.
- **Bukti atau aturan:** Total tagihan dihitung dari snapshot tarif pada Presensi terpilih; periode tagihan, nomor invoice, dan `created_at` dibuat otomatis. Satu Presensi hanya dapat masuk ke satu tagihan, dan sesi yang sudah ditagih hilang dari daftar Buat Tagihan.
- **Angle konten:** "Tagih dari sesi yang benar-benar terlaksana, bukan dari ingatan."
- **Batas klaim:** Tidak ada tagihan manual, paket prabayar, diskon, jatuh tempo, atau penyesuaian. Satu tagihan hanya untuk satu murid.
- **Halaman yang perlu di-screenshot:** **Keuangan → Buat Tagihan** dengan filter **Murid**/**Sejak**/**Hingga**, sesi belum ditagih tercentang, dan kartu **Ringkasan Tagihan**; dialog **Tagihan diterbitkan** (tombol **Lanjut ke murid berikutnya**/**Selesai**); **Dashboard** → **Presensi belum ditagih** → **Kelola** yang membuka **Buat Tagihan** dengan banner **Dari Dashboard: Keuangan → Buat Tagihan**; kondisi daftar kosong setelah sesi ditagih.

#### PP-12 — Tidak tahu siapa yang menunggak

- **Momen:** Banyak murid membayar di waktu berbeda; pengelola sulit mengetahui siapa yang belum lunas dan berapa sisanya.
- **Pain point:** "Saya tidak tahu total piutang bulan ini dan siapa saja yang perlu ditagih."
- **Solusi lespri:** Dashboard menampilkan angka **Tagihan belum lunas** (total piutang). **Keuangan → Tagihan Murid** menyediakan filter **Status bayar** (Belum Lunas, Belum Bayar, Sebagian, Lunas, Semua), filter murid, pencarian nomor invoice/nama, riwayat pembayaran, dan sisa tagihan.
- **Langkah di aplikasi:** 1) Buka tab **Keuangan** → sub-tab **Tagihan Murid** (atau **Dashboard** → **Tagihan belum lunas** → **Kelola**). 2) Pilih chip **Status bayar** (mis. **Belum Lunas**), pilih **Murid**, atau ketik di **Cari nomor invoice/nama murid**. 3) Lihat **Total sisa tagihan** di atas daftar; ketuk baris tagihan untuk detail dan riwayat pembayaran. 4) Tekan **Hapus filter** untuk kembali menampilkan semua tagihan. Untuk menagih: tekan **Kirim WA** pada baris belum lunas.
- **Bukti atau aturan:** Status bayar dihitung otomatis dari record pembayaran. Membuka angka Dashboard membawa filter **Belum Lunas**, **Semua murid**, dan pencarian kosong sehingga jumlah baris sesuai dengan angka Dashboard.
- **Angle konten:** "Buka Dashboard, langsung tahu total piutang dan siapa yang perlu diingatkan."
- **Batas klaim:** Bukan laporan aging piutang atau laporan laba-rugi. Tidak ada jatuh tempo atau pengiriman pengingat otomatis.
- **Halaman yang perlu di-screenshot:** **Dashboard** bagian **Perlu Dikerjakan** baris **Tagihan belum lunas**; **Keuangan → Tagihan Murid** dengan chip **Belum Lunas** aktif, **Ringkasan Tagihan Belum Dibayar** berisi **Total sisa tagihan** dan **Jumlah tagihan**, serta tombol **Kirim WA**; filter **Belum Bayar**/**Sebagian**/**Lunas** atau pencarian **Cari nomor invoice/nama murid**; **Detail Tagihan** dengan **Riwayat Pembayaran** dan **Ringkasan Pembayaran**.

#### PP-13 — Orang tua membayar bertahap atau cicilan

- **Momen:** Pembayaran les tidak selalu lunas sekali transfer; orang tua membayar DP lalu melunasi kemudian.
- **Pain point:** "Pembayaran cicilan membuat status tagihan dan sisa utang sulit dilacak."
- **Solusi lespri:** Catat pembayaran berulang pada tagihan yang sama. Nominal dapat kurang atau lebih dari sisa tagihan, dan status bayar otomatis mengikuti total pembayaran.
- **Langkah di aplikasi:** 1) Buka tab **Keuangan** → **Tagihan Murid** → ketuk tagihan yang belum lunas. 2) Di halaman **Detail Tagihan**, tekan **Catat Pembayaran**. 3) Isi **Nominal** (default sisa tagihan; ubah sesuai DP/cicilan), **Tanggal**, dan **Catatan** → **Simpan**. 4) Ulangi untuk pelunasan; status dan sisa tagihan diperbarui otomatis di daftar dan detail.
- **Bukti atau aturan:** Form pembayaran terisi otomatis dengan sisa tagihan. Kurang bayar membuat status tetap **Sebagian** dan sisa tagihan tetap ada; pembayaran yang menutup total membuat status **Lunas** dan sisa `Rp0`. Tanggal pembayaran bebas dan tidak mengubah status.
- **Angle konten:** "Terima DP, cicilan, dan pelunasan di satu tagihan yang sama."
- **Batas klaim:** Tidak ada payment gateway, rekonsiliasi bank otomatis, atau metode pembayaran. Pembayaran dicatat manual. Kelebihan bayar tidak dapat dikembalikan lewat aplikasi.
- **Halaman yang perlu di-screenshot:** **Detail Tagihan** status **Sebagian** dengan **Riwayat Pembayaran**; dialog **Catat Pembayaran** yang sudah terisi default sisa tagihan; **Detail Tagihan** setelah pembayaran sebagian (status **Sebagian**, **Sisa tagihan**, dan **Ringkasan Pembayaran**); **Detail Tagihan** status **Lunas** dengan sisa `Rp0`; daftar **Tagihan Murid** dengan chip **Sebagian** dan **Lunas**.

#### PP-14 — Salah input pembayaran dan takut riwayat hilang

- **Momen:** Salah mengetik nominal pembayaran atau perlu memperbaiki catatan pembayaran yang sudah dikirim ke orang tua.
- **Pain point:** "Salah input nominal, tetapi takut menghapus bukti pembayaran."
- **Solusi lespri:** Pembayaran yang sudah tercatat tidak dapat dihapus. Salah input dikoreksi lewat tombol **Catat Pembayaran** dengan nominal negatif sebagai record baru; total pembayaran, sisa tagihan, status, dan selisih bayar dihitung ulang.
- **Langkah di aplikasi:** 1) Buka tab **Keuangan** → **Tagihan Murid** → ketuk tagihan terkait. 2) Gulir ke daftar pembayaran → tekan **Catat Pembayaran**. 3) Isi **Nominal (pakai tanda minus, mis. -50000)** untuk koreksi, **Tanggal pembayaran**, dan **Catatan (opsional)** → **Simpan**. 4) Periksa kembali status, sisa, dan selisih bayar; record asli tetap ada.
- **Bukti atau aturan:** Record asli dan riwayat tetap tersimpan. Jika nominal lebih besar dari sisa tagihan, aplikasi menampilkan peringatan kelebihan bayar sebelum pembayaran disimpan. Detail tagihan menampilkan tombol **Catat Pembayaran**, teks bantuan larangan hapus, dan **Ringkasan Pembayaran** dengan **Selisih bayar**.
- **Angle konten:** "Koreksi salah input tanpa menghapus jejak uang."
- **Batas klaim:** Koreksi dicatat sebagai record baru (nominal boleh negatif/positif), bukan membatalkan kelebihan bayar yang sudah dikonfirmasi. Kelebihan bayar bersifat final dan diselesaikan manual di luar aplikasi.
- **Halaman yang perlu di-screenshot:** **Detail Tagihan** dengan **Riwayat Pembayaran** dan catatan audit larangan hapus; dialog **Catat Pembayaran** dengan label **Nominal (pakai tanda minus, mis. -50000)** terisi nominal koreksi negatif; peringatan kelebihan bayar beserta checkbox **Saya mengerti kelebihan bayar tidak bisa dikembalikan.**; **Detail Tagihan** setelah koreksi yang menampilkan record asli dan record negatif di **Riwayat Pembayaran** serta **Selisih bayar**.

#### PP-15 — Mengetik ulang pesan tagihan dan konfirmasi pembayaran

- **Momen:** Pengelola harus mengirim tagihan bulanan dan konfirmasi terima pembayaran ke banyak orang tua lewat WhatsApp.
- **Pain point:** "Setiap menagih harus mengetik ulang nama, nomor invoice, periode, dan nominal."
- **Solusi lespri:** Tombol **Kirim tagihan WA** pada tagihan dan **Kirim konfirmasi pembayaran WA** pada setiap record pembayaran membuka WhatsApp dengan pesan yang sudah dirender. Template dapat diubah, dipratinjau, dan dikembalikan ke default di menu **Pesan WhatsApp**.
- **Langkah di aplikasi:** 1) Ubah template: menu **⋮** → **Pesan WhatsApp** → pilih template (mis. **Tagihan** atau **Konfirmasi pembayaran murid**) → ubah teks → **Simpan** (atau **Simpan semua**). 2) Kirim tagihan: tab **Keuangan** → **Tagihan Murid** → ketuk tagihan → **Kirim tagihan WA** (atau tombol **Kirim WA** di baris daftar). 3) Kirim konfirmasi: di **Detail Tagihan** → bagian pembayaran → **Kirim konfirmasi pembayaran WA**. 4) Pilih kontak WhatsApp lalu kirim manual.
- **Bukti atau aturan:** Template memuat placeholder nama murid, nomor invoice, periode/tanggal, total/nominal, tanggal bayar, dan sisa tagihan. Tombol hanya aktif bila nomor WhatsApp murid valid.
- **Angle konten:** "Tinggal tekan kirim, pesan tagihan dan konfirmasi sudah rapi."
- **Batas klaim:** Aplikasi tidak mengirim pesan otomatis dan tidak melakukan broadcast massal. Pengelola tetap mengirim dari WhatsApp. Nomor tidak valid menonaktifkan tombol.
- **Halaman yang perlu di-screenshot:** menu **⋮** → **Pesan WhatsApp** dengan kartu template **Tagihan** dan **Konfirmasi pembayaran murid** (field **Template**, **Pratinjau**, **Kode yang bisa dipakai**, tombol **Simpan**/**Kembalikan ke bawaan**); **Detail Tagihan** dengan tombol **Kirim tagihan WA** dan tombol per record **Kirim konfirmasi pembayaran WA**; **Tagihan Murid** dengan tombol **Kirim WA**; banner **Nomor WhatsApp murid tidak valid. Aksi WhatsApp dinonaktifkan sampai nomor diperbaiki.** dengan tombol nonaktif; opsional layar compose WhatsApp setelah tautan `wa.me` terbuka (di luar aplikasi).

### D. Honor Tutor dan Margin

#### PP-16 — Rekap honor banyak tutor manual dan rawan dobel

- **Momen:** Akhir bulan; pengelola harus menghitung honor per sesi untuk banyak tutor dan menjawab pertanyaan "honor saya sudah dibayar belum?"
- **Pain point:** "Rekap honor per sesi rawan salah hitung dan tidak sengaja dibayar dua kali."
- **Solusi lespri:** **Keuangan → Honor Tutor** menampilkan record Presensi yang belum dibayar honor, dikelompokkan per tutor, dengan filter rentang tanggal. Pengelola mencentang sesi, total honor dihitung otomatis, lalu mencatat pembayaran honor beserta detail per sesi.
- **Langkah di aplikasi:** 1) Buka tab **Keuangan** → sub-tab **Honor Tutor** (atau **Dashboard** → **Honor tutor belum dibayar** → **Kelola**). 2) Pilih **Tutor** dan atur **Tanggal sesi awal**/**Tanggal sesi akhir** bila perlu. 3) Centang sesi atau tekan **Pilih semua** pada kelompok tutor. 4) Tekan **Bayar honor** → isi **Nominal**, tanggal bayar, dan catatan → **Simpan**. Sesi terbayar hilang dari daftar belum dibayar.
- **Bukti atau aturan:** Satu Presensi hanya boleh masuk ke satu pembayaran honor. Sesi yang sudah dibayar hilang dari daftar belum dibayar dan muncul di riwayat honor tutor. Honor dihitung dari snapshot Presensi.
- **Angle konten:** "Bayar honor per sesi, bukan tebak-tebakan rekap."
- **Batas klaim:** Tidak ada rekap payroll, bonus, potongan, atau penguncian periode. Pembayaran honor dicatat manual, bukan transfer otomatis.
- **Halaman yang perlu di-screenshot:** **Keuangan → Honor Tutor** dengan filter **Tutor**/**Tanggal sesi awal**/**Tanggal sesi akhir**, daftar sesi per tutor tercentang, dan kartu **Ringkasan Pembayaran Honor** dengan tombol **Bayar honor**; dialog **Bayar Honor** berisi **Tutor**, **Rekening**, dan total sesi terpilih; detail tutor bagian **Riwayat Honor** setelah dibayar; **Dashboard** → **Honor tutor belum dibayar** → **Kelola** dengan banner **Dari Dashboard: Keuangan → Honor Tutor**; tampilan kosong **"Tidak ada sesi terlaksana yang belum dibayar honor-nya untuk filter ini."** setelah lunas.

#### PP-17 — Sengketa honor saat tutor pengganti mengajar

- **Momen:** Tutor yang tercantum di jadwal tidak hadir, lalu tutor lain mengajar sesi tersebut.
- **Pain point:** "Tutor pengganti mengajar, tetapi honor tercatat ke tutor yang salah."
- **Solusi lespri:** Presensi menyimpan snapshot tutor yang mengajar. Honor mengikuti tutor pada snapshot Presensi, bukan tutor yang tercantum di jadwal saat ini. Perubahan tutor di jadwal hanya berlaku untuk kemunculan berikutnya.
- **Langkah di aplikasi:** 1) Untuk sesi berikutnya dengan tutor pengganti: tab **Jadwal** → buka jadwal → **Ubah** → tekan **Tutor: ...** → pilih tutor pengganti → **Simpan**. 2) Setelah sesi berakhir, isi presensi seperti biasa lewat tab **Jadwal** → buka jadwal → **Isi Presensi**; snapshot tutor yang tersimpan adalah tutor yang tertera di jadwal saat presensi dibuat. 3) Jika salah memilih tutor pada presensi yang belum masuk transaksi: tab **Jadwal** → buka jadwal → bagian **Presensi dan Catatan Pertemuan** → buka presensi → **Hapus Presensi** → perbaiki tutor jadwal → **Isi Presensi** ulang. 4) Honor dibayar di **Keuangan** → **Honor Tutor** mengikuti tutor snapshot.
- **Bukti atau aturan:** Presensi lampau, tagihan, dan honor yang sudah tercatat tidak berubah saat tutor jadwal diganti. Riwayat honor tutor menampilkan sesi yang menjadi dasar pembayaran.
- **Angle konten:** "Siapa yang benar-benar mengajar, dia yang tercatat dapat honor."
- **Batas klaim:** Tutor tidak memiliki akun dan tidak mengisi presensi sendiri. Pengelola harus mencatat Presensi dengan tutor yang benar. Tidak ada jadwal pengganti satu kali.
- **Halaman yang perlu di-screenshot:** form **Ubah Jadwal** setelah tutor diganti; detail jadwal dengan tutor baru dan bagian **Presensi dan Catatan Pertemuan** yang masih menampilkan snapshot tutor lama; form **Isi Presensi** dengan **Data Sesi (diambil otomatis dari Jadwal)**; **Keuangan → Honor Tutor** yang mengelompokkan sesi di bawah tutor snapshot; detail tutor pengganti bagian **Riwayat Honor**.

#### PP-18 — Honor Rp0, kurang/lebih bayar, dan salah input honor

- **Momen:** Ada sesi dengan honor 0, pembayaran honor kurang atau lebih, atau salah ketik nominal honor.
- **Pain point:** "Sesi honor 0 tidak bisa ditandai selesai, dan salah nominal honor takut menghapus riwayat."
- **Solusi lespri:** Sesi berhonor 0 tetap dapat dipilih dan dibayar dengan nominal **Rp0** untuk menandai sudah dibayar. Nominal boleh kurang atau lebih dari total honor sesi terpilih. Salah input dikoreksi lewat **Catat pembayaran koreksi honor** sebagai record baru.
- **Langkah di aplikasi:** 1) Bayar honor 0: tab **Keuangan** → **Honor Tutor** → centang sesi berhonor Rp0 → **Bayar honor** → isi **Nominal** `0` → **Simpan**. 2) Koreksi nominal: tab **Tutor** → buka tutor → bagian riwayat honor → pilih pembayaran → **Catat pembayaran koreksi honor** → isi **Nominal koreksi**, tanggal, catatan → **Simpan**. 3) Periksa total dan selisih bayar di detail tutor.
- **Bukti atau aturan:** Koreksi tidak menambah atau menghapus detail sesi, sehingga sesi yang sudah dibayar tidak kembali ke daftar belum dibayar. Total pembayaran dan selisih bayar honor dihitung ulang. Kelebihan bayar memunculkan konfirmasi peringatan.
- **Angle konten:** "Honor Rp0 tetap tercatat beres; salah nominal dikoreksi dengan jejak."
- **Batas klaim:** Pembayaran honor dan koreksinya tidak dapat dihapus. Kelebihan bayar honor final dan tidak dapat dikembalikan lewat aplikasi. Tidak ada metode pembayaran atau nomor referensi bank.
- **Halaman yang perlu di-screenshot:** **Keuangan → Honor Tutor** dengan sesi honor `Rp0` tercentang dan tombol **Bayar honor**; dialog **Bayar Honor** dengan **Nominal** `0`; detail tutor **Riwayat Honor** yang menampilkan pembayaran dan **Selisih**; dialog **Koreksi honor** dengan **Pembayaran sebelumnya**, field **Nominal koreksi (pakai tanda minus, mis. -50000)**, **Tanggal koreksi**, dan **Catatan alasan**; dialog **Bayar Honor** dengan peringatan kelebihan dan checkbox **Saya mengerti kelebihan bayar tidak bisa dikembalikan.**; baris **Kirim WA koreksi** setelah koreksi.

#### PP-19 — Tutor menanyakan konfirmasi honor

- **Momen:** Tutor meminta kepastian bahwa honor sudah dibayarkan, termasuk setelah ada koreksi.
- **Pain point:** "Setiap tutor tanya bukti honor, saya harus menjelaskan ulang jumlah dan periodenya."
- **Solusi lespri:** Setiap pembayaran honor memiliki tombol **Kirim konfirmasi honor WA** dan setiap record koreksi honor memiliki tombol **Kirim WA koreksi** yang membuka WhatsApp tutor dengan template terisi.
- **Langkah di aplikasi:** 1) Buka tab **Tutor** → ketuk tutor yang bersangkutan. 2) Di bagian riwayat honor, pilih baris pembayaran → tekan **Kirim konfirmasi honor WA** (untuk record koreksi: tekan **Kirim WA koreksi** di baris koreksi). 3) WhatsApp terbuka dengan pesan terisi; pilih kontak lalu kirim manual. 4) Ubah template lewat menu **⋮** → **Pesan WhatsApp** → template **Konfirmasi honor tutor** → **Simpan**.
- **Bukti atau aturan:** Placeholder mencakup nama tutor, jumlah sesi, periode, total setelah koreksi, dan tanggal bayar. Template dapat diubah di menu **Pesan WhatsApp**.
- **Angle konten:** "Konfirmasi honor siap kirim, transparan sampai total setelah koreksi."
- **Batas klaim:** Aplikasi tidak mengirim otomatis dan tidak mengubah data pembayaran saat tombol dipakai. Tidak ada pengiriman massal.
- **Halaman yang perlu di-screenshot:** detail tutor bagian **Riwayat Honor** dengan tombol **Kirim konfirmasi honor WA** dan tombol **Kirim WA koreksi** pada baris koreksi; baris koreksi **Koreksi [tanggal]: [nominal] — [catatan]**; menu **⋮** → **Pesan WhatsApp** kartu **Konfirmasi honor tutor** dengan **Pratinjau**; teks peringatan **Nomor WhatsApp tutor tidak valid...** bila nomor tidak valid.

#### PP-20 — Margin per pertemuan tidak terlihat

- **Momen:** Pengelola ingin mengetahui keuntungan tiap pertemuan dari selisih tarif murid dan honor tutor.
- **Pain point:** "Saya tidak tahu margin tiap pertemuan tanpa menghitung manual di spreadsheet."
- **Solusi lespri:** Tarif murid dan honor tutor diisi saat membuat jadwal. Detail jadwal menampilkan **Margin per pertemuan** dari selisih tarif murid dan honor tutor.
- **Langkah di aplikasi:** 1) Buat atau ubah jadwal: tab **Jadwal** → **+** (atau buka jadwal → **Ubah**). 2) Isi **Tarif murid** dan **Honor tutor** → **Simpan**. 3) Buka tab **Jadwal** → ketuk jadwal tersebut. 4) Lihat baris **Margin per pertemuan** di kartu **Detail Jadwal**.
- **Bukti atau aturan:** Nilai margin mengikuti tarif dan honor pada jadwal. Tagihan dan honor historis tetap memakai snapshot Presensi masing-masing.
- **Angle konten:** "Tahu margin tiap pertemuan tanpa buka spreadsheet."
- **Batas klaim:** Hanya ringkasan margin per pertemuan di detail jadwal. Bukan laporan laba-rugi, arus kas, grafik, atau rekap margin bulanan.
- **Halaman yang perlu di-screenshot:** detail jadwal kartu **Detail Jadwal** yang menyorot baris **Tarif murid**, **Honor tutor**, dan **Margin per pertemuan**; form **Tambah Jadwal**/**Ubah Jadwal** dengan field **Tarif murid** dan **Honor tutor** terisi.

### E. Data, Backup, dan Kepercayaan

#### PP-21 — Takut data hilang saat HP rusak atau ganti perangkat

- **Momen:** Seluruh data operasional ada di ponsel; pengelola takut kehilangan data jika ponsel rusak, hilang, atau diganti.
- **Pain point:** "Kalau HP rusak, semua data murid, tagihan, dan honor bisa hilang."
- **Solusi lespri:** **Backup & Pulihkan Data** membuat backup ZIP lengkap berisi satu CSV per entitas dan dapat mengimpornya kembali dengan pratinjau serta validasi. Import menyediakan mode Gabung dan Restore. Dashboard mengingatkan bila backup terakhir sudah lebih dari 7 hari.
- **Langkah di aplikasi (backup):** 1) Buka menu **⋮** di kanan atas → **Backup & Pulihkan Data** (atau **Dashboard** → **Backup Data** / **Aksi Cepat** → **Backup Data**). 2) Tekan **Backup Data** → pilih lokasi penyimpanan file → simpan di tempat aman. **Langkah impor:** 1) Menu **⋮** → **Backup & Pulihkan Data** → bagian **Pulihkan dari Backup**. 2) Pilih file ZIP backup → periksa **Pratinjau Pemulihan**. 3) Pilih **Gabungkan data** atau **Ganti semua data dengan isi backup** → konfirmasi. 4) Periksa laporan **Import Berhasil**/**Import Gagal**.
- **Bukti atau aturan:** Export mencakup master data, jadwal, presensi, tagihan, pembayaran, honor, koreksi honor, dan pengaturan. Import memvalidasi struktur, versi, duplikasi ID, relasi, serta nilai `deleted_at`; Restore membuat backup otomatis sebelum mengganti database dan berjalan dalam transaksi. Sebelum operasi, aplikasi memeriksa ruang penyimpanan.
- **Angle konten:** "Data di HP, cadangannya tetap di tangan Anda."
- **Batas klaim:** Backup tidak otomatis ke cloud dan tidak sinkron antarperangkat. Pengelola harus menyimpan file backup di lokasi aman. Peringatan 7 hari hanya pengingat, bukan backup otomatis terjadwal.
- **Halaman yang perlu di-screenshot:** menu **⋮** → **Backup & Pulihkan Data** dengan kartu **Backup Data** (tombol **Backup Data**, **Bagikan Backup**) dan kartu **Pulihkan dari Backup** (tombol **Pilih File Backup**); **Dashboard** bagian **Peringatan** berisi **"Backup terakhir lebih dari 7 hari atau belum pernah dibuat."** dan tombol **Backup sekarang**; dialog **Pratinjau Pemulihan** (bagian **Ringkasan data**, **Potensi masalah**, **Penjelasan mode**, tombol **Gabungkan data** dan **Ganti semua data dengan isi backup**); dialog **Ganti semua data dengan isi backup?**; dialog **Import Berhasil**/**Import Gagal**; opsional pemilih lokasi file sistem saat menyimpan ZIP.

#### PP-22 — Tidak selalu online dan data sensitif tidak boleh keluar

- **Momen:** Sinyal internet putus atau pengelola tidak ingin data murid, tutor, dan keuangan dikirim ke server luar.
- **Pain point:** "Aplikasi les tidak berguna kalau internet mati, dan data murid sensitif."
- **Solusi lespri:** Lespri bersifat **offline-first**: data inti disimpan lokal di perangkat, fitur inti berjalan tanpa internet, dan tidak memerlukan login atau akun. Pengingat berjalan lokal; pesan WhatsApp dibuka melalui tautan `wa.me` saat pengelola menekannya.
- **Langkah di aplikasi:** 1) Tanpa login dan tanpa internet, buka aplikasi → gunakan tab **Dashboard**, **Murid**, **Tutor**, **Jadwal**, dan **Keuangan** seperti biasa untuk menambah data, membuat jadwal, mengisi presensi, dan mencatat pembayaran. 2) Untuk WhatsApp: buka detail murid/tutor atau detail tagihan → **Kirim WA**/**Kirim tagihan WA** (membutuhkan aplikasi WhatsApp dan koneksinya). 3) Saat offline, hindari chat **Asisten Lespri**; gunakan **Buka FAQ** untuk pencarian lokal. 4) Backup tetap manual lewat menu **⋮** → **Backup & Pulihkan Data**.
- **Bukti atau aturan:** Tidak ada server atau sinkronisasi cloud. Data murid, tutor, keuangan, dan backup tidak dikirim otomatis. Hanya fitur **Asisten Lespri** opsional yang membutuhkan internet.
- **Angle konten:** "Tetap jalan walau internet mati; data inti tetap di perangkat."
- **Batas klaim:** Jangan mengklaim enkripsi atau keamanan mutlak. File backup ZIP berisi data pribadi dalam CSV per entitas dan harus dijaga. Asisten Lespri mengirim teks pertanyaan dan dokumen FAQ publik setelah pengguna menekan **Kirim**. Aplikasi dipakai pada satu perangkat, tanpa multi-pengguna atau sinkronisasi.
- **Halaman yang perlu di-screenshot:** **Dashboard** dan tab **Murid**/**Tutor**/**Jadwal**/**Keuangan** dalam kondisi normal tanpa layar login; **Detail Murid** dengan tombol **Kirim WA** (atau **Detail Tagihan** dengan **Kirim tagihan WA**) yang hanya membuka `wa.me`; layar **Asisten Lespri** saat offline dengan gelembung **"Anda sedang offline..."**, tombol **Kirim** nonaktif, dan **Buka FAQ**; layar **FAQ** dengan **Cari di FAQ** dan hasil pencarian tanpa internet; opsional tangkapan layar status bar mode pesawat sebagai konteks.

#### PP-23 — Bingung atau tertahan saat memakai aplikasi

- **Momen:** Di tengah pekerjaan, pengelola lupa langkah membuat tagihan, backup, atau penyebab pengingat tidak muncul, atau menemui kendala lain saat memakai aplikasi.
- **Pain point:** "Saya butuh bantuan cepat untuk mengatasi kendala ini tanpa keluar aplikasi atau membaca manual panjang."
- **Solusi lespri:** Floating button ikon chat **Asisten Lespri** di kanan bawah Dashboard membuka chatbot opsional yang membantu mengatasi masalah saat memakai aplikasi. Jawaban bersumber dari Pusat Bantuan. Saat offline atau layanan gagal, tombol **Buka FAQ** di chat membuka Pusat Bantuan lokal tanpa internet.
- **Langkah di aplikasi:** 1) Buka tab **Dashboard** → tekan floating button ikon chat **Asisten Lespri** di kanan bawah. 2) Ketik pertanyaan atau kondisi data di kolom **Tulis pertanyaan atau kondisi data yang ingin dicek…** → tekan **Kirim** (tekan **Batalkan** untuk menghentikan). 3) Baca jawaban; tekan **Coba lagi** bila muncul gelembung gagal. 4) Tekan **Buka FAQ** untuk membaca Pusat Bantuan lokal, atau ketik di **Cari di FAQ** tanpa internet.
- **Bukti atau aturan:** Asisten Lespri bersifat read-only: tidak dapat mengubah data atau mengirim WhatsApp, dan tidak menyimpan riwayat pertanyaan. Jawaban hanya berasal dari FAQ; pertanyaan di luar FAQ diarahkan dengan jujur. Pencarian FAQ lokal tidak mengirim data apa pun.
- **Angle konten:** "Asisten Lespri siap membantu mengatasi kendala Anda di dalam aplikasi; FAQ tetap bisa dibaca saat offline."
- **Batas klaim:** Tanya jawab otomatis membutuhkan internet. Asisten Lespri bukan asisten operasional yang bisa membaca data perangkat, bukan kanal tiket, dan tidak menjawab fitur di luar FAQ.
- **Halaman yang perlu di-screenshot:** **Dashboard** dengan floating button ikon chat **Asisten Lespri** di kanan bawah; layar **Asisten Lespri** greeting awal + kolom **Tulis pertanyaan atau kondisi data yang ingin dicek…** + **Kirim**/**Buka FAQ**; gelembung status **Mencari jawaban…** dengan tombol **Batalkan**; jawaban berhasil dengan footer **Sumber: Pusat Bantuan lespri** atau **Sumber: data lespri & Pusat Bantuan lespri** dan tombol **Buka FAQ**; gelembung gagal dengan **Coba lagi**/**Buka FAQ**; dialog **Data pribadi terdeteksi**; layar **FAQ** dengan hasil pencarian dan kondisi **"Tidak ada hasil di Pusat Bantuan."**

---

## 5. Batasan Umum yang Tidak Boleh Diklaim

- **Hanya untuk pengelola.** Murid, orang tua, dan tutor tidak memiliki akun dan tidak memakai aplikasi.
- **Satu perangkat.** Tidak ada multi-pengguna, sinkronisasi antarperangkat, atau cloud.
- **WhatsApp manual.** Aplikasi tidak mengirim pesan otomatis dan bukan payment gateway.
- **Bukan aplikasi laporan keuangan lengkap.** Tidak ada laporan laba-rugi, arus kas, aging piutang, grafik, atau rekap periode menyeluruh.
- **Jadwal berpola mingguan.** Tidak ada jadwal satu kali, pindah satu sesi, pembatalan per tanggal, atau jadwal pengganti ad-hoc.
- **Penagihan dari Presensi.** Tidak ada tagihan manual, paket prabayar, diskon, atau jatuh tempo.
- **Jejak transaksi terkunci.** Pembayaran tidak dapat dihapus; koreksi memakai record baru. Kelebihan bayar yang sudah dikonfirmasi tidak dapat dibatalkan lewat aplikasi.
- **Backup manual.** Backup ZIP tidak otomatis ke cloud; pengelola wajib menyimpan file di lokasi aman.
- **Jangan mengklaim enkripsi atau keamanan mutlak** karena tidak dijamin oleh README.
- **Fokus ponsel Android portrait.** Tablet dan orientasi landscape bukan cakupan MVP.
