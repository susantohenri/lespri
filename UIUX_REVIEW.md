# Review dan Rencana Eksekusi Perbaikan UX lespri (Gabungan)

**Tanggal:** 23–24 Desember 2026
**Sumber:** review UX per layar (bagian Lampiran A, digabung dari `UX_REVIEW.md`).
**Tujuan:** mengubah temuan review menjadi tugas yang bisa dikerjakan satu per satu, dengan urutan, file target, kriteria selesai, dan dokumen yang wajib ikut diubah.

## 0. Ringkasan Status Pengerjaan (24 Desember 2026)

- **Dikerjakan (`[x]`):** G0-1 sampai G0-8; G1-1, G1-2; G2-1 sampai G2-4; G3-1 sampai G3-4; G4-1, G4-4, G4-5; G5-1, G5-2, G5-4, G5-6.
- **Belum dikerjakan (`[ ]`):** G1-4, G1-5, G5-3, G5-5, G5-7.
- **Ditunda menunggu keputusan produk (`[?]`):** G1-3, G2-5, G4-2, G4-3, G5-8.
- Verifikasi gelombang yang dikerjakan: `compileDebugKotlin` lulus (JDK 21). Uji manual di perangkat belum dilakukan.

---

## 1. Aturan Kerja

1. Kerjakan per gelombang, berurutan. Gelombang 0–2 memberi dampak terbesar dengan risiko terkecil.
2. Satu tugas = satu perubahan kecil yang bisa diuji sendiri. Jangan campur tugas lintas gelombang dalam satu commit.
3. Setiap perubahan perilaku wajib memperbarui dokumen sesuai urutan: **README → FAQ.md + `app/src/main/assets/faq.md` (versi & tanggal dinaikkan, kedua file identik) → TEST_CASES.md → CHANGELOG.md**.
4. Perubahan yang menghapus/mengubah aturan bisnis (terutama G-2 status sesi Batal) wajib disetujui pemilik produk dulu dan menyesuaikan bagian 6.7–6.8 README.
5. Setelah tiap tugas: jalankan `./gradlew.bat compileDebugKotlin`. Jika JDK belum ada (`JAVA_HOME` tidak disetel), catat di CHANGELOG bahwa kompilasi belum dijalankan.
6. Uji manual di perangkat untuk perubahan UI (minimal 1 layar sempit 360dp). Jangan menulis "sudah tampil benar" tanpa melihat layar.
7. Jangan commit/push kecuali diminta.

### Legenda status

- `[ ]` belum dikerjakan
- `[~]` sedang dikerjakan
- `[x]` selesai + dokumen diperbarui
- `[!]` diblokir (tulis alasannya)
- `[?]` butuh keputusan pemilik produk

---

## 2. Urutan Gelombang

| Gelombang | Isi | Jumlah tugas | Risiko | Dampak |
|---|---|---|---|---|
| 0 | Perbaikan cepat + bug kecil | 8 | Sangat kecil | Sedang |
| 1 | Alur harian Dashboard, Presensi, Jadwal | 5 | Kecil | Tinggi |
| 2 | Keuangan: tagihan & honor lebih cepat | 4 | Kecil–sedang | Sangat tinggi |
| 3 | Pencarian & pemilih data | 4 | Sedang | Tinggi |
| 4 | Data murid/tutor & laporan | 5 | Sedang–besar | Sedang–tinggi |
| 5 | Polesan + keputusan produk | 8 | Kecil | Rendah–sedang |

Total: 34 tugas.

---

## 3. Gelombang 0 — Perbaikan Cepat dan Bug Kecil

Tujuan: buang kesalahan yang membingungkan pengguna. Tidak menambah fitur.

### [x] G0-1. Subtitle ketersediaan tutor menampilkan ID internal (T-05)
- **File:** `app/src/main/java/com/lespri/app/ui/screens/TutorScreens.kt`
- **Perubahan:** hapus `subtitle = k.tutorId` pada baris ketersediaan, atau ganti dengan keterangan lain yang berarti (mis. durasi slot). Jangan tampilkan kode internal di UI.
- **Selesai bila:** baris ketersediaan hanya menampilkan hari dan jam.
- **Dokumen:** tidak perlu FAQ (bug tampilan).

### [x] G0-2. Teks "Template tidak boleh kosong" selalu tampil (W-01)
- **File:** `TutorScreens.kt` (layar Template WhatsApp, atau di `MasterScreens.kt` sesuai lokasi kode) — pastikan diberi `error`/`supportingText` hanya bila `text.isBlank()`.
- **Perubahan:** tampilkan pesan error hanya saat template kosong atau saat gagal simpan.
- **Selesai bila:** kartu dengan template terisi tidak menampilkan pesan merah.
- **Dokumen:** tidak perlu.

### [x] G0-3. Tombol "Ubah" dan "Ganti Tutor" duplikat (J-09)
- **File:** `ui/screens/JadwalScreens.kt` (detail jadwal).
- **Perubahan:** pilih satu: hapus "Ganti Tutor", atau buat "Ganti Tutor" membuka dialog pilih tutor di layar detail. Rekomendasi: hapus dulu agar tidak ada dua tombol ke layar sama; dialog ganti tutor boleh masuk G1-5.
- **Selesai bila:** satu aksi menuju form ubah jadwal; label tombol sesuai aksinya.
- **Dokumen:** FAQ bila tombol disebut di sana; TEST_CASES.

### [x] G0-4. Judul "Jadwal Mendatang" memuat jadwal nonaktif/lewat (T-07)
- **File:** `TutorScreens.kt` (detail tutor).
- **Perubahan:** saring `status == "Aktif"` untuk judul "Jadwal Mendatang", atau ganti judul jadi "Semua Jadwal" bila semua memang ditampilkan. Rekomendasi: saring Aktif, jadwal nonaktif tetap ada di riwayat murid sesuai aturan.
- **Selesai bila:** jadwal nonaktif tidak muncul di "Jadwal Mendatang".
- **Dokumen:** README 6.3 dan FAQ bila perlu; TEST_CASES.

### [x] G0-5. Konfirmasi hapus kompetensi dan ketersediaan tutor (T-06)
- **File:** `TutorScreens.kt`.
- **Perubahan:** bungkus kedua aksi hapus dengan `ConfirmDialog` yang sudah ada.
- **Selesai bila:** menekan hapus membuka dialog; batal tidak mengubah data.
- **Dokumen:** tidak perlu.

### [x] G0-6. Konfirmasi "Kembalikan default" template WA (W-03)
- **File:** layar Template WhatsApp.
- **Perubahan:** pakai `ConfirmDialog` sebelum menimpa suntingan.
- **Selesai bila:** batal mempertahankan isi editor.
- **Dokumen:** tidak perlu.

### [x] G0-7. Tombol "Nonaktifkan" di Dashboard tanpa konfirmasi (D-03)
- **File:** `ui/screens/DashboardScreen.kt`.
- **Perubahan:** tambah `ConfirmDialog` sebelum menonaktifkan jadwal. Pindahkan tombol menjauh dari tombol presensi.
- **Selesai bila:** salah tekan tidak langsung menonaktifkan jadwal.
- **Dokumen:** FAQ bila alur disebut; TEST_CASES (ketuk batal).

### [x] G0-8. "Coba lagi" pada jawaban Bantuan yang sudah berhasil (H-02) dan tombol "Lihat FAQ" saat pertanyaan kosong (H-03)
- **File:** layar Bantuan di `ui/screens/`.
- **Perubahan:** tampilkan "Coba lagi" hanya bila jawaban kosong/gagal; tombol "Lihat FAQ" membawa kata kunci atau membuka FAQ tanpa menebak maksud.
- **Selesai bila:** jawaban berhasil tidak menampilkan "Coba lagi".
- **Dokumen:** FAQ bila teks bantuan berubah.

---

## 4. Gelombang 1 — Alur Harian: Dashboard, Presensi, Jadwal

Tujuan: menghilangkan salah input dan pekerjaan berulang di rutinitas harian.

### [x] G1-1. Dashboard: tombol presensi nonaktif bila sudah diisi (D-01)
- **File:** `DashboardScreen.kt`.
- **Perubahan:** cek `presensi.any { it.jadwalId == j.id && it.tanggal == today }`. Bila sudah ada, tombol diganti "Sudah diisi" dan nonaktif, sama seperti tampilan Agenda di layar Jadwal.
- **Selesai bila:** tidak mungkin membuka form presensi kedua untuk kemunculan yang sama dari Dashboard.
- **Dokumen:** README 6.1; FAQ bila perlu; TEST_CASES (Dashboard, presensi ganda).

### [x] G1-2. Ringkasan dan badge sesi di Jadwal Hari Ini (D-02, D-04)
- **File:** `DashboardScreen.kt`.
- **Perubahan:** judul "Jadwal Hari Ini" + ringkasan "12 sesi · 3 belum presensi" (hitung dari data). Badge "Sedang berlangsung" untuk sesi yang jam mulai ≤ sekarang < jam selesai, dan "Terlewat" untuk sesi lewat tanpa presensi.
- **Selesai bila:** pengelola melihat jumlah sesi dan sesi aktif tanpa menggulir.
- **Dokumen:** README 6.1; TEST_CASES.

### [ ] G1-3. [?] Status sesi "Batal / Tidak hadir" (P-01)
- **Keputusan produk dulu:** apakah status disimpan sebagai record presensi berstatus, atau tabel baru per kemunculan? Apakah status batal bisa dibatalkan? Bagaimana pengaruhnya ke tagihan/honor dan peringatan > 3 hari?
- **Aturan yang diusulkan:**
  - Sesi batal/tidak hadir tidak ditagih dan tidak dihitung honor.
  - Sesi batal tidak dihitung peringatan "belum presensi > 3 hari".
  - Satu kemunculan hanya punya satu status: Terlaksana (Presensi), Batal, atau Tidak hadir.
  - Status Batal/Tidak hadir tidak bisa dihapus bila sudah ditagih/dibayar (tidak mungkin karena tidak ditagih).
- **Dampak teknis:** skema data (`Presensi` + kolom status atau tabel `StatusSesi`), `LespriRepository`, `CsvBackup` (format export/import + versi skema), semua query "belum presensi", layar Presensi, Agenda Jadwal, Dashboard, dan layar Rekap (G4-2).
- **Selesai bila:** pengelola bisa menandai satu kemunculan Batal/Tidak hadir dari Agenda/Detail Jadwal; peringatan Dashboard tidak menghitungnya; data tetap bisa di-export/import.
- **Dokumen:** README 6.7, 6.8, 8.x (aturan bisnis), 9 (model data); FAQ bagian presensi dan jadwal; TEST_CASES baru; CHANGELOG mencatat perubahan skema.

### [ ] G1-4. Duplikat jadwal (J-05)
- **File:** `JadwalScreens.kt` (detail jadwal + form jadwal).
- **Perubahan:** tombol "Duplikat" di detail jadwal membuka form tambah jadwal dengan murid, mapel, tutor, tarif, honor, dan lokasi sudah terisi; hari/jam tetap harus dipilih. Jangan menyalin catatan/alasan perubahan.
- **Selesai bila:** membuat jadwal serupa cukup mengubah hari/jam lalu simpan; konflik tetap terdeteksi seperti jadwal baru.
- **Dokumen:** README 6.7; FAQ; TEST_CASES (duplikat bentrok dan tidak bentrok).

### [ ] G1-5. Default tarif/honor dan dialog "Ganti Tutor" (J-06, J-09 lanjutan, T-03)
- **File:** `JadwalScreens.kt`, `TutorScreens.kt` (form tutor), skema/repo bila menyimpan default.
- **Keputusan:**
  - Opsi A (kecil): isi otomatis tarif terakhir murid dan honor terakhir tutor dari data jadwal/presensi yang ada; tanpa kolom baru.
  - Opsi B: tambah field "Honor default per sesi" di tutor, plus tarif default per murid.
  - Rekomendasi: mulai dari Opsi A agar tidak mengubah skema.
- **Perubahan:** form Jadwal mengisi tarif/honor otomatis bila kosong (masih bisa diubah). Ganti Tutor di detail jadwal membuka dialog pilih tutor.
- **Selesai bila:** membuat jadwal kedua untuk murid/tutor yang sama tidak perlu mengetik ulang nominal; Ganti Tutor tidak membuka form penuh.
- **Dokumen:** README 3/6.7 (prinsip "tarif ditetapkan saat membuat jadwal" tetap berlaku bila hanya prefill); FAQ; TEST_CASES.

---

## 5. Gelombang 2 — Keuangan Lebih Cepat

Tujuan: memangkas ratusan tap per bulan.

### [x] G2-1. "Pilih semua sesi" di Buat Tagihan (K-01 bagian a)
- **File:** `ui/screens/KeuanganScreens.kt`.
- **Perubahan:** tombol "Pilih semua" per kelompok murid; tombol berubah jadi "Kosongkan pilihan" bila semua terpilih. Batasi hanya sesi milik murid yang sedang aktif dipilih.
- **Selesai bila:** menagih 8–12 sesi satu murid cukup 2 tap (pilih semua + terbitkan).
- **Dokumen:** README 6.9; FAQ; TEST_CASES (pilih semua + terbitkan, subtotal).

### [x] G2-2. "Pilih semua sesi" di Honor Tutor (K-06)
- **File:** `KeuanganScreens.kt`.
- **Perubahan:** tombol "Pilih semua" per kelompok tutor, sama seperti G2-1.
- **Selesai bila:** membayar semua sesi satu tutor dalam rentang tanggal cukup 2 tap.
- **Dokumen:** README 6.11; FAQ; TEST_CASES.

### [x] G2-3. Alur lanjut ke murid berikutnya setelah terbit (K-01 bagian c)
- **File:** `KeuanganScreens.kt`.
- **Perubahan:** setelah tagihan terbit, tampilkan aksi "Lanjut ke murid berikutnya" (pilih murid berikutnya yang masih punya sesi belum ditagih) dan "Selesai".
- **Selesai bila:** 50 murid bisa ditagih berurutan tanpa kembali ke dropdown setiap kali.
- **Dokumen:** README 6.9; FAQ.

### [x] G2-4. Pengingat WA dari daftar Tagihan Murid (K-04, K-05)
- **File:** `KeuanganScreens.kt`.
- **Perubahan:** tombol WA per baris tagihan belum lunas (aktif hanya bila nomor valid); tampilkan total sisa piutang dari hasil filter di atas daftar.
- **Selesai bila:** pengelola bisa mengirim pengingat tanpa membuka detail; total sisa sesuai jumlah baris.
- **Dokumen:** README 6.10; FAQ; TEST_CASES.

### [ ] G2-5. [?] Mode "Buat tagihan semua murid sekaligus" (K-01 bagian b)
- **Keputusan produk dulu:** apakah satu tagihan per murid dibuat otomatis dari semua sesi belum ditagih dalam rentang tanggal? Bagaimana bila ada murid tanpa sesi, atau sesi tarif berbeda?
- **Catatan:** kerjakan hanya bila G2-1 dan G2-3 belum cukup cepat. Perlu ringkasan pratinjau (jumlah murid, jumlah tagihan, total nominal) dan konfirmasi sebelum terbit.
- **Dokumen:** README 6.9; FAQ; TEST_CASES (pratinjau, batal, sebagian murid).

---

## 6. Gelombang 3 — Pencarian dan Pemilih Data

Tujuan: mencari data dengan 50 murid dan 15 tutor tanpa menggulir daftar panjang.

### [x] G3-1. `DropdownField` bisa dicari (J-01, K-02)
- **File:** `ui/Common.kt`.
- **Perubahan:** tambah varian `SearchableDropdownField` (atau parameter `searchable = true`) dengan kotak cari di dalam dialog pilihan; daftar pendek tetap memakai dropdown biasa.
- **Selesai bila:** memilih murid dari 50 item bisa diketik namanya.
- **Dokumen:** tidak perlu FAQ; README bila perilaku pemilih dijelaskan.

### [x] G3-2. Pakai pemilih bisa dicari di semua daftar panjang
- **File:** `JadwalScreens.kt` (filter murid/tutor, form murid), `KeuanganScreens.kt` (Buat Tagihan, Honor Tutor, filter Tagihan Murid).
- **Selesai bila:** tidak ada lagi dropdown 50 item tanpa pencarian.
- **Dokumen:** FAQ bila alur filter disebut.

### [x] G3-3. Pencarian global (N-02)
- **File:** `MainActivity.kt` (ikon cari di TopBar Dashboard), layar baru hasil pencarian, `AppViewModel.kt`.
- **Perubahan:** cari murid (nama/telepon/wali bila ada), tutor (nama), nomor invoice, dan nama mapel. Hasil menaut ke layar detail masing-masing. Batasi hasil (mis. 10 per kategori) + "Lihat semua".
- **Selesai bila:** mengetik "Rina" atau nomor invoice menemukan data dari satu tempat.
- **Dokumen:** README bagian 10 (navigasi); FAQ; TEST_CASES.

### [x] G3-4. Pencarian murid mencakup wali dan mapel (M-03)
- **File:** `MuridScreens.kt` / query repo.
- **Ketergantungan:** G4-1 (field wali).
- **Selesai bila:** mencari nama wali atau mapel menemukan murid.
- **Dokumen:** README 6.2; FAQ.

---

## 7. Gelombang 4 — Data Murid/Tutor dan Laporan

### [x] G4-1. Field wali/orang tua + tombol WA/telepon di detail murid (M-04, M-09, M-06)
- **File:** `MuridScreens.kt`, entity `Murid`, `LespriRepository`, `CsvBackup.kt` (kolom baru di CSV murid + kompatibilitas backup lama), form murid.
- **Perubahan:** tambah "Nama wali" dan "Telepon wali" opsional; beri `supportingText` contoh format nomor ("Contoh: 0812…"); tombol Telepon dan WA di detail murid memakai nomor murid (dan wali bila diisi).
- **Keputusan:** apakah pengingat/tagihan WA memakai nomor murid atau nomor wali? Saran: tetap nomor utama murid, nomor wali hanya ditampilkan sebagai info kontak.
- **Selesai bila:** data wali tersimpan, ikut export/import, dan bisa dicari.
- **Dokumen:** README 6.2, 9, 13; FAQ; TEST_CASES; CHANGELOG (skema/CSV).

### [ ] G4-2. Rekap bulanan (celah lintas layar #1, prioritas #9)
- **Keputusan produk dulu:** apakah masuk menu Keuangan sebagai submenu keempat, atau tombol di Dashboard? Apakah rapi di MVP (README saat ini menyatakan Keuangan tidak memuat laporan)?
- **File:** `KeuanganScreens.kt` atau layar baru, `AppViewModel.kt`, `MainActivity.kt`.
- **Isi minimum:** pilih bulan; pemasukan (Σ pembayaran tagihan pada bulan itu), honor terbayar, margin kotor, daftar murid dengan sisa tagihan, daftar sesi berstatus Batal/Tidak hadir (bila G1-3 ada).
- **Selesai bila:** angka cocok dengan jumlah transaksi mentah bulan yang sama; tidak mengubah data.
- **Dokumen:** README 5 (peta modul), 6, 10; FAQ; TEST_CASES; butuh persetujuan karena mengubah batasan "Keuangan tanpa laporan".

### [ ] G4-3. Layar arsip dan pulihkan data terhapus (M-08, celah #6)
- **Keputusan:** di mana akses arsip (Pengaturan atau filter "Tampilkan yang diarsipkan" per daftar)? Apa aturan pulihkan bila relasi induk masih terhapus (mis. jadwal dari murid yang diarsipkan)?
- **File:** `MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`, repo.
- **Selesai bila:** murid/tutor/jadwal yang di-soft-delete bisa dilihat dan dipulihkan; aturan relasi dicek saat pulihkan.
- **Dokumen:** README 6.2/6.3/6.7; FAQ; TEST_CASES.

### [x] G4-4. Form tutor: kompetensi cepat dan catatan Kelas (T-04, S-01, M-05)
- **File:** `TutorScreens.kt`, `MuridScreens.kt`, `MasterScreens.kt`.
- **Perubahan:** setelah tambah tutor, tawarkan dialog pilih kompetensi; di layar Kelas dan form Murid beri catatan "Nama bebas, mis. 4A, Mahasiswa, IELTS, CPNS"; kosongkan Kelas default di form murid.
- **Selesai bila:** tutor baru bisa diberi kompetensi tanpa masuk detail; pengelola paham Kelas bisa diisi nonangka.
- **Dokumen:** README 6.2, 6.3, 6.6; FAQ.

### [x] G4-5. Perbaiki penamaan dan istilah teknis (M-07, K-08, B-01, B-02, F-01, S-02)
- **File:** `MuridScreens.kt`, `KeuanganScreens.kt`, layar Export-Import, `FAQ.md` + aset, layar Pengaturan.
- **Perubahan:**
  - "Atur Tutor" di detail murid → "Lihat Jadwal" (atau langsung buka form jadwal murid).
  - Export-Import: label "Gabungkan data (tambahkan/perbarui)" dan "Ganti semua data dengan isi backup"; "soft-deleted" → "data terarsip"; tombol "Export Backup (ZIP)".
  - FAQ aset: pisahkan/hapus daftar dokumen internal pengembang.
  - Pengaturan: tampilkan tombol "Buka Privacy Policy", bukan URL mentah.
  - Detail tagihan: opsional "Bagikan teks tagihan".
- **Selesai bila:** teks di UI memakai bahasa pengelola; FAQ aset tidak memuat daftar dokumen pengembang.
- **Dokumen:** FAQ (isi berubah → naikkan versi & tanggal, kedua file identik); README; TEST_CASES.

---

## 8. Gelombang 5 — Polesan dan Keputusan Produk

### [x] G5-1. Filter bisa dilipat (M-01, T-02, J-02)
- **File:** `MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`.
- **Perubahan:** tombol "Filter" dengan ringkasan jumlah filter aktif; chip filter aktif tetap terlihat. Saat dibuka dari Dashboard, filter awal tetap diterapkan.
- **Selesai bila:** daftar mendapat ruang lebih; filter dari Dashboard tidak hilang.
- **Dokumen:** README 6.1/6.2/6.7 (bila menyebut letak filter); FAQ.

### [x] G5-2. Format tanggal Indonesia di `DateField` + penanda 24 jam (celah #8, J-07)
- **File:** `ui/Common.kt`, `JadwalScreens.kt`, `KeuanganScreens.kt`.
- **Perubahan:** `DateField` menampilkan "23 Des 2026" (tetap simpan ISO di data); judul dialog jam "Jam mulai (format 24 jam)" atau supporting text "Format 24 jam, mis. 15:30".
- **Selesai bila:** tanggal di form dan filter konsisten dengan layar lain.
- **Dokumen:** README 6.7; FAQ 7.2; TEST_CASES.

### [ ] G5-3. Tampilan Mingguan ber-header hari (J-03)
- **File:** `JadwalScreens.kt`.
- **Perubahan:** header per hari ("Senin — 8 sesi") di tampilan Mingguan; susun tombol Tambah Jadwal dan label "Tampilan" (J-04).
- **Selesai bila:** hari kosong/sibuk terlihat langsung.
- **Dokumen:** README 6.7; FAQ.

### [x] G5-4. Filter Murid tampil ringkas dan info tunggakan di daftar murid (M-02)
- **Perubahan:** nominal sisa tagihan di subtitle baris murid bila ada (warna peringatan), memakai query tagihan belum lunas.
- **Selesai bila:** pengelola melihat murid menunggak dari daftar Murid.
- **Perlu cek performa:** 50 murid × query; siapkan query ringkas di repo.
- **Dokumen:** README 6.2; FAQ; TEST_CASES.

### [ ] G5-5. Detail tutor: legenda skor dan tombol WA ringkas (T-08, T-09, T-10)
- **File:** `TutorScreens.kt`.
- **Perubahan:** legenda "Skor 0–100; makin tinggi makin cocok"; tombol WA di riwayat honor jadi ikon atau menu baris; tombol Ubah pada dialog ketersediaan.
- **Selesai bila:** label panjang tidak terbungkus di kolom sempit.
- **Dokumen:** README 6.3; FAQ.

### [x] G5-6. Template WA: simpan semua dan penanda perubahan (W-02)
- **File:** layar Template WhatsApp.
- **Perubahan:** tombol "Simpan semua" atau konfirmasi keluar bila ada perubahan belum tersimpan.
- **Selesai bila:** suntingan tidak hilang tanpa peringatan.
- **Dokumen:** README bagian Pesan WhatsApp; FAQ.

### [ ] G5-7. Draf form saat buka menu overflow (N-01)
- **Keputusan:** simpan draf (butuh penyimpanan state) atau konfirmasi "Isian belum disimpan, tetap keluar?".
- **Rekomendasi:** konfirmasi keluar lebih kecil risikonya.
- **File:** `MainActivity.kt`, form Murid/Tutor/Jadwal.
- **Selesai bila:** isian tidak hilang tanpa pemberitahuan.
- **Dokumen:** FAQ.

### [ ] G5-8. [?] Keputusan produk: PIN aplikasi (S-03) dan pencarian FAQ dari Bantuan (H-01)
- **PIN:** menambah lapisan keamanan; perlu keputusan apakah wajib atau opsional dan bagaimana pemulihannya bila PIN lupa (backup tetap?). Jangan dikerjakan sebelum diputuskan.
- **H-01:** kirim kata kunci/bagian dari hasil Bantuan ke layar FAQ — kecil, bisa dikerjakan kapan saja.
- **Dokumen:** README (Prinsip/Batasan privasi); FAQ bila PIN ditambah.

---

## 9. Ketergantungan Utama

```text
G1-3 (status Batal) ──> G4-2 (rekap bulanan)
G4-1 (field wali)   ──> G3-4 (pencarian wali)
G3-1 (dropdown cari)──> G3-2 (pasang di layar)
G2-1, G2-3 (alur buat tagihan) ──> G2-5 (massal) — hanya bila perlu
G0-8 (Bantuan)      ──> G5-8 (H-01)
G4-2 (rekap) dan G0-7/G1-3 mengubah README bagian 5/6; urutkan update dokumen di commit yang sama.
```

---

## 10. Verifikasi per Gelombang

Untuk setiap gelombang yang selesai:

1. `./gradlew.bat compileDebugKotlin` (atau `testDebugUnitTest assembleDebug` bila JDK 17 + SDK 35 tersedia).
2. Uji manual di perangkat untuk tugas UI: satu layar normal, satu layar 360dp, satu dengan font scale besar bila menyangkut label panjang.
3. `diff -q FAQ.md app/src/main/assets/faq.md` harus `IDENTICAL` bila FAQ berubah.
4. Perbarui tabel status di bagian 11 file ini.
5. Tambah entri CHANGELOG dengan: apa yang berubah, file, dokumen terkait, dan hasil verifikasi yang benar-benar dijalankan.

**Kriteria selesai satu tugas:** kode jalan sesuai kriteria selesai, dokumen terkait diperbarui dan selaras (README → FAQ → TEST_CASES → CHANGELOG), build/uji dicatat apa adanya.

---

## 11. Papan Status

| Tugas | Status | Catatan |
|---|---|---|
| G0-1 Subtitle ketersediaan | [x] | Subtitle ID internal dihapus; baris hanya hari dan jam. |
| G0-2 Error template WA | [x] | Pesan hanya tampil saat template kosong. |
| G0-3 Duplikat Ganti Tutor | [x] | Tombol Ganti Tutor dihapus; Ubah membuka form Ubah Jadwal. |
| G0-4 Judul Jadwal Mendatang | [x] | Hanya jadwal Aktif yang tampil di detail tutor. |
| G0-5 Konfirmasi hapus kompetensi/ketersediaan | [x] | Kedua aksi hapus memakai ConfirmDialog. |
| G0-6 Konfirmasi reset template WA | [x] | Kembalikan default memakai ConfirmDialog. |
| G0-7 Konfirmasi Nonaktifkan Dashboard | [x] | ConfirmDialog ditambah; tombol dipindah ke baris bawah kartu terpisah dari presensi. |
| G0-8 Bantuan: Coba lagi & Lihat FAQ | [x] | Coba lagi hanya di kartu gagal; Lihat FAQ melakukan pencarian lokal dan nonaktif bila pertanyaan kosong. |
| G1-1 Presensi ganda Dashboard | [x] | Tombol **Sudah diisi** nonaktif bila presensi hari ini ada. |
| G1-2 Ringkasan & badge sesi Dashboard | [x] | Ringkasan jumlah sesi/belum presensi; badge **Sedang berlangsung** dan **Terlewat**. |
| G1-3 Status Batal/Tidak hadir | [?] | Butuh keputusan produk |
| G1-4 Duplikat jadwal | [ ] | |
| G1-5 Default tarif/honor & Ganti Tutor | [ ] | |
| G2-1 Pilih semua sesi tagihan | [x] | Tombol **Pilih semua** / **Kosongkan pilihan** per kelompok murid aktif. |
| G2-2 Pilih semua sesi honor | [x] | Tombol **Pilih semua** / **Kosongkan pilihan** per kelompok tutor aktif. |
| G2-3 Lanjut ke murid berikutnya | [x] | Dialog setelah terbit: **Lanjut ke murid berikutnya** dan **Selesai**. |
| G2-4 Pengingat WA & total piutang | [x] | Total sisa piutang di atas daftar; tombol **Kirim WA** per baris belum lunas. |
| G2-5 Tagihan massal | [?] | Butuh keputusan produk |
| G3-1 Dropdown bisa dicari | [x] | `SearchableDropdownField` dengan kotak Cari di dialog. |
| G3-2 Pasang pemilih cari | [x] | Dipasang di filter/form Jadwal dan filter/Buat Tagihan/Honor Tutor. |
| G3-3 Pencarian global | [x] | Ikon cari di TopBar Dashboard; layar Pencarian dengan batas 10 hasil + **Lihat semua**. |
| G3-4 Cari wali/mapel | [x] | Pencarian murid mencakup nama/telepon wali dan nama mapel jadwal. |
| G4-1 Field wali & tombol kontak | [x] | Field wali opsional, migrasi DB 3, CSV kolom wali, tombol Telepon/WA di detail. |
| G4-2 Rekap bulanan | [?] | Butuh keputusan produk |
| G4-3 Arsip & pulihkan | [?] | Butuh keputusan produk |
| G4-4 Kompetensi cepat & catatan Kelas | [x] | Dialog Tambah Kompetensi setelah tambah tutor; catatan nama bebas di Kelas dan form Murid. |
| G4-5 Penamaan & istilah teknis | [x] | Lihat Jadwal, label Export-Import ramah, FAQ tanpa dokumen internal, tombol Privacy, bagikan teks tagihan. |
| G5-1 Filter dilipat | [x] | Tombol **Filter (N)** di Murid, Tutor, Jadwal; ringkasan filter aktif tetap tampil. |
| G5-2 Tanggal Indonesia & penanda 24 jam | [x] | DateField tampil "23 Des 2026" (simpan ISO); field jam menampilkan contoh format 24 jam. |
| G5-3 Header Mingguan & tata letak tampilan | [ ] | |
| G5-4 Info tunggakan di daftar murid | [x] | Query ringkas `observeSisaTagihanMurid`; nominal tunggakan merah di baris murid. |
| G5-5 Legenda skor & tombol WA ringkas | [ ] | |
| G5-6 Simpan semua template WA | [x] | Penanda **Belum disimpan** dan tombol **Simpan semua** di Pesan WhatsApp. |
| G5-7 Draf/konfirmasi keluar form | [ ] | |
| G5-8 PIN aplikasi & H-01 | [?] | Butuh keputusan produk |

---

## 12. Batasan Rencana

- Semua estimasi dan kriteria selesai disusun dari telaah kode (Lampiran A); aplikasi belum dijalankan di perangkat saat rencana ini dibuat.
- Ukuran sebenarnya (teks terpotong, panjang dialog, keyboard) baru terlihat setelah build dan uji di perangkat.
- Tugas bertanda `[?]` mengubah aturan bisnis atau cakupan produk; jangan mulai sebelum pemilik produk memutuskan.

---

## Lampiran A — Review UX per Layar (digabung dari UX_REVIEW.md)

# Review UX lespri — Sudut Pandang Pengelola Bimbel Rumahan

**Tanggal:** 23 Desember 2026
**Metode:** telaah kode UI seluruh layar (`MainActivity.kt`, `ui/Common.kt`, `ui/screens/*.kt`, `ui/AppViewModel.kt`). Aplikasi **belum dijalankan di perangkat/emulator** saat review ini dibuat, jadi tata letak nyata, keyboard, dan ukuran layar kecil belum terlihat. Semua temuan bersumber dari alur dan teks di kode.

---

## 1. Persona dan Konteks Operasional

**Pengelola:** pemilik bimbel rumahan, merangkap admin, bendahara, dan koordinator tutor. Bekerja dari HP, sering di sela kesibukan, kadang tanpa internet.

**Skala:** 15 tutor, 50 murid aktif.

**Segmen murid:**
- SD (kelas 1–6), les sepulang sekolah → jam les sore.
- SMP dan SMA (termasuk persiapan SNBT/ujian sekolah).
- Mahasiswa dan lulusan sarjana yang mengejar beasiswa luar negeri (IELTS/TOEFL, esai, persiapan berkas).
- Sarjana yang persiapan CPNS/PPPK (TPA, TIU, TWK, TKP).

**Masalah operasional yang lazim di bimbel seperti ini:**
1. Bentrok jadwal tutor dan bentrok murid.
2. Tutor berhalangan mendadak → cari tutor pengganti cepat.
3. Murid batal hadir / sekolah ujian / libur → sesi hangus atau pindah.
4. Tagihan bulanan 50 murid, sebagian bayar bertahap, ada yang menunggak.
5. Honor 15 tutor dihitung per sesi, kadang salah input nominal lalu dikoreksi.
6. Pengingat jadwal dan tagihan lewat WhatsApp.
7. Backup data: HP rusak/ganti perangkat.
8. Rekap bulanan: pemasukan, honor, margin.
9. Data murid SD adalah anak; kontak yang diberikan biasanya nomor orang tua/wali.

---

## 2. Ringkasan Skor per Layar

Skala 1–5 (1 = buruk, 5 = sangat baik). Dinilai dari kode, bukan uji pakai.

| Layar | Mudah | Cepat | Nyaman | Catatan singkat |
|---|---|---|---|---|
| Navigasi & TopBar | 4 | 4 | 4 | 5 tab bawah tepat; menu master di overflow |
| Dashboard | 4 | 3 | 3 | Aksi Cepat bagus; daftar hari ini memanjang & tombol presensi duplikat |
| Daftar Murid | 3 | 3 | 3 | Filter banyak makan tempat; tidak ada sinyal tunggakan |
| Form Murid | 3 | 4 | 3 | Kurang field wali/orang tua; kelas master terasa "sekolah" |
| Detail Murid | 4 | 4 | 4 | Paling lengkap; label "Atur Tutor" menyesatkan |
| Daftar Tutor | 4 | 3 | 3 | Tidak tampil kompetensi di baris |
| Form Tutor | 4 | 4 | 4 | Sederhana dan jelas |
| Detail Tutor | 3 | 3 | 3 | Fitur cocok-jadwal kuat; ada bug subtitle & tanpa konfirmasi hapus |
| Daftar Jadwal | 3 | 3 | 3 | Agenda/Mingguan/Daftar bagus; filter menutupi daftar |
| Form Jadwal | 3 | 2 | 3 | Tarif/honor diisi ulang setiap jadwal; tanpa duplikat |
| Detail Jadwal | 4 | 4 | 4 | Margin per pertemuan sangat membantu |
| Presensi | 4 | 4 | 3 | Snapshot & kunci koreksi bagus; tak ada status "batal hadir" |
| Keuangan — Buat Tagihan | 2 | 1 | 2 | 50 murid × centang per sesi = sangat lambat |
| Keuangan — Tagihan Murid | 4 | 4 | 4 | List rapi; pengingat WA harus buka detail |
| Keuangan — Honor Tutor | 3 | 2 | 3 | Sama-sama tanpa "pilih semua" |
| Detail Tagihan | 4 | 4 | 4 | Alur bayar & koreksi jelas |
| Master Mapel/Jenjang/Kelas | 4 | 4 | 4 | Penghitung rujukan sebelum hapus bagus |
| Template WhatsApp | 4 | 4 | 3 | Teks error "tidak boleh kosong" selalu tampil |
| Export-Import | 3 | 3 | 3 | Aman; istilah teknis ("soft-deleted", "Gabung") |
| FAQ | 4 | 3 | 4 | Cari + akordeon jalan; tautan internal ikut tampil |
| Bantuan | 4 | 3 | 3 | Fallback offline bagus; hasil pencarian tidak lompat ke bagian |
| Pengaturan & Reset | 5 | 4 | 4 | Reset bertahap dengan backup wajib |

---

## 3. Temuan per Layar

Severity: **Tinggi** = menghambat pekerjaan harian/mingguan, **Sedang** = memperlambat atau rawan salah, **Rendah** = kosmetik/poles.

### 3.1 Navigasi Utama (`MainActivity.kt`)

**Yang sudah baik**
- 5 tab bawah (Dashboard, Murid, Tutor, Jadwal, Keuangan) cocok dengan cara kerja pengelola.
- Judul layar di TopBar konsisten; tombol kembali muncul di layar turunan.

**Temuan**
- **N-01 (Sedang)** — Menu overflow (Mapel, Jenjang, Kelas, WA, Export-Import, Bantuan, Pengaturan) berpindah lewat `popUpTo(start)`. Jika pengelola sedang mengisi form lalu membuka overflow, isian form hilang tanpa peringatan.
  *Saran:* simpan draf form, atau beri konfirmasi bila form sudah berubah.
- **N-02 (Sedang)** — Tidak ada pencarian global. Dengan 50 murid dan 15 tutor, mencari "Rina" harus tahu dulu ada di menu Murid atau Keuangan.
  *Saran:* ikon cari di TopBar Dashboard yang mencari murid, tutor, dan nomor invoice.
- **N-03 (Rendah)** — Judul TopBar "Form Murid" dan judul di dalam layar "Tambah Murid" tampil ganda.
  *Saran:* samakan teks atau hilangkan judul besar di dalam layar form.

### 3.2 Dashboard

**Yang sudah baik**
- Aksi Cepat adaptif: hanya tombol yang relevan (Buat Jadwal, Catat Pembayaran, Bayar Honor, Export Backup).
- Peringatan backup > 7 hari dan kemunculan jadwal > 3 hari tanpa presensi memberi tombol langsung.
- Kartu "Perlu Ditindaklanjuti" dengan angka dan tombol Kelola sangat sesuai pekerjaan pengelola.

**Temuan**
- **D-01 (Tinggi)** — Pada kartu **Jadwal Hari Ini**, tombol **Isi Presensi** tetap aktif walau presensi hari itu sudah diisi (tidak ada pengecekan `presensi.any { jadwalId, tanggal }` seperti di layar Jadwal). Pengelola bisa mengisi dua kali dan baru tahu setelah simpan gagal.
  *Saran:* tampilkan "Sudah diisi" dan nonaktifkan tombol, seperti di layar Jadwal view Agenda.
- **D-02 (Sedang)** — Hari sibuk bisa 20–30 sesi. Semua kartu muncul berurutan tanpa ringkasan ("12 sesi hari ini · 3 belum presensi") dan tanpa penanda "sedang berlangsung" atau "terlewat".
  *Saran:* tambah ringkasan di judul seksi dan badge sesi yang sedang berlangsung.
- **D-03 (Sedang)** — Tombol **Nonaktifkan** langsung menonaktifkan jadwal tanpa konfirmasi dan berada tepat di bawah tombol presensi. Risiko salah tekan tinggi.
  *Saran:* wajibkan dialog konfirmasi (komponen `ConfirmDialog` sudah ada) atau pindahkan ke detail jadwal.
- **D-04 (Rendah)** — Teks "Jadwal Hari Ini (Rabu)" mencantumkan nama hari yang selalu hari ini.
  *Saran:* cukup "Jadwal Hari Ini" atau tambahkan tanggal.

### 3.3 Daftar Murid

**Yang sudah baik**
- Pemisahan Status dan Kepemilikan jadwal memudahkan mencari murid aktif tanpa jadwal.
- Baris menampilkan "Nama · Status" dan "SD Kelas 4 · telepon".

**Temuan**
- **M-01 (Sedang)** — Filter (cari, 2 baris chip, 2 dropdown) memenuhi setengah layar sebelum daftar. Untuk pekerjaan harian (klik murid), ini beban berulang.
  *Saran:* lipat filter ke tombol "Filter" dengan ringkasan jumlah filter aktif.
- **M-02 (Tinggi)** — Tidak ada informasi tunggakan di baris murid. Pengelola tidak bisa melihat dari daftar murid siapa yang belum bayar; harus buka Keuangan lalu cari satu per satu.
  *Saran:* tambahkan nominal sisa tagihan (merah bila ada) di subtitle.
- **M-03 (Rendah)** — Pencarian hanya nama dan telepon, bukan nama orang tua/wali atau mapel yang diambil.
  *Saran:* perluas bila field wali ditambahkan.

### 3.4 Form Murid

**Temuan**
- **M-04 (Tinggi)** — Tidak ada field **nama orang tua/wali**. Untuk murid SD, nomor di field "Telepon/WhatsApp" ambigu: nomor anak atau ortu? Pengelola akan bercampur data saat mengirim WA tagihan.
  *Saran:* tambah "Nama wali" dan "Telepon wali" opsional; beri label jelas.
- **M-05 (Sedang)** — Pilihan Kelas berasal dari master `1`–`12`. Untuk mahasiswa beasiswa LN atau peserta CPNS, jenjang dan kelas tidak relevan, dan daftar 1–12 membingungkan.
  *Saran:* kosongkan Kelas secara default, dan di layar master Kelas tambahkan keterangan bahwa nama bebas boleh diisi (mis. "Mahasiswa", "IELTS", "CPNS").
- **M-06 (Rendah)** — Tidak ada petunjuk format nomor telepon (08… atau 62…).
  *Saran:* `supportingText` "Contoh: 0812…".

### 3.5 Detail Murid

**Yang sudah baik**
- Ringkasan biodata, tombol Buat Jadwal/Buat Tagihan/Atur Tutor, daftar jadwal, riwayat presensi, tagihan, dan total selisih bayar ada di satu tempat.

**Temuan**
- **M-07 (Sedang)** — Tombol **Atur Tutor** hanya membuka daftar Jadwal yang difilter murid. Namanya menjanjikan aksi lain.
  *Saran:* ganti label jadi "Lihat Jadwal" atau arahkan langsung ke form jadwal milik murid.
- **M-08 (Sedang)** — Menghapus murid tidak menampilkan arsip. Sesuai aturan, murid dengan relasi diarsipkan (soft delete), tetapi tidak ada layar untuk melihat/memulihkan. Jika orang tua kembali setelah murid dihapus, pengelola tidak bisa mengaktifkannya lagi dari UI.
  *Saran:* layar "Arsip" atau filter "Tampilkan yang dihapus" dengan tombol Pulihkan.
- **M-09 (Sedang)** — Tidak ada tombol WhatsApp/call cepat di biodata. Untuk menghubungi orang tua, pengelola harus buka tagihan atau menyalin nomor manual.
  *Saran:* tombol "Telepon" dan "WA" di samping nomor.
- **M-10 (Rendah)** — Tiga tombol dalam satu row dengan `maxLines = 1` berisiko terpotong di layar sempit.
  *Saran:* uji di layar 360dp; bila terpotong, susun 2 baris.
- **M-11 (Rendah)** — "Selisih bayar" bisa negatif tanpa penjelasan arah (lebih bayar vs kurang bayar).
  *Saran:* tampilkan label "Kurang bayar"/"Lebih bayar".

### 3.6 Daftar Tutor

**Temuan**
- **T-01 (Sedang)** — Baris tutor tidak menampilkan mapel/jenjang yang diampu, padahal itu informasi utama saat mencari tutor pengganti.
  *Saran:* tampilkan ringkasan kompetensi (mis. "Matematika SD, Fisika SMA").
- **T-02 (Rendah)** — Sama seperti Murid: filter selalu terbuka.

### 3.7 Form Tutor

**Temuan**
- **T-03 (Rendah)** — Tidak ada tarif/honor default. Saat membuat jadwal, honor harus diketik ulang.
  *Saran:* tambah "Honor default per sesi" (dan/atau tarif per jenjang); form jadwal mengisinya otomatis.
- **T-04 (Rendah)** — Tidak ada kolom mapel/kompetensi saat tambah tutor; pengelola harus simpan, lalu tambah kompetensi di detail. Dua langkah untuk data yang selalu ada.
  *Saran:* izinkan pilih kompetensi di form tambah, atau arahkan langsung ke dialog kompetensi setelah simpan.

### 3.8 Detail Tutor

**Yang sudah baik**
- Ketersediaan, kompetensi, rekomendasi "Jadwal Cocok diassign" dengan skor dan alasan, riwayat honor dengan koreksi, dan konfirmasi WA.

**Temuan**
- **T-05 (Tinggi, bug tampilan)** — Baris ketersediaan menampilkan `subtitle = k.tutorId` sehingga pengguna melihat ID internal seperti "TUT-001" di bawah jam, tanpa arti.
  *Saran:* hapus subtitle atau isi dengan keterangan lain.
- **T-06 (Sedang)** — Hapus kompetensi dan hapus ketersediaan langsung jalan tanpa dialog konfirmasi. Salah tap = data hilang.
  *Saran:* pakai `ConfirmDialog`.
- **T-07 (Sedang)** — Seksi **Jadwal Mendatang** sebenarnya menampilkan semua jadwal tutor, termasuk yang nonaktif dan yang sudah lewat.
  *Saran:* filter `status == "Aktif"` (atau semua tapi ganti judul "Semua Jadwal").
- **T-08 (Sedang)** — Skor dan alasan rekomendasi ("Skor 85 · mapel cocok, domisili dekat") tidak punya penjelasan arti skor. Pengelola tidak tahu skala dan ambang batasnya.
  *Saran:* tambah legenda singkat ("Skor 0–100; makin tinggi makin cocok").
- **T-09 (Sedang)** — Tombol WA di riwayat honor berlabel panjang ("Kirim konfirmasi honor WA") di kolom sempit `RowItem`, rawan terbungkus jelek.
  *Saran:* ikon WA saja atau pindahkan ke menu baris.
- **T-10 (Rendah)** — Ketersediaan tidak bisa diedit; harus hapus lalu tambah.
  *Saran:* tambahkan tombol Ubah pada dialog slot.

### 3.9 Daftar Jadwal

**Yang sudah baik**
- Tiga tampilan (Agenda, Mingguan, Daftar) sangat sesuai kebutuhan harian/mingguan.
- Filter "Belum ada tutor" dan tombol "Atur Tutor" langsung mendukung pencarian tutor pengganti.
- Tombol presensi di Agenda sudah mengecek "Sudah diisi".

**Temuan**
- **J-01 (Tinggi)** — Dropdown filter Murid berisi sampai 50 nama tanpa pencarian. Memilih satu murid harus menggulir daftar 50 item di menu setinggi 320dp.
  *Saran:* buat `DropdownField` bisa dicari (searchable) untuk daftar panjang (murid, tutor).
- **J-02 (Sedang)** — Filter (hari, status, tutor, murid, mapel) selalu terbuka dan memakan ruang sebelum daftar jadwal.
  *Saran:* lipat ke tombol Filter, tampilkan hanya chip ringkasan filter aktif seperti di Murid.
- **J-03 (Sedang)** — Tampilan Mingguan berupa daftar datar terurut hari+jam tanpa pemisah hari. Sulit melihat "hari apa yang kosong" saat menempatkan tutor.
  *Saran:* beri header per hari ("Senin — 8 sesi") dan/atau jumlah sesi per hari.
- **J-04 (Rendah)** — Label "Tampilan" sejajar dengan tombol "Tambah Jadwal", sementara chip tampilan ada di bawahnya. Posisi label membingungkan.
  *Saran:* pindahkan tombol Tambah Jadwal ke baris sendiri, label "Tampilan" tepat di atas chip.

### 3.10 Form Jadwal

**Yang sudah baik**
- Pilihan tutor berisi ketersediaan dan alasan tidak tersedia.
- Konflik jadwal ditangani jelas dengan dialog dan alasan override tercatat.
- Lokasi terisi otomatis dari alamat murid dan tidak menimpa jika sudah diedit.
- Pemilih jam 24 jam + jam selesai otomatis +1 jam.
- Alasan perubahan jadwal ada saat mengedit.

**Temuan**
- **J-05 (Tinggi)** — Tidak ada **Duplikat Jadwal**. Untuk membuat jadwal kedua murid yang sama dengan mapel/tutor/tarif/honor sama, semua field diketik ulang. 50 murid × beberapa sesi = pekerjaan berulang besar.
  *Saran:* tombol "Duplikat" di detail jadwal yang membuka form terisi, atau tombol "Tambah jadwal lagi untuk murid ini" setelah simpan.
- **J-06 (Sedang)** — Tarif murid dan honor tutor tidak punya nilai default. Pengelola menghitung/mengetik nominal yang sama berulang kali.
  *Saran:* simpan tarif terakhir per murid dan honor terakhir per tutor (atau default tutor), isi otomatis.
- **J-07 (Sedang)** — Dialog jam tidak memberi tanda format 24 jam (pernah dilaporkan: 08:00 dikira jam 8 malam) dan tidak ada teks contoh "15:30 = jam 3 sore". Default sudah 16:00, tetapi setelah user mengganti, kebingungan format bisa muncul lagi.
  *Saran:* judul dialog "Jam mulai (format 24 jam)" atau supporting text "Format 24 jam, mis. 15:30".
- **J-08 (Rendah)** — Tombol tutor berlabel "Tutor: Belum ada tutor" bisa terbaca seperti error. Beri gaya placeholder ("Pilih tutor (opsional)") dan tampilkan tutor terpilih bila ada.

### 3.11 Detail Jadwal

**Yang sudah baik**
- Margin per pertemuan, status pengingat, tombol presensi cerdas (menyesuaikan status/ketersediaan sesi terakhir).

**Temuan**
- **J-09 (Sedang)** — Tombol **Ubah** dan **Ganti Tutor** menuju aksi yang sama (`jadwal_form?id=...`). Duplikat fungsi.
  *Saran:* hapus salah satu; atau "Ganti Tutor" langsung membuka dialog pilih tutor di layar ini.

### 3.12 Presensi

**Yang sudah baik**
- Snapshot sesi otomatis dari jadwal dan terkunci bila sudah ditagih/dibayar honor.
- Koreksi salah input lewat Hapus Presensi dengan penjelasan.

**Temuan**
- **P-01 (Tinggi)** — Tidak ada status **sesi batal/tidak hadir**. Jika murid batal les atau sekolah ujian, kemunculan jadwal tetap dianggap "belum diisi" dan memicu peringatan > 3 hari. Pengelola juga tidak bisa membedakan sesi hangus dari sesi yang lupa diisi.
  *Saran:* tambah status sesi per kemunculan (mis. "Batal" / "Tidak hadir") yang tidak ditagih dan tidak dihitung peringatan.
- **P-02 (Rendah)** — Teks peringatan terkunci cukup panjang dan memuat istilah "sisi tagihan/honor"; pengelola baru paham setelah membaca dua kali.
  *Saran:* ringkas: "Presensi terkunci karena sudah ditagih atau honor sudah dibayar."

### 3.13 Keuangan — Buat Tagihan

**Yang sudah baik**
- Sesi dikelompokkan per murid, periode otomatis dari tanggal sesi, ringkasan subtotal dan total.
- Satu tagihan satu murid dengan pemberitahuan jelas saat memilih murid lain.

**Temuan**
- **K-01 (Tinggi)** — Menagih 50 murid bulanan sangat lambat: pilih murid di dropdown 50 item, centang sesi satu per satu (bisa 8–12 kotak), terbitkan, ulangi 50 kali. Estimasi 400–600 tap per bulan.
  *Saran:* (a) tombol "Pilih semua sesi" per murid, (b) mode "Buat tagihan semua murid sekaligus" (satu tagihan per murid dari semua sesi belum ditagih), atau (c) setelah terbit, tombol "Lanjut ke murid berikutnya".
- **K-02 (Sedang)** — Dropdown murid di sini juga 50 item tanpa pencarian (lihat J-01).
- **K-03 (Rendah)** — Teks "Filter status sesi: Belum ditagih (tetap)" berulang di setiap kunjungan; tidak bisa dibaca cepat.
  *Saran:* jadikan chip kecil nonaktif atau tooltip.

### 3.14 Keuangan — Tagihan Murid

**Yang sudah baik**
- 5 chip status (Belum Lunas, Belum Bayar, Sebagian, Lunas, Semua), pencarian invoice/nama, dan ringkasan sisa per tagihan.

**Temuan**
- **K-04 (Sedang)** — Tidak ada tombol Kirim Pengingat WA di baris tagihan. Untuk menagih murid menunggak, pengelola harus membuka detail satu per satu (50 kali bila semua menunggak).
  *Saran:* tombol WA per baris atau aksi "Kirim pengingat ke semua yang belum lunas".
- **K-05 (Rendah)** — Tidak ada total sisa piutang yang ditampilkan di layar ini (hanya jumlah tagihan lewat Dashboard).

### 3.15 Keuangan — Honor Tutor

**Yang sudah baik**
- Sesi dikelompokkan per tutor, nominal default = total terpilih, peringatan bayar lebih, dan konfirmasi koreksi.

**Temuan**
- **K-06 (Sedang)** — Sama seperti Buat Tagihan: centang per sesi tanpa "Pilih semua". Untuk 15 tutor mingguan, ini berulang.
  *Saran:* "Pilih semua sesi tutor ini".
- **K-07 (Rendah)** — Tidak ada riwayat pembayaran honor di layar ini; harus buka detail tutor.

### 3.16 Detail Tagihan

**Yang sudah baik**
- Ringkasan tagihan, riwayat pembayaran, rincian per pertemuan, sisa setelah tiap pembayaran, dan koreksi lewat nominal negatif di **Catat Pembayaran** yang menjaga audit.
- Dialog pembayaran default mengisi sisa tagihan; peringatan lebih bayar bersifat final dengan centang sadar.

**Temuan**
- **K-08 (Rendah)** — Tidak ada tindakan cetak/bagikan ringkasan tagihan sebagai file; hanya pesan WA.
  *Saran:* opsional "Bagikan teks tagihan" (bagikan ke aplikasi lain selain WhatsApp).

### 3.17 Master Mapel, Jenjang, Kelas

**Yang sudah baik**
- Pencarian, tambah cepat, hitung rujukan sebelum hapus ("Dirujuk 4 jadwal · 2 kompetensi"), dan dialog hapus yang menjelaskan aturan.

**Temuan**
- **S-01 (Rendah)** — Label "Kelas" dan seed `1`–`12` terbaca sangat sekolah. Untuk bimbel dengan murid mahasiswa dan peserta CPNS, pengelola mungkin ragu mengisi.
  *Saran:* catatan singkat di layar Kelas: "Nama bebas, mis. 4A, Mahasiswa, IELTS, CPNS".

### 3.18 Template WhatsApp

**Temuan**
- **W-01 (Sedang, bug tampilan)** — `supportingText = "Template tidak boleh kosong"` selalu ditampilkan, termasuk saat template sudah berisi. Pengguna mengira ada error.
  *Saran:* tampilkan teks itu hanya bila `text.isBlank()`.
- **W-02 (Sedang)** — Tidak ada penanda perubahan belum tersimpan dan tidak ada "Simpan semua". Jika keluar tanpa menekan Simpan per kartu, perubahan hilang.
  *Saran:* tombol Simpan sticky atau konfirmasi keluar bila ada perubahan.
- **W-03 (Rendah)** — "Kembalikan default" langsung jalan tanpa konfirmasi; suntingan hilang.

### 3.19 Export-Import Data

**Yang sudah baik**
- Pratinjau jumlah baris, potensi masalah, pilihan Gabung/Restore, konfirmasi restore, dan backup otomatis sebelum restore. Ini jauh di atas rata-rata aplikasi sejenis.

**Temuan**
- **B-01 (Sedang)** — Istilah teknis membingungkan pengelola non-teknis: "Gabung", "Restore", "soft-deleted", "checksum", "skema". Tidak ada penjelasan singkat mana yang harus dipilih.
  *Saran:* label "Gabungkan data (tambahkan/perbarui)" dan "Ganti semua data dengan isi backup"; ganti "soft-deleted" → "data terarsip".
- **B-02 (Rendah)** — Tombol "Export Backup CSV" sebenarnya menghasilkan ZIP berisi CSV. Beri label "Export Backup (ZIP)".

### 3.20 FAQ

**Yang sudah baik**
- Pencarian cepat, hasil menyorot potongan, akordeon per bagian, dan pencarian kata kunci cocok dengan bahasa pengelola.

**Temuan**
- **F-01 (Rendah)** — FAQ yang dibaca di dalam aplikasi memuat daftar dokumen internal pengembang (`TEST_CASES.md`, `EXECUTION_PLAN.md`, dll.). Ini membingungkan pengguna akhir.
  *Saran:* pisahkan bagian "Dokumen untuk pengembang" atau hapus dari FAQ aset.

### 3.21 Bantuan

**Yang sudah baik**
- Mode offline tetap menampilkan Pusat Bantuan lokal; konfirmasi data pribadi sebelum kirim; batas laju (rate limit) transparan.

**Temuan**
- **H-01 (Sedang)** — Klik hasil pencarian FAQ lokal di layar Bantuan membuka layar FAQ tanpa membawa kata kunci/bagian yang dimaksud; pengguna harus mencari ulang.
  *Saran:* kirim query ke layar FAQ atau langsung buka bagian tertaut.
- **H-02 (Rendah)** — Tombol "Coba lagi" tetap muncul di kartu jawaban yang sudah berhasil.
  *Saran:* tampilkan hanya saat jawaban kosong/error.
- **H-03 (Rendah)** — Tombol "Lihat FAQ" berubah menjadi navigasi ke FAQ bila kolom pertanyaan kosong. Perilakunya tidak sesuai label.

### 3.22 Pengaturan & Reset Data

**Yang sudah baik**
- Reset bertahap: buat backup → konfirmasi ketik "RESET". Aman.
- Versi aplikasi dan versi skema ditampilkan.

**Temuan**
- **S-02 (Rendah)** — Privacy policy ditampilkan sebagai URL mentah. Cukup tombol "Buka Privacy Policy".
- **S-03 (Rendah)** — Tidak ada PIN/kunci aplikasi. Data berisi identitas anak, nomor telepon, dan catatan keuangan. Jika HP dipakai bersama atau dipinjam, data terbuka. Pertimbangkan opsi PIN sederhana.

---

## 4. Celah Lintas Layar (Operasional Bimbel)

1. **Rekap bulanan tidak ada.** Pengelola dengan 15 tutor dan 50 murid hampir pasti butuh laporan bulanan: pemasukan (pembayaran tagihan), honor terbayar, margin kotor, dan daftar tunggakan. Saat ini angka tersebar di Dashboard dan Keuangan, atau di-export ke CSV lalu dihitung manual di spreadsheet. Ini layar bernilai tinggi berikutnya.
2. **Batal hadir/libur belum terwakili** (lihat P-01) — sumber utama peringatan palsu di Dashboard.
3. **Pekerjaan massal belum didukung** — tagihan 50 murid, honor 15 tutor, pengingat WA, pilih semua sesi.
4. **Tidak ada pencarian global** dan **dropdown panjang tidak bisa dicari**.
5. **Duplikasi jadwal/tarif/honor** memaksa entri ulang data yang sama.
6. **Arsip tidak bisa dipulihkan dari UI** untuk murid, tutor, dan jadwal yang di-soft-delete.
7. **Penghapusan sebagian tanpa konfirmasi**: ketersediaan tutor, kompetensi tutor, reset template WA.
8. **Tanggal di `DateField` ditampilkan ISO mentah (`2026-12-23`)** padahal di tempat lain memakai "23 Des 2026" — tidak konsisten dan kurang ramah.
9. **Tombol berisiko (nonaktifkan di Dashboard, hapus kompetensi) kurang pengamanan konfirmasi.**

---

## 5. Prioritas Perbaikan (Saran Urutan)

| #   | Perbaikan                                                                                                                                                                                  | Dampak        | Effort       |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------- | ------------ |
| 1   | Buat Tagihan: "Pilih semua sesi" + alur tagihan per murid lebih cepat / massal                                                                                                             | Sangat tinggi | Sedang       |
| 2   | Status sesi "Batal/Tidak hadir" di presensi/agenda                                                                                                                                         | Tinggi        | Sedang       |
| 3   | Duplikat jadwal + default tarif/honor                                                                                                                                                      | Tinggi        | Sedang       |
| 4   | Dropdown murid/tutor bisa dicari + pencarian global                                                                                                                                        | Tinggi        | Sedang       |
| 5   | Dashboard: nonaktifkan tombol presensi bila sudah diisi; konfirmasi Nonaktifkan                                                                                                            | Tinggi        | Sangat kecil |
| 6   | Perbaiki bug kecil: subtitle ketersediaan `k.tutorId`, supportingText template WA selalu error, "Ganti Tutor" duplikat, judul "Jadwal Mendatang", konfirmasi hapus kompetensi/ketersediaan | Sedang        | Sangat kecil |
| 7   | "Pilih semua sesi" di Honor Tutor + pengingat WA massal untuk tagihan belum lunas                                                                                                          | Sedang–tinggi | Kecil–sedang |
| 8   | Field wali/orang tua di murid + tombol WA/telepon di detail                                                                                                                                | Sedang        | Kecil        |
| 9   | Laporan/rekap bulanan (pemasukan, honor, margin, tunggakan)                                                                                                                                | Tinggi        | Sedang–besar |
| 10  | Layar arsip/pulihkan data soft-delete                                                                                                                                                      | Sedang        | Sedang       |
| 11  | Format tanggal Indonesia di `DateField` + label "format 24 jam" di dialog jam                                                                                                              | Rendah–sedang | Kecil        |
| 12  | Lipat filter di layar daftar untuk menghemat ruang                                                                                                                                         | Rendah–sedang | Kecil        |

---

## 6. Kekuatan yang Patut Dipertahankan

- **Konflik jadwal & override beralasan** — sudah menjawab masalah nomor satu bimbel (bentrok tutor/murid) dengan jejak audit.
- **Rekomendasi tutor ("Jadwal Cocok diassign")** — nilai jual utama saat tutor berhalangan.
- **Snapshot presensi & penguncian koreksi** — mencegah tagihan/honor berubah diam-diam.
- **Audit-friendly pembayaran** — koreksi lewat record baru, bukan hapus.
- **Reset wajib backup** dan **peringatan backup > 7 hari** — sangat relevan untuk data lokal di HP.
- **Fallback Bantuan offline** — cocok untuk daerah dengan internet tidak stabil.
- **Pemisahan Agenda/Mingguan/Daftar** dan pemilih jam 24 jam — selaras dengan cara kerja mingguan bimbel.

---

## 7. Batasan Review

- Review ini berbasis pembacaan kode, tidak ada uji di perangkat/emulator karena JDK tidak tersedia (`JAVA_HOME` tidak disetel).
- Tata letak nyata (terpotongnya teks, tinggi `RowItem`, dialog panjang di layar kecil), perilaku keyboard, dan waktu respons WorkManager belum dapat diverifikasi.
- Penilaian "Mudah/Cepat/Nyaman" adalah perkiraan dari alur kode, bukan hasil pengukuran pengguna nyata.
- Semua temuan belum dikerjakan; file ini hanya laporan review.
