# Gap Operasional — Kasus Lazim Bimbel Rumahan yang Belum Tercover lespri

> Dokumen ini mendaftar **kasus yang lazim terjadi dalam operasional harian bimbel rumahan tetapi belum tercover oleh aplikasi lespri**. Daftar ini adalah bahan diskusi produk/backlog, bukan komitmen fitur dan bukan dokumentasi fitur yang sudah ada.
>
> Acuan cakupan aplikasi saat ini adalah [README.md](README.md) dan [FAQ.md](FAQ.md). Jika dokumen ini berbeda dengan README/FAQ, README/FAQ yang berlaku. Dokumen ini melengkapi [PAIN_POINTS.md](PAIN_POINTS.md) yang mendaftar masalah yang **sudah** diselesaikan aplikasi.
>
> **Pemeliharaan:** setiap perubahan aplikasi yang menutup, mengubah, atau membuka gap operasional wajib memperbarui dokumen ini pada commit yang sama. Pindahkan atau hapus kasus yang sudah tercover, perbarui status rencana, dan jangan mencatat workaround manual sebagai fitur aplikasi.
>
> **Versi dokumen:** 1.0 · **Terakhir diperbarui:** 24 Desember 2026 · **Berlaku untuk:** aplikasi lespri MVP

---

## 1. Cara Membaca

- Setiap kasus diberi ID **GAP-01** sampai **GAP-25** agar mudah dirujuk saat membuat rencana, tiket, atau keputusan produk.
- **Momen lazim** menggambarkan kejadian nyata di bimbel rumahan, bukan skenario teoretis.
- **Kondisi sekarang** menjelaskan apa yang dilakukan aplikasi saat ini dan batasannya.
- **Workaround saat ini** adalah cara manual sementara, bukan fitur resmi. Jangan diklaim sebagai dukungan aplikasi di FAQ atau materi promosi.
- **Peluang solusi** adalah arah yang mungkin dipertimbangkan, belum tentu dikerjakan.
- **Status** memakai label berikut:

| Status | Arti |
|---|---|
| **Rencana tersedia — belum dieksekusi** | Sudah ada dokumen rencana di repo, tetapi belum menjadi perilaku aplikasi. |
| **Keputusan produk tertunda** | Tercatat di [UIUX_REVIEW.md](UIUX_REVIEW.md) dan menunggu keputusan produk. |
| **Di luar cakupan MVP** | Sengaja belum didukung pada cakupan saat ini. |
| **Belum ada rencana** | Belum tercatat di rencana mana pun; temuan dari daftar ini. |

**Sinyal dampak harian** pada tabel indeks adalah penilaian awal untuk membantu memilih prioritas, bukan keputusan prioritas final.

---

## 2. Indeks Gap

| ID | Kategori | Kasus lazim | Status | Dampak harian (usulan) |
|---|---|---|---|---|
| GAP-01 | Jadwal dan sesi | Jadwal beberapa hari sekaligus | Rencana tersedia — belum dieksekusi | Tinggi |
| GAP-02 | Jadwal dan sesi | Les klasikal/kelompok beberapa murid | Rencana tersedia — belum dieksekusi | Tinggi |
| GAP-03 | Jadwal dan sesi | Les trial, satu kali, atau pengganti | Di luar cakupan MVP | Tinggi |
| GAP-04 | Jadwal dan sesi | Frekuensi non-mingguan dan jadwal berjangka | Di luar cakupan MVP | Sedang |
| GAP-05 | Jadwal dan sesi | Pindah/batal satu pertemuan dan libur | Di luar cakupan MVP | Tinggi |
| GAP-06 | Jadwal dan sesi | Status kehadiran izin/sakit/alpa | Keputusan produk tertunda | Tinggi |
| GAP-07 | Jadwal dan sesi | Ketersediaan tutor per tanggal atau cuti | Belum ada rencana | Sedang |
| GAP-08 | Jadwal dan sesi | Bentrok ruang/lokasi belajar | Belum ada rencana | Sedang |
| GAP-09 | Murid dan data | Kontak wali terpisah dan multi-wali | Belum ada rencana | Tinggi |
| GAP-10 | Murid dan data | Cuti/pause sementara murid | Belum ada rencana | Sedang |
| GAP-11 | Murid dan data | Layar arsip dan pulihkan data terhapus | Keputusan produk tertunda | Sedang |
| GAP-12 | Penagihan | Biaya di luar sesi dan tagihan manual | Di luar cakupan MVP | Tinggi |
| GAP-13 | Penagihan | Diskon, beasiswa, atau potongan keluarga | Di luar cakupan MVP | Sedang |
| GAP-14 | Penagihan | Paket prabayar atau kuota sesi | Di luar cakupan MVP | Tinggi |
| GAP-15 | Penagihan | Jatuh tempo, status terlambat, dan pengingat otomatis | Di luar cakupan MVP | Tinggi |
| GAP-16 | Penagihan | Metode bayar, referensi, bukti transfer, rekonsiliasi | Di luar cakupan MVP | Sedang |
| GAP-17 | Penagihan | Kredit/rollover/refund kelebihan bayar | Di luar cakupan MVP | Sedang |
| GAP-18 | Honor dan biaya | Komponen honor tambahan di luar tarif sesi | Belum ada rencana | Sedang |
| GAP-19 | Honor dan biaya | Rekap dan slip honor bulanan per tutor | Di luar cakupan MVP | Tinggi |
| GAP-20 | Honor dan biaya | Pengeluaran operasional dan laporan bulanan | Keputusan produk tertunda | Tinggi |
| GAP-21 | Dokumen dan akses | Cetak/PDF invoice, kuitansi, slip honor | Belum ada rencana | Sedang |
| GAP-22 | Dokumen dan akses | Kunci aplikasi/PIN | Keputusan produk tertunda | Sedang |
| GAP-23 | Dokumen dan akses | Multi-pengguna, multi-perangkat, sinkronisasi | Di luar cakupan MVP | Sedang |
| GAP-24 | Dokumen dan akses | Backup otomatis/terjadwal ke cloud | Belum ada rencana | Tinggi |
| GAP-25 | Dokumen dan akses | Rapor/progress report hasil belajar | Di luar cakupan MVP | Sedang |

---

## 3. Detail Gap

### A. Jadwal dan Sesi

#### GAP-01 — Jadwal beberapa hari sekaligus

- **Momen lazim:** Murid les Matematika setiap Senin, Rabu, dan Jumat jam 16.00. Pengelola harus memasukkan tiga jadwal untuk murid, mapel, tutor, jam, tarif, dan honor yang sama.
- **Kondisi sekarang:** Satu record `Jadwal` adalah satu pola mingguan untuk satu hari. Form Tambah Jadwal hanya menerima satu hari, sehingga ketiga hari harus diisi satu per satu. Belum ada tombol salin jadwal.
- **Dampak bila dipaksakan:** Pengulangan input dan risiko salah ketik tarif, honor, lokasi, atau tutor pada salah satu hari.
- **Workaround saat ini:** Input manual satu jadwal per hari. Periksa ulang tarif, honor, dan tutor sebelum menyimpan tiap hari.
- **Peluang solusi:** Pilihan beberapa hari dalam satu kali input yang tetap menghasilkan satu record jadwal per hari, dengan validasi ketersediaan/bentrok per hari dan rollback bila salah satu hari gagal.
- **Status:** Rencana tersedia — belum dieksekusi di [PLAN_JADWAL_BEBERAPA_HARI.md](PLAN_JADWAL_BEBERAPA_HARI.md).

#### GAP-02 — Les klasikal/kelompok beberapa murid

- **Momen lazim:** Satu tutor mengajar Matematika untuk 4–6 murid sekaligus pada satu hari dan jam. Tiap murid punya tarif sendiri, tagihan sendiri, tetapi honor tutor dibayar sekali untuk satu sesi.
- **Kondisi sekarang:** Satu `Jadwal` terikat ke satu murid. Membuat jadwal terpisah untuk tiap murid membuat tutor dianggap bentrok, pengingat berpotensi berlipat, dan honor tercatat per murid.
- **Dampak bila dipaksakan:** Sesi kelompok tidak dapat dimodelkan dengan benar; honor dan pengingat berisiko dobel, atau pengelola harus mencatat kelompok di luar aplikasi.
- **Workaround saat ini:** Buat jadwal per murid dengan waktu/tutor berbeda, atau catat sesi kelompok di luar aplikasi. Belum ada workaround di dalam aplikasi yang menjaga honor sekali per sesi.
- **Peluang solusi:** Jadwal klasikal dengan banyak murid dan tarif per murid, sesi sebagai kejadian tunggal, presensi per murid, tagihan per murid, serta honor satu kali per sesi.
- **Status:** Rencana tersedia — belum dieksekusi di [PLAN_LES_KLASIKAL.md](PLAN_LES_KLASIKAL.md).

#### GAP-03 — Les trial, satu kali, atau pengganti

- **Momen lazim:** Calon murid ingin les percobaan sekali, murid libur sekolah dan minta les pengganti di hari lain, atau ada sesi tambahan mendadak sebelum ujian.
- **Kondisi sekarang:** Jadwal selalu berbentuk pola mingguan berulang. Tidak ada jadwal satu kali, ad-hoc, atau pengganti per pertemuan.
- **Dampak bila dipaksakan:** Jadwal mingguan harus dibuat lalu dinonaktifkan setelah satu sesi; pengingat dan riwayat tetap menganggapnya pola mingguan. Les pengganti di hari lain harus diubah dengan cara yang memengaruhi kemunculan berikutnya.
- **Workaround saat ini:** Buat jadwal mingguan lalu nonaktifkan segera setelah sesi pertama; untuk trial, catat sebagai murid biasa dengan catatan. Tidak ada jalur resmi jadwal satu kali.
- **Peluang solusi:** Jenis jadwal satu kali dengan tanggal dan jam, alur trial tanpa mengubah status murid permanen, serta sesi tambahan/pengganti yang tidak mengubah pola rutin.
- **Status:** Di luar cakupan MVP.

#### GAP-04 — Frekuensi non-mingguan dan jadwal berjangka

- **Momen lazim:** Les dijadwalkan dua minggu sekali, satu kali sebulan, atau hanya selama semester/paket 8 pertemuan dengan tanggal mulai dan tanggal berakhir yang jelas.
- **Kondisi sekarang:** Jadwal hanya mendukung pola mingguan (satu hari + jam) tanpa tanggal mulai, tanggal akhir, atau interval lain.
- **Dampak bila dipaksakan:** Frekuensi dua mingguan/bulanan tidak bisa dijadwalkan otomatis; pengelola harus menonaktifkan dan mengaktifkan ulang secara manual. Jadwal berjangka tetap muncul dan memicu pengingat setelah masa program berakhir bila lupa dinonaktifkan.
- **Workaround saat ini:** Nonaktifkan jadwal setelah sesi terakhir atau aktifkan/nonaktifkan bergantian untuk frekuensi non-mingguan; catat tanggal akhir di luar aplikasi.
- **Peluang solusi:** Tanggal mulai/berakhir opsional dan dukungan interval mingguan selain tiap minggu, tanpa merusak model kemunculan dan pengingat yang ada.
- **Status:** Di luar cakupan MVP.

#### GAP-05 — Pindah/batal satu pertemuan dan libur

- **Momen lazim:** Murid libur sekolah, mudik, sakit, atau ujian; sesi minggu ini tidak jadi dan diminta pindah ke hari lain. Ini berbeda dari menghentikan jadwal seterusnya.
- **Kondisi sekarang:** Mengubah jadwal berarti reschedule untuk semua kemunculan berikutnya. Tidak ada pembatalan satu kemunculan atau jadwal pengganti ad-hoc. Jika sesi libur tidak diisi presensi, sesi tidak ditagih dan tidak dihitung honor, tetapi pengingat tetap muncul dan tidak ada catatan bahwa itu libur.
- **Dampak bila dipaksakan:** Mengubah jadwal demi satu pertemuan tanpa sengaja memindahkan semua jadwal berikutnya; tidak ada riwayat izin/libur per tanggal.
- **Workaround saat ini:** Biarkan tanggal libur tanpa presensi, lalu catat alasan di luar aplikasi; jika sesi pindah hari, buat perubahan manual dan ingat untuk mengembalikan jadwal semula.
- **Peluang solusi:** Pengecualian per tanggal (libur/batal/pindah) yang tidak mengubah pola rutin, dengan pengaruh jelas ke pengingat, tagihan, dan honor.
- **Status:** Di luar cakupan MVP.

#### GAP-06 — Status kehadiran izin/sakit/alpa

- **Momen lazim:** Murid tidak hadir karena sakit atau izin; pengelola ingin mencatat alasannya dan tahu tingkat kehadiran murid. Pada sesi kelompok, sebagian murid hadir dan sebagian tidak.
- **Kondisi sekarang:** Presensi hanya mencatat sesi yang terselenggara. Tidak ada status hadir/izin/sakit/alpa, tidak ada alasan ketidakhadiran, dan tidak ada ringkasan kehadiran.
- **Dampak bila dipaksakan:** Ketidakhadiran tidak tercatat sebagai data; presensi tidak diisi sehingga tidak bisa dibedakan antara sesi tidak jadi, murid izin, atau lupa input.
- **Workaround saat ini:** Tulis alasan di luar aplikasi atau di catatan murid; jangan isi presensi untuk sesi yang tidak terselenggara.
- **Peluang solusi:** Status kehadiran per murid/per kemunculan beserta alasan, tanpa mengubah aturan bahwa sesi yang tidak terselenggara tidak ditagih dan tidak menghasilkan honor.
- **Status:** Keputusan produk tertunda di [UIUX_REVIEW.md](UIUX_REVIEW.md) (G1-3) — perlu ditentukan dampaknya ke tagihan, honor, dan peringatan.

#### GAP-07 — Ketersediaan tutor per tanggal atau cuti

- **Momen lazim:** Tutor cuti, sakit, atau tidak bisa mengajar pada tanggal tertentu, walaupun slot mingguannya biasanya tersedia.
- **Kondisi sekarang:** Ketersediaan tutor hanya berupa slot rutin mingguan (hari + jam). Tidak ada kalender pengecualian per tanggal, cuti, atau hari libur. Pengingat tetap dijadwalkan pada tanggal libur karena dihitung dari pola.
- **Dampak bila dipaksakan:** Tutor tetap menerima pengingat saat cuti; pengelola harus menonaktifkan jadwal sementara dan ingat mengaktifkannya lagi, atau mengabaikan pengingat.
- **Workaround saat ini:** Nonaktifkan jadwal sementara selama tutor cuti lalu aktifkan kembali setelahnya; catat tanggal cuti di luar aplikasi.
- **Peluang solusi:** Pengecualian ketersediaan per tanggal dan kalender libur yang membatalkan pengingat pada tanggal tersebut tanpa mengubah slot rutin.
- **Status:** Belum ada rencana.

#### GAP-08 — Bentrok ruang/lokasi belajar

- **Momen lazim:** Bimbel rumahan memiliki dua kamar belajar; dua tutor berbeda dijadwalkan pada jam yang sama di ruang yang sama, atau lokasi belajar dipakai bersamaan.
- **Kondisi sekarang:** Validasi bentrok hanya memeriksa tutor dan murid. Lokasi belajar berupa teks bebas dan tidak ada entitas ruang, kapasitas, atau jadwal per lokasi.
- **Dampak bila dipaksakan:** Bentrok ruang tidak terdeteksi; pengelola baru tahu saat kedua sesi berlangsung bersamaan.
- **Workaround saat ini:** Periksa jadwal dan ruang secara manual; tulis nama ruang di teks Lokasi Belajar atau catatan.
- **Peluang solusi:** Daftar lokasi/ruang sebagai master data opsional dan validasi bentrok ruang, hanya bila pengelola memakai lebih dari satu ruang.
- **Status:** Belum ada rencana.

### B. Murid dan Data

#### GAP-09 — Kontak wali terpisah dan multi-wali

- **Momen lazim:** Murid SD memiliki ayah dan ibu dengan nomor berbeda; tagihan dikirim ke ibu, sedangkan jadwal dikonfirmasi ke ayah. Untuk mahasiswa, kontak bisa langsung ke murid. Pengelola juga perlu tahu nama wali yang membayar.
- **Kondisi sekarang:** Murid hanya memiliki satu field telepon utama dan satu field opsional `nama_wali`. Tidak ada `telepon_wali`, tidak ada daftar wali/kontak darurat, dan pengiriman WhatsApp selalu memakai nomor utama murid.
- **Dampak bila dipaksakan:** Nomor orang tua terpaksa dimasukkan sebagai telepon murid, sehingga data kontak murid dan wali bercampur. Tagihan tidak bisa dikirim ke nomor wali yang berbeda tanpa mengganti nomor utama.
- **Workaround saat ini:** Simpan nomor wali di telepon utama atau catatan murid; tulis nama wali di field yang tersedia.
- **Peluang solusi:** Kontak wali terpisah (nama, nomor WhatsApp, relasi) dan pilihan nomor tujuan WA tagihan/konfirmasi tanpa mengubah data murid.
- **Status:** Belum ada rencana; field telepon wali sebelumnya dihapus pada perubahan 24 Desember 2026.

#### GAP-10 — Cuti/pause sementara murid

- **Momen lazim:** Murid berhenti sementara satu bulan karena ujian sekolah, sakit, atau pulang kampung, lalu melanjutkan les dengan jadwal yang sama.
- **Kondisi sekarang:** Status murid hanya Aktif/Nonaktif. Menonaktifkan murid membuat semua jadwalnya Nonaktif dan murid hilang dari pilihan jadwal. Saat diaktifkan kembali, jadwal tidak otomatis aktif dan harus diaktifkan manual satu per satu.
- **Dampak bila dipaksakan:** Tidak ada periode pause dan tanggal kembali; pengelola harus mengingat sendiri kapan mengaktifkan murid dan jadwalnya kembali.
- **Workaround saat ini:** Nonaktifkan murid, catat tanggal kembali di luar aplikasi, lalu aktifkan murid dan jadwalnya secara manual.
- **Peluang solusi:** Status cuti sementara dengan tanggal mulai/kembali dan penanganan jadwal yang jelas, atau minimal pengingat untuk mengaktifkan kembali.
- **Status:** Belum ada rencana.

#### GAP-11 — Layar arsip dan pulihkan data terhapus

- **Momen lazim:** Pengelola salah menghapus murid, tutor, jadwal, kompetensi, atau ketersediaan yang sudah memiliki riwayat. Data tersebut diarsipkan dan hilang dari daftar aktif.
- **Kondisi sekarang:** Record berelasi di-soft-delete (`deleted_at`) dan tidak tampil di daftar, pencarian, filter, pilihan formulir, rekomendasi, atau Dashboard. Belum ada layar arsip atau tombol pulihkan per record.
- **Dampak bila dipaksakan:** Data historis tetap di database tetapi tidak bisa dilihat/dipulihkan lewat UI. Satu-satunya jalan adalah restore backup yang mengganti seluruh database.
- **Workaround saat ini:** Sebelum menghapus, ekspor backup CSV. Untuk memulihkan satu record tanpa mengorbankan data baru, belum tersedia jalur aman di UI.
- **Peluang solusi:** Layar/filter arsip per daftar dengan aksi pulihkan dan validasi relasi induk.
- **Status:** Keputusan produk tertunda di [UIUX_REVIEW.md](UIUX_REVIEW.md) (G4-3).

### C. Penagihan dan Pembayaran

#### GAP-12 — Biaya di luar sesi dan tagihan manual

- **Momen lazim:** Orang tua membayar biaya pendaftaran, buku modul, biaya transport tutor, atau biaya materi/alat tulis di luar tarif pertemuan.
- **Kondisi sekarang:** Tagihan hanya dibuat dari record Presensi (sesi terlaksana) dan total sama dengan subtotal tarif sesi. Tidak ada tagihan manual atau baris biaya tambahan.
- **Dampak bila dipaksakan:** Biaya di luar sesi dicatat di luar aplikasi atau dimasukkan ke tarif sesi, sehingga margin per pertemuan menjadi tidak akurat.
- **Workaround saat ini:** Catat biaya tambahan di luar aplikasi atau di catatan; jika dimasukkan ke tarif sesi, beri catatan agar tidak dianggap tarif les murni.
- **Peluang solusi:** Baris tagihan manual non-sesi (dengan jenis/nominal/catatan) yang dipisah dari subtotal sesi dan tidak mengacaukan margin per pertemuan.
- **Status:** Di luar cakupan MVP.

#### GAP-13 — Diskon, beasiswa, atau potongan keluarga

- **Momen lazim:** Kakak-adik mendapat potongan, murid beasiswa membayar sebagian, atau ada promo pendaftaran yang mengurangi tagihan bulanan.
- **Kondisi sekarang:** Tidak ada diskon, penyesuaian, atau alokasi diskon. Total tagihan selalu sama dengan subtotal snapshot tarif. Pembayaran boleh kurang, tetapi itu membuat status **Sebagian** seolah piutang.
- **Dampak bila dipaksakan:** Diskon dicatat sebagai kekurangan bayar yang tidak pernah lunas, atau tarif diturunkan sehingga pendapatan bruto/margin tidak mencerminkan harga normal.
- **Workaround saat ini:** Catat diskon di luar aplikasi, atau ubah tarif/nominal dengan catatan. Tagihan di aplikasi tidak dapat menampilkan diskon secara transparan.
- **Peluang solusi:** Diskon per tagihan/baris dengan alasan dan nominal, sehingga total, pembayaran, dan laporan tetap konsisten.
- **Status:** Di luar cakupan MVP.

#### GAP-14 — Paket prabayar atau kuota sesi

- **Momen lazim:** Bimbel menjual paket 8 atau 12 sesi yang dibayar di muka; setiap pertemuan mengurangi kuota hingga habis.
- **Kondisi sekarang:** Model penagihan adalah pascabayar dari Presensi: tidak ada paket prabayar, saldo kuota, sisa sesi, atau masa berlaku paket.
- **Dampak bila dipaksakan:** Pembayaran paket tidak bisa dihubungkan ke sesi yang belum terjadi; pengelola harus melacak sisa kuota di spreadsheet lain.
- **Workaround saat ini:** Catat pembayaran paket dan sisa kuota di luar aplikasi; di lespri, tagih sesi seperti biasa atau catat sebagai pembayaran yang tidak sesuai alur.
- **Peluang solusi:** Paket/kuota sesi dengan pembayaran di muka, pengurangan per Presensi, sisa kuota, dan aturan kedaluwarsa bila diperlukan.
- **Status:** Di luar cakupan MVP.

#### GAP-15 — Jatuh tempo, status terlambat, dan pengingat otomatis

- **Momen lazim:** Tagihan bulanan punya tanggal jatuh tempo; pengelola ingin melihat siapa yang sudah lewat jatuh tempo dan mengirim pengingat otomatis sebelum/sesudah tenggat.
- **Kondisi sekarang:** Tagihan tidak memiliki jatuh tempo. Status hanya Belum Bayar/Sebagian/Lunas berdasarkan pembayaran. Pengingat tagihan dikirim manual lewat tombol WA per tagihan; tidak ada pengingat otomatis atau status terlambat.
- **Dampak bila dipaksakan:** Pengelola harus mengingat tenggat dan menagih manual satu per satu. Daftar belum lunas tidak membedakan yang baru terbit dan yang sudah lama menunggak.
- **Workaround saat ini:** Catat jatuh tempo di catatan tagihan dan gunakan kalender/pengingat di luar aplikasi; kirim tagihan via tombol WA secara manual.
- **Peluang solusi:** Tanggal jatuh tempo opsional, status terlambat/aging, dan pengingat otomatis dengan kanal yang disetujui (tetap menghormati batasan WhatsApp manual bila belum memakai API resmi).
- **Status:** Di luar cakupan MVP.

#### GAP-16 — Metode bayar, referensi, bukti transfer, rekonsiliasi

- **Momen lazim:** Orang tua transfer via bank/QRIS/e-wallet dan mengirim foto bukti ke WhatsApp. Pengelola perlu mencocokkan mutasi bank dengan tagihan dan menyimpan referensi transaksi.
- **Kondisi sekarang:** Record pembayaran hanya berisi tagihan, nominal, tanggal, dan catatan. Tidak ada metode pembayaran, nomor referensi, lampiran bukti, atau impor mutasi/rekonsiliasi bank.
- **Dampak bila dipaksakan:** Metode dan nomor referensi ditulis manual di catatan; bukti transfer tersebar di galeri/chat dan tidak terhubung ke pembayaran. Rekonsiliasi dilakukan manual.
- **Workaround saat ini:** Tulis metode/nomor referensi di Catatan pembayaran; simpan bukti transfer di luar aplikasi.
- **Peluang solusi:** Metode bayar terstruktur, nomor referensi, lampiran bukti (lokal), dan alat bantu pencocokan pembayaran tanpa integrasi bank wajib.
- **Status:** Di luar cakupan MVP.

#### GAP-17 — Kredit/rollover/refund kelebihan bayar

- **Momen lazim:** Orang tua tidak sengaja transfer lebih besar, atau membayar di muka untuk bulan berikutnya; kelebihannya ingin dikreditkan ke tagihan berikutnya atau dikembalikan.
- **Kondisi sekarang:** Nominal lebih besar dari sisa tagihan memunculkan peringatan; setelah disetujui, tagihan menjadi Lunas dan kelebihan tercatat sebagai selisih bayar positif yang final. Tidak ada kredit saldo, rollover ke tagihan berikutnya, atau refund di dalam aplikasi.
- **Dampak bila dipaksakan:** Kelebihan bayar hanya bisa diselesaikan manual di luar aplikasi; tidak ada saldo kredit yang bisa dipakai di tagihan berikutnya.
- **Workaround saat ini:** Catat kelebihan di luar aplikasi sebagai kredit manual dan sepakati pengembalian secara manual. Jangan menghapus record pembayaran.
- **Peluang solusi:** Saldo kredit murid yang dapat dialokasikan ke tagihan berikutnya atau catat refund, dengan jejak audit yang tetap tidak menghapus pembayaran asli.
- **Status:** Di luar cakupan MVP.

### D. Honor dan Biaya

#### GAP-18 — Komponen honor tambahan di luar tarif sesi

- **Momen lazim:** Tutor mendapat uang transport, bonus mengajar banyak murid, tunjangan persiapan ujian, atau potongan karena keterlambatan/kesepakatan lain.
- **Kondisi sekarang:** Honor tutor hanya satu nilai per pertemuan (`honor_tutor`) yang menjadi snapshot Presensi. Tidak ada komponen transport, bonus, potongan, atau penyesuaian honor di luar tarif sesi.
- **Dampak bila dipaksakan:** Komponen tambahan dimasukkan ke honor per sesi sehingga margin per pertemuan terdistorsi, atau dicatat di luar aplikasi dan tidak masuk riwayat honor.
- **Workaround saat ini:** Catat pembayaran tambahan di luar aplikasi atau di catatan; jika dimasukkan ke honor, beri penjelasan manual.
- **Peluang solusi:** Komponen honor terpisah dari tarif per sesi (mis. transport, bonus, potongan) yang tetap dapat ditelusuri dan tidak mengubah snapshot honor sesi.
- **Status:** Belum ada rencana.

#### GAP-19 — Rekap dan slip honor bulanan per tutor

- **Momen lazim:** Akhir bulan tutor meminta rincian honor: berapa sesi, periode, potongan/koreksi, total, dan status pembayaran. Pengelola juga perlu memeriksa total kewajiban honor bulan itu.
- **Kondisi sekarang:** Aplikasi menampilkan daftar sesi belum dibayar dan riwayat pembayaran per tutor, tetapi tidak memiliki rekap honor bulanan, ringkasan status semua tutor, atau slip honor yang bisa dicetak/dibagikan.
- **Dampak bila dipaksakan:** Pengelola harus menjumlahkan manual dari riwayat atau mengekspor CSV lalu mengolah di spreadsheet.
- **Workaround saat ini:** Ekspor CSV dan rekap manual di spreadsheet; kirim rincian manual ke tutor.
- **Peluang solusi:** Rekap honor per periode/tutor dengan status belum dibayar/dibayar, ekspor PDF/slip, tanpa mengubah aturan pembayaran per sesi yang sudah ada.
- **Status:** Di luar cakupan MVP.

#### GAP-20 — Pengeluaran operasional dan laporan bulanan

- **Momen lazim:** Bimbel mengeluarkan biaya bensin/transport, cetak materi, konsumsi, pulsa/internet, sewa ruang, atau peralatan. Pemilik ingin tahu pemasukan, piutang, honor, pengeluaran, dan margin bersih bulan itu.
- **Kondisi sekarang:** Tidak ada pencatatan pengeluaran. Menu Keuangan hanya berisi Buat Tagihan, Tagihan Murid, dan Honor Tutor; tidak ada laporan laba-rugi, arus kas, aging piutang, atau rekap margin bulanan. Margin hanya terlihat per jadwal.
- **Dampak bila dipaksakan:** Pengeluaran dan laporan bulanan dibuat di spreadsheet terpisah, sehingga lespri belum menjadi satu sumber kebenaran keuangan.
- **Workaround saat ini:** Catat pengeluaran di spreadsheet dan ekspor CSV untuk rekap bulanan; hitung margin agregat manual.
- **Peluang solusi:** Pencatatan pengeluaran sederhana dan rekap bulanan terpisah dari transaksi inti, dengan definisi laba/arus kas yang jelas.
- **Status:** Keputusan produk tertunda di [UIUX_REVIEW.md](UIUX_REVIEW.md) (G4-2) untuk rekap bulanan; pencatatan pengeluaran belum ada rencana.

### E. Dokumen, Akses, dan Data

#### GAP-21 — Cetak/PDF invoice, kuitansi, slip honor

- **Momen lazim:** Orang tua meminta invoice atau kuitansi resmi untuk pembayaran les, atau tutor meminta slip honor. Pengelola perlu dokumen rapi yang bisa dicetak/dibagikan.
- **Kondisi sekarang:** Tagihan dapat dibagikan sebagai teks dan dikirim lewat WA; belum ada ekspor PDF, tata letak cetak, atau template kuitansi/slip honor.
- **Dampak bila dipaksakan:** Pengelola membuat dokumen manual di aplikasi lain; data harus disalin ulang dan rawan beda dengan catatan aplikasi.
- **Workaround saat ini:** Bagikan teks tagihan, tangkapan layar, atau buat dokumen di luar aplikasi.
- **Peluang solusi:** Ekspor PDF invoice/kuitansi/slip honor dari data yang sudah ada, dengan identitas lembaga dan nomor dokumen.
- **Status:** Belum ada rencana.

#### GAP-22 — Kunci aplikasi/PIN

- **Momen lazim:** Ponsel pengelola dipinjam sebentar oleh tutor, murid, atau keluarga; pengelola ingin data murid dan keuangan tidak langsung terbuka.
- **Kondisi sekarang:** Aplikasi dibuka langsung tanpa login, PIN, atau kunci biometrik. Siapa pun yang memegang perangkat dalam keadaan terbuka dapat melihat seluruh data.
- **Dampak bila dipaksakan:** Data sensitif terbuka bila perangkat tidak dikunci; tidak ada lapisan privasi di dalam aplikasi.
- **Workaround saat ini:** Gunakan kunci layar/app lock bawaan Android dan jangan menyerahkan ponsel dalam keadaan terbuka.
- **Peluang solusi:** PIN opsional atau kunci biometrik dengan jalur pemulihan yang tidak mengorbankan data/backup.
- **Status:** Keputusan produk tertunda di [UIUX_REVIEW.md](UIUX_REVIEW.md) (G5-8).

#### GAP-23 — Multi-pengguna, multi-perangkat, sinkronisasi

- **Momen lazim:** Pemilik dan admin/koordinator perlu melihat data yang sama dari dua ponsel, atau pengelola ingin input dari rumah dan kantor.
- **Kondisi sekarang:** Aplikasi hanya untuk satu pengelola pada satu perangkat, tanpa login, role, atau sinkronisasi. Tidak ada multi-perangkat realtime atau penggabungan perubahan antarperangkat.
- **Dampak bila dipaksakan:** Dua orang tidak bisa bekerja bersamaan; memindahkan data lewat CSV bersifat manual dan tidak realtime, dan restore dapat menimpa data perangkat tujuan.
- **Workaround saat ini:** Gunakan satu perangkat bersama; bila pindah perangkat, ekspor CSV lalu impor/restore di perangkat baru. Jangan bekerja bergantian di dua perangkat tanpa prosedur backup yang ketat.
- **Peluang solusi:** Jika skala usaha menuntut, dukungan multi-pengguna/multi-perangkat dengan konflik dan hak akses yang dirancang khusus; bukan perubahan kecil.
- **Status:** Di luar cakupan MVP.

#### GAP-24 — Backup otomatis/terjadwal ke cloud

- **Momen lazim:** Pengelola ingin backup berjalan otomatis ke Google Drive/cloud setiap hari atau setelah transaksi penting, tanpa harus ingat ekspor CSV.
- **Kondisi sekarang:** Backup hanya CSV/ZIP manual lewat Export-Import Data; Dashboard memberi pengingat bila backup terakhir lebih dari 7 hari. Tidak ada backup otomatis, penjadwalan, atau unggah cloud.
- **Dampak bila dipaksakan:** Data antara dua backup manual dapat hilang bila ponsel rusak/hilang; pengingat 7 hari tidak menyelamatkan transaksi yang belum diekspor.
- **Workaround saat ini:** Ekspor CSV secara rutin dan unggah manual ke penyimpanan cloud; lakukan sebelum reset, update berisiko, atau ganti perangkat.
- **Peluang solusi:** Ekspor terjadwal/otomatis ke penyimpanan yang dipilih pengguna, dengan enkripsi/privasi dan kontrol retensi yang jelas.
- **Status:** Belum ada rencana.

#### GAP-25 — Rapor/progress report hasil belajar

- **Momen lazim:** Orang tua minta laporan perkembangan belajar: materi yang sudah dipelajari, nilai tryout, kehadiran, capaian target, dan catatan tutor per bulan.
- **Kondisi sekarang:** Presensi menyimpan Catatan pertemuan bebas dan jam aktual. Tidak ada penilaian terstruktur, target belajar, rapor, grafik perkembangan, atau laporan perkembangan siap kirim.
- **Dampak bila dipaksakan:** Catatan pertemuan tersebar per sesi dan sulit dirangkum; rapor dibuat manual di luar aplikasi.
- **Workaround saat ini:** Tulis perkembangan di Catatan pertemuan lalu rangkum manual di luar aplikasi.
- **Peluang solusi:** Penilaian/catatan perkembangan terstruktur dan ringkasan periode yang dapat diekspor, tanpa mengubah inti presensi dan penagihan.
- **Status:** Di luar cakupan MVP.

---

## 4. Kandidat di Luar 25 Kasus Harian

Kasus berikut juga lazim di bimbel, tetapi belum dimasukkan ke daftar utama karena lebih dekat ke akuisisi, kebutuhan skala besar, atau administrasi di luar operasional inti:

- **Calon murid/leads dan daftar tunggu:** pencatatan prospek, trial, dan follow-up sebelum menjadi murid aktif.
- **Tagihan gabungan saudara kandung:** satu pembayaran untuk beberapa tagihan anak dalam satu keluarga; saat ini tagihan tetap per murid.
- **Portal/notifikasi otomatis untuk orang tua dan tutor:** orang tua/tutor tidak memiliki akun; interaksi saat ini manual lewat WhatsApp.
- **Import spreadsheet di dalam aplikasi:** onboarding klien dari Excel/CSV saat ini dilakukan manual dengan bantuan agen, bukan fitur aplikasi.
- **Inventaris modul/buku dan administrasi pajak/payroll:** di luar fokus MVP.

Jika salah satu kandidat ini menjadi kebutuhan harian utama, promosikan menjadi gap bernomor sendiri dengan format yang sama.

---

## 5. Catatan untuk Perubahan Berikutnya

- Rujuk ID gap di usulan fitur, catatan produk, atau test case agar riwayat keputusan mudah dilacak.
- Saat gap ditutup, jangan langsung menghapus jejaknya: pindahkan ke bagian **Gap yang Sudah Ditutup** (ID, tanggal, perubahan, tautan dokumen) atau hapus setelah dicatat di [CHANGELOG.md](CHANGELOG.md) dan [PAIN_POINTS.md](PAIN_POINTS.md) bila relevan.
- Jangan menulis workaround sebagai fitur resmi di FAQ atau materi promosi sebelum fitur benar-benar tersedia.
- Saat rencana seperti [PLAN_JADWAL_BEBERAPA_HARI.md](PLAN_JADWAL_BEBERAPA_HARI.md) atau [PLAN_LES_KLASIKAL.md](PLAN_LES_KLASIKAL.md) dieksekusi, perbarui status gap dan cakupan README/FAQ pada commit yang sama.
