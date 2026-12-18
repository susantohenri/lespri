# Spesifikasi Field Input — lespri

Dokumen ini menjelaskan field yang perlu diisi atau dipilih pada setiap formulir aplikasi lespri. Acuan produk utama tetap [README.md](README.md).

## Prinsip Umum

- Mudah diingat: field wajib dibuat minimal dan lapisan opsional dapat dilengkapi nanti dari halaman detail.
- Nama adalah satu-satunya field wajib untuk master data murid, tutor, dan mata pelajaran.
- Transaksi cukup mewajibkan pilihan inti dan nominal.
- Pilihan selalu berasal dari data aktif yang tersedia; pengguna tidak perlu mengetik nama murid, tutor, mata pelajaran, atau jadwal yang sudah ada.
- Jenjang adalah data master hasil seeder berisi SD, SMP, dan SMA. Pengguna hanya memilih dari daftar jenjang tersebut; tidak ada form tambah, ubah, atau hapus jenjang.
- Data yang sebelumnya dipilih akan langsung terisi pada formulir berikutnya bila relevan.
- Nilai default dipakai saat membuat record baru.
- Pesan validasi muncul saat pengguna meninggalkan field atau saat submit, bukan setiap kali mengetik.
- Nominal berupa angka Rupiah tanpa desimal dan ditampilkan dengan pemisah ribuan.

---

## 1. Murid

**Wajib diisi:**

- Nama.

**Opsional:**

- Jenjang: pilih dari data master jenjang hasil seeder (SD, SMP, SMA).
- Kelas.
- Alamat atau lokasi belajar.
- Telepon atau WhatsApp.
- Catatan kebutuhan belajar, preferensi jadwal, atau preferensi tutor.
- Status: Aktif atau Nonaktif. Default Aktif.

Nama dan telepon dipakai untuk pencarian. Jenjang dan status dipakai untuk filter.

Tanggal pendaftaran tidak perlu diisi; sistem memakai waktu pembuatan data.

Menonaktifkan murid membuat semua jadwal miliknya menjadi Nonaktif. Mengaktifkan kembali murid tidak mengaktifkan ulang jadwal secara otomatis.

---

## 2. Tutor

**Wajib diisi:**

- Nama.

**Opsional:**

- Telepon.
- Catatan.
- Domisili.
- Rekening untuk pembayaran honor.
- Status: Aktif atau Nonaktif. Default Aktif.

Tanggal bergabung tidak perlu diisi; sistem memakai waktu pembuatan data.

Telepon dipakai sebagai nomor WhatsApp untuk tautan pengingat jadwal. Jika kosong atau tidak valid, tautan pengingat dinonaktifkan.

Tutor boleh disimpan sebelum memiliki kompetensi atau ketersediaan. Namun, tutor yang belum memiliki kompetensi tidak akan muncul sebagai kandidat pencocokan jadwal.

---

## 3. Kompetensi Tutor

Setiap baris kompetensi milik satu tutor.

**Wajib dipilih atau diisi:**

- Tutor. Otomatis terisi saat dibuka dari halaman detail tutor.
- Mata pelajaran. Pilih dari mapel yang sudah terdaftar, atau gunakan aksi **+ Tambah mata pelajaran** bila mapel belum ada.
- Jenjang yang dilayani: pilih dari data master jenjang hasil seeder (SD, SMP, SMA).

**Tambah mata pelajaran dari form kompetensi:**

Jika mapel yang akan dipilih belum ada, aksi **+ Tambah mata pelajaran** membuka form ringkas tanpa meninggalkan form kompetensi:

- Nama mapel wajib diisi.
- Tidak ada pilihan jenjang maupun status pada form ini.
- Saat mengetik nama, sistem menampilkan mapel yang sudah ada dengan nama mirip. Jika nama sama persis (abaikan huruf besar/kecil dan spasi di awal/akhir), mapel yang ada langsung dipakai dan tidak membuat duplikat. Jika hanya mirip, pengguna dapat memilih mapel yang ada atau tetap membuat mapel baru.
- Setelah disimpan, pengguna kembali ke form kompetensi dengan tutor dan mapel baru sudah terpilih; pengguna tinggal memilih jenjang lalu menyimpan kompetensi.
- Jika dibatalkan, isi form kompetensi tetap seperti sebelumnya.

Tutor boleh memiliki beberapa baris kompetensi untuk mata pelajaran dan jenjang yang berbeda.

Alur **+ Tambah mata pelajaran** yang sama juga tersedia pada pemilih mapel di form buat/ubah Jadwal. Setelah mapel disimpan, pengguna kembali ke form jadwal dengan isian sebelumnya tetap utuh dan mapel baru langsung terpilih.

---

## 4. Ketersediaan Tutor

Setiap baris menunjukkan slot rutin mingguan milik satu tutor.

**Wajib dipilih atau diisi:**

- Tutor. Otomatis terisi saat dibuka dari halaman detail tutor.
- Hari.
- Jam mulai.
- Jam selesai, harus setelah jam mulai.

Ketersediaan tutor dipakai sebagai syarat saat memilih tutor pada jadwal. Tutor yang tidak memiliki slot yang mencakup tanggal, jam mulai, dan jam selesai jadwal tetap tampil di pilihan namun nonaktif (disabled) dan tidak dapat dipilih.

---

## 5. Mata Pelajaran

**Wajib diisi:**

- Nama.

Mata pelajaran tidak memiliki status atau jenjang.

Tarif murid dan honor tutor tidak disimpan pada mata pelajaran. Nilai tersebut diisi saat membuat atau mengubah jadwal.

Penghapusan mapel:

- Jika belum memiliki relasi jadwal atau kompetensi, mapel dihapus permanen.
- Jika masih dirujuk jadwal atau kompetensi, mapel tidak dapat dihapus.

Mata pelajaran juga dapat dibuat dari form Kompetensi Tutor maupun form buat/ubah Jadwal melalui aksi **+ Tambah mata pelajaran** pada pemilih mapel. Form ringkasnya hanya meminta Nama, dengan pemeriksaan nama mirip dan duplikat seperti alur tambah cepat.

---

## 6. Jadwal

**Wajib dipilih atau diisi:**

- Murid. Otomatis terisi jika jadwal dibuat dari detail murid.
- Mata pelajaran. Pilih dari mapel yang sudah terdaftar, atau gunakan aksi **+ Tambah mata pelajaran** bila mapel belum ada; setelah disimpan, isian jadwal tetap dan mapel baru langsung terpilih.
- Tanggal.
- Jam mulai.
- Jam selesai, harus setelah jam mulai.
- Tarif murid per pertemuan.
- Honor tutor per pertemuan.

**Opsional:**

- Tutor. Jadwal tetap sah tanpa tutor dan dapat diisi belakangan. Jika tutor dipilih, harus ada slot ketersediaan yang mencakup tanggal, jam mulai, dan jam selesai jadwal; jika tidak, penyimpanan ditolak dengan pesan untuk mengubah waktu atau memilih tutor lain. Tutor yang tidak cocok tampil disabled di pilihan.
- Lokasi: Rumah murid atau Lokasi lain. Rumah murid adalah default.
- Lokasi lain, berupa teks, wajib diisi jika lokasi dipilih sebagai Lokasi lain.
- Status: Aktif atau Nonaktif. Status berubah lewat aksi aktifkan atau nonaktifkan jadwal.
- Catatan.
- Alasan jika ada konflik bentrok jadwal yang dilanjutkan dengan override. Ketidakcocokan ketersediaan tutor tidak dapat di-override.
- Alasan perubahan jadwal saat jadwal diubah.

Setiap jadwal adalah satu sesi. Tidak ada opsi jadwal berulang, frekuensi, atau sampai tanggal.

Jadwal tanpa tutor dapat disimpan dan tutor dapat ditetapkan kemudian melalui halaman jadwal, detail tutor, atau aksi assign.

Status jadwal hanya Aktif atau Nonaktif. Presensi tidak mengubah status jadwal. Menonaktifkan murid membuat semua jadwal murid tersebut menjadi Nonaktif. Menonaktifkan jadwal tidak mengubah status murid.

---

## 7. Presensi

Presensi hanya diisi setelah sesi berakhir dan hanya untuk sesi yang benar-benar terselenggara.

**Dipilih otomatis atau lebih dulu:**

- Jadwal yang bersangkutan.

**Opsional:**

- Jam mulai aktual. Default mengikuti jam mulai jadwal.
- Jam selesai aktual. Default mengikuti jam selesai jadwal.
- Catatan: materi atau topik, pekerjaan rumah atau tugas, serta evaluasi belajar.

Presensi menandai sesi sebagai terlaksana. Sesi terlaksana menjadi dasar penagihan dan perhitungan honor. Jika sesi tidak terselenggara, presensi tidak dibuat dan jadwal dapat dinonaktifkan.

---

## 8. Tagihan

**Wajib dipilih atau diisi:**

- Murid. Satu tagihan hanya untuk satu murid.
- Minimal satu sesi terlaksana (jadwal dengan presensi) yang belum ditagihkan.

**Opsional:**

- Filter Sejak dan Sampai untuk menyaring daftar sesi. Filter tidak disimpan.
- Catatan.

Nomor invoice, periode (tanggal absen pertama dan terakhir), subtotal, total, dan waktu pembuatan (`created_at`) dibuat otomatis. Total tagihan sama dengan subtotal; tidak ada jenis tagihan, tanggal terbit, jatuh tempo, diskon, atau penyesuaian.

Tagihan tidak memiliki field status. Status pembayaran ditentukan dari catatan pembayaran:

- Belum Bayar: belum ada pembayaran.
- Sebagian: total pembayaran lebih kecil dari total tagihan.
- Lunas: total pembayaran sama atau lebih besar dari total tagihan.

Satu jadwal hanya boleh masuk satu tagihan.

---

## 9. Detail Tagihan

Detail tagihan berupa baris per sesi terlaksana dan dihitung otomatis dari sesi yang dipilih.

Setiap baris berisi:

- Jadwal yang ditagihkan.
- Deskripsi yang dibuat otomatis.
- Nilai yang diambil dari tarif murid pada jadwal.
- Subtotal baris yang dihitung otomatis.

Tidak ada baris manual, layanan tambahan, atau alokasi diskon.

---

## 10. Pembayaran Tagihan

**Wajib dipilih atau diisi:**

- Tagihan yang dibayar.
- Nominal pembayaran.

**Opsional:**

- Tanggal pembayaran. Default hari ini.
- Catatan.

Tidak ada metode pembayaran atau nomor referensi. Nilai nominal awal dapat diisi dengan sisa tagihan. Pembayaran cicilan didukung.

Pembayaran yang sudah tercatat tidak dapat dihapus. Koreksi dilakukan lewat pembayaran koreksi yang tercatat.

Setiap record pembayaran pada riwayat tagihan dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi pembayaran WA**; tombol hanya mengirim pesan dan tidak mengubah data pembayaran atau status tagihan.

---

## 11. Pembayaran Honor

Pembayaran honor dilakukan per sesi dan tidak memakai rekap honor.

**Wajib dipilih:**

- Tutor. Otomatis terisi jika dibuka dari detail tutor.
- Minimal satu sesi terlaksana milik tutor yang belum dibayar honor-nya.

**Opsional:**

- Tanggal pembayaran. Default hari ini.

Tidak ada metode pembayaran atau nomor referensi.

Sesi yang ditampilkan dapat disaring menurut rentang tanggal. Filter rentang tanggal tidak disimpan.

Total pembayaran dan daftar sesi dihitung otomatis dari sesi yang dicentang. Pembayaran honor yang sudah disimpan tidak dapat dihapus.

Setiap record pembayaran honor pada riwayat dapat dikirim konfirmasinya lewat tombol **Kirim konfirmasi honor WA**; tombol hanya mengirim pesan dan tidak mengubah data pembayaran honor.

---

## 12. Detail Pembayaran Honor

Detail pembayaran honor terbentuk otomatis dari sesi yang dicentang.

Setiap baris berisi:

- Pembayaran honor yang bersangkutan.
- Jadwal dengan presensi yang dicentang.
- Nominal honor dari jadwal tersebut.

Satu jadwal hanya boleh muncul sekali dalam detail pembayaran honor.

---

## 13. Pengaturan

Semua pengaturan bersifat opsional dan memakai default:

- Pengingat backup: 7 hari.
- Format tanggal: Format Indonesia.
- Mata uang: IDR.
- Template pesan pengingat WhatsApp 30 menit sebelum sesi. Default: `halo kak {nama_tutor}, jangan lupa hari ini jam {jam:menit} ada jadwal mengajar {nama_murid} di {lokasi}`.
- Template pesan pengingat saat sesi selesai. Default: `halo kak {nama_tutor}, setelah selesai sesi, jangan lupa absen sesuai format`.
- Template pesan tagihan WhatsApp. Default: `halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.`
- Template pesan konfirmasi pembayaran murid WhatsApp. Default: `halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.`
- Template pesan konfirmasi honor tutor WhatsApp. Default: `halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.`

Template pengingat memakai placeholder `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, dan `{jam:menit}` (jam mulai jadwal format 24 jam `HH:mm`, misalnya `15:30`). Template tagihan memakai placeholder `{nama_murid}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, dan `{total}` (total tagihan dalam Rupiah, misalnya `Rp1.200.000`). Template konfirmasi pembayaran murid memakai placeholder `{nama_murid}`, `{nomor_invoice}`, `{nominal}` (nominal pembayaran dalam Rupiah), `{tanggal_bayar}` (tanggal pembayaran, format tanggal Indonesia), dan `{sisa_tagihan}` (sisa tagihan setelah pembayaran dalam Rupiah; `Rp0` jika sudah lunas atau lebih bayar). Template konfirmasi honor tutor memakai placeholder `{nama_tutor}`, `{jumlah_sesi}` (jumlah sesi dalam pembayaran), `{tanggal_awal}` dan `{tanggal_akhir}` (tanggal sesi paling awal dan paling akhir dalam pembayaran, format tanggal Indonesia), `{total}` (total pembayaran honor dalam Rupiah), serta `{tanggal_bayar}` (tanggal pembayaran honor, format tanggal Indonesia). Halaman edit menampilkan info **Placeholder tersedia** berisi daftar placeholder beserta artinya di dekat field template. Template tidak boleh kosong dan memiliki pratinjau dengan data contoh serta tombol **Kembalikan default**. Template diisi seeder, dibaca saat pesan ditampilkan, ikut export-import CSV, dan dikembalikan ke default saat Reset Data.

Reset data bukan pengaturan. Aksi ini memerlukan konfirmasi ganda dan membuat backup otomatis sebelum data dihapus.

---

## Penghapusan Data

Penghapusan memeriksa apakah data masih dirujuk record lain:

- Jika tidak memiliki relasi, data dihapus permanen.
- Jika masih memiliki relasi, data disembunyikan dengan penanda penghapusan dan tidak tampil dalam daftar atau pilihan aktif.

Mata pelajaran adalah pengecualian:

- Mapel tanpa relasi dihapus permanen.
- Mapel yang masih dirujuk jadwal atau kompetensi tidak dapat dihapus, baik permanen maupun sebagai arsip.

Presensi dan transaksi keuangan tidak memiliki aksi hapus pengguna.

---

## Ringkasan Field Wajib per Formulir

| Formulir | Field wajib minimal |
|---|---|
| Murid | Nama |
| Tutor | Nama |
| Mata pelajaran | Nama |
| Kompetensi | Tutor, mata pelajaran, dan jenjang |
| Tambah mata pelajaran dari form Kompetensi Tutor atau Jadwal | Nama mapel |
| Ketersediaan | Tutor, hari, jam mulai, dan jam selesai |
| Jadwal | Murid, mata pelajaran, tanggal, jam mulai, jam selesai, tarif murid, dan honor tutor |
| Presensi | Jadwal; dipilih lebih dulu |
| Tagihan | Murid dan minimal satu sesi terlaksana yang belum ditagih |
| Pembayaran tagihan | Tagihan dan nominal |
| Pembayaran honor | Tutor dan minimal satu sesi terlaksana yang belum dibayar |
| Pengaturan | Tidak ada; semua memakai default |
