> [!INFO] Cakupan dokumen
> Dokumen ini hanya memuat pain point yang **belum** tercakup oleh [README.md](README.md) (MVP). Pain point yang sudah diselesaikan oleh rencana aplikasi telah dihapus. ✅ = Teratasi sepenuhnya | ⚠️ = Parsial | ❌ = Belum tersedia

Berikut pain point pengelola **bimbel rumahan** yang belum tercakup rencana aplikasi **lespri** (Android offline-first, tanpa login/server, backup via CSV, serta import Excel opsional berbantuan AI untuk onboarding).

## **1. Jadwal dan Absensi**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 1 | Tidak ada ringkasan sisa pertemuan dalam satu periode les | Penghitung sisa pertemuan per murid/mapel | ⚠️ Parsial — detail murid menampilkan jadwal mendatang dan riwayat pertemuan, tetapi sisa pertemuan masih dihitung manual |

## **2. Monitoring perkembangan siswa**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 2 | Tidak punya dokumentasi nilai/rapor siswa | Database nilai | ❌ Belum — presensi hanya menyimpan satu Catatan berupa teks |
| 3 | Sulit membandingkan perkembangan nilai | Grafik perkembangan | ❌ Belum — tidak ada grafik atau visualisasi tren |
| 4 | Sulit mengetahui kelemahan per mata pelajaran | Rekap catatan evaluasi per mapel | ⚠️ Parsial — catatan evaluasi tersimpan per pertemuan, belum dikelompokkan per mata pelajaran |
| 5 | Lupa murid mana yang perlu perhatian khusus | Penanda perhatian pada murid | ⚠️ Parsial — kebutuhan belajar khusus baru tersimpan sebagai catatan bebas pada murid; penanda perhatian khusus dan peringatan murid berisiko berhenti belum tersedia |

## **3. Operasional pengajaran**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 6 | Soal latihan tercecer | Bank soal lokal | ❌ Belum |
| 7 | Sulit mengelompokkan soal berdasarkan pelajaran | Kategori dan tag soal | ❌ Belum |
| 8 | Tidak punya daftar materi untuk setiap jenjang | Kurikulum dan silabus sederhana | ⚠️ Parsial — katalog mata pelajaran hanya berisi nama |
| 9 | Lupa tugas mana yang sudah dikoreksi | Status koreksi tugas | ❌ Belum — tugas dicatat dalam Catatan presensi, status koreksi belum ada |
| 10 | Sulit mengelola ujian berkala | Jadwal dan pencatatan hasil tryout | ❌ Belum |

## **4. Retensi dan komunikasi orang tua**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 11 | Orang tua sering bertanya progres anak | Laporan perkembangan siap dibagikan | ❌ Belum — ringkasan teks yang dapat dibagikan belum direncanakan dan belum berformat laporan orang tua |
| 12 | Tidak punya dokumentasi keluhan orang tua | Catatan keluhan/komunikasi | ⚠️ Parsial — tersedia catatan bebas pada murid, belum ada kategori atau riwayat keluhan |

## **5. Pengelolaan bisnis bimbel**

| # | Pain point | Solusi potensial | Status |
|---|------------|------------------|--------|
| 13 | Lupa menindaklanjuti calon murid | Follow-up tracker | ❌ Belum — status murid hanya **Aktif/Nonaktif**, belum ada penanda calon murid maupun pengingat/riwayat follow-up |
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
| Pengelolaan bisnis bimbel | 0 | 0 | 3 | 3 |
| **Total** | **0** | **5** | **10** | **15** |

> Catatan: Pain point yang sudah tercakup README.md — pendataan dan pencarian murid, status murid, jadwal bentrok, agenda harian, absensi, reschedule, rekap pertemuan, piutang dan cicilan, tunggakan, honor tutor, serta statistik per mata pelajaran — telah dihapus dari daftar ini. Fitur bertanda ❌ dapat ditambahkan pada iterasi berikutnya di luar rencana MVP.
