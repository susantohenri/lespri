# Checklist Uji Manual Perangkat — lespri (EP-62)

Jalankan di perangkat Android 10 (2 GB RAM), perangkat mid-range, dan high-end.

## 1. WorkManager & Notifikasi
- [ ] Izin notifikasi Android 13+ diminta saat aplikasi dibuka; tanpa izin, pengingat tidak muncul dan tidak crash.
- [ ] Jadwal Aktif dengan tutor bernomor valid membuat 2 pekerja unik: `rem30:{jadwal_id}:{yyyy-MM-dd}` dan `remEnd:{jadwal_id}:{yyyy-MM-dd}` bertag `jadwal:{jadwal_id}` (cek dengan `adb shell dumpsys jobscheduler` / WorkManager inspector).
- [ ] Buka ulang aplikasi beberapa kali tidak menggandakan pengingat.
- [ ] Reboot perangkat → pengingat direkonsiliasi oleh BootReceiver, tetap tidak ganda.
- [ ] Mode Doze/hemat daya: pengingat dapat tertunda, tetapi tetap muncul setelah perangkat aktif.
- [ ] Setelah `remEnd` dijalankan, kemunculan minggu berikutnya dijadwalkan.
- [ ] Ubah jadwal, ganti tutor, nonaktifkan tutor (deassign), nonaktifkan jadwal, atau hapus jadwal → seluruh pekerja bertag `jadwal:{id}` dibatalkan lalu dijadwalkan ulang bila masih valid.
- [ ] Jadwal dibuat kurang dari 30 menit sebelum jam mulai → `rem30` dilewati, `remEnd` tetap terjadwal.
- [ ] Aksi notifikasi **Chat tutor** membuka `wa.me` dengan pesan ter-URL-encode; **Salin pesan** menyalin teks ke clipboard.
- [ ] Tombol **Kirim pengingat WA** di Dashboard aktif hanya untuk jadwal Aktif bertutor dengan nomor valid.

## 2. WhatsApp
- [ ] `wa.me` berfungsi saat WhatsApp terpasang; saat tidak terpasang aplikasi menampilkan pesan tanpa crash.
- [ ] Pesan tagihan, konfirmasi pembayaran, dan konfirmasi honor memakai template terbaru dari menu **Pesan WhatsApp**.
- [ ] Nomor tidak valid (mis. `12345`) → tombol WA disabled dengan alasan.

## 3. SAF & Penyimpanan
- [ ] Export CSV memakai pemilih lokasi dokumen (SAF); file ZIP tersimpan dan dapat dibuka.
- [ ] Import memilih file ZIP, menampilkan pratinjau, lalu Gabung/Restore berjalan.
- [ ] Ruang penyimpanan hampir penuh: export/import/reset menampilkan error jelas, database tidak berubah, tidak ada file parsial.
- [ ] Reset Data: backup → simpan file → konfirmasi ketik `RESET` → selesai; database kosong langsung reset tanpa konfirmasi.

## 4. Migrasi
- [ ] Instal versi dengan skema lama berisi data, lalu upgrade; data dan relasi utuh.
- [ ] Simulasikan migrasi gagal: backup otomatis (`lespri.db-pre-migration.bak`) direstore, data lama utuh, versi skema tidak berubah.

## 5. Tanggal, Zona Waktu, Perangkat Low-End
- [ ] Ubah zona waktu perangkat → tanggal sesi dan pengingat mengikuti waktu lokal.
- [ ] Batas tanggal: jadwal hari ini sebelum jam selesai → tombol presensi disabled ("Belum selesai"); setelah jam selesai → aktif.
- [ ] Cold start tanpa ANR; scroll 1.000 murid/jadwal lancar; 10.000 record tanpa OOM; 500 honor dan 100 sesi dalam satu tagihan responsif.

## 6. Aksesibilitas
- [ ] Font scale 200%: tidak ada teks terpotong fatal pada alur utama.
- [ ] TalkBack: label dan fokus terbaca pada kontrol utama (navigasi bawah, aksi cepat, tombol simpan/hapus).
- [ ] Target sentuh tombol utama memadai.

## 7. Lain-lain
- [ ] Tidak ada aksi hapus untuk pembayaran tagihan/honor; koreksi tercatat sebagai record baru.
- [ ] Presensi terkunci setelah dirujuk tagihan/honor.
- [ ] Honor 0 dapat dibayar Rp0; tanggal bayar bebas (lampau/hari ini/akan datang).
- [ ] Bantuan offline menampilkan pencarian FAQ lokal; FAQ dapat dibaca tanpa internet.
