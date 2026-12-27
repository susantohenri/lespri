# Planning Login Tutor & Siswa (Multi-Peran)

**Status:** Draft perencanaan — belum diimplementasikan, belum ada perubahan kode
**Versi:** 0.1 · **Tanggal:** 27 Desember 2026
**Acuan produk:** [README.md](README.md), [FAQ.md](FAQ.md), [PLANNING_PREPAID.md](PLANNING_PREPAID.md)

Dokumen ini merencanakan agar **tutor** dan **siswa** (entitas `Murid` di data) dapat
**login ke aplikasi Lespri**. Saat ini Lespri adalah aplikasi Android offline-first
**khusus pengelola/admin**: tidak ada login, satu perangkat, tanpa akun tutor maupun
siswa. Menambah login berarti menambah aktor, peran, dan pembatasan data — bukan
sekadar layar login.

> **Keputusan terbesar ada di D-01:** login di *perangkat yang sama* (offline, lokal)
> vs login dari *HP masing-masing* (wajib server/backend dan sinkronisasi).
> Rencana ini merekomendasikan **Opsi A (lokal, V1)** agar tetap sejalan dengan
> prinsip offline-first; **Opsi B** dijadikan jalur terpisah yang digate.

---

## 1. Ringkasan Eksekutif

- Lespri saat ini hanya dipakai **Pengelola/Admin** di satu ponsel. Tutor dan siswa
  hanya punya data (record `Tutor` dan `Murid`), bukan akun.
- Target: menambah **akun lokal + login berbasis peran** (`PENGELOLA`, `TUTOR`,
  `SISWA`) dengan hak akses terbatas dan teruji, tanpa merusak alur admin yang sudah
  berjalan maupun kompatibilitas backup CSV.
- **V1 (rekomendasi): Opsi A — multi-peran di perangkat yang sama, offline.**
  - Tetap tanpa server, tetap satu perangkat, tetap offline-first.
  - Admin membuat akun untuk tiap tutor/siswa aktif; tutor & siswa login bergantian
    di perangkat yang sama dengan PIN.
  - Tutor & siswa **read-only** di V1 (hanya melihat data miliknya sendiri).
  - Akun tidak ikut diekspor ke backup CSV (kredensial tidak pernah keluar perangkat).
- **Jika tutor & siswa harus login dari HP masing-masing**, itu **Opsi B** dan
  membutuhkan backend, autentikasi online, sinkronisasi multi-perangkat, dan
  peninjauan ulang prinsip "tanpa server / satu perangkat" — lihat bagian 11.
- Estimasi V1 Opsi A: **± 8–12 hari kerja** (rincian di bagian 13).

---

## 2. Tujuan, Non-Tujuan, dan Indikator Keberhasilan

### 2.1 Tujuan

- Tutor dan siswa dapat login dengan akun yang dibuat pengelola dan hanya melihat
  data yang menjadi haknya.
- Peran dan izin ditegakkan di lapisan data/logika, bukan hanya menyembunyikan menu.
- Alur admin yang ada (dashboard, murid, tutor, jadwal, presensi, keuangan,
  backup/restore, reset, Asisten Lespri) tetap berjalan tanpa regresi.
- Data lama pada perangkat yang sudah terpasang **tidak hilang** setelah update
  (migrasi Room v4 → v5 dengan backup otomatis yang sudah ada).
- Kredensial tidak bocor ke backup CSV, log, atau layar.

### 2.2 Non-Tujuan (V1 Opsi A)

- Sinkronisasi multi-perangkat, backend, atau login dari HP terpisah (Opsi B).
- Registrasi mandiri oleh tutor/siswa, lupa PIN via email/OTP/SMS.
- Izin tulis untuk tutor/siswa (isi presensi, ubah jadwal, konfirmasi pembayaran).
- Multi-cabang / multi-tenant / beberapa pengelola dengan isolasi data.
- Login biometrik, SSO, atau enkripsi database penuh (SQLCipher).
- Kolom audit `createdBy`/`updatedBy` di seluruh tabel transaksi.
- Mengubah model bisnis tagihan, honor, prepaid, atau mesin Asisten Lespri.

### 2.3 Indikator Keberhasilan

- Pengelola dapat membuat akun tutor & siswa aktif dan menyerahkan kredensial awal
  dalam < 1 menit per akun.
- Tutor yang login hanya dapat melihat jadwal, siswa yang diajar, presensi, dan
  honor miliknya; tidak pernah melihat data tutor lain atau data master/keuangan
  lain.
- Siswa yang login hanya dapat melihat jadwal, riwayat presensi, dan tagihan
  miliknya; tidak pernah melihat data siswa lain atau honor tutor.
- Tidak ada akses ke rute admin (langsung via deep link/route) dari sesi tutor/siswa.
- Upgrade dari database v4 dan restore backup CSV lama berhasil tanpa kehilangan data.
- Seluruh test unit baru (auth, izin, scoping) dan test regresi yang ada lulus.

---

## 3. Kondisi Saat Ini (Fakta dari Kode)

| Aspek | Kondisi terverifikasi |
|---|---|
| Platform | Android native, Kotlin 2.1.0, Jetpack Compose Material3, minSdk 29, target/compileSdk 35 |
| Database | Room 2.7.0, `AppDatabase.VERSION = 4`, 16 entity (`Jenjang`, `Kelas`, `Murid`, `Tutor`, `KompetensiTutor`, `KetersediaanTutor`, `MataPelajaran`, `Jadwal`, `Presensi`, `Tagihan`, `DetailTagihan`, `PembayaranTagihan`, `PembayaranHonor`, `DetailPembayaranHonor`, `PembayaranHonorKoreksi`, `Pengaturan`) |
| Migrasi | `MIGRATION_1_2` s.d. `MIGRATION_3_4`; ada `MigrationManager` yang mem-backup file DB sebelum migrasi dan restore otomatis bila gagal |
| Preferensi | DataStore `UserPrefs` saat ini hanya menyimpan `tanya_ai_disclosure_accepted` |
| Arsitektur | Satu modul `app`, satu `MainActivity`, satu `NavHost` dengan ±30 rute; `AppViewModel` memuat seluruh data via `LespriRepository` (`observe*`) |
| Navigasi | 5 tab bawah: Dashboard, Murid, Tutor, Jadwal, Keuangan; sisanya lewat menu overflow / rute (`settings`, `csv`, `reset`, `wa`, `faq`, `help`, `search`, dll.) |
| Backup | `CsvBackup` ekspor/impor ZIP berisi 15 CSV tabel data + `metadata.csv`; validasi file wajib ketat |
| Keamanan | Tidak ada autentikasi/otorisasi sama sekali; tidak ada dependensi security/auth; tidak ada backend |
| Data terkait | `Murid.status`, `Tutor.status` (`Aktif`/`Nonaktif`) + `deletedAt`; `Murid` punya field wali (`namaWali`, tidak ada telepon wali) |
| Prinsip produk | Offline-first, tanpa server, satu perangkat, admin-only, local privacy (lihat README bagian 3) |

Implikasi penting:

1. Semua layar saat ini mengasumsikan pengguna adalah admin dan menerima data penuh
   dari `AppViewModel`; pembatasan peran harus menambah jalur data ter-scope.
2. `CsvBackup` memvalidasi daftar tabel tetap, jadi tabel akun baru tidak boleh
   merusak validasi backup lama.
3. `MigrationManager` sudah menjadi mekanisme pengaman migrasi; cukup memanfaatkannya
   untuk kenaikan versi database ke 5.

---

## 4. Istilah

| Istilah | Arti |
|---|---|
| **Pengelola/Admin** | Pemilik/pengelola bimbel, pengguna penuh aplikasi (peran lama). |
| **Tutor** | Pengajar; akun terhubung ke satu record `Tutor` (`refId = tutor.id`). |
| **Siswa** | Murid; akun terhubung ke satu record `Murid` (`refId = murid.id`). Satu akun bisa dipakai siswa atau orang tua/wali. |
| **Akun** | Kredensial login lokal (username + hash PIN) dengan peran dan status. |
| **Sesi** | Status login aktif di perangkat (akun, peran, waktu mulai/aktivitas). |
| **Scoping** | Pembatasan query/data ke `refId` milik akun yang sedang login. |
| **Opsi A** | Multi-peran offline di satu perangkat yang sama. |
| **Opsi B** | Multi-perangkat online dengan backend + sinkronisasi. |

---

## 5. Keputusan Desain

| ID | Keputusan | Rekomendasi | Alasan |
|---|---|---|---|
| D-01 | Model akses | **V1 Opsi A (lokal satu perangkat)**; Opsi B ditunda & digate | Menjaga prinsip offline-first, satu perangkat, tanpa server. Login dari HP masing-masing bukan fitur kecil — butuh backend, sinkronisasi, privasi data anak. Butuh konfirmasi pemilik. |
| D-02 | Peran | `PENGELOLA`, `TUTOR`, `SISWA` (3 peran) | Sesuai aktor yang diminta; wali memakai akun siswa atau ditambahkan terpisah nanti. |
| D-03 | Identitas login | `username` unik (case-insensitive) + PIN 6–8 digit | Tidak butuh email/OTP; pengelola mudah membagikan kredensial; tetap bisa diganti password kuat. |
| D-04 | Penyimpanan kredensial | Hash **PBKDF2-HMAC-SHA256** + salt acak per akun + iteration tinggi; **tanpa plaintext** | Standar tersedia di JDK/Android (`SecretKeyFactory`, `SecureRandom`), tanpa dependensi baru. |
| D-05 | Tabel terpisah | Entitas/tabel baru `akun`; **tidak menambah kolom** ke `murid`/`tutor` | Minimalkan risiko migrasi; satu entitas hanya punya maksimal satu akun; record bisnis lama tidak berubah. |
| D-06 | Izin V1 non-admin | **Read-only** untuk `TUTOR` dan `SISWA` | Menghindari risiko invarian keuangan (tagihan/honor/presensi) dan audit; izin tulis bisa fase berikutnya. |
| D-07 | Enforce izin | Matriks izin di domain + scoping query/ViewModel + route guard | Menyembunyikan menu saja tidak cukup; rute bisa dipanggil langsung dan state bisa bocor. |
| D-08 | Sesi | Disimpan di DataStore (akun, peran, waktu); auto-lock setelah idle (mis. 15 menit) | Bertahan saat app ditutup-buka; melindungi bila perangkat dipinjam. |
| D-09 | Bootstrap admin | Saat pertama buka setelah update/pasang baru, pengelola **wajib** membuat akun admin (username, PIN, kode pemulihan) sebelum masuk | Mencegah data lama terbuka tanpa proteksi; tidak membuat PIN default yang lemah. |
| D-10 | Lupa PIN admin | **Kode pemulihan** sekali tampil saat setup; disimpan sebagai hash; hanya untuk reset PIN akun `PENGELOLA` | Tanpa server tidak ada reset via email/OTP; reset paksa = kehilangan data. |
| D-11 | Akun & backup CSV | `akun` **tidak diekspor** ke ZIP backup; impor backup lama tetap valid; referensi akun divalidasi ulang setelah impor | Kredensial tidak boleh keluar perangkat lewat file backup. |
| D-12 | Asisten Lespri | Hanya untuk `PENGELOLA` | Asisten membaca ringkasan data lokal; tutor/siswa tidak boleh memicu akses data luas. |
| D-13 | Database | Room `VERSION = 5` dengan `MIGRATION_4_5` aditif (CREATE TABLE + index) | Aman untuk data lama; didukung backup pra-migrasi `MigrationManager`. |
| D-14 | Reset Data | `resetAll()` menghapus akun & sesi; aplikasi kembali ke layar setup admin | Reset sudah menghapus seluruh data; menyisakan akun justru membingungkan. |
| D-15 | Data siswa untuk tutor | Tutor hanya melihat nama, jenjang/kelas, mapel, dan catatan pertemuan (`Presensi.catatan`) siswa yang diajar; **tanpa** alamat, telepon, nama wali, atau data tagihan siswa | Prinsip minimisasi data pribadi anak. |
| D-16 | Akun nonaktif | Akun berstatus `Nonaktif`, atau `refId` yang sudah nonaktif/soft-deleted, **ditolak saat login** dan sesi aktifnya diinvalidasi | Konsisten dengan status `Murid`/`Tutor` yang sudah ada. |

---

## 6. Aturan Bisnis Akun

| ID | Aturan |
|---|---|
| BR-LG-01 | Field wajib akun: `username` (3–32 karakter, huruf/angka/titik/underscore, unik case-insensitive), `role`, `passwordHash`, `salt`, waktu pembuatan. `SISWA`/`TUTOR` wajib punya `refId` yang valid; `PENGELOLA` `refId = null`. |
| BR-LG-02 | Satu record `Tutor` dan satu record `Murid` maksimal memiliki **satu akun aktif**. Akun hanya dapat dibuat untuk record berstatus `Aktif` dan belum dihapus. |
| BR-LG-03 | Hanya `PENGELOLA` yang dapat membuat, menonaktifkan, mereset PIN, dan menghapus akun non-admin. Tidak ada registrasi mandiri. |
| BR-LG-04 | Akun `PENGELOLA` terakhir yang aktif tidak dapat dinonaktifkan/dihapus. |
| BR-LG-05 | PIN minimal 6 digit; admin dapat memaksa ganti PIN saat login pertama (`mustChangePin`). PIN awal dibuat pengelola dan ditampilkan sekali di layar pembuatan akun. |
| BR-LG-06 | Login gagal 5 kali berturut-turut mengunci akun sementara (mis. 5 menit) atau sampai pengelola membuka kunci; pesan error generik "Username atau PIN salah" (tidak membedakan username tidak ada vs PIN salah). |
| BR-LG-07 | Setelah login berhasil, `failedAttempts` direset dan `lastLoginAt` diperbarui. |
| BR-LG-08 | Sesi menyimpan `akunId`, peran, dan waktu; pada start aplikasi sesi divalidasi ulang (akun masih aktif, ref masih ada). Jika tidak valid → logout paksa. |
| BR-LG-09 | Idle melebihi batas (default 15 menit) → layar terkunci, minta PIN lagi tanpa menghapus data. Logout manual tersedia di menu akun. |
| BR-LG-10 | PIN tidak boleh muncul di log, pesan error, CSV, snapshot, atau riwayat undo; hanya hash yang disimpan. |
| BR-LG-11 | Kode pemulihan admin (mis. 12 karakter acak) dibuat saat setup admin dan dapat dipakai satu kali untuk mereset PIN admin; setelah dipakai, kode baru dibuat. |
| BR-LG-12 | Perubahan `Murid`/`Tutor` menjadi `Nonaktif` atau dihapus langsung membuat akun terkait tidak dapat login; akun ditandai nonaktif otomatis. Mengaktifkan kembali record tidak otomatis mengaktifkan akun — pengelola harus mengaktifkannya. |

---

## 7. Matriks Izin (V1)

Legenda: ✅ = boleh lihat · ✏️ = boleh ubah (tidak ada di V1) · ❌ = tidak boleh.

| Modul / Data | PENGELOLA | TUTOR | SISWA |
|---|---|---|---|
| Dashboard admin (agenda semua, peringatan) | ✅ | ❌ | ❌ |
| Beranda peran (ringkasan milik sendiri) | – | ✅ | ✅ |
| Master Murid (semua) | ✅ | ❌ | ❌ |
| Master Tutor (semua) | ✅ | ❌ | ❌ |
| Master Mapel / Jenjang / Kelas | ✅ | ❌ | ❌ |
| Semua Jadwal | ✅ | ❌ | ❌ |
| Jadwal milik sendiri (`tutorId` / `muridId`) | ✅ | ✅ | ✅ |
| Daftar siswa yang diajar | ✅ | ✅ (nama, jenjang/kelas, mapel) | ❌ |
| Ketersediaan & kompetensi | ✅ | ✅ milik sendiri | ❌ |
| Presensi semua | ✅ | ❌ | ❌ |
| Presensi milik sendiri | ✅ | ✅ (yang `tutorId` = dia) | ✅ (yang `muridId` = dia) |
| Tagihan & pembayaran (semua murid) | ✅ | ❌ | ❌ |
| Tagihan & status bayar milik sendiri | ✅ | ❌ | ✅ |
| Honor semua tutor | ✅ | ❌ | ❌ |
| Honor milik sendiri | ✅ | ✅ (status per sesi) | ❌ |
| Buat/ubah/hapus data apa pun | ✅ | ❌ | ❌ |
| Pesan WhatsApp, template, backup/restore, reset | ✅ | ❌ | ❌ |
| Pengaturan aplikasi | ✅ | ❌ | ❌ |
| Kelola Akun | ✅ | ❌ | ❌ |
| Asisten Lespri / FAQ | ✅ | ❌ | ❌ |
| Profil & logout | ✅ | ✅ | ✅ |

Catatan tampilan:

- **Tutor — Honor Saya:** tanggal sesi, murid, mapel, honor sesi, status sudah
  dibayar/belum; **tidak** menampilkan `tarifMurid` murid atau margin.
- **Siswa — Tagihan Saya:** nomor tagihan, periode, daftar sesi (`DetailTagihan`),
  total, riwayat pembayaran dan status. Sembunyikan `catatan` internal bila diisi
  catatan admin; bila catatan dianggap untuk orang tua, tampilkan — **perlu keputusan**
  (lihat bagian 15).
- **Siswa — Presensi:** tanggal, mapel, tutor (nama saja), jam aktual, catatan
  pertemuan (catatan ini ditulis untuk sesi, bukan catatan internal murid).
- Semua nama tombol dan pesan mengikuti pedoman UI yang berlaku (Bahasa Indonesia,
  natural, tanpa menyebut istilah teknis).

---

## 8. Desain Teknis (Opsi A)

### 8.1 Lapisan Data

**Entitas baru `Akun`** (`data/Entities.kt`):

```kotlin
@Entity(
    tableName = "akun",
    indices = [Index(value = ["username"], unique = true), Index("refId")]
)
data class Akun(
    @PrimaryKey val id: String,          // mis. AKN-0001 / UUID
    val username: String,                 // disimpan lowercase
    val role: String,                     // PENGELOLA | TUTOR | SISWA
    val refId: String? = null,            // tutor.id / murid.id, null untuk PENGELOLA
    val status: String = "Aktif",         // Aktif | Nonaktif
    val passwordHash: String,
    val salt: String,
    val iterations: Int,
    val mustChangePin: Boolean = false,
    val failedAttempts: Int = 0,
    val lockedUntil: String? = null,
    val recoveryHash: String? = null,
    val recoverySalt: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val lastLoginAt: String? = null
)
```

**Perubahan database:**

- `AppDatabase`: tambah `Akun::class` di daftar entity; `VERSION = 5`;
  `MIGRATION_4_5` berisi `CREATE TABLE akun ...` + `CREATE UNIQUE INDEX ...`;
  daftarkan migrasi di `build()`.
- Verifikasi `MigrationManager` melakukan backup sebelum 4 → 5 dan restore jika gagal
  (tidak perlu perubahan logika inti, cukup test).
- **DAO** (`LespriDao.kt` atau `AkunDao` terpisah): `getAkunByUsername`,
  `observeAkun()`, `getAkunById`, `insertAkun`, `updateAkun`, `deleteAkun`,
  `countActiveAdmin`, `getAkunByRef(role, refId)`.
- Query scoping baru untuk portal (lihat 8.4); jangan memakai ulang flow data penuh
  di layar non-admin.

**DataStore (`UserPrefs.kt`)**: tambah key `session_akun_id`, `session_role`,
`session_started_at`, `last_activity_at`, plus fungsi `setSession`, `clearSession`,
`touchActivity`. Sesi tidak disimpan di database (tidak ikut backup).

### 8.2 Domain & Keamanan

File baru di `domain/` (pure Kotlin agar mudah diuji):

- `Role.kt`: enum `Role { PENGELOLA, TUTOR, SISWA }` + parser aman.
- `Permissions.kt`: enum izin dan matriks `RolePermissions.can(role, permission)` —
  menjadi satu sumber kebenaran untuk UI, route guard, dan ViewModel.
- `PasswordHasher.kt`: PBKDF2WithHmacSHA256, salt 16 byte (`SecureRandom`), iterasi
  ≥ 120.000 (atau setara), output Base64; `verify` memakai `MessageDigest.isEqual`
  (constant-time). Jalankan hashing di `Dispatchers.Default` (jangan pernah di main
  thread; PBKDF2 bisa puluhan–ratusan ms).
- `AuthResult`/`AuthError`: sealed class hasil login (`Berhasil`, `KredensialSalah`,
  `Terkunci`, `AkunNonaktif`, `ReferensiTidakValid`, `ButuhGantiPin`).
- `AuthRepository`/`AuthUseCase` di `data/` (memakai DAO + UserPrefs):
  - `setupAdmin(username, pin) -> recoveryCode` (hanya bila belum ada akun admin).
  - `login(username, pin)`, `logout()`, `restoreSession()`.
  - `createAkun(role, refId, username, pin)`, `resetPin(akunId, pinBaru)`,
    `setAkunStatus(akunId, status)`, `resetPinWithRecovery(username, kode, pinBaru)`.
  - Validasi `refId`: record ada, `status == "Aktif"`, `deletedAt == null`.
  - Aturan gelap: lockout 5 percobaan → 5 menit; pembandingan username
    dinormalisasi lowercase/trim.
- Test unit baru: `AuthLogicTest` (hash/verify, lockout, sesi, aturan admin terakhir,
  nonaktif/soft-delete), `PermissionsTest` (matriks per peran).

### 8.3 Alur & UI

1. **Start aplikasi** (`MainActivity`/`AppRoot`):
   - kumpulkan state sesi + `hasAdminAccount`.
   - belum ada akun admin → `SetupAdminScreen` (wajib): nama pengelola, username,
     PIN, konfirmasi PIN → tampilkan **kode pemulihan sekali** dengan tombol salin
     dan peringatan menyimpannya.
   - ada admin, belum login / sesi kedaluwarsa → `LoginScreen`.
   - sesi valid → `NavHost` sesuai peran (`AdminNavHost`, `TutorNavHost`,
     `SiswaNavHost`).
2. **`LoginScreen`**: input username + PIN, tombol "Masuk", error generik, status
   terkunci (hitung mundur), tautan "Buka kunci dengan kode pemulihan" (khusus
   admin) atau arahkan ke halaman reset via recovery.
3. **Navigasi per peran** (jangan pakai satu NavHost admin untuk semua):
   - **Admin**: `NavHost` lama dipertahankan; tambah rute `akun` (Kelola Akun) di
     menu Pengaturan dan item profil/logout.
   - **Tutor**: tab bawah `Beranda`, `Jadwal`, `Siswa`, `Presensi`, `Honor`; layar
     detail read-only versi scope.
   - **Siswa**: tab bawah `Beranda`, `Jadwal`, `Riwayat`, `Tagihan`; layar detail
     read-only versi scope.
   - **Route guard** di composable: jika peran sesi tidak punya izin rute → redirect
     ke beranda peran (bukan crash).
4. **Kelola Akun (admin)**: daftar akun (username, peran, nama ref, status), tombol
   `Tambah Akun` (pilih peran → pilih Tutor/Murid aktif → username → PIN awal),
   aksi `Reset PIN`, `Nonaktifkan/Aktifkan`, `Buka Kunci`. Tampilkan PIN awal hanya
   sekali di dialog konfirmasi pembuatan.
5. **Menu akun / logout**: di top bar atau Pengaturan; konfirmasi logout; logout
   menghapus sesi DataStore dan kembali ke `LoginScreen`.
6. **Auto-lock**: catat `last_activity_at` saat navigasi/interaksi utama; jika idle
   > batas saat resume → tampilkan `LockScreen` (minta PIN akun yang sama cepat,
   tanpa username), atau fallback ke `LoginScreen`.
7. **Reuse layar admin yang ada** hanya jika komponennya murni presentasional.
   Screen admin yang membaca `AppViewModel` penuh (daftar semua murid/tutor/tagihan)
   **tidak boleh** dipakai langsung untuk peran non-admin.

### 8.4 Scoping Data

- Buat `PortalViewModel` (atau dua ViewModel: `TutorViewModel`, `SiswaViewModel`)
  yang menerima `akun`/`refId` dan hanya mengekspos flow ter-scope:
  - **Tutor**: `observeJadwalByTutor(refId)` (sudah ada), `observeKompetensi(refId)`
    (sudah ada), `observeKetersediaan(refId)` (sudah ada), presensi by tutor,
    pembayaran honor by tutor, turunan daftar murid unik dari jadwal miliknya
    (nama + jenjang + kelas + mapel; join manual di ViewModel dari data ter-scope).
  - **Siswa**: `observeJadwalByMurid(refId)` (sudah ada), presensi by murid, tagihan
    by murid, detail tagihan by tagihan miliknya, pembayaran tagihan miliknya.
- Tambah query DAO terparameterisasi untuk presensi/tagihan/pembayaran per `tutorId`
  / `muridId`; jika memakai filter in-memory, tetap pastikan hanya data ter-scope
  yang dikirim ke UI (jangan kirim list penuh lalu filter di composable).
- Semua aksi tulis tetap hanya ada di jalur admin. Jika nanti dibuka untuk tutor,
  setiap use case menerima `actor: Role` dan memeriksa izin sebelum memanggil
  repository.

### 8.5 Backup, Reset, dan Kompatibilitas

- `CsvBackup`:
  - `TABLES` yang diekspor/dimpor **tidak berubah**; `akun` tidak masuk ZIP.
  - Validasi impor tetap menerima arsip lama tanpa file akun.
  - Setelah impor berhasil, panggil `reconcileAkunRefs()`: akun `TUTOR`/`SISWA` yang
    `refId`-nya tidak ada di data hasil impor dinonaktifkan (bukan dihapus) agar
    riwayat akun tetap ada dan tidak bisa login.
  - `metadata.csv` tetap kompatibel.
- `resetAll()`: hapus `akun` + `clearSession()`; tampilkan alur setup admin lagi.
- `clean`/dokumentasi: FAQ dan README perlu menyebut login dan pengelolaan akun.
- `MigrationManager`: test bahwa backup pra-migrasi 4 → 5 dibuat dan data lama utuh.

### 8.6 File yang Akan Ditambah / Diubah (repo `lespri`)

| File | Status | Keterangan |
|---|---|---|
| `app/src/main/java/com/lespri/app/data/Entities.kt` | Ubah | Tambah `@Entity Akun` |
| `app/src/main/java/com/lespri/app/data/AppDatabase.kt` | Ubah | Tambah entity, `VERSION = 5`, `MIGRATION_4_5` |
| `app/src/main/java/com/lespri/app/data/LespriDao.kt` (atau `AkunDao.kt` baru) | Ubah/Baru | Query akun + query ter-scope |
| `app/src/main/java/com/lespri/app/data/CsvBackup.kt` | Ubah | Rekonsiliasi akun pasca-impor (tidak mengekspor akun) |
| `app/src/main/java/com/lespri/app/data/UserPrefs.kt` | Ubah | Key sesi + waktu aktivitas |
| `app/src/main/java/com/lespri/app/data/LespriRepository.kt` | Ubah | `resetAll()` menghapus akun; hook auth repository |
| `app/src/main/java/com/lespri/app/domain/Role.kt`, `Permissions.kt`, `PasswordHasher.kt`, `AuthModels.kt` | Baru | Logika murni + testable |
| `app/src/main/java/com/lespri/app/data/AuthRepository.kt` | Baru | Login, sesi, kelola akun, recovery |
| `app/src/main/java/com/lespri/app/ui/screens/LoginScreen.kt`, `SetupAdminScreen.kt`, `LockScreen.kt` | Baru | UI autentikasi |
| `app/src/main/java/com/lespri/app/ui/screens/AkunScreen.kt` | Baru | Kelola akun (admin) |
| `app/src/main/java/com/lespri/app/ui/screens/TutorPortalScreens.kt` | Baru | Beranda/Jadwal/Siswa/Presensi/Honor versi tutor |
| `app/src/main/java/com/lespri/app/ui/screens/SiswaPortalScreens.kt` | Baru | Beranda/Jadwal/Riwayat/Tagihan versi siswa |
| `app/src/main/java/com/lespri/app/ui/AppViewModel.kt` | Ubah (hati-hati) | Ekspos state sesi; jangan bocorkan data penuh ke portal; atau pisah `PortalViewModel` |
| `app/src/main/java/com/lespri/app/MainActivity.kt` | Ubah | Root: setup/login/peran; `AdminNavHost` diekstrak; route guard |
| `app/src/main/java/com/lespri/app/ui/screens/SettingsScreen.kt` | Ubah | Menu Kelola Akun + logout |
| `app/src/test/java/com/lespri/app/AuthLogicTest.kt`, `PermissionsTest.kt` | Baru | Test unit |
| `README.md`, `FAQ.md`, `CHANGELOG.md`, screenshot | Ubah | Dokumentasi fitur & alur baru |

Tidak diubah (di luar kebutuhan): mesin perhitungan tagihan/honor (`Billing.kt`,
`ScheduleLogic.kt`), `HelpService`, template WhatsApp, `gradle/libs.versions.toml`
(tidak ada dependensi baru untuk PBKDF2).

---

## 9. Keamanan, Privasi, dan Ancaman

| Ancaman | Dampak | Mitigasi V1 |
|---|---|---|
| Perangkat berpindah tangan tanpa izin | Data terlihat | Login per peran, auto-lock idle, logout; batas: pemilik perangkat/root tetap bisa membaca DB |
| Tebakan PIN | Akses akun lain | PIN min. 6 digit + hash PBKDF2 + lockout 5x |
| Kredensial bocor lewat backup | PIN terbaca | `akun` tidak diekspor; PIN tidak pernah ditulis ke CSV/log |
| Salah peran melihat data | Pelanggaran privasi anak | Izin di domain + scoping query/ViewModel + route guard + unit test |
| Akun tutor/siswa menyalahgunakan Asisten | Data luas terkirim ke AI | Asisten hanya untuk `PENGELOLA`; rute `help`/`faq` diblokir di portal |
| Data lama hilang saat update | Kehilangan data operasional | Migrasi aditif + backup pra-migrasi `MigrationManager` + test migrasi |
| Admin terkunci (lupa PIN) | Tidak bisa kelola | Kode pemulihan sekali tampil saat setup; reset lewat kode pemulihan |
| Sesi tetap aktif setelah record dinonaktifkan | Akses terus berjalan | Validasi ulang sesi saat start/resume; logout paksa bila ref nonaktif/terhapus |

**Batas keamanan yang eksplisit:** login lokal bukan batas keamanan kriptografis
terhadap pemilik perangkat atau HP yang di-root. Isolasi kuat hanya tercapai bila
server memegang data dan setiap pengguna punya perangkat/akun terpisah (Opsi B).

Privasi: tetap tanpa pengiriman data ke luar; data anak (nama, kelas, catatan)
tidak bertambah keluar perangkat. Bila suatu saat Opsi B dibangun, perlu persetujuan
orang tua/wali dan kepatuhan UU PDP sebelum data murid dikirim ke server.

---

## 10. Rencana Pengujian & Kriteria Penerimaan

### 10.1 Test Unit (wajib)

- `PasswordHasher`: hash tidak sama untuk PIN sama (salt berbeda), verifikasi benar,
  verifikasi salah, format hash tervalidasi, constant-time compare.
- `AuthLogic`: login sukses/gagal, lockout setelah N gagal, unlock setelah waktu,
  tolak akun nonaktif, tolak `refId` nonaktif/soft-deleted, reset PIN, recovery code
  sekali pakai, admin terakhir tidak bisa dinonaktifkan.
- `PermissionsTest`: matriks peran vs modul (tabel bagian 7).
- Regresi: `CoreLogicTest`, `HelpLogicTest`, `HelpReadOnlyGuardTest` tetap lulus.
- Migrasi 4 → 5 (instrumented test): data 16 tabel lama utuh, tabel `akun` ada.
- `CsvBackup`: ekspor tidak memuat data akun; impor ZIP lama tetap valid; akun dengan
  `refId` hilang menjadi nonaktif setelah impor.

### 10.2 Skenario Manual (QA)

1. Pasang baru → setup admin → kode pemulihan tampil → login admin → semua menu lama
   berfungsi.
2. Upgrade dari data v4 yang sudah berisi data → data utuh → setup admin muncul sekali
   → login → data tampil.
3. Admin membuat akun tutor X dan siswa Y → logout → login tutor X → hanya data X
   yang tampil; rute admin via deep link ditolak; Asisten tidak bisa dibuka.
4. Login siswa Y → hanya jadwal/presensi/tagihan Y; data siswa lain & honor tidak
   tampil.
5. PIN salah 5x → akun terkunci; setelah jeda atau dibuka admin → bisa login.
6. Nonaktifkan tutor X → sesi tutor X keluar dan login berikutnya ditolak.
7. Lupa PIN admin → reset via kode pemulihan → login dengan PIN baru.
8. Idle melewati batas → layar kunci → PIN benar → kembali ke layar semula.
9. Backup ZIP → data akun tidak ada di arsip; Reset Data → kembali ke setup admin.
10. Impor backup lama tanpa akun → berhasil; akun yang referensinya hilang nonaktif.
11. Uji aksesibilitas: font scale 200%, TalkBack pada layar login/setup/portal.

### 10.3 Definisi Selesai (V1)

- Semua poin 10.1 hijau, skenario 10.2 lulus di perangkat uji (min. low-end + satu
  perangkat utama).
- `README.md`/`FAQ.md`/`CHANGELOG.md` diperbarui; tidak ada perubahan perilaku admin
  yang tidak disebut.
- Tidak ada kredensial di repo, screenshot, log, atau file backup.

---

## 11. Opsi B — Multi-Perangkat Online (Gerbang Terpisah)

Aktifkan hanya jika keputusan pemilik adalah **tutor & siswa login dari HP
masing-masing**. Ini bukan lanjutan langsung V1, melainkan perubahan arsitektur.

Kebutuhan minimum:

- **Backend**: autentikasi (akun/OTP/email atau dibuat admin), database server,
  API, manajemen sesi/token, rate limit, audit.
- **Sinkronisasi**: sumber kebenaran pindah ke server atau admin app tetap lokal lalu
  sinkron dua arah; butuh strategi konflik, soft-delete, idempotensi, dan status
  offline per klien.
- **Keamanan & privasi**: data anak dikirim ke server → persetujuan wali, enkripsi
  transit & penyimpanan, kebijakan retensi, kepatuhan UU PDP; akses tutor dibatasi
  ketat per jadwal.
- **Distribusi**: aplikasi tutor/siswa terpisah atau satu aplikasi dengan peran;
  versi min. Android; notifikasi push/WhatsApp; biaya operasional server.
- **Prinsip produk berubah**: "tanpa server, satu perangkat, admin-only" perlu
  direvisi di README/FAQ/privacy policy.
- **Belum diestimasi** sampai keputusan D-01 jelas dan ada desain backend.

Alternatif antara tanpa backend (tidak disarankan untuk jangka panjang): ekspor
laporan PDF/CSV lalu dibagikan manual ke tutor/orang tua — tidak memenuhi kata
"login".

---

## 12. Risiko & Mitigasi

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Salah pilih Opsi A padahal tutor/siswa butuh HP sendiri | Fitur tidak memenuhi kebutuhan, harus bangun backend | Konfirmasi D-01 sebelum menulis kode |
| Admin lupa PIN | Terkunci dari data sendiri | Kode pemulihan saat setup + dokumentasi |
| Migrasi/restore merusak data lama | Kehilangan data operasional | Migrasi aditif, backup pra-migrasi, test migrasi & backup |
| Layar admin dipakai ulang untuk portal lalu bocor data | Privasi siswa/tutor | ViewModel/query ter-scope; larang pemakaian flow penuh di portal; test |
| PIN lemah / dibagikan | Akses tidak sah | Kebijakan PIN, PBKDF2, lockout, paksa ganti PIN awal |
| Data akun ikut ZIP backup | Kredensial bocor | `akun` tidak diekspor; test `CsvBackup` |
| Cakupan melebar ke izin tulis | Kompleksitas & risiko invarian keuangan | Kunci V1 read-only; fase tulis terpisah dengan audit |
| Performa PBKDF2 di UI thread | ANR | Jalankan di `Dispatchers.Default`; test waktu login |

---

## 13. Urutan Eksekusi & Estimasi (V1 Opsi A)

| Milestone | Isi | Estimasi |
|---|---|---|
| M0 | Finalisasi keputusan (bagian 15), matriks izin, mockup alur setup/login/portal | 0,5–1 hari |
| M1 | Entitas `Akun`, migrasi 4 → 5, DAO, `PasswordHasher`, `AuthRepository`, `Permissions`, test unit | 2–3 hari |
| M2 | `SetupAdminScreen`, `LoginScreen`, sesi DataStore, root navigasi per peran, upgrade path | 1–2 hari |
| M3 | Portal Tutor read-only (Beranda, Jadwal, Siswa, Presensi, Honor) + query scoping + guard | 2–3 hari |
| M4 | Portal Siswa read-only (Beranda, Jadwal, Riwayat, Tagihan) + query scoping + guard | 2–3 hari |
| M5 | Kelola Akun admin, reset PIN/recovery, lockout, auto-lock, copy/compatibility fix `CsvBackup` | 2 hari |
| M6 | QA matriks, migrasi, aksesibilitas, update README/FAQ/CHANGELOG/screenshot | 1–2 hari |

Total: **± 8–12 hari kerja**. M1–M2 bisa dirilis lebih dulu sebagai fondasi, tetapi
manfaat penuh baru terasa setelah M3–M5.

---

## 14. Checklist Implementasi

- [ ] D-01 dikonfirmasi pemilik (Opsi A lokal vs Opsi B backend)
- [ ] Matriks izin bagian 7 disetujui (termasuk data yang boleh dilihat siswa)
- [ ] Entitas `Akun` + `MIGRATION_4_5` + `VERSION = 5`
- [ ] `PasswordHasher`, `Role`, `Permissions`, `AuthRepository`
- [ ] `SetupAdminScreen`, `LoginScreen`, `LockScreen`, sesi DataStore
- [ ] Root navigasi per peran + route guard + pisah `AdminNavHost`
- [ ] `PortalViewModel` tutor & siswa + query DAO ter-scope
- [ ] Layar portal tutor read-only
- [ ] Layar portal siswa read-only
- [ ] `AkunScreen` kelola akun (buat, reset PIN, aktif/nonaktif, buka kunci)
- [ ] Recovery code admin + auto-lock
- [ ] `CsvBackup` aman terhadap akun; `resetAll()` bersihkan akun & sesi
- [ ] Test unit + migrasi + QA manual; regresi test lama hijau
- [ ] README, FAQ, CHANGELOG, screenshot diperbarui

---

## 15. Keputusan Terbuka (Perlu Jawaban Pemilik)

1. **Perangkat login:** tutor & siswa login di **perangkat pengelola yang sama**
   (Opsi A, rekomendasi V1) atau di **HP masing-masing** (Opsi B, butuh backend)?
2. **Izin tulis:** apakah V1 cukup *read-only* untuk tutor & siswa, atau tutor harus
   bisa mengisi presensi / mengubah ketersediaan / mengonfirmasi honor sejak awal?
3. **Akun siswa vs wali:** apakah SATU akun `SISWA` dipakai bersama orang tua/wali,
   atau perlu peran/akun `WALI` terpisah?
4. **Kredensial:** setuju username + PIN 6–8 digit (dibuat pengelola), atau mau
   password alfanumerik? Perlu login biometrik (sidik jari) untuk membuka kunci?
5. **Durasi auto-lock:** 15 menit idle cukup, atau perlu opsi lain (mis. 5 menit /
   langsung terkunci saat app ditinggalkan)?
6. **Data siswa untuk portal:** apakah `Tagihan.catatan` dan `Presensi.catatan`
   boleh ditampilkan ke siswa/wali, atau ada yang dianggap catatan internal?
7. **Asisten Lespri:** tetap admin-only (rekomendasi) — konfirmasi.
8. **Jika Opsi B:** preferensi backend, perkiraan biaya, dan siapa yang mengelola
   server? (Belum perlu dijawab bila memilih Opsi A.)
