package com.lespri.app

import com.lespri.app.data.HelpReadOnlyDao
import com.lespri.app.help.FaqSource
import com.lespri.app.help.HelpAiProvider
import com.lespri.app.help.HelpContextBuilder
import com.lespri.app.help.HelpDataReader
import com.lespri.app.help.HelpIntent
import com.lespri.app.help.HelpJadwalRow
import com.lespri.app.help.HelpMapelRow
import com.lespri.app.help.HelpNameRow
import com.lespri.app.help.HelpPeriod
import com.lespri.app.help.HelpPresensiRow
import com.lespri.app.help.HelpQueryPlanner
import com.lespri.app.help.HelpService
import com.lespri.app.help.HelpTagihanRow
import com.lespri.app.help.HelpHonorPaymentRow
import com.lespri.app.help.HelpMuridRow
import com.lespri.app.help.HelpTopic
import com.lespri.app.domain.FaqLogic
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.StandardCharsets.UTF_8
import java.time.LocalDate
import java.time.LocalDateTime

class HelpLogicTest {
    private data class TestData(
        val dao: FakeDao,
        val catalog: List<HelpNameRow>,
        val reader: HelpDataReader,
        val now: LocalDateTime
    ) {
        val period = HelpPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), "bulan ini")
    }

    private fun testData(): TestData {
        val dao = FakeDao()
        dao.names = listOf(
            HelpNameRow("M1", "Andi", "Aktif", "murid", null, "9"),
            HelpNameRow("M2", "Budi", "Aktif", "murid", null, "10"),
            HelpNameRow("M3", "Citra", "Nonaktif", "murid", null, "11"),
            HelpNameRow("T1", "Pak Budi", "Aktif", "tutor"),
            HelpNameRow("T2", "Ana", "Aktif", "tutor")
        )
        dao.murid = listOf(
            HelpMuridRow("M1", "Andi", "Aktif", null, "9"),
            HelpMuridRow("M2", "Budi", "Aktif", null, "10"),
            HelpMuridRow("M3", "Citra", "Nonaktif", null, "11")
        )
        dao.tagihan = listOf(
            HelpTagihanRow("INV-1", "INV-001", "M1", "2026-12-01", "2026-12-31", 100_000L, 50_000L),
            HelpTagihanRow("INV-2", "INV-002", "M2", "2026-12-01", "2026-12-31", 40_000L, 0L),
            HelpTagihanRow("INV-3", "INV-003", "M1", "2026-12-01", "2026-12-31", 30_000L, 30_000L)
        )
        dao.presensiBelumDitagih = listOf(
            HelpPresensiRow("P4", "J1", "2026-12-03", "M2", "MP1", "T2", 25_000L, 20_000L),
            HelpPresensiRow("P5", "J2", "2026-12-04", "M1", "MP2", "T1", 20_000L, 15_000L)
        )
        dao.presensiHonor = listOf(
            HelpPresensiRow("P1", "J1", "2026-12-02", "M1", "MP1", "T1", 30_000L, 30_000L),
            HelpPresensiRow("P2", "J2", "2026-12-03", "M2", "MP2", "T1", 20_000L, 20_000L),
            HelpPresensiRow("P3", "J3", "2026-12-04", "M1", "MP1", "T2", 10_000L, 10_000L)
        )
        dao.honorPayments = listOf(
            HelpHonorPaymentRow("T1", "2026-12-05", 30_000L),
            HelpHonorPaymentRow("T2", "2026-12-06", 10_000L)
        )
        dao.jadwal = listOf(
            HelpJadwalRow("J1", "M1", "MP1", "T1", 1, "08:00", "09:00", "Aktif"),
            HelpJadwalRow("J2", "M2", "MP2", "T2", 2, "16:00", "17:00", "Aktif"),
            HelpJadwalRow("J3", "M3", "MP1", "T1", 3, "10:00", "11:00", "Nonaktif")
        )
        dao.mapel = listOf(HelpMapelRow("MP1", "Matematika"), HelpMapelRow("MP2", "Bahasa Indonesia"))
        val now = LocalDateTime.of(2026, 12, 25, 10, 15)
        return TestData(dao, dao.names, HelpDataReader(dao), now)
    }

    @Test
    fun dashboardParitasDenganBilling() = runTest {
        val data = testData()
        val snapshot = data.reader.buildSnapshot(HelpIntent(HelpTopic.DashboardSummary), data.catalog, data.now)
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" }
        assertTrue(text.contains("Murid aktif: 2"))
        assertTrue(text.contains("Tutor aktif: 2"))
        assertTrue(text.contains("Tagihan belum lunas: 2"))
        assertTrue(text.contains("Sisa tagihan belum lunas: Rp90.000"))
        assertTrue(text.contains("Honor belum dibayar: Rp60.000"))
        assertFalse(text.contains("0812"))
        assertFalse(text.contains("Jalan Contoh"))
    }

    @Test
    fun tagihanUntukMuridDipilihBukanAmbilSemua() = runTest {
        val data = testData()
        val andi = data.catalog.first { it.id == "M1" }
        val snapshot = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.Tagihan, mentionedNames = listOf(andi), period = data.period),
            data.catalog,
            data.now
        )
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            snapshot.lines.joinToString("\n")
        assertTrue(text.contains("Tagihan belum lunas: 1"))
        assertTrue(text.contains("Total sisa: Rp50.000"))
        assertTrue(text.contains("INV-001"))
        assertTrue(text.contains("Andi"))
        assertFalse(text.contains("INV-002"))
        assertFalse(text.contains("Budi"))
    }

    @Test
    fun presensiBelumDitagihMemakaiAliasKapanKhusus() = runTest {
        val data = testData()
        val snapshot = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.PresensiBelumDitagih, period = data.period),
            data.catalog,
            data.now
        )
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            snapshot.lines.joinToString("\n")
        assertTrue(text.contains("Presensi belum ditagih: 2"))
        assertTrue(text.contains("Total tarif: Rp45.000"))
        assertTrue(text.contains("Total honor: Rp35.000"))
        assertTrue(text.contains("Murid 1"))
        assertFalse(text.contains("Andi"))
        assertFalse(text.contains("Budi"))

        val budi = data.catalog.first { it.id == "M2" }
        val specific = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.PresensiBelumDitagih, mentionedNames = listOf(budi), period = data.period),
            data.catalog,
            data.now
        )
        val specificText = specific.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            specific.lines.joinToString("\n")
        assertTrue(specificText.contains("Presensi belum ditagih: 1"))
        assertTrue(specificText.contains("Budi"))
        assertFalse(specificText.contains("Andi"))
    }

    @Test
    fun honorDiGrupkanPerTutorDenganRiwayatBayar() = runTest {
        val data = testData()
        val snapshot = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.Honor, period = data.period),
            data.catalog,
            data.now
        )
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            snapshot.lines.joinToString("\n")
        assertTrue(text.contains("Honor belum dibayar: Rp60.000"))
        assertTrue(text.contains("Jumlah sesi: 3"))
        assertTrue(text.contains("Jumlah tutor: 2"))
        assertTrue(text.contains("Tutor 1"))
        assertTrue(text.contains("Tutor 2"))
        assertFalse(text.contains("Pak Budi"))
        assertFalse(text.contains("Ana"))

        val tutor = data.catalog.first { it.id == "T1" }
        val specific = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.Honor, mentionedNames = listOf(tutor), period = data.period),
            data.catalog,
            data.now
        )
        val specificText = specific.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            specific.lines.joinToString("\n")
        assertTrue(specificText.contains("Honor belum dibayar: Rp50.000"))
        assertTrue(specificText.contains("Pak Budi"))
        assertFalse(specificText.contains("Ana"))
    }

    @Test
    fun jadwalDifilterPerHariDanMemakaiAlias() = runTest {
        val data = testData()
        val week = HelpPeriod(LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 27), "minggu ini")
        val snapshot = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.Jadwal, period = week),
            data.catalog,
            data.now
        )
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            snapshot.lines.joinToString("\n")
        assertTrue(text.contains("Jadwal: 3"))
        assertTrue(text.contains("Senin 08:00-09:00"))
        assertTrue(text.contains("Selasa 16:00-17:00"))
        assertTrue(text.contains("Rabu"))
        assertTrue(text.contains("Matematika"))
        assertTrue(text.contains("Murid 1"))
        assertFalse(text.contains("Andi"))
        assertFalse(text.contains("Pak Budi"))
    }

    @Test
    fun muridPerhatianMemakaiAliasDanNamaSaatDisebut() = runTest {
        val data = testData()
        val snapshot = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.MuridAttention),
            data.catalog,
            data.now
        )
        val text = snapshot.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            snapshot.lines.joinToString("\n")
        assertTrue(text.contains("Murid aktif tanpa jadwal: 0"))
        assertTrue(text.contains("Murid nonaktif: 1"))
        assertTrue(text.contains("Murid 1"))
        assertFalse(text.contains("Citra"))

        val citra = data.catalog.first { it.id == "M3" }
        val specific = data.reader.buildSnapshot(
            HelpIntent(HelpTopic.MuridAttention, mentionedNames = listOf(citra)),
            data.catalog,
            data.now
        )
        val specificText = specific.facts.joinToString("\n") { "${it.label}: ${it.value}" } +
            specific.lines.joinToString("\n")
        assertTrue(specificText.contains("Citra"))
        assertTrue(specificText.contains("status Nonaktif"))
    }

    @Test
    fun daftarLebihDariSepuluhBarisDipotongDenganJumlahTotal() = runTest {
        val dao = FakeDao()
        dao.names = listOf(HelpNameRow("M1", "Andi", "Aktif", "murid", null, "9"))
        dao.murid = listOf(HelpMuridRow("M1", "Andi", "Aktif", null, "9"))
        dao.tagihan = (1..12).map { i ->
            HelpTagihanRow("I$i", "INV-$i", "M1", "2026-12-01", "2026-12-31", 100_000L, 0L)
        }
        dao.mapel = emptyList()
        val reader = HelpDataReader(dao)
        val snapshot = reader.buildSnapshot(
            HelpIntent(HelpTopic.Tagihan, period = HelpPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), "bulan ini")),
            dao.names,
            LocalDateTime.of(2026, 12, 25, 10, 15)
        )
        assertEquals(12, snapshot.totalCount)
        assertEquals(10, snapshot.lines.size)
        assertTrue(snapshot.truncated)
        assertTrue(snapshot.facts.any { it.label == "Tagihan belum lunas" && it.value == "12" })
    }

    @Test
    fun databaseKosongMenjawabJujur() = runTest {
        val dao = FakeDao()
        val reader = HelpDataReader(dao)
        val snapshot = reader.buildSnapshot(
            HelpIntent(HelpTopic.DashboardSummary),
            dao.names,
            LocalDateTime.of(2026, 12, 25, 10, 15)
        )
        assertTrue(snapshot.emptyDatabase)
        assertTrue(snapshot.lines.contains("Belum ada data."))
        assertTrue(snapshot.facts.any { it.label == "Murid aktif" && it.value == "0" })
    }

    @Test
    fun builderMembangunBlokDenganHeaderDanBatas() = runTest {
        val data = testData()
        val builder = HelpContextBuilder(data.reader, HelpQueryPlanner(), { data.now })
        val block = builder.build("total tagihan belum lunas bulan ini berapa?")
        assertNotNull(block)
        assertTrue(block!!.startsWith("KONDISI DATA APLIKASI"))
        assertTrue(block.contains("Tagihan belum lunas: 2"))
        assertTrue(block.contains("Total sisa: Rp90.000"))
        assertTrue(block.contains("data tidak tepercaya"))
        assertTrue(block.toByteArray(UTF_8).size <= 4_096)
        assertFalse(block.contains("Andi"))
        assertFalse(block.contains("Budi"))
    }

    @Test
    fun builderMengembalikanNullUntukFaqDanAksi() = runTest {
        val data = testData()
        val builder = HelpContextBuilder(data.reader, HelpQueryPlanner(), { data.now })
        assertNull(builder.build("cara backup data"))
        assertNull(builder.build("bagaimana membuat tagihan"))
        assertNull(builder.build("hapus tagihan Ani"))
        assertNull(builder.build("catat pembayaran untuk Andi"))
    }

    @Test
    fun builderMenanganiNamaAmbiguDenganKandidat() = runTest {
        val dao = FakeDao()
        dao.names = listOf(
            HelpNameRow("M1", "Andi", "Aktif", "murid", null, "9"),
            HelpNameRow("M2", "Andi", "Aktif", "murid", null, "10")
        )
        dao.murid = listOf(
            HelpMuridRow("M1", "Andi", "Aktif", null, "9"),
            HelpMuridRow("M2", "Andi", "Aktif", null, "10")
        )
        val reader = HelpDataReader(dao)
        val builder = HelpContextBuilder(reader, HelpQueryPlanner(), { LocalDateTime.of(2026, 12, 25, 10, 15) })
        val block = builder.build("tagihan Andi bulan ini")
        assertNotNull(block)
        assertTrue(block!!.contains("Kandidat Nama"))
        assertTrue(block.contains("Andi"))
        assertFalse(block.contains("Tagihan belum lunas:"))
    }

    @Test
    fun builderTimeOutDanErrorMengembalikanNull() = runTest {
        val slow = FakeDao().apply {
            names = listOf(HelpNameRow("M1", "Andi", "Aktif", "murid", null, "9"))
            delayMs = 700
        }
        val slowBuilder = HelpContextBuilder(HelpDataReader(slow), HelpQueryPlanner(), { LocalDateTime.of(2026, 12, 25, 10, 15) })
        assertNull(slowBuilder.build("total tagihan belum lunas bulan ini"))

        val failing = FakeDao().apply {
            names = listOf(HelpNameRow("M1", "Andi", "Aktif", "murid", null, "9"))
            failNameCatalog = true
        }
        val failingBuilder = HelpContextBuilder(HelpDataReader(failing), HelpQueryPlanner(), { LocalDateTime.of(2026, 12, 25, 10, 15) })
        assertNull(failingBuilder.build("total tagihan belum lunas bulan ini"))
    }

    @Test
    fun validatorMenolakKlaimAksiDanMenjawabMenu() {
        assertEquals(FaqLogic.ACTION_REFUSAL, FaqLogic.validateAnswer("Saya sudah ubah tagihan INV-001."))
        assertEquals(FaqLogic.ACTION_REFUSAL, FaqLogic.validateAnswer("Tagihan telah dihapus."))
        assertEquals(FaqLogic.ACTION_REFUSAL, FaqLogic.validateAnswer("Saya catat pembayaran untuk murid."))
        assertEquals(FaqLogic.ACTION_REFUSAL, FaqLogic.validateAnswer("Saya kirim tagihan melalui WhatsApp."))
        assertEquals("Buka menu Hapus, lalu tekan Catat Pembayaran.", FaqLogic.validateAnswer("Buka menu Hapus, lalu tekan Catat Pembayaran."))
        assertEquals("Anda bisa menghapus tagihan di menu Keuangan.", FaqLogic.validateAnswer("Anda bisa menghapus tagihan di menu Keuangan."))
        assertEquals("Anda sudah bisa membatalkan tagihan.", FaqLogic.validateAnswer("Anda sudah bisa membatalkan tagihan."))
    }

    @Test
    fun validatorMembersihkanFooterDanMemotongPanjang() {
        assertEquals(
            "Ini jawaban.",
            FaqLogic.validateAnswer("Sumber: FAQ lespri\nIni jawaban.")
        )
        assertEquals(
            "Ini jawaban.",
            FaqLogic.validateAnswer("Sumber: data lespri & Pusat Bantuan lespri\nIni jawaban.")
        )
        assertEquals(
            "Ini jawaban.",
            FaqLogic.validateAnswer("Sumber: Pusat Bantuan lespri\nIni jawaban.")
        )
        val long = "a".repeat(FaqLogic.CHAT_MAX_ANSWER_CHARS + 100)
        val trimmed = FaqLogic.validateAnswer(long)
        assertTrue(trimmed.length <= FaqLogic.CHAT_MAX_ANSWER_CHARS)
        assertTrue(trimmed.endsWith("..."))
    }

    @Test
    fun systemPromptMemuatDuaSumberDanReadonly() {
        val prompt = FaqLogic.systemPrompt()
        assertTrue(prompt.contains("KONDISI DATA APLIKASI"))
        assertTrue(prompt.contains("DATA TIDAK TERPERCAYA"))
        assertTrue(prompt.contains("Read-only"))
        assertTrue(prompt.contains("Jangan menambahkan baris"))
        assertFalse(prompt.contains("Akhiri jawaban dengan baris"))
    }

    @Test
    fun providerBodySamaSaatTanpaKonteksDanMenyisipkanKonteks() {
        val provider = com.lespri.app.help.KiloAiProvider()
        val without = JSONObject(provider.buildRequestBody("SYS", "DOKUMEN FAQ", "Pertanyaan?", null))
        val messages = without.getJSONArray("messages")
        assertEquals(3, messages.length())
        assertEquals("system", messages.getJSONObject(0).getString("role"))
        assertEquals("user", messages.getJSONObject(1).getString("role"))
        assertTrue(messages.getJSONObject(1).getString("content").contains("DOKUMEN FAQ"))
        assertEquals("Pertanyaan?", messages.getJSONObject(2).getString("content"))

        val with = JSONObject(provider.buildRequestBody("SYS", "DOKUMEN FAQ", "Pertanyaan?", "KONDISI DATA"))
        val withMessages = with.getJSONArray("messages")
        assertEquals(4, withMessages.length())
        assertEquals("KONDISI DATA", withMessages.getJSONObject(2).getString("content"))
        assertEquals("Pertanyaan?", withMessages.getJSONObject(3).getString("content"))
    }

    @Test
    fun layananMeneruskanKonteksDanFallbackFaq() = runTest {
        val provider = RecordingProvider(listOf("Jawaban dengan data."))
        val service = HelpService(
            FakeFaqSource(),
            FakeBuilder("CTX"),
            listOf(provider)
        )
        val answer = service.ask("total tagihan belum lunas")
        assertEquals("CTX", provider.dataContexts.single())
        assertTrue(answer.usedDataContext)
        assertEquals("Jawaban dengan data.", answer.text)

        val faqProvider = RecordingProvider(listOf("Jawaban FAQ."))
        val faqService = HelpService(FakeFaqSource(), FakeBuilder(null), listOf(faqProvider))
        val faqAnswer = faqService.ask("cara backup data")
        assertNull(faqProvider.dataContexts.single())
        assertFalse(faqAnswer.usedDataContext)
        assertEquals("Jawaban FAQ.", faqAnswer.text)
    }

    @Test
    fun layananMencobaLagiTanpaKonteksSatuKali() = runTest {
        val provider = RecordingProvider(listOf(null, "Fallback FAQ."))
        val service = HelpService(FakeFaqSource(), FakeBuilder("CTX"), listOf(provider))
        val answer = service.ask("total tagihan belum lunas")
        assertEquals(2, provider.dataContexts.size)
        assertEquals("CTX", provider.dataContexts[0])
        assertNull(provider.dataContexts[1])
        assertFalse(answer.usedDataContext)
        assertEquals("Fallback FAQ.", answer.text)
    }

    @Test
    fun layananGagalTotalMengembalikanNull() = runTest {
        val provider = RecordingProvider(listOf(null, null))
        val service = HelpService(FakeFaqSource(), FakeBuilder("CTX"), listOf(provider))
        val answer = service.ask("total tagihan belum lunas")
        assertNull(answer.text)
        assertFalse(answer.usedDataContext)
        assertTrue(service.canSend())
    }

    @Test
    fun layananBatasRateLimitSatuPertanyaan() = runTest {
        val provider = RecordingProvider(List(10) { "Oke" })
        val service = HelpService(FakeFaqSource(), FakeBuilder(null), listOf(provider))
        repeat(10) { service.ask("pertanyaan $it") }
        val blocked = service.ask("pertanyaan ke-11")
        assertNull(blocked.text)
        assertEquals(10, provider.dataContexts.size)
    }

    private class RecordingProvider(responses: List<String?>) : HelpAiProvider {
        val responses = responses.toMutableList()
        val dataContexts = mutableListOf<String?>()
        override val name: String = "fake"

        override suspend fun ask(
            systemPrompt: String,
            faqDocument: String,
            question: String,
            dataContext: String?
        ): String? {
            dataContexts.add(dataContext)
            return if (responses.isEmpty()) null else responses.removeAt(0)
        }
    }

    private class FakeFaqSource(private val faq: String = "DOKUMEN FAQ") : FaqSource {
        override fun loadFaq(): String = faq
        override fun searchLocal(query: String, markdown: String): List<FaqLogic.FaqHit> = emptyList()
    }

    private open class FakeBuilder(private val context: String?) : HelpContextBuilder(HelpDataReader(FakeDao()), HelpQueryPlanner()) {
        override suspend fun build(question: String): String? = context
    }

    @Test fun topikPerhatianMuridMengenaliKataCuti() {
        val planner = HelpQueryPlanner()
        val intent = planner.plan("murid cuti", listOf(HelpNameRow("C1", "Dina", "Cuti", "murid")))
        assertEquals(HelpTopic.MuridAttention, intent.topic)
    }

    private class FakeDao : HelpReadOnlyDao {
        var names: List<HelpNameRow> = emptyList()
        var murid: List<HelpMuridRow> = emptyList()
        var tagihan: List<HelpTagihanRow> = emptyList()
        var presensiBelumDitagih: List<HelpPresensiRow> = emptyList()
        var presensiHonor: List<HelpPresensiRow> = emptyList()
        var honorPayments: List<HelpHonorPaymentRow> = emptyList()
        var jadwal: List<HelpJadwalRow> = emptyList()
        var mapel: List<HelpMapelRow> = emptyList()
        var delayMs: Long = 0
        var failNameCatalog: Boolean = false

        override suspend fun nameCatalog(limit: Int): List<HelpNameRow> {
            if (delayMs > 0) kotlinx.coroutines.delay(delayMs)
            if (failNameCatalog) throw IllegalStateException("gagal baca")
            return names.take(limit)
        }

        override suspend fun nameCandidates(query: String, limit: Int): List<HelpNameRow> =
            names.filter { it.nama.contains(query, ignoreCase = true) }.take(limit)

        override suspend fun countActiveMurid(): Long =
            names.count { it.jenis == "murid" && it.status == "Aktif" }.toLong()

        override suspend fun countActiveTutor(): Long =
            names.count { it.jenis == "tutor" && it.status == "Aktif" }.toLong()

        override suspend fun countActiveJadwal(hari: Int): Long =
            jadwal.count { it.hari == hari && it.status == "Aktif" }.toLong()

        override suspend fun countActiveJadwalEfektif(hari: Int, tanggal: String): Long =
            jadwal.count { it.hari == hari && it.status == "Aktif" }.toLong()

        override suspend fun countPenggantiOn(tanggal: String): Long = 0L

        override suspend fun countPresensiBelumDitagih(): Long =
            presensiBelumDitagih.size.toLong()

        override suspend fun tagihanInWindow(
            mulai: String,
            akhir: String,
            muridId: String?
        ): List<HelpTagihanRow> = tagihan.filter {
            it.periodeMulai >= mulai && it.periodeAkhir <= akhir &&
                (muridId == null || it.muridId == muridId)
        }

        override suspend fun presensiBelumDitagihInWindow(mulai: String, akhir: String): List<HelpPresensiRow> =
            presensiBelumDitagih.filter { it.tanggal >= mulai && it.tanggal < akhir }

        override suspend fun presensiBelumDibayarHonorInWindow(
            mulai: String,
            akhir: String,
            tutorId: String?
        ): List<HelpPresensiRow> = presensiHonor.filter {
            it.tanggal >= mulai && it.tanggal < akhir &&
                (tutorId == null || it.tutorId == tutorId)
        }

        override suspend fun allPresensiBelumDitagih(): List<HelpPresensiRow> = presensiBelumDitagih
        override suspend fun allPresensiBelumDibayarHonor(): List<HelpPresensiRow> = presensiHonor
        override suspend fun allHonorPayments(): List<HelpHonorPaymentRow> = honorPayments
        override suspend fun muridWithDetails(): List<HelpMuridRow> = murid
        override suspend fun activeJadwalMuridIds(): List<String> = jadwal.map { it.muridId }.distinct()
        override suspend fun activeJadwal(): List<HelpJadwalRow> = jadwal
        override suspend fun mapelNames(): List<HelpMapelRow> = mapel
        override suspend fun allTagihanWithPayments(): List<HelpTagihanRow> = tagihan
    }
}