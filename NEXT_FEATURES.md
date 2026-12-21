# Fitur dan Usulan Berikutnya — lespri

Dokumen ini mengarsipkan usulan fitur yang **ditunda/tidak dikerjakan** beserta riwayat keputusan terbuka yang sudah diputuskan. Isinya berasal dari dua dokumen usulan lama (arsip data dan saran import AI) yang sudah dihapus, ditambah daftar fitur di `README.md` yang dahulu berstatus terbuka.

Acuan produk tetap [README.md](README.md). Dokumen ini bukan acuan implementasi; keputusan final ada di `README.md`, `TEST_CASES.md`, dan `FAQ.md`.

> **Status per 22 Desember 2026:** Bagian A (Tutup & Arsip Periode) dan Bagian B (Import Excel/CSV Berbantuan AI) **ditunda/tidak dikerjakan** dan dikeluarkan dari [README.md](README.md), sesuai [KEPUTUSAN_ANTAR_EXECUTION_PLAN.md](KEPUTUSAN_ANTAR_EXECUTION_PLAN.md) (G1 = B, G2 = C, C1–C3/C6 ditutup). Import Excel AI dinyatakan **tidak dikerjakan pada cakupan saat ini**. Seluruh butir keputusan terbuka pada Bagian C sudah diputuskan pada review 22 Desember 2026 dan dipindahkan ke README/TEST_CASES/FAQ. Dokumen ini disimpan sebagai arsip usulan.

**Daftar isi:**

- [Bagian A — Tutup & Arsip Periode](#bagian-a--tutup--arsip-periode) (usulan arsip data)
- [Bagian B — Saran Detail Import Excel/CSV Berbantuan AI](#bagian-b--saran-detail-import-excelcsv-berbantuan-ai) (usulan import AI)
- [Bagian C — Fitur dan Keputusan Terbuka dari README.md](#bagian-c--fitur-dan-keputusan-terbuka-dari-readmemd)

---

## Bagian A — Tutup & Arsip Periode

Bedakan dulu dua hal, karena saat ini keduanya sering disebut "arsip":

| Istilah | Arti sekarang | Efek ke performa |
|---|---|---|
| **Soft delete** (`deleted_at`) | Record Murid/Tutor/Kompetensi/Ketersediaan/Jadwal disembunyikan dari UI tetapi tetap di database | Kecil. Hanya membantu daftar aktif kalau query dan indeks benar |
| **Arsip periode** (usulan baru) | Riwayat periode tertutup dikeluarkan dari database aktif ke file arsip | Besar. Ini yang menghentikan pertumbuhan data aktif |

Yang membuat aplikasi melambat bukan Murid atau Tutor, melainkan **Presensi dan transaksi keuangan** yang terus bertambah tiap minggu.

### Entitas yang bisa diarsipkan

#### 1. Target utama: satu bundle periode tertutup

Entitas ini harus diarsipkan **bersamaan**, tidak boleh terpisah karena saling merujuk:

- `Presensi`
- `DetailTagihan` + `Tagihan` + `PembayaranTagihan`
- `DetailPembayaranHonor` + `PembayaranHonor`

Syarat:
- Periode tanggal sesi sudah lewat dan ditutup.
- Semua tagihan pada bundle sudah **Lunas/lebih bayar final**, tidak ada Belum Bayar/Sebagian.
- Semua honor sudah dibayar, tidak ada honor terutang.
- Tidak ada tagihan atau pembayaran honor yang mencampur sesi periode arsip dengan sesi periode aktif. Yang mencampur **ditahan seluruhnya** di database aktif sampai semua sesinya masuk periode tertutup.
- Bukan transaksi yang masih sengketa atau menunggu koreksi.

#### 2. Master yang ikut bundle (opsional, paling akhir)

- `Jadwal` **Nonaktif/soft-deleted** yang tidak punya kemunculan mendatang dan seluruh Presensinya ikut diarsipkan.
- `Murid` / `Tutor` **Nonaktif/soft-deleted** yang tidak punya jadwal aktif, tagihan aktif, honor terutang, atau transaksi aktif lain.
- `KompetensiTutor` dan `KetersediaanTutor` ikut tutornya.
- Jumlah baris master ini kecil, jadi boleh tetap di database aktif kalau ragu.

#### 3. Jangan diarsipkan

- `Jadwal` aktif atau yang masih punya kemunculan mendatang.
- Murid/Tutor aktif, atau yang masih dirujuk jadwal/tagihan/honor aktif.
- Tagihan Belum Bayar/Sebagian, honor belum dibayar.
- `MataPelajaran`, `Jenjang`, `Pengaturan`, template WhatsApp: kecil, global, dan masih dirujuk data aktif.
- Record yang masih perlu diedit/dikoreksi.

### Strategi agar aplikasi tetap normal

#### Tahap 1 — Pastikan lemot bukan sekadar query buruk

Sebelum mengarsipkan, ini wajib ada dan biasanya sudah cukup untuk volume 2.000 jadwal:

- Indeks pada `Presensi(jadwal_id, tanggal)` unik, `Presensi(tanggal)`, semua FK `DetailTagihan`/`DetailPembayaranHonor`, `Tagihan(murid_id, created_at)`, `PembayaranHonor(tutor_id, tanggal)`, `Jadwal(status, hari)`, dan filter `deleted_at`.
- Daftar memakai **paging** dan filter default (bulan ini/hari ini/aktif), bukan load semua.
- Dashboard dan status turunan dihitung dengan **SUM/COUNT di SQL**, bukan memuat semua record ke memori.
- Detail dimuat lazy, export/import dijalankan streaming di background, rekonsiliasi pengingat hanya untuk jadwal aktif ke depan.
- Setelah perubahan data besar: `ANALYZE`, dan `VACUUM` bila banyak data dihapus.

#### Tahap 2 — Fitur **Tutup & Arsip Periode**

Ini pengganti yang lebih aman daripada **Reset Data** yang menghapus semuanya.

Alur:
1. Pengelola membuka **Export-Import Data → Arsip Periode** (tidak menambah item di Pengaturan).
2. Pilih rentang periode (misalnya per semester/tahun). Sistem menampilkan pratinjau: jumlah record per entitas, estimasi ukuran, dan daftar item yang **ditahan** karena belum lunas/terutang/masih aktif.
3. Sistem menolak atau menahan bundle yang belum memenuhi syarat closure.
4. Buat file arsip di penyimpanan sementara: CSV per entitas untuk baris yang diarsipkan + `metadata` (periode, versi skema, jumlah baris, checksum, waktu arsip). Sebaiknya formatnya kompatibel dengan backup CSV yang sudah ada.
5. Verifikasi file selesai ditulis dan checksum cocok.
6. Dalam satu transaksi database: hapus baris yang sudah terarsip dari database aktif, lalu catat entri arsip (periode, jumlah, lokasi file, checksum).
7. Jika gagal di tengah: rollback dan file sementara dihapus. Setelah sukses: `ANALYZE`/`VACUUM` bila perlu.

Sifat arsip:
- Bukan soft delete dan bukan hapus manual pengguna. Record transaksi hanya boleh keluar dari database aktif lewat alur ini.
- Tidak muncul di daftar, dashboard, laporan aktif, atau perhitungan.
- Bisa dilihat read-only dari daftar arsip dan diverifikasi checksum-nya.
- File arsip berisi data pribadi; pengelola harus menyimpannya di luar aplikasi (penyimpanan perangkat/Drive) karena uninstall atau hapus data aplikasi akan menghilangkannya.

#### Tahap 3 — Pemulihan dan koreksi

- **Pulihkan arsip** dilakukan lewat validasi yang sama dengan import CSV: cek versi skema, relasi, duplikat ID, keunikan `(jadwal_id, tanggal)`, dan bentrok dengan data aktif. Restore hanya ke database kosong atau setelah pratinjau konflik ID.
- Kalau ternyata ada pembayaran lama yang salah input setelah diarsipkan: **pulihkan periode dulu**, baru lakukan **pembayaran koreksi**. Jangan edit file arsip langsung.
- Koreksi Presensi yang sudah terarsip juga mengikuti aturan yang sama: pulihkan periodenya dulu.

#### Tahap 4 — Jangan ganggu operasi berjalan

- Arsip hanya untuk tanggal yang sudah lewat; jadwal aktif dan WorkManager tidak berubah.
- Setelah penghapusan data arsip dari database aktif, jalankan rekonsiliasi pengingat hanya jika ada Jadwal yang ikut terarsip; jadwal aktif tidak tersentuh.
- Jangan arsipkan berdasarkan tanggal pembayaran saja, karena satu pembayaran bisa mencakup sesi lintas periode.

### Aturan dokumen yang perlu disesuaikan nanti

Saat ini `README.md` (bagian 8.4 dan 9) menyatakan transaksi **tidak memiliki aksi hapus pengguna**. Itu tetap benar, tetapi perlu tambahan pengecualian:

> Record periode tertutup dapat dipindahkan ke arsip melalui alur **Tutup & Arsip Periode** setelah lolos syarat closure; bukan aksi hapus manual dan bukan soft delete.

Belum ada dokumen yang diubah untuk usulan ini. Kalau setuju dengan model **bundle periode tertutup + file arsip CSV/checksum**, keputusan tersebut perlu dituliskan ke `README.md` (6.10 Export-Import Data, 6.12 Reset Data, 8.4 Hapus Data, 9 Model Data), `TEST_CASES.md`, `FAQ.md`, dan `wireframe.html`.

---

## Bagian B — Saran Detail Import Excel/CSV Berbantuan AI

Bagian ini berisi saran desain produk, alur UX, arsitektur teknis, privasi, normalisasi data, serta daftar *edge case* untuk memperjelas dan memperkuat fitur **Import Excel (AI)** pada aplikasi **lespri**. Acuan utama tetap [README.md](README.md) dan [TEST_CASES.md](TEST_CASES.md).

### 1. Tujuan & Prinsip Desain

Fitur **Import Excel (AI)** adalah jalur **onboarding** bagi pengelola les privat/bimbel yang sebelumnya mencatat data di spreadsheet (Excel/Google Sheets/CSV). Fitur ini **bukan** pengganti mekanisme backup/restore CSV.

Prinsip yang harus dijaga:

- **Offline-first tetap utuh** — fitur inti aplikasi berjalan tanpa internet; Import AI bersifat opsional dan selalu menyediakan jalur alternatif (**Import CSV** atau input manual).
- **Zero-friction untuk pengelola** — pengguna cukup memilih file `.xlsx`, `.xls`, atau `.csv`. Tidak ada input **Sheet / Range**, tidak ada input baris header, dan tidak ada section **Pratinjau Pemetaan Kolom** manual yang membebani pengelola.
- **AI sebagai pemeta, bukan penyimpan** — AI hanya menghasilkan usulan struktur pemetaan (*mapping specification*). Seluruh pembacaan baris penuh, normalisasi, validasi, dan penyimpanan dilakukan **100% lokal di perangkat**.
- **Human-in-the-loop** — tidak ada data yang ditulis ke database sebelum pengelola melihat ringkasan pratinjau dan menekan tombol konfirmasi.
- **Mode Gabung (Merge)** — onboarding hanya menambah data baru dan menangani data yang cocok (lewati/perbarui setelah konfirmasi). Restore penuh tetap hanya melalui backup CSV.

### 2. Alur Pengguna End-to-End

```mermaid
flowchart TD
    A["Dashboard Empty State / Menu Export-Import"] --> B["Layar Pengantar & Persetujuan"]
    B -->|"Tidak setuju / Offline"| C["Fallback: Import CSV / Tambah Manual"]
    B -->|"Setuju & Pilih File"| D["Baca & Sanitasi File Lokal"]
    D --> E{"Format & Ukuran Valid?"}
    E -->|"Tidak"| F["Pesan Error Ramah + Coba File Lain"]
    E -->|"Ya"| G["Deteksi Header & Masking Sample Lokal"]
    G --> H["Kirim Ringkasan Struktur ke kilo.ai"]
    H -->|"Gagal / Timeout"| I["Fallback ke duck.ai"]
    I -->|"Gagal / Timeout"| C
    H -->|"Sukses JSON"| J["Validasi Skema Output AI"]
    I -->|"Sukses JSON"| J
    J -->|"Tidak Valid"| C
    J -->|"Valid"| K["Transformasi, Normalisasi & Deteksi Duplikat Lokal"]
    K --> L["Layar Pratinjau Hasil & Koreksi Cepat"]
    L -->|"Batal"| M["Selesai (Database Tidak Berubah)"]
    L -->|"Konfirmasi Import"| N["Simpan dalam 1 Transaksi Room"]
    N --> O{"Berhasil?"}
    O -->|"Gagal"| P["Rollback Penuh + Laporan Error"]
    O -->|"Berhasil"| Q["Ringkasan Hasil + Hitung Ulang Dashboard"]
```

#### Tahapan Layar yang Disarankan

1. **Layar Pengantar & Persetujuan (Onboarding)**
   - Jelaskan dengan bahasa sederhana:
     - Data dari Excel/CSV lama bisa dipindahkan tanpa mengetik ulang.
     - Format didukung: `.xlsx`, `.xls`, `.csv`.
     - Fitur ini **opsional** dan **membutuhkan internet**.
     - Hanya ringkasan struktur tabel (bukan seluruh isi data pribadi) yang dikirim ke layanan bantu AI **setelah pengguna menyetujui**.
     - Pengguna tetap meninjau hasil sebelum data disimpan.
   - Jangan menampilkan istilah teknis seperti nama penyedia (`kilo.ai`/`duck.ai`), `sheet`, `range`, `JSON`, atau `pemetaan kolom` pada copy utama UI.
   - Sediakan tombol **Pilih File** (setelah checkbox/persetujuan dicentang) dan tautan alternatif **Gunakan Import CSV** atau **Tambah Manual**.

2. **Layar Proses (Progress Bertahap)**
   - Tampilkan status yang informatif (tanpa istilah teknis):
     - *Membaca file…*
     - *Memeriksa susunan kolom…*
     - *Menyiapkan pratinjau data…*
   - Sediakan tombol **Batalkan** yang benar-benar menghentikan request jaringan dan membersihkan file sementara.
   - Jika perangkat sedang offline saat membuka fitur, tampilkan banner offline dan langsung nonaktifkan tombol kirim AI (tidak ada request yang menggantung).

3. **Layar Pratinjau Hasil** (detail di bagian 7).

4. **Layar Ringkasan Selesai**
   - Jumlah data **Berhasil Ditambahkan**, **Diperbarui**, **Dilewati (Duplikat)**, dan **Gagal/Tidak Diimpor** per entitas.
   - Tombol **Unduh Laporan Error (CSV)** jika ada baris yang gagal atau dilewati.
   - Tombol **Lihat Dashboard** yang otomatis memicu hitung ulang indikator dashboard.

### 3. Peningkatan Kritis: Privasi & Minimisasi Data (*Schema-Only + Sample Masking*)

> [!IMPORTANT]
> Saat ini dokumentasi (`README.md` bagian 6.10) menyebut file terpilih dikirim ke layanan AI publik tanpa API key (`kilo.ai`, fallback `duck.ai`). Mengirim **seluruh file spreadsheet** yang berisi nama murid, nomor WhatsApp, alamat rumah, dan nomor rekening tutor memiliki risiko privasi tinggi, lambat, dan rawan melewati batas token.

**Saran pendekatan:**

Gunakan pola **Schema-Only + Sample Masking**:

1. **Jangan kirim seluruh baris** ke layanan AI.
2. Dari pembacaan lokal, kirim hanya:
   - Daftar nama sheet yang terisi.
   - Kandidat baris header pada tiap sheet.
   - Tipe data terdeteksi per kolom (teks, angka, tanggal, jam, telepon, rupiah).
   - **3–5 baris contoh** yang nilai sensitifnya sudah disamarkan (*masked*) secara lokal:
     - Nama → `Nama_1`, `Nama_2` atau tetap pola huruf awal (`A*** P***`).
     - Nomor telepon/WA → `0812XXXXXX01`.
     - Rekening bank → `1234XXXXXX90`.
     - Alamat → `Jl. *** No. **`.
     - Nilai non-sensitif seperti `SD`, `SMP`, `SMA`, `Matematika`, `15:30`, `Rp150.000`, `Aktif` boleh tetap utuh karena sangat membantu AI mengenali makna kolom.
3. AI hanya mengembalikan **Mapping JSON** (sheet mana → entitas apa, kolom ke-berapa → field mana, format tanggal/angka).
4. Aplikasi menjalankan transformasi seluruh baris (puluhan hingga ribuan baris) **secara lokal di Android**.

**Manfaat langsung:**

- Risiko kebocoran PII ke layanan AI publik jauh lebih kecil.
- Payload HTTP sangat kecil (beberapa KB saja), cepat di jaringan seluler lambat.
- Tidak ada batas jumlah baris file (10 baris maupun 5.000 baris memakai ukuran prompt yang hampir sama).
- Lebih tahan terhadap halusinasi AI karena AI tidak pernah "mengarang" atau memotong baris murid.

### 4. Arsitektur Pipeline Import

| Tahap | Lokasi | Tugas Utama |
|---|---|---|
| 1. Pra-baca & Sanitasi | Lokal (Apache POI / CSV parser) | Buka file via SAF, cek batas ukuran, tangani encoding & delimiter, sanitasi formula injection (`=`, `+`, `-`, `@`, tab, CR). |
| 2. Heuristik Struktur | Lokal | Buang baris/kolom kosong, deteksi *merged cells* (isi ulang nilai ke sel anak jika itu grup data), deteksi baris header (baris pertama dengan kepadatan teks unik tertinggi). |
| 3. AI Mapping | Online (opsional) | Kirim metadata struktur + sample masked ke `kilo.ai` (timeout mis. 15–20 detik), fallback ke `duck.ai` bila gagal/timeout/JSON rusak. |
| 4. Validasi Output AI | Lokal | Validasi JSON terhadap *allowlist* entitas dan field Lespri. Buang field asing yang dikarang AI. Pastikan index kolom valid. |
| 5. Normalisasi & Transformasi | Lokal | Konversi seluruh baris ke objek domain Lespri (jenjang, mapel, tanggal, jam, rupiah, telepon, status). |
| 6. Deteksi Duplikat & Relasi | Lokal (query Room) | Cocokkan data dengan isi database lokal saat ini dan antar baris dalam file yang sama. |
| 7. Preview & Koreksi Cepat | Lokal (UI Compose) | Tampilkan ringkasan, peringatan, konflik duplikat, dan baris gagal untuk ditinjau pengelola. |
| 8. Commit Transaksional | Lokal (Room `@Transaction`) | Simpan sesuai urutan dependensi foreign key. Gagal fatal → rollback penuh. |

#### Detail Penting Tahap 1 (Pra-baca Lokal)

- **Batas aman file**: misalnya maks. `10 MB` atau `10.000` baris per sheet agar tidak menyebabkan OOM di ponsel Android kelas menengah.
- **CSV Indonesia**: dukung delimiter koma (`,`), titik koma (`;` — sangat sering dipakai Excel locale Indonesia), dan tab (`\t`), serta encoding `UTF-8` (dengan/tanpa BOM) dan `ISO-8859-1`/`Windows-1252`.
- **Sanitasi Formula Injection**: awalan berbahaya (`=`, `+`, `-`, `@`, `\t`, `\r`) pada nilai teks di-strip atau di-prefix tanda petik tunggal saat diproses/diekspor ke laporan error, tetapi tetap hati-hati agar **nomor telepon `+62...`** dan **angka negatif** pada transaksi tidak rusak. Bedakan antara kolom telepon/angka dan kolom teks bebas.
- **Merged Cells**: spreadsheet jadwal bimbel sering menggabungkan sel nama murid atau hari untuk beberapa baris. Saat membaca lokal, terapkan *unmerge & fill-down* untuk kolom yang jelas merupakan pengelompokan baris.
- **Hitung ulang nilai formula**: untuk `.xlsx`/`.xls`, baca *cached formula result* (bukan string rumus `=SUM(...)`).

### 5. Kontrak JSON & Prompt AI

Karena penyedia AI publik tanpa API key terkadang membalas dengan teks pengantar atau blok markdown (` ```json ... ``` `), parser harus:

1. Mengekstrak blok JSON pertama yang valid dari respons.
2. Memvalidasi struktur dengan *strict parser* dan **allowlist**.
3. Menolak mapping bila `confidence` rendah atau field wajib minimum tidak terpetakan sama sekali (arahkan ke fallback).

#### Contoh Format Output JSON yang Diharapkan dari AI

```json
{
  "mappings": [
    {
      "sheet_index": 0,
      "sheet_name": "Data Murid",
      "header_row": 2,
      "data_start_row": 3,
      "target_entity": "murid",
      "confidence": 0.92,
      "columns": {
        "nama": { "col_index": 1, "header": "Nama Siswa" },
        "jenjang": { "col_index": 2, "header": "Jenjang" },
        "kelas": { "col_index": 3, "header": "Kelas" },
        "telepon": { "col_index": 4, "header": "No WA Ortu" },
        "alamat": { "col_index": 5, "header": "Alamat Rumah" },
        "catatan": { "col_index": 6, "header": "Keterangan" }
      },
      "notes": ["Kolom status tidak ditemukan; gunakan default Aktif"]
    }
  ],
  "warnings": []
}
```

**Allowlist `target_entity`:**
- `murid`
- `tutor`
- `mata_pelajaran`
- `kompetensi_tutor`
- `ketersediaan_tutor`
- `jadwal`
- `presensi`
- `tagihan`
- `pembayaran_tagihan`
- `pembayaran_honor`
- `ignore` (untuk sheet rekap/catatan/cover/grafik yang tidak perlu diimpor)

Jika satu sheet ternyata berisi **data gabungan** (mis. satu tabel berisi Murid + Tutor + Mapel + Jadwal + Tarif sekaligus — sangat umum di bimbel rumahan!), dukung konsep *multi-entity mapping* dari satu sheet: ekstrak master unik (`murid`, `tutor`, `mata_pelajaran`) terlebih dahulu, lalu buat `jadwal` yang merujuk ke ID hasil ekstraksi tersebut.

### 6. Aturan Normalisasi & Edge Cases Spesifik Lespri

| Field / Konsep | Variasi Umum di Spreadsheet | Aturan Normalisasi Lokal |
|---|---|---|
| **Jenjang** | `sd`, `SD`, `Kelas 5 SD`, `VII SMP`, `10 SMA`, `MI`, `MTs`, `MA` | Petakan ke seeder `SD`, `SMP`, `SMA`. Bila mengandung `SD`/`Kelas 1–6` → `SD`; `SMP`/`7–9` → `SMP`; `SMA`/`10–12` → `SMA`. Nilai tak dikenal (mis. `TK`, `Umum`) dibiarkan kosong dengan peringatan ringan. |
| **Kelas** | `5`, `Kelas 5`, `V`, `8A`, `XI IPA` | Trim spasi. Jika satu kolom berisi `5 SD`, pecah otomatis: jenjang = `SD`, kelas = `5`. |
| **Mata Pelajaran** | `mtk`, `MTK`, `Matematika`, `B. Inggris`, `matematika ` | Normalisasi spasi & kapitalisasi (case-insensitive matching). Deteksi nama mirip (mis. `B. Ing` vs `Bahasa Inggris`) untuk mencegah duplikat mapel. Ingat: `MataPelajaran` tidak punya `jenjang`, `status`, atau `deleted_at`. |
| **Telepon / WA** | `0812-3456-7890`, `+62 812 3456 7890`, `62812...`, `8123456789` (angka Excel hilang nol depan) | Hapus spasi/strip/tanda kurung. Jika dimulai `8` dan panjang 9–12 digit → tambahkan `0` depan atau normalisasi seragam. Pertahankan validasi agar tautan `wa.me` valid. |
| **Rupiah (Tarif/Honor/Bayar)** | `Rp 150.000`, `150.000`, `150,000`, `150000`, `150k`, `150rb` | Konversi ke integer tanpa desimal (`150000`). Jika ada desimal `.00` di akhir, potong. Tolak nilai negatif kecuali konteks pembayaran koreksi eksplisit. |
| **Tanggal** | `19/12/2026`, `19-12-26`, `2026-12-19`, `19 Des 2026`, Excel serial date (`46375`) | Konversi ke ISO 8601 (`YYYY-MM-DD`). Utamakan urutan `DD/MM/YYYY` (locale Indonesia) kecuali angka kedua > 12. |
| **Jam** | `15:30`, `15.30`, `3:30 PM`, `15:30 - 17:00` | Pisahkan rentang jam menjadi `jam_mulai` dan `jam_selesai` (`HH:mm`). Pastikan `jam_selesai > jam_mulai`. |
| **Status** | `Aktif`, `active`, `1`, `Nonaktif`, `Tidak aktif`, `Berhenti`, `Cuti` | Petakan hanya ke `Aktif` atau `Nonaktif`. Status kosong → default `Aktif`. Nilai asing (mis. `Prospek`/`Batal`) diberi peringatan dan default `Nonaktif`/`Aktif` sesuai pilihan user (jangan diam-diam gagal seluruh file). |
| **Jadwal Berulang (pola mingguan)** | `"Senin & Rabu 16:00"`, `"Tiap Selasa"`, `"Selasa 16:00–17:00"` | Model data Lespri: Jadwal adalah **pola rutin mingguan** (`hari`, `jam_mulai`, `jam_selesai`) tanpa tanggal. Pecah ekspresi hari menjadi satu baris `Jadwal` per hari (mis. `"Senin & Rabu 16:00"` → jadwal Senin dan Rabu dengan jam sama) dan perlakukan jam sebagai rentang; bila jam selesai tidak tersedia/ambigu atau frekuensi bukan mingguan (mis. bulanan/dua mingguan/tanggal tertentu), tandai baris **Perlu Cek** dengan penjelasan. |
| **Ketersediaan & Bentrok Jadwal** | Jadwal historis/lama dengan tutor yang belum punya slot ketersediaan | Saat onboarding jadwal, beri peringatan bila tutor belum memiliki slot `KetersediaanTutor` atau bila ada jadwal bentrok, tanpa menghancurkan keseluruhan proses impor (bedakan *hard error* vs *warning*). |
| **Satu Presensi = Satu Tagihan / Honor** | Spreadsheet mencampur rekap tagihan & cicilan | Hanya buat `Tagihan` / `PembayaranHonor` jika relasi ke **record Presensi** (`presensi_id`) jelas. Satu record Presensi hanya boleh ditagih sekali dan dibayar honor sekali; jika relasi tidak lengkap, impor master data, jadwal, dan Presensi saja, lalu beri catatan di ringkasan. |

### 7. Desain Layar Pratinjau & Koreksi Cepat

Sesuai aturan di [README.md](README.md), layar pratinjau **tidak** menampilkan:
- Field **Sheet / Range**
- Input baris header
- Section **Pratinjau Pemetaan Kolom**

Yang **sebaiknya** ditampilkan:

1. **Ringkasan Atas (Cards)**
   - Jumlah entitas terdeteksi beserta angka: *Siap diimpor*, *Duplikat*, *Perlu dicek*, *Gagal*.
2. **Penanganan Duplikat (Global & Per Baris)**
   - Deteksi duplikat **Murid** dan **Tutor**:
     - Cocok persis: nama (case-insensitive, trim) + telepon.
     - Cocok mirip: nama sama persis (telepon kosong/beda) atau telepon sama persis (nama beda).
   - Pilihan global sederhana:
     - **Lewati yang sudah ada** (default aman)
     - **Perbarui data kosong/terbaru**
     - **Tinjau satu per satu**
3. **Tab Filter Baris**
   - `Semua` | `Siap` | `Duplikat` | `Gagal`
   - Setiap kartu baris menampilkan: entitas, nama/ringkasan utama, badge status, dan **alasan spesifik** dalam bahasa Indonesia yang ramah (mis. *"Nomor WA tidak lengkap"*, *"Jam selesai lebih awal dari jam mulai"*, *"Jenjang 'TK' belum tersedia — akan dikosongkan"*).
4. **Koreksi Cepat Inline (Bottom Sheet)**
   - Pengguna dapat mengetuk baris **Gagal** atau **Perlu dicek** untuk memperbaiki 1–2 field yang salah langsung di layar pratinjau tanpa mengedit Excel lalu upload ulang.
5. **Mode Lanjut Parsial**
   - Jika ada 95 baris valid dan 5 baris gagal, pengguna dapat memilih **Impor 95 baris yang siap** (5 baris gagal dicatat dalam laporan error CSV) atau **Batal**.

### 8. Urutan Insert Transaksional (Room / SQLite)

Agar integritas *foreign key* selalu terjaga dalam satu `@Transaction`:

1. `MataPelajaran` (match existing case-insensitive atau insert baru)
2. `Murid` (resolve `jenjang_id` dari seeder `SD`/`SMP`/`SMA`)
3. `Tutor`
4. `KompetensiTutor` (butuh `tutor_id`, `mapel_id`, `jenjang_id`)
5. `KetersediaanTutor` (butuh `tutor_id`)
6. `Jadwal` (butuh `murid_id`, `mapel_id`, optional `tutor_id`)
7. `Presensi` (butuh `jadwal_id`; wajib `tanggal` sesi dan unik `(jadwal_id, tanggal)`; snapshot murid/mapel/tutor/tarif/honor)
8. `Tagihan` & `DetailTagihan` (butuh `murid_id`, `presensi_id`; cek Presensi belum pernah ditagih)
9. `PembayaranTagihan` (butuh `tagihan_id`)
10. `PembayaranHonor` & `DetailPembayaranHonor` (butuh `tutor_id`, `presensi_id`; cek Presensi belum pernah dibayar honor)

Aturan keamanan transaksi:
- **Idempotensi**: simpan fingerprint/pengecekan duplikat saat mode **Gabung** agar mengimpor file yang sama dua kali tidak menggandakan record.
- **ID Generator**: gunakan format standar Lespri (`SIS-xxxx` untuk murid, `TUT-xxxx`, `INV-YYYY-xxxx`) dengan counter yang dihitung ulang dari database saat transaksi berjalan.
- **Rollback**: jika terjadi exception tak terduga (mis. storage penuh), seluruh transaksi dibatalkan dan database tetap pada kondisi sebelum impor.
- **Post-import**: jalankan penyegaran ulang query/state Dashboard agar angka *perlu ditindaklanjuti* dan peringatan langsung akurat.

### 9. Fallback, Timeout & Keamanan Operasional

| Skenario | Perilaku yang Disarankan |
|---|---|
| Perangkat offline | Deteksi `ConnectivityManager` sebelum memilih/mengirim file. Tampilkan pesan jelas + CTA ke **Import CSV** atau **Tambah Manual**. |
| `kilo.ai` lambat / 429 / 5xx | Timeout per request (mis. 15–20 detik). Otomatis beralih ke `duck.ai` tanpa popup error yang menakutkan. |
| `duck.ai` juga gagal / respons bukan JSON | Tampilkan pesan bahwa layanan bantu otomatis sedang tidak tersedia, lalu tawarkan **Import CSV** (sertakan tombol *Unduh Contoh Template CSV*) atau input manual. |
| Pengguna membatalkan di tengah proses | Cancel coroutine/HTTP call, hapus file cache sementara, tidak mengubah database. |
| File korup / terenkripsi password | Deteksi saat pra-baca lokal, tampilkan pesan ramah (mis. *"File terkunci password. Hapus password di Excel lalu coba lagi."*). |
| Rate limit / perubahan API publik | Pisahkan adapter provider (`AiMappingProvider` interface) agar endpoint, header, dan parser `kilo.ai`/`duck.ai` mudah diperbarui tanpa mengubah logika UI maupun database. |

### 10. Ketidakselarasan Dokumentasi yang Perlu Dirapikan

Saat menelaah dokumen yang ada, ditemukan beberapa perbedaan kecil yang sebaiknya diselaraskan sebelum implementasi:

1. **Pratinjau Pemetaan Kolom**:
   - [README.md](README.md) menegaskan **tidak ada** section **Pratinjau Pemetaan Kolom**, **Sheet / Range**, atau nama penyedia teknis di UI.
   - `README.md` sudah konsisten; tidak ada dokumen navigasi terpisah lagi.
2. **Data yang Dikirim ke AI**:
   - [README.md](README.md) menulis *"isi file yang dipilih dikirim"*. → **Saran:** perbarui menjadi *"ringkasan struktur kolom dan beberapa contoh baris yang sudah disamarkan"* sesuai strategi *Schema-Only + Sample Masking* pada bagian 3.
3. **Opsi Pemetaan Manual saat Offline/AI Gagal**:
   - [TEST_CASES.md](TEST_CASES.md) (`AI-07`) menyebut *"Ada opsi pemetaan manual atau arahkan ke CSV"*, sedangkan `README.md` tidak merencanakan UI pemetaan manual. → **Saran:** selaraskan `AI-07` ke fallback **Import CSV** (dengan template siap unduh) atau **input manual**.

### 11. Prioritas Implementasi Bertahap

| Fase | Cakupan | Nilai Bisnis |
|---|---|---|
| **Fase 1 (MVP Inti)** | Master data (`murid`, `tutor`, `mata_pelajaran`) + `schema-only + sample masking` + `kilo.ai → duck.ai` + deteksi duplikat nama/telepon + pratinjau & koreksi cepat + fallback template CSV. | Mengatasi hambatan onboarding terbesar dengan risiko paling kecil. |
| **Fase 2 (Operasional)** | Import `kompetensi_tutor`, `ketersediaan_tutor`, dan `jadwal` (termasuk ekstraksi dari 1 sheet gabungan, unmerge sel, normalisasi jam & rupiah). | Memindahkan operasional berjalan dari spreadsheet ke Lespri dalam sekali jalan. |
| **Fase 3 (Keuangan & Presensi)** | Import `presensi`, `tagihan`, `pembayaran_tagihan`, dan `pembayaran_honor` untuk bimbel yang ingin membawa histori lengkap. | Melengkapi histori keuangan bila diperlukan (berisiko paling tinggi secara relasi, sehingga layak di fase akhir). |

### 12. Saran Tambahan Test Cases (Melengkapi `AI-01`…`AI-20`)

Tambahkan skenario berikut pada [TEST_CASES.md](TEST_CASES.md):

| ID | Skenario | Expected | Prioritas |
|---|---|---|---|
| AI-21 | Masking PII sebelum kirim ke AI | Inspect payload HTTP keluar: tidak mengandung nomor telepon/rekening/alamat lengkap dan tidak mengirim seluruh baris. | P0 |
| AI-22 | CSV delimiter titik koma (`;`) & encoding BOM | File CSV ekspor Excel Indonesia terbaca benar tanpa kolom menyatu. | P0 |
| AI-23 | Excel serial date & format jam titik (`15.30`) | Tanggal terkonversi ke ISO `YYYY-MM-DD`; jam menjadi `15:30`. | P1 |
| AI-24 | Respons AI terbungkus markdown / field asing | Parser mengekstrak JSON valid dan membuang field di luar allowlist tanpa crash. | P0 |
| AI-25 | Merged cells pada Excel | Nilai grup yang di-merge terisi konsisten ke baris di bawahnya. | P1 |
| AI-26 | Jadwal berulang teks bebas (`Senin & Rabu 16:00` / `Tiap Selasa`) | Ekspresi pola mingguan dipecah menjadi satu `Jadwal` per hari (tanpa tanggal); jam selesai/frekuensi ambigu ditandai *Perlu cek*; tidak membuat data jadwal rusak. | P1 |
| AI-27 | File terproteksi password | Ditolak saat pra-baca lokal dengan pesan ramah; tidak dikirim ke AI. | P1 |
| AI-28 | Template CSV fallback | Saat kedua provider gagal/offline, pengguna dapat mengunduh template CSV contoh lalu mengimpor lewat jalur CSV. | P1 |
| AI-29 | Telepon `+62` tidak rusak oleh sanitasi formula | Nomor `+62812...` tetap valid sebagai nomor WhatsApp dan tidak dianggap formula berbahaya. | P0 |
| AI-30 | Import ulang parsial setelah koreksi | Pengguna memperbaiki baris gagal di pratinjau lalu menyimpan; seluruh baris terpilih masuk dalam satu transaksi tanpa duplikat. | P1 |

---

## Bagian C — Fitur dan Keputusan Terbuka dari README.md

Bagian ini merangkum fitur yang semula disebut di [README.md](README.md) tetapi detailnya belum final. **Per 22 Desember 2026 seluruh butir sudah diputuskan** dan dipindahkan ke README/TEST_CASES/FAQ; tabel dipertahankan sebagai riwayat.

| # | Fitur / topik | Yang tertulis di README.md sekarang | Keputusan |
|---|---|---|---|
| C1 | **Data yang dikirim ke AI pada Import Excel** | Import Excel AI | **Tidak dikerjakan** pada cakupan saat ini; tidak ada menu, layar, atau alur import AI. |
| C2 | **Fallback saat AI gagal / offline pada Import Excel** | Import Excel AI | **Tidak berlaku** karena Import Excel AI tidak dikerjakan; fallback CSV/manual tetap ada untuk Import CSV. |
| C3 | **Cakupan entitas Import Excel** | Import Excel AI | **Tidak berlaku**; Import Excel AI tidak dikerjakan. |
| C4 | **Pengarsipan periode tertutup (Tutup & Arsip Periode)** | README 6.12 hanya punya **Reset Data** | **Ditunda/tidak dikerjakan**; MVP memakai Reset Data + export/import CSV. |
| C5 | **Koreksi pembayaran honor tutor** | **Diputuskan: dibuat seperti pembayaran koreksi tagihan** (record `PembayaranHonorKoreksi` baru, bukan hapus). `README.md` 6.9, 6.13, 7.6, 8.1–8.4, 9, 12, dan 14; `TEST_CASES.md` HON-28–HON-35; `FAQ.md` 10.5–10.11; `wireframe.html` layar `honor-koreksi`. | Sudah tidak terbuka. Record asli dan `DetailPembayaranHonor` tetap; sesi tetap dianggap sudah dibayar; total dan selisih bayar honor dihitung ulang dari pembayaran beserta koreksinya. |
| C6 | **Detail lain Import Excel** | Import Excel AI | **Tidak dikerjakan**; saran Bagian B disimpan sebagai arsip. |

**Keputusan review 22 Desember 2026 (sudah dipindahkan ke README/TEST_CASES/FAQ):**

- Migrasi saat update menjaga data: backup programatis sebelum migrasi dan restore otomatis bila migrasi gagal.
- Aplikasi hanya dipakai pada satu ponsel; pembayaran simultan dari dua perangkat tidak mungkin; double-tap dicegah.
- Penyimpanan penuh cukup menampilkan error; operasi dibatalkan tanpa file parsial, tanpa solusi otomatis lain.
- Murid Nonaktif tidak muncul di dropdown pembuatan jadwal dan tidak dapat dibuatkan jadwal baru.
- Tutor Nonaktif melepas (deassign) semua jadwalnya: `tutor_id` dikosongkan, status jadwal tidak berubah.
- Jadwal Nonaktif: tombol isi presensi disabled; jadwal dan Presensi lampau tetap tampil di riwayat murid dan tutor.
- Telepon tidak valid boleh disimpan; aksi WhatsApp dinonaktifkan.
- Import Excel berbantuan AI tidak dikerjakan pada cakupan saat ini.
- ID siswa memakai prefix `SIS`, bukan `MUR`.
- Sesi honor 0 boleh dibayar (Rp0) untuk menandai sesi sudah dibayar.
- Tanggal bayar bebas (lampau/hari ini/akan datang) untuk tagihan dan honor.
- Reset database kosong langsung dijalankan tanpa konfirmasi.
- Aksesibilitas dan performa masuk README 13; tablet/landscape tidak termasuk cakupan.
- SQL injection di luar cakupan dan diabaikan.

**Sudah diputuskan (bukan bahan diskusi):**

- Paket les prabayar tidak dipakai; penagihan dari sesi terlaksana (lihat Catatan di `README.md`).
- Menu Keuangan tidak menampilkan laporan laba-rugi, grafik, atau rekap periode.
- Tidak ada diskon, jatuh tempo, jenis tagihan, atau tagihan manual.
- Pembayaran tagihan murid yang sudah tercatat tidak dapat dihapus; koreksi lewat **pembayaran koreksi**.
- Pembayaran honor tutor yang sudah tercatat tidak dapat dihapus; koreksi salah input nominal lewat **pembayaran koreksi honor** (`PembayaranHonorKoreksi`) tanpa mengubah status sesi sudah dibayar.
- Tidak ada login/akun admin, tidak ada server, dan fitur inti berjalan offline.
- Menu overflow berurutan: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Bantuan**, **FAQ**, **Pengaturan**.
- **FAQ** adalah item menu overflow **⋮ → FAQ** untuk membaca Pusat Bantuan di perangkat tanpa internet; Bantuan tetap menjawab dari dokumen yang sama.

---

## Dokumen Terkait

- [README.md](README.md) — acuan utama rencana produk.
- [FAQ.md](FAQ.md) — Pusat Bantuan pengguna.
- [TEST_CASES.md](TEST_CASES.md) — test case, risiko, dan wayout.
- [wireframe.html](wireframe.html) — wireframe low-fidelity.
