package com.lespri.app.help

import android.content.Context
import com.lespri.app.domain.FaqLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.ArrayDeque

interface FaqSource {
    fun loadFaq(): String
    fun searchLocal(query: String, markdown: String): List<FaqLogic.FaqHit>
}

class FaqRepository(private val context: Context) : FaqSource {
    private val cacheFile = File(context.filesDir, "faq_cache.md")
    private val metaPrefs = context.getSharedPreferences("faq_meta", Context.MODE_PRIVATE)

    private fun assetFaq(): String = try {
        context.assets.open("faq.md").bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (e: Exception) {
        "# Pusat Bantuan lespri\n\nFAQ belum tersedia."
    }

    /** Konten FAQ: cache terbaru → fetch URL kanonik → aset bawaan. */
    override fun loadFaq(): String = loadFaq(forceRefresh = false)

    fun loadFaq(forceRefresh: Boolean = false): String {
        val fetchedAt = metaPrefs.getLong("fetched_at", 0L)
        val fresh = System.currentTimeMillis() - fetchedAt < FaqLogic.FAQ_CACHE_TTL_HOURS * 3600_000L
        if (!forceRefresh && cacheFile.exists() && fresh) {
            return cacheFile.readText(Charsets.UTF_8)
        }
        val fetched = fetchRemote()
        if (fetched != null) return fetched
        if (cacheFile.exists()) return cacheFile.readText(Charsets.UTF_8)
        return assetFaq()
    }

    private fun fetchRemote(): String? {
        return try {
            val conn = (URL(FaqLogic.FAQ_RAW_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "text/plain, text/markdown")
            }
            try {
                if (conn.responseCode !in 200..299) return null
                val out = java.io.ByteArrayOutputStream()
                conn.inputStream.use { input ->
                    val buf = ByteArray(8192)
                    var n = input.read(buf)
                    var total = 0
                    while (n > 0) {
                        total += n
                        if (total > FaqLogic.FAQ_MAX_BYTES) return null
                        out.write(buf, 0, n)
                        n = input.read(buf)
                    }
                }
                val text = out.toString(Charsets.UTF_8.name())
                if (text.isBlank()) return null
                cacheFile.writeText(text, Charsets.UTF_8)
                metaPrefs.edit().putLong("fetched_at", System.currentTimeMillis()).apply()
                text
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun searchLocal(query: String, markdown: String): List<FaqLogic.FaqHit> =
        FaqLogic.search(query, markdown, 5)
}

interface HelpAiProvider {
    val name: String
    suspend fun ask(
        systemPrompt: String,
        faqDocument: String,
        question: String,
        dataContext: String? = null
    ): String?
}

class KiloAiProvider(private val endpoint: String = KiloAiProvider.DEFAULT_ENDPOINT) : HelpAiProvider {
    override val name = "kilo.ai"

    override suspend fun ask(
        systemPrompt: String,
        faqDocument: String,
        question: String,
        dataContext: String?
    ): String? = withContext(Dispatchers.IO) {
        try {
            val body = buildRequestBody(systemPrompt, faqDocument, question, dataContext)
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                readTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                connHelper(this)
            }
            try {
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                if (conn.responseCode !in 200..299) return@withContext null
                val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parseOpenAiContent(text)
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun connHelper(c: HttpURLConnection) { /* header tambahan bisa ditambah di sini */ }

    internal fun buildRequestBody(
        systemPrompt: String,
        faqDocument: String,
        question: String,
        dataContext: String?
    ): String = JSONObject().apply {
        put("model", "kilo-auto/free")
        put("stream", false)
        put("messages", JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemPrompt))
            put(JSONObject().put("role", "user").put("content", FaqLogic.userContextMessage(faqDocument)))
            if (dataContext != null) {
                put(JSONObject().put("role", "user").put("content", dataContext))
            }
            put(JSONObject().put("role", "user").put("content", question.take(FaqLogic.CHAT_MAX_QUESTION_CHARS)))
        })
    }.toString()

    private fun parseOpenAiContent(text: String): String? = try {
        val obj = JSONObject(text)
        obj.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    }

    companion object {
        const val DEFAULT_ENDPOINT = "https://ai-gateway.kilo.ai/api/v1/chat/completions"
    }
}

class HelpService(
    private val faqSource: FaqSource,
    private val contextBuilder: HelpContextBuilder? = null,
    private val providers: List<HelpAiProvider> = listOf(KiloAiProvider())
) {
    private val requestTimes = ArrayDeque<Long>()
    private var active: Boolean = false

    fun canSend(): Boolean = !active

    fun isRateLimited(): Boolean {
        val now = System.currentTimeMillis()
        while (requestTimes.isNotEmpty() && now - requestTimes.first() > 10 * 60_000L) requestTimes.removeFirst()
        return requestTimes.size >= FaqLogic.CHAT_RATE_LIMIT_COUNT
    }

    /**
     * Mengirim pertanyaan ke penyedia AI.
     * Jika konteks data tersedia dan berhasil dipakai, [HelpAnswer.usedDataContext] true.
     * Bila penyedia gagal dengan konteks, satu kali ulang tanpa konteks (FAQ-only).
     * Mengembalikan teks null bila semua percobaan gagal.
     */
    suspend fun ask(question: String): HelpAnswer {
        val q = question.trim().take(FaqLogic.CHAT_MAX_QUESTION_CHARS)
        if (q.isEmpty()) return HelpAnswer(null, false)
        if (isRateLimited()) return HelpAnswer(null, false)
        active = true
        try {
            requestTimes.addLast(System.currentTimeMillis())
            val faq = faqSource.loadFaq()
            val system = FaqLogic.systemPrompt()
            val dataContext = try {
                contextBuilder?.build(q)
            } catch (e: Exception) {
                null
            }
            val withContext = askWithProviders(system, faq, q, dataContext)
            if (withContext != null) return withContext
            if (dataContext != null) {
                val faqOnly = askWithProviders(system, faq, q, null)
                if (faqOnly != null) return faqOnly.copy(usedDataContext = false)
            }
            return HelpAnswer(null, false)
        } finally {
            active = false
        }
    }

    private suspend fun askWithProviders(
        system: String,
        faq: String,
        question: String,
        dataContext: String?
    ): HelpAnswer? {
        for (provider in providers) {
            val raw = try {
                provider.ask(system, faq, question, dataContext)
            } catch (e: Exception) {
                null
            }
            if (raw != null) {
                val valid = FaqLogic.validateAnswer(raw)
                return HelpAnswer(valid, dataContext != null)
            }
        }
        return null
    }

    suspend fun searchLocal(query: String): List<FaqLogic.FaqHit> = withContext(Dispatchers.IO) {
        faqSource.searchLocal(query, faqSource.loadFaq())
    }
}
