package com.example.ternakku

import com.example.ternakku.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * Pengujian unit untuk utilitas format tampilan.
 * Dijalankan di komputer (bukan di emulator) lewat `./gradlew testDebugUnitTest`.
 */
class FormattersTest {

    @Test
    fun formatRupiah_memakaiAwalanRpDanPemisahRibuan() {
        val hasil = Formatters.formatRupiah(18_500_000L)

        assertTrue("Harus diawali \"Rp \"", hasil.startsWith("Rp "))
        // Angka tetap benar walau pemisah ribuan berbeda antar locale
        assertEquals("18500000", hasil.removePrefix("Rp ").replace(".", "").replace(",", ""))
    }

    @Test
    fun formatRupiah_nolTetapTerbaca() {
        assertEquals("Rp 0", Formatters.formatRupiah(0L))
    }

    @Test
    fun toIsoDate_dan_parseIsoDate_bolakBalikKonsisten() {
        val kalender = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2024)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 15)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val iso = Formatters.toIsoDate(kalender.timeInMillis)

        assertEquals("2024-12-15", iso)
        // Nilai balik parse harus menghasilkan tanggal yang sama
        val milisBalik = Formatters.toMillis(iso)
        assertTrue("toMillis harus mengembalikan nilai", milisBalik != null)
        assertEquals(iso, Formatters.toIsoDate(milisBalik!!))
    }

    @Test
    fun formatDisplayDate_mengubahIsoMenjadiTanggalIndonesia() {
        assertEquals("15 Des 2024", Formatters.formatDisplayDate("2024-12-15"))
    }

    @Test
    fun formatDisplayDate_kosongAtauSalahMengembalikanStrip() {
        assertEquals("-", Formatters.formatDisplayDate(null))
        assertEquals("-", Formatters.formatDisplayDate(""))
        assertEquals("-", Formatters.formatDisplayDate("bukan-tanggal"))
    }

    @Test
    fun umur_untukTanggalHariIniKurangDariSatuBulan() {
        val hariIni = Formatters.toIsoDate(System.currentTimeMillis())

        assertEquals("< 1 bln", Formatters.umur(hariIni))
    }

    @Test
    fun umur_untukTanggalKosongMengembalikanNull() {
        assertNull(Formatters.umur(null))
        assertNull(Formatters.umur(""))
    }

    @Test
    fun umur_untukTigaBulanLalu() {
        val tigaBulanLalu = Calendar.getInstance().apply { add(Calendar.MONTH, -3) }

        assertEquals("3 bln", Formatters.umur(Formatters.toIsoDate(tigaBulanLalu.timeInMillis)))
    }

    @Test
    fun emojiFor_mengenaliJenisHewanUmum() {
        assertEquals("🐄", Formatters.emojiFor("Sapi"))
        assertEquals("🐐", Formatters.emojiFor("kambing"))
        assertEquals("🐑", Formatters.emojiFor("Domba"))
        assertEquals("🐔", Formatters.emojiFor("Ayam"))
        assertEquals("🐃", Formatters.emojiFor("Kerbau"))
    }

    @Test
    fun emojiFor_jenisTakDikenalMemakaiEmojiNetral() {
        assertEquals("🐾", Formatters.emojiFor("Alpaka"))
    }
}
