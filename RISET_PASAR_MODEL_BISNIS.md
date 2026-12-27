# Riset Pasar & Gap Model Bisnis Lespri

**Status:** Draft riset & rekomendasi — belum ada perubahan kode
**Tanggal:** 27 Desember 2026
**Objek:** aplikasi `lespri` (repo `../lespri`)
**Dokumen terkait:** [README.md](README.md), [PLANNING_PREPAID.md](PLANNING_PREPAID.md), [FAQ.md](FAQ.md)

Dokumen ini merangkum riset pasar model bisnis les/bimbel di Indonesia, membandingkannya
dengan kemampuan Lespri saat ini (kode + rencana yang sudah ada), lalu mendaftar
**apa yang belum / kurang / tidak sesuai**, beserta **opsi strategi** untuk mengatasinya
tanpa membuat kode menjadi spageti dan tanpa merusak kenyamanan UX.

---

## 1. Ringkasan Eksekutif

### 1.1 Temuan utama

1. **Pasar punya dua sisi yang aturannya berbeda.**
   - **Sisi murid/orang tua:** model paling populer adalah **paket bulanan flat**
     (4/8/12 pertemuan per bulan, dibayar di muka) dan **paket kuota prabayar**
     (8/12 pertemuan dengan masa berlaku). Di keduanya, **kehadiran murid tidak
     mengurangi kewajiban bayar** (kecuali lembaga memilih memberi potongan).
   - **Sisi tutor:** dibayar **per kehadiran mengajar**, dan **tetap dibayar penuh
     bila tutor sudah hadir meskipun tidak ada murid yang datang** (kelas kosong /
     klasikal). Banyak juga memakai tarif per jam, per sesi, atau tarif tetap bulanan.
2. **Lespri saat ini memakai satu konsep untuk dua hal yang berbeda.**
   `Presensi` = sesi terlaksana = dasar tagihan murid = dasar honor tutor.
   Akibatnya:
   - Sesi yang murid tidak hadiri **tidak ditagih** (padahal pasar bulanan tetap menagih).
   - Tutor yang datang saat murid tidak ada **tidak punya record** dan tidak dibayar.
   - Tidak ada tempat untuk sesi terjadwal vs sesi terlaksana vs libur vs sesi pengganti.
3. **Rencana `PLANNING_PREPAID.md` belum menutup model paling populer.**
   Rencana itu merancang **paket kuota** (potong 1 kuota saat presensi, FEFO, wajib
   Lunas dulu). Itu cocok untuk paket pertemuan, tetapi **belum** untuk **paket bulanan
   flat** yang tetap ditagih walau murid absen dan tetap memberi honor saat tutor hadir.
4. **Klasikal/kelompok belum terwakili sama sekali.** Satu `Jadwal` di Lespri = satu
   `Murid`; tidak ada entitas kelas dengan banyak peserta, satu tutor, satu sesi, satu
   honor.

### 1.2 Rekomendasi inti

- **Jangan menambah kolom/flag ke `Presensi`.** Pisahkan konsep inti menjadi:
  **Sesi terjadwal (kemunculan)** → **Kehadiran murid** & **Kehadiran tutor** (terpisah)
  → **Tagihan (ledger item)** dan **Honor (ledger tutor)**.
- **Dukung tiga mode tagihan berdampingan**, dipilih per murid/program, dengan preset
  aturan (bukan rule-builder rumit):
  1. `PASCABAYAR` — perilaku lama (tetap).
  2. `BULANAN_FLAT` — **P0**, model paling populer: tagihan tetap per periode, absen
     tetap bayar, aturan sesi lebih = libur atau tagih ekstra, sesi kurang = boleh ganti
     (kebijakan) atau hangus.
  3. `PAKET_KUOTA` — paket prabayar N sesi (melanjutkan arah PLANNING_PREPAID).
- **Honor tutor dihitung dari kehadiran tutor per sesi**, bukan dari kehadiran murid.
  Tutor hadir + 0 murid = tetap dibayar (aturan default, bisa diatur).
- **Klasikal** ditangani sebagai kelas dengan peserta banyak (satu sesi, satu honor),
  minimal tanpa kapasitas/ruang/daftar tunggu.
- **Prioritaskan yang populer dulu**: fondasi Sesi + Kehadiran + honor tutor + tagihan
  bulanan flat. Fitur seperti portal, QR check-in, pembayaran online, multi-cabang
  ditunda (P2/P3) dan tidak boleh mendahului fondasi.

### 1.3 Angka kunci prioritas (ringkas)

| Prioritas | Isi | Alasan |
|---|---|---|
| **P0** | Sesi terjadwal/kejadian, status kehadiran murid, **kehadiran tutor terpisah**, honor tutor saat 0 murid, tagihan **bulanan flat** (absen tetap bayar), aturan sesi lebih (libur/ekstra), sesi pengganti dasar | Inti keluhan pasar; tanpa ini Lespri tidak cocok untuk mayoritas model |
| **P1** | Klasikal/kelompok, cuti/freeze, kuota & masa berlaku sesi pengganti, paket kuota prabayar (PLANNING_PREPAID), skema honor tambahan (per jam/fixed), perpanjangan & pengingat | Penting & sering muncul, bisa menyusul setelah fondasi |
| **P2** | Biaya pendaftaran, prorata, diskon, auto-tagihan periode, portal wali/siswa (lihat rencana login), laporan | Nilai tambah, tidak memblokir adopsi |
| **P3** | QR check-in, pembayaran online, multi-cabang, ruang & daftar tunggu, pajak/payroll | Bukan fokus segmen kecil/offline-first |

---

## 2. Metodologi & Sumber

- **Primer:** ringkasan survei pasar pemilik proyek (27 Des 2026):
  - Les dijual **prepaid per pertemuan per bulan**.
  - Jika kemunculan jadwal dalam bulan **lebih banyak** dari kuota: bisa **libur** atau
    **bayar lebih**.
  - Jika kehadiran **kurang**: bisa **diganti hari lain** atau tidak; **pembayaran tetap sama**.
  - Tutor dibayar **per kehadiran**; pada kelas klasikal, meskipun **tidak ada murid
    yang berangkat**, tutor yang datang tetap dibayar.
- **Sekunder:** riset web 27 Des 2026 (sumber publik Indonesia: artikel penyedia
  administrasi bimbel, syarat & ketentuan lembaga les, dokumentasi produk software
  bimbel, artikel penggajian guru). Daftar lengkap di bagian 10.
- **Keterbatasan:** sumber sekunder tidak mewakili survei statistik nasional; sebagian
  besar adalah materi pemasaran vendor (cenderung menonjolkan fitur), T&C lembaga
  tertentu (contoh kebijakan, bukan standar seragam), dan artikel praktik. Angka
  kebijakan (mis. 24 jam, 30 hari cuti, 50% honor) adalah **contoh yang lazim**, bukan
  kewajiban pasar. Utamakan hasil survei lapangan pemilik untuk keputusan akhir.
- **Catatan konteks repo:** README menyebut rencana `GAP-05.md` (pindah/batal satu
  pertemuan, libur, sesi pengganti), `PLAN_EKSEKUSI_GAP06.md` (status kehadiran
  izin/sakit/alpa), `PLAN_EKSEKUSI_GAP10.md` (cuti/pause murid), dan `GAP_OPERASIONAL.md`,
  tetapi file-file tersebut **tidak ada di working tree saat ini** dan README
  menyebutnya "belum dieksekusi". Rencana ini tidak menganggapnya selesai; arahnya
  sejalan dan perlu disatukan ke desain Sesi/Kehadiran di bagian 6–7.

---

## 3. Peta Model Bisnis Pasar

### 3.1 Model pembayaran murid

| Model | Cara kerja | Umum di | Pembayaran | Murid tidak hadir | Masa berlaku / hangus |
|---|---|---|---|---|---|
| **A. Paket bulanan flat** | Harga tetap per bulan untuk N pertemuan terjadwal (4/8/12, biasanya 1–3x seminggu) | Les privat, bimbel reguler | Di muka (awal bulan/periode) | Tetap ditagih penuh; kadang boleh ganti (lihat 3.2) | Aktif per bulan/periode; cuti bisa memperpanjang |
| **B. Paket kuota prabayar** | Beli N sesi (mis. 8/12) dengan harga paket, dipotong tiap kehadiran | Les privat, persiapan ujian, kursus musik | Di muka, sering Lunas dulu | Tidak memotong kuota hanya bila tercatat hadir; izin/alpa sesuai aturan | Umumnya ada masa berlaku (contoh: 8 sesi = 10 minggu / 30–45 hari); sisa hangus atau bisa cuti |
| **C. Pascabayar per sesi** | Tagihan dibuat dari sesi yang benar-benar terlaksana | Agen les privat, guru datang, bimbel kecil | Akhir periode / saat ditagihkan | Tidak ditagih (karena sesi tidak terlaksana) | Tidak ada |
| **D. Hybrid** | SPP bulanan + biaya pendaftaran + sesi ekstra + transport + diskon (kakak-adik/kupon) | Bimbel berkembang | Campuran | SPP tetap; sesi ekstra dibayar terpisah | Mengikuti komponen |

Bukti pendukung:

- Paket bulanan 4/8/12 sesi per bulan dengan masa aktif 30 hari: **Annaj Macademy**
  (T&C: 4, 8, 12 sesi/bulan, berlaku 30 hari); **Britemy** (4/8/12/16/20 sesi/bulan,
  langganan 1–12 bulan); **Les Privat Insan** (4 sesi 1x/minggu, 8 sesi 2x/minggu,
  12 sesi 3x/minggu, plus transportasi); **Prestasimu/SainsPiq/Abyan** (paket 4/8/12
  pertemuan per bulan).
- SPP yang sudah dibayar tidak dikembalikan/dikompensasi karena murid tidak hadir:
  **Bimbel Sky** (T&C).
- Perbandingan "tagihan bulanan flat vs paket pertemuan" dan contoh aturan tertulis:
  **Wawasan ASIS** (Tagihan Les Bulanan dan Paket Pertemuan).
- Paket kuota + masa berlaku + cuti + hangus: **EduPoint** (deposit aktif 30 hari +
  tenggang 15 hari; cuti 30 hari sekali per paket; pembatalan gratis bila ≥24 jam),
  **Edulob** (cuti maks. 30 hari sekali per paket, tidak bisa surut), **Edubia**
  (paket bulanan 30 hari + tenggang 15 hari = 45 hari; pindah jadwal bila kabar ≥24 jam).

Implikasi untuk Lespri:

- Model **A** tidak sama dengan **B**. Pada A, tagihan muncul dari **komitmen periode**
  (jumlah pertemuan terjadwal), bukan dari sesi yang hadir. Pada B, tagihan muncul dari
  pembelian paket dan **kuota berkurang saat murid hadir**.
- Keduanya harus bisa hidup berdampingan dengan **C** (perilaku Lespri sekarang).

### 3.2 Sisi kehadiran & kebijakan sesi (yang paling sering jadi sengketa)

Dari artikel **ASIS "Presensi Murid Les Sesi Pengganti"** dan sumber T&C:

**Kode kehadiran yang lazim**

| Kode | Arti | Hak sesi ganti | Catatan |
|---|---|---|---|
| H | Hadir sesuai jadwal | – | |
| IP | Izin dengan pemberitahuan sebelum batas waktu | Ya, sesuai kebijakan | Contoh batas: ≥12–24 jam sebelumnya |
| S | Sakit | Ya, sesuai kebijakan | Sering butuh keterangan untuk kasus tertentu |
| A | Alpa / absen tanpa kabar | Tidak | Bisa dihitung pemakaian sesi/kuota |
| L | Libur dari lembaga atau tutor berhalangan | Ya (kewajiban lembaga) | Bukan kesalahan murid |
| G | Hadir di sesi pengganti | Menutup satu hak ganti | Ditautkan ke sesi asal yang terlewat |

**Kebijakan yang umum dipakai**

1. **Kemunculan lebih banyak dari kuota bulan** (mis. bulan 5 minggu untuk paket 8x =
   2x/minggu, atau libur nasional menggeser jadwal):
   - Opsi pasar: **libur** (kelas tidak diadakan, tidak ditagih) **atau** **sesi ekstra
     dibayar** (“bayar lebih”).
   - Keputusan bisa per kejadian atau per paket.
2. **Murid tidak hadir**:
   - Bayar tetap sama (SPP/ paket sudah dibayar di muka).
   - Boleh **ganti hari lain** dengan syarat: pemberitahuan H-1 / ≥24 jam, maksimal
     N kali/bulan (contoh 2x), dipakai dalam periode/beberapa minggu, atau digabung ke
     kelas lain yang setara.
   - Bisa juga **tidak boleh ganti** (hangus) — tergantung kebijakan lembaga.
   - **Alpa tanpa kabar** umumnya tidak dapat ganti.
3. **Kelas batal karena lembaga/tutor berhalangan**: wajib diganti, tidak mengurangi
   hak murid; honor tutor mengikuti aturan (lihat 3.3).
4. **Cuti/freeze**: satu kali per paket, maks. 30 hari, diajukan sebelum sesi
   berikutnya, masa aktif berhenti dan lanjut setelah cuti; sesi yang sudah terlewat
   tidak bisa dimasukkan ke cuti (EduPoint, Edulob).
5. **Masuk tengah bulan / pindah model**: pasar memilih salah satu dan
   mengumumkannya: tagih proporsional sisa pertemuan **atau** mulai bulan penuh
   berikutnya; pindah dari bulanan ke paket menyelesaikan sisa hak bulan berjalan dulu.
6. **Aturan tertulis & terbuka**: sumber praktik menekankan aturan harus disepakati di
   awal dan rekap kehadiran per murid ditunjukkan sebelum tagihan berikutnya.

Implikasi untuk Lespri: yang dibutuhkan bukan sekadar "paket", melainkan **kalender
sesi per tanggal** (terjadwal/libur/ekstra/pengganti) + **status kehadiran** + **hak
ganti** yang bisa dilacak. README Lespri saat ini justru menyatakan tidak ada pembatalan
satu kemunculan dan tidak ada jadwal pengganti ad-hoc.

### 3.3 Sisi tutor (honor & kehadiran)

Dari artikel **ASIS "Honor Tutor per Sesi"**, **Lesan** (Honor Tutor, presensi guru vs
siswa), **Gadjian**, dan survei pemilik:

**Skema tarif yang lazim**

| Skema | Cara hitung | Catatan pasar |
|---|---|---|
| Per sesi (flat) | Jumlah sesi diajar × tarif | Paling umum di bimbel |
| Per jenjang / ukuran kelas | Tarif berbeda SD/SMP/SMA atau privat vs klasikal | Umum di bimbel multi-jenjang |
| Per jam | Total jam mengajar × tarif/jam | Umum untuk guru les paruh waktu |
| Tetap bulanan | Nominal bulanan, kadang + honor variabel | Tutor inti / koordinator |
| Bagi hasil | Persentase dari biaya peserta | Les privat; honor ikut risiko pembayaran murid |
| Kombinasi | Tarif dasar + bonus/insentif + transport | Umum di bimbel berkembang |

**Aturan kasus khusus (contoh praktik, bukan angka wajib)**

| Kasus | Praktik pasar yang dilaporkan |
|---|---|
| **Tutor hadir, murid tidak ada / 0 peserta** | **Tutor tetap dibayar penuh** (poin survei pemilik; dikuatkan ASIS: “Peserta tidak datang semua: Tutor yang sudah hadir tetap dibayar penuh”) |
| Sesi dibatalkan pihak bimbel mendadak (<24 jam) | Contoh: tutor dibayar 50% tarif |
| Sesi dibatalkan tutor | Tutor tidak dibayar; cari pengganti atau jadwalkan ulang |
| Tutor pengganti | Honor dibayar ke tutor yang benar-benar mengajar |
| Kelas digabung | Dibayar satu sesi (dengan tarif kelas yang sesuai) |
| Sesi lebih panjang dari jadwal | Dibayar proporsional per 30 menit |
| Kelas klasikal sepi | Tutor hadir = dibayar; biaya murid tetap sesuai paket bulanan |

Sumber praktik (Lesan) juga menegaskan **presensi guru dan presensi siswa harus
tercatat terpisah**: kehadiran guru yang mengajar menentukan honor; kehadiran siswa
menentukan pemakaian paket/kehadiran. Tanpa pemisahan ini, honor tidak akurat saat
kelas kosong atau saat tutor pengganti mengajar.

Implikasi untuk Lespri: `Presensi` sekarang membuat honor = f(sesi murid terlaksana).
Untuk memenuhi pasar, honor harus = f(**kehadiran tutor** per sesi) mengikuti kebijakan
honor, dan tidak bergantung pada ada-tidaknya murid yang hadir.

### 3.4 Klasikal / kelompok vs privat

- **Privat (1:1)**: satu jadwal, satu murid; yang paling banyak di model paket bulanan
  les privat.
- **Klasikal/kelompok**: satu sesi dengan banyak murid, satu tutor, satu honor sesi
  (bukan dikali jumlah murid); tiap murid punya absensi dan tagihan/paketnya sendiri.
- Software besar (Tutorio, Lesan, Schoolory, Happy Kamper, Arton, Bukujanji) sudah
  mendukung kelas, kapasitas, ruang, daftar tunggu, QR check-in, portal wali, dan
  pembayaran online. Itu fitur organisasi besar; untuk segmen Lespri (pengelola tunggal
  di ponsel, offline-first) **tidak semua perlu dikejar**. Minimal yang dibutuhkan agar
  "klasikal" bermakna: **satu sesi untuk banyak peserta dengan honor tutor sekali per
  sesi**.

### 3.5 Fitur software sejenis (konteks, bukan target wajib)

| Kemampuan | Contoh penyedia | Relevansi untuk Lespri |
|---|---|---|
| Jadwal rutin → sesi otomatis | Lesan, Bukujanji, Schoolory, Arton | **Tinggi** — dibutuhkan untuk sesi pengganti & hitung kuota bulanan |
| Paket sesi / saldo kuota / membership bulanan | RAKU, KasirXpert, Happy Kamper, Bukujanji | **Tinggi** — model pendapatan inti pasar |
| Presensi murid per sesi + kode izin/sakit/alpa | ASIS, Lesan | **Tinggi** |
| Kelas pengganti & tutor pengganti | Schoolory, Tutorio, ASIS | **Tinggi** (tutor pengganti sudah ada versi Lespri) |
| Honor otomatis dari sesi/kehadiran guru | Lesan, Tutorio, Schoolory | **Tinggi** |
| Pengingat WA (sesi, paket hampir habis, tagihan) | KasirXpert, Tutorio, Lespri (sebagian) | **Sedang** |
| Portal wali/siswa/tutor, QR check-in, pembayaran online | Arton, RAKU, Bukujanji, Schoolory | Sedang–rendah untuk segmen offline; lihat rencana login |
| Multi-cabang, ruang, kapasitas, daftar tunggu, laporan laba | Tutorio, Schoolory, Arton, Odoo | Rendah (P3) |

---

## 4. Kesesuaian Lespri Saat Ini — Daftar Gap

Legenda status:
✅ sesuai/kuat · 🟡 sebagian atau masih rencana · 🔴 belum ada · ⚪ berbeda arah.

Prioritas: **P0** wajib untuk cocok dengan mayoritas pasar; **P1** penting; **P2** nilai
tambah; **P3** nanti/bukan fokus.

### 4.1 Yang BELUM ADA / KURANG / TIDAK SESUAI

| ID | Area | Kondisi Lespri saat ini (fakta) | Gap terhadap pasar | Status | Prio |
|---|---|---|---|---|---|
| G-01 | Penagihan bulanan flat | Tagihan hanya dibuat dari `Presensi` (sesi terlaksana). Tidak ada komitmen periode/kuota bulanan | Pasar menjual **paket bulanan flat N pertemuan** yang ditagih di muka per periode | 🔴 | **P0** |
| G-02 | Murid absen tetap bayar | Sesi tanpa presensi tidak ditagih; murid absen = tidak ada record = tidak masuk tagihan | Pasar: kehadiran kurang **tetap dibayar sama** (SPP/ paket di muka) | 🔴 | **P0** |
| G-03 | Kemunculan lebih banyak dari kuota | Tidak ada kuota periode, tidak ada pengecualian satu tanggal; mengubah jadwal = reschedule semua kemunculan (`README`: tidak ada batal satu kemunculan) | Pasar: bulan dengan jadwal lebih banyak → **libur** atau **bayar ekstra** | 🔴 | **P0** |
| G-04 | Sesi pengganti / pindah satu pertemuan | Hanya bisa ubah jadwal (berlaku semua kemunculan berikutnya) atau ganti tutor; belum ada jadwal pengganti ad-hoc | Pasar: izin/sakit bisa **ganti hari lain**; batal dari lembaga wajib diganti | 🔴 | **P0** |
| G-05 | Aturan sesi pengganti | Belum ada: batas pemberitahuan (H-1/24 jam), kuota ganti per bulan, masa berlaku, hangus vs carry-over, alpa tidak dapat ganti | Pasar punya aturan ini; tanpa aturan jadi sengketa | 🔴 | **P1** |
| G-06 | Status kehadiran murid | `Presensi` biner: ada record = terlaksana; tidak ada = tidak tercatat. Tidak ada izin/sakit/alpa/libur | Pasar pakai kode H / IP / S / A / L / G untuk absensi & hak ganti | 🔴 (baru berupa rencana GAP-06) | **P0** |
| G-07 | Cuti / freeze periode | Tidak ada. Hanya `Murid.status` Aktif/Nonaktif (dan menonaktifkan murid menonaktifkan semua jadwalnya) | Pasar: cuti maks. 30 hari sekali/paket, masa aktif berhenti lalu lanjut | 🔴 (baru rencana GAP-10) | **P1** |
| G-08 | Kelas klasikal / kelompok | `Jadwal` terikat satu `muridId`; tidak ada kelas, peserta, kapasitas | Pasar punya **klasikal**: banyak murid, satu sesi, satu tutor, satu honor | 🔴 | **P0/P1** |
| G-09 | Kehadiran tutor terpisah | Tidak ada entitas kehadiran tutor; honor dihitung dari `Presensi` murid | Pasar: presensi guru dan presensi siswa **terpisah**; honor dari kehadiran guru | 🔴 | **P0** |
| G-10 | Honor tutor saat 0 murid / standby | Tanpa `Presensi` murid tidak ada record → **tutor tidak dibayar** walau datang | Pasar: tutor hadir, murid tidak ada = **tetap dibayar penuh**; krusial untuk klasikal | 🔴 | **P0** |
| G-11 | Sumber honor tutor | Honor = snapshot `honor_tutor` di `Presensi` per sesi murid | Klasikal dengan N murid tergabung akan salah hitung (N sesi) atau nol (0 murid) | 🔴 | **P0** |
| G-12 | Skema honor beragam | Hanya satu angka honor per sesi per jadwal | Pasar: per jenjang, per ukuran kelas, **per jam**, tetap bulanan, bagi hasil | 🟡 | **P1** |
| G-13 | Aturan kasus honor | Tutor pengganti sudah jalan (snapshot tutor di `Presensi`). Belum ada: honor saat sesi dibatalkan lembaga mendadak (mis. 50%), tutor tidak hadir, kelas digabung, sesi lebih panjang | Pasar punya aturan tertulis; sumber sengketa terbesar honor | 🟡 | **P1** |
| G-14 | Paket kuota prabayar | Masih **draft** `PLANNING_PREPAID.md`; belum diimplementasikan. Desain: kuota per murid+mapel, potong saat presensi, FEFO, wajib Lunas dulu | Kebutuhan populer (paket 8/12 sesi) dan harus berdampingan dengan mode bulanan flat | 🟡 (rencana) | **P1** |
| G-15 | Perpanjangan & peringatan paket | Belum ada (draft prepaid tidak mencakup auto-renewal/pengingat sisa paket) | Pasar: peringatan sisa 2 sesi, tawarkan paket baru, tagihan periode berikutnya | 🔴 | **P2** |
| G-16 | Komponen tagihan lain | README eksplisit: **tanpa diskon**, tagihan = subtotal dari presensi; tidak ada biaya pendaftaran, transport, prorata, sesi ekstra | Pasar: pendaftaran, ekstra, transport, diskon saudara/kupon, prorata masuk tengah bulan | 🔴 | **P1/P2** |
| G-17 | Pengingat tagihan/kuota & laporan kehadiran | Ada template WA + pengingat sesi ke tutor (manual/deep link); belum ada pengingat tagihan jatuh tempo, sisa kuota, rekap kehadiran bulanan ke wali | Pasar: pengingat WhatsApp otomatis & rekap sebelum tagihan berikutnya | 🟡 | **P2** |
| G-18 | Portal siswa/wali & tutor | Belum ada; rencana login lokal baru draft (`PLANNING_LOGIN_TUTOR_SISWA.md`). Pasar cloud sudah punya portal | Pasar: wali bisa lihat jadwal/absensi/tagihan; tutor lihat jadwal & honor | 🔴 | **P2** |
| G-19 | Check-in mandiri / QR tutor | Admin mengisi semua presensi berdasarkan laporan tutor | Pasar: tutor check-in/out, QR siswa; tidak wajib untuk pengelola tunggal | 🔴 | **P3** |
| G-20 | Pembayaran online (QRIS/VA) | Pencatatan pembayaran manual di aplikasi (lokal) | Pasar: QRIS/transfer/VA + verifikasi | 🔴 | **P3** |
| G-21 | Multi-cabang, ruang, kapasitas, waitlist | Satu perangkat, tanpa ruang/cabang/daftar tunggu | Pasar software besar; di luar positioning offline-first | ⚪ | **P3** |
| G-22 | Laporan margin/laba & pendapatan diterima di muka | Tidak ada laporan laba/margin; prepaid draft menyatakan tidak ada revenue recognition | Pasar menonjolkan laporan laba/arus kas; berguna tapi bukan syarat adopsi awal | ⚪ | **P3** |

### 4.2 Yang SUDAH SESUAI / JADI KEKUATAN (pertahankan)

| Kekuatan Lespri | Nilai pasar |
|---|---|
| Offline-first, data lokal, tanpa server, privasi lokal | Segmen bimbel kecil/agen les yang tidak mau langganan cloud dan sering tanpa internet stabil |
| Pola jadwal mingguan rutin + deteksi konflik tutor/murid + validasi ketersediaan tutor | Kebutuhan dasar yang sudah beres; jangan dirusak saat menambah kalender sesi |
| Snapshot tarif & honor di presensi; tutor pengganti tercatat di snapshot | Dasar transparansi finansial; tinggal dipisahkan dari kehadiran murid |
| Backup ZIP CSV, migrasi dengan backup otomatis, reset data | Kepercayaan & keamanan data lokal |
| Pengingat WhatsApp berbasis template (manual deep link) | Sudah sesuai kebiasaan pasar; bisa diperluas ke tagihan/kuota |
| Kesederhanaan alur untuk operasi harian | Pasar software besar sering terlalu berat untuk pemilik satu orang; UX ringan adalah pembeda |

---

## 5. Opsi Strategi Mengatasinya

### 5.1 Akar masalah: empat konsep yang sekarang menyatu

Saat ini di Lespri: **sesi = presensi = tagihan = honor**.

Pasar memisahkan empat hal yang sering berbeda waktunya:

```text
(a) Sesi terjadwal (kemunculan)        -> tanggal/hari libur, ekstra, pengganti
(b) Kehadiran murid                    -> hadir/izin/sakit/alpa/libur; dasar hak & tagihan
(c) Kehadiran tutor                    -> hadir/tidak; dasar honor (walau murid 0)
(d) Komitmen komersial (mode tagihan)  -> pascabayar / bulanan flat / paket kuota
```

Selama empat hal ini dipaksa masuk ke satu tabel `Presensi`, setiap fitur baru harus
menambah kondisi khusus di banyak layar dan perhitungan → **spageti**. Jadi strategi
utamanya: **bentuk lapisan Sesi & Kehadiran terlebih dahulu**, lalu mode-mode bisnis
menjadi "kebijakan" di atasnya.

### 5.2 Opsi strategi arsitektur (pilih satu arah)

| Opsi | Ide | Kelebihan | Kekurangan / risiko | Rekomendasi |
|---|---|---|---|---|
| **S1 — Sesi & Kehadiran sebagai inti baru (bertahap)** | Tambah entitas `Sesi` (kemunculan), `KehadiranMurid`, `KehadiranTutor`. Mode `BULANAN_FLAT` dan `PAKET_KUOTA` memakai ini; `PASCABAYAR` lama dipertahankan lewat adaptor | Menutup mayoritas pasar; fondasi bersih untuk klasikal, pengganti, cuti; tidak mengubah data lama | Perlu migrasi/pemetaan `Presensi` lama + disiplin agar tidak ada dua sumber kebenaran permanen | **Ya — jadikan target arsitektur** |
| **S2 — Perluas `PLANNING_PREPAID` menjadi semua model** | Paket kuota fleksibel dengan periode, carry-over, auto-renew, ongkos | Satu domain "paket" untuk semua | Memaksakan konsep kuota ke bulanan flat (absen tetap bayar) dan honor tutor; aturan menumpuk di satu tempat → rawan spageti | Tidak sendiri; `PAKET_KUOTA` boleh memakai arah prepaid, tetapi bulanan flat & honor tetap butuh Sesi |
| **S3 — Rule engine / builder aturan penuh** | Pengguna menyusun aturan bebas (libur, ganti, hangus, honor, dsb.) | Fleksibilitas maksimum | UX berat untuk target pengguna; kombinatorial kasus sulit diuji; over-engineering | Tunda; beri **preset** dulu, bukan rule builder |
| **S4 — Tetap pascabayar, dokumentasikan workaround** | Jual ke segmen yang cocok dengan Lespri sekarang | Nol risiko | Kehilangan mayoritas model pasar (bulanan flat, honor standby, klasikal) | Tidak disarankan untuk tujuan "akomodir pasar" |

### 5.3 Opsi strategi per area gap

#### A. Model tagihan bulanan flat (G-01, G-02, G-03, G-16)

| Opsi | Cara | Kapan cocok |
|---|---|---|
| **A1 — Tagihan periode flat** (rekomendasi) | Saat periode dibuat, hitung sesi terjadwal dalam periode × tarif → tagihan di muka untuk **jumlah pertemuan dalam paket** (mis. 8). Absensi murid tidak mengubah tagihan. Kemunculan ekstra di luar kuota diputuskan: `LIBUR` (tidak ditagih) atau `EKSTRA` (item tagihan tambahan) | Model paling populer; mayoritas les privat & bimbel reguler |
| **A2 — Tagihan pascabayar dengan status hadir** | Tetap menagih di akhir dari sesi + status murid; absen dikenai biaya | Mirip A1 tetapi pembayaran akhir; kas lembaga lebih lambat; pasar lebih suka di muka |
| **A3 — Paket kuota murni** (PLANNING_PREPAID) | Beli N sesi; potong hanya saat murid hadir | Cocok untuk model B/paket pertemuan; **bukan** pengganti A1 untuk kehadiran kurang (di kuota, absen tidak memotong kuota, jadi sisa bisa dipakai lagi — berbeda dari "bayar tetap sama") |

**Rekomendasi:** dukung **A1 (`BULANAN_FLAT`)** dan **A3 (`PAKET_KUOTA`)**, pertahankan
**pascabayar** untuk model C. Jangan menambal tagihan pascabayar; buat **item tagihan
generik** (lihat 6.3) agar ketiga mode memakai alur pembayaran dan koreksi yang sama.

**Kebijakan "lebih dari jadwal" (G-03):** per enrollment/program pilih preset:

- `LEBIH_LIBUR` (default pasar): kemunculan melebihi kuota periode otomatis ditandai
  `LIBUR`; tidak ditagih; tutor tidak dijadwalkan (kecuali lembaga tetap menugaskan →
  atur honor libur secara terpisah).
- `LEBIH_TAGIH_EKSTRA`: kemunculan ekstra ditandai `EKSTRA`, masuk item tagihan
  tambahan; honor tutor tetap dihitung bila tutor hadir.

Admin perlu satu layar konfirmasi per periode: “Oktober punya 9 kemunculan untuk paket
8 pertemuan. Pilih [Libur] atau [Tagih ekstra]”. Default mengikuti preset.

**Masuk tengah bulan / prorata (G-16):** pilihan preset: `MULAI_BULAN_PENUH` (default
sederhana) atau `PRORATA` berdasarkan sisa kemunculan terjadwal. Diskon, biaya
pendaftaran, transport sebaiknya berupa **item terpisah** di ledger tagihan, bukan kolom
khusus di setiap mode.

#### B. Kalender sesi, kehadiran, sesi pengganti, cuti (G-03..G-07)

| Opsi | Ide | Kelebihan | Kekurangan |
|---|---|---|---|
| **B1 — Sesi konkret per tanggal** (rekomendasi) | Dari pola `Jadwal` mingguan, buat record `Sesi` nyata untuk horizon (mis. 4–8 minggu ke depan; otomatis diperpanjang). Tiap `Sesi` punya status `TERJADWAL / LIBUR / EKSTRA / DIBATALKAN / TERLAKSANA`, tutor, dan tautan ke sesi asal bila pengganti | Paling jelas untuk admin (kalender), mendukung pengganti/ekstra/cuti/kuota bulanan; auditable | Menambah baris (murah untuk SQLite) dan perlu mekanisme perpanjangan horizon & reconcile pengingat |
| **B2 — Kemunculan dihitung on-the-fly + tabel eksepsi** | Seperti sekarang (pola + tanggal), simpan hanya pengecualian (libur/pindah) | Data lebih sedikit | Query rekap & kalender rumit; rawan beda tafsir; sulit menautkan pengganti |

**Rekomendasi B1**, karena sumber pasar (Lesan, Bukujanji, Arton) memang bekerja
dengan sesi per tanggal; untuk offline-first SQLite, baris sesi tidak masalah performa.

**Opsi model sesi pengganti (G-04, G-05):**

| Opsi | Cara | Kelebihan | Kekurangan |
|---|---|---|---|
| **M1 — Hak ganti (kredit pengganti)** (rekomendasi) | Kehadiran murid `IZIN`/`SAKIT` (sesuai kebijakan) membuat **hak ganti** 1:1 yang tertaut ke sesi asal. Hak ganti dijadwalkan ke sesi pengganti (`Sesi` jenis `PENGGANTI`, ditautkan ke sesi asal) lalu ditutup saat murid hadir atau hangus saat kedaluwarsa. `ALPA` tidak membuat hak | Fleksibel untuk privat & klasikal (bisa ikut kelas lain); melacak hak, kuota, dan hangus; sesuai praktik ASIS (kode G) | State tambahan (status hak: tersedia/terjadwal/terpakai/hangus) |
| **M2 — Pindah sesi (reschedule langsung)** | Sesi asal dipindah tanggalnya, tidak membuat hak kredit | Sederhana untuk privat 1:1 | Tidak cocok untuk klasikal (kelas tetap jalan) atau ikut kelas lain; sulit bila murid ganti mapel |

**Rekomendasi M1** dengan UI sederhana: di presensi murid pilih izin/sakit → aplikasi
menawarkan “Buat jadwal pengganti” (atau “Hanguskan”); di kalender ada penanda sesi
pengganti. Aturan (preset kebijakan):

- `KETAT`: izin/sakit = hangus (tidak ada ganti), hanya libur lembaga yang wajib ganti.
- `STANDAR` (rekomendasi default): ganti untuk izin/sakit dengan kabar ≥24 jam, maks.
  2 kali/bulan, dipakai dalam periode berjalan.
- `LONGGAR`: ganti untuk izin/sakit kapan pun dalam paket aktif / bawa ke bulan
  berikutnya (carry-over).
- Alpa tanpa kabar: tidak dapat ganti (semua preset).
- Libur karena lembaga/tutor berhalangan: **wajib** dapat ganti (semua preset), dengan
  honor tutor mengikuti aturan honor.

**Cuti/freeze (G-07):** opsi sederhana = status `CUTI` pada **enrollment/paket** (bukan
status murid), dengan tanggal mulai & selesai; sesi yang jatuh pada rentang cuti otomatis
`LIBUR` dan tidak menagih/menghitung hak ganti; masa aktif paket bulanan (jika ada batas
tenggang) diperpanjang sesuai lama cuti. Jangan memakai `Murid.status = Nonaktif` karena
cascade mematikan semua jadwal dan tidak membedakan murid berhenti vs cuti sementara.
Preset: `CUTI_TIDAK_ADA` / `CUTI_MAKS_30_HARI_1X` (pasar).

**Kode kehadiran:** `HADIR`, `IZIN`, `SAKIT`, `ALPA`, `LIBUR`, `PENGGANTI`. Untuk
kecepatan input, default semua peserta `HADIR`; admin hanya menandai pengecualian
(satu-dua ketukan), lalu konfirmasi sesi selesai. Ini menjaga UX tetap ringan.

#### C. Honor tutor & kehadiran tutor (G-09..G-13)

| Opsi | Ide | Kelebihan | Kekurangan |
|---|---|---|---|
| **H1 — `KehadiranTutor` per sesi** (rekomendasi) | Setiap `Sesi` punya status kehadiran tutor (`HADIR`, `TIDAK_HADIR`, `DIBATALKAN_LEMBAGA`, opsional `TERLAMBAT`/`MENGGANTI`). Honor dihitung dari kehadiran tutor × tarif/policy. Tutor hadir + 0 murid = tetap dibayar (default) | Memenuhi survei pasar (honor per kehadiran, klasikal kosong); tidak bergantung presensi murid; mendukung pengganti & pembatalan | Perlu input kehadiran tutor terpisah (minimal 1 ketukan per sesi) dan migrasi data lama |
| **H2 — Honor dari presensi murid + tombol "honor standby" manual** | Tambah catatan manual honor tanpa sesi | Cepat dibuat | Data ganda, rawan lupa, honor tidak sinkron dengan sesi; tidak menyelesaikan klasikal | 
| **H3 — Modul payroll/gaji penuh** | Gaji tetap, slip, pajak, tunjangan | Lengkap | Terlalu berat untuk V1; risiko spageti | 

**Rekomendasi H1**, dengan **kebijakan honor** per tutor/enrollment (sealed class di
domain, bukan `if` tersebar):

- Skema awal yang dicakup: **per sesi (flat)** — sudah ada; tambahkan **per jam**
  (durasi × tarif) dan opsional **tetap bulanan** di fase berikutnya.
- Aturan kehadiran:
  - tutor `HADIR` → dibayar penuh meski 0 murid (default, bisa dimatikan per tutor);
  - tutor `TIDAK_HADIR` → 0 (bila diganti tutor lain, honor ke tutor pengganti yang
    tercatat hadir);
  - sesi `DIBATALKAN_LEMBAGA` → contoh preset 0% / 50% / 100% (pasar: 50% untuk
    pembatalan mendadak);
  - sesi `LIBUR` terjadwal (kuota lebih) → 0 bila tutor tidak ditugaskan; bila tutor
    tetap ditugaskan datang, ikut aturan `HADIR`.
- **Klasikal:** satu `Sesi` = satu honor tutor (bukan per murid), berapa pun jumlah
  murid yang hadir.
- Alur verifikasi tetap seperti sekarang: estimasi → dipilih/dibayar → terkunci; koreksi
  lewat record koreksi (bukan hapus). Honor dihitung dari `KehadiranTutor`, bukan
  `Presensi` lama.

**Transisi dari data lama:** untuk data `Presensi` historis, petakan menjadi sesi
`TERLAKSANA` + kehadiran murid `HADIR` + kehadiran tutor `HADIR` (tutor snapshot), sehingga
estimasi/riwayat honor lama tetap konsisten; detail dan pembayaran lama tidak diubah.

#### D. Klasikal / kelompok (G-08)

| Opsi | Ide | Kelebihan | Kekurangan |
|---|---|---|---|
| **K1 — Entitas `Kelas` + peserta** (rekomendasi minimal) | `Kelas` (nama, mapel, jenjang, tutor default, pola jadwal, tarif per murid) + `PesertaKelas` (murid, tanggal mulai/keluar, tarif murid bila beda). Sesi dibuat dari jadwal kelas; presensi per peserta; honor tutor sekali per sesi | Benar secara model; mendukung 0 murid, honor sekali, tagihan per murid (bulanan/kuota) | Penyesuaian di layar jadwal/presensi/tagihan; jangan sampai merusak alur privat 1:1 yang sudah nyaman |
| **K2 — Kelompokkan `Jadwal` privat via `grupId`** | Beberapa jadwal murid dengan tutor/waktu sama diberi grup; honor dihitung sekali per grup | Perubahan skema kecil | Rawan salah hitung (jadwal bisa berubah sendiri-sendiri), bentrok/validasi ketersediaan berlapis, edit satu murid memengaruhi grup; tidak mendukung kelas kosong tanpa murid | 
| **K3 — Tunda klasikal** | Fokus privat 1:1 dulu | Rilis lebih cepat | Tidak memenuhi kebutuhan klasikal yang disebut pemilik | 

**Rekomendasi K1 minimal** (tanpa ruang, kapasitas, daftar tunggu dulu). Kelas punya
minimal satu peserta untuk dibuat; bila semua peserta tidak hadir, sesi tetap ada dan
tutor hadir tetap dibayar.

#### E. Paket kuota prabayar & fitur komersial lain (G-14..G-17)

- **Paket kuota** tetap berjalan sesuai arah `PLANNING_PREPAID.md`, tetapi **disatukan
  dengan Sesi baru**: pemakaian kuota terjadi saat sesi `TERLAKSANA` + murid `HADIR`
  (atau `PENGGANTI`), bukan langsung dari `Presensi`. Masa berlaku paket dihitung dari
  tanggal beli/sesi pertama; dukungan cuti memperpanjang.
- **Jangan implementasikan `PLANNING_PREPAID` apa adanya sebelum keputusan arsitektur
  S1/S2**, agar tidak membangun ledger paket ketiga yang terpisah lalu ditinggalkan.
- **Perpanjangan & pengingat**: buat tagihan periode berikutnya dalam status draft
  (satu tombol “Buat tagihan bulan depan”); pengingat WhatsApp untuk tagihan jatuh tempo
  dan sisa paket ≤2 sesi. Tanpa auto-debit.
- **Biaya pendaftaran, ekstra, transport, diskon**: item baris di tagihan (bukan field
  baru tersebar). Prorata & diskon sebagai preset/opsi nominal manual.

#### F. Kanal & otomasi (G-18..G-22) — jangan dikerjakan sebelum P0/P1

- **Portal siswa/wali/tutor**: ikuti `PLANNING_LOGIN_TUTOR_SISWA.md` (lokal dulu). Portal
  multi-perangkat tetap digate sebagai Opsi B dan jangan dicampur ke rilis inti.
- **Pengingat & rekap**: perluas template WhatsApp yang sudah ada; rekap kehadiran
  bulanan per murid siap kirim sebelum tagihan periode berikutnya.
- **QR check-in, pembayaran online, multi-cabang, laporan laba**: tunda (P2/P3); catat
  sebagai backlog, jangan menambah kompleksitas domain inti.

### 5.4 Opsi pendekatan migrasi data lama

| Opsi | Cara | Risiko | Kecepatan | Rekomendasi |
|---|---|---|---|---|
| **MIG-A — Strangler** | Tabel & alur lama (`Presensi`, `DetailTagihan`, `DetailPembayaranHonor`) tetap untuk data historis & mode pascabayar; tabel baru (`Sesi`, kehadiran, item tagihan, honor) untuk mode baru. Facade menyatukan tampilan | Dua mesin bisa hidup lama → spageti jika tidak dipensiunkan | Rilis cepat | Hanya jika harus rilis cepat; wajib ada gate pensiun |
| **MIG-B — Refactor inti penuh** | Semua mode (termasuk pascabayar) pindah ke `Sesi` + `KehadiranMurid` + `KehadiranTutor`; migrasi `Presensi` lama ke tabel baru, riwayat pembayaran dipetakan; layar & test lama disesuaikan | Paling berisiko saat migrasi, butuh test regresi lengkap | Lebih lama | **Disarankan** — lakukan **sebelum** `PLANNING_PREPAID` diimplementasikan; saat ini utang teknisnya masih murah |
| **MIG-C — Tambal `Presensi`** | Tambah kolom status, sesiId, tutorHadir, dsb. ke `Presensi` | Paling cepat tetapi melanggar tujuan "tidak spageti"; aturan bulanan flat & klasikal tetap tidak muat | Cepat | Tolak |

**Rekomendasi:** **MIG-B** dengan backup otomatis yang sudah ada (`MigrationManager`),
disertai test migrasi + restore CSV. Bila ingin rilis lebih cepat dengan risiko lebih
kecil, pilih **MIG-A** tetapi tetapkan batas waktu pensiun alur lama dan jangan
menambah mode baru di jalur lama.

### 5.5 Strategi UX (agar tidak mengorbankan kenyamanan)

1. **Tiga pilihan mode dengan bahasa manusia, bukan istilah teknis** saat membuat
   jadwal/paket murid:
   - “Bayar per pertemuan yang hadir” (pascabayar — default lama)
   - “Paket bulanan, bayar tetap tiap bulan” → pilih frekuensi 1x/2x/3x seminggu (4/8/12
     pertemuan per bulan)
   - “Paket pertemuan prabayar” → jumlah sesi + masa berlaku
2. **Preset kebijakan, bukan rule builder**: pilihan seperti “Ketat / Standar / Longgar”
   untuk ganti sesi, “Libur / Tagih ekstra” untuk kelebihan jadwal, “Tutor tetap
   dibayar walau kelas kosong” on/off. Advanced config dilipat di “Pengaturan lanjutan”.
3. **Operasi harian cukup 1 layar**: di hari sesi, admin melihat daftar sesi; default
   semua murid `HADIR` dan tutor `HADIR`; admin hanya menandai pengecualian lalu simpan.
   Tidak ada pertanyaan tentang mode/kuota di layar presensi.
4. **Dashboard aksi** (sudah ada polanya) ditambah tugas baru: “Periode Oktober punya 9
   kemunculan (lebih 1)”, “3 hak ganti akan hangus”, “Tagihan bulan depan belum
   dibuat”, “Honor 4 sesi belum dibayar”.
5. **Rekap transparan**: detail sesi menunjukkan status murid, status tutor, libur/ekstra/
   pengganti, item tagihan, dan honor — satu layar, tanpa istilah internal.
6. **Kompatibilitas**: murid lama tetap jalan tanpa mengubah data; mode lama tetap
   default sampai admin memilih mode baru.

### 5.6 Ringkasan rekomendasi per gap

| Gap | Strategi yang disarankan | Opsi cadangan |
|---|---|---|
| G-01, G-02 | Mode `BULANAN_FLAT` + tagihan item; absensi tidak mengubah tagihan | Tagihan pascabayar dengan biaya absen (kurang cocok pasar) |
| G-03 | Kebijakan `LEBIH_LIBUR` / `LEBIH_TAGIH_EKSTRA` per enrollment + konfirmasi per periode | Libur global tanpa opsi ekstra (lebih kaku) |
| G-04, G-05 | Sesi konkret + hak ganti (M1) dengan preset aturan | Pindah sesi langsung (M2) untuk privat 1:1 |
| G-06 | Status kehadiran H/I/S/A/L/G dengan default hadir | Hanya biner + catatan (tidak cukup) |
| G-07 | Cuti/freeze di level enrollment/paket | Nonaktifkan murid (tidak disarankan; cascade jadwal) |
| G-08 | Kelas + peserta (K1 minimal) | Tunda klasikal (K3) |
| G-09..G-11 | `KehadiranTutor` per sesi + honor dari kehadiran tutor | Honor manual standby (H2; tidak disarankan) |
| G-12, G-13 | Kebijakan honor: per sesi dulu, lanjut per jam/fixed; aturan batal/pengganti/0 murid | Payroll penuh (H3; tunda) |
| G-14 | Paket kuota di atas Sesi baru; revisi PLANNING_PREPAID | Implementasi draft apa adanya (tidak disarankan) |
| G-16 | Item tagihan generik (pendaftaran, ekstra, diskon, transport) | Field khusus per kasus (spageti) |
| G-17 | Perluas template WA + tagihan draft periode berikutnya | Manual penuh |
| G-18..G-22 | Tunda; ikuti rencana login & backlog | Kerjakan paralel (risiko fokus & kompleksitas) |

---

## 6. Target Arsitektur & Model Data (Ringkas, untuk Diskusi)

### 6.1 Alur konseptual

```text
                      +---------------------------+
                      |  Enrollment / Paket Murid |
                      |  (mode tagihan, aturan)   |
                      +-------------+-------------+
                                    | menghasilkan
                                    v
+----------+   pola    +-----------+------------+   kehadiran   +------------------+
|  Jadwal  |---------->|  Sesi (kemunculan)     |-------------->| KehadiranMurid   |--+
+----------+  mingguan | TERJADWAL/LIBUR/EKSTRA |               | H/I/S/A/L/G      |  |
                       | DIBATALKAN/TERLAKSANA  |               +------------------+  |
                       | penggantiDari, tutor   |                                     |
                       +-----------+------------+                                     |
                                   | kehadiran                                         |
                                   v                                                  v
                       +------------------------+                         +----------------------+
                       | KehadiranTutor         |                         | Tagihan + Item       |
                       | HADIR/TIDAK_HADIR/...  |                         | (bulanan, ekstra,    |
                       +-----------+------------+                         |  pendaftaran, diskon)|
                                   |                                        +----------+-----------+
                                   v                                                   |
                       +------------------------+                                     v
                       | Honor Tutor (ledger)   |                         +----------------------+
                       | estimasi -> dibayar    |                         | Pembayaran Tagihan   |
                       +------------------------+                         +----------------------+
```

Prinsip: **satu kejadian dicatat sekali** (sesi & kehadiran), lalu dipakai berkali-kali
untuk tagihan, honor, rekap, dan portal.

### 6.2 Entitas baru / perubahan (konsep, bukan DDL final)

| Entitas | Isi pokok | Catatan |
|---|---|---|
| `Enrollment` (atau `PaketMurid`) | murid, mapel, tutor default, mode (`PASCABAYAR`/`BULANAN_FLAT`/`PAKET_KUOTA`), kuota per periode, tarif murid, mulai, aturan lebih, aturan ganti, cuti | Bisa melekat pada `Jadwal` untuk V1, tetapi entitas terpisah lebih rapi saat 1 murid punya beberapa jadwal |
| `Sesi` | jadwal/kelas, tanggal, jam (snapshot), tutor ditugaskan, status, `isEkstra`, `penggantiDariSesiId`, periode tagihan | Menjawab G-03/G-04/G-06 |
| `KehadiranMurid` | sesi, murid, status (H/I/S/A/L/G), hak ganti terkait, catatan | Unik `(sesi, murid)` |
| `HakGanti` | murid, sesi asal, status (tersedia/terjadwal/terpakai/hangus), kedaluwarsa, sesi pengganti | Menjawab G-04/G-05 |
| `KehadiranTutor` | sesi, tutor, status, jam, catatan | Menjawab G-09/G-10 |
| `Kelas` + `PesertaKelas` | nama, mapel, jenjang, tutor default, pola jadwal, tarif per murid, peserta | Menjawab G-08 |
| `Tagihan` + `ItemTagihan` | tagihan lama tetap; item generik: `presensi`/`sesi`/`bulanan`/`ekstra`/`pendaftaran`/`diskon`/`transport` | Menjawab G-01/G-02/G-16; pembayaran & koreksi tetap pakai `PembayaranTagihan` |
| `HonorTutor` (ledger) | sesi, tutor, jenis honor, nominal, status estimasi/dibayar, koreksi | Menjawab G-11/G-12/G-13; menggantikan ketergantungan ke `Presensi` |
| `CutiPaket` / field cuti di Enrollment | mulai, selesai, alasan | Menjawab G-07 |

Catatan kompatibilitas: data `Presensi` lama dipetakan ke `Sesi` + `KehadiranMurid(HADIR)`
+ `KehadiranTutor(HADIR)`; `DetailTagihan`/`DetailPembayaranHonor` lama tetap sebagai
riwayat atau dipetakan ke item/ledger baru — keputusan teknis final di draft eksekusi.

### 6.3 Domain logic: kebijakan sebagai objek, bukan `if` tersebar

```kotlin
sealed interface BillingMode {
    data object Pascabayar : BillingMode
    data class BulananFlat(
        val kuotaPeriode: Int,
        val aturanLebih: AturanLebih,   // LIBUR | TAGIH_EKSTRA
        val aturanCuti: AturanCuti
    ) : BillingMode
    data class PaketKuota(val jumlahSesi: Int, val masaBerlakuHari: Int?) : BillingMode
}

sealed interface MakeupPolicy {
    data object TidakAda : MakeupPolicy
    data class KuotaPerBulan(val maks: Int, val batasJam: Int, val masaBerlakuHari: Int) : MakeupPolicy
    data class BebasDalamPaket(val batasJam: Int) : MakeupPolicy
}

sealed interface HonorPolicy {
    data class PerSesi(
        val honor: Int,
        val bayarSaatNolMurid: Boolean,
        val persenSaatDibatalkanLembaga: Int
    ) : HonorPolicy
    data class PerJam(val tarifPerJam: Int /* ... */) : HonorPolicy
    // Bulanan tetap menyusul
}
```

Aturan main: setiap mode/kebijakan adalah fungsi murni yang diuji unit (mis.
`HitungTagihanPeriode`, `HitungHakGanti`, `HitungHonorSesi`), sehingga tidak ada logika
finansial bercabang di dalam Composable/ViewModel. Ini yang mencegah spageti.

---

## 7. Prioritas & Roadmap yang Disarankan

| Tahap | Isi | Gap yang ditutup | Alasan urutan |
|---|---|---|---|
| **R0 — Keputusan & desain** | Putuskan MIG-A/MIG-B, preset kebijakan, prioritas klasikal; finalkan entitas & migrasi | – | Menghindari membangun di atas fondasi yang akan dibongkar |
| **R1 — Fondasi Sesi + Kehadiran + Honor** | `Sesi` dari pola jadwal, `KehadiranMurid` (H/I/S/A/L/G), `KehadiranTutor`, honor dari kehadiran tutor (termasuk 0 murid), migrasi data lama, backup | G-06, G-09, G-10, G-11 (inti), G-04 dasar | Fondasi untuk semua mode lain |
| **R2 — Bulanan Flat + Sesi Lebih + Pengganti** | `BULANAN_FLAT`, tagihan item, aturan `LEBIH_LIBUR`/`LEBIH_TAGIH_EKSTRA`, hak ganti + preset, cuti/freeze, prorata opsional | G-01, G-02, G-03, G-04, G-05, G-07, G-16 | Menutup model paling populer |
| **R3 — Klasikal/kelompok** | `Kelas` + `PesertaKelas`, presensi per peserta, honor sekali per sesi, tagihan per murid | G-08 (dan menguatkan G-10) | Melengkapi model klasikal yang disebut survei |
| **R4 — Paket Kuota & aturan honor lanjutan** | Integrasikan `PLANNING_PREPAID` ke Sesi; aturan batal 50%, tutor pengganti, honor per jam/fixed; peringatan sisa paket/periode | G-12, G-13, G-14, G-15 | Memanfaatkan fondasi yang sudah ada |
| **R5 — Kanal & nilai tambah** | Tagihan draft periode berikutnya + pengingat WA, rekap bulanan, portal (rencana login), laporan sederhana | G-17, G-18, G-22 | Setelah alur inti stabil |

**Quick win vs fondasi:**

- Tidak ada quick win aman untuk honor klasikal/0 murid atau tagihan bulanan flat tanpa
  menyentuh konsep Sesi/Kehadiran. Menambal `Presensi` hanya memindahkan masalah.
- Quick win yang aman: perbaikan teks/aturan & preset kebijakan di dokumen (FAQ),
  penambahan template pengingat, dan pemetaan data lama — semuanya bagian dari R1–R2.

---

## 8. Keputusan yang Perlu Dikonfirmasi Pemilik

| ID | Pertanyaan | Opsi | Dampak |
|---|---|---|---|
| K-01 | Segmen mana yang diprioritaskan lebih dulu? | (a) Les privat 1:1 & bimbel kecil, (b) klasikal/kelompok, (c) keduanya | Menentukan apakah R3 (Kelas) masuk rilis awal atau setelah R2 |
| K-02 | Jalur migrasi inti | MIG-B refactor penuh (disarankan) vs MIG-A strangler dengan batas waktu | Effort & risiko rilis |
| K-03 | Tingkat konfigurasi kebijakan | Preset saja (Ketat/Standar/Longgar) vs bisa diubah detail per murid | UX vs fleksibilitas |
| K-04 | Prioritas setelah R2 | Klasikal (R3) vs paket kuota/prepaid (R4) vs portal/kanal (R5) | Urutan roadmap |
| K-05 | `PLANNING_PREPAID.md` | Lanjutkan setelah Sesi ada (rekomendasi) vs implementasi terpisah sekarang | Menghindari dua ledger |
| K-06 | Honor tutor | Cukup per sesi + aturan 0 murid/batal dulu, atau langsung per jam & tetap bulanan? | Kompleksitas R1/R4 |
| K-07 | Cuti/freeze & prorata | Perlu di R2 atau tunda? | Cakupan rilis bulanan flat |

---

## 9. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Refactor Sesi/Kehadiran merusak data/alur lama | Kehilangan data atau fitur admin rusak | Backup pra-migrasi (`MigrationManager`), migrasi aditif + pemetaan `Presensi`, test regresi seluruh alur lama, rilis bertahap |
| Terlalu banyak mode & aturan → UX berat | Pengguna bingung, adopsi turun | Tiga kartu mode, default cerdas, preset (bukan rule builder), advanced dilipat |
| Duplikasi ledger (tagihan/honor) | Spageti & selisih angka | Satu ledger item tagihan dan satu ledger honor; hapus/pensiunkan jalur lama sesuai gate |
| Honor ganda untuk kelas klasikal | Kelebihan bayar | Honor dihitung per `Sesi` × `KehadiranTutor`, bukan per murid; test unit kasus grup |
| Sesi pengganti disalahgunakan (hak hangus/berulang) | Sengketa & beban tutor | Preset batas waktu, kuota/bulan, masa berlaku, audit trail sesi asal → pengganti |
| Menambah fitur yang tidak dipakai segmen | Waktu habis, kode gemuk | Roadmap P0→P3; tunda portal/QR/pembayaran online/multi-cabang sampai P0–P1 stabil |
| Menganggap PLANNING_PREPAID sudah cukup | Salah sasaran pasar | Revisi prepaid setelah keputusan Sesi; dokumentasikan perbedaan bulanan flat vs kuota |
| Data CSV/backup lama tidak kompatibel | Restore gagal | Versi format backup, pemetaan CSV baru/opsional, test impor lama |

---

## 10. Sumber Riset

**Sumber primer**
- Survei pasar pemilik proyek, 27 Desember 2026 (rangkuman di bagian 2).

**Artikel praktik & penyedia administrasi bimbel**
- Wawasan ASIS — *Tagihan Les Bulanan dan Paket Pertemuan: Cara Mengelola*:
  https://asis.id/blog/tagihan-les-bulanan
- Wawasan ASIS — *Presensi Murid Les Sesi Pengganti: Cara Mencatat Rapi*:
  https://asis.id/blog/presensi-murid-les-sesi-pengganti
- Wawasan ASIS — *Honor Tutor per Sesi: Cara Menghitung untuk Bimbel*:
  https://asis.id/blog/honor-tutor-per-sesi
- Lesan — *Honor Tutor* (dokumentasi: tarif per sesi/jam/fixed, alur draft → verifikasi → dibayar):
  https://www.lesan.id/docs/honor-tutor
- Lesan — *SPP, Presensi, Honor Tutor & Payroll*:
  https://www.lesan.id/features/operations
- Lesan — *Beda Kebutuhan Presensi Guru dan Siswa di Bimbel*:
  https://lesan.id/blog/presensi-guru-vs-presensi-siswa-kebutuhan-beda
- Gadjian — *Perhitungan Gaji Guru Bimbel dan Kursus*:
  https://www.gadjian.com/blog/2022/06/30/cara-menghitung-gaji-guru-bimbel-kursus/

**Syarat & ketentuan / kebijakan lembaga les (contoh praktik)**
- Annaj Macademy — T&C (paket 4/8/12 sesi per bulan, berlaku 30 hari):
  https://annajmacademy.com/terms-conditions
- Britemy — Syarat & Ketentuan (4–20 sesi/bulan, langganan 1–12 bulan):
  https://britemy.com/en/syarat-ketentuan
- EduPoint — Syarat & Ketentuan (pembatalan 24 jam, cuti 30 hari, masa aktif deposito + tenggang):
  https://edupoint.id/id/syarat-ketentuan
- Edulob — Syarat & Ketentuan Layanan (cuti maks. 30 hari sekali/paket, tidak surut):
  https://edulob.com/syarat-ketentuan
- Edubia — Ketentuan Layanan & FAQ sesi batal bisa diganti (tenggang 45 hari, pindah jadwal ≥24 jam):
  https://edubia.com/ketentuan · https://edubia.com/tanya/apakah-sesi-les-yang-batal-bisa-diganti
- Bimbel Sky — Terms & Conditions (SPP tidak dikembalikan/dikompensasi karena tidak hadir):
  https://bimbelsky.com/terms.php
- Les Privat Insan — Pembayaran (4/8/12 sesi per bulan + transportasi):
  https://lesprivatinsan.com/pembayaran
- Prestasimu — Paket les (8 sesi/bln, 12 sesi/bln): https://prestasimu.id/paket-les
- SainsPiq — Biaya les privat (paket 4/8/12 sesi per bulan): https://sainspiq.com/biaya-les-privat

**Software manajemen bimbel (pembanding fitur)**
- Tutorio — https://tutorio.id/
- Schoolory — https://schoolory.com/id/aplikasi-manajemen-bimbel
- Happy Kamper — https://happykamper.io/id/solutions/bimbel
- Arton Tutor — https://www.artonlabs.com/store/app-arton-tutor/
- RAKU — https://getraku.id/
- KasirXpert (paket pertemuan & bulanan) — https://kasirxpert.com/solusi/tempat-les
- Bukujanji (paket pertemuan/membership) — https://www.bukujanji.com/id/sistem-booking/kelas

---

## 11. Penutup

Pasar tidak meminta Lespri menjadi seperti software cloud besar. Yang diminta adalah
**model bisnis inti yang benar**: murid membayar paket bulanan/pertemuan (absen tetap
dibayar), sesi bisa libur/ekstra/ganti, dan tutor dibayar dari kehadirannya (termasuk
kelas kosong dan klasikal). Semua itu bertumpu pada satu perbaikan konseptual:
**pisahkan Sesi, Kehadiran Murid, Kehadiran Tutor, dan Komitmen Komersial** — lalu
jadikan mode bisnis sebagai kebijakan di atasnya. Dengan begitu Lespri bisa mengakomodir
mayoritas pasar tanpa spageti dan tetap ringan dipakai.
