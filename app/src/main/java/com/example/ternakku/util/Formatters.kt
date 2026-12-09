package com.example.ternakku.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Helper format tanggal & harga. Sengaja memakai java.text/java.util (bukan
 * java.time) supaya tetap aman di minSdk 24 tanpa desugaring.
 */
object Formatters {

    private val localeId = Locale.forLanguageTag("in-ID")

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }

    private val displayFormat = SimpleDateFormat("dd MMM yyyy", localeId)

    fun formatRupiah(value: Long): String =
        "Rp " + NumberFormat.getIntegerInstance(localeId).format(value)

    fun parseIsoDate(value: String?): Date? {
        if (value.isNullOrBlank()) return null
        return runCatching { isoFormat.parse(value) }.getOrNull()
    }

    fun toIsoDate(date: Date): String = isoFormat.format(date)

    fun toIsoDate(millis: Long): String = isoFormat.format(Date(millis))

    fun formatDisplayDate(isoDate: String?): String {
        val date = parseIsoDate(isoDate) ?: return "-"
        return displayFormat.format(date)
    }

    fun toMillis(isoDate: String?): Long? = parseIsoDate(isoDate)?.time

    /**
     * Contoh keluaran: "1 th 3 bln", "7 bln", "< 1 bln".
     */
    fun umur(isoDate: String?): String? {
        val birth = parseIsoDate(isoDate) ?: return null
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { time = birth }

        if (then.after(now)) return null

        var months = (now.get(Calendar.YEAR) - then.get(Calendar.YEAR)) * 12 +
            (now.get(Calendar.MONTH) - then.get(Calendar.MONTH))
        if (now.get(Calendar.DAY_OF_MONTH) < then.get(Calendar.DAY_OF_MONTH)) months -= 1

        return when {
            months <= 0 -> "< 1 bln"
            months < 12 -> "$months bln"
            else -> {
                val years = months / 12
                val rest = months % 12
                if (rest == 0) "$years th" else "$years th $rest bln"
            }
        }
    }

    fun emojiFor(jenis: String): String = when (jenis.trim().lowercase(Locale.ROOT)) {
        "sapi" -> "🐄"
        "kambing" -> "🐐"
        "domba", "biri-biri" -> "🐑"
        "ayam" -> "🐔"
        "bebek", "itik" -> "🦆"
        "kerbau" -> "🐃"
        "kuda" -> "🐴"
        "babi" -> "🐖"
        else -> "🐾"
    }
}
