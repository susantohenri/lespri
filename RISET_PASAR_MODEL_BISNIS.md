# Riset Pasar & Model Bisnis Lespri

**Status:** Riset, keputusan pemilik, dan rekomendasi arsitektur — belum ada perubahan kode
**Tanggal:** 28 Desember 2026 (revisi keputusan pemilik)
**Objek:** aplikasi `lespri` (repo ini)
**Dokumen terkait:** [README.md](README.md), [FAQ.md](FAQ.md), [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md)

**Catatan konsolidasi:** dokumen rencana lama untuk paket prabayar, login tutor/siswa, dan les
klasikal telah dihapus. Informasi penting dari ketiganya diringkas di dokumen ini (bagian 5.3
D–F). Prioritas **P2** dipindahkan ke [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md) untuk
sprint berikutnya, sedangkan **P3 dihapus** dari cakupan.

Dokumen ini merangkum riset pasar model bisnis les/bimbel di Indonesia, membandingkannya
dengan kondisi kode Lespri **per 28 Desember 2026**, lalu merumuskan model bisnis target
yang mengakomodir sebanyak mungkin kebutuhan pasar tanpa membuat UX rumit atau aturan
bercabang.

---

## 1. Ringkasan Eksekutif

### 1.1 Temuan utama

1. **Pasar punya dua sisi yang aturannya berbeda.**
   - **Sisi murid/orang tua:** model paling populer adalah **paket bulanan flat**
     (4/8/12 pertemuan per bulan, dibayar di muka) dan **paket kuota prabayar**
     (8/12 pertemuan dengan masa berlaku). Pada keduanya, kehadiran murid tidak
     mengubah kewajiban bayar kecuali lembaga memilih kebijakan potongan/pengganti.
   - **Sisi tutor:** dibayar **per sesi (flat)** berdasarkan kehadiran mengajar; tutor
     yang sudah hadir tetap dibayar penuh meskipun tidak ada murid yang datang
     (kelas kosong/klasikal).
2. **Kode Lespri sudah berkembang sejak riset awal 27 Desember 2026.**
   Fitur **GAP-05** (Pengecualian per tanggal: Libur/Batal/Pindah + sesi pengganti),
   **GAP-06** (kehadiran Izin/Sakit/Alpa), dan **GAP-10** (cuti sementara murid) sudah
   dieksekusi. Skema database saat ini **versi 6**, dengan tabel `ketidakhadiran`,
   `pengecualian_sesi`, kolom cuti murid, dan penanda `nonaktifKarenaCuti`.
3. **Tetapi inti pencatatan masih menyatukan banyak hal di `Presensi`.**
   `Presensi` = sesi terlaksana = dasar tagihan murid = dasar honor tutor, dan hanya
   untuk **satu murid**. Akibatnya:
   - Sesi yang murid tidak hadiri (Izin/Sakit/Alpa) tidak ditagih, padahal pasar
     bulanan flat tetap menagih.
   - Tutor yang datang saat 0 murid tidak punya record kehadiran dan tidak dibayar.
   - Satu sesi klasikal dengan banyak murid belum terwakili: honor akan terhitung per
     murid (atau nol bila tidak ada murid).
   - Sesi terjadwal vs sesi terlaksana vs libur vs sesi pengganti belum menjadi satu
     konsep `Sesi` yang utuh; pengecualian dan kehadiran masih menempel pada `Presensi`.
4. **Rencana prabayar lama belum menutup model paling populer.** Rancangan lama
   (`paket_les` + `pembayaran_paket` + `pemakaian_paket`) sudah benar untuk paket kuota,
   tetapi masih terikat pada `Presensi` dan belum mendukung **paket bulanan flat**,
   klasikal, maupun honor dari kehadiran tutor. Karena produk belum dipakai, rancangan itu
   tidak perlu dipertahankan apa adanya; konsep pentingnya diserap ke fondasi `Sesi`.
5. **Klasikal/kelompok belum ada di kode,** padahal pemilik memilih melayani **privat 1:1
   dan klasikal/kelompok**. Keduanya harus memakai fondasi yang sama agar tidak ada dua
   mesin terpisah: satu `Sesi` bisa punya satu atau banyak `KehadiranMurid`, dengan satu
   `KehadiranTutor` dan satu honor per sesi.

### 1.2 Keputusan pemilik yang sudah final

| Kode | Keputusan | Implikasi |
|---|---|---|
| **K-01** | **Keduanya:** privat 1:1 dan klasikal/kelompok | Fondasi `Sesi` + `KehadiranMurid` dibuat untuk banyak peserta sejak awal (privat = 1 peserta, klasikal = banyak peserta). UI klasikal lengkap menyusul di R3, setelah fondasi dan paket kuota siap |
| **K-02** | **MIG-B:** refactor inti penuh ke `Sesi` + `KehadiranMurid` + `KehadiranTutor` | Semua mode tagihan (termasuk pascabayar) memakai fondasi baru; `Presensi` tidak ditambal. Karena produk belum dipakai, skema baru boleh dibangun bersih tanpa beban kompatibilitas data lokal lama |
| **K-03** | **Preset saja** untuk kebijakan (bukan rule builder/detail per murid) | Pilihan seperti Ketat/Standar/Longgar cukup; detail kebijakan tidak dibuka per murid |
| **K-04** | **R4** dipilih sebagai prioritas setelah R2 | Urutan eksekusi: R0 → R1 → R2 → **R4 (Paket Kuota)** → R3 (Klasikal) → R5/P2 dipisah |
| **K-05** | Rekomendasi diterima: paket prabayar dikerjakan **setelah fondasi Sesi ada** | Rancangan prabayar direvisi memakai `Sesi`/`KehadiranMurid`; jangan bangun ledger paket terpisah lebih dulu |
| **K-06** | Honor tutor **hanya per sesi (flat)** | Skema per jam, tetap bulanan, per jenjang/ukuran kelas, bagi hasil, dan kombinasi dihapus dari cakupan |
| **K-07** | Cek kode sekarang untuk cuti | Kode saat ini sudah punya cuti sebagai `Murid.status = Cuti` dengan `cutiMulai`/`cutiKembali` dan penonaktifan jadwal sementara. Perilaku ini dipertahankan secara konsep dan diadaptasi ke fondasi `Sesi` (lihat 5.3 B) |

**Keputusan tambahan yang juga final:**

- **Izin dengan pemberitahuan sebelum batas waktu:** batas pemberitahuan **configurable**
  dan **default 0 = tidak ada batas**. Tidak di-hardcode 24 jam.
- **Alpa tanpa kabar umumnya tidak dapat ganti:** cukup tampilkan **info di UI** bahwa
  Alpa tidak dapat diganti; pengguna yang ingin memberi kebijakan ganti tidak memilih
  Alpa. **Tidak dibuat config** khusus penggantian Alpa.
- **Kasus honor khusus:** pakai **hanya aturan baris 1** (tutor hadir + 0 murid = tetap
  dibayar penuh). Kasus lain tidak dibuatkan aturan khusus; sediakan **koreksi + catatan**
  (koreksi positif menambah, negatif memotong). Ini menggantikan aturan seperti 50%
  pembatalan, honor sesi lebih panjang, kelas digabung, dan semacamnya.
- **P3 dihapus** dari cakupan; **P2 dipindahkan** ke
  [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md) sebagai rencana sprint berikutnya.

### 1.3 Rekomendasi inti

- **Jangan menambah kolom/flag ke `Presensi`.** Bentuk fondasi baru:
  **Sesi terjadwal** → **Kehadiran Murid** & **Kehadiran Tutor** (terpisah) →
  **Tagihan (item)** dan **Honor (ledger)**.
- **Dukung tiga mode tagihan berdampingan**, dipilih per murid/program, dengan preset
  aturan (bukan rule-builder rumit):
  1. `PASCABAYAR` — perilaku lama (tagih sesi yang hadir/terlaksana).
  2. `BULANAN_FLAT` — **P0**, model paling populer: tagihan tetap per periode, absen
     tetap bayar, aturan sesi lebih = libur atau tagih ekstra, sesi kurang = boleh ganti
     sesuai preset atau hangus.
  3. `PAKET_KUOTA` — paket prabayar N sesi (memakai konsep prabayar lama di atas `Sesi`).
- **Honor tutor dihitung dari kehadiran tutor per sesi** dengan tarif **per sesi flat**:
  satu `Sesi` = satu honor, bukan per murid. Tutor hadir + 0 murid = tetap dibayar penuh.
  Koreksi bernominal positif/negatif + catatan dipakai untuk kasus di luar itu.
- **Klasikal** memakai `Sesi` yang sama: satu sesi, satu tutor, banyak `KehadiranMurid`,
  satu honor. Tanpa kapasitas, ruang, atau daftar tunggu.
- **Prioritas:** fondasi `Sesi` + Kehadiran + Honor (R1), lalu Bulanan Flat + sesi
  lebih + hak ganti + cuti (R2), lalu **Paket Kuota (R4 sesuai K-04)**, lalu UI
  Klasikal (R3). Fitur P2 (portal, laporan, otomasi lanjutan) dipisah ke rencana sprint
  berikutnya. P3 tidak dikerjakan.

### 1.4 Angka kunci prioritas (ringkas)

| Prioritas | Isi | Alasan |
|---|---|---|
| **P0** | Sesi terjadwal, `KehadiranMurid` (Hadir/Izin/Sakit/Alpa), **`KehadiranTutor` terpisah**, honor per sesi flat saat 0 murid, koreksi honor + catatan, tagihan **bulanan flat** (absen tetap bayar), aturan sesi lebih (libur/ekstra), hak ganti dengan preset + batas pemberitahuan Izin configurable (default 0), sesi pengganti, adaptasi cuti | Inti keluhan pasar; tanpa ini Lespri tidak cocok untuk mayoritas model |
| **P1** | Klasikal/kelompok (fondasi siap sejak R1, UI di R3), paket kuota prabayar (R4), perpanjangan & pengingat sisa paket sederhana | Penting & sering muncul; bisa menyusul setelah fondasi |
| **P2** | Biaya pendaftaran, prorata, diskon, transport, auto-tagihan periode, perluasan pengingat WhatsApp, portal wali/siswa/tutor, rekap/laporan | Direncanakan terpisah di [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md) untuk sprint berikutnya |
| ~~P3~~ | ~~QR check-in, pembayaran online, multi-cabang, ruang & daftar tunggu, pajak/payroll~~ | **Dihapus dari cakupan** |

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
  kewajiban pasar; pemilik memutuskan tidak mengunci angka-angka itu sebagai aturan kaku.
  Utamakan hasil survei lapangan pemilik untuk keputusan akhir.
- **Catatan kondisi repo (28 Des 2026):** database berada di **versi 6**. Fitur
  Pengecualian per tanggal (Libur/Batal/Pindah), Ketidakhadiran (Izin/Sakit/Alpa), dan
  cuti murid **sudah ada di kode**. Produk **belum dipakai pengguna nyata**, sehingga
  perubahan skema besar (MIG-B) boleh membuang/mengubah bagian lama tanpa kewajiban
  mempertahankan data lokal lama. Backup CSV tetap perlu mengikuti skema baru saat
  implementasi.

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
| IP | Izin dengan pemberitahuan sebelum batas waktu | Ya, sesuai kebijakan | Batas waktu **configurable**, default **0 = tanpa batas** |
| S | Sakit | Ya, sesuai kebijakan | Sering butuh keterangan untuk kasus tertentu |
| A | Alpa / absen tanpa kabar | Tidak | Aplikasi menampilkan info bahwa Alpa tidak dapat diganti; tanpa config khusus |
| L | Libur dari lembaga atau tutor berhalangan | Ya (kewajiban lembaga) | Bukan kesalahan murid |
| G | Hadir di sesi pengganti | Menutup satu hak ganti | Ditautkan ke sesi asal yang terlewat |

**Kebijakan yang umum dipakai**

1. **Kemunculan lebih banyak dari kuota bulan** (mis. bulan 5 minggu untuk paket 8x =
   2x/minggu, atau libur nasional menggeser jadwal):
   - Opsi pasar: **libur** (kelas tidak diadakan, tidak ditagih) **atau** **sesi ekstra
     dibayar** (“bayar lebih”).
   - Keputusan bisa per kejadian atau per paket, memakai preset.
2. **Murid tidak hadir**:
   - Bayar tetap sama (SPP/paket sudah dibayar di muka).
   - Boleh **ganti hari lain** dengan syarat: pemberitahuan sebelum batas waktu
     (batasnya **configurable; default 0 = tidak dibatasi**), kuota/masa berlaku ganti
     mengikuti preset, atau digabung ke kelas lain yang setara.
   - Bisa juga **tidak boleh ganti** (hangus) — tergantung preset lembaga.
   - **Alpa tanpa kabar** umumnya **tidak dapat ganti**. Ini aturan tetap di aplikasi;
     cukup tampilkan informasi di UI. Tidak ada pengaturan “Alpa boleh diganti”.
3. **Kelas batal karena lembaga/tutor berhalangan**: wajib diganti, tidak mengurangi
   hak murid; honor tutor mengikuti aturan honor (lihat 3.3).
4. **Cuti/freeze**: satu kali per paket, maks. 30 hari, diajukan sebelum sesi
   berikutnya, masa aktif berhenti dan lanjut setelah cuti; sesi yang sudah terlewat
   tidak bisa dimasukkan ke cuti (EduPoint, Edulob). *Di Lespri, cuti sementara sudah
   diimplementasikan dengan cara yang lebih fleksibel: tanggal kembali bebas selama
   setelah hari ini, dan selama cuti tidak ada sesi/tagihan/honor baru.*
5. **Masuk tengah bulan / pindah model**: pasar memilih salah satu dan
   mengumumkannya: tagih proporsional sisa pertemuan **atau** mulai bulan penuh
   berikutnya; pindah dari bulanan ke paket menyelesaikan sisa hak bulan berjalan dulu.
   *(Prorata masuk daftar P2 untuk sprint berikutnya; untuk eksekusi awal dipakai
   preset sederhana mulai periode penuh.)*
6. **Aturan tertulis & terbuka**: sumber praktik menekankan aturan harus disepakati di
   awal dan rekap kehadiran per murid ditunjukkan sebelum tagihan berikutnya.

Implikasi untuk Lespri: yang dibutuhkan bukan sekadar "paket", melainkan **kalender
sesi per tanggal** (terjadwal/libur/ekstra/pengganti) + **status kehadiran** + **hak
ganti** yang bisa dilacak. Kode saat ini sudah punya pengecualian per tanggal dan sesi
pengganti (GAP-05) serta ketidakhadiran (GAP-06), tetapi belum menjadi kalender `Sesi`
dan belum melacak hak ganti.

### 3.3 Sisi tutor (honor & kehadiran)

Dari artikel **ASIS "Honor Tutor per Sesi"**, **Lesan** (Honor Tutor, presensi guru vs
siswa), **Gadjian**, dan survei pemilik:

**Skema tarif — diputuskan hanya satu yang dipakai**

| Skema | Keputusan |
|---|---|
| **Per sesi (flat)** | **Dipakai.** Honor = jumlah sesi diajar × nominal flat yang ditetapkan pada jadwal/kelas. Nominal tiap jadwal boleh berbeda; tidak ada skema rumus lain. |
| Per jenjang/ukuran kelas, per jam, tetap bulanan, bagi hasil, kombinasi | **Dihapus dari cakupan** (K-06). Jangan dibuatkan field, preset, atau kalkulator baru. |

**Aturan kasus khusus — hanya satu aturan tetap**

| Kasus | Keputusan |
|---|---|
| **Tutor hadir, murid tidak ada / 0 peserta** | **Tutor tetap dibayar penuh.** Ini satu-satunya aturan khusus yang di-hardcode: `KehadiranTutor = HADIR` → honor per sesi flat tetap dibayar meski 0 murid hadir. |
| Sesi dibatalkan lembaga mendadak, sesi lebih panjang, kelas digabung, tutor tidak hadir, atau kasus lain | **Tidak dibuat aturan khusus.** Jika perlu penyesuaian, gunakan fitur **Koreksi Honor + catatan**: koreksi positif untuk menambah, koreksi negatif untuk memotong. |

Sumber praktik (Lesan) juga menegaskan **presensi guru dan presensi siswa harus
tercatat terpisah**: kehadiran guru yang mengajar menentukan honor; kehadiran siswa
menentukan pemakaian paket/kehadiran. Tanpa pemisahan ini, honor tidak akurat saat
kelas kosong atau saat tutor pengganti mengajar.

Implikasi untuk Lespri: `Presensi` sekarang membuat honor = f(sesi murid terlaksana).
Untuk memenuhi pasar, honor harus = f(**kehadiran tutor** per sesi) dengan nominal flat,
dan tidak bergantung pada ada-tidaknya murid yang hadir. Koreksi bernilai positif/negatif dengan
catatan menggantikan semua aturan kasus khusus lainnya.

### 3.4 Klasikal / kelompok vs privat

- **Privat (1:1)**: satu jadwal, satu murid; yang paling banyak di model paket bulanan
  les privat.
- **Klasikal/kelompok**: satu sesi dengan banyak murid, satu tutor, satu honor sesi
  (bukan dikali jumlah murid); tiap murid punya absensi dan tagihan/paketnya sendiri.

Pemilik memilih **keduanya (K-01)**. Strateginya: fondasi data harus sejak awal memandang
satu sesi sebagai kejadian dengan **satu tutor dan 1..N kehadiran murid**; privat hanyalah
kasus khusus dengan N = 1. Dengan begitu klasikal tidak memerlukan mesin honor/tagihan
kedua. Rincian konsolidasi rencana klasikal lama ada di bagian 5.3 D.

Software besar (Tutorio, Lesan, Schoolory, Happy Kamper, Arton, Bukujanji) sudah
mendukung kelas, kapasitas, ruang, daftar tunggu, QR check-in, portal wali, dan
pembayaran online. Itu fitur organisasi besar; untuk segmen Lespri (pengelola tunggal
di ponsel, offline-first) **tidak semua perlu dikejar**. Minimal yang dibutuhkan agar
"klasikal" bermakna: **satu sesi untuk banyak peserta dengan honor tutor sekali per
sesi** dan tagihan/presensi per peserta.

### 3.5 Fitur software sejenis (konteks, bukan target wajib)

| Kemampuan | Contoh penyedia | Relevansi untuk Lespri |
|---|---|---|
| Jadwal rutin → sesi otomatis | Lesan, Bukujanji, Schoolory, Arton | **Tinggi** — dibutuhkan untuk sesi pengganti, cuti, & hitung kuota bulanan |
| Paket sesi / saldo kuota / membership bulanan | RAKU, KasirXpert, Happy Kamper, Bukujanji | **Tinggi** — model pendapatan inti pasar |
| Presensi murid per sesi + kode izin/sakit/alpa | ASIS, Lesan | **Tinggi** — sebagian sudah ada di Lespri |
| Kelas pengganti & tutor pengganti | Schoolory, Tutorio, ASIS | **Tinggi** (tutor pengganti sudah ada versi Lespri) |
| Honor otomatis dari sesi/kehadiran guru | Lesan, Tutorio, Schoolory | **Tinggi** |
| Pengingat WA (sesi, paket hampir habis, tagihan) | KasirXpert, Tutorio, Lespri (sebagian) | **Sedang** — perluas event & bahasa lebih sopan (bagian 5.3 G) |
| Portal wali/siswa/tutor | Arton, RAKU, Bukujanji, Schoolory | Sedang–rendah untuk segmen offline; direncanakan di P2 |
| QR check-in, pembayaran online, multi-cabang, ruang, kapasitas, daftar tunggu, laporan laba | Tutorio, Schoolory, Arton, Odoo | **Dihapus dari cakupan** (P3) |

---

## 4. Kesesuaian Lespri Saat Ini — Daftar Gap

Legenda status:
✅ sesuai/kuat · 🟡 sebagian atau masih rencana · 🔴 belum ada · ⚪ berbeda arah.

Prioritas: **P0** wajib untuk cocok dengan mayoritas pasar; **P1** penting; **P2** nilai
tambah yang direncanakan terpisah di [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md).
**P3 dihapus dari cakupan.**

### 4.1 Yang BELUM ADA / KURANG / TIDAK SESUAI

| ID | Area | Kondisi Lespri saat ini (fakta kode, 28 Des 2026) | Gap terhadap pasar | Status | Prio |
|---|---|---|---|---|---|
| G-01 | Penagihan bulanan flat | Tagihan hanya dibuat dari `Presensi` (sesi terlaksana). Tidak ada komitmen periode/kuota bulanan | Pasar menjual **paket bulanan flat N pertemuan** yang ditagih di muka per periode | 🔴 | **P0** |
| G-02 | Murid absen tetap bayar | Status `Izin`/`Sakit`/`Alpa` sudah disimpan di tabel `ketidakhadiran`, tetapi ketidakhadiran tidak ditagih dan tidak dihitung honor | Pasar: pada bulanan flat, kehadiran kurang **tetap dibayar sama** | 🔴 (untuk bulanan flat) | **P0** |
| G-03 | Kemunculan lebih banyak dari kuota | **Pengecualian per tanggal sudah ada** (Libur/Batal/Pindah, termasuk Libur beberapa tanggal). Belum ada kuota periode dan belum ada keputusan otomatis Libur vs Ekstra saat kemunculan melebihi kuota | Pasar: bulan dengan jadwal lebih banyak → **libur** atau **bayar ekstra** | 🟡 | **P0** |
| G-04 | Sesi pengganti / pindah satu pertemuan | **Sesi pengganti sudah ada lewat Pengecualian Pindah** (satu pengganti per tanggal asal, bisa override tutor/tarif/honor/lokasi, pengingat mengikuti jadwal pengganti). Belum ada kredit **hak ganti** yang tertaut ke Izin/Sakit dan bisa dijadwalkan/dihanguskan, termasuk untuk klasikal | Pasar: izin/sakit bisa **ganti hari lain**; batal dari lembaga wajib diganti; hak ganti terlacak | 🟡 | **P0** |
| G-05 | Aturan sesi pengganti | Pengecualian Pindah sudah ada, tetapi belum ada preset kebijakan ganti, batas pemberitahuan Izin (configurable, default 0 = tanpa batas), kuota/masa berlaku hak ganti, dan penegasan Alpa tidak dapat ganti | Pasar punya aturan ini; tanpa aturan jadi sengketa. Keputusan pemilik: preset saja, Alpa tidak dapat ganti (info di UI, tanpa config) | 🔴 | **P1** |
| G-06 | Status kehadiran murid | **Sudah ada dasar**: `Hadir` lewat `Presensi`, `Izin`/`Sakit`/`Alpa` lewat `Ketidakhadiran` (unik per jadwal+tanggal+sesiKey); `Libur`/`Pengganti` ditangani lewat `PengecualianSesi`/`sesiKey`. Belum berupa entitas `KehadiranMurid` per `Sesi` yang terpisah dari transaksi tagihan | Pasar pakai kode H/IP/S/A/L/G per sesi; perlu dipisah dari `Presensi` dan terhubung ke hak ganti. Migrasi penuh MIG-B (K-02) akan menata ini | 🟡 | **P0** |
| G-07 | Cuti / freeze | **Sudah ada**: `Murid.status = Cuti` dengan `cutiMulai`/`cutiKembali`, jadwal aktif dinonaktifkan sementara (`nonaktifKarenaCuti`), notifikasi pengingat dibatalkan, notifikasi tanggal kembali, tombol **Aktifkan Lagi**; selama cuti tidak ada sesi/tagihan/honor baru | Pasar: cuti menghentikan masa aktif dan paket lanjut setelah cuti. Kode sekarang belum memperpanjang masa aktif paket (karena paket belum ada) dan belum memodelkan cuti di level enrollment/paket | 🟡 | **P1** |
| G-08 | Kelas klasikal / kelompok | `Jadwal` terikat satu `muridId`; tabel `kelas` yang ada hanya data master kelas sekolah (1–12). Tidak ada peserta kelas/jadwal, kapasitas, atau sesi multi-murid | Pasar punya **klasikal**: banyak murid, satu sesi, satu tutor, satu honor. Pemilik memilih melayani keduanya (K-01) | 🔴 | **P1** |
| G-09 | Kehadiran tutor terpisah | Tidak ada entitas `KehadiranTutor`; honor dihitung dari `Presensi` murid (snapshot `honorTutor` di Presensi/Jadwal) | Pasar: presensi guru dan presensi siswa **terpisah**; honor dari kehadiran guru | 🔴 | **P0** |
| G-10 | Honor tutor saat 0 murid / standby | Tanpa `Presensi` murid tidak ada record → tutor tidak punya tempat dicatat hadir dan tidak dibayar walau datang. `Pengecualian Batal/Libur` juga tidak mencatat kehadiran tutor | Pasar: tutor hadir, murid tidak ada = **tetap dibayar penuh**; krusial untuk klasikal | 🔴 | **P0** |
| G-11 | Sumber honor tutor | Honor = snapshot `honorTutor` di `Presensi` per sesi murid; `DetailPembayaranHonor` merujuk `presensiId` | Klasikal dengan N murid akan salah hitung (N honor) atau nol (0 murid); perlu ledger honor per `Sesi` + satuan sesi flat | 🔴 | **P0** |
| G-12 | Skema honor beragam | Saat ini hanya satu nominal `honorTutor` per jadwal (flat per pertemuan) | **Sesuai keputusan pemilik (K-06):** cukup per sesi flat. Skema per jam, tetap bulanan, per jenjang/kelas, bagi hasil, dan kombinasi dihapus dari cakupan | ✅ | — |
| G-13 | Koreksi honor & kasus khusus | Sudah ada koreksi di level **pembayaran honor** (`pembayaran_honor_koreksi`: nominal + catatan). Belum ada koreksi honor per sesi/tutor yang bisa dipakai sebelum pembayaran dan terhubung ke sesi | Keputusan pemilik: selain aturan tutor hadir + 0 murid = dibayar penuh, kasus khusus diselesaikan lewat **koreksi + catatan** (positif/negatif), bukan aturan baru | 🟡 | **P0** |
| G-14 | Paket kuota prabayar | Belum diimplementasikan; rancangan lama sudah **dihapus**. Konsep pentingnya diringkas di 5.3 E dan akan direvisi di atas `Sesi` | Kebutuhan populer (paket 8/12 sesi) dan harus berdampingan dengan bulanan flat | 🔴 | **P1** |
| G-15 | Perpanjangan & peringatan paket | Belum ada (perlu setelah paket kuota ada) | Pasar: peringatan sisa 2 sesi, tawarkan paket baru, tagihan periode berikutnya. Disarankan sederhana: penanda/peringatan sisa paket di R4, otomasi lain di P2 | 🔴 | **P1** |
| G-16 | Komponen tagihan lain | README: tanpa diskon, tagihan = subtotal dari presensi; tidak ada biaya pendaftaran, transport, prorata, sesi ekstra | Pasar: pendaftaran, ekstra, transport, diskon saudara/kupon, prorata. Fondasi **item tagihan generik** disiapkan di R2; fitur komponen komersial masuk **P2** | 🔴 | **P2** |
| G-17 | Pengingat tagihan/kuota & rekap | Sudah ada **5 template WA**: pengingat 30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran, konfirmasi honor; ada pengingat sesi tutor via WorkManager dan tombol kirim ulang manual. Belum ada pengingat tagihan jatuh tempo, sisa paket, rekap kehadiran, atau event lain | Pasar: lebih banyak event & bahasa lebih sopan. Usulan ada di 5.3 G; dikerjakan di **P2** (sebagian sederhana bisa menyusul R4) | 🟡 | **P2** |
| G-18 | Portal siswa/wali & tutor | Belum ada; rancangan login lokal lama sudah dihapus dan diringkas di 5.3 F | Pasar cloud punya portal. Masuk **P2** untuk sprint berikutnya | 🔴 | **P2** |

**G-19 sampai G-22 lama dihapus bersama P3:** QR check-in, pembayaran online (QRIS/VA),
multi-cabang/ruang/kapasitas/daftar tunggu, pajak/payroll, serta laporan laba-rugi
kompleks **tidak termasuk cakupan**. Rekap sederhana sebagai bagian P2 dapat dirumuskan
di rencana sprint berikutnya.

### 4.2 Yang SUDAH SESUAI / JADI KEKUATAN (pertahankan)

| Kekuatan Lespri | Nilai pasar |
|---|---|
| Offline-first, data lokal, tanpa server, privasi lokal | Segmen bimbel kecil/agen les yang tidak mau langganan cloud dan sering tanpa internet stabil |
| Pola jadwal mingguan rutin + deteksi konflik tutor/murid + validasi ketersediaan & kompetensi tutor | Kebutuhan dasar yang sudah beres; jangan dirusak saat menambah kalender sesi |
| **Pengecualian per tanggal** (Libur/Batal/Pindah, Libur beberapa tanggal) dan **sesi pengganti** dengan snapshot override | Fondasi UX yang sudah dikenal pengguna; semantiknya diserap ke `Sesi` pada MIG-B, bukan dibuang |
| **Status kehadiran Izin/Sakit/Alpa** terpisah dari Presensi + ringkasan kehadiran murid | Sejalan dengan pemisahan kehadiran dan tagihan; tinggal dipindah ke `KehadiranMurid` |
| **Cuti sementara murid** dengan tanggal kembali, penonaktifan jadwal sementara, dan notifikasi | Sejalan dengan kebutuhan freeze; tinggal dihubungkan ke masa aktif paket/bulanan |
| Snapshot tarif & honor di presensi; tutor pengganti tercatat di snapshot | Dasar transparansi finansial; tinggal dipisahkan dari kehadiran murid dan dijadikan ledger honor per sesi |
| Backup ZIP CSV, backup pra-migrasi, validasi import, reset data | Kepercayaan & keamanan data lokal; skema backup diperbarui saat skema baru |
| Pengingat WhatsApp berbasis template (manual deep link) + WorkManager + kirim ulang manual | Sudah sesuai kebiasaan pasar; siap diperluas event & bahasanya |
| Form draft di memori antar-menu, accordion detail, aksi cepat Dashboard, sorotan status penting | UX ringan yang harus dijaga saat menambah mode/konsep baru |

---

## 5. Opsi Strategi Mengatasinya

### 5.1 Akar masalah: konsep yang masih menyatu

Saat ini di Lespri: **Presensi (satu murid) = sesi = tagihan = honor**, ditambah
`Ketidakhadiran` dan `PengecualianSesi` sebagai pelengkap di pinggir. `Pengecualian`
sudah menangani sesi tidak terselenggara dan sesi pengganti, tetapi belum menjadi
kalender `Sesi` yang utuh, dan `Ketidakhadiran` belum menjadi kehadiran per peserta
yang netral terhadap mode tagihan.

Pasar memisahkan konsep yang sering berbeda waktunya:

```text
(a) Sesi terjadwal (kemunculan)        -> tanggal/hari libur, ekstra, pengganti, klasikal
(b) Kehadiran murid                    -> hadir/izin/sakit/alpa; dasar hak & tagihan
(c) Kehadiran tutor                    -> hadir/tidak; dasar honor (walau murid 0)
(d) Komitmen komersial (mode tagihan)  -> pascabayar / bulanan flat / paket kuota
```

Selama empat hal ini dipaksa masuk ke satu `Presensi` per murid, setiap fitur baru
harus menambah kondisi khusus di banyak layar dan perhitungan → **spageti**. Jadi
strategi utamanya: **bentuk lapisan Sesi & Kehadiran terlebih dahulu (MIG-B)**, lalu
mode-mode bisnis menjadi "kebijakan" di atasnya. Karena produk belum dipakai, ini saat
termurah untuk membongkar inti.

### 5.2 Opsi strategi arsitektur

| Opsi | Ide | Kelebihan | Kekurangan / risiko | Keputusan |
|---|---|---|---|---|
| **S1 — Sesi & Kehadiran sebagai inti baru (MIG-B)** | Ganti `Presensi` per murid dengan `Sesi` + `KehadiranMurid` (1..N) + `KehadiranTutor`; semua mode termasuk pascabayar memakai ini; honor jadi ledger per sesi | Menutup mayoritas pasar; satu fondasi untuk privat & klasikal, pengganti, cuti, paket kuota, honor 0 murid; tidak ada dua mesin | Perlu refactor besar layar, repository, backup, test; risiko regresi. Produk belum dipakai → kompatibilitas data lokal lama bukan beban | **Dipilih (K-02, K-01)** |
| **S2 — Perluas rancangan prabayar lama menjadi semua model** | Pakai domain "paket" untuk semua mode | Satu domain kuota | Memaksakan konsep kuota ke bulanan flat (absen tetap bayar), klasikal, dan honor tutor; aturan menumpuk → spageti | **Ditolak**; konsep prabayar diadaptasi di atas S1 (K-05) |
| **S3 — Rule engine / builder aturan penuh** | Pengguna menyusun aturan bebas (libur, ganti, hangus, honor, dsb.) | Fleksibilitas maksimum | UX berat untuk target pengguna; kombinatorial kasus sulit diuji; over-engineering | **Ditolak (K-03: preset saja)** |
| **S4 — Tetap pascabayar, dokumentasikan workaround** | Jual ke segmen yang cocok dengan Lespri sekarang | Nol risiko | Kehilangan mayoritas model pasar (bulanan flat, honor standby, klasikal) | **Ditolak** untuk tujuan "akomodir pasar" |

### 5.3 Strategi per area gap

#### A. Model tagihan bulanan flat (G-01, G-02, G-03, G-16)

| Opsi | Cara | Kapan cocok |
|---|---|---|
| **A1 — Tagihan periode flat** (rekomendasi) | Saat periode dibuat, hitung sesi terjadwal dalam periode × tarif → tagihan di muka untuk **jumlah pertemuan dalam paket** (mis. 8). Absensi murid tidak mengubah tagihan. Kemunculan ekstra di luar kuota diputuskan: `LIBUR` (tidak ditagih) atau `EKSTRA` (item tagihan tambahan) | Model paling populer; mayoritas les privat & bimbel reguler |
| **A2 — Tagihan pascabayar dengan status hadir** | Tetap menagih di akhir dari sesi + status murid; absen dikenai biaya | Mirip A1 tetapi pembayaran akhir; kas lembaga lebih lambat; pasar lebih suka di muka |
| **A3 — Paket kuota murni** (konsep prabayar lama) | Beli N sesi; potong hanya saat murid hadir | Cocok untuk model B/paket pertemuan; **bukan** pengganti A1 untuk kehadiran kurang (di kuota, absen tidak memotong kuota, jadi sisa bisa dipakai lagi — berbeda dari "bayar tetap sama") |

**Keputusan:** dukung **A1 (`BULANAN_FLAT`)** dan **A3 (`PAKET_KUOTA`)**, pertahankan
**pascabayar** untuk model C. Jangan menambal tagihan pascabayar; buat **item tagihan
generik** (lihat 6.2) agar ketiga mode memakai alur pembayaran dan koreksi yang sama.

**Kebijakan "lebih dari jadwal" (G-03):** per enrollment/program pilih preset:

- `LEBIH_LIBUR` (default pasar): kemunculan melebihi kuota periode otomatis ditandai
  `LIBUR`; tidak ditagih; tutor tidak dijadwalkan (kecuali lembaga tetap menugaskan →
  atur honor lewat `KehadiranTutor` + koreksi bila perlu).
- `LEBIH_TAGIH_EKSTRA`: kemunculan ekstra ditandai `EKSTRA`, masuk item tagihan
  tambahan; honor tutor tetap dihitung bila tutor hadir.

Admin perlu satu layar konfirmasi per periode: “Oktober punya 9 kemunculan untuk paket
8 pertemuan. Pilih [Libur] atau [Tagih ekstra]”. Default mengikuti preset.

**Masuk tengah bulan / prorata (G-16):** untuk eksekusi awal gunakan preset sederhana
`MULAI_PERIODE_PENUH`; prorata, diskon, biaya pendaftaran, dan transport direncanakan
di **P2** (sprint berikutnya). Fondasi **item tagihan generik** tetap disiapkan di R2
agar komponen tersebut tidak perlu mengubah mode tagihan nanti.

#### B. Kalender sesi, kehadiran, sesi pengganti, cuti (G-03..G-07)

| Opsi | Ide | Kelebihan | Kekurangan |
|---|---|---|---|
| **B1 — Sesi konkret per tanggal** (rekomendasi) | Dari pola `Jadwal` mingguan, buat record `Sesi` nyata untuk horizon (mis. 4–8 minggu ke depan; otomatis diperpanjang). Tiap `Sesi` punya status `TERJADWAL / LIBUR / BATAL / EKSTRA / PENGGANTI / TERLAKSANA`, tutor, dan tautan ke sesi asal bila pengganti | Paling jelas untuk admin (kalender), mendukung pengganti/ekstra/cuti/kuota bulanan; auditable | Menambah baris (murah untuk SQLite) dan perlu mekanisme perpanjangan horizon & reconcile pengingat |
| **B2 — Kemunculan dihitung on-the-fly + tabel eksepsi** | Seperti kode saat ini (pola + `PengecualianSesi` + `sesiKey`) | Data lebih sedikit | Query rekap & kalender rumit; rawan beda tafsir; sulit menautkan hak ganti & peserta klasikal |

**Rekomendasi B1**, karena sumber pasar (Lesan, Bukujanji, Arton) memang bekerja
dengan sesi per tanggal; untuk offline-first SQLite, baris sesi tidak masalah performa.
Semantik Pengecualian yang sudah ada (Libur/Batal/Pindah, Libur beberapa tanggal)
dipertahankan di UI dan dipetakan ke status/relasi `Sesi`.

**Opsi model sesi pengganti (G-04, G-05):**

| Opsi | Cara | Kelebihan | Kekurangan |
|---|---|---|---|
| **M1 — Hak ganti (kredit pengganti)** (rekomendasi) | Kehadiran murid `IZIN`/`SAKIT` (sesuai preset & batas pemberitahuan) membuat **hak ganti** 1:1 yang tertaut ke sesi asal. Hak ganti dijadwalkan ke sesi pengganti (`Sesi` jenis `PENGGANTI`, ditautkan ke sesi asal) lalu ditutup saat murid hadir atau hangus saat kedaluwarsa. `ALPA` tidak pernah membuat hak | Fleksibel untuk privat & klasikal (bisa ikut kelas lain); melacak hak, kuota, dan hangus; sesuai praktik ASIS (kode G) | State tambahan (status hak: tersedia/terjadwal/terpakai/hangus) |
| **M2 — Pindah sesi (reschedule langsung)** | Sesi asal dipindah tanggalnya, tidak membuat hak kredit | Sederhana untuk privat 1:1 | Tidak cocok untuk klasikal (kelas tetap jalan) atau ikut kelas lain; sulit bila murid ganti mapel |

**Rekomendasi M1**, dengan UI sederhana: di kehadiran murid pilih Izin/Sakit → aplikasi
menawarkan “Buat jadwal pengganti” (atau “Hanguskan”); di kalender ada penanda sesi
pengganti. Pengecualian **Pindah** yang sudah ada dapat dipertahankan sebagai jalan
pintas yang membuat/menutup hak ganti, agar alur lama tidak terasa hilang.

**Kebijakan ganti — preset saja (K-03) dengan parameter yang sudah diputuskan:**

- **Batas pemberitahuan Izin** wajib **configurable**, **default 0 = tanpa batas**.
  Jika diisi > 0 jam, Izin/Sakit hanya memenuhi syarat hak ganti bila pemberitahuan
  diterima sebelum batas tersebut. Karena input dilakukan setelah sesi, form perlu cara
  ringan mencatat apakah kabar diterima sebelum batas (mis. pilihan sederhana atau
  timestamp; detail UX diputuskan sebelum execution plan).
- **Alpa tanpa kabar tidak pernah dapat ganti.** Tampilkan info di UI, misalnya:
  *“Alpa tidak dapat diganti. Kalau Anda ingin memberi kesempatan ganti, catat sebagai
  Izin atau Sakit.”* Tidak ada config “Alpa boleh diganti”.
- **Preset yang disarankan** (nilai final dikonfirmasi sebelum execution plan):
  - `KETAT`: izin/sakit hangus (tidak ada ganti); hanya `LIBUR` karena lembaga/tutor
    yang wajib dapat ganti. Alpa tetap tidak dapat ganti.
  - `STANDAR` (rekomendasi default): izin/sakit yang memenuhi batas pemberitahuan
    membuat 1 hak ganti 1:1, dipakai dalam periode berjalan, maks. 2 hak/bulan. Alpa
    tidak dapat ganti.
  - `LONGGAR`: izin/sakit membuat 1 hak ganti 1:1 yang dapat dibawa selama paket
    aktif (carry-over). Alpa tidak dapat ganti.
- **Libur karena lembaga/tutor berhalangan:** **wajib** dapat ganti di semua preset,
  dengan honor tutor mengikuti `KehadiranTutor` (jika tutor tidak hadir, tidak ada
  honor; jika hadir lalu sesi batal, atur lewat koreksi + catatan bila perlu).

**Kode kehadiran:** `HADIR`, `IZIN`, `SAKIT`, `ALPA`; status sesi `LIBUR`, `BATAL`,
`EKSTRA`, `PENGGANTI` melekat pada `Sesi`/`HakGanti`. Untuk kecepatan input, default
semua peserta `HADIR` dan tutor `HADIR`; admin hanya menandai pengecualian (satu-dua
ketukan), lalu konfirmasi sesi selesai. Ini menjaga UX tetap ringan.

**Cuti/freeze (G-07) — hasil cek kode (K-07):** kode sekarang sudah mengimplementasikan
cuti sebagai `Murid.status = Cuti` + `cutiMulai`/`cutiKembali`, menonaktifkan jadwal
aktif dengan penanda `nonaktifKarenaCuti`, membatalkan pengingat, mengirim notifikasi
tanggal kembali, dan menyediakan **Aktifkan Lagi**. Selama cuti tidak ada sesi,
tagihan, atau honor baru. Perilaku ini **dipertahankan**; pada target MIG-B cuti
dipetakan menjadi periode cuti pada murid/enrollment dan saat membangkitkan `Sesi`,
tanggal dalam rentang cuti tidak menghasilkan sesi (atau ditandai `LIBUR_CUTI` sehingga
tidak ditagih/dihitung kuota). Saat paket kuota ada (R4), masa berlaku paket
diperpanjang selama cuti; untuk bulanan flat, periode/sesi cuti tidak ditagih. Jangan
memakai `Murid.status = Nonaktif` untuk cuti karena cascade mematikan semua jadwal dan
tidak membedakan berhenti vs cuti sementara. Tidak perlu preset khusus cuti di R2
kecuali pemilik meminta batas maksimum.

#### C. Honor tutor & kehadiran tutor (G-09..G-13)

| Opsi | Ide | Kelebihan | Kekurangan |
|---|---|---|---|
| **H1 — `KehadiranTutor` per sesi** (rekomendasi) | Setiap `Sesi` punya catatan kehadiran tutor (`HADIR`/`TIDAK_HADIR`; bila perlu catatan). Honor dihitung dari kehadiran tutor × tarif per sesi flat. Tutor hadir + 0 murid = tetap dibayar penuh | Memenuhi survei pasar (honor per kehadiran, klasikal kosong); tidak bergantung presensi murid; mendukung pengganti & pembatalan | Perlu input kehadiran tutor terpisah (minimal 1 ketukan per sesi) dan refactor MIG-B |
| **H2 — Honor dari presensi murid + tombol "honor standby" manual** | Tambah catatan manual honor tanpa sesi | Cepat dibuat | Data ganda, rawan lupa, honor tidak sinkron dengan sesi; tidak menyelesaikan klasikal |
| **H3 — Modul payroll/gaji penuh** | Gaji tetap, slip, pajak, tunjangan | Lengkap | Terlalu berat untuk target; risiko spageti; skema di luar keputusan K-06 |

**Keputusan:** **H1** dengan **satu skema tarif: per sesi flat** (K-06).

- Nominal honor flat ditetapkan pada `Jadwal`/`Sesi` (snapshot saat sesi dibuat). Jika
  jadwal/jenjang/kelas berbeda, nominalnya boleh berbeda per jadwal; tidak ada kalkulasi
  per jam, per murid, per jenjang, bagi hasil, atau bulanan tetap.
- **Aturan dasar honor:** `KehadiranTutor = HADIR` → honor 1 sesi flat dibayarkan
  penuh, **termasuk jika 0 murid hadir** (aturan baris 1). `KehadiranTutor = TIDAK_HADIR`
  → tidak ada honor dasar.
- **Kasus lain** (pembatalan mendadak oleh lembaga, sesi lebih panjang, kelas digabung,
  tutor tidak hadir tetapi ingin tetap diberi kompensasi, dsb.) **tidak punya rule
  khusus**. Gunakan **Koreksi Honor + catatan**:
  - nominal **positif** menambah honor (mis. kompensasi pembatalan 50%),
  - nominal **negatif** memotong honor,
  - catatan wajib diisi alasan singkat.
- **Koreksi honor** adalah record baru yang tidak menghapus record asli, memakai pola
  yang sudah ada di aplikasi (`PembayaranHonorKoreksi` sudah menyimpan `nominal` dan
  `catatan`). Pada target, koreksi dapat dikaitkan ke `Sesi`/tutor dan dipakai sebelum
  pembayaran (mengubah estimasi honor) maupun setelah pembayaran (koreksi pembayaran),
  lalu tetap terlihat di riwayat. Tujuannya: satu mekanisme umum untuk semua kasus
  khusus, bukan menambah percabangan aturan.
- Alur verifikasi honor tetap sederhana: estimasi dari `KehadiranTutor` + koreksi →
  dipilih/dibayar → terkunci; koreksi berikutnya menambah record baru.
- **Klasikal:** satu `Sesi` = satu `KehadiranTutor` = satu honor flat (bukan per murid),
  berapa pun jumlah murid yang hadir.

**Transisi dari data lama:** karena produk belum dipakai, tidak ada kewajiban
mempertahankan data lokal lama. Jika diperlukan untuk data pengujian, `Presensi` lama
dipetakan menjadi `Sesi` `TERLAKSANA` + `KehadiranMurid(HADIR)` + `KehadiranTutor(HADIR)`
dengan snapshot tutor/tarif/honor; pembayaran lama tetap sebagai riwayat.

#### D. Klasikal / kelompok (G-08) — konsolidasi rencana lama

Pemilik memilih **melayani privat 1:1 dan klasikal/kelompok (K-01)**. Rencana klasikal
lama sudah dihapus; poin pentingnya yang tetap berlaku:

- **Satu jadwal bisa bertipe Individu atau Klasikal.** Jadwal Klasikal memiliki beberapa
  peserta; Jadwal Individu tetap satu murid seperti sekarang. Pada skema baru, peserta
  dihubungkan lewat `PesertaJadwal`/enrollment (bukan `Jadwal.muridId` tunggal), sehingga
  cukup satu mekanisme untuk keduanya.
- **Peserta dan tarif:** tarif disimpan per murid (agar siap bila suatu saat berbeda),
  tetapi **UI V1 memakai satu tariff per jadwal** untuk semua peserta agar form tetap
  sederhana. Murid harus berstatus **Aktif** saat ditambahkan.
- **Validasi:** deteksi bentrok tutor dan **bentrok untuk setiap murid peserta**;
  kompetensi tutor untuk mapel + jenjang peserta; ketersediaan tutor. (Detail apakah
  kelas boleh berisi murid lintas jenjang dan bagaimana kompetensi dicek untuk semua
  jenjang perlu dipastikan sebelum R3.)
- **Sesi & kehadiran:** satu `Sesi` klasikal dengan satu tutor; kehadiran dicatat
  **per peserta** (`KehadiranMurid`), tutor dicatat sekali (`KehadiranTutor`). Default
  semua peserta hadir; admin hanya menandai yang tidak hadir.
- **Aturan 0 murid yang berubah dari rencana lama:** rencana klasikal lama menyatakan
  sesi tanpa murid hadir tidak disimpan. Keputusan saat ini menggantinya: jika tutor
  hadir meski 0 peserta, `Sesi` tetap tercatat dan **honor tutor tetap dibayar penuh**
  (aturan baris 1). Jika sesi batal/libur dan tutor tidak hadir, tidak ada honor dasar.
- **Tagihan:** tetap per murid, bukan tagihan gabungan otomatis. Tiap peserta mendapat
  tagihan/paket sesuai mode enrollment-nya (pascabayar, bulanan flat, atau paket kuota).
  Satu sesi klasikal menghasilkan beberapa kehadiran murid; masing-masing dapat
  ditagihkan sesuai aturan mode.
- **Honor:** satu `Sesi` = satu honor flat; `DetailPembayaranHonor` di target merujuk
  sesi/honor ledger (bukan `presensiId`), jadi satu sesi tidak mungkin dibayar per murid.
- **Pengingat & Dashboard:** pengingat satu per sesi/jadwal, bukan berlipat jumlah
  murid. Dashboard menampilkan jadwal klasikal satu baris dengan label jumlah murid
  (mis. **Matematika · 5 murid**); tombol kehadiran dihitung per sesi.
- **Di luar cakupan klasikal:** pembagian kelompok otomatis, kapasitas/kuota ruang,
  daftar tunggu, tagihan gabungan kelompok, riwayat keluar-masuk peserta dengan aturan
  khusus (pengelola dapat mengubah daftar peserta; riwayat sesi lama memakai snapshot).
- **Implikasi urutan (K-01 + K-04):** fondasi data R1 **wajib** sudah mendukung banyak
  `KehadiranMurid` per `Sesi` sejak awal (walau UI klasikal lengkap menyusul). Setelah R2,
  prioritas adalah **R4 (Paket Kuota)**, baru **R3 (UI/operasional klasikal)**. Dengan
  begitu klasikal tidak memaksa refactor kedua dan tidak menunda model pendapatan
  prabayar yang diminta pasar.

#### E. Paket kuota prabayar & fitur komersial lain (G-14..G-17) — konsolidasi rencana lama

Rancangan prabayar lama (dokumen `PLANNING_PREPAID` sudah dihapus) penting diserap
konsepnya, tetapi **tidak diimplementasikan apa adanya** (K-05). Poin penting yang
dibawa ke rancangan baru:

- **Berdampingan dengan pascabayar**, bukan menggantikan. Pascabayar tetap untuk sesi
  tanpa paket eligible.
- **Satu paket terikat satu murid + satu mata pelajaran**. Harga dan kuota biasanya
  berbeda per mapel; lebih tepat daripada paket generik per murid dan lebih fleksibel
  daripada terikat satu jadwal.
- **Kuota hanya aktif setelah Lunas** (`Σ pembayaran ≥ harga`). Pembayaran sebagian boleh
  dicatat, tetapi kuota belum dapat dipakai sampai Lunas.
- **Satu sesi berbayar paket mengonsumsi 1 kuota**; pilih paket otomatis dengan urutan
  **FEFO** (masa berlaku terdekat, lalu paket tertua). Pengguna boleh memilih paket
  eligible lain atau **Pascabayar**.
- **Jika tidak ada paket eligible**, sesi **tetap disimpan** dan otomatis menjadi
  pascabayar (jangan memblokir pencatatan sesi karena kuota habis).
- **Masa berlaku opsional.** Jika diisi, tanggal sesi harus `tanggalBeli ≤ tanggal sesi ≤
  berlakuSampai`. Paket kedaluwarsa tidak memicu refund/tagihan otomatis; sisa kuota
  hangus dan penyelesaiannya manual di luar aplikasi.
- **Ledger pembayaran sendiri** (`pembayaran_paket`), belum memakai `Tagihan`/
  `PembayaranTagihan` agar invarian tagihan pascabayar tidak rusak. Nominal tidak boleh
  0; boleh kurang/lebih (kelebihan dengan konfirmasi), **tidak dapat dihapus**; koreksi
  memakai nominal negatif. Jika koreksi membuat total bayar di bawah harga, paket kembali
  Belum Lunas dan pemakaian baru diblokir, tetapi pemakaian lama tidak dibatalkan otomatis.
- **Status paket** diturunkan (tidak disimpan): Dibatalkan → Belum Lunas (Belum Bayar/
  Sebagian) → Habis (Lunas, sisa ≤ 0) → Kedaluwarsa (Lunas, sisa > 0, lewat tanggal) →
  Aktif.
- **Koreksi pemakaian & penghapusan:** pemakaian tercatat di tabel relasi tersendiri
  dengan kunci unik untuk mencegah dua pemakaian aktif pada sesi yang sama. Pembatalan
  pemakaian mengisi status batal + alasan, mengembalikan kuota, dan sesi kembali dapat
  ditagihkan pascabayar; record tetap ada sebagai riwayat. Sesi yang sudah memakai paket
  tidak boleh ditagihkan lagi (dan sebaliknya); query “belum ditagih” di Dashboard, Buat
  Tagihan, dan Asisten harus mengecualikan sesi berpaket.
- **Paket dapat diubah/dihapus permanen hanya bila belum ada pembayaran dan pemakaian.**
  Paket tidak dapat dihapus setelah ada pembayaran/pemakaian; pembatalan paket hanya bila
  tidak ada pemakaian aktif; pembayaran yang sudah ada tetap tersimpan.
- **Honor tutor tetap dihitung** untuk sesi berpaket (di target: dari `KehadiranTutor`),
  memakai skema per sesi flat yang sama.
- **Tidak ada pengakuan pendapatan per sesi otomatis / laporan margin paket** pada V1.
- **Template WA konfirmasi paket, indikator sisa kuota menipis, pengingat paket** adalah
  penyempurnaan lanjutan (sederhana di R4, perluasan event di P2).

**Adaptasi wajib untuk MIG-B (K-02):** rancangan lama memakai `presensiId` di
`pemakaian_paket`, `DetailTagihan`, dan `DetailPembayaranHonor`. Pada target, semua
relasi itu harus memakai `Sesi`/`KehadiranMurid`/`KehadiranTutor`/ledger honor. Sesi
berpaket memotong kuota saat murid **hadir** pada `Sesi` (bukan saat Presensi dibuat),
tetap satu pemakaian aktif per sesi-murid, dan mengurangi kuota 1 per kehadiran. Karena
R4 dikerjakan setelah R1–R2 dan produk belum dipakai, skema paket bisa langsung dibuat
bersih di atas fondasi baru tanpa migrasi tabel prabayar lama.

#### F. Portal siswa/wali & tutor (G-18) — konsolidasi rencana login lama

Rancangan login lama (dokumen `PLANNING_LOGIN_TUTOR_SISWA` sudah dihapus) diringkas
sebagai masukan **P2** (sprint berikutnya), bukan dikerjakan sekarang:

- **Dua opsi:** **Opsi A** login lokal multi-peran di perangkat pengelola yang sama
  (rekomendasi V1; tetap offline-first, tanpa server) vs **Opsi B** multi-perangkat
  online (tutor/siswa login dari HP masing-masing; membutuhkan backend, sinkronisasi,
  server, biaya operasional, persetujuan wali/UU PDP, dan mengubah prinsip “tanpa server,
  satu perangkat”). Opsi B digerbang terpisah dan belum diestimasi.
- **Peran:** `PENGELOLA`, `TUTOR`, `SISWA` (wali memakai akun siswa atau ditambah peran
  terpisah nanti). V1 non-admin **read-only** untuk menghindari risiko invarian keuangan;
  izin tulis bisa fase berikutnya.
- **Identitas & keamanan:** username unik + PIN 6–8 digit; hash **PBKDF2-HMAC-SHA256** +
  salt acak, tanpa plaintext; lockout 5 percobaan; kode pemulihan admin sekali tampil;
  sesi di DataStore, auto-lock idle (mis. 15 menit); `akun` tabel terpisah (tidak
  menambah kolom ke `murid`/`tutor`), tidak diekspor ke backup CSV, dan dihapus saat
  Reset Data. Login lokal bukan batas kriptografis terhadap pemilik/HP root.
- **Enforce izin:** matriks izin domain + query/ViewModel ter-scope + route guard (bukan
  hanya menyembunyikan menu). Tutor hanya melihat data miliknya; siswa hanya
  jadwal/presensi/tagihannya; tutor tidak melihat alamat/telepon/wali/tagihan siswa;
  Asisten Lespri tetap **khusus pengelola**.
- **Data minimisasi:** tutor melihat nama, jenjang/kelas, mapel, catatan pertemuan siswa
  yang diajar; siswa melihat presensi & tagihannya (apakah catatan internal ditampilkan
  perlu diputuskan di P2).
- **Backup/reset:** impor backup lama tetap valid; akun dengan referensi tutor/murid yang
  hilang dinonaktifkan setelah impor; Reset Data menghapus akun dan mengembalikan layar
  setup admin.
- **Pertanyaan P2 yang belum dijawab** (dicantumkan juga di rencana P2): perangkat login
  Opsi A vs B, izin tulis tutor/siswa, akun siswa vs wali, jenis kredensial/biometrik,
  durasi auto-lock, apakah catatan tagihan/presensi boleh tampil ke siswa/wali.

#### G. Saran perluasan pengingat WhatsApp (untuk dikerjakan nanti)

Pengamatan kompetitor pada riset awal: mereka punya **lebih banyak event pesan** dan
bahasa pesan yang **lebih sopan/formal**. Saat ini Lespri punya 5 template: pengingat
30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran murid, dan konfirmasi
honor tutor. Semua masih dikirim manual lewat `wa.me` (tanpa blast otomatis) — pertahankan
prinsip itu sampai ada keputusan lain.

**Usulan event pesan (bertahap; kebanyakan di P2, sebagian sederhana di R4):**

| Event | Ke siapa | Kapan | Isi / tujuan | Fase |
|---|---|---|---|---|
| Pengingat jadwal H-1 | Murid/wali | Sehari sebelum sesi | Tanggal, jam, mapel, tutor, lokasi, minta konfirmasi kehadiran | P2 |
| Pengingat 30 menit sebelum sesi | Tutor | H-30 menit | **Sudah ada**; perhalus bahasanya + sebut mapel/murid/lokasi | R1/awal |
| Pengingat akhir sesi | Tutor | Saat selesai | **Sudah ada**; ingatkan lapor kehadiran/catatan | R1/awal |
| Konfirmasi izin & hak ganti | Murid/wali | Setelah Izin/Sakit dicatat | Terima kasih, jelaskan sesi diganti/hangus, info jadwal pengganti atau info Alpa tidak dapat ganti | R2/P2 |
| Konfirmasi jadwal pengganti | Tutor & murid/wali | Saat sesi pengganti dibuat | Tanggal/jam/lokasi pengganti dan sesi asal | R2/P2 |
| Tagihan terbit | Wali | Setelah tagihan dibuat | **Sudah ada**; perhalus sapaan & rincian | Sekarang |
| Pengingat tagihan belum lunas | Wali | H+3/H+7 setelah jatuh tempo/terbit | Nominal, sisa, batas waktu, ajakan konfirmasi | P2 |
| Konfirmasi pembayaran murid | Wali | Setelah pembayaran dicatat | **Sudah ada** | Sekarang |
| Info sisa paket ≤ 2 / paket habis | Wali | Saat sisa kuota menipis/habis | Sisa sesi, masa berlaku, tawaran perpanjangan | R4/P2 |
| Honor siap dibayar / konfirmasi honor | Tutor | Setelah rekap honor / pembayaran | **Konfirmasi sudah ada**; info rekap bisa ditambah | R4/P2 |
| Rekap kehadiran bulanan | Wali | Sebelum tagihan periode berikutnya | Ringkasan hadir/izin/sakit/alpa + sesi pengganti | P2 |
| Cuti dimulai / pengingat kembali | Wali & tutor | Saat cuti dimulai & H-1 tanggal kembali | Konfirmasi periode cuti dan tanggal kembali | R2/P2 |

**Pedoman bahasa “lebih sopan” (berlaku untuk template lama & baru):**

- Sapa nama penerima dengan hormat: `Halo Kak {nama_tutor}` untuk tutor; untuk wali:
  `Yth. Bapak/Ibu wali {nama_murid}` atau `Halo Bapak/Ibu wali {nama_murid}`.
- Sebut tanggal dan jam secara jelas (mis. `Senin, 5 Januari 2027 pukul 16.00`), bukan
  singkatan yang membingungkan.
- Gunakan kalimat lengkap, tutup dengan `Terima kasih.`; untuk penundaan/pembatalan
  gunakan `Mohon maaf` bila perlu.
- Satu pesan = satu tujuan; jangan menumpuk tagihan + pengingat + promosi.
- Contoh penyegaran template:
  - **30 menit:** *“Halo Kak {nama_tutor}, mengingatkan bahwa hari ini pukul
    {jam:menit} ada sesi {nama_mapel} untuk {nama_murid} di {lokasi}. Terima kasih.”*
  - **Akhir sesi:** *“Halo Kak {nama_tutor}, sesi {nama_murid} telah selesai. Mohon
    lengkapi catatan kehadiran sesi ini. Terima kasih.”*
  - **Tagihan:** *“Yth. Bapak/Ibu wali {nama_murid}, tagihan les periode {tanggal_awal}
    sampai {tanggal_akhir} sebesar {total} sudah terbit dengan nomor {nomor_invoice}.
    Terima kasih.”*
- Semua template tetap dapat diubah di menu **Pesan WhatsApp**, memakai placeholder
  yang sudah ada + placeholder baru bila event baru ditambahkan (mis. `{nama_mapel}`,
  `{sisa_paket}`); daftar placeholder dan validasi perlu diperbarui.
- Pengiriman tetap lewat aksi **Chat**/`wa.me` atau salin pesan, menghormati nomor tidak
  valid, pengecualian Libur/Batal/Pindah, cuti, dan jadwal pengganti. Pengingat otomatis
  dengan WorkManager hanya untuk event yang sudah didukung; event baru mengikuti fondasi
  `Sesi` agar tidak mengirim untuk sesi yang dibatalkan/diliburkan.
- Event & prioritas final pengingat WhatsApp dicantumkan di rencana P2 sprint berikutnya.

### 5.4 Opsi pendekatan migrasi data lama

| Opsi | Cara | Risiko | Kecepatan | Keputusan |
|---|---|---|---|---|
| **MIG-A — Strangler** | Tabel & alur lama tetap untuk data historis & pascabayar; tabel baru untuk mode baru; facade menyatukan tampilan | Dua mesin hidup lama → spageti jika tidak dipensiunkan | Rilis cepat | Tidak dipilih |
| **MIG-B — Refactor inti penuh** | Semua mode (termasuk pascabayar) pindah ke `Sesi` + `KehadiranMurid` + `KehadiranTutor`; layar, DAO, repository, backup, dan test disesuaikan. Karena produk belum dipakai, skema baru boleh dibuat bersih tanpa mempertahankan tabel `Presensi`/`Ketidakhadiran`/`PengecualianSesi` sebagai sumber kebenaran | Paling berisiko saat refactor, butuh test regresi lengkap; risiko data hilang rendah karena belum ada pengguna | Lebih lama | **Dipilih (K-02)** |
| **MIG-C — Tambal `Presensi`** | Tambah kolom status, sesiId, tutorHadir, dsb. ke `Presensi` | Paling cepat tetapi melanggar tujuan “tidak spageti”; aturan bulanan flat, klasikal, dan honor 0 murid tetap tidak muat | Cepat | Ditolak |

**Rekomendasi pelaksanaan MIG-B:**

- Ganti inti menjadi `Sesi` + `KehadiranMurid` + `KehadiranTutor`; `Presensi` lama
  tidak lagi menjadi pusat. Bila perlu, fungsi pengecualian Libur/Batal/Pindah dan
  ketidakhadiran Izin/Sakit/Alpa dipertahankan sebagai perilaku UI yang dipetakan ke
  `Sesi`/`KehadiranMurid`.
- Karena produk belum dipakai, **tidak perlu** membangun migrasi SQL rumit dari data
  lokal lama. Untuk perangkat pengembangan yang berisi data uji, boleh reset/rebuild
  skema. Setelah rilis nyata, disiplin migrasi & backup pra-migrasi (`MigrationManager`)
  berlaku kembali.
- Backup CSV tetap wajib: `TABLES`/schema version/CsvBackup menyesuaikan entitas baru
  dan test roundtrip; format lama tidak wajib dipertahankan jika tidak ada pengguna.
- Test unit domain + test layar/regresi operasional wajib karena refactor menyentuh
  hampir semua layar (Dashboard, Jadwal, Murid, Tutor, Keuangan, Pengaturan, Bantuan).

### 5.5 Strategi UX (agar tidak mengorbankan kenyamanan)

1. **Tiga pilihan mode dengan bahasa manusia, bukan istilah teknis** saat membuat
   jadwal/paket murid:
   - “Bayar per pertemuan yang hadir” (pascabayar — default lama)
   - “Paket bulanan, bayar tetap tiap bulan” → pilih frekuensi 1x/2x/3x seminggu
     (4/8/12 pertemuan per bulan)
   - “Paket pertemuan prabayar” → jumlah sesi + masa berlaku
2. **Preset kebijakan, bukan rule builder (K-03):** pilihan seperti Ketat / Standar /
   Longgar untuk ganti sesi, “Libur / Tagih ekstra” untuk kelebihan jadwal. Detail
   kebijakan tidak dibuka per murid. Pengaturan batas pemberitahuan Izin cukup satu
   kolom angka dengan default **0 = tanpa batas** (dan penjelasan “0 artinya tidak ada
   batas waktu pemberitahuan”).
3. **Info Alpa yang jelas, tanpa menambah pengaturan:** saat memilih status kehadiran,
   tampilkan info singkat bahwa **Alpa tidak dapat diganti**; pengguna yang ingin
   memberi kesempatan ganti bisa memilih Izin/Sakit. Jangan menambah toggle “Alpa boleh
   diganti”.
4. **Operasi harian cukup 1 layar:** di hari sesi, admin melihat daftar sesi; default
   semua murid `HADIR` dan tutor `HADIR`; admin hanya menandai pengecualian lalu simpan.
   Tidak ada pertanyaan tentang mode/kuota di layar kehadiran. Untuk 0 murid, admin tetap
   bisa menekan “Sesi selesai / tutor hadir” agar honor tercatat.
5. **Koreksi honor tersembunyi di detail:** tombol **Koreksi Honor** ada di detail
   sesi/honor atau riwayat pembayaran honor; form hanya meminta nominal (+/-) dan
   catatan. Tidak ada menu aturan khusus pembatalan/kelas gabungan.
6. **Dashboard aksi** (sudah ada polanya) ditambah tugas baru: “Periode Oktober punya 9
   kemunculan (lebih 1)”, “3 hak ganti akan hangus”, “Tagihan bulan depan belum
   dibuat”, “Honor 4 sesi belum dibayar”.
7. **Rekap transparan:** detail sesi menunjukkan status murid, status tutor, libur/ekstra/
   pengganti, item tagihan, dan honor — satu layar, tanpa istilah internal.
8. **Kompatibilitas & default:** karena produk belum dipakai, tidak ada beban mempertahankan
   data lokal lama; alur privat 1:1 yang sudah nyaman harus tetap menjadi default
   pengalaman, dan pilihan klasikal/paket muncul saat dibutuhkan agar tidak memenuhi
   layar pengguna yang hanya butuh les privat pascabayar.
9. **Template WA lebih sopan** (bagian 5.3 G): perubahan teks default tidak mengubah
   alur kerja; semua template tetap bisa diedit.

### 5.6 Ringkasan rekomendasi per gap

| Gap | Strategi yang disarankan | Opsi cadangan |
|---|---|---|
| G-01, G-02 | Mode `BULANAN_FLAT` + tagihan item; absensi tidak mengubah tagihan | Tagihan pascabayar dengan biaya absen (kurang cocok pasar) |
| G-03 | Kebijakan `LEBIH_LIBUR` / `LEBIH_TAGIH_EKSTRA` per enrollment + konfirmasi per periode; Pengecualian yang ada dipertahankan | Libur global tanpa opsi ekstra (lebih kaku) |
| G-04, G-05 | Sesi konkret + hak ganti (M1) dengan preset; batas pemberitahuan Izin configurable default 0; Alpa tidak dapat ganti (info UI, tanpa config) | Pindah sesi langsung (M2) untuk privat 1:1 |
| G-06 | `KehadiranMurid` H/I/S/A per Sesi; default hadir; LIBUR/BATAL/EKSTRA/PENGGANTI di Sesi | Hanya biner + catatan (tidak cukup) |
| G-07 | Cuti di level murid/enrollment (mempertahankan perilaku kode saat ini) + tidak ada sesi/tagihan/kuota selama cuti; masa aktif paket diperpanjang | Nonaktifkan murid (tidak disarankan; cascade jadwal) |
| G-08 | Kelas + peserta (K-01 keduanya); fondasi banyak peserta sejak R1, UI klasikal R3 | Tunda klasikal (ditolak pemilik) |
| G-09..G-11 | `KehadiranTutor` per sesi + honor ledger per sesi flat; tutor hadir 0 murid tetap dibayar | Honor manual standby (H2; tidak disarankan) |
| G-12, G-13 | Hanya per sesi flat; aturan khusus hanya tutor hadir + 0 murid = bayar penuh; sisanya koreksi (+/-) + catatan | Skema per jam/fixed (dihapus); payroll penuh (tidak disarankan) |
| G-14 | Paket kuota di atas `Sesi`/`KehadiranMurid`; konsep prabayar lama diadaptasi; dikerjakan di R4 | Implementasi draft lama apa adanya (tidak disarankan) |
| G-15 | Peringatan sisa paket sederhana di R4; event WA lanjutan di P2 | Tanpa peringatan (berisiko telat perpanjang) |
| G-16 | Fondasi item tagihan generik di R2; pendaftaran/transport/diskon/prorata di P2 | Field khusus per kasus (spageti) |
| G-17 | Perluas template WA bertahap; lebih banyak event & bahasa sopan; pengiriman tetap manual `wa.me` | Manual penuh tanpa template |
| G-18 | Portal/login lokal multi-peran masuk rencana P2 sprint berikutnya; Opsi B server digerbang terpisah | Kerjakan paralel dengan R1–R4 (risiko fokus & kompleksitas) |

---

## 6. Target Arsitektur & Model Data (Ringkas, untuk Diskusi)

### 6.1 Alur konseptual

```text
                       +---------------------------+
                       |  Enrollment / Peserta     |
                       |  (mode tagihan, preset)   |
                       +-------------+-------------+
                                     | menghasilkan
                                     v
+----------+   pola    +-----------+------------+   kehadiran   +------------------+
|  Jadwal  |---------->|  Sesi (kemunculan)     |-------------->| KehadiranMurid   |--+
| (boleh   |  mingguan | TERJADWAL/LIBUR/BATAL/ |  (1..N)       | H/I/S/A          |  |
|  banyak  |           | EKSTRA/PENGGANTI/      |               +------------------+  |
|  peserta)|           | TERLAKSANA, tutor      |                                     |
+----------+           | snapshot, sesi asal    |                                     |
                       +-----------+------------+                                     |
                                   | kehadiran (1)                                    v
                                   v                                        +----------------------+
                       +------------------------+                         | Tagihan + Item       |
                       | KehadiranTutor         |                         | (per murid: bulanan, |
                       | HADIR/TIDAK_HADIR      |                         |  pascabayar, ekstra, |
                       +-----------+------------+                         |  item P2)            |
                                   |                                        +----------+-----------+
                                   v                                                   |
                       +------------------------+                                     v
                       | Honor Tutor (ledger)   |                         +----------------------+
                       | per sesi flat +        |                         | Pembayaran Tagihan   |
                       | KoreksiHonor (+/-)     |                         +----------------------+
                       | estimasi -> dibayar    |
                       +------------------------+
```

Prinsip: **satu kejadian dicatat sekali** (sesi & kehadiran), lalu dipakai berkali-kali
untuk tagihan, honor, rekap, dan portal. Privat 1:1 = satu `Sesi` dengan satu
`KehadiranMurid`; klasikal = satu `Sesi` dengan banyak `KehadiranMurid`.

### 6.2 Entitas baru / perubahan (konsep, bukan DDL final)

| Entitas | Isi pokok | Catatan |
|---|---|---|
| `Jadwal` | Pola rutin mingguan: hari, jam, mapel, tutor default, honor flat default, lokasi, jenis `Individu`/`Klasikal`, status | `muridId` tunggal diganti relasi peserta/enrollment; jadwal klasikal punya banyak peserta |
| `Kelas` (klasikal) | Wadah peserta (nama, mapel, jenjang, tutor default, pola jadwal) | Minimal; **tanpa** kapasitas, ruang, daftar tunggu. Boleh tidak dipakai untuk privat |
| `Enrollment` / `PesertaJadwal` | murid, jadwal/kelas, tarif murid, mode (`PASCABAYAR`/`BULANAN_FLAT`/`PAKET_KUOTA`), preset lebih/ganti/cuti, periode mulai, status | Sumber kebijakan per murid/program; satu murid bisa ikut beberapa jadwal |
| `Sesi` | jadwal/kelas, tanggal, jam (snapshot), mapel/tutor snapshot, status (`TERJADWAL`/`LIBUR`/`BATAL`/`EKSTRA`/`PENGGANTI`/`TERLAKSANA`), `isEkstra`, `penggantiDariSesiId` | Menjawab G-03/G-04/G-06; menyerap semantik `PengecualianSesi` dan kalender rutin |
| `KehadiranMurid` | sesi, murid/enrollment, status H/I/S/A, hak ganti terkait, catatan | Unik `(sesi, murid)`; privat 1 baris, klasikal N baris |
| `HakGanti` | murid, sesi asal, status (tersedia/terjadwal/terpakai/hangus), kedaluwarsa, sesi pengganti, alasan | Menjawab G-04/G-05; Alpa tidak pernah membuat hak ganti |
| `KehadiranTutor` | sesi, tutor, status `HADIR`/`TIDAK_HADIR`, jam, catatan | Satu per sesi; menentukan honor flat; mencatat tutor hadir saat 0 murid |
| `Tagihan` + `ItemTagihan` | tagihan per murid; item generik: `sesi`/`pascabayar`, `bulanan`, `ekstra`, `pendaftaran`, `transport`, `koreksi`/komponen P2 | Pembayaran & koreksi tetap pakai `PembayaranTagihan`; tidak ada tagihan gabungan kelompok |
| `HonorTutor` (ledger) + `KoreksiHonor` | sesi/tutor, nominal flat, status estimasi/dibayar, koreksi bernominal +/- + catatan | Menggantikan ketergantungan ke `Presensi`; satu sesi dibayar sekali; koreksi tidak menghapus record |
| `PaketLes` + `PembayaranPaket` + `PemakaianPaket` (R4) | paket per murid+mapel, kuota, harga, masa berlaku opsional, pembayaran signed, pemakaian per sesi/kehadiran murid | Diadaptasi dari rancangan lama; relasi ke `Sesi`/`KehadiranMurid`, bukan `Presensi` |
| Cuti pada `Murid`/`Enrollment` | `cutiMulai`, `cutiKembali`, penanda cuti | Mempertahankan perilaku GAP-10; saat membangkitkan `Sesi`, rentang cuti tidak menghasilkan sesi/tagihan/kuota; masa aktif paket diperpanjang |
| `Akun` (P2) | username, role, ref tutor/murid, hash PIN, status | Tidak masuk R1–R4; direncanakan di P2 |

### 6.3 Domain logic: kebijakan sebagai objek, bukan `if` tersebar

```kotlin
sealed interface BillingMode {
    data object Pascabayar : BillingMode
    data class BulananFlat(
        val kuotaPeriode: Int,
        val aturanLebih: AturanLebih,       // LIBUR | TAGIH_EKSTRA
        val presetGanti: PresetGanti
    ) : BillingMode
    data class PaketKuota(val jumlahSesi: Int, val masaBerlakuHari: Int?) : BillingMode
}

// Preset saja (K-03): pengguna memilih preset, bukan menyusun aturan per murid.
enum class PresetGanti { KETAT, STANDAR, LONGGAR }

// Batas pemberitahuan Izin configurable; default 0 = tanpa batas.
// Alpa TIDAK ikut di sini: Alpa selalu tidak dapat diganti.
data class KebijakanIzin(val batasPemberitahuanJam: Int = 0)

sealed interface HonorPolicy {
    data class PerSesiFlat(val honorPerSesi: Int) : HonorPolicy
}

// Koreksi umum untuk semua kasus khusus honor: + menambah, - memotong.
data class KoreksiHonor(val nominal: Int, val catatan: String)
```

Aturan main: setiap mode/kebijakan adalah fungsi murni yang diuji unit (mis.
`HitungTagihanPeriode`, `HitungHakGanti`, `HitungHonorSesi`, `TerapkanKoreksiHonor`,
`PilihPaketFefo`), sehingga tidak ada logika finansial bercabang di dalam
Composable/ViewModel. `Billing` yang sudah ada tetap dipakai untuk `statusBayar`,
`sisaTagihan`, dan `selisihBayar` agar tidak ada duplikasi rumus status pembayaran.

### 6.4 Prinsip yang tidak berubah

- Offline-first, satu perangkat, data lokal, tanpa server sampai ada keputusan P2
  (portal); nominal integer Rupiah; tanggal ISO; ID mudah dibaca.
- Tagihan/honor memakai snapshot saat sesi dibuat; koreksi keuangan berupa record baru,
  bukan hapus.
- Alur kerja harian pengelola tetap sederhana: mode/preset diatur sekali di data
  murid/jadwal, sedangkan layar harian hanya menanyakan kehadiran dan selesai.

---

## 7. Prioritas & Roadmap yang Disarankan

**Urutan eksekusi sesuai keputusan pemilik:** R0 → R1 → R2 → **R4** → R3 → P2/R5
(dipisah ke sprint berikutnya). **P3 dihapus.**

| Tahap | Isi | Gap yang ditutup | Alasan urutan |
|---|---|---|---|
| **R0 — Keputusan & desain** | Finalkan keputusan terbuka di bagian 8; finalkan skema MIG-B (`Sesi` + `KehadiranMurid` + `KehadiranTutor` + item tagihan + ledger honor), preset, kebijakan batas Izin default 0, adaptasi cuti; rencanakan backup CSV skema baru | – | Menghindari membangun di atas fondasi yang akan dibongkar; produk belum dipakai → skema bersih |
| **R1 — Fondasi Sesi + Kehadiran + Honor** | `Sesi` dari pola jadwal (masuk semantik Pengecualian Libur/Batal/Pindah), `KehadiranMurid` (H/I/S/A) untuk 1..N peserta, `KehadiranTutor`, honor per sesi flat termasuk 0 murid, koreksi honor +/- + catatan, tampilan operasional harian; UI masih ramah alur privat 1:1 | G-06, G-09, G-10, G-11, G-13; fondasi G-04 & G-08 | Fondasi untuk semua mode; data model sudah multi-peserta agar klasikal tidak refactor lagi |
| **R2 — Bulanan Flat + Sesi Lebih + Hak Ganti + Cuti** | Mode `BULANAN_FLAT`, tagihan item, preset `LEBIH_LIBUR`/`LEBIH_TAGIH_EKSTRA`, `HakGanti` + preset ganti, batas pemberitahuan Izin configurable (default 0), info Alpa tidak dapat ganti, adaptasi cuti (sesi cuti tidak ditagih & masa aktif paket diperpanjang), konfirmasi kelebihan kemunculan per periode | G-01, G-02, G-03, G-04, G-05, G-07 (inti), G-16 (fondasi item) | Menutup model paling populer setelah fondasi siap |
| **R4 — Paket Kuota** *(dikerjakan setelah R2 sesuai K-04)* | Revisi rancangan prabayar di atas `Sesi`/`KehadiranMurid`: `PaketLes`, `PembayaranPaket`, `PemakaianPaket`; Lunas dulu, FEFO/otomatis dengan opsi pascabayar, masa berlaku opsional, koreksi pembatalan pemakaian, guard anti double-billing, peringatan sisa paket sederhana; **tanpa** skema honor tambahan (honor tetap per sesi flat) | G-14, G-15 | Model pendapatan prabayar populer; harus setelah Sesi ada agar tidak membangun ledger ketiga |
| **R3 — Klasikal/kelompok** *(setelah R4)* | UI & alur `Kelas` + peserta (`Enrollment`) di atas `Sesi` multi-peserta yang sudah disiapkan R1: form jadwal Individu/Klasikal, validasi bentrok tutor & tiap murid, kehadiran per peserta, tagihan per peserta (boleh mode berbeda), honor sekali per sesi, pengingat sekali per sesi, Dashboard ringkas jumlah murid | G-08 (menguatkan G-10) | Melengkapi segmen klasikal; tidak memaksa refactor kedua karena fondasi sudah siap |
| **P2 / R5 — Sprint berikutnya** | Portal & login lokal, perluasan pengingat WhatsApp (event & bahasa sopan), auto-tagihan/rekap/laporan sederhana, komponen tagihan komersial (pendaftaran, transport, diskon, prorata) | G-16 (fitur), G-17, G-18 | Dipisah ke [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md) agar fokus R1–R4 tidak melebar |

**Quick win vs fondasi:**

- Tidak ada quick win aman untuk honor klasikal/0 murid atau tagihan bulanan flat tanpa
  menyentuh konsep Sesi/Kehadiran. Menambal `Presensi` hanya memindahkan masalah.
- Quick win yang aman dan tetap berguna: memperbaiki teks/info UI (mis. info Alpa tidak
  dapat ganti), merapikan template WhatsApp agar lebih sopan, dan memetakan perilaku
  Pengecualian/Ketidakhadiran/cuti yang sudah ada ke desain `Sesi` — semuanya diserap
  ke R0–R2.

---

## 8. Keputusan yang Sudah Final & yang Masih Perlu Diputuskan

### 8.1 Sudah final (jangan ditanyakan ulang)

- **K-01:** layani **privat 1:1 dan klasikal/kelompok**. Fondasi multi-peserta sejak R1;
  UI klasikal di R3.
- **K-02:** **MIG-B** — refactor penuh ke `Sesi` + `KehadiranMurid` + `KehadiranTutor`;
  pascabayar ikut pindah; produk belum dipakai → skema boleh dibangun bersih.
- **K-03:** **preset saja** untuk kebijakan ganti/lebih.
- **K-04:** setelah R2, prioritas **R4 (Paket Kuota)**, lalu R3 (Klasikal).
- **K-05:** paket prabayar dikerjakan setelah fondasi Sesi (R4), rancangan lama direvisi
  di atas `Sesi`.
- **K-06:** honor tutor **hanya per sesi flat**; skema lain dihapus.
- **K-07:** cuti **sudah ada di kode** (status Cuti + tanggal cuti + jadwal nonaktif
  sementara); perilakunya dipertahankan dan diadaptasi ke fondasi baru.
- **Izin:** batas pemberitahuan **configurable, default 0 = tanpa batas**.
- **Alpa:** tidak dapat diganti; cukup **info di UI**, tanpa config.
- **Honor kasus khusus:** hanya aturan tutor hadir + 0 murid = dibayar penuh; sisanya
  **koreksi positif/negatif + catatan**.
- **P2** dipindah ke rencana sprint berikutnya; **P3 dihapus**.

### 8.2 Yang masih perlu diputuskan pemilik sebelum execution plan

Poin berikut adalah **keputusan produk/UX yang belum ditentukan** oleh jawaban di atas.
Rekomendasi saya dicantumkan bila ada.

**Wajib sebelum execution plan R1/R2 (fondasi & bulanan flat):**

1. **Nilai preset ganti & preset default.** K-03 hanya memilih “preset saja”, belum
   menetapkan isi preset. Rekomendasi: `KETAT` (tidak ada ganti untuk izin/sakit),
   `STANDAR` (default: 1 hak ganti 1:1, maks. 2/bulan, berlaku periode berjalan),
   `LONGGAR` (boleh carry-over selama paket aktif); **Alpa selalu tidak dapat ganti**.
   Perlu konfirmasi: apakah preset ini sudah sesuai, atau ingin lebih sederhana (mis.
   cukup dua preset)?
2. **Penempatan & cara catat batas pemberitahuan Izin.** Rekomendasi: satu pengaturan
   global **“Batas pemberitahuan Izin (jam)”** default **0 = tanpa batas** (berlaku
   lembaga, bukan per murid agar tidak ribet). Jika nilainya > 0, apakah form Izin cukup
   menampilkan pilihan ringan “Kabar diterima sebelum batas waktu?” (Ya/Tidak), atau
   perlu input tanggal/jam pemberitahuan? Rekomendasi: pilihan ringan Ya/Tidak.
3. **Apakah batas pemberitahuan berlaku juga untuk Sakit?** Rekomendasi: Izin dan Sakit
   sama-sama bisa dapat hak ganti bila memenuhi batas (dengan catatan untuk Sakit bila
   perlu); alternatif: Sakit selalu boleh ganti tanpa batas. Perlu dipilih.
4. **Definisi satu periode `BULANAN_FLAT`.** Rekomendasi: **bulan kalender** (tanggal 1
   sampai akhir bulan) atau **periode 30 hari sejak tanggal mulai**? Mana yang lebih
   mudah dipahami pengelola? Untuk awal, masuk tengah periode memakai preset `MULAI_PERIODE_PENUH`
   (prorata ditunda ke P2) — konfirmasi apakah ini dapat diterima.
5. **Perlakuan cuti pada bulanan flat & paket kuota.** Rekomendasi: selama cuti tidak
   ada sesi/tagihan/kuota yang terpotong, dan masa aktif bulanan/paket diperpanjang
   otomatis selama cuti. Perlu konfirmasi: apakah perpanjangan otomatis ini disetujui,
   dan apakah panjang cuti perlu dibatasi (kode sekarang membebaskan tanggal kembali;
   rekomendasi tetap tanpa batas keras).
6. **Kapan koreksi honor boleh dibuat.** Rekomendasi: koreksi (+/-) + catatan dapat
   ditambahkan **per sesi/tutor sebelum pembayaran** (mengubah estimasi) dan **setelah
   pembayaran** (koreksi pembayaran), tanpa menghapus record. Konfirmasi apakah koreksi
   setelah pembayaran cukup memakai mekanisme koreksi pembayaran honor yang sudah ada.
7. **Mode tagihan default untuk murid/jadwal baru.** Saat membuat jadwal/murid, apakah
   pengguna wajib memilih mode (pascabayar / bulanan flat / paket kuota) atau ada
   default? Rekomendasi: tampilkan tiga kartu pilihan dengan **default Pascabayar**
   (perilaku paling mirip sekarang), dan pengguna dapat mengubah mode di data murid/paket.
8. **Konfirmasi asumsi migrasi:** karena produk belum dipakai, data lokal lama boleh
   dibuang/di-reset dan format backup CSV lama tidak wajib diimpor pada rilis baru.
   (Berdasarkan jawaban “produk belum dipakai”, ini dianggap boleh; konfirmasi sekali
   lagi sebelum R0 menetapkan skema final.)

**Diperlukan sebelum R3 (klasikal):**

9. **Aturan peserta klasikal:** minimal 2 murid untuk jadwal Klasikal? Apakah satu
   murid boleh lalu diubah menjadi klasikal? Rekomendasi: jadwal bertipe Individu (1
   murid) atau Klasikal (≥ 2 murid); ubah tipe lewat edit jadwal bila peserta berubah.
10. **Tarif klasikal di UI:** satu nominal tarif untuk semua peserta (disimpan per
    murid di database) atau boleh berbeda per peserta di form? Rekomendasi: satu field
    tarif di UI agar form ringan; database tetap per murid.
11. **Bolehkah satu kelas berisi murid lintas jenjang?** Jika ya, bagaimana cek
    kompetensi tutor (semua jenjang atau minimal satu)? Rekomendasi untuk kesederhanaan:
    satu kelas sebaiknya satu jenjang; jika lintas jenjang dibolehkan, tutor dicek
    kompeten untuk semua jenjang peserta.
12. **Mode tagihan tiap peserta klasikal:** apakah tiap murid boleh berbeda mode
    (mis. satu bulanan flat, satu pascabayar)? Rekomendasi: ya, karena mode melekat
    pada enrollment murid dan tagihan tetap per murid.
13. **Perubahan peserta di tengah periode:** rekomendasi V1: daftar peserta bisa
    diubah lewat edit jadwal, sesi/tagihan lampau memakai snapshot; belum perlu riwayat
    masuk-keluar per tanggal yang rumit.

**Untuk P2 (sprint berikutnya, sebelum rencana P2 dieksekusi):**

14. Pilih prioritas item P2 (portal login vs perluasan pengingat WA vs rekap/laporan
    vs komponen tagihan) dan jawab pertanyaan portal di
    [PLAN_P2_NEXT_SPRINT.md](PLAN_P2_NEXT_SPRINT.md): perangkat login Opsi A lokal vs
    Opsi B online, izin tulis tutor/siswa, akun siswa vs wali, jenis kredensial &
    biometrik, durasi auto-lock, apakah catatan tagihan/presensi boleh dilihat siswa/wali.
15. Untuk perluasan WhatsApp: pilih event mana yang dikerjakan lebih dulu dan konfirmasi
    gaya sapaan (mis. `Halo Kak` untuk tutor, `Yth. Bapak/Ibu wali` untuk orang tua).

---

## 9. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Refactor MIG-B merusak alur lama | Fitur admin rusak/kehilangan data uji | Produk belum dipakai → skema boleh bersih; backup pra-migrasi tetap tersedia; test unit domain + regresi seluruh alur lama; rilis bertahap |
| Terlalu banyak mode & aturan → UX berat | Pengguna bingung, adopsi turun | Tiga kartu mode, default cerdas, preset saja, advanced dilipat; info Alpa singkat; koreksi honor tersembunyi di detail |
| Duplikasi ledger (tagihan/honor) | Spageti & selisih angka | Satu ledger item tagihan dan satu ledger honor per sesi; jangan tambah mesin kedua; hapus ketergantungan ke `Presensi` setelah MIG-B |
| Honor ganda untuk kelas klasikal | Kelebihan bayar | Honor dihitung per `Sesi` × `KehadiranTutor` (satu per sesi), bukan per murid; test unit kasus grup |
| Honor 0 murid tidak tercatat | Tutor merasa tidak dibayar | `KehadiranTutor` wajib bisa diisi walau 0 `KehadiranMurid`; Dashboard/aksi menandai sesi tutor hadir; test khusus |
| Koreksi honor disalahgunakan | Sengketa/keuangan kacau | Koreksi selalu berupa record bernominal + catatan wajib, tidak menghapus record; riwayat terlihat; batas akses pengelola |
| Sesi pengganti disalahgunakan (hak hangus/berulang) | Sengketa & beban tutor | Preset batas waktu/kuota/masa berlaku; batas pemberitahuan configurable (default 0); Alpa tanpa hak ganti + info UI; audit sesi asal → pengganti |
| Alpa tetap dianggap bisa ganti karena tidak ada config | Kebingungan | Info eksplisit di form kehadiran dan FAQ; tidak ada toggle tersembunyi; test teks/UI |
| Paket kuota dibangun terlalu dini | Ledger ketiga terpisah & spageti | Ikuti urutan K-05/K-04: bangun di atas `Sesi` setelah R2; adaptasi rancangan lama, bukan salin mentah |
| Data CSV/backup tidak sinkron dengan skema baru | Restore gagal / data hilang | Perbarui `TABLES`/schema version/CsvBackup bersamaan dengan MIG-B; test export-import roundtrip; data lama boleh tidak diimpor sesuai keputusan |
| Cuti tidak sinkron dengan tagihan bulanan/paket | Tagihan dobel atau masa aktif hangus | Uji skenario cuti di R2/R4; sesi dalam rentang cuti tidak ditagih/dihitung kuota; perpanjangan masa aktif diuji |
| Scope creep P2/P3 menunda fondasi | Rilis inti tertunda | P3 dihapus dari cakupan; P2 dikunci di rencana sprint berikutnya; jangan kerjakan paralel sebelum R1–R2 stabil |
| Pengingat WA dianggap otomatis/spam | Pengguna mengira aplikasi mengirim sendiri | Tetap manual lewat `wa.me`; template lebih sopan; tidak ada pengiriman otomatis tanpa keputusan terpisah |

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

**Software manajemen bimbel (pembanding fitur & pengingat WhatsApp)**
- Tutorio — https://tutorio.id/
- Schoolory — https://schoolory.com/id/aplikasi-manajemen-bimbel
- Happy Kamper — https://happykamper.io/id/solutions/bimbel
- Arton Tutor — https://www.artonlabs.com/store/app-arton-tutor/
- RAKU — https://getraku.id/
- KasirXpert (paket pertemuan & bulanan) — https://kasirxpert.com/solusi/tempat-les
- Bukujanji (paket pertemuan/membership) — https://www.bukujanji.com/id/sistem-booking/kelas

**Catatan:** pengamatan kompetitor untuk event & bahasa pengingat WhatsApp (bagian
5.3 G) berasal dari riset awal pemilik/kompetitor yang sudah disebutkan di atas; belum
ada daftar URL terpisah untuk setiap template pesan.

---

## 11. Penutup

Pasar tidak meminta Lespri menjadi seperti software cloud besar. Yang diminta adalah
**model bisnis inti yang benar**: murid membayar paket bulanan/pertemuan (absen tetap
dibayar), sesi bisa libur/ekstra/ganti, dan tutor dibayar dari kehadirannya (termasuk
kelas kosong dan klasikal) dengan skema sederhana **per sesi flat**. Semua itu
bertumpu pada satu perbaikan konseptual: **pisahkan Sesi, Kehadiran Murid, Kehadiran
Tutor, dan Komitmen Komersial** — lalu jadikan mode bisnis sebagai kebijakan preset di
atasnya. Keputusan pemilik sudah mengarah ke sana: **MIG-B**, melayani **privat dan
klasikal**, **tanpa P3**, dengan **P2 direncanakan di sprint berikutnya**. Langkah
berikutnya adalah menutup keputusan terbuka di bagian 8.2, lalu menyusun execution plan
R1–R2–R4–R3 yang fokus dan tidak melebar.
