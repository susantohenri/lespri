package com.lespri.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lespri.app.data.AppDatabase
import com.lespri.app.data.DetailPembayaranHonor
import com.lespri.app.data.DetailTagihan
import com.lespri.app.data.HelpReadOnlyDao
import com.lespri.app.data.Jadwal
import com.lespri.app.data.MataPelajaran
import com.lespri.app.data.Murid
import com.lespri.app.data.PembayaranHonor
import com.lespri.app.data.PembayaranTagihan
import com.lespri.app.data.Presensi
import com.lespri.app.data.Tagihan
import com.lespri.app.data.Tutor
import com.lespri.app.data.Jenjang
import com.lespri.app.help.FaqSource
import com.lespri.app.help.HelpAiProvider
import com.lespri.app.help.HelpContextBuilder
import com.lespri.app.help.HelpDataReader
import com.lespri.app.help.HelpQueryPlanner
import com.lespri.app.help.HelpService
import com.lespri.app.domain.FaqLogic
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.nio.charset.StandardCharsets.UTF_8
import java.security.MessageDigest
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class HelpReadOnlyIntegrationTest {
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var dao: HelpReadOnlyDao

    private data class Snapshot(val counts: Map<String, Int>, val hashes: Map<String, String>)

    private class RecordingProvider : HelpAiProvider {
        val contexts = mutableListOf<String?>()
        override val name: String = "fake"

        override suspend fun ask(
            systemPrompt: String,
            faqDocument: String,
            question: String,
            dataContext: String?
        ): String? {
            contexts.add(dataContext)
            return "Jawaban uji."
        }
    }

    private class FakeFaqSource : FaqSource {
        override fun loadFaq(): String = "DOKUMEN FAQ UJI"
        override fun searchLocal(query: String, markdown: String): List<FaqLogic.FaqHit> = emptyList()
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.helpReadOnlyDao()
        runBlocking {
            val d = db.dao()
            d.insertJenjang(listOf(Jenjang(1, "Kelas 9")))
            d.insertMapel(MataPelajaran("MP1", "Matematika"))
            d.insertMurid(
                Murid(
                    id = "M1",
                    nama = "Andi",
                    jenjangId = 1,
                    kelas = "9",
                    alamat = "Jalan Contoh 1",
                    telepon = "081234567890",
                    catatan = "catatan sensitif",
                    status = "Aktif",
                    createdAt = "2026-01-01T00:00:00",
                    namaWali = "Wali Contoh"
                )
            )
            d.insertMurid(
                Murid(
                    id = "M2",
                    nama = "Budi",
                    jenjangId = 1,
                    kelas = "9",
                    alamat = "Jalan Dua",
                    telepon = "081200000000",
                    catatan = "",
                    status = "Aktif",
                    createdAt = "2026-01-01T00:00:00"
                )
            )
            d.insertTutor(
                Tutor(
                    id = "T1",
                    nama = "Pak Budi",
                    telepon = "081211111111",
                    catatan = "catatan tutor",
                    domisili = "Domisili Contoh",
                    rekening = "1234567890",
                    status = "Aktif",
                    createdAt = "2026-01-01T00:00:00"
                )
            )
            d.insertTutor(
                Tutor(
                    id = "T2",
                    nama = "Ana",
                    status = "Aktif",
                    createdAt = "2026-01-01T00:00:00"
                )
            )
            d.insertJadwal(
                Jadwal(
                    id = "J1", tutorId = "T1", muridId = "M1", mapelId = "MP1",
                    hari = 1, jamMulai = "08:00", jamSelesai = "09:00",
                    tarifMurid = 100_000, honorTutor = 30_000,
                    status = "Aktif", createdAt = "2026-01-01T00:00:00"
                )
            )
            d.insertJadwal(
                Jadwal(
                    id = "J2", tutorId = "T1", muridId = "M2", mapelId = "MP1",
                    hari = 2, jamMulai = "10:00", jamSelesai = "11:00",
                    tarifMurid = 40_000, honorTutor = 20_000,
                    status = "Aktif", createdAt = "2026-01-01T00:00:00"
                )
            )
            d.insertPresensi(
                Presensi(
                    id = "P1", jadwalId = "J1", tanggal = "2026-12-02",
                    muridId = "M1", mapelId = "MP1", tutorId = "T1",
                    tarifMurid = 100_000, honorTutor = 30_000,
                    createdAt = "2026-12-02T00:00:00"
                )
            )
            d.insertPresensi(
                Presensi(
                    id = "P2", jadwalId = "J2", tanggal = "2026-12-03",
                    muridId = "M2", mapelId = "MP1", tutorId = "T1",
                    tarifMurid = 40_000, honorTutor = 20_000,
                    createdAt = "2026-12-03T00:00:00"
                )
            )
            d.insertTagihan(
                Tagihan(
                    id = "INV-1", nomor = "INV-001", muridId = "M1",
                    periodeMulai = "2026-12-01", periodeAkhir = "2026-12-31",
                    subtotal = 100_000, total = 100_000,
                    createdAt = "2026-12-01T00:00:00"
                )
            )
            d.insertTagihan(
                Tagihan(
                    id = "INV-2", nomor = "INV-002", muridId = "M2",
                    periodeMulai = "2026-12-01", periodeAkhir = "2026-12-31",
                    subtotal = 40_000, total = 40_000,
                    createdAt = "2026-12-01T00:00:00"
                )
            )
            d.insertDetailTagihan(DetailTagihan("D1", "INV-1", "P1", 1, 100_000))
            d.insertPembayaranTagihan(PembayaranTagihan("PAY-1", "INV-1", "2026-12-05", 50_000))
            d.insertPembayaranHonor(PembayaranHonor("PH1", "T1", "2026-12-05", 30_000))
            d.insertDetailPembayaranHonor(DetailPembayaranHonor("DH1", "PH1", "P1", 30_000))
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun chatTidakMengubahDatabaseDanTidakMengirimDataSensitif() {
        val before = snapshot()
        val provider = RecordingProvider()
        val builder = HelpContextBuilder(
            HelpDataReader(dao),
            HelpQueryPlanner(),
            { LocalDateTime.of(2026, 12, 25, 10, 15) }
        )
        val service = HelpService(FakeFaqSource(), builder, listOf(provider))

        val questions = listOf(
            "ringkasan kondisi usaha",
            "total tagihan belum lunas bulan ini berapa?",
            "kenapa honor Pak Budi belum dibayar?",
            "murid yang belum punya jadwal siapa?",
            "hapus tagihan Ani",
            "cara backup data"
        )
        questions.forEach { runBlocking { service.ask(it) } }

        assertEquals(6, provider.contexts.size)
        assertNotNull(provider.contexts[0])
        assertNotNull(provider.contexts[1])
        assertNotNull(provider.contexts[2])
        assertNotNull(provider.contexts[3])
        assertNull(provider.contexts[4])
        assertNull(provider.contexts[5])

        provider.contexts.filterNotNull().forEach { context ->
            assertTrue(context.toByteArray(UTF_8).size <= 4_096)
            assertFalse(context.contains("081234567890"))
            assertFalse(context.contains("Jalan Contoh 1"))
            assertFalse(context.contains("catatan sensitif"))
            assertFalse(context.contains("Wali Contoh"))
            assertFalse(context.contains("1234567890"))
            assertFalse(context.contains("Domisili Contoh"))
        }
        assertTrue(provider.contexts[0]!!.contains("KONDISI DATA APLIKASI"))
        assertTrue(provider.contexts[2]!!.contains("Pak Budi"))

        val after = snapshot()
        assertEquals(before.counts, after.counts)
        assertEquals(before.hashes, after.hashes)
    }

    private fun snapshot(): Snapshot {
        val dbRef = db.openHelper.readableDatabase
        val tables = listOf(
            "jenjang", "kelas", "murid", "tutor", "kompetensi_tutor",
            "ketersediaan_tutor", "mata_pelajaran", "jadwal", "presensi",
            "tagihan", "detail_tagihan", "pembayaran_tagihan", "pembayaran_honor",
            "detail_pembayaran_honor", "pembayaran_honor_koreksi", "pengaturan"
        )
        val counts = linkedMapOf<String, Int>()
        val hashes = linkedMapOf<String, String>()
        for (table in tables) {
            val countCursor = dbRef.query("SELECT COUNT(*) FROM $table")
            val count = try {
                countCursor.moveToFirst(); countCursor.getInt(0)
            } finally {
                countCursor.close()
            }
            counts[table] = count
            val digest = MessageDigest.getInstance("SHA-256")
            val rows = dbRef.query("SELECT * FROM $table ORDER BY 1")
            try {
                while (rows.moveToNext()) {
                    for (i in 0 until rows.columnCount) {
                        digest.update((rows.getString(i) ?: "").toByteArray(UTF_8))
                        digest.update(0)
                    }
                }
            } finally {
                rows.close()
            }
            hashes[table] = digest.digest().joinToString("") { "%02x".format(it) }
        }
        return Snapshot(counts, hashes)
    }
}