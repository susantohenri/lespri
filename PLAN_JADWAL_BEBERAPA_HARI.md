# Rencana: Membuat Jadwal untuk Beberapa Hari Sekaligus

Status: **Rencana — belum dieksekusi**
Tanggal: 24 Desember 2026
Acuan produk: [README.md](README.md), [FAQ.md](FAQ.md), [TEST_CASES.md](TEST_CASES.md)

## 1. Masalah

Kasus nyata: murid les Matematika tiap **Senin, Rabu, dan Jumat jam 16:00**.

Model data saat ini: satu record `Jadwal` = satu pola mingguan = **satu hari**. Akibatnya pengelola harus mengisi form Jadwal **3 kali** dan mengulang hampir semua isian:

| Isian | Diulang? |
|---|---|
| Murid, mapel, jam mulai, tarif, honor, tutor, lokasi, catatan | Ya (3×) |
| Hari | Berbeda tiap jadwal |

Sekitar 8 input per jadwal × 3 = 24–27 aksi. Belum ada tombol salin atau pilihan beberapa hari.

## 2. Tujuan

- Pengelola dapat membuat jadwal untuk beberapa hari (mis. Senin, Rabu, Jumat) dalam **satu kali input**.
- Hasilnya tetap **satu record `Jadwal` per hari**; tidak mengubah model data, presensi, tagihan, honor, atau pengingat.
- Perilaku lama (satu hari) tetap tersedia dan tidak berubah.

## 3. Opsi yang Dipertimbangkan

### Opsi A — Tombol **Salin jadwal** di detail jadwal

- Menyalin semua isian jadwal yang ada ke form Tambah Jadwal, lalu pengelola mengganti hari.
- Langkah: buka jadwal → **Salin jadwal** → ganti hari → simpan. Diulang untuk hari lain.
- Kelebihan: perubahan kecil, aman, berguna juga untuk jadwal berbeda hari dengan isian mirip.
- Kekurangan: tetap 3 kali buka form dan simpan untuk 3 hari.

### Opsi B — Pilih beberapa hari saat membuat jadwal (rekomendasi)

- Di form Tambah Jadwal, field **Hari** menjadi pilihan banyak (checkbox/panel chip): Senin, Rabu, Jumat.
- Satu kali isi murid, mapel, jam, tarif, honor, tutor, lokasi, catatan, lalu **Simpan** membuat 3 record `Jadwal` (satu per hari terpilih).
- Kelebihan: kasus utama selesai dalam satu form; langkah turun drastis.
- Kekurangan: perlu validasi bentrok dan ketersediaan tutor per hari, serta laporan hasil per hari.

### Rekomendasi

Kerjakan **Opsi B** untuk form Tambah Jadwal. Form Ubah Jadwal tetap memakai satu hari (mengubah satu jadwal tidak boleh mengubah hari jadwal lain), tetapi tambahkan **Salin jadwal** (Opsi A) di detail jadwal sebagai pelengkap murah. Bila ingin lebih kecil dulu, Opsi A bisa dikerjakan lebih awal.

## 4. Ruang Lingkup Opsi B

### 4.1 Form Tambah Jadwal

- Field **Hari** pada mode tambah menjadi multi-pilih (minimal satu hari wajib). Pada mode ubah tetap satu hari.
- Label: **Hari** dengan teks bantuan "Boleh pilih lebih dari satu hari".
- Semua field lain tetap satu kali isi: murid, mapel, jam mulai, jam selesai, tarif murid, honor tutor, tutor (opsional), lokasi belajar, catatan.
- Tombol **Simpan** membuat satu `Jadwal` per hari terpilih, dengan `createdAt` yang sama.

### 4.2 Validasi

Validasi per hari, memakai aturan yang sudah ada:

- Hari/jam valid, tarif dan honor valid.
- Jika tutor dipilih: tutor aktif, berkompetensi untuk mapel + jenjang murid, tersedia di slot hari itu, dan tidak bentrok.
- Bentrok dengan jadwal tutor atau murid yang sudah ada **atau** dengan hari lain dalam pilihan yang sama.
- Jika salah satu hari gagal validasi, **tidak ada** jadwal yang disimpan; tampilkan pesan per hari (mis. "Rabu: tutor tidak tersedia pada waktu ini.").
- Bentrok tidak dapat di-override; salah satu hari yang bentrok membuat seluruh pilihan gagal disimpan.

### 4.3 Hasil dan navigasi

- Bila semua berhasil: buka daftar **Jadwal** dengan snackbar "3 jadwal disimpan (Senin, Rabu, Jumat)." atau buka detail jadwal pertama bila hanya satu hari.
- Pengingat WorkManager dijadwalkan untuk tiap jadwal baru seperti biasa.

### 4.4 Yang tidak berubah

- Skema database dan skema backup CSV: tidak ada kolom baru.
- Satu jadwal tetap satu hari; presensi, tagihan, honor, dan pengingat tetap per `jadwal_id`.
- Halaman detail jadwal, daftar jadwal, dan form ubah tetap sama (kecuali aksi salin bila dikerjakan).

## 5. Perubahan Teknis (perkiraan)

| File | Perubahan |
|---|---|
| `ui/screens/JadwalScreens.kt` | Form tambah: hari multi-pilih; kirim daftar hari; tampilkan error per hari; navigasi/snackbar hasil. |
| `ui/AppViewModel.kt` | Fungsi simpan beberapa jadwal yang memanggil validasi dan simpan berurutan dalam satu aksi. |
| `data/LespriRepository.kt` | Fungsi `saveJadwalBatch` dalam satu transaksi; rollback bila salah satu hari gagal; pakai ulang `checkJadwal` per hari. |
| `domain/Formatters.kt`/`ScheduleLogic.kt` | Bila perlu, helper daftar nama hari untuk ringkasan. |
| `ui/screens/JadwalScreens.kt` (Opsional Opsi A) | Tombol **Salin jadwal** di detail jadwal; buka form tambah dengan prefill semua field kecuali hari. |

Test: unit test domain untuk bentrok antarhari pilihan (bila logikanya dipisah) dan tes manual UI.

## 6. Dokumen yang Wajib Diperbarui Saat Eksekusi

|- `README.md`: bagian form Jadwal (field Hari multi-pilih saat tambah), alur simpan, validasi per hari.
|- `FAQ.md` + `app/src/main/assets/faq.md` (versi dinaikkan, kedua file identik): pertanyaan "Bisakah membuat jadwal beberapa hari sekaligus?".
|- `TEST_CASES.md`: kasus baru (mis. JDW-45…), update kasus field Hari/tanggal.
|- `CONTOH_PENGGUNAAN_KONTROL.md`: kontrol **Hari** multi-pilih.
|- `CHANGELOG.md`: entri perubahan.
|- `wireframe.html`: form Jadwal bila relevan.

## 7. Kriteria Selesai

- Kasus Senin, Rabu, Jumat 16:00 selesai dengan **satu kali** isi form dan satu tekan **Simpan**.
- Tersimpan 3 record `Jadwal`; pengingat, presensi, dan tampilan sama seperti jadwal yang dibuat satu per satu.
- Bila satu hari gagal validasi, tidak ada record tersimpan dan pesan menyebut hari yang bermasalah.
- Form ubah jadwal tetap mengubah satu jadwal saja.
- `compileDebugKotlin` dan `testDebugUnitTest` lulus.

## 8. Di Luar Cakupan

- Frekuensi selain mingguan (dua mingguan, bulanan), tanggal mulai/akhir, atau jadwal one-off.
- Mengubah beberapa hari sekaligus lewat form Ubah.
- Pembuatan jadwal massal untuk banyak murid.

## 9. Urutan Pengerjaan

1. (Opsional cepat) Tombol **Salin jadwal** di detail jadwal.
2. Field **Hari** multi-pilih di form Tambah Jadwal.
3. `saveJadwalBatch` dengan validasi per hari dan rollback.
4. Perbarui dokumen dan TEST_CASES.
5. `compileDebugKotlin` dan `testDebugUnitTest`; uji manual di perangkat.
