package com.lespri.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HelpReadOnlyGuardTest {
    private fun source(vararg segments: String): String {
        val relative = segments.joinToString("/")
        val candidates = listOf(
            File(relative),
            File("app/$relative"),
            File("../$relative")
        )
        val file = candidates.firstOrNull { it.isFile } ?: error("Source not found: $relative")
        return file.readText()
    }

    @Test
    fun daoHanyaQuerySelectDanTanpaAnotasiTulis() {
        val daoRaw = source(
            "app/src/main/java/com/lespri/app/data/HelpReadOnlyDao.kt"
        )
        val dao = daoRaw
            .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), " ")
            .replace(Regex("//.*"), "")
        assertFalse(dao.contains("@Insert"))
        assertFalse(dao.contains("@Update"))
        assertFalse(dao.contains("@Delete"))
        assertFalse(dao.contains("@RawQuery"))
        assertFalse(dao.contains("@Transaction"))
        assertFalse(dao.contains("LespriDao"))

        val queries = Regex("@Query\\s*\\(\\s*(\"\"\"|\")(.*?)(\"\"\"|\")", RegexOption.DOT_MATCHES_ALL)
            .findAll(dao).map { it.groupValues[2] }.toList()
        assertTrue("HelpReadOnlyDao harus punya @Query", queries.isNotEmpty())
        queries.forEach { query ->
            val sql = query.trim()
            assertTrue("Semua @Query harus dimulai SELECT, terlewati: $sql", sql.startsWith("SELECT", ignoreCase = true))
        }
    }

    @Test
    fun lapisanBantuanTidakMereferensikanDaoTulisAtauDatabase() {
        val files = listOf(
            "app/src/main/java/com/lespri/app/help/HelpModels.kt",
            "app/src/main/java/com/lespri/app/help/HelpDataReader.kt",
            "app/src/main/java/com/lespri/app/help/HelpContextBuilder.kt",
            "app/src/main/java/com/lespri/app/help/HelpQueryPlanner.kt",
            "app/src/main/java/com/lespri/app/help/HelpService.kt"
        )
        files.forEach { path ->
            val source = source(path)
            assertFalse("$path mereferensikan LespriDao", source.contains("LespriDao"))
            assertFalse("$path mereferensikan LespriRepository", source.contains("LespriRepository"))
            assertFalse("$path mereferensikan AppDatabase", source.contains("AppDatabase"))
        }
    }
}