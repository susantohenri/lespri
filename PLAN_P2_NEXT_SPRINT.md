# Rencana P2 — Sprint Berikutnya

**Status:** Rencana untuk sprint berikutnya — belum dieksekusi, belum masuk R0–R4
**Tanggal:** 28 Desember 2026
**Acuan:** [README.md](README.md), [FAQ.md](FAQ.md), [RISET_PASAR_MODEL_BISNIS.md](RISET_PASAR_MODEL_BISNIS.md)

Dokumen ini memuat prioritas **P2** yang dipisahkan dari riset/strategi utama agar
eksekusi fondasi (R0–R4) tetap fokus. **P3 sudah dihapus dari cakupan** dan tidak
dicantumkan di sini (QR check-in, pembayaran online, multi-cabang, ruang/daftar tunggu,
pajak/payroll, laporan laba-rugi kompleks).

**Gerbang utama:** seluruh item P2 dikerjakan **setelah fondasi `Sesi` +
`KehadiranMurid` + `KehadiranTutor` (R1), tagihan bulanan flat/hak ganti (R2), paket
kuota (R4), dan klasikal (R3) stabil** — kecuali disetujui lain oleh pemilik. Jangan
mengulang kesalahan membangun ledger/portal di atas `Presensi` lama.

---

## 1. Cakupan P2

| No | Item | Nilai | Dependensi utama | Perkiraan ukuran |
|---|---|---|---|---|
| P2-1 | **Perluasan pengingat WhatsApp** (lebih banyak event, bahasa lebih sopan) | Cepat terasa, dekat dengan kebiasaan pasar | Sesi/pengecualian/cuti/hak ganti (R1–R2); paket (R4) untuk event kuota | Kecil–sedang |
| P2-2 | **Rekap & laporan sederhana** (rekap kehadiran bulanan, ringkasan pemasukan/honor, draft tagihan periode berikutnya) | Mengurangi kerja manual sebelum menagih | Sesi, tagihan item, honor ledger | Sedang |
| P2-3 | **Komponen tagihan komersial** (biaya pendaftaran, transport, diskon, prorata masuk tengah periode) | Melengkapi model hybrid | Item tagihan generik (R2) | Sedang |
| P2-4 | **Portal & login lokal multi-peran** (pengelola/tutor/siswa; read-only untuk non-admin) | Memberi akses mandiri tanpa server | R1–R3 (data sesi/kehadiran/tagihan/honor stabil) | Besar (8–12 hari kerja untuk Opsi A) |

Urutan di atas adalah rekomendasi; pemilik dapat memilih urutan lain di awal sprint
(lihat bagian 6).

---

## 2. P2-1 — Perluasan Pengingat WhatsApp

Rincian ide event dan contoh kalimat ada di
[RISET_PASAR_MODEL_BISNIS.md](RISET_PASAR_MODEL_BISNIS.md) bagian **5.3 G**. Prinsip:

- Tetap **offline-first/manual**: pesan dibuka lewat tautan `wa.me` atau disalin; tidak
  ada pengiriman otomatis tanpa keputusan baru.
- Template tetap dapat diedit di menu **Pesan WhatsApp**; placeholder baru ditambahkan
  bila event baru membutuhkan data (mis. `{nama_mapel}`, `{sisa_paket}`).
- Bahasa lebih sopan: sebut nama penerima dengan hormat, tanggal/jam lengkap, kalimat
  utuh, akhiri `Terima kasih.`; tidak menumpuk beberapa tujuan dalam satu pesan.
- Event baru harus menghormati pemetaan `Sesi`: Libur/Batal tidak dikirimi pengingat,
  Pindah/pengganti memakai jadwal pengganti, cuti tidak menghasilkan pengingat sesi,
  dan status Alpa dijelaskan tidak dapat diganti.
- Event yang disarankan dikerjakan lebih dulu (quick win):
  1. Perhalus 5 template yang sudah ada.
  2. Pengingat jadwal H-1 ke murid/wali.
  3. Konfirmasi izin & info hak ganti / info Alpa tidak dapat diganti.
  4. Konfirmasi jadwal pengganti ke tutor & murid/wali.
  5. Pengingat tagihan belum lunas.
- Event lanjutan: sisa paket ≤ 2 (setelah R4), rekap kehadiran bulanan, pengingat cuti
  kembali, info honor siap dibayar.

**Perlu diputuskan sebelum eksekusi:** event mana yang masuk sprint ini; gaya sapaan
final (mis. `Halo Kak` untuk tutor, `Yth. Bapak/Ibu wali` untuk orang tua); apakah
pengingat H-1 dikirim ke murid, wali, atau keduanya; apakah pengingat tagihan perlu
jadwal otomatis (WorkManager) atau tetap tombol manual.

---

## 3. P2-2 — Rekap, Laporan Sederhana, & Otomasi Tagihan

- **Draft tagihan periode berikutnya:** satu tombol “Buat tagihan bulan depan” untuk
  murid dengan mode `BULANAN_FLAT` (status draft, bisa diperiksa sebelum terbit). Tanpa
  auto-debit dan tanpa pengiriman otomatis.
- **Rekap kehadiran bulanan per murid:** hadir/izin/sakit/alpa, sesi pengganti, dan
  sisa hak ganti — siap ditunjukkan ke wali sebelum tagihan periode berikutnya.
- **Laporan sederhana:** ringkasan pemasukan tagihan (terbayar/belum), honor terutang/
  terbayar, margin sederhana per murid/tutor/mapel bila datanya tersedia dari ledger
  baru. Bukan laporan akuntansi/pajak/revenue recognition paket.
- **Pengingat sisa paket** (bila belum dikerjakan di R4): tampilkan paket aktif dengan
  sisa ≤ 2 sesi di Dashboard/daftar paket dan siapkan template WA.

**Perlu diputuskan:** format rekap (layar saja, bisa dibagikan/salin teks, atau ekspor
CSV tambahan); apakah laporan margin masuk sprint ini atau cukup rekap kehadiran/tagihan.

---

## 4. P2-3 — Komponen Tagihan Komersial

- **Item tagihan generik** sudah disiapkan di R2; P2 menambahkan jenis pemakaian:
  biaya pendaftaran, transport, diskon (nominal/persen), dan prorata masuk tengah
  periode.
- Diskon dan prorata tetap **nominal manual atau preset sederhana**, bukan rule builder.
- Masuk tengah periode: pilihan `MULAI_PERIODE_PENUH` (default) atau `PRORATA` sesuai
  sisa pertemuan terjadwal.

**Perlu diputuskan:** apakah diskon perlu dukungan persen otomatis atau cukup nominal
manual; apakah transport dicatat per sesi atau manual per tagihan; apakah prorata
otomatis berdasarkan sisa sesi atau diinput manual.

---

## 5. P2-4 — Portal & Login Lokal Multi-Peran

Ini ringkasan rancangan yang sebelumnya berada di dokumen login terpisah (dokumen lama
sudah dihapus; ringkasan konsep juga ada di
[RISET_PASAR_MODEL_BISNIS.md](RISET_PASAR_MODEL_BISNIS.md) bagian 5.3 F).

### 5.1 Dua opsi model akses

| Opsi | Ide | Status |
|---|---|---|
| **Opsi A — login lokal di perangkat pengelola** | Satu perangkat yang sama; pengelola membuat akun untuk tutor/siswa; non-admin hanya bisa melihat data miliknya (read-only) | **Rekomendasi V1** — tetap offline-first, tanpa server |
| **Opsi B — multi-perangkat online** | Tutor/siswa login dari HP masing-masing; butuh backend, database server, API, sinkronisasi, keamanan data anak, persetujuan wali/UU PDP, biaya operasional | **Gerbang terpisah** — belum diestimasi; mengubah prinsip tanpa server/satu perangkat |

### 5.2 Ringkasan keputusan desain Opsi A

- **Peran:** `PENGELOLA`, `TUTOR`, `SISWA`. V1 non-admin **read-only**; tidak ada
  registrasi mandiri. Satu record tutor/murid maksimal punya satu akun aktif.
- **Kredensial:** username unik (case-insensitive) + PIN 6–8 digit yang dibuat
  pengelola (bisa dipaksa ganti saat login pertama). Hash **PBKDF2-HMAC-SHA256** + salt
  acak per akun; tidak ada plaintext; PIN tidak muncul di log/CSV/snapshot.
- **Keamanan akun:** lockout sementara setelah 5 percobaan gagal; kode pemulihan admin
  sekali tampil saat setup (hanya untuk reset PIN admin); sesi di DataStore dengan
  auto-lock idle (usulan 15 menit) dan logout manual; sesi divalidasi ulang saat app
  dibuka/resume. Login lokal bukan batas kriptografis terhadap pemilik/HP root.
- **Bootstrap:** saat pertama kali buka setelah update/pasang baru, pengelola wajib
  membuat akun admin (username, PIN, kode pemulihan) sebelum masuk.
- **Lapisan data:** entitas/tabel `akun` terpisah (tidak menambah kolom ke `murid`/
  `tutor`); DAO + `AuthRepository` + `PasswordHasher` + `Role`/`Permissions` di domain;
  query ter-scope untuk portal; **bukan** memakai ulang flow penuh lalu filter di UI.
- **Izin V1 (ringkas):** pengelola akses penuh; tutor hanya jadwal, siswa yang diajar
  (nama, jenjang/kelas, mapel, catatan pertemuan), presensi miliknya, honor miliknya,
  dan profil; siswa hanya jadwal, presensi, tagihan/pembayaran miliknya; portal tidak
  boleh menulis data, membuka Asisten Lespri, atau mengakses backup/reset/pengaturan.
- **Enforce:** matriks izin di domain + route guard + ViewModel ter-scope; menyembunyikan
  menu saja tidak cukup. Rute admin via deep link ditolak untuk non-admin.
- **Backup & reset:** `akun` **tidak diekspor** ke ZIP backup; impor backup lama tetap
  valid; akun dengan referensi tutor/murid yang hilang/nonaktif dinonaktifkan atau
  ditolak saat login; Reset Data menghapus akun + sesi dan kembali ke setup admin.
- **Privasi data:** tutor tidak melihat alamat, telepon, nama wali, atau tagihan siswa;
  siswa melihat data miliknya sendiri; Asisten Lespri tetap khusus pengelola.

### 5.3 Pertanyaan yang wajib dijawab sebelum eksekusi portal

1. Perangkat login: **Opsi A lokal** atau **Opsi B online**? (Rekomendasi: A untuk V1.)
2. Izin tulis: V1 cukup **read-only** untuk tutor/siswa, atau tutor harus bisa mengisi
   presensi/mengubah ketersediaan/mengonfirmasi honor sejak awal?
3. Akun siswa vs wali: satu akun `SISWA` dipakai bersama wali, atau perlu peran/akun
   `WALI` terpisah?
4. Kredensial: username + PIN 6–8 digit cukup, atau mau password alfanumerik? Perlu
   login biometrik untuk membuka kunci?
5. Durasi auto-lock idle: 15 menit cukup, atau perlu 5 menit/langsung terkunci?
6. Apakah `Tagihan.catatan` dan `Presensi.catatan` boleh ditampilkan ke siswa/wali, atau
   ada yang dianggap catatan internal pengelola?
7. Asisten Lespri tetap admin-only (rekomendasi) — konfirmasi.
8. Jika memilih Opsi B: preferensi backend, perkiraan biaya, dan siapa yang mengelola
   server?

---

## 6. Urutan Eksekusi yang Disarankan untuk Sprint Berikutnya

1. **P2-0 — Putuskan:** jawab pertanyaan di bagian 2, 3, 4, dan 5.3; pilih urutan item
   P2; konfirmasi tidak ada item P3 yang ingin diselipkan.
2. **P2-1 — Pengingat WhatsApp:** perhalus template lama + tambah event prioritas
   (cepat, risiko rendah, bisa langsung terasa).
3. **P2-2 — Rekap/draft tagihan:** manfaatkan ledger Sesi/tagihan/honor yang sudah ada.
4. **P2-3 — Komponen tagihan:** tambahkan pendaftaran/transport/diskon/prorata.
5. **P2-4 — Portal Opsi A:** kerjakan terakhir atau paralel setelah desain disetujui;
   soal keamanan/izin harus selesai sebelum rilis.
6. **QA & dokumentasi:** test unit domain (izin, auth, laporan), migrasi/backup, uji
   manual, perbarui README/FAQ/CHANGELOG/PAIN_POINTS/screenshot sesuai aturan repo.

Setiap item P2 yang dieksekusi wajib memiliki execution plan terpisah saat sudah dipilih
— dokumen ini hanya menetapkan lingkup dan keputusan yang harus dijawab lebih dulu.

---

## 7. Definition of Done Umum (untuk item yang dipilih)

- [ ] Pertanyaan produk terkait di bagian 2–5.3 sudah dijawab pemilik.
- [ ] Kode + test unit/layar relevan lulus (`./gradlew testDebugUnitTest assembleDebug`).
- [ ] Tidak mengubah perilaku inti R1–R4 tanpa test regresi.
- [ ] Backup CSV/import/reset konsisten dengan data baru (untuk portal: akun tidak
      diekspor; untuk laporan: tidak mengubah invarian uang).
- [ ] `README.md`, `FAQ.md` + `app/src/main/assets/faq.md`, `KASUS_NYATA.md`,
      `PAIN_POINTS.md`/screenshot bila relevan, dan `CHANGELOG.md` diperbarui pada
      commit yang sama.
- [ ] Item P3 tidak ikut dikerjakan.
