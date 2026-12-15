> [!INFO] Cakupan dokumen
> Dokumen ini hanya memuat pain point yang **belum** tercakup oleh [README.md](README.md) (MVP maupun Fase 2). Pain point yang sudah diselesaikan oleh rencana aplikasi telah dihapus. ✅ = Teratasi sepenuhnya | ⚠️ = Parsial | ❌ = Belum tersedia

Berikut pain point pengelola **bimbel rumahan** yang belum tercakup rencana aplikasi **lespri** (Android offline-first, tanpa login/server/internet, backup via CSV).

## **1. Jadwal dan absensi**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 1 | Tidak ada ringkasan sisa pertemuan dalam satu periode penugasan | Penghitung sisa sesi per penugasan | ⚠️ Parsial — detail murid menampilkan jadwal mendatang dan riwayat sesi, tetapi sisa pertemuan masih dihitung manual dari periode penugasan |

## **2. Monitoring perkembangan siswa**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 2 | Tidak punya dokumentasi nilai/rapor siswa | Database nilai | ❌ Belum — presensi hanya menyimpan catatan evaluasi berupa teks |
| 3 | Sulit membandingkan perkembangan nilai | Grafik perkembangan | ❌ Belum — tidak ada grafik atau visualisasi tren |
| 4 | Sulit mengetahui kelemahan per mata pelajaran | Rekap catatan evaluasi per mapel | ⚠️ Parsial — catatan evaluasi tersimpan per sesi, belum dikelompokkan per mata pelajaran |
| 5 | Lupa murid mana yang perlu perhatian khusus | Penanda perhatian pada murid | ⚠️ Parsial — dashboard hanya memperingatkan murid berisiko berhenti (jarang hadir, tunggakan); kebutuhan belajar khusus belum ditandai terpisah |

## **3. Operasional pengajaran**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 6 | Soal latihan tercecer | Bank soal lokal | ❌ Belum |
| 7 | Sulit mengelompokkan soal berdasarkan pelajaran | Kategori dan tag soal | ❌ Belum |
| 8 | Tidak punya daftar materi untuk setiap jenjang | Kurikulum dan silabus sederhana | ⚠️ Parsial — katalog mata pelajaran hanya berisi nama dan jenjang |
| 9 | Lupa tugas mana yang sudah dikoreksi | Status koreksi tugas | ❌ Belum — tugas dicatat per sesi di presensi, status koreksi belum ada |
| 10 | Sulit mengelola ujian berkala | Jadwal dan pencatatan hasil tryout | ❌ Belum |

## **4. Retensi dan komunikasi orang tua**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 11 | Orang tua sering bertanya progres anak | Laporan perkembangan siap dibagikan | ❌ Belum — ringkasan teks yang dapat dibagikan baru direncanakan Fase 3 dan belum berformat laporan orang tua |
| 12 | Tidak punya dokumentasi keluhan orang tua | Catatan keluhan/komunikasi | ⚠️ Parsial — tersedia catatan bebas pada murid, belum ada kategori atau riwayat keluhan |

## **5. Pengelolaan bisnis bimbel**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 13 | Lupa menindaklanjuti calon murid | Follow-up tracker | ⚠️ Parsial — status **Calon** tersedia pada murid, belum ada pengingat atau riwayat follow-up |
| 14 | Tidak tahu sumber murid baru | Referral/source tracker | ❌ Belum |
| 15 | Tidak punya dokumentasi inventaris | Inventaris alat dan fasilitas | ❌ Belum |

---

## Ringkasan Status

| Kategori | Teratasi ✅ | Parsial ⚠️ | Belum ❌ | Total |
|----------|:---:|:---:|:---:|:---:|
| Jadwal dan absensi | 0 | 1 | 0 | 1 |
| Monitoring perkembangan siswa | 0 | 2 | 2 | 4 |
| Operasional pengajaran | 0 | 1 | 4 | 5 |
| Retensi dan komunikasi orang tua | 0 | 1 | 1 | 2 |
| Pengelolaan bisnis bimbel | 0 | 1 | 2 | 3 |
| **Total** | **0** | **6** | **9** | **15** |

> Catatan: Pain point yang sudah tercakup README.md — pendataan dan pencarian murid, status murid, jadwal bentrok, agenda harian, absensi, reschedule, rekap pertemuan, piutang dan cicilan, tunggakan, honor tutor, biaya operasional, laba rugi, statistik per mata pelajaran, database calon murid, serta alasan berhenti — telah dihapus dari daftar ini. Fitur bertanda ❌ dapat ditambahkan pada iterasi berikutnya di luar rencana MVP dan Fase 2.
