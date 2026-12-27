# Planning Fitur Prepaid — Paket Les Prabayar

**Status:** Draft perencanaan — belum diimplementasikan  
**Versi:** 0.1 · **Tanggal:** 26 Desember 2026  
**Acuan produk:** [README.md](README.md), [FAQ.md](FAQ.md)

Dokumen ini merencanakan penambahan **paket les prabayar (prepaid)** ke lespri. Saat ini lespri hanya mendukung **pascabayar**: sesi yang sudah terlaksana (`Presensi`) ditagihkan lewat `Tagihan`. Fitur prepaid menambahkan jalur pembayaran di muka dengan **kuota sesi**, tanpa mengubah alur pascabayar yang sudah berjalan.

---

## 1. Ringkasan Eksekutif

Pengelola dapat menjual **paket les prabayar** kepada murid untuk satu **mata pelajaran**, misalnya *"Matematika 8 sesi — Rp1.200.000"*. Pembayaran paket dicatat di muka; setelah paket **Lunas**, paket aktif dan memiliki **sisa kuota sesi**. Saat presensi sesi disimpan, aplikasi otomatis memakai 1 kuota paket yang eligible (bisa dipilih manual), sehingga sesi tersebut **tidak ditagihkan lagi** sebagai tagihan pascabayar.

Prinsip utama:

1. **Satu sesi ditagih tepat satu kali** — lewat kuota paket **atau** tagihan pascabayar, tidak pernah keduanya.
2. **Pascabayar tetap menjadi default** — murid tanpa paket eligible tetap memakai alur lama tanpa perubahan perilaku.
3. **Honor tutor tidak berubah** — setiap `Presensi` tetap menjadi dasar honor tutor, terlepas dari sesi dibayar lewat paket atau tagihan.
4. **Traceable money** — pembayaran paket, pemakaian kuota, dan pembatalan pemakaian tercatat sebagai record; tidak ada penghapusan diam-diam.

Contoh singkat:

```text
Paket Matematika 8 sesi, harga Rp1.200.000, dibayar Lunas.
  ├─ Presensi 3 Des (Matematika)  → pakai kuota 1 → sisa 7 → tidak masuk tagihan
  ├─ Presensi 5 Des (Matematika)  → pakai kuota 1 → sisa 6 → tidak masuk tagihan
  └─ Presensi 7 Des (Bahasa Inggris) → paket tidak eligible → masuk tagihan pascabayar
```

---

## 2. Tujuan, Non-Tujuan, dan Indikator Keberhasilan

### 2.1 Tujuan

- Mendukung model bisnis agen les yang menjual **paket sesi di muka**.
- Menampilkan sisa kuota paket per murid/mapel secara akurat dan mudah dicek.
- Mencegah sesi yang sudah dicakup paket ikut tertagih lagi di **Buat Tagihan**.
- Menjaga riwayat pembayaran paket, pemakaian kuota, dan koreksi tetap dapat diaudit.
- Tetap kompatibel dengan backup CSV lama, data pascabayar yang sudah ada, dan prinsip offline-first.

### 2.2 Non-tujuan (V1)

- Katalog produk paket, promo/diskon, atau paket lintas mapel.
- Pengakuan pendapatan per sesi (revenue recognition), laporan laba-rugi, atau rekap periode.
- Refund otomatis, pencairan dana, atau pembayaran online.
- Auto-renewal atau penagihan otomatis saat kuota habis.
- Transfer kuota antar murid atau antar paket.
- Multi-perangkat/sinkronisasi cloud.
- Mengubah mekanisme honor tutor atau menghitung ulang tarif jadwal.

### 2.3 Indikator keberhasilan

- Pengelola dapat menjual paket, mencatat pembayaran, dan melihat sisa kuota dalam < 1 menit.
- Tidak ada sesi yang tercatat di paket sekaligus di `DetailTagihan`.
- Backup-import CSV dengan data paket kembali utuh (paket, pembayaran, pemakaian).
- Data pascabayar lama tidak berubah setelah migrasi database.
- Seluruh test case wajib di bagian 12 lulus; test regresi pascabayar tetap hijau.

---

## 3. Istilah

| Istilah | Arti |
|---|---|
| **Paket Les / Paket Prabayar** | Satu penjualan paket kuota sesi untuk satu murid dan satu mata pelajaran. |
| **Kuota sesi** | Jumlah sesi yang dapat dipakai dari paket (mis. 8 sesi). |
| **Pemakaian paket** | Record yang menghubungkan 1 `Presensi` dengan 1 paket dan mengurangi kuota 1 sesi. |
| **Pascabayar** | Alur lama: `Presensi` → `Tagihan` → `PembayaranTagihan`. |
| **Paket eligible** | Paket yang boleh dipakai untuk suatu tanggal sesi: tidak dibatalkan, sudah Lunas, masih bersisa, dan tanggal sesi berada dalam masa berlaku. |
| **Harga paket** | Nominal yang harus dibayar murid untuk paket tersebut. |
| **Sisa kuota** | `jumlahSesi − jumlah pemakaian aktif`. |

---

## 4. Keputusan Desain yang Direkomendasikan

Keputusan berikut menjadi dasar dokumen ini. Bila ada yang perlu diubah, ubah di bagian 15 sebelum implementasi dimulai.

| ID | Keputusan | Alasan |
|---|---|---|
| D-01 | Prepaid **berdampingan** dengan pascabayar, bukan menggantikan. Pascabayar tetap default untuk sesi tanpa paket eligible. | Tidak merusak model bisnis dan data MVP yang sudah berjalan. |
| D-02 | Satu paket terikat pada **satu murid + satu mata pelajaran**. | Harga dan kuota biasanya berbeda per mapel; lebih tepat daripada paket generik per murid, dan lebih fleksibel daripada terikat satu jadwal. |
| D-03 | Kuota paket **baru dapat dipakai setelah status bayar Lunas** (`Σ pembayaran ≥ harga`). | Sesuai makna prabayar: bayar dulu, baru sesi dapat dipakai. Pembayaran sebagian tetap boleh dicatat, tetapi kuota belum aktif. |
| D-04 | Satu `Presensi` mengonsumsi **1 kuota sesi** (1 sesi = 1 kuota). | Sederhana dan cocok dengan model presensi per kemunculan jadwal. |
| D-05 | Tidak ada kolom baru di tabel `presensi`. Relasi pemakaian disimpan di tabel terpisah `pemakaian_paket`. | Meminimalkan risiko migrasi dan menjaga data serta query pascabayar lama. |
| D-06 | Saat presensi disimpan, aplikasi memilih paket eligible secara otomatis dengan urutan **FEFO** (masa berlaku terdekat, lalu paket tertua). Pengguna dapat memilih paket lain atau memilih **Pascabayar**. | Mengurangi langkah input, tetap memberi kontrol saat ada beberapa paket. |
| D-07 | Jika tidak ada paket eligible, presensi **tetap disimpan** dan otomatis menjadi sesi pascabayar. | Presensi tidak boleh terblokir hanya karena kuota habis; pencatatan sesi tetap prioritas. |
| D-08 | Masa berlaku paket **opsional**. Jika diisi, tanggal sesi harus `tanggalBeli ≤ tanggal sesi ≤ berlakuSampai`. | Tidak semua bimbel memakai masa kedaluwarsa; yang memakai bisa mencatatnya. |
| D-09 | Paket memakai entitas pembayaran sendiri (`pembayaran_paket`), **tidak** memakai `Tagihan`/`PembayaranTagihan`. | Menjaga invarian `Tagihan` pascabayar: total dari `Presensi`, `DetailTagihan.presensiId` unik, tanpa item manual. |
| D-10 | Tidak ada penghapusan pembayaran paket; koreksi lewat record baru bernominal negatif, mengikuti aturan pembayaran tagihan. | Jejak audit uang tetap utuh. |
| D-11 | Tidak ada refleksi otomatis pendapatan per sesi. `Presensi.tarifMurid` tetap snapshot jadwal untuk referensi, tetapi sesi berpaket tidak masuk `Tagihan`. | Menghindari perhitungan margin yang menyesatkan dan menjaga lingkup V1. |

---

## 5. Aturan Bisnis

### 5.1 Paket dan Pembayaran

| ID | Aturan |
|---|---|
| BR-PP-01 | Paket dibuat untuk satu murid **Aktif** dan satu mata pelajaran dari data master. Murid nonaktif tidak dapat dibelikan paket baru; paket lama tetap tampil sebagai riwayat. |
| BR-PP-02 | Field wajib paket: murid, mapel, nama paket (default `"{nama_mapel} {jumlahSesi} sesi"`), `jumlahSesi > 0`, `harga > 0`, `tanggalBeli` (default hari ini). Field opsional: `berlakuSampai`, catatan. `berlakuSampai` tidak boleh sebelum `tanggalBeli`. |
| BR-PP-03 | Paket baru berstatus **Belum Lunas** dan belum dapat dipakai. Status bayar diturunkan dari seluruh record `pembayaran_paket`: **Belum Bayar** (belum ada pembayaran), **Sebagian** (`0 < dibayar < harga`), **Lunas** (`dibayar ≥ harga`), memakai logika `Billing` yang sama dengan tagihan. |
| BR-PP-04 | Pembayaran paket mengikuti aturan pembayaran tagihan: nominal tidak boleh `0`, boleh kurang atau lebih, tanggal bebas (default hari ini), kelebihan memunculkan konfirmasi dan dicatat sebagai selisih bayar positif, pembayaran tidak dapat dihapus, koreksi memakai nominal negatif. |
| BR-PP-05 | Jika koreksi pembayaran membuat total bayar turun di bawah harga, paket kembali **Belum Lunas**; pemakaian yang sudah terjadi **tidak dibatalkan otomatis**, tetapi pemakaian baru diblokir sampai Lunas kembali. |
| BR-PP-06 | Paket dapat diubah atau dihapus permanen hanya bila **belum ada pembayaran dan belum ada pemakaian**. Setelah ada salah satunya, identitas dan isi paket terkunci. |
| BR-PP-07 | Paket tidak dapat dihapus setelah ada pembayaran/pemakaian. Pembatalan paket (`dibatalkanPada` + alasan) hanya boleh bila **tidak ada pemakaian aktif**; paket batal tidak dapat dipakai dan tidak dapat diaktifkan kembali. Pembayaran yang sudah tercatat tetap tersimpan; pengembalian uang dicatat sebagai pembayaran koreksi negatif. |
| BR-PP-08 | Sisa kuota = `jumlahSesi − jumlah pemakaian aktif`, tidak boleh negatif. Validasi dilakukan di dalam transaksi database sebelum pemakaian disimpan. |

### 5.2 Status Paket

Status tampilan paket diturunkan (tidak disimpan sebagai kolom) dengan urutan evaluasi:

1. **Dibatalkan** — `dibatalkanPada != null`.
2. **Belum Lunas** — status bayar bukan Lunas; sublabel menampilkan **Belum Bayar** atau **Sebagian**.
3. **Habis** — sudah Lunas dan sisa kuota `≤ 0`.
4. **Kedaluwarsa** — sudah Lunas, masih bersisa, dan tanggal acuan melewati `berlakuSampai`.
5. **Aktif** — sudah Lunas, masih bersisa, dan dalam masa berlaku (atau tanpa masa berlaku).

Catatan tanggal acuan:

- Untuk **tampilan status hari ini**, tanggal acuan = hari ini.
- Untuk **kelayakan pemakaian presensi**, tanggal acuan = `Presensi.tanggal`. Presensi susulan untuk tanggal sesi yang masih dalam masa berlaku tetap boleh memakai paket meskipun hari ini paket sudah lewat masa berlaku.

### 5.3 Pemakaian Kuota pada Presensi

| ID | Aturan |
|---|---|
| BR-PP-09 | Paket eligible untuk suatu `Presensi` bila: `paket.muridId == presensi.muridId`, `paket.mapelId == presensi.mapelId`, paket tidak dibatalkan, status bayar **Lunas**, sisa kuota `> 0`, dan `tanggalBeli ≤ presensi.tanggal ≤ berlakuSampai` (bila `berlakuSampai` diisi). |
| BR-PP-10 | Jika ada beberapa paket eligible, urutan otomatis: `berlakuSampai` terdekat lebih dulu (paket tanpa masa berlaku paling akhir), lalu `tanggalBeli` terlama, lalu `createdAt`, lalu `id`. Pengguna dapat memilih paket eligible lain secara manual. |
| BR-PP-11 | Form presensi menampilkan pratinjau dampak sebelum simpan, mis. **"Pakai paket Matematika 8 sesi (sisa 3 → 2)"** atau **"Pascabayar (tidak memakai paket)"**. |
| BR-PP-12 | Simpan presensi dan simpan pemakaian paket berjalan dalam **satu transaksi database**. Jika insert pemakaian gagal (kuota habis karena perubahan lain, paket dibatalkan, dsb.), seluruh simpan dibatalkan dengan pesan jelas. |
| BR-PP-13 | Bila pengguna memilih **Pascabayar** atau tidak ada paket eligible, presensi disimpan tanpa pemakaian paket dan tetap muncul di **Keuangan → Buat Tagihan** seperti perilaku lama. |
| BR-PP-14 | Satu `Presensi` hanya boleh memiliki **satu pemakaian paket aktif**. `DetailTagihan` dan pemakaian paket aktif tidak boleh merujuk `Presensi` yang sama. `createTagihan` menolak sesi yang sudah memakai paket dengan pesan: **"Presensi sudah memakai kuota paket sehingga tidak dapat ditagihkan lagi."** |
| BR-PP-15 | Query **Presensi belum ditagih** (Dashboard, Buat Tagihan, dan Asisten Lespri) mengecualikan presensi yang memiliki pemakaian paket aktif. |
| BR-PP-16 | Presensi yang sudah memakai paket tidak dapat dihapus permanen (riwayat pemakaian adalah audit). Jam aktual dan catatan masih dapat diubah selama presensi belum masuk tagihan dan belum dibayar honor, karena perubahan itu tidak memengaruhi kuota. |
| BR-PP-17 | Presensi yang sudah punya pemakaian aktif **tidak dapat** ditambahkan ke tagihan; sebaliknya presensi yang sudah masuk tagihan tidak dapat diberi pemakaian paket. |
| BR-PP-18 | Honor tutor tetap dihitung dari `Presensi.honorTutor` untuk semua presensi, termasuk yang memakai paket. Pembayaran honor mengikuti alur dan penguncian yang sudah ada. |

### 5.4 Koreksi Pemakaian dan Penugasan Manual

| ID | Aturan |
|---|---|
| BR-PP-19 | **Pakai paket manual** dapat dilakukan dari detail presensi yang belum masuk tagihan, belum dibayar honor, dan belum punya pemakaian aktif. Syarat eligibility BR-PP-09 tetap berlaku. |
| BR-PP-20 | **Batalkan pemakaian** hanya dapat dilakukan bila presensi belum masuk tagihan dan belum dibayar honor. Sistem mengisi `dibatalkanPada` dan `alasanBatal`; record tidak dihapus; sisa kuota bertambah 1; presensi kembali menjadi **belum ditagih** dan dapat ditagihkan pascabayar atau dipasangkan ke paket eligible lain. |
| BR-PP-21 | Record pemakaian yang sudah dibatalkan tetap tampil di riwayat paket dan detail presensi sebagai audit. Presensi yang pernah memiliki pemakaian (aktif maupun batal) tetap tidak dapat dihapus permanen. |
| BR-PP-22 | Paket tidak membatasi tutor atau jadwal tertentu. Tutor pengganti dan perubahan jadwal tetap memakai paket yang sama selama murid dan mapel cocok. |
| BR-PP-23 | Tanggal sesi yang sama dengan `berlakuSampai` masih dianggap valid; sesi setelah tanggal tersebut tidak eligible. Paket kedaluwarsa tidak memicu refund atau tagihan otomatis; sisa kuota hangus dan penyelesaiannya manual di luar aplikasi. |

### 5.5 Relasi Data dan Penghapusan

| ID | Aturan |
|---|---|
| BR-PP-24 | Hapus murid: paket dihitung sebagai relasi. Murid yang punya paket di-soft-delete (arsip), bukan hard delete. |
| BR-PP-25 | Hapus mapel: ditolak bila mapel masih dirujuk paket mana pun (termasuk paket batal), sama seperti aturan larangan hapus mapel yang dirujuk jadwal/kompetensi. |
| BR-PP-26 | Nonaktifkan murid tidak menghapus atau membatalkan paket. Selama murid nonaktif, jadwal nonaktif sehingga presensi baru tidak dapat dibuat; paket tetap dapat dilihat di riwayat. |
| BR-PP-27 | Reset Data menghapus `pemakaian_paket`, `pembayaran_paket`, dan `paket_les` beserta seluruh data lain, lalu mengembalikan counter ID ke awal. |
| BR-PP-28 | Database kosong (`isDatabaseEmpty()` dan `hasAnyData()`) ikut mempertimbangkan ketiga tabel paket agar empty state Dashboard dan Reset Data tetap akurat. |

---

## 6. Rencana Data dan Migrasi

### 6.1 Skema Baru

Tiga tabel baru ditambahkan ke Room; `AppDatabase.VERSION` naik dari **4 → 5**. Tidak ada perubahan kolom pada tabel yang sudah ada.

#### `paket_les`

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | TEXT PK | Format `PKT-0001` dari counter transaksional `PKT`. |
| `muridId` | TEXT NOT NULL | FK ke `murid.id`, `RESTRICT`, index. |
| `mapelId` | TEXT NOT NULL | FK ke `mata_pelajaran.id`, `RESTRICT`, index. |
| `nama` | TEXT NOT NULL | Wajib; default terisi dari mapel + jumlah sesi. |
| `jumlahSesi` | INTEGER NOT NULL | `> 0`. |
| `harga` | INTEGER NOT NULL | Rupiah integer, `> 0`. |
| `tanggalBeli` | TEXT NOT NULL | ISO `yyyy-MM-dd`. |
| `berlakuSampai` | TEXT NULL | ISO `yyyy-MM-dd`, `≥ tanggalBeli` bila diisi. |
| `catatan` | TEXT NOT NULL | Default `''`. |
| `createdAt` | TEXT NOT NULL | ISO datetime otomatis. |
| `dibatalkanPada` | TEXT NULL | ISO datetime; terisi bila paket dibatalkan. |
| `alasanBatal` | TEXT NOT NULL | Default `''`. |

Index tambahan: `(muridId, mapelId)`, `mapelId`.

#### `pembayaran_paket`

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | TEXT PK | Format `PPK-0001` dari counter `PPK`. |
| `paketId` | TEXT NOT NULL | FK ke `paket_les.id`, `RESTRICT`, index. |
| `tanggal` | TEXT NOT NULL | ISO `yyyy-MM-dd`; bebas lampau/hari ini/akan datang. |
| `nominal` | INTEGER NOT NULL | Rupiah integer, tidak boleh `0`; boleh negatif untuk koreksi. |
| `catatan` | TEXT NOT NULL | Default `''`. |

#### `pemakaian_paket`

| Kolom | Tipe | Aturan |
|---|---|---|
| `id` | TEXT PK | Format `QTA-0001` dari counter `QTA`. |
| `paketId` | TEXT NOT NULL | FK ke `paket_les.id`, `RESTRICT`, index. |
| `presensiId` | TEXT NOT NULL | FK ke `presensi.id`, `RESTRICT`, index. |
| `kunciPresensiAktif` | TEXT NULL | Unik; berisi `presensiId` saat pemakaian aktif, diisi `NULL` saat dibatalkan. Mencegah dua pemakaian aktif untuk satu presensi tanpa melarang riwayat pembatalan. |
| `createdAt` | TEXT NOT NULL | ISO datetime saat pemakaian dicatat. |
| `dibatalkanPada` | TEXT NULL | ISO datetime saat pemakaian dibatalkan. |
| `alasanBatal` | TEXT NOT NULL | Default `''`. |

Index unik pada `kunciPresensiAktif`; index biasa pada `paketId` dan `presensiId`.

### 6.2 Domain Logic

Buat objek domain baru `Prepaid.kt` (murni, tanpa dependensi Android/Room) agar mudah diuji:

```kotlin
object Prepaid {
    // Status bayar memakai Billing.statusBayar(harga, totalDibayar)
    fun sisaKuota(jumlahSesi: Int, terpakai: Int): Int
    fun statusPaket(
        dibatalkan: Boolean,
        statusBayar: String,
        sisaKuota: Int,
        berlakuSampai: String?,
        tanggalAcuan: String
    ): String
    fun eligible(
        paket: PaketInfo,
        presensi: PresensiInfo,
        tanggalAcuan: String = presensi.tanggal
    ): Boolean
    fun pilihOtomatis(eligible: List<PaketInfo>): PaketInfo?
    fun selisihBayarPaket(harga: Int, totalDibayar: Int): Int
}
```

`Billing` yang sudah ada tetap dipakai untuk `statusBayar`, `sisaTagihan`, dan `selisihBayar`; tidak ada duplikasi rumus status pembayaran.

### 6.3 Perubahan DAO dan Repository

- Tambah DAO observe/insert/update untuk `PaketLes`, `PembayaranPaket`, `PemakaianPaket`.
- `observePresensiBelumDitagih()` dan query serupa di `HelpReadOnlyDao` ditambah syarat `NOT EXISTS (SELECT 1 FROM pemakaian_paket pp WHERE pp.presensiId = p.id AND pp.kunciPresensiAktif IS NOT NULL)`.
- `createTagihan()` menolak presensi yang memiliki pemakaian aktif.
- `savePresensi()` menerima pilihan paket (`paketId` atau mode pascabayar/otomatis). Untuk presensi baru: validasi → insert `Presensi` → insert `PemakaianPaket` dalam satu `db.withTransaction`.
- Repository method baru (nama indikatif):
  - `savePaket(...)`, `deletePaket(...)`, `batalkanPaket(...)`
  - `addPembayaranPaket(...)`
  - `pakaiPaketUntukPresensi(presensiId, paketId)`
  - `batalkanPemakaianPaket(pemakaianId, alasan)`
- Guard `deletePresensi`, `deleteMurid`, `deleteMapel` diperbarui sesuai BR-PP-14, BR-PP-16, BR-PP-24, BR-PP-25.
- `resetAll()` menghapus ketiga tabel baru sebelum `presensi`/`murid`/`mata_pelajaran` (urutan aman foreign key).
- Counter ID baru: `PKT`, `PPK`, `QTA`; otomatis ikut reset karena disimpan di pengaturan counter yang sudah ada.

### 6.4 Migrasi Database

- `AppDatabase.VERSION = 5`; tambahkan tiga entity ke `@Database`.
- `MIGRATION_4_5`: `CREATE TABLE` untuk tiga tabel + index, tanpa menyentuh tabel lama. Semua data lama otomatis menjadi data pascabayar.
- `MigrationManager` yang sudah ada tetap membuat backup database sebelum migrasi dan restore otomatis bila gagal; tidak perlu mekanisme baru.
- Uji: fresh install versi 5, upgrade dari database versi 4 berisi murid/jadwal/presensi/tagihan/pembayaran/honor, serta kegagalan migrasi yang memicu restore.

---

## 7. Alur Pengguna

### 7.1 Menjual Paket dan Mencatat Pembayaran

1. Pengelola membuka **Keuangan → Paket Les** lalu menekan **+ / Jual Paket** (atau **Jual Paket** dari Aksi Cepat Dashboard / detail murid).
2. Isi murid (hanya murid Aktif), mapel, nama paket (prefill), jumlah sesi, harga, tanggal beli (default hari ini), masa berlaku (opsional), catatan.
3. Simpan → paket dibuat dengan status **Belum Lunas**, sisa kuota = jumlah sesi tetapi **belum dapat dipakai**.
4. Pengelola membuka detail paket → **Catat Pembayaran** (nominal prefill harga). Aturan sama dengan pembayaran tagihan: boleh kurang, lebih (dengan konfirmasi), atau negatif untuk koreksi; tidak dapat dihapus.
5. Begitu total pembayaran `≥ harga` dan paket belum batal/kedaluwarsa, status menjadi **Aktif** dan kuota dapat dipakai.

### 7.2 Mengisi Presensi

1. Setelah sesi berakhir, pengelola membuka form presensi dari Dashboard/Jadwal seperti biasa.
2. Sistem mencari paket eligible untuk `(murid, mapel, tanggal sesi)`:
   - Jika ada, form menampilkan pilihan default paket terpilih otomatis (FEFO) beserta dampak **sisa N → N−1**.
   - Jika ada beberapa, pengelola dapat mengganti pilihan ke paket eligible lain atau memilih **Pascabayar**.
   - Jika tidak ada, form menampilkan **Pascabayar** dan menjelaskan bahwa sesi akan masuk daftar belum ditagih.
3. Simpan. Aplikasi membuat `Presensi` dan `PemakaianPaket` aktif dalam satu transaksi.
4. Jika memakai paket:
   - Sesi **tidak muncul** di **Keuangan → Buat Tagihan**.
   - Detail presensi menampilkan badge paket, mis. **Paket: Matematika 8 sesi**.
   - Riwayat pemakaian paket bertambah 1 baris dengan tanggal sesi, murid, mapel, tutor, dan tautan ke presensi.
5. Jika pascabayar, alur lama berjalan tanpa perubahan.

### 7.3 Koreksi dan Penugasan Manual

- **Dari detail presensi belum ditagih & belum dibayar honor:**
  - **Pakai paket** → pilih paket eligible → buat pemakaian aktif.
  - **Batalkan pemakaian** (jika sudah memakai paket) → isi alasan → kuota kembali, presensi menjadi belum ditagih.
- **Dari detail paket:** riwayat pemakaian menampilkan pemakaian aktif dan yang dibatalkan beserta alasannya.
- Setelah pemakaian dibatalkan, sesi dapat ditagihkan pascabayar lewat alur **Buat Tagihan** biasa atau dipasangkan ke paket lain yang eligible.

### 7.4 Paket Habis, Kedaluwarsa, atau Dibatalkan

- Saat sisa kuota 0, paket berstatus **Habis**; presensi berikutnya otomatis pascabayar (dengan pratinjau di form).
- Paket melewati `berlakuSampai` dengan sisa kuota berstatus **Kedaluwarsa**; tidak dapat dipakai dan tidak membuat tagihan/refund otomatis.
- Paket batal berstatus **Dibatalkan**; tidak dapat dipakai atau diaktifkan lagi.

---

## 8. User Journey

### 8.1 Persona dan Konteks

| Aspek | Deskripsi |
|---|---|
| **Persona utama** | **Pengelola Les/Admin** — satu-satunya pengguna aplikasi; memegang ponsel Android, sering mengelola administrasi di sela-sela sesi. |
| **Pihak lain** | Orang tua/murid dan tutor tidak memakai aplikasi. Komunikasi dan konfirmasi tetap lewat WhatsApp manual yang dibuka pengelola. |
| **Konteks penggunaan** | Offline-first, satu perangkat, layar portrait. Pengelola butuh aksi cepat, label jelas, dan jalur koreksi tanpa menghapus riwayat. |
| **Tujuan utama** | Menjual paket dan mencatat pembayaran tanpa menyalahartikan kuota; mengisi presensi tanpa risiko tagihan ganda; tahu sisa kuota dan paket yang perlu ditindaklanjuti. |
| **Emosi yang perlu dijaga** | Tenang dan yakin: tidak takut salah pilih paket karena ada koreksi, tidak bingung saat sesi tidak muncul di **Buat Tagihan**, dan tidak khawatir data lama hilang saat migrasi. |

### 8.2 Peta Journey

| ID | Momen | Tujuan pengguna | Pemicu | Hasil akhir | Layar utama |
|---|---|---|---|---|---|
| **J1** | Menjual paket dan menerima pembayaran | Mencatat paket baru sampai kuota aktif | Wali murid setuju membeli paket | Paket **Aktif**, sisa kuota = jumlah sesi | Dashboard / Keuangan → Paket Les / detail paket |
| **J2** | Mengisi presensi dengan paket | Mencatat sesi selesai dan memakai kuota yang tepat | Tutor melapor sesi selesai | Presensi tersimpan, kuota berkurang 1, sesi tidak masuk tagihan | Form presensi / detail presensi |
| **J3** | Presensi pascabayar / kuota habis | Tetap mencatat sesi walau tanpa paket eligible | Tidak ada paket eligible atau pengguna memilih pascabayar | Presensi masuk daftar belum ditagih, alur tagihan lama berjalan | Form presensi / Buat Tagihan |
| **J4** | Koreksi salah pakai | Memindahkan sesi dari paket ke pascabayar/paket lain tanpa menghapus audit | Salah pilih paket atau sesi seharusnya pascabayar | Pemakaian batal tercatat, kuota kembali, sesi belum ditagih | Detail presensi / detail paket |
| **J5** | Koreksi pembayaran paket | Memperbaiki nominal salah input | Salah ketik nominal transfer | Total dan status bayar dihitung ulang dari seluruh record | Detail paket / riwayat pembayaran |
| **J6** | Paket habis atau kedaluwarsa | Memahami kenapa paket tidak bisa dipakai | Sisa kuota 0 atau melewati masa berlaku | Paket berstatus **Habis/Kedaluwarsa**, sesi baru pascabayar | Daftar/detail paket / form presensi |
| **J7** | Membatalkan paket | Menghentikan paket yang tidak jadi dipakai | Wali murid membatalkan sebelum sesi berjalan | Paket **Dibatalkan**, pembayaran tetap tercatat, kuota dibekukan | Detail paket |
| **J8** | Memantau Dashboard dan detail murid | Tahu paket belum lunas dan sisa kuota murid | Rutinitas harian pengelola | Angka Dashboard cocok dengan daftar terfilter | Dashboard / detail murid / daftar Paket Les |
| **J9** | Backup, restore, reset, dan upgrade | Melindungi data paket seperti data lain | Backup rutin, ganti perangkat, atau update aplikasi | CSV berisi data paket; restore/migrasi mempertahankan data | Export-Import Data / Pengaturan |

### 8.3 Detail Journey

#### J1 — Menjual Paket dan Menerima Pembayaran

**Tujuan:** paket tercatat dan kuota aktif setelah pembayaran Lunas.  
**Pemicu:** wali murid setuju membeli paket, mis. Matematika 8 sesi Rp1.200.000.

1. Pengelola membuka Dashboard lalu menekan **Jual Paket** di Aksi Cepat, atau membuka **Keuangan → Paket Les → +**.
2. Pengelola memilih murid (hanya murid **Aktif** yang tampil), mapel, dan melihat nama paket sudah terisi otomatis (`Matematika 8 sesi`). Pengelola mengisi jumlah sesi, harga, tanggal beli (default hari ini), masa berlaku (opsional), dan catatan.
3. Pengelola menekan **Simpan**. Aplikasi menampilkan detail paket dengan status **Belum Lunas** dan banner: **"Kuota belum dapat dipakai sampai paket lunas."** Tersedia aksi **Catat Pembayaran**, **Ubah**, dan **Hapus** (ubah/hapus hanya selama belum ada pembayaran/pemakaian).
4. Pengelola menekan **Catat Pembayaran**; nominal terisi otomatis sebesar harga, tanggal default hari ini. Bila nominal lebih besar dari sisa, muncul konfirmasi kelebihan yang bersifat final. Setelah simpan, status berubah menjadi **Aktif**, sisa kuota tampil penuh, dan muncul konfirmasi singkat.
5. Pengelola dapat langsung melihat paket di detail murid atau kembali ke Dashboard.

**Jalur alternatif:**
- **Bayar sebagian:** status tetap **Belum Lunas** (sublabel **Sebagian**), kuota belum aktif sampai total bayar mencapai harga.
- **Salah input sebelum ada pembayaran/pemakaian:** paket dapat diubah atau dihapus permanen.
- **Salah nominal setelah ada pembayaran:** gunakan pembayaran koreksi bernominal negatif (J5), bukan menghapus record.
- **Batal sebelum ada sesi terpakai:** batalkan paket (J7) dan catat koreksi pengembalian dana bila perlu.

**Kondisi berhasil:** paket berstatus **Aktif**, sisa kuota = jumlah sesi, dan pengelola tidak pernah mengira kuota aktif sebelum Lunas.

#### J2 — Mengisi Presensi dengan Paket

**Tujuan:** sesi selesai tercatat dan memakai 1 kuota dari paket yang tepat.  
**Pemicu:** sesi berakhir dan tutor melaporkan kehadiran/materi.

1. Pengelola membuka jadwal hari ini di Dashboard atau menu **Jadwal**, lalu memilih **Isi Presensi**.
2. Setelah mengisi jam aktual dan catatan, pengelola melihat bagian **Paket** yang sudah terisi otomatis: **"Pakai paket: Matematika 8 sesi (sisa 3 → 2)"** karena aplikasi memilih paket eligible secara FEFO.
3. Jika ada beberapa paket eligible, pengelola dapat membuka pilihan untuk mengganti paket atau memilih **Pascabayar**. Bila hanya ingin mencatat sesi biasa, **Pascabayar** selalu tersedia.
4. Pengelola menekan **Simpan** (tombol nonaktif selama proses). Aplikasi menyimpan presensi dan pemakaian dalam satu transaksi lalu menampilkan pesan, mis. **"Presensi disimpan. Sisa kuota Paket Matematika 8 sesi: 2."**
5. Detail presensi menampilkan badge **Paket: Matematika 8 sesi**; riwayat pemakaian di detail paket bertambah satu baris; sesi tidak muncul di **Keuangan → Buat Tagihan**; honor tutor tetap muncul sebagai belum dibayar.

**Jalur alternatif:**
- **Paket berubah saat menyimpan** (kuota habis/dibatalkan): simpan dibatalkan seluruhnya dengan pesan jelas; pengelola dapat memilih paket lain atau **Pascabayar**.
- **Pengelola memilih Pascabayar meski ada paket eligible:** diizinkan; sesi masuk daftar belum ditagih.
- **Ingin memakai paket belakangan tetapi terlanjur pascabayar:** gunakan **Pakai paket** di detail presensi selama belum masuk tagihan dan belum dibayar honor.

**Kondisi berhasil:** tidak ada sesi yang tercatat di paket dan tagihan sekaligus; sisa kuota berkurang tepat 1; honor tutor tetap terutang.

#### J3 — Presensi Pascabayar / Kuota Habis

**Tujuan:** tetap mencatat sesi walau tidak ada paket eligible.  
**Pemicu:** mapel berbeda dari paket, belum ada paket, paket belum Lunas, paket habis, kedaluwarsa, dibatalkan, atau pengelola memilih pascabayar.

1. Form presensi menampilkan pilihan **Pascabayar** dengan penjelasan singkat: **"Sesi ini masuk pascabayar (belum ditagih)."**
2. Pengelola menyimpan presensi seperti biasa.
3. Sesi muncul di Dashboard angka **Presensi belum ditagih** dan di **Keuangan → Buat Tagihan**; pengelola menerbitkan tagihan dan mencatat pembayaran dengan alur lama tanpa perubahan.
4. Honor tutor tetap dihitung dan dibayar lewat menu **Honor Tutor**.

**Kondisi berhasil:** pencatatan sesi tidak pernah terblokir karena paket; tidak ada tagihan otomatis yang dibuat untuk paket; alur pascabayar lama tetap identik.

#### J4 — Koreksi Salah Pakai Paket

**Tujuan:** membatalkan pemakaian yang salah dan mengembalikan kuota tanpa menghapus jejak.  
**Pemicu:** pengelola sadar sesi seharusnya pascabayar, atau salah memilih paket di antara beberapa paket.

1. Pengelola membuka detail presensi dan melihat badge paket serta aksi **Batalkan pemakaian**.
2. Pengelola mengisi alasan, mis. "salah pilih sesi", lalu konfirmasi.
3. Aplikasi menandai pemakaian sebagai dibatalkan (record tetap ada di riwayat), menambah sisa kuota 1, dan mengembalikan presensi ke status **belum ditagih**. Detail presensi menampilkan pemakaian batal beserta alasannya.
4. Pengelola dapat menagihkan sesi lewat **Buat Tagihan** atau memasangkan ke paket eligible lain lewat **Pakai paket**.

**Pembatasan:** aksi tidak tersedia bila presensi sudah masuk tagihan atau sudah dibayar honor; UI menampilkan alasan dan jalur penyelesaiannya. Presensi yang pernah memiliki pemakaian tidak dapat dihapus permanen.

**Kondisi berhasil:** kuota kembali, audit pemakaian lama tetap terlihat, dan sesi dapat diselesaikan lewat jalur yang benar.

#### J5 — Koreksi Pembayaran Paket

**Tujuan:** memperbaiki nominal pembayaran yang salah tanpa menghapus record.  
**Pemicu:** pengelola salah mengetik nominal transfer (mis. mencatat Rp1.000.000 padahal seharusnya Rp1.200.000).

1. Pengelola membuka detail paket → riwayat pembayaran → **Catat Pembayaran**.
2. Pengelola mengisi nominal koreksi negatif (mis. `-200.000`), tanggal, dan catatan alasan, lalu menyimpan.
3. Sistem menghitung ulang total dibayar, status bayar, dan selisih. Jika total turun di bawah harga, status menjadi **Belum Lunas/Sebagian**; pemakaian yang sudah terjadi tetap, tetapi pemakaian baru diblokir sampai Lunas kembali.
4. Pengelola dapat mencatat pelunasan berikutnya; bila perlu mengirim konfirmasi pembayaran (template WA paket bersifat opsional/fase lanjutan).

**Kondisi berhasil:** duit tercatat dengan jejak audit lengkap; status dan sisa pembayaran selalu konsisten dengan seluruh record.

#### J6 — Paket Habis atau Kedaluwarsa

**Tujuan:** memahami kenapa paket tidak dapat dipakai dan melanjutkan sesi dengan benar.  
**Pemicu:** sisa kuota mencapai 0 atau tanggal hari ini melewati `berlakuSampai` dan masih ada sisa.

1. Daftar/detail paket menampilkan badge **Habis** atau **Kedaluwarsa** beserta sisa kuota. Tidak ada tagihan atau refund otomatis.
2. Saat presensi berikutnya dibuat, paket tidak lagi muncul sebagai eligible; form menampilkan **Pascabayar** dan dapat menjelaskan bahwa paket habis/kedaluwarsa.
3. Pengelola dapat membuat paket baru dengan tombol **Jual Paket Lagi** (prefill data paket sebelumnya, tanpa menyalin pembayaran/pemakaian).
4. Presensi susulan untuk tanggal sesi yang masih dalam masa berlaku tetap dapat memakai paket bila kuota tersisa dan pembayaran Lunas; pengecekan memakai `Presensi.tanggal`, bukan tanggal input.

**Kondisi berhasil:** pengelola tidak terkunci; sesi baru tetap tercatat; sisa kuota kedaluwarsa tetap terlihat sebagai riwayat.

#### J7 — Membatalkan Paket

**Tujuan:** menghentikan paket yang batal dipakai sebelum ada sesi berjalan.  
**Pemicu:** wali murid membatalkan pembelian paket.

1. Pengelola membuka detail paket → **Batalkan Paket**.
2. Pengelola mengisi alasan dan konfirmasi. Aksi hanya tersedia bila **tidak ada pemakaian aktif**.
3. Status paket menjadi **Dibatalkan**; kuota dibekukan dan tidak dapat dipakai; paket tidak dapat diaktifkan kembali.
4. Pembayaran yang sudah tercatat tetap tersimpan. Jika uang dikembalikan, pengelola mencatat pembayaran koreksi negatif agar arus kas tercatat benar.
5. Jika sudah ada pemakaian aktif, pengelola harus membatalkan pemakaian lebih dulu (J4) bila masih memungkinkan.

**Kondisi berhasil:** paket batal tidak pernah terpakai lagi; riwayat pembayaran dan alasan pembatalan tetap dapat diaudit.

#### J8 — Memantau Dashboard dan Detail Murid

**Tujuan:** mengetahui paket yang perlu ditindaklanjuti dan sisa kuota murid dengan cepat.  
**Pemicu:** rutinitas harian pengelola.

1. Di Dashboard, pengelola melihat **Paket belum lunas** (jumlah paket dan total sisa pembayaran) di bagian **Perlu ditindaklanjuti**, serta tombol **Jual Paket** di Aksi Cepat bila ada murid Aktif.
2. Mengetuk angka tersebut membuka **Keuangan → Paket Les** dengan filter **Status: Belum Lunas**, **Murid: Semua murid**, **Cari kosong**; jumlah baris hasil filter sama dengan angka di Dashboard.
3. Pengelola membuka detail murid untuk melihat bagian **Paket Les**: daftar paket, status, sisa kuota, dan masa berlaku; tombol **Jual Paket** mengisi murid secara otomatis.
4. Pengelola dapat memakai pencarian/filter daftar paket untuk menemukan paket berdasarkan nama, murid, mapel, atau nomor paket.

**Kondisi berhasil:** pengelola menemukan paket yang belum dibayar atau sisa kuota murid dalam beberapa ketukan; angka Dashboard konsisten dengan daftar.

#### J9 — Backup, Restore, Reset, dan Upgrade

**Tujuan:** data paket terlindungi dan kompatibel dengan data lama.  
**Pemicu:** backup rutin, pindah perangkat, reset data, atau update aplikasi.

1. Pengelola menjalankan **Export Backup**; ZIP berisi file lama ditambah `paket_les.csv`, `pembayaran_paket.csv`, dan `pemakaian_paket.csv` dengan `schema_version = 5`.
2. Saat **Import/Restore** ke perangkat baru, pratinjau menampilkan jumlah data paket; validasi relasi dan kuota dilakukan sebelum commit; hasil restore utuh termasuk riwayat pembatalan.
3. Backup lama (`schema_version ≤ 4`) tetap dapat diimpor; aplikasi menganggap ketiga tabel paket kosong dan data pascabayar lama tidak berubah.
4. Saat **Reset Data**, backup lengkap (termasuk paket) dibuat lebih dulu, lalu ketiga tabel paket dihapus dan counter ID kembali ke awal.
5. Saat aplikasi diperbarui dari database versi 4, migrasi hanya menambah tabel baru; backup pre-migrasi otomatis tersedia dan data lama tidak berubah.

**Kondisi berhasil:** tidak ada kehilangan data paket saat restore/reset/upgrade; pengguna lama bisa tetap memakai alur pascabayar tanpa langkah tambahan.

### 8.4 Pain Point dan Peluang UX

| Momen | Kekhawatiran/kebingungan pengguna | Respons desain |
|---|---|---|
| Baru membuat paket | Mengira kuota langsung bisa dipakai padahal belum dibayar | Status **Belum Lunas** tegas, banner kuota belum aktif, pratinjau presensi otomatis **Pascabayar** sampai Lunas. |
| Mengisi presensi | Ragu paket mana yang terpakai atau takut salah potong kuota | Pilihan otomatis FEFO ditampilkan eksplisit dengan pratinjau `sisa N → N−1`, selalu bisa diganti atau pilih **Pascabayar**. |
| Sesi berpaket tidak ada di Buat Tagihan | Bingung karena sesi "hilang" | Badge **Paket: {nama}** di detail presensi dan riwayat paket; empty state **Buat Tagihan** menjelaskan sesi yang sudah tercakup paket. |
| Salah pilih paket | Takut data harus dihapus atau kuota hangus | Jalur **Batalkan pemakaian** + alasan; kuota kembali; record batal tetap terlihat; tidak ada hapus diam-diam. |
| Salah nominal pembayaran | Takut selisih kas | Aturan sama dengan tagihan: konfirmasi kelebihan final, koreksi lewat nominal negatif, record tidak dapat dihapus. |
| Paket mau habis/kedaluwarsa | Tidak sadar sisa kuota tinggal sedikit | Status dan sisa kuota terlihat di daftar/detail; indikator **Kuota paket menipis** tersedia sebagai opsi fase lanjutan. |
| Upgrade/backup | Takut data lama rusak | Migrasi hanya menambah tabel, backup pre-migrasi otomatis, backup lama tetap dapat diimpor. |

### 8.5 Ukuran Keberhasilan Journey

- J1 selesai (paket Aktif) dalam **< 1 menit** dan tanpa berpindah layar berlebihan.
- J2 menambah paling banyak **satu keputusan singkat** (paket default vs pascabayar) pada alur presensi yang sudah ada.
- **0 sesi** tercatat di paket dan tagihan sekaligus pada seluruh skenario uji.
- J4 dan J5 selesai tanpa menghapus record dan tanpa kehilangan audit.
- Pengelola dapat menemukan sisa kuota murid dari detail murid dalam **≤ 2 ketukan**; angka Dashboard **Paket belum lunas** cocok dengan daftar hasil filter.

---

## 9. Perubahan UI dan Navigasi

### 9.1 Menu Keuangan

Tambahkan submenu keempat di **Keuangan**: **Paket Les** (setelah **Buat Tagihan**, **Tagihan Murid**, **Honor Tutor**). Bottom navigation tetap lima menu.

**Daftar Paket Les:**
- Filter: **Status** (`Semua`, `Aktif`, `Belum Lunas`, `Habis`, `Kedaluwarsa`, `Dibatalkan`), **Murid**, **Mapel**, dan **Cari** (nama paket/nama murid/nomor paket).
- Baris menampilkan: nama paket, murid, mapel, badge status, `terpakai / jumlahSesi`, sisa kuota, harga, dan status bayar/sisa pembayaran.
- Tombol bulat **+** membuka form **Jual Paket**.

**Form Jual/Ubah Paket:**
- Field mengikuti BR-PP-02 dengan label wajib minimal; pemilih murid hanya murid Aktif; pemilih mapel memakai data master (dapat memakai ulang aksi tambah mapel cepat yang sudah ada bila tersedia).
- Default nama: `"{nama_mapel} {jumlahSesi} sesi"`.
- Mode ubah hanya untuk paket yang belum punya pembayaran/pemakaian.

**Detail Paket:**
- Ringkasan: nomor paket (`PKT-…`), murid, mapel, nama, harga, status, `terpakai / jumlahSesi`, sisa kuota, tanggal beli, masa berlaku, catatan.
- Riwayat pembayaran paket + total dibayar, sisa/kelebihan, dan tombol **Catat Pembayaran** (nominal prefill sisa, dukungan nominal negatif/koreksi, teks bantuan larangan hapus).
- Riwayat pemakaian: tanggal sesi, tutor, status (Aktif/Dibatalkan + alasan), tautan ke detail presensi.
- Aksi: **Batalkan Paket** (konfirmasi + alasan; hanya bila tidak ada pemakaian aktif), **Hapus Paket** (hanya bila belum ada pembayaran/pemakaian), **Jual Paket Lagi** (prefill murid/mapel/nama/harga/jumlah sesi ke form baru—opsional, tidak menyalin pembayaran/pemakaian).

### 9.2 Form Presensi dan Detail Presensi

- Pilihan paket berupa radio/dropdown ringkas: **Pakai paket (otomatis)** berisi nama paket + sisa, pilihan paket eligible lain, dan **Pascabayar**.
- Teks pratinjau wajib terlihat sebelum tombol **Simpan**: `"Sesi ini akan memakai 1 kuota Paket Matematika 8 sesi (sisa 3 → 2)."` atau `"Sesi ini masuk pascabayar (belum ditagih)."`.
- Detail presensi menampilkan badge **Paket: {nama paket}** atau **Pascabayar**, serta aksi **Pakai paket** / **Batalkan pemakaian** sesuai aturan BR-PP-19 s.d. BR-PP-21.
- Pesan kunci yang jelas saat aksi ditolak (sudah ditagih, sudah dibayar honor, kuota habis, paket kedaluwarsa).

### 9.3 Dashboard

- **Aksi Cepat:** tambahkan **Jual Paket** (tampil bila ada minimal satu murid Aktif dan idealnya minimal satu mapel; urutan setelah **Catat Pembayaran**). Membuka form **Jual Paket**.
- **Perlu ditindaklanjuti:** tambahkan angka **Paket belum lunas** — jumlah paket belum Lunas yang tidak dibatalkan, beserta total sisa pembayaran; klik membuka **Keuangan → Paket Les** dengan filter **Status: Belum Lunas**, **Murid: Semua murid**, **Cari kosong**. Jumlah baris hasil filter harus sama dengan angka di Dashboard.
- **Opsional/fase lanjutan:** indikator **Kuota paket menipis** (paket Aktif dengan sisa kuota `1`) dengan tujuan filter **Status: Aktif**, **Sisa: 1**. Tidak masuk acceptance V1 inti bila tidak disetujui.

### 9.4 Detail Murid

- Tambahkan bagian **Paket Les** berisi daftar paket murid (status, mapel, sisa kuota, masa berlaku) dan tombol **Jual Paket** dengan murid terpilih.
- Riwayat paket tetap tampil untuk murid Nonaktif.

### 9.5 Asisten Lespri / FAQ

- Perbarui definisi **Presensi belum ditagih** di query baca-saja dan konteks Asisten agar mengecualikan presensi berpaket (wajib, agar angka Asisten tidak berbeda dengan Dashboard).
- Tambahkan topik baca-saja **Paket Les** (opsional): daftar paket aktif, sisa kuota, paket belum lunas—tanpa data pribadi baru. Harus tetap lewat `HelpReadOnlyDao` tanpa jalur tulis.

---

## 10. Integrasi dengan Modul Existing

| Modul | Dampak |
|---|---|
| **Jadwal** | Tidak ada perubahan logika. Paket tidak terikat jadwal/tutor; cukup murid + mapel + tanggal sesi. |
| **Presensi** | Form menambah pemilihan paket; simpan presensi + pemakaian atomik; lock/delete/update mengikuti BR-PP-14 s.d. BR-PP-21. |
| **Buat Tagihan** | Query sesi belum ditagih mengecualikan pemakaian aktif; `createTagihan` menolak sesi berpaket; empty state menjelaskan bila sesi sudah tercakup paket. |
| **Tagihan Murid** | Tidak ada perubahan skema/status. Sesi berpaket tidak pernah masuk tagihan. |
| **Honor Tutor** | Tidak ada perubahan. Semua presensi tetap menimbulkan honor; penguncian honor tetap. |
| **Dashboard** | Aksi Cepat **Jual Paket** dan indikator **Paket belum lunas**; `DashboardStats` ditambah field paket. |
| **Murid** | Bagian Paket Les; hapus murid menghitung paket sebagai relasi; tambah form jual paket. |
| **Mata Pelajaran** | Larangan hapus mapel diperluas bila dirujuk paket. |
| **Export-Import CSV** | Tiga file CSV baru; versi skema backup menjadi 5; kompatibel dengan backup lama. |
| **Reset Data** | Ikut menghapus 3 tabel baru; cek database kosong ikut menghitung paket. |
| **Pesan WhatsApp (opsional/fase lanjutan)** | Tambah template `konfirmasi_paket_template`, mis. `halo kak, paket {nama_paket} untuk {nama_murid} sebanyak {jumlah_sesi} sesi sudah kami terima pembayarannya sebesar {total} pada {tanggal_bayar}. Sisa kuota: {sisa_kuota} sesi. Terima kasih.` Placeholder: `{nama_murid}`, `{nama_paket}`, `{jumlah_sesi}`, `{total}`, `{tanggal_bayar}`, `{sisa_kuota}`. Tombol **Kirim konfirmasi paket WA** di detail paket. |
| **FAQ / Bantuan** | Perbarui `FAQ.md`, `app/src/main/assets/faq.md`, dan README yang saat ini menyatakan paket prabayar tidak didukung. |

---

## 11. Backup CSV, Kompatibilitas, dan Reset

### 11.1 Export CSV

Tambahkan file berikut ke `CsvBackup.TABLES` dan proses export:

| File | Header |
|---|---|
| `paket_les.csv` | `id,murid_id,mapel_id,nama,jumlah_sesi,harga,tanggal_beli,berlaku_sampai,catatan,created_at,dibatalkan_pada,alasan_batal` |
| `pembayaran_paket.csv` | `id,paket_id,tanggal,nominal,catatan` |
| `pemakaian_paket.csv` | `id,paket_id,presensi_id,kunci_presensi_aktif,created_at,dibatalkan_pada,alasan_batal` |

- `metadata.csv` otomatis memakai `AppDatabase.VERSION = 5`; checksum mencakup ketiga file baru.
- Record paket batal dan pemakaian batal tetap diekspor.

### 11.2 Import CSV

- Backup dengan `schema_version ≤ 4` yang tidak memiliki ketiga file baru tetap dapat diimpor; ketiga tabel dianggap kosong.
- Backup `schema_version = 5` wajib memiliki ketiga file baru; file hilang dilaporkan sebagai file tidak lengkap.
- Validasi baru sebelum commit:
  - ID unik dan format kolom valid; tanggal ISO valid; `jumlah_sesi > 0`; `harga > 0`; `berlaku_sampai` kosong atau `≥ tanggal_beli`.
  - FK `murid_id`, `mapel_id`, `paket_id`, `presensi_id` ada.
  - `nominal` pembayaran paket tidak `0`.
  - Pemakaian: maksimal satu pemakaian aktif per `presensi_id` (`kunci_presensi_aktif`); `presensi.muridId` dan `presensi.mapelId` sama dengan paket; total pemakaian aktif per paket `≤ jumlah_sesi`.
- Urutan insert mengikuti dependensi: murid & mapel → presensi → paket → pembayaran paket → pemakaian paket. Seluruh import tetap satu transaksi rollback-on-error.
- Import mode gabung/restore yang sudah ada berlaku sama untuk tabel baru.

### 11.3 Reset dan Empty State

- `resetAll()` menghapus `pemakaian_paket`, `pembayaran_paket`, `paket_les` sebelum tabel induk.
- `isDatabaseEmpty()`/`hasAnyData()` dan kondisi kosong Dashboard ikut mengecek paket/pembayaran/pemakaian.
- Reset tetap membuat backup CSV lengkap termasuk file paket.

---

## 12. Rencana Pengujian

### 12.1 Unit Test Domain (`Prepaid.kt` dan `Billing`)

| ID | Skenario | Hasil yang diharapkan |
|---|---|---|
| PP-U01 | Status bayar paket: belum bayar, sebagian, lunas, lebih bayar, koreksi negatif | Mengikuti `Billing.statusBayar`; selisih = total dibayar − harga. |
| PP-U02 | Sisa kuota: 8 sesi, 3 pemakaian aktif, 1 batal | Sisa = 5; pemakaian batal tidak mengurangi. |
| PP-U03 | Status paket berbagai kombinasi (batal, belum lunas, habis, kedaluwarsa, aktif) | Urutan prioritas status sesuai bagian 5.2. |
| PP-U04 | Eligibility: beda murid, beda mapel, belum lunas, batal, habis, sebelum `tanggalBeli`, setelah `berlakuSampai`, tepat di `berlakuSampai` | Hanya kombinasi valid yang eligible; tanggal batas atas masih valid. |
| PP-U05 | Pemilihan otomatis beberapa paket eligible | FEFO: masa berlaku terdekat dulu, tanpa masa berlaku paling akhir, lalu yang tertua. |
| PP-U06 | Validasi input paket | Tolak jumlah sesi ≤ 0, harga ≤ 0, nama kosong, `berlakuSampai < tanggalBeli`. |

### 12.2 Integration / Database Test

| ID | Skenario | Hasil yang diharapkan |
|---|---|---|
| PP-D01 | Jual paket + bayar lunas | Paket Aktif, sisa kuota = jumlah sesi. |
| PP-D02 | Bayar sebagian / koreksi negatif membuat di bawah harga | Kuota tetap tidak dapat dipakai; pemakaian lama tidak dibatalkan. |
| PP-D03 | Simpan presensi dengan paket eligible | Presensi + pemakaian aktif tersimpan atomik, sisa berkurang 1, tidak muncul di belum ditagih. |
| PP-D04 | Simpan presensi tanpa paket eligible / pilih pascabayar | Presensi tersimpan tanpa pemakaian, muncul di belum ditagih, dapat diterbitkan tagihan. |
| PP-D05 | Gagal insert pemakaian (kuota habis di transaksi) | Presensi tidak tersimpan (rollback), pesan jelas. |
| PP-D06 | Coba tagih presensi berpaket | Ditolak; `DetailTagihan` tidak terbentuk. |
| PP-D07 | Coba pakai paket untuk presensi yang sudah ditagih / dibayar honor | Ditolak. |
| PP-D08 | Batalkan pemakaian | Kuota kembali 1, record batal tersimpan, presensi muncul lagi di belum ditagih; presensi tetap tidak bisa dihapus. |
| PP-D09 | Batalkan pemakaian pada presensi yang sudah dibayar honor | Ditolak. |
| PP-D10 | Hapus presensi yang punya riwayat pemakaian | Ditolak/diarahkan ke pembatalan pemakaian. |
| PP-D11 | Honor tutor untuk presensi berpaket | Tetap terutang dan dapat dibayar lewat alur honor biasa. |
| PP-D12 | Hapus murid/mapel yang dirujuk paket | Murid di-soft-delete; mapel ditolak dihapus. |
| PP-D13 | Double-tap simpan presensi/paket/pembayaran | Tidak menghasilkan record ganda. |

### 12.3 Migrasi dan Backup

| ID | Skenario | Hasil yang diharapkan |
|---|---|---|
| PP-M01 | Upgrade database v4 berisi data lengkap ke v5 | Semua data lama utuh; tabel paket kosong; versi 5. |
| PP-M02 | Simulasi migrasi gagal | Backup pre-migrasi dipulihkan; database tetap v4 dan tidak rusak. |
| PP-M03 | Fresh install v5 | Ketiga tabel ada; alur pascabayar normal. |
| PP-M04 | Export → Reset → Import restore | Paket, pembayaran, pemakaian (termasuk batal) kembali identik. |
| PP-M05 | Import backup lama tanpa file paket | Berhasil; data lama utuh; paket kosong. |
| PP-M06 | Import backup dengan FK/kuota/duplikat pemakaian tidak valid | Import gagal seluruhnya; database tidak berubah; laporan error jelas. |
| PP-M07 | Reset Data berisi paket | Data paket terhapus; backup CSV berisi file paket; counter ID kembali ke awal. |

### 12.4 UI / Acceptance Test

| ID | Skenario | Hasil yang diharapkan |
|---|---|---|
| PP-A01 | Form presensi dengan 1 paket eligible | Pratinjau `sisa N → N-1` tampil; setelah simpan badge paket tampil. |
| PP-A02 | Form presensi dengan beberapa paket eligible | Default FEFO; pengguna dapat memilih paket lain atau pascabayar. |
| PP-A03 | Dashboard angka **Paket belum lunas** | Jumlah dan total sisa cocok dengan daftar hasil filter. |
| PP-A04 | Detail paket | Ringkasan, pembayaran, pemakaian, dan aksi sesuai status. |
| PP-A05 | Paket habis/kedaluwarsa | Presensi berikutnya otomatis pascabayar; tidak ada crash; pesan jelas. |
| PP-A06 | Empty state & aksesibilitas | Label tombol/field jelas, target sentuh memadai, kontras dan teks tidak terpotong. |

### 12.5 Regresi Wajib

- Seluruh test pascabayar yang sudah ada (`CoreLogicTest`, test `createTagihan`, presensi lock, honor, CSV, bantuan read-only) tetap lulus.
- Alur tanpa paket harus identik dengan perilaku sebelum fitur (kecuali tambahan menu/aksi paket).
- `HelpReadOnlyDao` tetap hanya query baca dan tidak membocorkan data pribadi baru.

---

## 13. Tahapan Implementasi dan Task

Urutan disarankan; task dalam fase yang sama boleh dikerjakan paralel bila file utamanya terpisah.

| ID | Fase | Task | Depends | Acceptance |
|---|---|---|---|---|
| PRP-00 | 0 - Keputusan | Konfirmasi keputusan terbuka di bagian 15 (minimal D-02, D-03, D-08, cakupan Dashboard/WA). Catat di README/plan. | — | Semua pertanyaan blocker terjawab. |
| PRP-01 | 1 - Domain | Buat `Prepaid.kt` + unit test (bagian 12.1). | PRP-00 | PP-U01..U06 lulus. |
| PRP-02 | 1 — Data | Tambah entities, `MIGRATION_4_5`, DAO, counter ID, repository method, guard hapus/reset/empty-state. | PRP-01 | PP-D01..D13, PP-M01..M03 lulus. |
| PRP-03 | 2 — UI Keuangan | Layar daftar/form/detail Paket Les, catat pembayaran, batal/hapus paket, filter. | PRP-02 | PP-A04, PP-A06 lulus; alur jual+bayar berfungsi. |
| PRP-04 | 2 — UI Presensi | Pilihan paket di form presensi, pratinjau, badge detail, aksi pakai/batalkan pemakaian. | PRP-02 | PP-A01, PP-A02, PP-A05, PP-D03..D10 lulus. |
| PRP-05 | 2 — Integrasi Tagihan/Dashboard | Exclude pemakaian dari belum ditagih, guard `createTagihan`, Aksi Cepat + indikator Dashboard, bagian Paket di detail murid, guard mapel/murid. | PRP-03, PRP-04 | PP-D06, PP-A03, PP-D12 lulus. |
| PRP-06 | 3 — Backup/Reset | Export/import CSV 3 file baru, validasi import, skema 5, reset; test roundtrip & legacy. | PRP-02 | PP-M04..M07 lulus. |
| PRP-07 | 3 — Bantuan/Dokumen | Update query read-only bantuan, FAQ/aset FAQ, README, KASUS_NYATA, CHANGELOG. | PRP-05 | Angka bantuan konsisten; dokumen tidak lagi menyatakan prepaid tidak didukung. |
| PRP-08 | 3 — Opsional | Template WA konfirmasi paket, indikator kuota menipis, topik bantuan Paket Les. | PRP-05 | Disetujui PO; test terkait lulus. |
| PRP-09 | 4 — QA | Jalankan seluruh unit/integration/regression test, uji migrasi di perangkat low-end, uji manual end-to-end, screenshot. | PRP-06, PRP-07 | Seluruh test lulus; tidak ada defect S1/S2 terbuka. |

**Estimasi kasar:** PRP-00 s.d. PRP-07 adalah inti V1; PRP-08 dapat dipisah ke rilis berikutnya. PRP-09 wajib sebelum rilis.

---

## 14. Risiko dan Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Sesi tercatat di paket dan tagihan sekaligus (double billing) | Sengketa uang, laporan salah | Transaksi atomik + `createTagihan` guard + query belum ditagih mengecualikan pemakaian; test PP-D03/D06. |
| Kuota berkurang ganda karena double-tap atau race | Kuota murid hilang | Validasi dalam transaksi, counter unik, disable tombol saat simpan, test PP-D13. |
| Presensi terhapus setelah memakai paket | Audit kuota hilang | FK `RESTRICT` + larangan hapus presensi berriwayat pemakaian; koreksi lewat pembatalan pemakaian. |
| Koreksi pembayaran membuat paket di bawah Lunas padahal kuota sudah terpakai | Bingung status | Status Belum Lunas + pemakaian lama tetap; pemakaian baru diblokir; jelaskan di UI. |
| Migrasi database merusak data lama | Kehilangan data | Hanya `CREATE TABLE`; backup pre-migrasi otomatis; test upgrade PP-M01/M02. |
| Backup lama gagal diimpor | Data tidak bisa dipulihkan | File paket opsional untuk schema ≤ 4; validasi kompatibel; test PP-M05. |
| Masa kedaluwarsa disalahartikan sebagai refund | Ekspektasi uang | Label jelas, tidak ada refund otomatis, FAQ menjelaskan sisa kuota hangus; masa berlaku opsional. |
| Scope creep (katalog, diskon, laporan) | Rilis tertunda | Non-tujuan di bagian 2.2; katalog/diskon/laporan ditunda. |
| Paket lintas mapel diminta pengguna | Fitur tidak cocok | BR-PP-01/09 terdokumentasi; jika wajib, buat perubahan desain terpisah (bukan V1). |
| Angka Asisten/FAQ berbeda dengan Dashboard | Kepercayaan menurun | Update query bantuan dan test konsistensi angka. |

---

## 15. Pertanyaan Terbuka / Keputusan yang Perlu Dikonfirmasi

| No | Pertanyaan | Rekomendasi | Dampak bila berbeda |
|---|---|---|---|
| 1 | Apakah paket harus terikat satu mapel, atau boleh generik per murid? | **Per mapel (D-02)** | Jika generik, eligibilitas cukup murid + tanggal; harga per mapel tidak terlacak. |
| 2 | Apakah kuota boleh dipakai saat pembayaran baru sebagian? | **Tidak, harus Lunas (D-03)** | Jika boleh, perlu aturan konversi/limit kuota berdasar nominal terbayar yang lebih kompleks. |
| 3 | Apakah masa berlaku paket wajib diisi? | **Opsional (D-08)** | Jika wajib, form menambah field wajib dan paket tanpa kedaluwarsa tidak bisa dibuat. |
| 4 | Apakah konsumsi paket otomatis default atau selalu pilih manual? | **Otomatis FEFO dengan opsi ubah (D-06)** | Jika manual, pengguna wajib memilih setiap presensi; risiko lupa lebih tinggi. |
| 5 | Apakah koreksi pembayaran paket boleh membuat total bayar negatif? | **Ikuti aturan tagihan: nominal negatif boleh, status dihitung ulang** | Bisa disepakati batas agar tidak negatif, tetapi mengurangi konsistensi dengan pembayaran tagihan. |
| 6 | Apakah paket boleh dibatalkan setelah ada pemakaian? | **Tidak; batalkan pemakaian dulu bila belum terkunci (BR-PP-07/20)** | Jika boleh, perlu aturan perlakuan sesi yang sudah terpakai. |
| 7 | Apakah indikator **Kuota paket menipis** masuk V1? | **Opsional/fase lanjutan (PRP-08)** | Menambah angka Dashboard dan filter baru. |
| 8 | Apakah template WA konfirmasi paket masuk V1? | **Opsional/fase lanjutan (PRP-08)** | Menambah template, settings, export-import pengaturan, dan test terkait. |
| 9 | Bagaimana revenue per sesi paket untuk laporan margin? | **Di luar V1 (D-11)** | Jika dibutuhkan, perlu kebijakan alokasi harga paket per sesi (pembulatan). |

---

## 16. Definition of Done (V1 Inti)

- [ ] Keputusan di bagian 15 yang blocker sudah dikonfirmasi dan dicatat.
- [ ] Paket dapat dijual, diubah/dihapus sebelum ada transaksi, dibatalkan bila belum ada pemakaian aktif.
- [ ] Pembayaran paket dapat dicatat (termasuk sebagian, lebih bayar dengan konfirmasi, koreksi negatif); status bayar dan sisa pembayaran akurat.
- [ ] Kuota paket hanya dapat dipakai setelah Lunas, tidak kedaluwarsa, dan dalam masa berlaku; pemilihan otomatis FEFO dan opsi pascabayar berfungsi.
- [ ] Presensi dan pemakaian paket tersimpan atomik; sesi berpaket tidak masuk tagihan; sesi pascabayar tetap seperti sebelumnya.
- [ ] Honor tutor tetap terhitung dan dapat dibayar untuk sesi berpaket.
- [ ] Koreksi pemakaian tercatat sebagai audit dan mengembalikan kuota tanpa menghapus record.
- [ ] Dashboard, detail murid, Buat Tagihan, dan Bantuan menampilkan angka yang konsisten.
- [ ] Migrasi 4 → 5 aman; backup CSV versi 5 mencakup data paket; backup lama tetap dapat diimpor; Reset Data membersihkan data paket.
- [ ] Semua test PP-U, PP-D, PP-M, PP-A, dan regresi lulus; build `./gradlew testDebugUnitTest assembleDebug` hijau.
- [ ] README, FAQ.md, `app/src/main/assets/faq.md`, KASUS_NYATA.md, dan CHANGELOG.md diperbarui.

---

## 17. Dokumen yang Perlu Diperbarui saat Implementasi

| Dokumen | Perubahan |
|---|---|
| [README.md](README.md) | Hapus pernyataan "tanpa paket prabayar"; tambah modul Paket Les, aturan bisnis, model data, alur, export CSV, reset, dan navigasi Keuangan. |
| [FAQ.md](FAQ.md) dan `app/src/main/assets/faq.md` | Tambah pertanyaan umum paket les prabayar (cara jual, cara pakai di presensi, kedaluwarsa, koreksi, beda dengan pascabayar). |
| [KASUS_NYATA.md](KASUS_NYATA.md) | Tambah contoh penggunaan & mitigasi prepaid. |
| [CHANGELOG.md](CHANGELOG.md) | Catat fitur paket les prabayar saat rilis. |
| [README.md](README.md) bagian 6.12 / `onboarding/PROMPT.md` (bila relevan) | Dokumentasikan file CSV paket dan pemetaan onboarding bila klien memiliki data paket. |
| README bagian 6.16 | Sesuaikan definisi konteks data Bantuan untuk **Presensi belum ditagih** dan opsional topik Paket Les. |

---

## 18. Alur End-to-End Contoh (Acceptance)

1. Pengelola menjual paket **Matematika 8 sesi** untuk Murid A seharga **Rp1.200.000**, tanggal beli 1 Des, berlaku sampai 31 Jan.
2. Pengelola mencatat pembayaran **Rp1.200.000** → paket **Aktif**, sisa kuota **8**.
3. Presensi Matematika tanggal 3 Des disimpan → pratinjau memakai paket, tersimpan; sisa kuota **7**; sesi tidak muncul di **Buat Tagihan**.
4. Presensi Matematika tanggal 5 Des disimpan → sisa kuota **6**.
5. Pengelola mencatat pembayaran koreksi **−Rp100.000** karena salah input → total bayar **Rp1.100.000**, status **Belum Lunas/Sebagian**, sisa kuota tetap **6**; presensi berikutnya diblokir dari paket sampai dilunasi.
6. Pengelola mencatat pelunasan **Rp100.000** → paket **Aktif** kembali.
7. Pengelola keliru memakai paket untuk sesi tanggal 7 Des, lalu **Batalkan pemakaian** dengan alasan "salah pilih sesi" → kuota kembali **7** (atau sesuai), sesi muncul di **Buat Tagihan**, lalu ditagihkan pascabayar.
8. Presensi Bahasa Inggris Murid A tanggal 8 Des tidak eligible karena beda mapel → otomatis pascabayar dan dapat ditagihkan.
9. Honor tutor untuk semua presensi di atas tetap dihitung dan dibayar lewat menu **Honor Tutor**.
10. Pengelola melakukan **Export Backup** → file `paket_les.csv`, `pembayaran_paket.csv`, `pemakaian_paket.csv` ada di dalam ZIP bersama file lama, dengan `schema_version = 5`.
