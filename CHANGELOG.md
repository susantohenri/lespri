# Changelog — lespri

## 1.0.0 — 22 Desember 2026 (MVP)

Rilis implementasi MVP sesuai `EXECUTION_PLAN.md`, `README.md`, dan `TEST_CASES.md`.

### Ada sekarang
- Fondasi: Kotlin + Jetpack Compose + Room/SQLite + MVVM + WorkManager + DataStore + SAF + NotificationManager; minSdk 29, targetSdk/compileSdk 35.
- Skema Room lengkap: jenjang, murid (`SIS-0001`), tutor (`TUT-0001`), kompetensi, ketersediaan, mata pelajaran, jadwal (pola mingguan), presensi (unik `jadwal_id` + `tanggal`, snapshot), tagihan (`INV-YYYY-0001`), detail tagihan (unik `presensi_id`), pembayaran tagihan, pembayaran honor, detail pembayaran honor (unik `presensi_id`), koreksi honor, pengaturan.
- Migrasi database dengan backup programatis sebelum migrasi dan restore otomatis bila gagal; versi skema di Pengaturan.
- Generator ID transaksional yang persisten setelah restart; counter direset hanya oleh Reset Data.
- Master data: murid (cascade Nonaktif ke jadwal, status lewat aksi eksplisit), tutor (kompetensi, ketersediaan, nonaktif = deassign semua jadwal), mata pelajaran (larangan hapus bila dirujuk).
- Jadwal: pola rutin mingguan, deteksi konflik + override alasan, ketersediaan tutor wajib, pengingat WorkManager `rem30`/`remEnd` deterministik dengan aksi notifikasi, pencocokan tutor dan Assign di detail tutor.
- Presensi: hanya setelah sesi berakhir dan jadwal Aktif, koreksi/hapus selama belum dirujuk, terkunci setelah dirujuk.
- Keuangan: Buat Tagihan dari Presensi, pembayaran cicilan/kurang/lebih bayar final, pembayaran koreksi; honor per sesi termasuk honor Rp0, tanggal bayar bebas, lebih bayar final, koreksi honor tanpa mengubah status sesi.
- Dashboard: Aksi Cepat paling atas, Jadwal Hari Ini dengan nama tutor, lima angka tindak lanjut dengan filter awal, peringatan ber-CTA, empty state otomatis.
- Export-import CSV (ZIP + `metadata.csv` versi/jumlah/checksum, soft-deleted ikut diekspor, sanitasi formula, transaksi rollback, mode Gabung/Restore dengan backup otomatis), Reset Data, Pengaturan (versi, privacy policy, reset).
- WhatsApp: lima template yang dapat diubah, placeholder, pratinjau, kembalikan default, tautan `wa.me` (tanpa auto-send).
- FAQ offline dan Bantuan (opsional, butuh internet) dengan cache 24 jam + aset bawaan, fallback pencarian FAQ lokal, validasi output, read-only, tanpa riwayat.
- Unit test JVM untuk aturan kritis (format, ID, jadwal, konflik, pengingat, pencocokan tutor, tagihan, honor, CSV, FAQ).

### Belum diverifikasi / belum selesai
- EP-62: uji manual perangkat (WorkManager reboot/Doze, `wa.me` terpasang/tidak, SAF/storage penuh, migrasi nyata gagal-restore, perangkat low-end 2 GB RAM).
- EP-63: regression penuh P0/P1/E2E dan sign-off QA/PO.
- EP-64: build release bertanda tangan dan instal di perangkat low-end.
- Klien Bantuan memakai endpoint publik kilo.ai → duck.ai tanpa API key; ketahanan endpoint produksi belum diuji dengan kunci sungguhan.
