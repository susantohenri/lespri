# Menu Keuangan — lespri

Dokumen ini menjelaskan menu **Keuangan** pada aplikasi lespri: isi menu, tiga submenu, alur kerja, aturan status, field, dan model datanya. Acuan produk utama tetap [README.md](README.md); jika ada perbedaan istilah atau aturan, README.md yang berlaku.

Menu Keuangan dipakai oleh **Pengelola Les/Admin** untuk menagih orang tua dan membayar honor tutor. Semua nominal disimpan sebagai integer Rupiah dan seluruh transaksi berjalan lokal di perangkat.

> Istilah: **murid** = siswa, **tutor** = tentor, **jadwal** = satu pertemuan.

---

## 1. Posisi dan Tujuan Menu

Keuangan adalah menu kelima pada navigasi bawah:

```text
Bottom Navigation
├─ Dashboard
├─ Murid
├─ Tutor
├─ Jadwal
└─ Keuangan
   ├─ Buat Tagihan
   ├─ Tagihan Murid
   └─ Honor Tutor
```

Menu ini menutup dua arah arus uang:

| Arah | Submenu | Tujuan |
|---|---|---|
| Uang masuk | **Buat Tagihan** dan **Tagihan Murid** | Menagih orang tua dari sesi yang sudah terlaksana dan mencatat pembayarannya. |
| Uang keluar | **Honor Tutor** | Membayar honor tutor per sesi yang sudah terlaksana. |

Menu Keuangan tidak menampilkan laporan laba-rugi, grafik, atau rekap periode. Fokusnya adalah daftar kerja dan pencatatan transaksi.

---

## 2. Dasar Aturan: Sesi Terlaksana

Seluruh keuangan bertumpu pada satu syarat: **jadwal harus memiliki presensi**.

- Presensi hanya diisi setelah sesi berakhir dan hanya untuk sesi yang benar-benar terselenggara.
- Jadwal yang memiliki presensi dianggap **terlaksana** dan menjadi:
  - layak ditagihkan (*billable*), dan
  - layak dibayar honor-nya.
- Jadwal tanpa presensi **tidak** masuk tagihan dan **tidak** menghasilkan honor. Sesi yang tidak terselenggara tidak memiliki status batal atau tidak hadir; pengelola cukup menonaktifkan jadwal.
- Status jadwal tetap **Aktif/Nonaktif** dan tidak berubah karena presensi atau transaksi keuangan.

Konsekuensinya, tidak ada tagihan atau honor yang dibuat dari jadwal yang belum atau tidak terlaksana.

---

## 3. Ringkasan Tiga Submenu

| Submenu | Isi | Aksi utama |
|---|---|---|
| **Buat Tagihan** | Pilih murid, filter tanggal, lalu pilih sesi terlaksana yang belum masuk tagihan. | Terbitkan tagihan untuk satu murid. |
| **Tagihan Murid** | Daftar tagihan, status bayar turunan, piutang, dan riwayat pembayaran. | Catat pembayaran/cicilan, kirim tagihan WA, kirim konfirmasi pembayaran WA, lihat detail. |
| **Honor Tutor** | Sesi terlaksana milik tutor yang belum dibayar honor-nya, dengan filter rentang tanggal. | Pilih tutor, centang sesi, bayar honor, kirim konfirmasi honor WA. |

---

## 4. Buat Tagihan

**Tujuan:** membuat tagihan untuk **satu murid** dari sesi yang sudah terlaksana dan belum ditagihkan.

**Cara kerja:**

1. Pengelola membuka **Keuangan → Buat Tagihan**.
2. Pengelola memilih **murid**. Satu tagihan hanya berisi sesi milik satu murid.
3. Pengelola dapat mengatur filter **Sejak** dan **Sampai** untuk menyaring tanggal sesi. Filter bersifat opsional; jika kosong, semua sesi belum ditagih milik murid tersebut ditampilkan.
4. Sistem menampilkan jadwal murid tersebut yang:
   - memiliki presensi, dan
   - belum masuk ke tagihan mana pun.
5. Pengelola mencentang satu atau beberapa sesi yang akan ditagihkan. Minimal satu sesi.
6. Sistem menghitung:
   - subtotal = `Σ tarif_murid` dari sesi terpilih,
   - total tagihan = subtotal.
7. Periode tagihan diisi otomatis dari **tanggal absen pertama** dan **tanggal absen terakhir** pada sesi terpilih.
8. Pengelola menyimpan tagihan. Nomor invoice dan waktu pembuatan (`created_at`) dibuat otomatis.
9. Sesi terpilih hilang dari daftar **Buat Tagihan** dan muncul di **Tagihan Murid** dengan status **Belum Bayar**.

**Aturan:**

- Hanya jadwal yang memiliki presensi yang dapat ditagihkan.
- Satu jadwal hanya boleh masuk ke satu tagihan.
- Satu tagihan hanya untuk satu murid; sesi murid lain tidak dapat dicampur.
- Tidak ada tagihan manual, jenis tagihan, jatuh tempo, diskon, atau penyesuaian.
- Tarif dan total dihitung dari `tarif_murid` pada masing-masing jadwal.
- Perubahan tarif hanya berlaku untuk jadwal baru; tagihan yang sudah ada tidak berubah.
- Jadwal yang sudah ditagih tidak muncul lagi di daftar ini, termasuk jika tagihannya belum lunas.

**Kondisi kosong:** tampilkan pesan bahwa belum ada sesi terlaksana yang siap ditagih untuk murid dan rentang tanggal tersebut, dengan penjelasan bahwa presensi harus diisi lebih dulu.

---

## 5. Tagihan Murid

**Tujuan:** melihat tagihan, mencatat pembayaran, memantau piutang, mengirim tagihan, dan mengirim konfirmasi pembayaran ke murid lewat WhatsApp.

### 5.1 Data Tagihan

- Nomor invoice, dibuat otomatis dengan format misalnya `INV-2026-0001`.
- Murid. Tidak ada data wali.
- Periode tagihan: **tanggal absen pertama** dan **tanggal absen terakhir**, dihitung otomatis dari sesi yang ditagihkan.
- Subtotal dan total; total sama dengan subtotal karena tidak ada diskon atau penyesuaian.
- Catatan (opsional).
- Waktu pembuatan (`created_at`) sebagai tanggal tagihan. Tidak ada input tanggal terbit.
- Status bayar tidak disimpan sebagai field; diturunkan dari record `PembayaranTagihan`.

### 5.2 Detail Tagihan

- Satu baris per sesi: tanggal, mata pelajaran, tutor, tarif, dan subtotal.
- Baris dibuat otomatis dari sesi yang dipilih; tidak ada baris manual.
- Tidak ada alokasi diskon.
- Satu jadwal hanya boleh masuk ke satu tagihan.

### 5.3 Status Bayar Turunan

Status tagihan dihitung dari total `PembayaranTagihan`:

| Status tampilan | Kondisi |
|---|---|
| **Belum Bayar** | Belum ada pembayaran. |
| **Sebagian** | Total pembayaran < total tagihan. |
| **Lunas** | Total pembayaran ≥ total tagihan. |

Status ini tidak disimpan sebagai kolom. Jika pembayaran dicatat, status berubah otomatis.

### 5.4 Mencatat Pembayaran

**Data pembayaran:**

- Tagihan yang dibayar.
- Nominal pembayaran.
- Tanggal pembayaran (default hari ini).
- Catatan (opsional).

Tidak ada metode pembayaran dan nomor referensi.

**Cara kerja:**

1. Pengelola membuka **Keuangan → Tagihan Murid**.
2. Memilih tagihan.
3. Menekan aksi catat pembayaran.
4. Mengisi nominal, tanggal, dan catatan.
5. Nominal awal dapat diisi dengan sisa tagihan.
6. Setelah disimpan, status tagihan dihitung ulang menjadi **Sebagian** atau **Lunas**.
7. Record pembayaran tampil di riwayat dan dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi pembayaran WA**.

**Aturan:**

- Pembayaran cicilan didukung; satu tagihan dapat memiliki banyak pembayaran.
- Pembayaran yang sudah tercatat **tidak dapat dihapus**. Alasannya: menjaga jejak audit penerimaan uang, menjaga akuntabilitas setelah konfirmasi pembayaran mungkin sudah dikirim ke murid/wali, mempertahankan status turunan yang dihitung dari seluruh record, dan mencegah penghapusan bukti selisih kas.
- Riwayat pembayaran tersimpan per tagihan dan per murid.
- Halaman detail tagihan/riwayat pembayaran menampilkan tombol **Catat pembayaran koreksi** dan teks bantuan yang menjelaskan alasan larangan hapus beserta jalur koreksinya.

**Pembayaran koreksi (wayout salah input):**

1. Pengelola tidak mencari tombol hapus, melainkan membuka tagihan lalu memilih **Catat pembayaran koreksi**.
2. Pengelola mengisi nominal koreksi, tanggal, dan catatan alasan (misalnya "koreksi salah input nominal").
3. Sistem menyimpan record baru; record asli tetap utuh di riwayat.
4. Sistem menghitung ulang total pembayaran, sisa tagihan, dan status dari seluruh record (termasuk koreksi).
5. Jika perlu, pengelola mengirim konfirmasi pembayaran untuk record koreksi lewat **Kirim konfirmasi pembayaran WA**.
6. Jika koreksi membuat total pembayaran ≥ total tagihan, status **Lunas** dan sisa tampil `Rp0`; kelebihan bayar diselesaikan manual di luar aplikasi.

### 5.5 Kirim Tagihan WhatsApp

- Setiap tagihan memiliki tombol **Kirim tagihan WA**.
- Tombol membuka `wa.me` dengan nomor WhatsApp murid dan pesan tagihan yang sudah dirender.
- Aplikasi tidak mengirim pesan otomatis; pengelola tetap menekan kirim di WhatsApp.
- Tombol aktif hanya jika murid memiliki nomor WhatsApp yang valid. Jika tidak, tombol disabled dengan alasan.
- Mengirim tagihan tidak mengubah status bayar.

**Template default:**

`halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.`

**Placeholder yang didukung:**

- `{nama_murid}` — nama murid pada tagihan.
- `{nomor_invoice}` — nomor invoice tagihan.
- `{tanggal_awal}` — tanggal absen pertama pada tagihan, format tanggal Indonesia.
- `{tanggal_akhir}` — tanggal absen terakhir pada tagihan, format tanggal Indonesia.
- `{total}` — total tagihan dalam Rupiah, misalnya `Rp1.200.000`.

Template disimpan di `Pengaturan` (`tagihan_template`), diisi seeder, dapat diubah di menu **Pesan WhatsApp** (item overflow tersendiri) pada **Template Tagihan**, dan memiliki pratinjau serta tombol **Kembalikan default**. Halaman edit menampilkan info **Placeholder tersedia** beserta artinya. Template ikut export-import CSV dan dikembalikan ke default saat Reset Data.

### 5.6 Kirim Konfirmasi Pembayaran WhatsApp

- Setiap record `PembayaranTagihan` pada riwayat pembayaran tagihan memiliki tombol **Kirim konfirmasi pembayaran WA**.
- Tombol membuka `wa.me` dengan nomor WhatsApp murid dan pesan konfirmasi pembayaran yang sudah dirender.
- Aplikasi tidak mengirim pesan otomatis; pengelola tetap menekan kirim di WhatsApp.
- Tombol aktif hanya jika murid memiliki nomor WhatsApp yang valid. Jika tidak, tombol disabled dengan alasan.
- Mengirim konfirmasi tidak mengubah nominal, tanggal, catatan, status tagihan, atau data pembayaran.

**Template default:**

`halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.`

**Placeholder yang didukung:**

- `{nama_murid}` — nama murid pada tagihan.
- `{nomor_invoice}` — nomor invoice tagihan.
- `{nominal}` — nominal pembayaran yang dicatat, dalam Rupiah, misalnya `Rp500.000`.
- `{tanggal_bayar}` — tanggal pembayaran pada record, format tanggal Indonesia.
- `{sisa_tagihan}` — sisa tagihan setelah pembayaran ini, dihitung dari total tagihan dikurangi seluruh pembayaran, dalam Rupiah; `Rp0` jika sudah lunas atau lebih bayar.

Template disimpan di `Pengaturan` (`konfirmasi_pembayaran_template`), diisi seeder, dapat diubah di menu **Pesan WhatsApp** (item overflow tersendiri) pada **Template Konfirmasi Pembayaran Murid**, dan memiliki pratinjau serta tombol **Kembalikan default**. Halaman edit menampilkan info **Placeholder tersedia** beserta artinya. Template ikut export-import CSV dan dikembalikan ke default saat Reset Data.

### 5.7 Daftar dan Detail

- Daftar tagihan menampilkan nomor invoice, murid, periode, total, dan status turunan.
- Daftar tagihan belum lunas dipakai untuk memprioritaskan penagihan.
- Halaman detail tagihan menampilkan rincian sesi, total, sisa piutang, riwayat pembayaran (masing-masing dengan tombol **Kirim konfirmasi pembayaran WA**), tombol **Kirim tagihan WA**, tombol **Catat pembayaran koreksi**, serta teks bantuan alasan pembayaran tidak dapat dihapus dan jalur koreksinya.
- Halaman detail murid juga menampilkan tagihan dan riwayat pembayaran murid tersebut.

---

## 6. Honor Tutor

**Tujuan:** membayar honor tutor per sesi secara transparan, tanpa rekap dan tanpa penguncian periode.

### 6.1 Dasar Perhitungan

- Honor dihitung dari `honor_tutor` pada masing-masing jadwal.
- Hanya jadwal yang memiliki presensi yang dapat dibayar.
- Honor **tidak bergantung** pada pembayaran murid. Tagihan yang belum lunas tidak menahan honor tutor.
- Tagihan tanpa diskon/penyesuaian tidak mengubah honor tutor.

### 6.2 Cara Kerja

1. Pengelola membuka **Keuangan → Honor Tutor**, atau menekan **Bayar honor** dari halaman detail tutor.
2. Jika dibuka dari detail tutor, tutor sudah terpilih (*prefilled*). Jika dibuka dari menu Keuangan, pengelola memilih tutor.
3. Pengelola mengatur filter rentang tanggal (tanggal awal–akhir; default bulan berjalan).
4. Sistem menampilkan sesi terlaksana milik tutor tersebut dalam rentang tanggal yang belum dibayar honor-nya.
5. Setiap baris menampilkan checkbox, tanggal, jam, murid, mata pelajaran, dan honor tutor.
6. Pengelola mencentang sesi mana saja yang ingin dibayar. Tidak harus semua sesi dalam rentang tanggal.
7. Total honor sesi terpilih dihitung otomatis: `Σ honor_tutor` dari jadwal yang dicentang.
8. Data rekening tutor ditampilkan pada layar pembayaran.
9. Pengelola menekan **Bayar honor**, mengisi tanggal bayar (default hari ini), lalu mengonfirmasi.
10. Sistem menyimpan satu `PembayaranHonor` beserta `DetailPembayaranHonor` untuk setiap sesi terpilih.
11. Sesi terpilih hilang dari daftar belum dibayar dan tampil di riwayat honor tutor.
12. Setiap pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA**.

### 6.3 Aturan

- Satu jadwal hanya boleh masuk ke satu pembayaran honor; relasi unik mencegah pembayaran ganda.
- Pembayaran honor yang sudah disimpan **tidak dapat dihapus** dan bersifat final. Jika terjadi kekeliruan, selesaikan selisih secara manual di luar aplikasi dengan bukti tertulis (misalnya percakapan WhatsApp); koreksi pembayaran honor belum tersedia di MVP.
- Tidak ada metode pembayaran atau nomor referensi.
- Tidak ada rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode.
- Filter rentang tanggal tidak disimpan; ia hanya menyaring tampilan.
- Sesi dianggap belum dibayar bila belum memiliki `DetailPembayaranHonor`, dan sudah dibayar bila sudah memilikinya.
- Riwayat honor tutor menampilkan sesi yang sudah dibayar beserta pembayarannya.

### 6.4 Kirim Konfirmasi Honor WhatsApp

- Setiap record `PembayaranHonor` pada riwayat pembayaran honor memiliki tombol **Kirim konfirmasi honor WA**.
- Tombol membuka `wa.me` dengan nomor WhatsApp tutor dan pesan konfirmasi honor yang sudah dirender.
- Aplikasi tidak mengirim pesan otomatis; pengelola tetap menekan kirim di WhatsApp.
- Tombol aktif hanya jika tutor memiliki nomor WhatsApp yang valid. Jika tidak, tombol disabled dengan alasan.
- Mengirim konfirmasi tidak mengubah tanggal, total, detail sesi, atau data pembayaran honor.

**Template default:**

`halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.`

**Placeholder yang didukung:**

- `{nama_tutor}` — nama tutor pada pembayaran honor.
- `{jumlah_sesi}` — jumlah sesi (`DetailPembayaranHonor`) dalam pembayaran honor.
- `{tanggal_awal}` — tanggal sesi paling awal dalam pembayaran, format tanggal Indonesia.
- `{tanggal_akhir}` — tanggal sesi paling akhir dalam pembayaran, format tanggal Indonesia.
- `{total}` — total pembayaran honor dalam Rupiah, misalnya `Rp900.000`.
- `{tanggal_bayar}` — tanggal pembayaran honor, format tanggal Indonesia.

Template disimpan di `Pengaturan` (`pembayaran_honor_template`), diisi seeder, dapat diubah di menu **Pesan WhatsApp** (item overflow tersendiri) pada **Template Konfirmasi Honor Tutor**, dan memiliki pratinjau serta tombol **Kembalikan default**. Halaman edit menampilkan info **Placeholder tersedia** beserta artinya. Template ikut export-import CSV dan dikembalikan ke default saat Reset Data.

---

## 7. Hubungan dengan Dashboard

Dashboard memakai data keuangan sebagai daftar tindakan:

| Kartu | Isi | Tautan |
|---|---|---|
| Jadwal belum ditagih | Sesi terlaksana yang belum masuk tagihan. | **Buat Tagihan** |
| Tagihan belum lunas | Tagihan yang belum lunas, beserta total piutang. | **Tagihan Murid** |
| Honor terutang | Sesi terlaksana yang belum dibayar honor-nya. | **Honor Tutor** |

Aksi cepat **Catat pembayaran** dan **Bayar honor tutor** membuka alur yang sama seperti di menu Keuangan.

---

## 8. Aturan Perhitungan

| Perhitungan | Rumus |
|---|---|
| Nilai jadwal | `tarif_murid` yang ditetapkan saat pembuatan jadwal |
| Subtotal tagihan | `Σ nilai_pertemuan` dari jadwal yang ditagihkan |
| Total tagihan | `subtotal_tagihan` |
| Piutang | `total_tagihan - total_pembayaran` |
| Honor tutor per sesi | `honor_tutor` pada jadwal |
| Honor terutang | `Σ honor_tutor` jadwal yang memiliki presensi dan belum memiliki `DetailPembayaranHonor` |
| Total pembayaran honor | `Σ honor` pada detail pembayaran honor |

---

## 9. Field Ringkas

Rincian lengkap ada di [INPUT_FIELDS.md](INPUT_FIELDS.md) bagian 8–12.

**Tagihan**

- Wajib: murid dan minimal satu sesi terlaksana yang belum ditagih.
- Opsional: catatan, serta filter **Sejak–Sampai** yang tidak disimpan.
- Otomatis: nomor invoice, periode (tanggal absen pertama dan terakhir), subtotal, total, dan `created_at`.

**Detail tagihan**

- Baris jadwal: jadwal, deskripsi otomatis, nilai dari tarif murid, dan subtotal.
- Tidak ada baris manual.

**Pembayaran tagihan**

- Wajib: tagihan dan nominal.
- Opsional: tanggal (default hari ini) dan catatan.

**Pembayaran koreksi**

- Wajib: tagihan dan nominal koreksi.
- Opsional: tanggal (default hari ini) dan catatan alasan (misalnya alasan salah input).
- Record baru; record asli tidak dihapus dan tetap tampil di riwayat.

**Pembayaran honor**

- Wajib: tutor dan minimal satu sesi terlaksana yang belum dibayar.
- Opsional: tanggal (default hari ini).
- Otomatis: total dan daftar sesi dari centang.

**Detail pembayaran honor**

- Pembayaran honor, jadwal dengan presensi, dan nominal honor.
- Satu jadwal hanya boleh muncul sekali.

---

## 10. Model Data

| Entitas | Field utama | Relasi dan aturan |
|---|---|---|
| **Tagihan** | id, nomor, murid_id, periode_mulai, periode_akhir, subtotal, total, catatan, created_at | Milik satu murid. Tidak memiliki field status. |
| **DetailTagihan** | id, tagihan_id, jadwal_id, nilai_pertemuan, subtotal | Satu jadwal hanya boleh masuk ke satu tagihan. |
| **PembayaranTagihan** | id, tagihan_id, tanggal, nominal, catatan | Milik satu tagihan; mendukung cicilan. |
| **PembayaranHonor** | id, tutor_id, tanggal, total | Milik satu tutor; membayar banyak sesi. |
| **DetailPembayaranHonor** | id, pembayaran_honor_id, jadwal_id, honor | Satu jadwal hanya boleh muncul sekali. |

**Relasi:**

- Satu murid memiliki banyak tagihan.
- Satu tagihan memiliki banyak detail dan banyak pembayaran.
- Satu tutor memiliki banyak pembayaran honor.
- Satu pembayaran honor memiliki banyak detail sesi.

**Hapus data:** entitas transaksi (Tagihan, DetailTagihan, PembayaranTagihan, PembayaranHonor, DetailPembayaranHonor) tidak memakai soft delete dan tidak memiliki aksi hapus pengguna. Pembayaran yang sudah tercatat tidak dapat dihapus agar jejak audit, akuntabilitas, dan status turunan tetap utuh; salah input dikoreksi dengan mencatat **pembayaran koreksi** sebagai record baru. Jika jadwal yang sudah bertransaksi dihapus, jadwal tersebut di-soft-delete dan transaksinya tetap utuh.

---

## 11. Kasus Tepi

| Kasus | Perilaku |
|---|---|
| Jadwal belum memiliki presensi | Tidak muncul di **Buat Tagihan** dan tidak muncul di daftar honor. |
| Jadwal sudah masuk tagihan | Tidak muncul lagi di **Buat Tagihan**, walau tagihannya belum lunas. |
| Murid belum dipilih | Daftar sesi belum ditampilkan; tagihan tidak dapat dibuat. |
| Tidak ada sesi pada rentang tanggal | Daftar kosong dan tagihan tidak dapat dibuat. |
| Sesi murid berbeda | Tidak dapat dicampur dalam satu tagihan. |
| Hanya satu sesi dipilih | Periode tagihan berisi tanggal yang sama untuk awal dan akhir. |
| Tagihan belum dibayar sama sekali | Status **Belum Bayar**. |
| Pembayaran sebagian | Status **Sebagian**; sisa tampil sebagai piutang. |
| Total pembayaran mencapai atau melebihi total tagihan | Status **Lunas**. |
| Pembayaran murid belum lunas | Tidak menahan pembayaran honor tutor. |
| Sesi sudah dibayar honor-nya | Hilang dari daftar belum dibayar dan muncul di riwayat honor. |
| Tarif jadwal diubah setelah tagihan dibuat | Tagihan lama tidak berubah; tarif baru hanya untuk jadwal baru. |
| Rentang tanggal pada Buat Tagihan diubah | Hanya menyaring tampilan; tidak mengubah data. |
| Pembayaran salah input | Record asli tidak dapat dihapus; pengelola menekan **Catat pembayaran koreksi**, mengisi nominal koreksi, tanggal, dan alasan; sistem menghitung ulang total pembayaran, sisa, dan status dari seluruh record. |
| Murid dinonaktifkan | Tagihan dan riwayat pembayaran tetap ada; jadwal murid ikut **Nonaktif**, tetapi transaksi lama tidak berubah. |
| Murid tidak memiliki nomor WhatsApp valid | Tombol **Kirim tagihan WA** dan **Kirim konfirmasi pembayaran WA** disabled dengan alasan. |
| Tutor tidak memiliki nomor WhatsApp valid | Tombol **Kirim konfirmasi honor WA** disabled dengan alasan. |
| Tagihan sudah lunas atau lebih bayar | `{sisa_tagihan}` pada konfirmasi pembayaran bernilai `Rp0`. |
| Konfirmasi pembayaran atau honor dikirim | Hanya membuka WhatsApp; data pembayaran, status tagihan, dan nominal tidak berubah. |

---

## 12. Di Luar Cakupan MVP

Hal berikut sengaja tidak dibuat:

- Jenis tagihan atau siklus penagihan (per pertemuan, mingguan, bulanan, manual).
- Tagihan manual atau layanan tambahan di luar jadwal.
- Jatuh tempo dan pengingat tagihan otomatis.
- Diskon, penyesuaian, dan alokasi diskon.
- Data wali.
- Metode pembayaran dan nomor referensi pada pembayaran tagihan maupun honor.
- Status tagihan sebagai field tersimpan.
- Rekap honor, status Draft/Disetujui/Dibayar, bonus, potongan, atau penguncian periode.
- Paket les prabayar.
- Laporan laba-rugi, grafik pendapatan, atau analitik keuangan.
- Penghapusan pembayaran yang sudah tercatat.
- Pengiriman pesan WhatsApp otomatis (pengingat, tagihan, konfirmasi pembayaran murid, konfirmasi honor tutor).

---

## 13. Dokumen Terkait

- [README.md](README.md) — acuan produk utama, termasuk bagian 6.7–6.9 dan model data.
- [USER_JOURNEY.md](USER_JOURNEY.md) — alur penagihan, pembayaran murid, dan pembayaran honor (bagian 7–9).
- [NAVIGATION.md](NAVIGATION.md) — posisi menu Keuangan dan submenunya.
- [INPUT_FIELDS.md](INPUT_FIELDS.md) — field tagihan, detail tagihan, pembayaran, dan honor (bagian 8–12).
- [PAIN_POINTS.md](PAIN_POINTS.md) — konteks masalah operasional yang diselesaikan.
