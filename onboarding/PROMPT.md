# Prompt Agen AI — Onboarding Klien lespri (Spreadsheet → ZIP Backup)

Dokumen ini adalah instruksi kerja untuk agen AI yang membuat **paket ZIP backup lespri** dari data spreadsheet calon klien. Jalankan seluruh proses secara lokal di repo ini; jangan mengunggah data klien ke layanan eksternal.

## Cara memicu

Dari root repo, cukup minta agen:

> **"bikinin zip onboarding user"**

Agen wajib membaca dan menjalankan dokumen ini (`onboarding/PROMPT.md`) sebelum melakukan apa pun. Jika ada lebih dari satu klien, user akan menyebut nama/slug klien.

## Lokasi kerja

- **Input klien:** `onboarding/input/` — berisi satu atau beberapa spreadsheet (`.xlsx`, `.xls`, `.csv`, `.ods`, atau ekspor Google Sheets). Jangan ubah file input.
- **Output akhir:** `onboarding/output/`
  - `lespri-onboarding-<slug>.zip` — ZIP siap dikirim ke klien.
  - `laporan-onboarding-<slug>.md` — laporan internal untuk user (asumsi, peringatan, ringkasan mapping, jumlah baris, checklist import).
- **File sementara/script:** buat di direktori temp OS (di luar repo). Jangan menaruh data klien, script sementara, atau file hasil antara di repo. Folder `onboarding/input/` dan `onboarding/output/` sudah di-ignore oleh git; tetap jaga agar data pribadi tidak ikut ter-commit.

---

## 0. Prasyarat WAJIB — cek blocker import sebelum membuat ZIP final

**Hentikan pekerjaan dan laporkan blocker bila bug berikut masih ada.** Tidak ada workaround CSV yang aman.

1. Buka `app/src/main/java/com/lespri/app/data/CsvBackup.kt` dan periksa cara import memetakan `deleted_at` untuk `murid`, `tutor`, `kompetensi_tutor`, `ketersediaan_tutor`, dan `jadwal`.
2. Pastikan nilai CSV **kosong** pada `deleted_at` disimpan sebagai **SQL `NULL`** (record aktif), bukan string kosong `""`. Pemeriksaan ini dulu **blocker** (record aktif tersimpan dengan `deleted_at = ""` lalu dianggap soft-deleted dan hilang dari UI). Perbaikan `parseDeletedAt` sudah tercatat di CHANGELOG 23 Desember 2026; tetap verifikasi di kode sebelum membuat ZIP final.
3. Pastikan juga kolom tanggal wajib (`created_at`, `tanggal`, `periode_mulai`, `periode_akhir`) menolak nilai kosong dan format tidak valid.
4. Jika belum benar:
   - Jangan membuat klaim bahwa ZIP siap dipakai.
   - Laporkan ke user: file, fungsi/baris, perilaku saat ini, dampaknya, dan bahwa perbaikan kode diperlukan lebih dulu.
   - Jangan mengubah kode aplikasi tanpa izin user; jika user meminta memperbaiki, kerjakan sebagai perubahan terpisah dan tambahkan verifikasi bahwa `deleted_at` kosong menjadi `NULL`.
5. Jika sudah benar (atau user sudah memperbaikinya), lanjut ke tahap berikut.

---

## 1. Sumber kebenaran (baca kode, jangan menebak)

Sebelum memetakan data, baca file berikut di repo dan jadikan **kode sebagai sumber kebenaran** bila berbeda dari dokumen ini:

- `README.md` — terutama bagian Export-Import Data (6.12).
- `app/src/main/java/com/lespri/app/data/CsvBackup.kt` — daftar tabel, header, validasi import, format metadata, checksum, batas ukuran.
- `app/src/main/java/com/lespri/app/data/Entities.kt` — kolom setiap entitas.
- `app/src/main/java/com/lespri/app/data/AppDatabase.kt` — `VERSION` skema database.
- `app/src/main/java/com/lespri/app/data/LespriRepository.kt` — seeder, counter ID, aturan bisnis simpan/hitung, kunci pengaturan.
- `app/src/main/java/com/lespri/app/domain/WhatsAppTemplates.kt` — kunci dan isi default template WhatsApp.
- `app/src/main/java/com/lespri/app/domain/Formatters.kt` — format ID, invoice, tanggal, Rupiah, telepon.
- `app/src/main/java/com/lespri/app/domain/Csv.kt` — escaping, sanitasi formula, parser CSV, SHA-256.
- `app/src/main/java/com/lespri/app/domain/ScheduleLogic.kt` dan `Billing.kt` — aturan jadwal, bentrok, tagihan, honor, status bayar.
- `app/build.gradle.kts` — `versionName`.
- `CSV_TEST_DATA_PLAN.md` (jika ada) — catatan teknis format dan temuan kode.

Catat di laporan bila ada perbedaan antara dokumen ini dan kode saat ini, lalu ikuti kode.

---

## 2. Inventarisasi spreadsheet input

1. Daftar semua file di `onboarding/input/` (abaikan dotfile/`.gitkeep`). Jika kosong, berhenti dan minta user menaruh spreadsheet di folder tersebut.
2. Untuk setiap file/sheet, catat:
   - Nama file dan nama sheet (termasuk hidden sheet).
   - Jumlah baris/kolom dan baris header (header bisa multi-baris, merged cell, atau ada baris judul di atasnya).
   - Contoh 5–10 baris data dan tipe nilai tiap kolom.
   - Anomali: baris total/subtotal, baris kosong, duplikat, warna/status, formula (pakai nilai hasil cache), tanggal yang tersimpan sebagai serial Excel, angka Rupiah berformat teks, nomor telepon yang kehilangan nol depan, sel gabungan, komentar/catatan.
3. Format apa pun yang tidak bisa dibaca dengan aman (mis. `.xls` lama) → minta klien mengekspor ulang ke `.xlsx`/`.csv`, jangan mengira-ngira isi.
4. Jangan mengubah file input. Jika spreadsheet terenkripsi/terkunci, minta versi tanpa kata sandi.

---

## 3. Petakan data ke entitas lespri

Buat tabel pemetaan (file → sheet → kolom sumber → entitas → kolom tujuan → transformasi/catatan) di laporan. Entitas yang harus dihasilkan:

- **Master:** `jenjang`, `kelas`, `mata_pelajaran`, `murid`, `tutor`.
- **Relasi tutor:** `kompetensi_tutor`, `ketersediaan_tutor`.
- **Jadwal & kehadiran:** `jadwal` (pola mingguan berulang), `presensi` (pertemuan aktual per tanggal).
- **Tagihan murid:** `tagihan`, `detail_tagihan`, `pembayaran_tagihan`.
- **Honor tutor:** `pembayaran_honor`, `detail_pembayaran_honor`, `pembayaran_honor_koreksi`.
- **Pengaturan:** `pengaturan` (template WA, `last_backup_at`, counter ID).
- **Metadata:** `metadata.csv`.

Panduan pemetaan:

- **Murid/Tutor/Mapel/Jenjang/Kelas:** cocokkan nama secara case-insensitive dan rapikan spasi. Jangan menggabungkan dua orang berbeda hanya karena namanya mirip. Murid dan tutor dengan nama sama adalah entitas berbeda.
- **Jenjang/Kelas:** jika spreadsheet tidak punya master jenjang/kelas, gunakan default aplikasi: jenjang `1=SD`, `2=SMP`, `3=SMA`; kelas id `1..12` dengan nama `"1"`..`"12"`. Jika data memakai jenjang/kelas lain (mis. `TK`, `7A`), tambahkan baris baru dengan id integer berikutnya; nama jenjang/kelas harus unik case-insensitive. `murid.kelas` yang tidak kosong **wajib** ada di `kelas.csv`; kosongkan hanya jika sumber memang kosong.
- **Mapel:** buat baris `MAP-xxxx` untuk setiap mapel unik. Jangan membuang mapel yang tidak dirujuk; pertahankan sesuai sumber.
- **Jadwal vs presensi:** `jadwal` adalah slot mingguan (`hari` 1=Senin … 7=Minggu, `jam_mulai`, `jam_selesai`), sedangkan `presensi` adalah kejadian aktual (`tanggal` + snapshot). Jika spreadsheet hanya berisi riwayat pertemuan tanpa sheet jadwal, bentuk `jadwal` dari kombinasi unik `(tutor, murid, mapel, hari, jam_mulai, jam_selesai)` dan dokumentasikan asumsi; status `Aktif` untuk pola yang masih relevan/terbaru, `Nonaktif` untuk pola historis. Jika ada sheet jadwal mingguan, pakai itu dan cocokkan presensi ke `jadwal_id` yang sesuai; jika tidak ada yang cocok, buat jadwal yang diperlukan agar presensi punya `jadwal_id` valid.
- **Tutor kosong:** `tutor_id` pada `jadwal` dan `presensi` boleh kosong jika sumber memang belum ada tutor. Jangan mengarang tutor. Jika ada nama tutor yang tidak ada di master, buat/minta klarifikasi.
- **Kompetensi:** ambil dari sheet kompetensi/tutor-mapel-jenjang bila ada; jika tidak ada, turunkan dari relasi `jadwal`/`presensi` yang ada (tutor + mapel + jenjang murid) tanpa duplikat aktif, dan catat sebagai asumsi. Jangan membuat kompetensi untuk tutor yang tidak punya bukti mengajar mapel/jenjang itu.
- **Ketersediaan:** ambil dari sheet jadwal tersedia bila ada. Jika tidak ada, turunkan dari slot `jadwal` aktif tutor (atau 08:00–20:00 untuk semua hari jika terpaksa) dan catat asumsinya. Jam ketersediaan `HH:mm` valid; `hari` 1..7.
- **Murid.kelas dan jenjang:** `jenjang_id` integer yang ada di `jenjang.csv` atau kosong; `kelas` string yang ada di `kelas.csv` (case-insensitive) atau kosong.
- **Soft-delete:** isi `deleted_at` hanya bila sumber secara eksplisit menandai record dihapus/tersembunyi/diarsipkan sebagai terhapus. Record yang sekadar tidak aktif harus tetap `deleted_at` kosong dengan `status=Nonaktif`. Jika ragu, gunakan `Nonaktif` dan tanyakan bila berdampak besar.

### Tagihan, pembayaran, dan honor

- **Presensi** adalah sesi aktual. Simpan snapshot `murid_id`, `mapel_id`, `tutor_id`, `tarif_murid`, `honor_tutor` sesuai nilai saat sesi terjadi (jika sumber hanya punya tarif saat ini, pakai itu dan catat asumsi). Kolom `sesi_key` diisi `reguler` untuk presensi sesi rutin.
- **Pengecualian sesi** (`pengecualian_sesi.csv`) hanya dibuat bila sumber benar-benar menunjukkan satu pertemuan diliburkan, dibatalkan, atau dipindah. Pemetaan `jenis`: libur/tanggal merah → `Libur`; batal ad-hoc → `Batal`; pertemuan pindah ke tanggal/jam lain → `Pindah` dengan `pengganti_tanggal`, `pengganti_jam_mulai`, `pengganti_jam_selesai` (opsional `pengganti_tutor_id`, `pengganti_tarif`, `pengganti_honor`, `pengganti_lokasi`). Jangan membuat pengecualian karangan untuk sesi yang hanya tidak ada presensinya. Presensi yang merupakan sesi pengganti memakai `sesi_key` = `id` pengecualian `Pindah` pasangannya.
- **Tagihan** (`id` dan `nomor` sama, format `INV-<tahun>-<0001>`):
  - `subtotal = total = Σ detail_tagihan.subtotal`
  - `detail_tagihan.nilai_pertemuan = detail_tagihan.subtotal = presensi.tarif_murid` untuk presensi yang dirujuk.
  - Semua detail dalam satu tagihan harus milik murid yang sama; `periode_mulai`/`periode_akhir` = tanggal presensi paling awal/akhir pada detail (atau periode tagihan eksplisit dari sumber; jika berbeda, catat).
  - Satu `presensi_id` hanya boleh dirujuk **satu** `detail_tagihan`.
  - Jika spreadsheet hanya berisi ringkasan tagihan bulanan tanpa data pertemuan, jangan mengarang sesi. Tanyakan apakah data presensi tersedia atau apakah riwayat tagihan boleh tidak disertakan; dokumentasikan keputusan.
- **Pembayaran tagihan:** tidak ada kolom status. Status dihitung dari total `nominal` (total pembayaran `<= 0` dianggap Belum Bayar). Pertahankan cicilan, lebih bayar, dan koreksi negatif. Nominal negatif diterima tanpa klasifikasi alasan; hanya `nominal = 0` yang ditolak. Tidak ada record atau jenis koreksi terpisah. Tanggal boleh lampau/hari ini/akan datang; simpan apa adanya.
- **Pembayaran honor:** `total` adalah nominal yang dibayarkan; boleh berbeda dari Σ `detail_pembayaran_honor.honor` (kurang/lebih bayar) dan boleh dikoreksi di `pembayaran_honor_koreksi` (nominal positif/negatif). `detail_pembayaran_honor.honor = presensi.honor_tutor`; satu `presensi_id` hanya boleh dirujuk **satu** `detail_pembayaran_honor`. Honor 0 tetap disimpan bila memang ada.
  - Jika sumber hanya berisi pembayaran honor lump-sum tanpa rincian sesi, jangan mengaitkan sesi secara asal; tanyakan atau buat `pembayaran_honor` tanpa detail dengan peringatan bahwa status honor per sesi tidak akan terhitung lunas.
- **Koreksi honor:** jika sumber sudah berisi transaksi koreksi terpisah, buat baris `pembayaran_honor_koreksi`. Jika sumber hanya berisi nilai neto, simpan sebagai `total` pembayaran tanpa baris koreksi; catat asumsi.
- **Uang:** integer Rupiah tanpa titik/koma/desimal/`Rp`; nilai negatif hanya untuk koreksi/pengembalian, bukan untuk tarif/honor dasar. Jangan membulatkan diam-diam.
- **Tanggal:** `YYYY-MM-DD` atau `YYYY-MM-DDTHH:mm:ss`. Semua tanggal wajib diisi; jika sumber tidak punya tanggal pembuatan, turunkan tanggal wajar (mis. tanggal transaksi/awal periode) dan catat asumsinya; jangan mengosongkan `created_at`.
- **Hari:** hitung dari tanggal (`LocalDate.dayOfWeek.value`, Senin=1 … Minggu=7). Pastikan `presensi.tanggal` cocok dengan hari `jadwal.hari`; jika tidak cocok, tanyakan/perbaiki mapping, jangan biarkan data asal.
- **Jam:** `HH:mm` 24 jam; `jam_selesai` > `jam_mulai`. `jam_mulai_aktual`/`jam_selesai_aktual` boleh mengikuti sumber.
- **Telepon:** simpan sebagai teks apa adanya setelah trim / tanpa format yang merusak; jangan mengubahnya menjadi angka. Kosongkan bila sumber kosong. Validitas WhatsApp mengikuti `Formatters.normalizePhone`; jangan mengarang nomor.
- **Teks:** pertahankan catatan/alamat/emoji/karakter khusus. Escape CSV dengan benar; jangan menghapus data hanya karena berisi koma/kutip/newline. Lindungi formula sesuai `CsvUtil.sanitize` (prefix `'` untuk sel yang diawali `=`, `+`, `@`, `-` non-angka, tab, atau CR; importer `cleanCell` akan mengembalikannya).

---

## 4. Klarifikasi ke user

Ajukan **hanya** pertanyaan kritis yang tidak bisa diputuskan dari data/kode, dikelompokkan dalam satu pesan (idealnya ≤5 pertanyaan), misalnya:

- Arti kolom status atau penanda hapus/arsip yang ambigu.
- Apakah data yang hilang (mis. presensi untuk tagihan, rincian sesi untuk honor) wajib dipindahkan atau boleh dilewati/diberi peringatan.
- Periode/tarif mana yang berlaku jika ada beberapa nilai berbeda.
- Apakah riwayat pembayaran/tagihan lama perlu disertakan seluruhnya.

Jika tidak ada pertanyaan kritis, lanjutkan dan tulis semua asumsi di laporan. Jangan menahan pekerjaan hanya karena pertanyaan kosmetik.

---

## 5. Format ZIP dan skema CSV (wajib persis)

ZIP berisi **19 file** di root ZIP (tanpa folder): 18 CSV entitas + `metadata.csv`. Semua 18 CSV entitas wajib ada; file tanpa data tetap berisi baris header + newline. Encoding UTF-8 (tanpa BOM), newline `\n`, separator koma, kutip ganda RFC 4180 untuk field yang mengandung koma/kutip/newline. Setiap entry ZIP maksimal 50 MB.

Urutan header persis seperti tabel berikut (urutan ini juga dipakai untuk checksum):

| File | Header wajib |
|---|---|
| `murid.csv` | `id,nama,jenjang_id,kelas,alamat,telepon,catatan,status,created_at,deleted_at,nama_wali,cuti_mulai,cuti_kembali` |
| `tutor.csv` | `id,nama,telepon,catatan,domisili,rekening,status,created_at,deleted_at` |
| `jenjang.csv` | `id,nama` |
| `kelas.csv` | `id,nama` |
| `kompetensi_tutor.csv` | `id,tutor_id,mapel_id,jenjang_id,deleted_at` |
| `ketersediaan_tutor.csv` | `id,tutor_id,hari,jam_mulai,jam_selesai,deleted_at` |
| `mata_pelajaran.csv` | `id,nama` |
| `jadwal.csv` | `id,tutor_id,murid_id,mapel_id,hari,jam_mulai,jam_selesai,tarif_murid,honor_tutor,lokasi,status,catatan,created_at,deleted_at,nonaktif_karena_cuti` |
| `presensi.csv` | `id,jadwal_id,tanggal,murid_id,mapel_id,tutor_id,tarif_murid,honor_tutor,jam_mulai_aktual,jam_selesai_aktual,catatan,created_at,sesi_key` |
| `tagihan.csv` | `id,nomor,murid_id,periode_mulai,periode_akhir,subtotal,total,catatan,created_at` |
| `detail_tagihan.csv` | `id,tagihan_id,presensi_id,nilai_pertemuan,subtotal` |
| `pembayaran_tagihan.csv` | `id,tagihan_id,tanggal,nominal,catatan` |
| `pembayaran_honor.csv` | `id,tutor_id,tanggal,total` |
| `detail_pembayaran_honor.csv` | `id,pembayaran_honor_id,presensi_id,honor` |
| `pembayaran_honor_koreksi.csv` | `id,pembayaran_honor_id,tanggal,nominal,catatan,created_at` |
| `pengaturan.csv` | `key,value` |
| `pengecualian_sesi.csv` | `id,jadwal_id,tanggal,jenis,pengganti_tanggal,pengganti_jam_mulai,pengganti_jam_selesai,pengganti_tutor_id,pengganti_tarif,pengganti_honor,pengganti_lokasi,catatan,riwayat_perubahan,created_at` |
| `ketidakhadiran.csv` | `id,jadwal_id,tanggal,murid_id,status,catatan,created_at,sesi_key` |
| `metadata.csv` | `key,value` |

**Urutan `TABLES` di `CsvBackup.kt` (untuk checksum):** `murid.csv`, `tutor.csv`, `jenjang.csv`, `kelas.csv`, `kompetensi_tutor.csv`, `ketersediaan_tutor.csv`, `mata_pelajaran.csv`, `jadwal.csv`, `presensi.csv`, `tagihan.csv`, `detail_tagihan.csv`, `pembayaran_tagihan.csv`, `pembayaran_honor.csv`, `detail_pembayaran_honor.csv`, `pembayaran_honor_koreksi.csv`, `pengaturan.csv`, `pengecualian_sesi.csv`, `ketidakhadiran.csv`.

### Aturan validasi import yang wajib dipenuhi

- Header wajib ada semua; nilai sel dibersihkan dari prefix apostrof formula oleh importer.
- `id` dan `nama` wajib non-kosong; `id` unik per tabel; `nomor` tagihan unik.
- `status`: murid `Aktif`/`Cuti`/`Nonaktif`; tutor dan jadwal hanya `Aktif`/`Nonaktif`. Status murid `Cuti` wajib mengisi `cuti_mulai` dan `cuti_kembali` valid dengan `cuti_kembali > cuti_mulai`; status selain Cuti wajib mengosongkan kedua kolom. `nonaktif_karena_cuti` bernilai `1`/`0`/kosong (kosong = `0`); nilai `1` mensyaratkan jadwal berstatus `Nonaktif` dan murid berstatus `Cuti`.
- `ketidakhadiran`: `id` unik; `status` hanya `Izin`/`Sakit`/`Alpa`; `jadwal_id` valid; `murid_id` valid dan sama dengan murid jadwal; `tanggal`/`created_at` valid; `(jadwal_id, tanggal, sesi_key)` unik dan tidak bertabrakan dengan Presensi; `sesi_key` selain `reguler` harus cocok dengan pengecualian `Pindah`; `reguler` pada tanggal asal pengecualian ditolak.
- `hari` integer 1..7; tanggal prefix 10 karakter harus `YYYY-MM-DD` valid (nilai kosong hanya boleh pada `deleted_at`, dan setelah fix harus menjadi `NULL`); jam ketersediaan harus bisa di-parse `HH:mm` dari 5 karakter pertama.
- Referensi wajib valid:
  - `murid.jenjang_id` (jika ada) ada di `jenjang.csv`.
  - `murid.kelas` (jika tidak kosong) ada di `kelas.csv` (case-insensitive).
  - `kompetensi_tutor`: tutor, mapel, jenjang valid.
  - `ketersediaan_tutor`: tutor valid.
  - `jadwal`: murid & mapel valid; tutor jika diisi harus valid.
  - `presensi`: jadwal, murid, mapel valid; tutor jika diisi valid; pasangan `(jadwal_id, tanggal, sesi_key)` unik; `sesi_key` kosong dianggap `reguler`; `sesi_key` selain `reguler` harus cocok dengan `id` pengecualian `Pindah` pada jadwal yang sama; presensi `reguler` pada tanggal asal pengecualian ditolak.
  - `pengecualian_sesi`: jadwal valid; pasangan `(jadwal_id, tanggal)` unik; `jenis` hanya `Libur`, `Batal`, atau `Pindah`; `Pindah` wajib mengisi `pengganti_tanggal`, `pengganti_jam_mulai`, `pengganti_jam_selesai` yang valid dan `pengganti_tanggal` unik per jadwal; non-Pindah tidak boleh mengisi field pengganti; `pengganti_tutor_id` jika diisi harus tutor valid; nominal pengganti integer dan tidak negatif.
  - `tagihan`: murid valid; `pembayaran_tagihan`: tagihan valid; `detail_tagihan`: tagihan valid dan `presensi_id` ada di `presensi.csv` yang diimpor, serta satu presensi hanya sekali.
  - `pembayaran_honor`: tutor valid; `detail_pembayaran_honor`: pembayaran valid dan `presensi_id` ada di `presensi.csv` yang diimpor, serta satu presensi hanya sekali.
  - `pembayaran_honor_koreksi`: pembayaran honor valid.
- Semua nilai uang harus bisa di-parse `Int` (tidak boleh kosong/desimal/teks).
- `jenjang.id` dan `kelas.id` harus angka; nama jenjang/kelas unik case-insensitive; nama tidak kosong.
- Import berjalan dalam satu transaksi; jika ada error, database tidak berubah. Pastikan ZIP lolos semua aturan sebelum diserahkan.

---

## 6. Format ID, counter, dan soft-delete

Gunakan format ID standar aplikasi (lihat `Formatters.genId`):

| Entitas | Prefix | Contoh |
|---|---|---|
| Murid | `SIS` | `SIS-0001` |
| Tutor | `TUT` | `TUT-0001` |
| Mata pelajaran | `MAP` | `MAP-0001` |
| Kompetensi tutor | `KOM` | `KOM-0001` |
| Ketersediaan tutor | `KET` | `KET-0001` |
| Jadwal | `JDW` | `JDW-0001` |
| Presensi | `PRE` | `PRE-0001` |
| Detail tagihan | `DTG` | `DTG-0001` |
| Pembayaran tagihan | `PAY` | `PAY-0001` |
| Pembayaran honor | `HON` | `HON-0001` |
| Detail pembayaran honor | `DHO` | `DHO-0001` |
| Koreksi honor | `KOR` | `KOR-0001` |
| Tagihan | `INV-<tahun>` | `id = nomor = INV-2026-0001` |

- Nomor urut 4 digit, berurutan tanpa lompatan kecuali perlu; ID harus unik.
- **Counter pengaturan wajib** diset ke angka maksimum yang dipakai untuk setiap prefix (termasuk record soft-deleted) agar ID baru dari aplikasi tidak bentrok:
  - `counter:SIS`, `counter:TUT`, `counter:MAP`, `counter:KOM`, `counter:KET`, `counter:JDW`, `counter:PRE`, `counter:DTG`, `counter:PAY`, `counter:HON`, `counter:DHO`, `counter:KOR`.
  - `counter:INV:<tahun>` untuk setiap tahun yang dipakai nomor invoice, nilainya nomor urut maksimum tahun tersebut.
  - Generator aplikasi memakai `current + 1`; jadi isi counter dengan angka maksimum yang sudah terpakai. Jika suatu prefix tidak punya baris, counter boleh `0` atau dihilangkan.
- **Soft-deleted:** `deleted_at` berisi timestamp ISO valid hanya untuk record yang memang terhapus; kosong untuk aktif. `soft_deleted_count` = jumlah baris dengan `deleted_at` tidak kosong pada `murid`, `tutor`, `kompetensi_tutor`, `ketersediaan_tutor`, `jadwal`.

---

## 7. `pengaturan.csv` dan `metadata.csv`

### `pengaturan.csv`

- Sertakan 5 template WhatsApp default **persis** dari `WhatsAppTemplates.kt` (kunci mengikuti kode; perhatikan kode memakai `konfirmasi_honor_template`, bukan `pembayaran_honor_template` walau README lama mungkin menyebutnya):
  - `pengingat_30_menit_template`
  - `pengingat_akhir_sesi_template`
  - `tagihan_template`
  - `konfirmasi_pembayaran_template`
  - `konfirmasi_honor_template`
- Jika spreadsheet klien berisi template kustom yang tidak kosong, pertahankan nilainya; jika kosong/tidak ada, gunakan default dari kode. Jangan mengarang template.
- `last_backup_at`: isi timestamp generated saat ini (format ISO seperti `Formats.isoDateTime`) agar klien tidak langsung melihat peringatan backup; catat asumsi. Jika user meminta peringatan backup aktif, biarkan kosong/tanggal lama.
- Sertakan semua counter dari bagian 6.

### `metadata.csv`

Baris `key,value`:

| Key | Nilai |
|---|---|
| `schema_version` | `AppDatabase.VERSION` saat ini (saat dokumen ini ditulis `6`) |
| `app_version` | `versionName` dari `app/build.gradle.kts` (saat ini `1.0.0`) |
| `exported_at` | timestamp ISO lokal, mis. `2026-12-23T10:00:00` |
| `checksum_sha256` | SHA-256 hex lowercase dari byte mentah file-file di `TABLES` sesuai urutan `TABLES`, digabung dengan satu byte `\n` di antara file, **tanpa** newline di akhir. `metadata.csv` tidak ikut dihitung. |
| `soft_deleted_count` | integer jumlah record soft-deleted (lihat bagian 6) |
| `row_count:<nama_file>` | jumlah baris data (tanpa header) untuk **setiap** 17 file di `TABLES`, termasuk yang kosong (`0`). |

Hitung checksum dari **isi final** setiap CSV setelah semua escape/newline selesai; jangan menulis ulang/mengubah file setelah checksum dihitung. Tulis `metadata.csv` terakhir.

---

## 8. Hasil kerja yang diminta

1. Buat script/alat bantu di direktori temp (Python stdlib `csv`, `zipfile`, `hashlib`, `datetime`, `json`, `re`, dsb.; gunakan library lokal yang tersedia untuk membaca `.xlsx`). Script boleh deterministik dan dijalankan ulang, tetapi jangan commit script/data klien.
2. Hasilkan file:
   - `onboarding/output/lespri-onboarding-<slug>.zip`
   - `onboarding/output/laporan-onboarding-<slug>.md`
3. Laporan berisi:
   - Ringkasan sumber (file/sheet) dan mapping ke entitas.
   - Semua asumsi dan keputusan yang diambil.
   - Daftar data yang dilewati/tidak bisa dipetakan beserta alasan (jika ada).
   - Jumlah baris per tabel (cocok dengan `metadata.csv`), `soft_deleted_count`, `schema_version`, `app_version`, checksum.
   - Hasil validasi mandiri (lihat bagian 9).
   - Peringatan penting untuk user/klien.
   - Instruksi import untuk klien.

## 9. Validasi mandiri sebelum menyerahkan ZIP

Lakukan minimal pemeriksaan berikut pada ZIP final dan tulis hasilnya di laporan:

- [ ] Blocker `deleted_at` kosong → `NULL` sudah terverifikasi di kode (bagian 0).
- [ ] ZIP dapat dibuka; berisi tepat 18 file dengan nama yang benar di root ZIP; tidak ada folder/entry liar; setiap entry < 50 MB.
- [ ] Setiap CSV dapat di-parse; header persis; jumlah kolom setiap baris sesuai; UTF-8 valid; newline final konsisten.
- [ ] Semua aturan validasi bagian 5 lolos: ID unik, status valid, `hari` 1..7, tanggal valid, jam valid, uang integer, referensi valid, `(jadwal_id,tanggal,sesi_key)` unik, baris `pengecualian_sesi.csv` valid, presensi dirujuk maksimal sekali di `detail_tagihan` dan maksimal sekali di `detail_pembayaran_honor`, semua `presensi_id` di detail ada di `presensi.csv` file yang sama.
- [ ] Invariant bisnis lolos: `subtotal = total = Σ detail_tagihan.subtotal`, `nilai_pertemuan = subtotal = presensi.tarif_murid`; tidak ada presensi lintas murid dalam satu tagihan; `detail_pembayaran_honor.honor = presensi.honor_tutor`; `tagihan.nomor` unik; `id = nomor` untuk tagihan.
- [ ] Tidak ada nilai kosong pada `id`, `nama`, `created_at`, `tanggal` wajib, `periode_mulai/akhir`, dan kolom uang wajib.
- [ ] Semua counter ID di `pengaturan.csv` ≥ angka maksimum ID yang dipakai (termasuk per tahun untuk `counter:INV:<tahun>`).
- [ ] `metadata.csv`: semua key wajib ada; `row_count:*` untuk 17 tabel cocok dengan jumlah baris aktual; `soft_deleted_count` cocok; `checksum_sha256` dihitung ulang dari byte mentah file di ZIP dan cocok; `schema_version`/`app_version` sesuai kode.
- [ ] Simulasi parser/validator `CsvBackup.kt` (boleh dengan script Python yang meniru aturannya) tidak menemukan error.
- [ ] Uji asap bila memungkinkan: cocokkan angka ringkasan (jumlah murid, tutor, jadwal, presensi, tagihan, pembayaran) dengan isi CSV.

Jika ada pemeriksaan gagal, perbaiki dan ulangi; jangan menyerahkan ZIP yang belum lolos. Jika kegagalan disebabkan bug aplikasi/di luar data, laporkan ke user.

## 10. Instruksi import untuk klien (sertakan di laporan)

1. Salin file `lespri-onboarding-<slug>.zip` ke perangkat klien.
2. Disarankan **instalasi bersih** atau perangkat tanpa data lespri. Jika perangkat sudah berisi data, lakukan **Export backup** dulu karena mode **Restore** mengganti data yang ada (dan data jenjang lama dapat tertinggal; sebaiknya mulai dari instalasi bersih).
3. Buka aplikasi → menu overflow **Export-Import Data** → pilih **Import** → pilih ZIP → pilih mode **Restore** → konfirmasi.
4. Periksa ringkasan import (jumlah data, versi, peringatan) lalu cek Dashboard, Murid, Tutor, Jadwal, Presensi, Tagihan, dan Honor.
5. Jangan gunakan mode **Gabung** untuk file onboarding ini kecuali ada instruksi khusus; hubungi kami bila muncul pesan error.

## 11. Larangan

- Jangan mengarang data klien, nominal, tanggal, atau sesi yang tidak ada di sumber; jika terpaksa menurunkan nilai, catat sebagai asumsi dan beri peringatan.
- Jangan mengubah file input atau kode aplikasi tanpa permintaan user.
- Jangan mengunggah data klien ke layanan eksternal, jangan commit ke git, dan jangan menaruh file sementara berisi data pribadi di repo.
- Jangan menyerahkan ZIP yang belum lolos validasi atau selama blocker `deleted_at` belum diperbaiki.
