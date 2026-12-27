# Dokumentasi Screenshot lespri

**Status:** 27 Desember 2026 · **Sumber:** [PAIN_POINTS.md](PAIN_POINTS.md) v1.5 · **Terakhir diperbarui:** 27 Desember 2026

Dokumen ini merangkum seluruh hal yang berkaitan dengan pembuatan, penyimpanan, dan pembaruan tangkapan layar untuk konten promosi lespri. Tujuannya agar proses ini bisa diulang oleh orang lain (atau oleh agen AI lain) tanpa menebak struktur, konvensi, atau urutan langkah.

---

## 1. Tujuan dan ruang lingkup

- Setiap **satu pain point** = **satu folder** di `screenshots/`, tidak mencampur pain point lain.
- Tangkapan layar dipakai sebagai bahan konten promosi: hook, bukti, langkah demo, dan ajakan mencoba.
- Fokus perangkat: **ponsel Android portrait**. Tablet dan landscape tidak termasuk cakupan MVP.
- Pengguna aplikasi hanya **pengelola/owner les**; murid, orang tua, dan tutor tidak punya akun dan tidak boleh digambarkan memakai aplikasi.
- Aplikasi tidak punya login; tangkapan layar tidak boleh menampilkan layar login.

**Sumber kebenaran:**

| Dokumen | Dipakai untuk |
|---|---|
| [README.md](README.md) | Sumber fitur dan aturan (bila ada perbedaan, README berlaku) |
| [FAQ.md](FAQ.md) | Bahasa pengguna dan batasan fitur |
| [PAIN_POINTS.md](PAIN_POINTS.md) | Daftar layar/state yang perlu diambil, bukti, langkah, dan batas klaim per pain point |
| [DOKUMENTASI_SCREENSHOT.md](DOKUMENTASI_SCREENSHOT.md) | Dokumen ini: struktur, konvensi, cara mereproduksi |

Jangan menambah janji, fitur, atau teks tombol yang tidak ada di README/FAQ. Batas klaim di PAIN_POINTS harus dipatuhi sebelum publikasi.

---

## 2. Struktur folder dan konvensi

```text
screenshots/
├── README.md                  # indeks 23 folder + konvensi
├── PP-01/
│   ├── README.md               # judul, kategori, sumber, layar/state, daftar berkas
│   └── PP-01-01-<keterangan>.png
├── PP-02/
│   ├── README.md
│   └── ...
└── PP-23/
    ├── README.md
    └── ...
```

**Konvensi nama file:**

- Format: `PP-nn-mm-keterangan-kebab-case.png`
  - `nn` = nomor pain point (`01`–`23`).
  - `mm` = urut langkah dalam folder, mulai `01`.
  - `keterangan` = singkatan state/layar yang ditampilkan (mis. `dialog-nonaktifkan-jadwal`, `form-isi-presensi-snapshot-sesi`).
- Urutkan langkah secara logis: layar umum → state khusus (filter aktif, dialog, badge, banner) → halaman tujuan/verifikasi.
- Format PNG, potret ponsel Android. Ukuran saat ini 1080x1920 (9:16); jangan memaksakan ukuran yang tidak sesuai perangkat.
- Setiap folder `PP-nn/README.md` memuat: judul pain point, kategori, sumber PAIN_POINTS, daftar layar/state, dan daftar `Berkas` (nama file + ukuran).
- `screenshots/README.md` memuat indeks 23 folder, tabel kategori/judul, dan konvensi.

Aturan tambahan:

- Ambil state yang disebut di dokumen, bukan hanya layar utama: filter aktif, dialog, badge (**Terlewat**, **Sedang berlangsung**, **Belum ada tutor**), banner tujuan, notifikasi, dan kondisi kosong.
- Jika satu layar dipakai oleh beberapa pain point, itu boleh (mis. form Isi Presensi untuk PP-02/PP-06/PP-17). Beri keterangan di README bahwa gambar tersebut dipakai bersama agar tidak menyesatkan pembaca.
- Jangan menyimpan file sementara (`_current.png`) atau gambar referensi/crop di folder final.

---

## 3. Inventaris gambar (60 file)

| Folder | Jumlah | Berkas |
|---|---|---|
| `PP-01` | 4 | `PP-01-01-dashboard-aksi-cepat.png`, `PP-01-02-dashboard-jadwal-hari-ini.png`, `PP-01-03-dashboard-perlu-tindaklanjuti.png`, `PP-01-04-keuangan-tagihan-murid-dari-dashboard.png` |
| `PP-02` | 4 | `PP-02-01-dashboard-jadwal-terlewat-isi-presensi.png`, `PP-02-02-form-isi-presensi-snapshot-sesi.png`, `PP-02-03-dialog-nonaktifkan-jadwal.png`, `PP-02-04-detail-jadwal-isi-presensi-dan-riwayat.png` |
| `PP-03` | 3 | `PP-03-01-form-tambah-jadwal.png`, `PP-03-02-form-ubah-jadwal.png`, `PP-03-03-dialog-pilih-tutor.png` |
| `PP-04` | 3 | `PP-04-01-detail-tutor-kompetensi-ketersediaan-jadwal-cocok.png`, `PP-04-02-dialog-assign-tutor.png`, `PP-04-03-dashboard-jadwal-tanpa-tutor-atur-tutor.png` |
| `PP-05` | 4 | `PP-05-01-dashboard-jadwal-kirim-pengingat-wa.png`, `PP-05-02-detail-jadwal-pengingat-berikutnya.png`, `PP-05-03-menu-pesan-whatsapp-template.png`, `PP-05-04-menu-pesan-whatsapp-template-sesi-selesai.png` |
| `PP-06` | 3 | `PP-06-01-form-ubah-jadwal-tarif-honor.png`, `PP-06-02-form-isi-presensi-snapshot-sesi.png`, `PP-06-03-detail-jadwal-presensi-snapshot-lama.png` |
| `PP-07` | 2 | `PP-07-01-form-presensi-terkunci.png`, `PP-07-02-detail-jadwal-presensi-dan-catatan.png` |
| `PP-08` | 2 | `PP-08-01-detail-jadwal-aktif-presensi-kosong.png`, `PP-08-02-dialog-nonaktifkan-jadwal.png` |
| `PP-09` | 2 | `PP-09-01-detail-murid-aktif-jadwal.png`, `PP-09-02-dialog-nonaktifkan-murid.png` |
| `PP-10` | 2 | `PP-10-01-detail-tutor-nonaktif-rekomendasi-honor.png`, `PP-10-02-detail-jadwal-belum-ada-tutor-pengingat.png` |
| `PP-11` | 2 | `PP-11-01-keuangan-buat-tagihan-sesi-belum-ditagih.png`, `PP-11-02-dashboard-presensi-belum-ditagih-kelola.png` |
| `PP-12` | 2 | `PP-12-01-keuangan-tagihan-murid-belum-lunas-ringkasan-piutang.png`, `PP-12-02-detail-tagihan-belum-bayar.png` |
| `PP-13` | 2 | `PP-13-01-dialog-catat-pembayaran-default-sisa.png`, `PP-13-02-detail-tagihan-catat-pembayaran.png` |
| `PP-14` | 2 | `PP-14-01-dialog-catat-pembayaran-nominal-boleh-negatif.png`, `PP-14-02-detail-tagihan-catat-pembayaran.png` |
| `PP-15` | 3 | `PP-15-01-menu-pesan-whatsapp-template.png`, `PP-15-02-detail-tagihan-kirim-tagihan-wa.png`, `PP-15-03-tagihan-murid-kirim-wa.png` |
| `PP-16` | 2 | `PP-16-01-keuangan-honor-tutor-sesi-belum-dibayar.png`, `PP-16-02-keuangan-honor-tutor-pilih-semua-ibu-rina.png` |
| `PP-17` | 2 | `PP-17-01-detail-jadwal-presensi-snapshot-tutor-lama.png`, `PP-17-02-keuangan-honor-tutor-grup-tutor.png` |
| `PP-18` | 2 | `PP-18-01-honor-tutor-sesi-rp0.png`, `PP-18-02-detail-tutor-riwayat-honor-selisih.png` |
| `PP-19` | 2 | `PP-19-01-detail-tutor-riwayat-honor-kirim-konfirmasi.png`, `PP-19-02-menu-pesan-whatsapp-konfirmasi-honor.png` |
| `PP-20` | 2 | `PP-20-01-detail-jadwal-margin-per-pertemuan.png`, `PP-20-02-form-ubah-jadwal-tarif-honor.png` |
| `PP-21` | 4 | `PP-21-01-menu-export-import-data.png`, `PP-21-02-menu-export-import-import-backup-zip.png`, `PP-21-03-dialog-pratinjau-import.png`, `PP-21-04-dashboard-peringatan-backup-export.png` |
| `PP-22` | 3 | `PP-22-01-dashboard-normal-tanpa-login.png`, `PP-22-02-asisten-offline-bubble.png`, `PP-22-03-faq-cari-di-faq.png` |
| `PP-23` | 3 | `PP-23-01-asisten-lespri-offline.png`, `PP-23-02-faq-daftar-isi.png`, `PP-23-03-asisten-greeting.png` |

Total: 60 gambar, semuanya 1080x1920 (9:16). Pada 27 Desember 2026, 22 screenshot yang memuat label/pesan yang berubah diambil ulang: PP-01-01–04, PP-02-02, PP-04-01–02, PP-05-03, PP-06-02, PP-11-02, PP-12-01–02, PP-14-01, PP-18-02, PP-19-01–02, PP-21-01–04, PP-22-02, dan PP-23-01. Screenshot PP-21-01 memperlihatkan menu **Backup & Pulihkan Data** dan PP-21-02 memperlihatkan kartu **Backup Data**; keduanya diverifikasi pada resolusi tersebut.

Beberapa gambar sengaja dipakai/diadaptasi antar folder karena state-nya sama (mis. `PP-11-02`, `PP-14-02`, `PP-15-01`, `PP-15-02`, `PP-19-02`). Kalau layar sumber berubah, perbarui semua folder yang memakainya, bukan hanya satu.

---

## 4. Cara mereproduksi / mengambil ulang

### 4.1 Prasyarat

- Repo `lespri` di lokasi kerja (mis. `/Users/macbook/Documents/lespri`).
- JDK 17 dan Android SDK 35.
- Perangkat Android atau emulator yang terhubung: `adb devices` menampilkan device/emulator.
- `adb` ada di `PATH`.
- Aplikasi `com.lespri.app` terpasang (package dan activity utama di `app/`).

### 4.2 Build dan pasang APK

```bash
cd /Users/macbook/Documents/lespri
./gradlew :app:clean :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Build bersih dipakai bila ada perubahan kode/teks yang memengaruhi UI; pasang ulang (`-r`) agar versi di perangkat sama.

### 4.3 Siapkan data uji

Tangkapan layar memperlihatkan data contoh (murid, tutor, jadwal, tagihan, honor, dan notifikasi). Data ini harus dibuat/diisi ulang sebelum mengambil state tertentu:

- pastikan murid/tutor berstatus sesuai yang ditunjukkan (Aktif/Nonaktif, ada/tidak telepon valid);
- buat jadwal dan presensi untuk state **Terlewat**, **Sedang berlangsung**, **Presensi terkunci**, **Belum ada presensi**, dan **Belum ada tutor**;
- buat tagihan dan pembayaran untuk **Belum Bayar**, **Sebagian**, **Lunas**, **Rp0**, dan koreksi;
- untuk state notifikasi/pengingat, izin notifikasi harus aktif dan jadwal harus punya tutor dengan nomor valid.

Jangan memakai data pelanggan nyata. Gunakan data dummy; bila terpaksa menampilkan data asli, samarkan nama/nomor sebelum publikasi.

### 4.4 Helper UI di repo

Helper kecil memakai `adb` + `uiautomator` untuk membaca struktur UI dan mengambil screencap. Simpan di `tools/au.py` (sudah disalin dari helper kerja):

```bash
python3 tools/au.py dump                 # cetak teks, bounds, clickable untuk elemen UI
python3 tools/au.py shot <path.png>      # screencap ke path
python3 tools/au.py tap "<teks>"         # tap elemen dengan teks persis
python3 tools/au.py back [n]             # tombol back
python3 tools/au.py home
python3 tools/au.py swipe <x1> <y1> <x2> <y2> [dur]
python3 tools/au.py text                 # cetak seluruh teks UI saat ini
```

Catatan pemakaian:

- `tap` mencari teks persis dan menunggu sampai elemen muncul (maks ±40 detik); jika tidak ada, naikkan penundaan atau buka state terlebih dahulu.
- Untuk input teks, gunakan `adb shell input text "<teks>"`. Beberapa versi Android menambah karakter tambahan; bersihkan dulu dengan `adb shell input keyevent 67` (delete) atau ketik per kata.
- `uiautomator dump` kadang menghasilkan file kosong. Helper membaca dengan `adb exec-out cat /sdcard/ui.xml` (bukan `adb pull`) agar tidak mengalami file 0 byte; jika gagal, tunggu dan ulangi.
- Koordinat layar berbeda antar resolusi. Lebih aman tap berdasarkan teks/aksesibilitas daripada koordinat tetap.

### 4.5 Alur per tangkapan

1. Nyalakan emulator/perangkat, buka aplikasi, dan siapkan state yang diinginkan.
2. Navigasi lewat tombol teks (bukan koordinat): tab bawah, header kartu, tombol aksi.
3. `python3 tools/au.py dump` untuk memastikan teks/state yang diharapkan muncul (badge, banner, chip filter, dialog).
4. `python3 tools/au.py shot <folder>/<nama-file>.png`.
5. Ulangi untuk langkah berikutnya; naikkan `mm` bila perlu.
6. Pastikan potret penuh (bukan crop), tanpa sistem UI yang mengganggu (status bar boleh tetap), dan tanpa overlay pengembang.

Contoh alur singkat:

```bash
python3 tools/au.py tap "Dashboard"
python3 tools/au.py shot screenshots/PP-01/PP-01-01-dashboard-aksi-cepat.png
python3 tools/au.py tap "Jadwal hari ini"
python3 tools/au.py shot screenshots/PP-01/PP-01-02-dashboard-jadwal-hari-ini.png
```

### 4.6 Verifikasi sebelum selesai

```bash
cd screenshots
for d in PP-*; do printf "%s %s\n" "$d" "$(ls "$d"/*.png | wc -l)"; done
find . -maxdepth 2 -name '*.png' | wc -l
```

- Jumlah total harus sesuai daftar (60 pada kondisi ini); per folder cocok dengan tabel di dokumen ini dan `README.md` masing-masing.
- Ukuran gambar: `file screenshots/PP-*/**.png` atau `sips -g pixelWidth -g pixelHeight <file>`; pastikan potret dan konsisten.
- Buka beberapa gambar dan periksa isinya (nama murid/tutor, angka, badge, dialog). Tool visual tidak selalu tersedia di lingkup agen; jangan mengandalkan asumsi.
- Pastikan tidak ada nama file ganda/typo (mis. `tagiah` vs `tagihan`) dan tidak ada file `_current.png` atau cadangan.
- Perbarui `README.md` tiap folder dan `screenshots/README.md` bila tambahan/rename terjadi.

### 4.7 Komitmen

- Simpan dokumentasi dan gambar pada perubahan aplikasi yang relevan (per aturan pemeliharaan PAIN_POINTS: setiap perubahan fitur/menu/alur/teks tombol meninjau ulang PAIN_POINTS dan dokumen ini).
- Pisahkan komitmen bersih: kode/app, data seeder, dan gambar konten bila diingatkan; jangan commit data pelanggan nyata.
- `screenshots/` masih belum ter-commit pada kondisi saat ini; lakukan komitmen bila memang diinginkan untuk repo.

---

## 5. Batasan dan catatan saat ini

- **State opsional yang belum tercapture:** notifikasi pengingat aktual (tergantung waktu/jadwal), hasil pembayaran sebagian/lebih setelah simpan, dialog koreksi honor, hasil Import Berhasil/Gagal, dan jawaban online Asisten Lespri (butuh jaringan/provider). Bisa ditambah bila dibutuhkan, dengan mengikuti alur 4.5.
- **Beberapa gambar adalah state yang sama** dipakai untuk pain point berbeda; jangan dianggap bukti fitur berbeda.
- **Data uji** berada di emulator/perangkat kerja, bukan data produksi. Setelah selesai, bisa di-reset lewat **Pengaturan → Reset data** (buat backup dulu bila perlu).
- **Verifikasi visual:** saat pengambilan, analisis gambar dilakukan lewat teks UI dump karena alat analisis gambar tidak tersedia; buka gambar dan periksa sebelum dipakai.
- **Batas klaim:** jangan menambah angka/janji di luar PAIN_POINTS/README/FAQ (mis. grafik omzet, laporan laba-rugi, enkripsi mutlak, pengiriman otomatis WhatsApp).

---

## 6. Pemeliharaan

1. **Tambah pain point baru:** buat folder `screenshots/PP-nn/` berikutnya dan `PP-nn/README.md`; ambil screenshot PNG aktual dari aplikasi untuk layar/state yang disyaratkan di PAIN_POINTS. Penambahan belum lengkap tanpa folder dan gambar tersebut. Perbarui indeks `screenshots/README.md` serta tabel dan total inventaris di dokumen ini.
2. **Setiap perubahan PAIN_POINTS:** tinjau folder/README dan screenshot untuk semua pain point yang ditambah, diubah, atau dihapus. Pastikan layar/state, nama berkas, dan bukti visual masih cocok; ambil ulang atau tambahkan gambar jika bukti berubah atau belum tersedia, lalu selaraskan indeks dan inventaris. Untuk perubahan teks yang tidak mengubah bukti visual, review tetap wajib tetapi pengambilan ulang tidak diperlukan.
3. **Ubahi state/label UI:** ambil ulang gambar yang berpengaruh, perbaiki nama file bila keterangan berubah, dan perbarui daftar berkas di README folder.
4. **Ganti gambar antar folder:** perbarui keterangan agar jelas state yang dipakai; jangan menyalin tanpa nama file yang sesuai.
5. **Perubahan aplikasi:** periksa ulang PAIN_POINTS, FAQ, dan dokumen ini pada commit yang sama; cocokkan juga screenshot folder yang terdampak. Dokumen ini bukan pengganti README/FAQ; README tetap sumber fitur.
6. **Ukuran/format:** jika perangkat uji berubah (mis. resolusi lain), perbarui catatan ukuran dan pastikan konsisten antar gambar; jangan campur resolusi yang sangat berbeda dalam satu konten.

---

## 7. Berkas terkait

- [PAIN_POINTS.md](PAIN_POINTS.md) — daftar pain point, layar/state, langkah, dan batas klaim.
- [README.md](README.md) — sumber fitur (bagian 16 merujuk dokumen ini).
- [screenshots/README.md](screenshots/README.md) — indeks folder dan konvensi.
- [tools/au.py](tools/au.py) — helper `adb`/UI untuk dump dan screencap.