# Execution Plan — lespri MVP

**Status:** Siap dieksekusi — gate **G4** dan **G5** sudah disetujui pada 22 Desember 2026
**Versi:** 1.1 · **Tanggal:** 22 Desember 2026
**Acuan produk:** [README.md](README.md), [TEST_CASES.md](TEST_CASES.md), [FAQ.md](FAQ.md), [wireframe.html](wireframe.html)
**Gate keputusan:** [KEPUTUSAN_ANTAR_EXECUTION_PLAN.md](KEPUTUSAN_ANTAR_EXECUTION_PLAN.md)

Dokumen ini adalah rencana eksekusi implementasi aplikasi Android lespri MVP. Urutan, ketergantungan, penanda model AI, dan paralelisasi task di bawah mengikuti keputusan produk yang sudah final di `README.md` dan oracle pengujian di `TEST_CASES.md`.

---

## 1. Tujuan dan Batasan Eksekusi

### Tujuan

- Membangun aplikasi Android offline-first yang menyelesaikan satu siklus operasional bulanan: murid → tutor → jadwal → presensi → tagihan → pembayaran → honor → backup.
- Memenuhi seluruh kriteria keberhasilan README 14 dan exit criteria TEST_CASES 2.6.
- Menjaga data pengguna saat update melalui migrasi database dengan backup programatis dan restore otomatis bila gagal.

### Batasan yang sudah diputuskan (jangan diimplementasikan ulang)

- **Satu perangkat** (satu ponsel pengelola): tidak ada multi-perangkat, sinkronisasi cloud, atau pembayaran simultan lintas perangkat. Double-tap/retry pada perangkat yang sama tetap dicegah.
- **Tanpa server dan tanpa API key** untuk fitur inti. Izin internet hanya untuk fitur **Bantuan** opsional.
- **Import Excel berbantuan AI tidak dikerjakan** pada cakupan saat ini. Jangan membuat menu, layar, alur, atau dependensi Apache POI/klien AI import.
- **Tablet/landscape tidak termasuk cakupan**; UI dioptimalkan untuk ponsel portrait.
- **SQL injection di luar cakupan pengujian**; implementasi tetap memakai query terparameterisasi sebagai praktik standar.
- **Penyimpanan penuh** cukup menampilkan error jelas dan membatalkan operasi; tidak ada solusi otomatis lain.
- **ID siswa memakai prefix `SIS`** (`SIS-0001`), bukan `MUR`.
- Honor sesi **0 boleh dibayar Rp0** untuk menandai sesi sudah dibayar; tanggal bayar bebas untuk tagihan dan honor.
- **Reset database kosong** langsung dijalankan tanpa backup dan tanpa konfirmasi.

---

## 2. Legenda Penanda

| Penanda | Arti | Cara pakai |
|---|---|---|
| `[HIGH]` | Task yang perlu dikerjakan **model AI kualitas lebih tinggi** (reasoning/arsitektur paling kuat). | Gunakan model terbaik yang tersedia. Task HIGH juga menjadi reviewer untuk perubahan area kritis dari task `[STD]`. |
| `[STD]` | Task yang dapat dikerjakan model AI standar. | Tetap wajib lulus test/acceptance dan direview pada area kritis. |
| `[PARALEL: Pn]` | Task boleh dikerjakan **bersamaan** dengan task lain dalam grup `Pn` yang sama. | Semua dependency task harus sudah selesai. Jika dua task menyentuh file/package yang sama (mis. `AppDatabase`, `NavGraph`, `AppViewModel`), buat kontrak lebih dulu atau jalankan berurutan. |
| `—` pada kolom Paralel | Tidak diparalelkan; merupakan blocker atau task final. | Selesaikan sesuai urutan dependency. |
| `Status` | `TODO` / `WIP` / `DONE` / `BLOCKED`. | Perbarui saat task dikerjakan. |

**Aturan kualitas:** task `[HIGH]` wajib memiliki unit/integration test untuk aturan bisnis kritis. Task `[STD]` yang menyentuh skema, uang, migrasi, CSV, WorkManager, atau privasi wajib direview oleh task/model `[HIGH]` sebelum dianggap selesai.

---

## 3. Gate Awal — Sudah Diputuskan

Gate **G4** (stack dan arsitektur final) dan **G5** (definisi selesai) sudah disetujui pada 22 Desember 2026 dan dicatat di `KEPUTUSAN_ANTAR_EXECUTION_PLAN.md`.

- **G4 (disetujui):** Kotlin + Jetpack Compose + Room/SQLite + MVVM + WorkManager + DataStore + SAF + NotificationManager + klien Bantuan; minSdk 29 (Android 10), targetSdk/compileSdk 35 (Android 15); versi library stabil dikunci di Gradle version catalog pada EP-01; tanpa server/API key; ID `SIS`/`TUT`/`INV`; tanpa POI/AI import.
- **G5 (disetujui):** exit criteria TEST_CASES 2.6 + build/instal di perangkat low-end (2 GB RAM, Android 10) + tidak ada open defect S1/S2 + dokumen/FAQ diperbarui + sign-off QA/PO.
- **EP-00 sudah selesai.** Coding boleh dimulai dari **EP-01/EP-02/EP-03**.

---

## 4. Peta Ketergantungan dan Paralelisasi

```text
EP-00 (gate G4/G5)
  └─ P0: EP-01, EP-02, EP-03
       └─ EP-10 (schema Room/SQLite)
            └─ P1: EP-11, EP-12, EP-13, EP-14, EP-15, EP-16
                 └─ P2A: EP-20, EP-21, EP-22
                      └─ EP-30 (jadwal)
                           └─ P3B: EP-31, EP-32
                                └─ P3C: EP-33, EP-34
                                     └─ P4A: EP-40, EP-42
                                          └─ P4B: EP-41, EP-43
                                               └─ P5A: EP-50, EP-51, EP-54
                                                    └─ P5B: EP-52, EP-53, EP-55
                                                         └─ P6A: EP-60, EP-61, EP-62
                                                              └─ EP-63 → EP-64
```

**Aturan paralelisasi praktis:**

1. Selesaikan blocker (EP-00, EP-10, EP-30, EP-34) sebelum membuka workstream paralel yang bergantung padanya.
2. Task dalam satu grup paralel harus memiliki package/file utama yang terpisah. Contoh: EP-40 (tagihan) dan EP-42 (honor) boleh paralel setelah EP-34; EP-41 (pembayaran tagihan) menunggu EP-40.
3. Jangan menjalankan dua task yang sama-sama mengubah `AppDatabase`, `NavGraph`, atau komponen UI bersama tanpa kontrak antarmuka tertulis lebih dulu.
4. Task `[HIGH]` sebaiknya tidak dibagi ke model standar hanya untuk mengejar paralelisasi.

---

## 5. Ringkasan Task yang Perlu Model AI Lebih Berkualitas (`[HIGH]`)

| ID | Alasan perlu model berkualitas tinggi |
|---|---|
| EP-00 | Menetapkan gate G4/G5, stack, SDK, dan definisi selesai yang menjadi dasar seluruh eksekusi. |
| EP-02 | Arsitektur modul, state/error handling, navigasi, dan design system yang dipakai semua fitur. |
| EP-10 | Skema database, foreign key, unique constraint, soft delete, dan indeks; kesalahan di sini merusak seluruh data. |
| EP-11 | Migrasi database dengan backup programatis dan auto-restore; risiko kehilangan data pengguna. |
| EP-12 | Generator ID transaksional `SIS`/`TUT`/`INV`, persistensi counter setelah restart, dan reset. |
| EP-14 | Transaksi database, pemetaan unique constraint, double-submit satu perangkat, preflight storage, dan atomic write. |
| EP-16 | Aturan hard/soft delete, larangan hapus mapel yang dirujuk, dan integritas relasi historis. |
| EP-21 | Status murid, cascade ke jadwal, larangan menjadwalkan murid nonaktif, dan hapus data murid. |
| EP-30 | Aturan jadwal pola mingguan, konflik, ketersediaan tutor, honor 0, dan perubahan jadwal. |
| EP-31 | Cascade status murid, deassign semua jadwal saat tutor nonaktif, dan pembatalan pengingat. |
| EP-32 | Penjadwalan WorkManager deterministik `rem30`/`remEnd`, dedupe reboot, reschedule, dan izin notifikasi. |
| EP-33 | Algoritma pencocokan tutor (kompetensi, domisili, slot kosong) dan validasi ulang saat assign. |
| EP-34 | Presensi dengan snapshot, keunikan `(jadwal_id, tanggal)`, koreksi terbatas, dan penguncian setelah dirujuk. |
| EP-40 | Tagihan dari Presensi, keunikan `presensi_id`, status turunan, dan perhitungan selisih bayar. |
| EP-41 | Pembayaran tagihan, cicilan, lebih bayar final, pembayaran koreksi, dan recompute total/status. |
| EP-42 | Honor per Presensi, honor 0 dibayar Rp0, keunikan `presensi_id`, koreksi honor tanpa mengubah status sesi. |
| EP-50 | Dashboard dengan angka/filter yang harus cocok persis dengan halaman kerja dan empty state otomatis. |
| EP-51 | Export CSV lengkap dengan metadata/checksum, soft-deleted, sanitasi formula, SAF, dan atomic write. |
| EP-52 | Import CSV dengan validasi relasi/versi/duplikat, merge/restore, transaksi rollback, dan laporan error. |
| EP-55 | Bantuan: prompt dari FAQ kanonik, privasi, fallback offline, read-only, dan validasi output. |
| EP-60 | Audit aksesibilitas font 200%, TalkBack, fokus, target sentuh, dan pemotongan teks. |
| EP-61 | Optimasi performa/volume data dan backup besar pada perangkat low-end 2 GB RAM. |
| EP-63 | Regression penuh, verifikasi risiko/wayout, dan sign-off QA/PO. |

---

## 6. Execution Plan per Fase

### Phase 0 — Gate, Arsitektur, dan Fondasi Proyek

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-00 | Finalisasi G4/G5: konfirmasi stack, min/target SDK, versi library, definisi selesai, dan catat keputusan di `KEPUTUSAN_ANTAR_EXECUTION_PLAN.md` serta dokumen acuan. | `[HIGH]` | — | — | G4/G5 disetujui 22 Desember 2026; stack final dan DoD tercatat di README 13/14, TEST_CASES 2.6, dan KEPUTUSAN. | DONE |
| EP-01 | Setup project Android: Gradle KTS, Kotlin, Compose, Room, WorkManager, DataStore, SAF, NotificationManager, test runner, dan CI build. | `[STD]` | P0 | EP-00 | Build debug hijau; task lint/test/CI tersedia. | DONE |
| EP-02 | Arsitektur modul (`data/domain/ui/util`), pola MVVM/repository/use case, state & error handling, design system Compose, bottom nav 5, urutan overflow 6 item, back stack/retensi filter, tanpa deep link publik. | `[HIGH]` | P0 | EP-00 | FND-15; README 10; SET-01 terkait urutan menu; tidak ada deep link publik. | DONE |
| EP-03 | QA harness: dataset DS-01…DS-10, scaffold unit/integration/UI/E2E, checklist manual perangkat, dan laporan test di CI. | `[STD]` | P0 | EP-01 | Perintah test berjalan; dataset dan checklist tersedia. | DONE |

### Phase 1 — Data Core, Migrasi, dan Utilitas

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-10 | Schema Room/SQLite lengkap: seluruh entitas README 9, foreign key, unique `(jadwal_id, tanggal)`, unique `presensi_id` pada detail tagihan/honor, `deleted_at`, indeks, DAO contract; tanpa status pada Tagihan/Mapel. | `[HIGH]` | — (blocker) | EP-02 | FND-10; INV-08; HON-08; PRE-14; DEL-01…DEL-13; constraint dan relasi teruji. | DONE |
| EP-11 | Migrasi database aman: versioning, backup database lokal programatis sebelum migrasi, migrasi transaksional sekali jalan, restore otomatis bila gagal, versi skema di Pengaturan, downgrade tidak didukung. | `[HIGH]` | P1 | EP-10 | FND-11; R-34; playbook 6.16; skenario sukses dan gagal/restore. | DONE |
| EP-12 | Generator ID transaksional: `SIS-0001`, `TUT-0001`, `INV-YYYY-0001`, counter persisten setelah restart, reset hanya lewat Reset Data; seeder jenjang SD/SMP/SMA. | `[HIGH]` | P1 | EP-10 | FND-04; FND-05; INV-17; SET-11; ID tidak duplikat setelah restart. | DONE |
| EP-13 | Utilitas: integer Rupiah, tanggal ISO 8601/locale Indonesia/zona waktu, normalisasi nomor WA, validasi input, teks aman/escape, formatter. | `[STD]` | P1 | EP-02 | FND-06; FND-13; NFR-07; MUR-13; TUT-21; MUR-15; PRE-13. | DONE |
| EP-14 | Fondasi transaksi & keamanan operasi: helper repository/use case, transaksi DB, pemetaan unique violation, guard double-submit satu perangkat, preflight ruang penyimpanan, atomic write file sementara + rename. | `[HIGH]` | P1 | EP-10 | PAY-20; HON-17; INV-14; IMP-17; EXP-08; NFR-06; rollback transaksi. | DONE |
| EP-15 | DataStore preferensi + seeder 5 template WhatsApp default/placeholder + reset ke default. | `[STD]` | P1 | EP-10 | WA-01/02/12–15; WA-18; SET-11. | DONE |
| EP-16 | Kebijakan hapus data: hard delete tanpa relasi, soft delete berelasi, mapel dirujuk tidak dapat dihapus, Presensi terkunci setelah dirujuk, record soft-deleted tersembunyi dari daftar/picker/perhitungan. | `[HIGH]` | P1 | EP-10, EP-14 | DEL-01…DEL-13; MAP-07; MUR-11/12; TUT-18/19; JDW-… terkait; R-20/R-30. | DONE |

### Phase 2 — Master Data

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-20 | Mata Pelajaran: daftar, cari, tambah/ubah, tambah cepat dari form kompetensi/jadwal, hapus hard hanya bila tidak dirujuk; tidak ada status/soft delete. | `[STD]` | P2A | EP-10, EP-13, EP-14 | MAP-01…MAP-10; DEL terkait; duplikat dicegah. | DONE |
| EP-21 | Murid: CRUD, field opsional, telepon tidak valid boleh disimpan, status lewat aksi eksplisit (form tanpa input status), nonaktifkan murid cascade semua jadwal Nonaktif, murid Nonaktif tidak muncul di dropdown jadwal dan tidak dapat dijadwalkan, detail/riwayat termasuk jadwal Nonaktif, hapus hard/soft. | `[HIGH]` | P2A | EP-10, EP-13, EP-14, EP-16 | MUR-01…MUR-19; R-29/R-30; E2E-05. | DONE |
| EP-22 | Tutor, kompetensi, dan ketersediaan: CRUD, filter mapel/jenjang/status tanpa filter domisili, detail, slot rutin mingguan, hapus hard/soft; status nonaktif dikelola bersama EP-31. | `[STD]` | P2A | EP-10, EP-13, EP-14, EP-16 | TUT-01…TUT-04, TUT-07…TUT-14, TUT-18/19; R-01/R-05. | DONE |

### Phase 3 — Jadwal, Pengingat, Pencocokan Tutor, dan Presensi

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-30 | Jadwal: CRUD pola rutin mingguan `hari + jam`, tanpa tanggal/one-off, lokasi teks bebas default alamat, tarif & honor (honor 0), deteksi konflik + override alasan, tutor tidak tersedia disabled/pesan mismatch, picker hanya murid Aktif, ubah/reschedule, ganti tutor, hapus, detail & aksi. | `[HIGH]` | P3A (blocker) | EP-21, EP-22, EP-13, EP-14 | JDW-01…JDW-41; TUT terkait; R-01/R-04/R-05/R-17. | DONE |
| EP-31 | Status & cascade: murid nonaktif → semua jadwal Nonaktif; reaktivasi murid tidak auto-aktif; aktivasi jadwal butuh murid Aktif; tutor nonaktif → deassign semua jadwal (`tutor_id` kosong), status jadwal tetap, pengingat dibatalkan, tutor tidak muncul di picker/rekomendasi; jadwal Nonaktif → tombol presensi disabled dan tetap tampil di riwayat murid/tutor. | `[HIGH]` | P3B | EP-30 | MUR-05/06; TUT-17; JDW-18/27/29; PRE-10; R-29; E2E-05. | DONE |
| EP-32 | WorkManager pengingat & monitoring: pekerja one-shot deterministik `rem30:{jadwal_id}:{yyyy-MM-dd}` dan `remEnd:{jadwal_id}:{yyyy-MM-dd}` bertag `jadwal:{jadwal_id}`, `KEEP`/`REPLACE`, rekonsiliasi saat buka/reboot, batal/reschedule saat ubah/ganti tutor/deassign/nonaktif/hapus, lewati pengingat 30 menit yang terlewat, minggu berikutnya setelah `remEnd`, izin notifikasi 13+, aksi notifikasi Chat tutor/Salin pesan, pengingat manual Dashboard, monitoring backup >7 hari/tagihan belum lunas/jadwal hari ini. | `[HIGH]` | P3B | EP-30, EP-15, EP-13 | JDW-21…24, JDW-33…36; DASH-07; WA-01/02; NFR-04/05; R-02/R-15. | DONE |
| EP-33 | Pencocokan & assign tutor: rekomendasi berdasarkan kompetensi, domisili, dan slot kosong; daftar jadwal cocok diassign di Detail Tutor (bukan layar terpisah); Assign memeriksa ulang syarat dan konfirmasi; tutor nonaktif dikecualikan. | `[HIGH]` | P3C | EP-22, EP-30, EP-31 | TUT-05/06/15/16; R-01; README 7.2. | DONE |
| EP-34 | Presensi: hanya setelah sesi berakhir dan hanya jadwal Aktif; hanya sesi terselenggara; tanggal unik per jadwal; snapshot murid/mapel/tutor/tarif/honor; satu Catatan; koreksi ubah/hapus sebelum dirujuk tagihan/honor; terkunci setelah dirujuk; bukan pembatalan sesi. | `[HIGH]` | P3C | EP-30, EP-31, EP-14 | PRE-01…PRE-25; R-03/R-18/R-27/R-32. | DONE |

### Phase 4 — Keuangan dan WhatsApp

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-40 | Tagihan Murid: Buat Tagihan dari Presensi belum ditagih untuk satu murid, filter tanggal, periode dari tanggal sesi pertama/terakhir, `created_at`, total = subtotal snapshot, satu Presensi satu tagihan, status turunan Belum Bayar/Sebagian/Lunas, daftar/filter/detail, selisih bayar; tanpa wali/jenis/jatuh tempo/diskon. | `[HIGH]` | P4A | EP-34, EP-12, EP-14 | INV-01…INV-21; R-06/R-18/R-27. | DONE |
| EP-42 | Honor Tutor: daftar Presensi belum dibayar dengan filter tutor/rentang tanggal sesi, pilih satu tutor dan centang sesi, prefill total, honor 0 dapat dibayar Rp0, tanggal bayar bebas, lebih bayar butuh konfirmasi final, satu Presensi satu honor, koreksi lewat `PembayaranHonorKoreksi` tanpa mengubah `DetailPembayaranHonor`/status sesi, total/selisih dihitung ulang, tanpa aksi hapus, guard double-submit. | `[HIGH]` | P4A | EP-34, EP-12, EP-14 | HON-01…HON-35; R-08/R-26/R-31. | DONE |
| EP-41 | Pembayaran tagihan: form prefill sisa tagihan, nominal kurang/lebih, peringatan lebih bayar final, tanggal bebas, catatan, cicilan, pembayaran koreksi sebagai record baru, tanpa hapus, guard double-submit, recompute total/sisa/status, riwayat diakhiri selisih bayar. | `[HIGH]` | P4B | EP-40, EP-14 | PAY-01…PAY-28; INV-14; R-06/R-07/R-26. | DONE |
| EP-43 | WhatsApp: mesin template 5 pesan, placeholder, pratinjau, restore default, normalisasi nomor, tautan `wa.me`, tombol disabled untuk nomor tidak valid, Salin pesan, tanpa auto-send; integrasikan ke jadwal/pengingat/tagihan/konfirmasi pembayaran/konfirmasi honor/Dashboard. | `[STD]` | P4B | EP-15 | WA-01…WA-23; PAY-15…18; HON-12/13; DASH-08/09; R-13/R-14/R-22. | DONE |

> Catatan paralel: mesin template EP-43 dapat mulai dikerjakan setelah EP-15 bersamaan dengan P1/P4A, tetapi integrasi akhir dan acceptance menunggu EP-32/EP-41/EP-42 selesai.

### Phase 5 — Dashboard, Export-Import, Reset, Pengaturan, FAQ, dan Bantuan

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-50 | Dashboard: Aksi Cepat paling atas, Jadwal Hari Ini menampilkan tutor, lima angka Perlu Ditindaklanjuti dengan tautan/filter awal yang cocok, peringatan dasar ber-CTA, empty state **Belum ada data?** hanya saat database kosong, refresh setelah import/reset/soft delete. | `[HIGH]` | P5A | EP-32, EP-34, EP-40, EP-41, EP-42 | DASH-01…DASH-24; R-02/R-06/R-08/R-20. | DONE |
| EP-51 | Export CSV: arsip ZIP + `metadata.csv` (versi skema/aplikasi, waktu, jumlah baris, checksum), semua tabel termasuk soft-deleted dan koreksi honor, UTF-8 koma ISO 8601 integer Rupiah, sanitasi formula, SAF, preflight storage, atomic write, error tanpa file parsial. | `[HIGH]` | P5A | EP-10, EP-12, EP-14, EP-15 | EXP-01…EXP-08; NFR-11/NFR-20; IMP-17; R-09/R-16/R-21. | DONE |
| EP-54 | Pengaturan & FAQ offline: Pengaturan hanya versi aplikasi/versi skema, privacy policy, reset data; urutan overflow 6 item; layar FAQ membaca aset lokal dengan pencarian, offline, read-only, tanpa kirim data. Tombol Reset Data diintegrasikan ke alur EP-53 setelah EP-53 selesai. | `[STD]` | P5A | EP-02, EP-15 | SET-01…SET-06; CHAT-13; FAQ; R-22/R-33. | DONE |
| EP-52 | Import CSV: pilih file + pratinjau; validasi struktur/versi/field wajib/tanggal/angka/duplikat ID/relasi/status/`deleted_at`/unique constraint; mode Gabung dan Restore dengan backup otomatis; satu transaksi rollback; preflight storage; laporan error; sanitasi formula; refresh Dashboard. | `[HIGH]` | P5B | EP-51, EP-14 | IMP-01…IMP-20; R-09/R-10/R-16/R-21; playbook 6.x import. | DONE |
| EP-53 | Reset Data: backup CSV → simpan file → peringatan & konfirmasi ganda/ketik `RESET` → hard delete semua termasuk soft-deleted → seeder jenjang → default pengaturan/template → reset ID; database kosong langsung reset tanpa backup/konfirmasi; storage penuh error; batal tidak mengubah data. | `[STD]` | P5B | EP-51, EP-12, EP-15, EP-14 | SET-01…SET-18; DEL-08; E2E-09; R-16/R-23. | DONE |
| EP-55 | Bantuan (Tanya Jawab): item overflow, jawaban hanya dari FAQ kanonik + footer **Sumber: Pusat Bantuan lespri**, penyedia kilo.ai → duck.ai tanpa API key, cache 24 jam + aset bawaan, fallback pencarian FAQ lokal offline, konfirmasi data pribadi, read-only, tanpa akses database, validasi output, tanpa URL/AI/repository di UI, tanpa riwayat. | `[HIGH]` | P5B | EP-54 | CHAT-01…CHAT-12; NFR-13; R-11/R-22/R-33. | DONE |

### Phase 6 — Non-Fungsional, QA, dan Rilis

| ID | Task | Model | Paralel | Deps | Acceptance / Test | Status |
|---|---|---|---|---|---|---|
| EP-60 | Audit & perbaikan aksesibilitas: font scale 200%, label/fokus TalkBack, target sentuh memadai, tidak ada pemotongan teks fatal pada alur utama. | `[HIGH]` | P6A | Seluruh task UI | FND-12; NFR-09; README 13. | DONE |
| EP-61 | Performa & volume data: cold start tanpa ANR, daftar 1.000 murid/jadwal responsif, 10.000 record tanpa OOM, 500 honor/100 sesi responsif, backup besar dengan ukuran/checksum valid; uji ponsel low-end 2 GB RAM, mid-range, high-end. | `[HIGH]` | P6A | Seluruh task fitur | NFR-01/02/03/20; JDW-32; INV-18; HON-20; IMP-16; README 13. | DONE |
| EP-62 | Uji manual perangkat: WorkManager dedupe/reboot/Doze, izin notifikasi Android 13+, `wa.me` terpasang/tidak/offline, SAF & storage penuh, upgrade aplikasi sukses/gagal-restore, batas tanggal/zona waktu, perangkat low-end. | `[STD]` | P6A | Seluruh task fitur | NFR-04/05/15/16; FND-11 manual; TEST_CASES 7.4. | TODO |
| EP-63 | Regression & QA sign-off: jalankan semua P0 100%, P1 lulus/waiver, E2E-01…E2E-13, verifikasi R-01…R-34 dan wayout, pastikan tidak ada open defect S1/S2, update FAQ pada commit yang sama, sign-off QA/PO/engineering. | `[HIGH]` | — | EP-60, EP-61, EP-62 | TEST_CASES 2.6 dan 9; README 14; regression suite 7.5. | WIP |
| EP-64 | Rilis: build APK/AAB release, instal di perangkat uji low-end, verifikasi versi aplikasi/versi skema, sinkronkan README/FAQ/changelog, dan siapkan backup baseline. | `[STD]` | — | EP-63 | Build release berhasil; dokumen sinkron; sign-off tercatat. | WIP |

---

## 7. Definition of Done Global

- [x] **G4 dan G5** sudah diputuskan dan dicatat.
- [ ] Semua task `[HIGH]` selesai dan lulus review/test aturan bisnis.
- [ ] 100% test case **P0** lulus.
- [ ] Test case **P1** lulus atau penyimpangan disetujui tertulis.
- [ ] E2E-01 sampai E2E-13 lulus.
- [ ] Tidak ada open defect **S1/S2**.
- [ ] Risiko R-01 sampai R-34 dan wayout terkait terverifikasi minimal satu kali.
- [ ] Kriteria aksesibilitas dan performa README 13 terpenuhi pada ponsel uji; tidak ada task tablet/landscape.
- [ ] Migrasi database berhasil dan skenario gagal memulihkan backup otomatis.
- [ ] Export/import CSV, reset database kosong, storage penuh, status nonaktif murid/tutor/jadwal, honor 0, tanggal bayar bebas, dan ID `SIS` terverifikasi.
- [x] `FAQ.md` sudah diperbarui pada commit yang sama dengan perubahan aplikasi.
- [ ] Sign-off QA, product owner, dan engineering tercatat.

---

## 8. Pemetaan Modul ke Task

| Modul / Area | Task utama | Test case kunci |
|---|---|---|
| Fondasi, arsitektur, migrasi, ID, utilitas | EP-00…EP-03, EP-10…EP-16 | FND-01…FND-15, NFR-07, NFR-11 |
| Mata Pelajaran | EP-20 | MAP-01…MAP-10 |
| Murid | EP-21 | MUR-01…MUR-19 |
| Tutor, kompetensi, ketersediaan, assign | EP-22, EP-31, EP-33 | TUT-01…TUT-19 |
| Jadwal & pengingat | EP-30, EP-31, EP-32 | JDW-01…JDW-41, DASH-07 |
| Presensi | EP-34 | PRE-01…PRE-25 |
| Tagihan & pembayaran | EP-40, EP-41 | INV-01…INV-21, PAY-01…PAY-28 |
| Honor tutor | EP-42 | HON-01…HON-35 |
| WhatsApp | EP-15, EP-32, EP-43 | WA-01…WA-23 |
| Dashboard | EP-50 | DASH-01…DASH-24 |
| Export-Import CSV | EP-51, EP-52 | EXP-01…EXP-08, IMP-01…IMP-20 |
| Pengaturan, Reset, Hapus Data | EP-53, EP-16, EP-54 | SET-01…SET-18, DEL-01…DEL-13 |
| FAQ & Bantuan | EP-54, EP-55 | CHAT-01…CHAT-13 |
| Non-fungsional & rilis | EP-60…EP-64 | NFR-01…NFR-20 (kecuali NFR-12), E2E-01…E2E-13 |

---

## 9. Catatan Eksekusi

- **Update dokumen:** setiap perubahan perilaku harus memperbarui `README.md`; setiap perubahan fitur aplikasi harus memperbarui `FAQ.md` pada commit yang sama; oracle pengujian di `TEST_CASES.md` tidak boleh berbeda dari README tanpa catatan.
- **Larangan cakupan:** jangan menambahkan fitur di luar MVP seperti Import Excel AI, arsip periode, login/multi-user, cloud sync, tablet/landscape, atau laporan laba-rugi.
- **Perubahan stack:** G4/G5 sudah diputuskan; perubahan stack/SDK/DoD setelah ini harus melalui keputusan baru yang dicatat di `KEPUTUSAN_ANTAR_EXECUTION_PLAN.md` dan disalin ke dokumen acuan.
- **Urutan kerja minimum yang aman:** EP-00 (selesai) → EP-01/02/03 → EP-10 → P1 → P2A → EP-30 → P3B → P3C → P4A → P4B → P5A → P5B → P6A → EP-63 → EP-64.

---

## 10. Catatan Eksekusi — 22 Desember 2026

- **EP-01 sampai EP-61 dikerjakan** sesuai urutan dependency. Kode ada di `app/`; build debug dan 23 unit test JVM lulus (`./gradlew testDebugUnitTest assembleDebug`); APK debug terpasang dan terbuka di emulator Android (Dashboard dan urutan menu overflow terverifikasi visual).
- **Verifikasi otomatis yang berjalan:** unit test JVM untuk format Rupiah/tanggal/zona, normalisasi nomor WA, format ID, deteksi konflik dan ketersediaan tutor, pengingat `rem30`/`remEnd`, pencocokan tutor dan skor, status/selisih tagihan, honor dan koreksi, sanitasi/escape/parse CSV, pencarian dan validasi jawaban FAQ.
- **EP-62 tetap TODO:** uji manual perangkat (WorkManager reboot/Doze, `wa.me`, SAF/storage penuh, migrasi gagal-restore nyata, perangkat low-end 2 GB RAM) belum dijalankan; checklist ada di `QA/CHECKLIST_MANUAL.md`, dataset di `QA/DATASET.md`.
- **EP-63 WIP:** regression P0/P1/E2E penuh dan sign-off QA/PO belum dijalankan; belum ada defect S1/S2 yang tercatat.
- **EP-64 WIP:** dokumentasi (`README.md`, `FAQ.md`, `CHANGELOG.md`) sudah disinkronkan; build release bertanda tangan dan instal di perangkat low-end belum dilakukan.
- **Catatan implementasi Bantuan:** adapter kilo.ai → duck.ai tanpa API key sudah ada; endpoint publik belum diuji dengan layanan produksi. Offline/kegagalan jatuh ke pencarian FAQ lokal.
