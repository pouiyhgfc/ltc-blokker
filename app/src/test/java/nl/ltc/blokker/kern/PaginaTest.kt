package nl.ltc.blokker.kern

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class PaginaTest {
    /** Gewone pagina's van het echte web, met opzet ook lastige. LTC_PAGINAS wijst naar het bestand (zie hulp/). */
    @Test fun `gewone paginas blijven open`() {
        val pad = System.getenv("LTC_PAGINAS")
        assumeTrue(pad != null)
        val fout = mutableListOf<String>()
        File(pad!!).readText().split("#URL ").filter { it.isNotBlank() }.forEach { p ->
            val regels = p.lines()
            val s = Pagina.score(regels.drop(1))
            if (s >= 2) println("SCORE $s ${regels[0]} ${Pagina.welke(regels.drop(1))}")
            if (s >= Pagina.GENOEG) fout += regels[0]
        }
        assertTrue("$fout", fout.all { Pagina.uitgezonderd(Domein.uit(it.trim())!!) })
        println("FOUT ${fout.size} $fout")
    }

    @Test fun `kleine 18+ sites in andere talen`() {
        // Titels en knoppen zoals ze op zulke sites staan, met een neutrale naam in het adres
        val paginas = mapOf(
            "ja" to listOf("無修正動画", "人妻 巨乳", "素人 中出し"), "zh" to listOf("国产 自拍", "无码专区", "人妻 巨乳 内射"), "ko" to listOf("한국야동", "노모", "일본야동 질싸"),
            "th" to listOf("หนังโป๊", "คลิปหลุด นักศึกษา", "เย็ดสด"), "ar" to listOf("سكس عربي", "طيز كبيرة", "شرموطة", "نيك"), "ru" to listOf("Порно видео", "Минет", "Трахнул", "Сиськи"),
            "tr" to listOf("Türbanlı", "Sikiş izle", "Liseli ifşa", "Amcık"), "id" to listOf("Bokep terbaru", "Ngentot", "Colmek"), "vi" to listOf("Địt nhau", "Lồn đẹp", "vlxx"),
            "es" to listOf("Culonas", "Follando duro", "Mamada"), "pt" to listOf("Novinha", "Buceta", "Gostosas"), "nl" to listOf("Geile milf", "Lekker neuken", "Pijpen", "Sex"),
            "pl" to listOf("Ruchanie", "Cipka", "Cycki"), "hi" to listOf("चुदाई", "चूत", "भाभी सेक्स", "लंड"),
        )
        for ((taal, t) in paginas) assertTrue("$taal ${Pagina.score(t)}", Pagina.is18(t))
    }

    @Test fun `voorlichting, nieuws en islam blijven open`() {
        assertFalse(Pagina.is18(listOf("Seks en porno", "Masturbatie", "Anal sex: is it safe?", "BDSM", "Orgasm", "Naked truth", "Sex education")))
        assertFalse(Pagina.is18(listOf("باب النكاح", "محارم المرأة", "الجماع", "الزنا", "الحيض", "كتاب الطهارة")))
        assertTrue(Pagina.uitgezonderd("nl.wikipedia.org") && Pagina.uitgezonderd("ntu.edu.tw") && Pagina.uitgezonderd("www.rki.gov.uk"))
        assertFalse(Pagina.uitgezonderd("chameleon.tv"))
    }

    @Test fun `domeinnamen met 18+ woorden`() {
        for (d in listOf("pornkeen.net", "bokeptube.tv", "sexylib.com", "vlxxpro.blog", "phimsexhay.com", "iets.xxx", "milfmeetgarden.com", "yadong15.com", "tamilsexstory.net", "hotsex.top", "javhub.net")) assertTrue(d, Woorden.domeinIs18(d))
        for (d in listOf("essex.ac.uk", "sussexexpress.co.uk", "xxxlutz.de", "java.com", "javascript.info", "milford.schoology.com", "emilfrey.ch", "tennisexpress.com", "sexualhealth.nl", "sexeducationforum.org.uk", "faiencerie-pornic.fr", "unisex.nl", "jeuxvideo.com", "lasexta.com", "microtask.in", "middlesexcollege.edu", "seksualiteit.nl", "quran.com", "pussycatdolls.com", "erotokritos.gr")) assertFalse(d, Woorden.domeinIs18(d))
    }
}
