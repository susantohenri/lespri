# Menu dan Navigasi — lespri

Dokumen ini menjelaskan menu utama dan cara berpindah antarbagian aplikasi. Aplikasi hanya digunakan oleh Pengelola Les/Admin dan dibuka langsung ke Dashboard tanpa login.

## Navigasi Utama

Navigasi bawah memiliki lima menu:

| Menu | Isi dan tujuan |
|---|---|
| **Dashboard** | Layar awal; menampilkan jadwal hari ini, tagihan dan honor yang perlu ditindaklanjuti, peringatan dasar, serta aksi cepat. |
| **Murid** | Daftar dan pengelolaan data murid. Detail murid berisi biodata, jadwal mendatang dan riwayat jadwal, tagihan, serta pembayaran. |
| **Tutor** | Daftar dan pengelolaan tutor. Detail tutor berisi kompetensi, ketersediaan, jadwal mendatang, riwayat honor, dan tabel jadwal cocok diassign dengan tombol Assign. |
| **Jadwal** | Agenda harian, tampilan mingguan, dan daftar jadwal. Detail jadwal menyediakan presensi setelah sesi berakhir, ubah jadwal, aktifkan/nonaktifkan jadwal, serta ganti tutor. |
| **Keuangan** | Akses ke **Buat Tagihan**, **Tagihan Murid** (status bayar tagihan dihitung dari record pembayaran), dan **Honor Tutor**. |

## Dashboard

Dashboard adalah layar pertama yang terbuka. Dashboard berfungsi sebagai daftar kerja, bukan layar analitik:

- Jadwal hari ini dengan aksi untuk mengisi presensi setelah sesi berakhir, menonaktifkan jadwal, atau tombol **Kirim pengingat WA** yang membuka WhatsApp tutor dengan pesan pengingat siap kirim.
- Sesi terlaksana (jadwal memiliki presensi) yang belum ditagihkan.
- Tagihan belum lunas.
- Honor tutor terutang (sesi terlaksana yang belum dibayar honor-nya).
- Peringatan jadwal lewat lebih dari tiga hari yang masih **Aktif** dan belum memiliki presensi (belum diisi presensi atau belum dinonaktifkan), serta backup terakhir lebih dari tujuh hari.
- Aksi cepat: buat jadwal, tambah murid, catat pembayaran, bayar honor tutor, dan export backup.
- Saat data masih kosong, tersedia ajakan **Impor dari spreadsheet** yang membuka alur Import Excel (AI), di samping pilihan menambah data manual.

## Alur dari Detail

### Detail Murid

- **Daftar jadwal** membuka jadwal milik murid.
- **Riwayat jadwal** menampilkan jadwal sebelumnya beserta presensi (bila sesi terselenggara) dan Catatan pertemuan.
- **Tagihan dan pembayaran** membuka transaksi keuangan milik murid.
- Aksi cepat dapat membuka formulir untuk membuat jadwal atau tagihan dengan data murid sudah terisi.

### Detail Tutor

- **Kompetensi** dan **Ketersediaan** membuka data terkait tutor. Di form Kompetensi Tutor, pemilih mapel menyediakan aksi **+ Tambah mata pelajaran** untuk membuat mapel baru tanpa keluar dari form; setelah disimpan, mapel baru langsung terpilih dan tutor tetap terisi.
- **Jadwal cocok diassign** menampilkan tabel jadwal mendatang berstatus **Aktif** yang belum memiliki tutor dan lolos kriteria kecocokan, dengan tombol **Assign** per baris. Kriteria lengkap ada di [README.md](README.md) bagian 7.2.
- **Jadwal mendatang** membuka jadwal yang akan dijalankan tutor.
- **Bayar honor** membuka halaman **Honor Tutor** dengan tutor ini sudah dipilih (prefilled); pengelola dapat mengatur rentang tanggal dan mencentang sesi yang ingin dibayar.
- **Riwayat honor** membuka sesi yang sudah dibayar beserta riwayat pembayaran honor tutor; setiap pembayaran memiliki tombol **Kirim konfirmasi honor WA**.

### Detail Jadwal

- **Presensi dan Catatan pertemuan** hanya tersedia setelah sesi berakhir dan hanya untuk sesi yang terselenggara, untuk mencatat jam aktual serta Catatan pertemuan. Setelah presensi disimpan, sesi tercatat terlaksana dan jadwal siap ditagih serta menjadi dasar perhitungan honor; status jadwal tetap **Aktif/Nonaktif**.
- **Ubah jadwal** untuk memperbarui waktu atau detail jadwal. Pemilih mapel di form jadwal menyediakan aksi **+ Tambah mata pelajaran** untuk membuat mapel baru tanpa keluar dari form; setelah disimpan, mapel baru langsung terpilih dan isian jadwal tetap. Jika perubahan tanggal, jam mulai, atau jam selesai membuat tutor terpilih tidak tersedia, penyimpanan ditolak dengan pesan untuk mengubah waktu atau memilih tutor lain.
- **Nonaktifkan jadwal** untuk menyembunyikan jadwal dari agenda aktif, misalnya sesi tidak terselenggara. Tidak mengubah status murid.
- **Aktifkan jadwal** untuk mengaktifkan kembali jadwal **Nonaktif** selama murid berstatus **Aktif**.
- **Ganti tutor** untuk mengubah tutor pada jadwal mendatang. Tutor yang tidak tersedia pada waktu jadwal tampil disabled dan tidak dapat dipilih.

### Keuangan

Rincian menu dan isinya ada di [KEUANGAN.md](KEUANGAN.md).

- **Buat Tagihan** digunakan untuk memilih murid, mengatur filter **Sejak–Sampai**, lalu memilih sesi terlaksana (jadwal yang memiliki presensi) yang belum masuk tagihan. Satu tagihan hanya untuk satu murid; total tagihan sama dengan subtotal.
- **Tagihan Murid** digunakan untuk melihat daftar tagihan, mencatat cicilan, melihat piutang, mengirim tagihan lewat tombol **Kirim tagihan WA**, dan mengirim konfirmasi tiap pembayaran lewat tombol **Kirim konfirmasi pembayaran WA** ke WhatsApp murid. Tidak ada jenis tagihan, jatuh tempo, diskon, penyesuaian, metode pembayaran, atau nomor referensi.
- **Honor Tutor** menampilkan sesi terlaksana (jadwal yang memiliki presensi) milik tutor yang belum dibayar honor-nya, dengan filter rentang tanggal. Halaman dapat dibuka dari menu Keuangan atau aksi **Bayar honor** di detail tutor; jika dibuka dari detail tutor, tutor otomatis terpilih. Pengelola mencentang sesi yang ingin dibayar, lalu mencatat tanggal pembayaran. Setiap pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA** ke WhatsApp tutor.

## Menu Overflow

Menu overflow **⋮** berada di pojok kanan atas. Menu ini berisi:

| Menu | Tujuan |
|---|---|
| **Mata Pelajaran** | Mengelola katalog mata pelajaran (nama saja, tanpa status/jenjang). Penghapusan: tanpa relasi di-hard delete; yang masih dirujuk tidak dapat dihapus. |
| **Export-Import Data** | Membuat backup CSV, memulihkan data, memindahkan data, atau mengimpor spreadsheet lama (Excel/CSV) dengan bantuan AI. |
| **Pengaturan** | Mengatur preferensi aplikasi, template pesan WhatsApp (pengingat, tagihan, konfirmasi pembayaran murid, konfirmasi honor tutor), dan Reset Data dengan backup dan konfirmasi. |

**Import Excel (AI):**

- Menerima `.xlsx`, `.xls`, dan `.csv`; pengelola memilih sheet/range dan baris header.
- AI memetakan kolom ke field aplikasi. Urutan penyedia: **kilo.ai**, lalu **duck.ai** bila kilo.ai gagal atau melewati batas waktu; tidak memakai API key.
- Bila kedua penyedia tidak tersedia, pemetaan kolom dapat dilakukan manual tanpa AI.
- Wajib pratinjau sebelum menyimpan: entitas target, pemetaan kolom, baris valid/gagal, peringatan, dan data yang perlu dikoreksi.
- Mode onboarding memakai **Gabung** (tambah data baru, lewati/perbarui yang cocok setelah konfirmasi). Restore penuh tetap lewat backup CSV.
- Hanya sheet/range terpilih yang dikirim ke layanan AI setelah pengelola menyetujui; hasil AI divalidasi ulang sebelum masuk database.

## Pengingat WhatsApp

- Setiap jadwal **Aktif** dengan tutor dan nomor WhatsApp valid memiliki dua pengingat lokal: **30 menit sebelum jam mulai** dan **saat jam selesai**.
- Notifikasi menampilkan pesan yang sudah dirender dan aksi **Chat tutor** ke `https://wa.me/{nomor}?text={pesan}` serta aksi **Salin pesan**.
- Template diisi seeder dan dapat diubah di **Pengaturan → Pesan WhatsApp**. Halaman edit menampilkan info **Placeholder tersedia** beserta artinya: `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, `{jam:menit}` (jam mulai format `HH:mm`).
- Pengingat dijadwalkan ulang saat jadwal diubah, tutor diganti, dinonaktifkan, atau dihapus.
- Aplikasi tidak mengirim pesan otomatis; pengelola mengirim dari WhatsApp. Pengingat memerlukan izin notifikasi Android.
- Setiap jadwal hari ini di Dashboard memiliki tombol **Kirim pengingat WA** untuk mengirim ulang pengingat secara manual lewat `wa.me` tutor dengan template pengingat 30 menit yang sudah dirender. Tombol aktif hanya untuk jadwal **Aktif** dengan tutor dan nomor WhatsApp valid, dan tidak mengubah jadwal pengingat otomatis.

## Pesan Transaksi WhatsApp

- **Tagihan:** Setiap tagihan memiliki tombol **Kirim tagihan WA** yang membuka `wa.me` murid dengan template tagihan yang sudah dirender. Template default: `halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.` Placeholder: `{nama_murid}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`. Pengiriman tagihan tidak mengubah status bayar.
- **Konfirmasi pembayaran murid:** Setiap record `PembayaranTagihan` pada riwayat pembayaran tagihan memiliki tombol **Kirim konfirmasi pembayaran WA** yang membuka `wa.me` murid dengan template yang sudah dirender. Template default: `halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.` Placeholder: `{nama_murid}`, `{nomor_invoice}`, `{nominal}`, `{tanggal_bayar}`, `{sisa_tagihan}`. Jika tagihan sudah lunas atau lebih bayar, `{sisa_tagihan}` bernilai `Rp0`. Mengirim konfirmasi tidak mengubah nominal, status tagihan, atau data pembayaran.
- **Konfirmasi honor tutor:** Setiap record `PembayaranHonor` pada riwayat honor tutor memiliki tombol **Kirim konfirmasi honor WA** yang membuka `wa.me` tutor dengan template yang sudah dirender. Template default: `halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.` Placeholder: `{nama_tutor}`, `{jumlah_sesi}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`, `{tanggal_bayar}`. Mengirim konfirmasi tidak mengubah data pembayaran honor.
- Ketiga tombol hanya aktif jika penerima (murid atau tutor) memiliki nomor WhatsApp valid; jika tidak, tombol disabled dengan alasan. Aplikasi tidak mengirim pesan otomatis.
- Semua template diisi seeder dan dapat diubah di **Pengaturan → Pesan WhatsApp** pada bagian masing-masing template. Halaman edit menampilkan info **Placeholder tersedia** beserta artinya, pratinjau data contoh, dan tombol **Kembalikan default**. Template ikut export-import CSV dan dikembalikan ke default saat Reset Data.

## Status Murid dan Jadwal

- Status murid dan jadwal hanya **Aktif** atau **Nonaktif**.
- Saat murid diubah menjadi **Nonaktif**, semua jadwalnya ikut menjadi **Nonaktif**.
- Menonaktifkan atau mengaktifkan jadwal tidak mengubah status murid.
- Saat murid diaktifkan kembali, jadwal tetap **Nonaktif** dan dapat diaktifkan manual selama murid **Aktif**.
- Pelaksanaan sesi dicatat lewat **Presensi**, bukan lewat status jadwal.

## Data Master Jenjang

- Jenjang adalah data master hasil seeder berisi **SD, SMP, SMA**.
- Jenjang dipilih dari daftar tersebut pada data murid dan kompetensi tutor.
- Tidak ada menu pengelolaan, status, atau aksi hapus untuk jenjang.
- Saat Reset Data, jenjang diisi ulang oleh seeder.

## Hapus Data (Hard Delete dan Soft Delete)

Aksi hapus berlaku untuk Murid, Tutor, KompetensiTutor, KetersediaanTutor, dan Jadwal:

- **Tanpa relasi:** record di-hard delete permanen dan tidak ikut diekspor.
- **Masih berelasi:** record di-soft-delete dengan mengisi `deleted_at` dan tetap disimpan untuk relasi historis.
- **MataPelajaran:** tanpa relasi di-hard delete permanen; yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus (hard maupun soft delete) dan tidak memiliki `deleted_at`.
- Record soft-deleted tidak muncul di daftar, pencarian, filter, pilihan formulir, rekomendasi tutor, dashboard, dan perhitungan aktif.
- **Export:** record soft-deleted tetap disertakan karena masih dirujuk record lain; record tanpa relasi sudah di-hard delete.
- **Import:** nilai `deleted_at` dipertahankan sehingga record tetap tersembunyi dari daftar aktif.
- **Reset Data:** hard delete seluruh database, termasuk record soft-deleted; data jenjang diisi ulang oleh seeder (SD, SMP, SMA).
- **Tidak berlaku untuk:** Presensi dan entitas transaksi (Tagihan, DetailTagihan, PembayaranTagihan, PembayaranHonor, DetailPembayaranHonor).

## Ringkasan Struktur Navigasi

```text
Aplikasi dibuka
└─ Dashboard

Navigasi bawah
├─ Dashboard
├─ Murid
│  └─ Detail Murid
│     ├─ Daftar jadwal dan riwayat jadwal
│     └─ Tagihan dan pembayaran
├─ Tutor
│  └─ Detail Tutor
│     ├─ Kompetensi dan ketersediaan
│     ├─ Jadwal cocok diassign (tabel + tombol Assign)
│     ├─ Jadwal mendatang
│     ├─ Bayar honor (tutor prefilled)
│     └─ Riwayat honor
├─ Jadwal
│  └─ Detail Jadwal
│     ├─ Presensi dan Catatan pertemuan (setelah sesi berakhir)
│     ├─ Ubah jadwal
│     ├─ Aktifkan jadwal
│     ├─ Nonaktifkan jadwal
│     └─ Ganti tutor
└─ Keuangan
   ├─ Buat Tagihan
   ├─ Tagihan Murid
   └─ Honor Tutor

Menu overflow ⋮ (pojok kanan atas)
├─ Mata Pelajaran
├─ Export-Import Data
├─ Pengaturan
│  ├─ Pesan WhatsApp
│  └─ Reset Data
```

## Cakupan MVP

- Dashboard, Murid, Tutor, Jadwal, Keuangan (Buat Tagihan, Tagihan Murid, Honor Tutor), Mata Pelajaran, Export-Import Data (backup/restore CSV dan import Excel berbantuan AI untuk onboarding), Pengingat WhatsApp 30 menit sebelum sesi dan saat sesi selesai, pengiriman tagihan serta konfirmasi pembayaran dan honor lewat WhatsApp, Pengaturan, dan Reset Data. Aksi hapus: record tanpa relasi di-hard delete, record berelasi di-soft-delete (`deleted_at`), kecuali MataPelajaran yang masih dirujuk (tidak dapat dihapus).

Acuan produk utama: [README.md](README.md). Alur penggunaan rinci: [USER_JOURNEY.md](USER_JOURNEY.md).
