# Rencana: Les Klasikal (1 Tutor, 1 Mapel, 1 Waktu, Beberapa Siswa)

Status: **Rencana — belum dieksekusi**
Tanggal: 24 Desember 2026
Acuan produk: [README.md](README.md), [FAQ.md](FAQ.md), [TEST_CASES.md](TEST_CASES.md)

## 1. Latar Belakang

Saat ini satu `Jadwal` terikat ke **satu murid** (`Jadwal.muridId`). Semua turunannya juga per murid: presensi per murid, tagihan per murid, honor melekat pada presensi murid.

Kebutuhan nyata: **les klasikal** — satu tutor mengajar satu mata pelajaran pada satu hari/jam untuk **beberapa murid sekaligus** (mis. Matematika SD kelas 4, Senin 16:00–17:30, 5 murid).

Kebutuhan khusus model ini:

- Tutor hanya terikat **satu sesi** pada waktu itu, bukan satu sesi per murid.
- Tiap murid tetap punya **tagihan sendiri**. Tarif disimpan per murid di database (untuk future), tetapi di UI satu jadwal klasikal memakai **satu tarif** untuk semua murid.
- **Honor tutor dibayar sekali per sesi**, bukan dikali jumlah murid.
- Presensi tetap tercatat **per murid** (siapa yang ikut sesi itu), tetapi satu sesi = satu kejadian.
- Notifikasi/pengingat jadwal tetap satu per sesi ke tutor, bukan satu per murid.

## 2. Tujuan

- Pengelola dapat membuat satu jadwal dengan beberapa murid.
- Presensi, tagihan, dan honor tetap akurat tanpa dobel hitung.
- Jadwal individu yang ada tetap berjalan seperti sekarang tanpa perubahan perilaku.

## 3. Keputusan Produk yang Perlu Disetujui

1. **Jenis jadwal:** satu jadwal diberi jenis **Individu** (1 murid, perilaku sekarang) atau **Klasikal** (≥ 2 murid), dipilih di form Jadwal.
2. **Boleh tarif murid berbeda** dalam satu jadwal klasikal? Di database: **ya**, tarif disimpan per murid (`JadwalMurid.tarifMurid`) agar siap untuk future. Di UI/UX rencana ini: **satu tarif** untuk semua murid dalam satu jadwal, agar form lebih sederhana.
3. **Tutor satu-satunya syarat?** Rencana ini: jadwal klasikal tetap butuh tutor untuk pengingat, tetapi boleh dibuat tanpa tutor lalu diisi nanti seperti sekarang.
4. **Honor saat hanya sebagian murid hadir:** pilihan:
   - (a) Honor tetap penuh sekali per sesi bila sesi terselenggara. **Rekomendasi.**
   - (b) Honor proporsional jumlah murid hadir. Lebih rumit, tidak disarankan.
5. **Murid tidak hadir:** tidak dicentang saat presensi, tidak dapat tagihan, bukan status "batal". Sama dengan prinsip sekarang: tidak ada presensi = tidak ditagih.
6. **Belum ada pindah murid di tengah jalan** (keluar/masuk kelompok pada tanggal tertentu). Pengelola mengubah daftar murid jadwal bila perlu; presensi dan tagihan lampau tetap memakai snapshot masing-masing.

## 4. Opsi Desain Data

### Opsi A — Relasi banyak murid pada Jadwal (`jadwal_murid`) + pemisahan sesi

- `Jadwal` tetap pola mingguan (hari, jam, mapel, tutor, honor tutor, lokasi, jenis).
- Tambah tabel **`JadwalMurid`**: `jadwalId`, `muridId`, `tarifMurid` (tarif per murid). Unik `(jadwalId, muridId)`.
- Tambah tabel **`SesiKlasikal`/`SesiJadwal`** (atau pakai kunci `jadwalId + tanggal`): `id`, `jadwalId`, `tanggal`, `tutorId`, `honorTutor`, `createdAt`. Satu baris per pertemuan yang terselenggara; **honor melekat di sini** sehingga dibayar sekali.
- `Presensi` tetap per murid per tanggal, tetapi `presensi` merujuk sesi (`sesiId`) dan menyimpan snapshot `tarifMurid`; `honorTutor` di presensi untuk klasikal diisi 0 atau tidak dipakai (honor diambil dari sesi).
- Pembayaran honor (`DetailPembayaranHonor`) merujuk **sesi** (`sesiId`), bukan `presensiId`, agar satu sesi klasikal hanya dibayar sekali.

### Opsi B — Jadwal klasikal disalin menjadi beberapa Jadwal individu

- Tidak disarankan. Honor, bentrok tutor, dan pengingat menjadi dobel; antar murid tidak saling terkait.

### Rekomendasi

**Opsi A**, dengan catatan migrasi dan perubahan cukup besar pada presensi, tagihan, honor, dan pengingat. Kerjakan bertahap; jangan campur dengan perubahan UX kecil.

## 5. Ruang Lingkup Opsi A

### 5.1 Skema Database (versi baru + migrasi)

- `Jadwal`: tambah `jenis` (`Individu`/`Klasikal`, default `Individu`) dan `honorTutor` tetap di jadwal sebagai default; hapus ketergantungan `Jadwal.muridId` sebagai satu-satunya murid. Untuk kompatibilitas, `muridId` lama dipindahkan ke `JadwalMurid` melalui migrasi.
- `JadwalMurid`: `id`, `jadwalId`, `muridId`, `tarifMurid` (disimpan per murid; UI mengisi nilai yang sama untuk semua murid pada satu jadwal), `deletedAt?`.
- `Sesi`: `id`, `jadwalId`, `tanggal`, `jamMulaiAktual`, `jamSelesaiAktual`, `catatan`, `tutorId` (snapshot), `mapelId` (snapshot), `honorTutor` (snapshot), `createdAt`. Unik `(jadwalId, tanggal)`.
- `Presensi`: tetap per murid; tambah `sesiId`; unik `(sesiId, muridId)`; snapshot `muridId`, `mapelId`, `tutorId`, `tarifMurid`.
- `DetailPembayaranHonor`: rujuk `sesiId` (unik), bukan `presensiId`.
- `DetailTagihan` tetap merujuk `presensiId` (tagihan per murid).
- Backup CSV: tambah file/tabel baru; backup lama tetap bisa diimpor (jadwal individu lama menghasilkan `JadwalMurid` + sesi/presensi yang setara), atau ditolak dengan pesan jelas bila terlalu berisiko. **Putuskan saat implementasi.**

### 5.2 Validasi Jadwal

- Jadwal Individu: perilaku sekarang (satu murid, validasi `muridId`).
- Jadwal Klasikal: minimal 2 murid (atau 1 murid diperbolehkan sebagai jadwal individu), semua murid **Aktif**.
- Tutor: tetap wajib lolos status, kompetensi (mapel + jenjang murid), ketersediaan, dan tidak bentrok. Untuk klasikal, jenjang murid bisa berbeda; **keputusan:** kompetensi tutor dicek terhadap minimal satu jenjang murid atau semua? Rencana ini: cek terhadap **semua jenjang murid** yang terdaftar (tutor harus kompeten untuk mapel + jenjang tiap murid), atau longgarkan bila mapel dipakai lintas jenjang. **Perlu keputusan produk.**
- Bentrok tutor: satu jadwal klasikal = satu blok waktu; tidak boleh bentrok dengan jadwal tutor lain.
- Bentrok murid: tiap murid dalam kelompok tidak boleh punya jadwal lain yang tumpang tindih pada jam yang sama. Pesan menyebut murid yang bentrok.

### 5.3 Form Jadwal

- Field **Jenis**: **Individu** / **Klasikal** (default Individu).
- Mode Individu: field **Murid** seperti sekarang.
- Mode Klasikal: daftar murid yang bisa ditambah/hapus; **satu field Tarif** untuk jadwal, dipakai semua murid. Saat disimpan, nilai tarif yang sama ditulis ke `tarifMurid` tiap baris `JadwalMurid`. Mapel, hari, jam, honor tutor, tutor, lokasi, catatan tetap satu kali isi.
- Validasi bentrok/kompetensi per murid ditampilkan per baris.

### 5.4 Presensi

- Setelah sesi berakhir, pengelola membuka detail jadwal → **Isi Presensi**.
- Form presensi klasikal menampilkan daftar murid jadwal dengan centang **Hadir** (default semua tercentang? **Perlu keputusan produk**; rekomendasi: semua tercentang, pengelola menghapus centang yang tidak hadir).
- Simpan membuat satu `Sesi` + satu `Presensi` untuk tiap murid yang hadir (snapshot sama seperti sekarang).
- Sesi tanpa murid hadir tidak disimpan (tidak ada sesi, tidak ada honor).
- Satu sesi hanya satu honor tutor; honor tidak bertambah walau murid hadir banyak.
- Koreksi: ubah presensi per murid tetap terbatas selama belum masuk tagihan/honor; koreksi sesi (tanggal/jam/catatan/honor) mengikuti aturan yang ditetapkan.

### 5.5 Tagihan

- **Buat Tagihan** tetap memilih per murid dari record `Presensi` yang belum ditagih; sesi klasikal menghasilkan beberapa presensi (satu per murid hadir) sehingga tiap murid dapat tagihan sendiri dengan tarifnya sendiri.
- Tidak ada tagihan gabungan otomatis untuk kelompok (di luar cakupan).

### 5.6 Honor Tutor

- **Honor Tutor** menampilkan satu baris per **sesi** yang belum dibayar (bukan per presensi), dengan honor dari snapshot jadwal/sesi.
- `DetailPembayaranHonor` merujuk `sesiId`; satu sesi dibayar sekali. Presensi murid yang ditagih tidak memengaruhi status honor sesi.
- Untuk jadwal individu, sesi tetap dibuat 1:1 dengan presensi sehingga perilaku lama tidak berubah.

### 5.7 Pengingat dan Dashboard

- Pengingat WorkManager satu per jadwal per kemunculan, seperti sekarang; tidak berlipat jumlah murid.
- Dashboard: jadwal klasikal tampil satu baris dengan label jumlah murid (mis. **Matematika · 5 murid**) dan aksi presensi yang sama; tombol presensi dihitung per sesi hari itu, bukan per murid.

## 6. Yang Tidak Berubah

- Navigasi dan menu.
- Prinsip offline-first, satu perangkat, read-only FAQ.
- Aturan tarif/honor integer Rupiah, status lunas turunan, larangan hapus transaksi.

## 7. Dokumen yang Wajib Diperbarui

- `README.md`: model data, form Jadwal, presensi, tagihan, honor, backup, edge case.
- `FAQ.md` + `app/src/main/assets/faq.md` (versi dinaikkan, identik): bagian jadwal, presensi, tagihan, honor, backup.
- `TEST_CASES.md`: kasus baru untuk jadwal klasikal, presensi hadir/tidak hadir, tagihan, honor sekali per sesi, bentrok murid.
- `KASUS_NYATA.md`, `wireframe.html`, `CHANGELOG.md`.
- `UIUX_REVIEW.md` bila relevan.

## 8. Kriteria Selesai

- Satu jadwal dapat memuat beberapa murid dengan satu tarif di UI; `tarifMurid` tetap tersimpan per murid di database.
- Presensi tersimpan per murid hadir; tagihan per murid akurat.
- Honor tutor satu kali per sesi, tidak berlipat jumlah murid.
- Bentrok tutor dan bentrok murid terdeteksi dengan pesan yang jelas.
- Jadwal individu lama tetap berjalan tanpa perubahan perilaku; migrasi database dan import backup lama berhasil.
- `compileDebugKotlin` dan `testDebugUnitTest` lulus.

## 9. Di Luar Cakupan

- Pembagian kelompok otomatis (mis. kuota maksimal per tutor).
- Absensi dengan status izin/sakit/alpa.
- Tagihan gabungan satu kelompok.
- Perubahan murid kelompok pada tanggal tertentu (riwayat keanggotaan).
- Tarif per jenjang otomatis.
- Input tarif berbeda per murid di UI (database sudah mendukung lewat `JadwalMurid.tarifMurid`).

## 10. Urutan Pengerjaan Bertahap

1. Putuskan keputusan produk bagian 3 dan 5.2/5.4.
2. Skema database + migrasi + backup CSV + test migrasi.
3. Repository dan ViewModel: simpan jadwal klasikal, validasi bentrok/kompetensi.
4. UI form Jadwal klasikal.
5. Sesi + presensi klasikal.
6. Tagihan dan honor per sesi.
7. Dashboard, pengingat, dan penyesuaian tampilan.
8. Dokumen, TEST_CASES, compile, unit test, uji manual di perangkat.
