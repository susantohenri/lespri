package com.lespri.app.help

import android.content.Context
import com.lespri.app.domain.FaqLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.ArrayDeque

class FaqRepository(private val context: Context) {
    private val cacheFile = File(context.filesDir, "faq_cache.md")
    private val metaPrefs = context.getSharedPreferences("faq_meta", Context.MODE_PRIVATE)

    private fun assetFaq(): String = try {
        context.assets.open("faq.md").bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (e: Exception) {
        "# Pusat Bantuan lespri\n\nFAQ belum tersedia."
    }

    /** Konten FAQ: cache terbaru → fetch URL kanonik → aset bawaan. */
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

    fun searchLocal(query: String, markdown: String): List<FaqLogic.FaqHit> =
        FaqLogic.search(query, markdown, 5)
}

interface HelpAiProvider {
    val name: String
    suspend fun ask(systemPrompt: String, faqDocument: String, question: String): String?
}

class KiloAiProvider(private val endpoint: String = KiloAiProvider.DEFAULT_ENDPOINT) : HelpAiProvider {
    override val name = "kilo.ai"

    override suspend fun ask(systemPrompt: String, faqDocument: String, question: String): String? = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("model", "kilo-chat")
                put("stream", false)
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    put(JSONObject().put("role", "user").put("content", FaqLogic.userContextMessage(faqDocument)))
                    put(JSONObject().put("role", "user").put("content", question.take(FaqLogic.CHAT_MAX_QUESTION_CHARS)))
                })
            }.toString()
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

    private fun parseOpenAiContent(text: String): String? = try {
        val obj = JSONObject(text)
        obj.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    }

    companion object {
        const val DEFAULT_ENDPOINT = "https://api.kilo.ai/api/chat/completions"
    }
}

class DuckAiProvider : HelpAiProvider {
    override val name = "duck.ai"

    override suspend fun ask(systemPrompt: String, faqDocument: String, question: String): String? = withContext(Dispatchers.IO) {
        try {
            // 1. Ambil token vqd
            val statusConn = (URL("https://duckduckgo.com/duckchat/v1/status").openConnection() as HttpURLConnection).apply {
                connectTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                readTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                requestMethod = "GET"
                setRequestProperty("x-vqd-accept", "1")
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            val vqd: String
            try {
                if (statusConn.responseCode !in 200..299) return@withContext null
                vqd = statusConn.getHeaderField("x-vqd-4") ?: return@withContext null
            } finally {
                statusConn.disconnect()
            }
            // 2. Kirim pertanyaan
            val body = JSONObject().apply {
                put("model", "gpt-4o-mini")
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "user").put("content", systemPrompt + "\n\n" + FaqLogic.userContextMessage(faqDocument) + "\n\nPertanyaan: " + question.take(FaqLogic.CHAT_MAX_QUESTION_CHARS)))
                })
            }.toString()
            val chatConn = (URL("https://duckduckgo.com/duckchat/v1/chat").openConnection() as HttpURLConnection).apply {
                connectTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                readTimeout = FaqLogic.CHAT_TIMEOUT_SECONDS * 1000
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("x-vqd-4", vqd)
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            try {
                chatConn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                if (chatConn.responseCode !in 200..299) return@withContext null
                val sb = StringBuilder()
                BufferedReader(InputStreamReader(chatConn.inputStream, Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        if (line.startsWith("data:")) {
                            val payload = line.removePrefix("data:").trim()
                            if (payload != "[DONE]") {
                                try {
                                    val obj = JSONObject(payload)
                                    if (obj.has("message")) sb.append(obj.optString("message"))
                                } catch (e: Exception) { /* abaikan baris rusak */ }
                            }
                        }
                        line = reader.readLine()
                    }
                }
                sb.toString().takeIf { it.isNotBlank() }
            } finally {
                chatConn.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }
}

class HelpService(private val faqRepository: FaqRepository) {
    private val providers: List<HelpAiProvider> = listOf(KiloAiProvider(), DuckAiProvider())
    private val requestTimes = ArrayDeque<Long>()
    private var active: Boolean = false

    fun canSend(): Boolean = !active

    fun isRateLimited(): Boolean {
        val now = System.currentTimeMillis()
        while (requestTimes.isNotEmpty() && now - requestTimes.first() > 10 * 60_000L) requestTimes.removeFirst()
        return requestTimes.size >= FaqLogic.CHAT_RATE_LIMIT_COUNT
    }

    /**
     * Mengirim pertanyaan ke penyedia bantuan (kilo.ai lalu duck.ai).
     * Mengembalikan jawaban tervalidasi, atau null bila semua penyedia gagal.
     */
    suspend fun ask(question: String): String? {
        val q = question.trim().take(FaqLogic.CHAT_MAX_QUESTION_CHARS)
        if (q.isEmpty()) return null
        if (isRateLimited()) return null
        active = true
        try {
            requestTimes.addLast(System.currentTimeMillis())
            val faq = faqRepository.loadFaq()
            val system = FaqLogic.systemPrompt()
            for (provider in providers) {
                val raw = try {
                    provider.ask(system, faq, q)
                } catch (e: Exception) {
                    null
                }
                if (raw != null) {
                    val valid = FaqLogic.validateAnswer(raw)
                    active = false
                    return valid
                }
            }
            return null
        } finally {
            active = false
        }
    }

    suspend fun searchLocal(query: String): List<FaqLogic.FaqHit> = withContext(Dispatchers.IO) {
        faqRepository.searchLocal(query, faqRepository.loadFaq())
    }
}
