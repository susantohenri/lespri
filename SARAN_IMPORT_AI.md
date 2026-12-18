# Saran Detail Fitur Import Excel/CSV Berbantuan AI — lespri

Dokumen ini berisi saran desain produk, alur UX, arsitektur teknis, privasi, normalisasi data, serta daftar *edge case* untuk memperjelas dan memperkuat fitur **Import Excel (AI)** pada aplikasi **lespri**. Acuan utama tetap [README.md](README.md), [INPUT_FIELDS.md](INPUT_FIELDS.md), [USER_JOURNEY.md](USER_JOURNEY.md), [NAVIGATION.md](NAVIGATION.md), dan [TEST_CASES.md](TEST_CASES.md).

---

## 1. Tujuan & Prinsip Desain

Fitur **Import Excel (AI)** adalah jalur **onboarding** bagi pengelola les privat/bimbel yang sebelumnya mencatat data di spreadsheet (Excel/Google Sheets/CSV). Fitur ini **bukan** pengganti mekanisme backup/restore CSV.

Prinsip yang harus dijaga:

- **Offline-first tetap utuh** — fitur inti aplikasi berjalan tanpa internet; Import AI bersifat opsional dan selalu menyediakan jalur alternatif (**Import CSV** atau input manual).
- **Zero-friction untuk pengelola** — pengguna cukup memilih file `.xlsx`, `.xls`, atau `.csv`. Tidak ada input **Sheet / Range**, tidak ada input baris header, dan tidak ada section **Pratinjau Pemetaan Kolom** manual yang membebani pengelola.
- **AI sebagai pemeta, bukan penyimpan** — AI hanya menghasilkan usulan struktur pemetaan (*mapping specification*). Seluruh pembacaan baris penuh, normalisasi, validasi, dan penyimpanan dilakukan **100% lokal di perangkat**.
- **Human-in-the-loop** — tidak ada data yang ditulis ke database sebelum pengelola melihat ringkasan pratinjau dan menekan tombol konfirmasi.
- **Mode Gabung (Merge)** — onboarding hanya menambah data baru dan menangani data yang cocok (lewati/perbarui setelah konfirmasi). Restore penuh tetap hanya melalui backup CSV.

---

## 2. Alur Pengguna End-to-End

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

### Tahapan Layar yang Disarankan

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

3. **Layar Pratinjau Hasil** (detail di Bagian 7).

4. **Layar Ringkasan Selesai**
   - Jumlah data **Berhasil Ditambahkan**, **Diperbarui**, **Dilewati (Duplikat)**, dan **Gagal/Tidak Diimpor** per entitas.
   - Tombol **Unduh Laporan Error (CSV)** jika ada baris yang gagal atau dilewati.
   - Tombol **Lihat Dashboard** yang otomatis memicu hitung ulang indikator dashboard.

---

## 3. Peningkatan Kritis: Privasi & Minimisasi Data (*Schema-Only + Sample Masking*)

> [!IMPORTANT]
> Saat ini dokumentasi menyebut file terpilih dikirim ke layanan AI publik tanpa API key (`kilo.ai`, fallback `duck.ai`). Mengirim **seluruh file spreadsheet** yang berisi nama murid, nomor WhatsApp, alamat rumah, dan nomor rekening tutor memiliki risiko privasi tinggi, lambat, dan rawan melewati batas token.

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

---

## 4. Arsitektur Pipeline Import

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

### Detail Penting Tahap 1 (Pra-baca Lokal)

- **Batas aman file**: misalnya maks. `10 MB` atau `10.000` baris per sheet agar tidak menyebabkan OOM di ponsel Android kelas menengah.
- **CSV Indonesia**: dukung delimiter koma (`,`), titik koma (`;` — sangat sering dipakai Excel locale Indonesia), dan tab (`\t`), serta encoding `UTF-8` (dengan/tanpa BOM) dan `ISO-8859-1`/`Windows-1252`.
- **Sanitasi Formula Injection**: awalan berbahaya (`=`, `+`, `-`, `@`, `\t`, `\r`) pada nilai teks di-strip atau di-prefix tanda petik tunggal saat diproses/diekspor ke laporan error, tetapi tetap hati-hati agar **nomor telepon `+62...`** dan **angka negatif** pada transaksi tidak rusak. Bedakan antara kolom telepon/angka dan kolom teks bebas.
- **Merged Cells**: spreadsheet jadwal bimbel sering menggabungkan sel nama murid atau hari untuk beberapa baris. Saat membaca lokal, terapkan *unmerge & fill-down* untuk kolom yang jelas merupakan pengelompokan baris.
- **Hitung ulang nilai formula**: untuk `.xlsx`/`.xls`, baca *cached formula result* (bukan string rumus `=SUM(...)`).

---

## 5. Kontrak JSON & Prompt AI

Karena penyedia AI publik tanpa API key terkadang membalas dengan teks pengantar atau blok markdown (` ```json ... ``` `), parser harus:

1. Mengekstrak blok JSON pertama yang valid dari respons.
2. Memvalidasi struktur dengan *strict parser* dan **allowlist**.
3. Menolak mapping bila `confidence` rendah atau field wajib minimum tidak terpetakan sama sekali (arahkan ke fallback).

### Contoh Format Output JSON yang Diharapkan dari AI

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

---

## 6. Aturan Normalisasi & Edge Cases Spesifik Lespri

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
| **Jadwal Berulang** | `"Senin & Rabu 16:00"`, `"Tiap Selasa"` | Model data Lespri: **setiap jadwal adalah satu sesi** (tidak ada jadwal berulang). Tandai baris sebagai **Perlu Cek / Tidak Dapat Diimpor Otomatis** dengan penjelasan jelas. |
| **Ketersediaan & Bentrok Jadwal** | Jadwal historis/lama dengan tutor yang belum punya slot ketersediaan | Saat onboarding jadwal, beri peringatan bila tutor belum memiliki slot `KetersediaanTutor` atau bila ada jadwal bentrok, tanpa menghancurkan keseluruhan proses impor (bedakan *hard error* vs *warning*). |
| **Satu Jadwal = Satu Tagihan / Honor** | Spreadsheet mencampur rekap tagihan & cicilan | Hanya buat `Tagihan` / `PembayaranHonor` jika relasi ke `jadwal` jelas. Jika tidak lengkap, impor master data & jadwal saja, lalu beri catatan di ringkasan. |

---

## 7. Desain Layar Pratinjau & Koreksi Cepat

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

---

## 8. Urutan Insert Transaksional (Room / SQLite)

Agar integritas *foreign key* selalu terjaga dalam satu `@Transaction`:

1. `MataPelajaran` (match existing case-insensitive atau insert baru)
2. `Murid` (resolve `jenjang_id` dari seeder `SD`/`SMP`/`SMA`)
3. `Tutor`
4. `KompetensiTutor` (butuh `tutor_id`, `mapel_id`, `jenjang_id`)
5. `KetersediaanTutor` (butuh `tutor_id`)
6. `Jadwal` (butuh `murid_id`, `mapel_id`, optional `tutor_id`)
7. `Presensi` (butuh `jadwal_id`)
8. `Tagihan` & `DetailTagihan` (butuh `murid_id`, `jadwal_id`; cek belum pernah ditagih)
9. `PembayaranTagihan` (butuh `tagihan_id`)
10. `PembayaranHonor` & `DetailPembayaranHonor` (butuh `tutor_id`, `jadwal_id`; cek belum pernah dibayar)

Aturan keamanan transaksi:
- **Idempotensi**: simpan fingerprint/pengecekan duplikat saat mode **Gabung** agar mengimpor file yang sama dua kali tidak menggandakan record.
- **ID Generator**: gunakan format standar Lespri (`MUR-xxxx`, `TUT-xxxx`, `INV-YYYY-xxxx`) dengan counter yang dihitung ulang dari database saat transaksi berjalan.
- **Rollback**: jika terjadi exception tak terduga (mis. storage penuh), seluruh transaksi dibatalkan dan database tetap pada kondisi sebelum impor.
- **Post-import**: jalankan penyegaran ulang query/state Dashboard agar angka *perlu ditindaklanjuti* dan peringatan langsung akurat.

---

## 9. Fallback, Timeout & Keamanan Operasional

| Skenario | Perilaku yang Disarankan |
|---|---|
| Perangkat offline | Deteksi `ConnectivityManager` sebelum memilih/mengirim file. Tampilkan pesan jelas + CTA ke **Import CSV** atau **Tambah Manual**. |
| `kilo.ai` lambat / 429 / 5xx | Timeout per request (mis. 15–20 detik). Otomatis beralih ke `duck.ai` tanpa popup error yang menakutkan. |
| `duck.ai` juga gagal / respons bukan JSON | Tampilkan pesan bahwa layanan bantu otomatis sedang tidak tersedia, lalu tawarkan **Import CSV** (sertakan tombol *Unduh Contoh Template CSV*) atau input manual. |
| Pengguna membatalkan di tengah proses | Cancel coroutine/HTTP call, hapus file cache sementara, tidak mengubah database. |
| File korup / terenkripsi password | Deteksi saat pra-baca lokal, tampilkan pesan ramah (mis. *"File terkunci password. Hapus password di Excel lalu coba lagi."*). |
| Rate limit / perubahan API publik | Pisahkan adapter provider (`AiMappingProvider` interface) agar endpoint, header, dan parser `kilo.ai`/`duck.ai` mudah diperbarui tanpa mengubah logika UI maupun database. |

---

## 10. Ketidakselarasan Dokumentasi yang Perlu Dirapikan

Saat menelaah dokumen yang ada, ditemukan beberapa perbedaan kecil yang sebaiknya diselaraskan sebelum implementasi:

1. **Pratinjau Pemetaan Kolom**:
   - [README.md](README.md) & [USER_JOURNEY.md](USER_JOURNEY.md) menegaskan **tidak ada** section **Pratinjau Pemetaan Kolom**, **Sheet / Range**, atau nama penyedia teknis di UI.
   - [NAVIGATION.md](NAVIGATION.md) baris 77 masih menulis *"Wajib pratinjau sebelum menyimpan: entitas target, pemetaan kolom, baris valid/gagal..."*. → **Saran:** hapus kata *pemetaan kolom* di `NAVIGATION.md`.
2. **Data yang Dikirim ke AI**:
   - [README.md](README.md) menulis *"isi file yang dipilih dikirim"*. → **Saran:** perbarui menjadi *"ringkasan struktur kolom dan beberapa contoh baris yang sudah disamarkan"* sesuai strategi *Schema-Only + Sample Masking* pada Bagian 3.
3. **Opsi Pemetaan Manual saat Offline/AI Gagal**:
   - [TEST_CASES.md](TEST_CASES.md) (`AI-07`) menyebut *"Ada opsi pemetaan manual atau arahkan ke CSV"*, sedangkan `README.md` tidak merencanakan UI pemetaan manual. → **Saran:** selaraskan `AI-07` ke fallback **Import CSV** (dengan template siap unduh) atau **input manual**.

---

## 11. Prioritas Implementasi Bertahap

| Fase | Cakupan | Nilai Bisnis |
|---|---|---|
| **Fase 1 (MVP Inti)** | Master data (`murid`, `tutor`, `mata_pelajaran`) + `schema-only + sample masking` + `kilo.ai → duck.ai` + deteksi duplikat nama/telepon + pratinjau & koreksi cepat + fallback template CSV. | Mengatasi hambatan onboarding terbesar dengan risiko paling kecil. |
| **Fase 2 (Operasional)** | Import `kompetensi_tutor`, `ketersediaan_tutor`, dan `jadwal` (termasuk ekstraksi dari 1 sheet gabungan, unmerge sel, normalisasi jam & rupiah). | Memindahkan operasional berjalan dari spreadsheet ke Lespri dalam sekali jalan. |
| **Fase 3 (Keuangan & Presensi)** | Import `presensi`, `tagihan`, `pembayaran_tagihan`, dan `pembayaran_honor` untuk bimbel yang ingin membawa histori lengkap. | Melengkapi histori keuangan bila diperlukan (berisiko paling tinggi secara relasi, sehingga layak di fase akhir). |

---

## 12. Saran Tambahan Test Cases (Melengkapi `AI-01`…`AI-20`)

Tambahkan skenario berikut pada [TEST_CASES.md](TEST_CASES.md):

| ID | Skenario | Expected | Prioritas |
|---|---|---|---|
| AI-21 | Masking PII sebelum kirim ke AI | Inspect payload HTTP keluar: tidak mengandung nomor telepon/rekening/alamat lengkap dan tidak mengirim seluruh baris. | P0 |
| AI-22 | CSV delimiter titik koma (`;`) & encoding BOM | File CSV ekspor Excel Indonesia terbaca benar tanpa kolom menyatu. | P0 |
| AI-23 | Excel serial date & format jam titik (`15.30`) | Tanggal terkonversi ke ISO `YYYY-MM-DD`; jam menjadi `15:30`. | P1 |
| AI-24 | Respons AI terbungkus markdown / field asing | Parser mengekstrak JSON valid dan membuang field di luar allowlist tanpa crash. | P0 |
| AI-25 | Merged cells pada Excel | Nilai grup yang di-merge terisi konsisten ke baris di bawahnya. | P1 |
| AI-26 | Jadwal berulang teks bebas (`Senin & Rabu`) | Baris ditandai *Perlu cek / tidak dapat diimpor otomatis*; tidak membuat data jadwal rusak. | P1 |
| AI-27 | File terproteksi password | Ditolak saat pra-baca lokal dengan pesan ramah; tidak dikirim ke AI. | P1 |
| AI-28 | Template CSV fallback | Saat kedua provider gagal/offline, pengguna dapat mengunduh template CSV contoh lalu mengimpor lewat jalur CSV. | P1 |
| AI-29 | Telepon `+62` tidak rusak oleh sanitasi formula | Nomor `+62812...` tetap valid sebagai nomor WhatsApp dan tidak dianggap formula berbahaya. | P0 |
| AI-30 | Import ulang parsial setelah koreksi | Pengguna memperbaiki baris gagal di pratinjau lalu menyimpan; seluruh baris terpilih masuk dalam satu transaksi tanpa duplikat. | P1 |
