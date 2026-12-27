# Panduan Pitching ke Calon Klien — lespri

> **Untuk:** pemilik/operator lespri yang melakukan pendekatan ke calon klien.
> **Acuan kebenaran fitur:** [README.md](README.md) dan [FAQ.md](FAQ.md). Bahasa manfaat mengacu ke [PAIN_POINTS.md](PAIN_POINTS.md). Jangan menjanjikan fitur yang belum ada di README/FAQ.
> **Versi dokumen:** 1.1 · **Terakhir diperbarui:** 27 Desember 2026 · **Bahasa:** Indonesia

---

## 1. Inti Pitch dalam 30 Detik

Lespri adalah aplikasi Android **offline-first** untuk pengelola les privat atau bimbel rumahan yang merangkap admin, bendahara, dan koordinator tutor. Satu aplikasi dipakai untuk mencatat jadwal, presensi, tagihan murid, honor tutor, dan margin per pertemuan.

**Kalimat inti yang bisa dipakai:**

> "lespri membantu pengelola les privat mencatat jadwal, presensi, tagihan murid, honor tutor, dan margin per pertemuan di satu aplikasi Android yang bisa jalan offline. Jadi Bapak/Ibu tidak perlu mencocokkan buku, Excel, dan chat WhatsApp untuk tahu apa yang harus dibereskan hari ini."

**Tiga hal yang paling mudah diingat calon klien:**

1. **Tahu apa yang harus dikerjakan hari ini** — Dashboard menampilkan jadwal hari ini dan hal yang perlu ditindaklanjuti.
2. **Tagihan dan honor tidak dobel** — tagihan dan honor dihitung dari Presensi sesi yang benar-benar tercatat.
3. **Data ada di ponsel sendiri** — aplikasi tetap jalan tanpa internet, dan data bisa dibackup lewat arsip ZIP berisi CSV per entitas.

Jangan membuka obrolan dengan daftar semua fitur. Cukup sampaikan inti di atas, lalu **cari tahu masalah calon klien dulu**.

---

## 2. Aturan Main Sebelum Mengirim Pesan

- **Jual masalah, bukan menu.** Calon klien peduli pada "tidak lupa menagih" dan "tidak dobel bayar honor", bukan pada istilah teknis.
- **Satu pesan, satu pertanyaan.** Jangan kirim paragraf panjang berisi perkenalan, daftar fitur, harga, dan link sekaligus.
- **Jangan kirim brosur/link di pesan pertama** kecuali diminta. Minta izin dulu.
- **Jangan mengarang harga, testimoni, angka penghematan, atau fitur.** Kalau belum tahu jawabannya, bilang akan dicek.
- **Kualifikasi dulu.** Pastikan calon klien adalah pengelola/pemilik/admin yang memakai Android. Tutor dan orang tua tidak memakai aplikasi ini.
- **Jangan menjelekkan cara lama atau kompetitor.** Hargai proses yang sudah jalan, lalu tanyakan bagian yang paling merepotkan.
- **Hormati waktu.** Kirim di jam wajar, hindari malam terlalu larut. Follow-up maksimal 2–3 kali dengan nilai baru, bukan "gimana kak?".
- **Jaga privasi.** Jangan minta data murid/tutor asli sebelum ada izin. Untuk demo, gunakan data contoh.
- **Gunakan bahasa manusia.** Hindari istilah database, entity, CRUD, WorkManager, snapshot, dan istilah teknis lain kecuali calon klien yang memulai.

**Panduan singkat channel:**

| Channel | Cocok untuk | Nada |
|---|---|---|
| WhatsApp | Referral, follow-up, calon klien yang sudah kenal | Santai, sopan, singkat |
| Instagram/TikTok DM | Pemilik bimbel/tutor yang aktif posting | Ringan, personal, tidak spam |
| Email | Lembaga/bimbel formal atau alamat bisnis | Rapi, singkat, ada subjek jelas |
| Telepon/voice note | Referral hangat atau setelah chat awal | Izin dulu, maksimal 1 menit pembuka |

---

## 3. Formula Pitch 5 Langkah

Pakai urutan ini untuk semua target pasar:

1. **Sapa & izin** — perkenalkan diri, sebut alasan menghubungi, minta izin bertanya.
2. **Cari konteks** — ajukan satu pertanyaan tentang kondisi sekarang.
3. **Cermin pain** — ulangi masalah dengan kata-kata calon klien, tunjukkan kamu mendengar.
4. **Jembatan ke fitur** — sebut **maksimal 2–3 fitur** yang langsung menjawab pain itu, bukan seluruh aplikasi.
5. **Langkah kecil** — minta izin demo 10 menit, kirim ringkasan, atau follow-up di hari tertentu.

Contoh alur singkat:

> Kamu: "Boleh saya tahu, sekarang catatan sesi dan tagihan masih di buku/Excel semua, atau sudah pakai aplikasi?"
>
> Calon: "Masih Excel, kadang lupa catat."
>
> Kamu: "Berarti bagian yang paling capek itu memastikan sesi yang sudah jalan tidak lupa ditagih dan honor tutor tidak dobel, ya? lespri justru dibuat untuk alur itu: setelah sesi selesai, pengelola isi Presensi, lalu tagihan dan honor ambil dari data sesi itu. Boleh saya tunjukkan 10 menit alurnya pakai data contoh?"

**Senjata pitch: sambungkan pain ke fitur yang tepat**

| Kalau calon klien bilang… | Bicarakan fitur ini | Bukti singkat yang boleh disebut |
|---|---|---|
| "Data tercecer, tidak tahu prioritas hari ini" | Dashboard | Jadwal hari ini dan daftar **Perlu ditindaklanjuti** yang menaut ke halaman kerja |
| "Sesi sudah lewat tapi lupa dicatat" | Presensi + Dashboard | Badge **Terlewat** dan tombol isi presensi setelah sesi selesai |
| "Jadwal bentrok dan tutor tidak tersedia" | Jadwal + ketersediaan tutor | Validasi bentrok tutor/murid dan ketersediaan; konflik tidak bisa di-override |
| "Cari tutor pengganti lama" | Data tutor + **Jadwal cocok diassign** | Filter kompetensi, ketersediaan, domisili, dan bentrok |
| "Tutor lupa jadwal" | Pengingat lokal + template WhatsApp | Notifikasi pengingat lokal dan tombol buka chat WA manual |
| "Tarif berubah mengacaukan tagihan lama" | Snapshot Presensi | Tarif dan honor tersimpan saat Presensi disimpan |
| "Lupa menagih atau menagih manual" | Buat Tagihan + Tagihan Murid | Tagihan dibuat dari sesi terlaksana; status bayar otomatis; cicilan didukung |
| "Honor tutor dobel atau sengketa" | Honor Tutor | Pembayaran honor per sesi, pencegahan bayar ganda, snapshot tutor |
| "Tidak tahu margin per pertemuan" | Detail jadwal | Ringkasan margin per pertemuan |
| "Takut data hilang saat ganti HP" | Export-Import Data | Backup/restore ZIP berisi CSV per entitas dan pengingat backup |
| "Sering offline" | Seluruh aplikasi inti | Aplikasi offline-first, data lokal di perangkat |
| "Bingung cara pakai" | FAQ + Asisten Lespri | FAQ lokal offline; Asisten Lespri read-only opsional dan butuh internet |

**Yang belum boleh dijual sebagai fitur saat ini:**

- Multi-pengguna, multi-perangkat, atau sinkronisasi cloud.
- Pembatalan/pindah satu sesi atau libur per tanggal (GAP-05, rencana belum dieksekusi).
- Status kehadiran izin/sakit/alpa (GAP-06, rencana belum dieksekusi).
- Cuti/pause murid (GAP-10, rencana belum dieksekusi).
- Les kelompok/klasikal dengan banyak murid dalam satu jadwal.
- Paket prabayar/kuota sesi, diskon, biaya di luar sesi, jatuh tempo otomatis, atau laporan bulanan/laba-rugi.
- Invoice/kuitansi PDF, multi-wali, PIN aplikasi, atau portal untuk orang tua/tutor.
- Aplikasi mengirim WhatsApp otomatis. Pengingat lokal membuka tautan WA dan pesan dikirim manual oleh pengelola.
- Import Excel otomatis di dalam aplikasi. Yang tersedia adalah import backup ZIP berisi CSV per entitas; migrasi dari spreadsheet bisa dibantu sebagai layanan onboarding terpisah.

Kalau calon klien membutuhkan salah satu hal di atas sebagai syarat mutlak, akui terus terang bahwa itu belum tersedia. Lebih baik kehilangan prospek daripada menjanjikan fitur yang tidak ada.

---

## 4. Greetings yang Bisa Dipakai

Sesuaikan nama, konteks, dan gaya bahasa. Jangan copy-paste mentah ke banyak orang tanpa personalisasi.

### G1 — WhatsApp referral (paling hangat)

```text
Halo Kak [Nama], maaf mengganggu waktunya. Saya [Nama] dari [nama bisnis/lespri].
Saya dapat kontak Kakak dari [Nama referrer], katanya Kakak punya usaha les privat/bimbel rumahan.
Boleh saya tanya satu hal: proses catat jadwal dan tagihan sekarang masih manual atau sudah pakai aplikasi?
```

### G2 — WhatsApp cold prospect dengan konteks jelas

```text
Halo Bapak/Ibu [Nama], saya [Nama] dari lespri.
Saya menemukan [nama bimbel/akun] dari [sumber: IG/komunitas/referensi], dan tertarik ngobrol soal operasional les privat.
Boleh saya tahu, untuk catat sesi, tagihan, dan honor tutor sekarang dicatat di mana?
```

### G3 — Instagram/TikTok DM

```text
Hai Kak [Nama]! Aku [Nama] dari lespri.
Aku lihat [konten/cerita] Kakak soal [topik]. Aku penasaran, kalau ngatur jadwal dan honor tutor sekarang masih manual atau sudah ada sistem?
Kalau lagi sibuk, tidak apa-apa aku hubungi lagi di waktu lain.
```

### G4 — Follow-up setelah bertemu di event/kelas/komunitas

```text
Halo [Nama], ini [Nama] dari [event/komunitas] tadi.
Tadi kita sempat bahas [topik singkat]; saya ingat [detail spesifik].
Boleh lanjut tanya sedikit soal [proses yang dibahas]?
```

### G5 — Email formal ke lembaga/bimbel

```text
Subjek: [Nama lembaga] — operasional les privat & honor tutor

Halo Bapak/Ibu [Nama],

Saya [Nama] dari lespri. Kami membuat aplikasi Android offline-first untuk membantu pengelola les privat/bimbel rumahan mencatat jadwal, presensi, tagihan murid, honor tutor, dan margin per pertemuan dalam satu tempat.

Saya melihat [Nama lembaga] mengelola [jumlah tutor/murid] dan ingin memahami apakah alat seperti ini relevan untuk operasional Bapak/Ibu. Apakah boleh saya ajukan 3 pertanyaan singkat lewat balasan email, atau menjadwalkan 10 menit ngobrol?

Terima kasih,
[Nama]
[Nomor WhatsApp]
```

### G6 — WhatsApp ke admin/koordinator (bukan pemilik)

```text
Halo Kak [Nama], saya [Nama] dari lespri. Saya tidak mau mengganggu jam kerja Kakak.
Boleh saya tanya satu hal soal cara catat jadwal/presensi di [nama bimbel]?
Kalau bukan Kakak yang memutuskan untuk coba alat baru, boleh dibantu diarahkan ke orang yang tepat?
```

### G7 — WhatsApp ke tutor freelance yang mulai punya banyak murid/tim

```text
Halo Kak [Nama], saya [Nama] dari lespri.
Aku lihat Kakak cukup aktif mengajar [mapel/jenjang] dan mulai mengelola beberapa murid.
Boleh aku tanya, sekarang jadwal dan pembagian honor ke tutor kalau ada yang bantu ngajar dicatat bagaimana?
```

### G8 — Balasan saat calon klien bertanya "ini aplikasi apa?"

```text
lespri itu aplikasi Android offline untuk pengelola les privat/bimbel rumahan. Isinya untuk catat jadwal, presensi, tagihan murid, honor tutor, dan margin per pertemuan dalam satu tempat.
Boleh aku tahu dulu yang paling bikin repot sekarang: jadwal, tagihan, atau honor tutor? Biar aku tunjukkan bagian yang paling relevan.
```

### G9 — Pembuka telepon/voice note

```text
"Halo Bapak/Ibu [Nama], saya [Nama] dari lespri. Boleh minta 30 detik? Saya dapat referensi dari [sumber] dan mau tanya satu hal soal pencatatan jadwal/tagihan di [nama bimbel]. Kalau sedang sibuk, saya boleh WhatsApp di jam lain?"
```

**Checklist sebelum menekan kirim:**

- [ ] Nama dan konteks personal sudah benar.
- [ ] Tidak ada link/brosur/harga di pesan pertama (kecuali diminta).
- [ ] Hanya ada satu pertanyaan.
- [ ] Panjang pesan nyaman dibaca di layar ponsel.
- [ ] Tidak ada klaim fitur yang belum ada.

---

## 5. Jalur Obrolan per Target Pasar

Pilih target pasar, lalu pilih jalur yang paling cocok dengan respons awal. Jangan memaksakan satu skrip ke semua orang.

| Kode | Target pasar | Ciri cepat | Tujuan awal |
|---|---|---|---|
| T1 | Owner/agen les privat kecil–menengah | 5–30 murid, 1–10 tutor, admin sendiri, masih Excel/WA/buku | Dapat 10 menit demo setelah pain jelas |
| T2 | Bimbel rumahan/agensi les mapan | Puluhan tutor/murid, ada admin/koordinator | Kualifikasi kecocokan single-admin, tawarkan pilot terbatas |
| T3 | Admin/koordinator bimbel | Bukan pemilik, yang input harian | Bantu kerja hariannya, jadikan champion ke owner |
| T4 | Tutor freelance yang mulai punya tim | Banyak murid atau mulai merekrut tutor bantu | Reframe halus jadi agen les terkelola |
| T5 | Bimbel spesialis ujian/CPNS/PPPK | Musiman, volume sesi tinggi | Fokus jadwal, piutang, honor; cek model tagih per sesi |

### T1 — Owner/agen les privat kecil–menengah (ICP utama)

**Siapa:** pengelola yang merangkap admin, bendahara, dan koordinator tutor. Punya beberapa tutor freelance, menagih orang tua, dan membayar honor tutor. Sering bekerja dari Android di sela kesibukan.

**Jalur A — Pain-first (rekomendasi)**

1. Buka dengan **G1/G2**, lalu tanya: "Sekarang jadwal, sesi, tagihan, dan honor dicatat di mana?"
2. Gali satu pain spesifik: "Bagian mana yang paling sering bikin repot atau lupa?"
3. Cermin: "Jadi masalah utamanya bukan cuma mencatat, tapi memastikan sesi yang sudah jalan tidak lupa ditagih dan honor tutor tidak dobel."
4. Sebut 2 fitur yang relevan saja, misalnya Presensi → Buat Tagihan dan Honor Tutor.
5. Minta izin demo: "Boleh saya tunjukkan 10 menit alurnya pakai data contoh? Kalau setelah itu terasa cocok, kita bisa mulai dari 1–2 jadwal dulu."

**Jalur B — Demo-first (kalau dia minta langsung lihat)**

```text
Boleh, aku tunjukkan bagian yang paling relevan dulu. Sebelum itu, dua pertanyaan singkat:
1) Sekarang jumlah murid aktif dan tutor sekitar berapa?
2) Bagian paling sering lupa: catat presensi, menagih, atau bayar honor?
```

Setelah dijawab, kirim 3 screenshot berurutan atau ajak screen share: Dashboard → isi Presensi → Buat Tagihan/Honor. Akhiri dengan satu pertanyaan: "Alur ini mirip proses Bapak/Ibu sekarang?"

**Jalur C — Belum siap/masih ragu**

Jangan paksa. Kirim satu ringkasan pendek yang menyasar pain yang tadi disebut, lalu tawarkan follow-up:

```text
Baik, tidak apa-apa kalau memang belum waktunya. Aku ringkas satu hal yang tadi Bapak/Ibu sebut soal [pain].
Kalau nanti mau lihat alurnya, aku bisa tunjukkan 10 menit pakai data contoh. Boleh aku kabari lagi [hari, 3–7 hari lagi]?
```

**Pertanyaan kunci T1:**

- Sekarang catat jadwal, presensi, tagihan, dan honor di mana?
- Berapa murid aktif dan tutor freelance saat ini?
- Bagian mana yang paling makan waktu atau paling sering lupa?
- Pernah kejadian tagihan telat atau honor dobel? Sesering apa?
- Kalau ada alat yang bisa membantu, prioritas nomor satu apa?

**Hindari:** menyebut semua fitur, menjanjikan WhatsApp otomatis, atau bilang "Excel itu kuno".

---

### T2 — Bimbel rumahan/agensi les mapan

**Siapa:** sudah punya puluhan tutor dan puluhan–ratusan murid, mungkin punya admin/koordinator. Prosesnya lebih banyak dan risikonya lebih besar.

**Hal yang wajib dikualifikasi lebih dulu:** lespri saat ini **satu pengelola di satu perangkat Android**, tanpa login/multi-user/cloud. Jangan pitch sebagai solusi multi-admin real-time. Kalau kebutuhan utamanya banyak admin di banyak perangkat, akui belum cocok.

**Jalur A — Risk-first**

Fokus ke risiko keuangan dan operasional:

1. "Sekarang ada berapa admin yang input data, dan datanya ada di mana?"
2. "Kalau ada murid belum bayar atau honor tutor dobel, bagaimana cara ketahuannya?"
3. "Kalau ponsel yang dipakai admin rusak, data terakhir aman di mana?"
4. Baru jembatani ke Dashboard, tagihan dari Presensi, honor per sesi, margin, dan backup ZIP berisi CSV per entitas.

**Jalur B — Pilot terbatas satu admin**

Usulkan uji kecil yang jujur sesuai batasan produk:

```text
Kalau Bapak/Ibu ingin lihat dulu sebelum keputusan besar, kita bisa coba terbatas untuk satu admin di satu perangkat selama 2 minggu.
Fokusnya ke satu alur dulu, misalnya sesi → tagihan → honor. Setelah itu kita evaluasi pakai kriteria yang Bapak/Ibu tentukan.
```

**Jalur C — Belum cocok sekarang**

```text
Setahu saya, untuk kebutuhan multi-admin real-time lespri belum mendukung itu. Kalau itu syarat wajib, saya tidak mau memaksa.
Kalau boleh, saya catat kebutuhan Bapak/Ibu; kalau ada perkembangan atau mau ngobrol soal alur satu admin, boleh saya hubungi lagi?
```

**Pertanyaan kunci T2:**

- Berapa admin/koordinator yang terlibat dan bagaimana data dibagi sekarang?
- Apakah harus bisa dipakai beberapa orang sekaligus di perangkat berbeda?
- Bagaimana alur tagihan murid dan honor tutor saat ini? Di mana paling sering bocor?
- Apakah ada laporan/ekspor yang wajib ada untuk owner?
- Siapa yang memutuskan dan siapa saja yang perlu ikut melihat demo?
- Kalau harus mulai dari satu admin dulu, apakah masih ada nilai yang terasa?

**Hindari:** mengklaim multi-user, cloud, portal orang tua, atau laporan akuntansi lengkap.

---

### T3 — Admin/koordinator bimbel

**Siapa:** orang yang menginput jadwal, presensi, tagihan, atau honor setiap hari. Biasanya bukan pemilik dan bukan pemegang keputusan pembelian. Dia bisa menjadi **champion** yang merekomendasikan ke owner.

**Jalur A — Bantu kerja harian dia**

1. Empati: "Aku mau paham dulu alur kerja Kakak, bukan langsung jual aplikasi."
2. Tanya bagian paling melelahkan: "Kalau sesi selesai, Kakak harus ngumpulin laporan tutor dari mana saja?"
3. Tunjukkan bagian yang mengurangi kerja dia: Dashboard, presensi dari laporan tutor, tagihan, honor.
4. Jangan minta dia membeli; tawarkan ringkasan untuk dibawa ke owner.

```text
Kalau memang membantu, boleh aku bantu buatkan ringkasan 5 poin yang bisa Kakak tunjukkan ke owner?
Atau kalau mau, kita atur 10 menit bareng owner supaya pertanyaannya bisa langsung dijawab.
```

**Jalur B — Champion route**

Siapkan satu halaman: masalah yang dia alami, waktu yang terbuang, fitur yang relevan, dan langkah uji coba. Minta izin menghubungi owner dengan menyebut namanya.

**Jalur C — Belum bisa bicara ke owner**

Kirim ringkasan singkat yang enak diteruskan lewat WA, tanpa data sensitif. Tanya kapan waktu yang pas untuk menanyakan lagi.

**Pertanyaan kunci T3:**

- Bagian mana dari pekerjaan harian Kakak yang paling makan waktu?
- Data laporan tutor biasanya masuk lewat apa? Sering telat atau salah catat?
- Kalau ada alat yang bisa mengurangi kerja manual, apa syarat agar Kakak merasa terbantu?
- Siapa yang biasanya memutuskan untuk mencoba aplikasi baru? Bagaimana cara terbaik mendekatinya?
- Apakah ada prosedur atau aturan internal yang harus diikuti sebelum mencoba alat baru?

**Hindari:** memaksa admin melawan prosedur, meminta data asli tanpa izin, atau membuat dia merasa posisinya terancam.

---

### T4 — Tutor freelance yang mulai punya banyak murid/tim

**Siapa:** tutor yang sudah punya banyak murid dan mulai dibantu tutor lain, tetapi belum menganggap dirinya "bimbel". Kebutuhannya mulai bergeser dari sekadar mengajar ke mengatur jadwal dan pembagian honor.

**Jalur A — Reframe halus**

Jangan menggurui. Mulai dari kebutuhan nyata:

```text
Aku bukan mau bilang Kakak harus langsung jadi bimbel besar. lespri lebih ke alat bantu kalau Kakak mulai punya beberapa murid dan tutor yang bantu ngajar, supaya jadwal dan pembagian honor tidak tercampur di catatan pribadi.
```

Lalu tanya: berapa murid aktif, ada tutor bantu?, bagaimana hasil les dibagi/ dibayarkan, pernah salah hitung atau dobel?

**Jalur B — Demo arus uang**

Tunjukkan alur singkat: buat jadwal dengan tarif murid dan honor tutor → isi Presensi → lihat tagihan murid dan honor tutor → cek margin per pertemuan. Tekankan bahwa snapshot mencegah perubahan tarif mengacaukan tagihan lama.

**Jalur C — Referral**

Kalau belum punya tim dan belum butuh, jangan dipaksa. Tanya apakah ada rekan pengelola les yang mungkin lebih cocok.

**Pertanyaan kunci T4:**

- Sekarang berapa murid aktif dan berapa tutor yang ikut mengajar?
- Bagaimana cara menghitung honor tutor yang membantu? Pernah bingung atau salah hitung?
- Siapa yang pegang tagihan orang tua dan pengeluaran honor?
- Apakah ke depan berencana merekrut tutor lain?
- Apa yang paling dikhawatirkan kalau mengatur lebih banyak murid/tutor sekaligus?

**Hindari:** memberi label "pemilik bimbel" yang membuatnya tidak nyaman, atau mendorong ekspansi yang belum dia inginkan.

---

### T5 — Bimbel spesialis ujian/CPNS/PPPK

**Siapa:** bimbel dengan lonjakan musim ujian, banyak jadwal dan tutor, serta kebutuhan memantau piutang dan honor dalam volume tinggi.

**Kualifikasi model tagih dulu:**

- Kalau murid membayar **per sesi/pertemuan** dan tagihan dibuat dari sesi terlaksana → cocok dengan alur inti lespri.
- Kalau modelnya **paket prabayar/kuota sesi** → jangan klaim didukung. lespri belum punya fitur paket/kuota (GAP-14 di luar cakupan MVP). Kalau itu wajib, akui belum cocok.

**Jalur A — Musim ramai**

1. Tanya kapan musim ramai dan berapa sesi/minggu saat puncak.
2. Gali risiko: bentrok tutor, lupa mencatat sesi, tagihan telat, honor dobel.
3. Tunjukkan Dashboard, validasi jadwal/ketersediaan tutor, presensi, dan tagihan.
4. Tawarkan pilot di periode yang lebih tenang atau satu kelompok kecil.

**Jalur B — Margin dan sengketa honor**

Fokus ke snapshot tarif/honor, riwayat honor per tutor, pencegahan bayar ganda, dan margin per pertemuan. Ini cocok untuk pemilik yang ingin tahu untung tiap sesi.

**Jalur C — Bukan sekarang**

```text
Kalau modelnya paket dan itu tidak bisa diubah, lespri belum pas untuk kebutuhan itu. Tapi kalau ada bagian yang ditagih per sesi, aku bisa tunjukkan alur yang relevan. Boleh saya catat kebutuhannya dan ngobrol lagi kalau situasinya berubah?
```

**Pertanyaan kunci T5:**

- Model pembayaran muridnya per sesi, paket, atau keduanya?
- Berapa tutor dan sesi per minggu saat musim ramai?
- Siapa yang mengatur jadwal dan pengganti tutor?
- Bagaimana cara memastikan tidak ada sesi yang lupa ditagih?
- Apakah butuh fitur yang belum ada seperti paket kuota atau les kelompok?

**Hindari:** menjual paket/kuota sesi, les klasikal, atau laporan bulanan yang belum tersedia.

---

## 6. Cabang Balasan yang Sering Muncul

Prinsipnya: **akui → klarifikasi → jawab jujur → arahkan ke langkah kecil**. Jangan defensif dan jangan memaksa.

| Situasi | Cara merespons |
|---|---|
| "Ini siapa ya?" | Perkenalkan diri singkat, sebut referensi, minta izin, lalu satu pertanyaan. |
| "Aplikasinya apa?" | Jelaskan 2 kalimat inti + tanya pain utama dulu, jangan langsung kirim daftar fitur. |
| "Sudah cukup pakai Excel/buku" | "Boleh, banyak yang mulai dari situ. Bagian mana yang paling sering bikin repot atau makan waktu?" |
| "Berapa harganya?" | Kalau ada daftar harga resmi, jawab jujur dan singkat. Kalau belum, jangan mengarang: "Tergantung kebutuhan; sebelum saya kirim opsi yang pas, boleh saya paham dulu [jumlah murid/tutor dan kebutuhan]." |
| "Tutor/orang tua bisa pakai juga?" | "Belum, aplikasi ini hanya untuk pengelola. Tutor dan orang tua tidak punya akun; komunikasi tetap lewat WhatsApp/manual." |
| "Pindah data dari Excel ribet?" | "Aplikasinya punya backup ZIP berisi CSV per entitas, dan migrasi data dari spreadsheet bisa dibantu disiapkan terpisah. Boleh saya lihat struktur catatan yang sekarang?" |
| "Bisa kirim WhatsApp otomatis?" | "Belum. Pengingat lokal dan tombol WA membuka draft pesan, lalu dikirim manual oleh pengelola." |
| "Bisa batal/pindah satu sesi? Murid izin/sakit?" | "Fitur khusus itu belum ada di versi sekarang. Yang bisa: sesi yang tidak jadi cukup tidak diisi presensi, jadi tidak ditagih dan tidak dihitung honor. Kalau fitur batal/izin wajib untuk operasional Bapak/Ibu, saya jujur belum bisa memenuhinya." |
| "Ada laporan bulanan/laba-rugi/PDF?" | "Belum ada laporan keuangan lengkap atau PDF. Dashboard fokus ke daftar kerja dan transaksi; backup ZIP berisi CSV per entitas bisa diolah lanjut di spreadsheet." |
| "Takut data hilang" | "Data tersimpan lokal di ponsel dan bisa dibackup lewat arsip ZIP berisi CSV per entitas. Justru karena tidak cloud, backup rutin tetap penting dan aplikasi mengingatkan bila backup sudah lama." |
| "Butuh multi-admin/cloud" | "Itu belum tersedia. Kalau syaratnya banyak admin real-time di banyak perangkat, lespri belum cocok sekarang." |
| "Mahal/tidak ada budget" | Jangan defensif. Tanya: "Kalau boleh tahu, yang jadi pertimbangan utama harga atau waktunya belum pas?" Jangan memberi diskon yang tidak resmi. |
| "Nanti dulu" | "Baik, tidak apa-apa. Boleh saya kabari lagi [hari] dengan satu ringkasan yang relevan?" |
| "Sibuk" | "Maaf mengganggu waktunya. Boleh saya WhatsApp lagi jam [jam] atau besok?" |
| "Sudah pakai aplikasi lain" | "Boleh tahu bagian mana yang sudah enak dan bagian mana yang belum puas? Kalau sudah cocok semua, tidak masalah." |
| "Kirim proposal/link dulu" | Kirim ringkasan singkat/tautan resmi setelah tahu pain-nya; jangan dump semua file. |

---

## 7. Pertanyaan yang Perlu Diajukan

Jangan menembakkan semua pertanyaan sekaligus. Mulai dari 3–4 pertanyaan kualifikasi, lalu pilih pertanyaan lanjutan sesuai jawaban.

### 7.1 Pertanyaan kualifikasi (sebelum pitch)

1. Bapak/Ibu perannya di bimbel/les ini: pemilik, pengelola, admin, atau koordinator?
2. Sekarang berapa murid aktif dan berapa tutor freelance?
3. Proses catat jadwal, presensi, tagihan, dan honor sekarang dilakukan di mana?
4. Yang memakai aplikasi ini nanti hanya satu admin di satu ponsel Android, atau butuh banyak admin/device?
5. Siapa yang memutuskan untuk mencoba/membeli, dan siapa lagi yang perlu ikut melihat?

### 7.2 Pertanyaan discovery — operasional harian

- Bagian mana yang paling makan waktu dari pekerjaan Bapak/Ibu sehari-hari?
- Sejak kapan proses itu jalan seperti sekarang?
- Dalam seminggu, kira-kira berapa jam habis untuk rekap atau mencocokkan catatan?
- Apa yang terjadi kalau sesi selesai tapi lupa dicatat?
- Kalau ada sesi yang tidak jadi, sekarang dicatat bagaimana?
- Bagaimana cara Bapak/Ibu tahu apa yang harus dikerjakan hari ini?

### 7.3 Pertanyaan discovery — uang, tagihan, dan honor

- Setelah sesi selesai, bagaimana alurnya sampai tagihan dikirim ke orang tua?
- Berapa lama biasanya dari sesi selesai sampai tagihan terkirim?
- Bagaimana cara tahu siapa yang sudah bayar, cicil, atau belum bayar?
- Bagaimana honor tutor dihitung dan dibayarkan? Pernah dobel atau beda hitungan?
- Kalau tarif atau honor berubah, bagaimana menjaga tagihan lama tidak ikut berubah?
- Bapak/Ibu bisa lihat margin per pertemuan sekarang? Caranya bagaimana?

### 7.4 Pertanyaan discovery — tutor dan jadwal

- Bagaimana jadwal tutor dibuat dan dicek bentroknya?
- Kalau tutor berhalangan, bagaimana cari pengganti?
- Bagaimana tutor diingatkan jadwal mengajar?
- Apakah tutor sering lupa lapor setelah mengajar?
- Bagaimana laporan dari tutor dikumpulkan?

### 7.5 Pertanyaan discovery — data, perangkat, dan kepercayaan

- Data operasional sekarang tersimpan di mana? Apakah pernah hilang atau rusak?
- Backup dilakukan berapa sering? Siapa yang ingat melakukannya?
- Ponsel yang dipakai untuk administrasi Android, kan? Biasanya dipakai satu orang atau bergantian?
- Seberapa sering bekerja saat tidak ada internet?
- Apa kekhawatiran terbesar sebelum mencoba aplikasi baru?

### 7.6 Pertanyaan discovery — keputusan dan waktu

- Kalau alat ini terbukti menyelesaikan [pain utama], apa pertimbangan utama untuk mulai?
- Ada syarat atau fitur yang wajib ada sebelum Bapak/Ibu mau mencoba?
- Kapan waktu terbaik untuk mulai atau mencoba? Ada momen tertentu (awal bulan, semester baru, musim ujian)?
- Boleh tahu apakah ada budget yang sudah disiapkan untuk alat operasional seperti ini? Kalau belum, tidak masalah.
- Kalau saya kirim ringkasan setelah ini, boleh saya follow-up kapan?

> **Catatan:** pertanyaan budget sebaiknya ditanyakan setelah pain dan nilai jelas, bukan di pesan pertama. Jangan menekan atau membuat calon klien merasa diinterogasi.

### 7.7 Pertanyaan saat demo

- Bagian ini mirip proses Bapak/Ibu sekarang, atau ada yang beda?
- Di bagian ini biasanya siapa yang menginput? Apakah satu orang cukup?
- Kalau bagian ini tidak ada, apakah penting untuk operasional Bapak/Ibu?
- Data apa yang paling ingin Bapak/Ibu lihat lebih dulu?
- Apakah alur tadi sudah mengurangi satu langkah manual yang tadi diceritakan?

### 7.8 Pertanyaan penutup

- Kalau setelah demo ini terasa cocok, langkah pertama yang paling masuk akal apa?
- Mau mulai dari 1–2 jadwal dulu, atau sekalian bantu siapkan data awal?
- Kapan waktu yang pas untuk mulai?
- Siapa lagi yang perlu ikut melihat demo lanjutan?
- Apa yang masih membuat Bapak/Ibu ragu? (tanyakan dan jawab jujur)

### 7.9 Pertanyaan untuk menyaring ketidakcocokan

Tanyakan lebih awal bila curiga calon klien butuh hal yang belum didukung:

- Apakah tutor atau orang tua perlu punya akun/login sendiri?
- Apakah aplikasi wajib dipakai beberapa admin di beberapa HP sekaligus secara real-time?
- Apakah WhatsApp wajib terkirim otomatis tanpa diklik?
- Apakah wajib ada paket prabayar/kuota sesi, diskon, atau tagihan di luar sesi?
- Apakah wajib ada invoice PDF atau laporan laba-rugi bulanan?
- Apakah wajib jalan di iPhone/iOS?
- Apakah wajib ada fitur batal/pindah sesi atau izin/sakit/alpa per tanggal sekarang juga?

Kalau jawabannya "ya, wajib" untuk salah satu poin di atas, akui belum cocok. Jangan memaksa atau mengarang jalan keluar yang tidak ada.

---

## 8. Demo 5–10 Menit yang Efektif

Jangan demo semua menu. Pilih 2–3 layar sesuai pain utama calon klien.

| Pain utama | Urutan demo | Yang ditekankan |
|---|---|---|
| Lupa mencatat sesi/tagihan | Dashboard → isi Presensi → Buat Tagihan → Tagihan Murid | Presensi jadi dasar tagihan; status bayar dan cicilan terlihat |
| Honor dobel/sengketa | Tutor/Jadwal → Presensi → Honor Tutor | Snapshot honor per sesi, bayar per sesi, tidak bisa bayar ganda |
| Jadwal bentrok/cari tutor | Jadwal → pilih tutor → Tutor → Jadwal cocok diassign | Validasi ketersediaan/bentrok dan kecocokan tutor |
| Tidak tahu prioritas | Dashboard → Perlu ditindaklanjuti → halaman kerja | Angka menaut ke filter kerja yang jelas |
| Takut data hilang | Export-Import Data → Export | Backup ZIP lengkap berisi CSV per entitas; pengingat backup |

**Tips demo:**

- Minta izin dulu: "Saya tunjukkan 5–10 menit pakai data contoh, ya."
- Fokus ke alur yang tadi disebut calon klien, bukan fitur favoritmu.
- Jelaskan manfaat dalam bahasa pengelola, bukan nama tabel/teknologi.
- Jangan menampilkan data klien lain. Gunakan data dummy.
- Akhiri dengan satu pertanyaan: "Bagian mana yang paling mirip dengan proses Bapak/Ibu?" atau "Kalau alur ini dipakai, bagian mana yang paling membantu?"
- Jangan buru-buru closing di awal demo; pastikan pain sudah terasa terjawab.

---

## 9. Follow-up dan Closing

**Aturan follow-up:**

- Maksimal 2–3 kali setelah kontak terakhir, dengan jeda wajar (mis. H+1, H+3–4, H+7).
- Setiap follow-up membawa sesuatu yang berguna: ringkasan pain, 1 screenshot relevan, atau pertanyaan baru—bukan hanya "gimana kak?".
- Kalau calon klien bilang "jangan dihubungi lagi", hentikan dan catat.

**Template follow-up setelah demo:**

```text
Terima kasih waktunya tadi, [Nama].
Tadi kita sempat bahas [pain utama], dan bagian [fitur] yang paling relevan untuk itu.
Kalau Bapak/Ibu mau, saya bisa bantu siapkan langkah awal untuk [1–2 jadwal/murid] atau kirim ringkasan singkatnya.
Lebih pas kalau kita lanjut kapan?
```

**Template follow-up ringan bila belum dibalas:**

```text
Halo [Nama], tidak bermaksud mengganggu. Saya hanya mau memastikan pesan sebelumnya tidak tenggelam.
Kalau topik [pain] masih jadi pertimbangan, saya bisa kirim ringkasan 3 poin kapan pun. Kalau belum pas, tidak apa-apa—saya tidak akan spam.
```

**Pilihan closing yang konkret:**

- "Mau saya bantu siapkan data awal untuk 1–2 jadwal supaya bisa dicoba minggu ini?"
- "Kalau Bapak/Ibu ingin lihat lebih tenang, boleh kita atur 10 menit lagi dengan [owner/admin]?"
- "Apa satu hal yang masih membuat ragu? Biar saya jawab langsung, kalau memang belum cocok kita tutup dengan baik."

**Jangan** menutup dengan pertanyaan kabur seperti "gimana kak, jadi?" tanpa langkah berikutnya.

---

## 10. Menangani Objection dengan Jujur

Format: **Akui → Klarifikasi → Jawab → Langkah kecil.**

| Objection | Contoh respons |
|---|---|
| "Pakai Excel sudah cukup." | "Boleh, Excel memang fleksibel. Bagian mana yang paling sering merepotkan—mencatat sesi, menghitung honor, atau mengecek yang belum bayar?" |
| "Takut ribet pindah data." | "Wajar. lespri punya backup ZIP berisi CSV per entitas, dan untuk pindah data bisa dibantu bertahap. Boleh lihat struktur data yang sekarang untuk menilai seberapa ribet?" |
| "Takut data hilang." | "Data tersimpan lokal dan bisa dibackup dalam arsip ZIP berisi CSV per entitas. Karena tidak cloud, backup rutin tetap penting; aplikasi juga mengingatkan bila backup sudah lama. Saya bisa tunjukkan alur export-nya." |
| "Nanti kalau butuh laporan bulanan?" | "Saat ini belum ada laporan bulanan/laba-rugi di aplikasi. Backup ZIP berisi CSV per entitas bisa diolah di spreadsheet. Kalau laporan bulanan wajib, saya jujur itu belum tersedia." |
| "Butuh multi-admin." | "Belum ada multi-user/cloud. Kalau beberapa admin harus kerja bersamaan di banyak perangkat, lespri belum cocok. Untuk satu admin di satu perangkat, kita bisa lihat apakah alurnya tetap membantu." |
| "Mahal." | "Boleh tahu yang jadi pertimbangan utama harga atau waktunya belum tepat? Kalau soal harga, saya tidak bisa mengarang diskon; saya bisa bantu lihat apakah manfaatnya sebanding untuk masalah [pain] yang tadi disebut." |
| "Nanti dulu." | "Baik. Boleh saya kabari lagi [hari] dengan satu ringkasan yang relevan? Kalau belum pas, saya tidak akan terus mengirim pesan." |

---

## 11. Etika, Batasan, dan Checklist Akhir

**Jangan pernah:**

- Mengarang fitur, harga, status pengembangan, atau janji rilis.
- Mengklaim lespri mendukung multi-user, cloud, auto-send WhatsApp, PDF invoice, laporan bulanan, paket kuota, les klasikal, batal/pindah sesi, izin/sakit/alpa, atau cuti murid—semua itu belum ada di versi saat ini.
- Mengirim data atau screenshot milik klien lain.
- Menyebar pesan massal tanpa personalisasi dan tanpa izin.
- Menekan calon klien dengan diskon palsu, urgensi palsu, atau rasa takut yang dibesar-besarkan.
- Menjanjikan hasil finansial tertentu ("pasti hemat X juta") tanpa dasar.

**Kalau ditanya fitur yang belum ada, gunakan pola ini:**

```text
Untuk [fitur] itu belum tersedia di versi sekarang. Yang sudah bisa membantu untuk kebutuhan itu adalah [fitur/aturan yang benar-benar ada].
Kalau [fitur] wajib untuk operasional Bapak/Ibu, lebih baik saya bilang terus terang sekarang supaya Bapak/Ibu tidak salah pilih.
```

**Checklist sebelum pitch:**

- [ ] Sudah tahu peran calon klien (owner/admin/koordinator/tutor).
- [ ] Sudah tahu kira-kira jumlah murid dan tutor.
- [ ] Sudah tahu pain utama dari mulut calon klien, bukan asumsi.
- [ ] Hanya menjanjikan fitur yang ada di README/FAQ.
- [ ] Greeting singkat, personal, satu pertanyaan, tanpa link/harga di awal.
- [ ] Sudah menyiapkan maksimal 2–3 fitur yang relevan untuk pain itu.
- [ ] Sudah menyiapkan langkah kecil berikutnya (demo 10 menit / ringkasan / pilot).
- [ ] Sudah mencatat follow-up dan batas waktunya.
- [ ] Tidak mengirim data sensitif atau data klien lain.

---

## 12. Cheat Sheet 1 Menit

```text
Target: pengelola les privat/bimbel rumahan (bukan tutor/orang tua/murid).
Nilai inti: satu aplikasi Android offline untuk jadwal, presensi, tagihan, honor, margin.
Pembuka: izin + konteks + satu pertanyaan tentang proses sekarang.
Discovery: 3 pertanyaan — proses sekarang di mana, pain paling sering apa, siapa yang memutuskan.
Jembatan: pilih maksimal 2 fitur yang menjawab pain, bukan daftar semua menu.
Bukti: Dashboard, Presensi → Tagihan, Honor Tutor, backup ZIP berisi CSV per entitas.
Batasan: satu admin, satu perangkat, tanpa login/cloud; tanpa auto-send WA; fitur batal/izin/cuti/klasikal/paket/laporan lengkap belum ada.
Penutup: minta 10 menit demo dengan data contoh, lalu satu pertanyaan tentang langkah berikutnya.
```
