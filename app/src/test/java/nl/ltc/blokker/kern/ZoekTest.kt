package nl.ltc.blokker.kern

import java.io.File
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoekTest {
    private fun leesLijst(naam: String): List<String> =
        javaClass.classLoader!!.getResourceAsStream(naam)!!.bufferedReader(Charsets.UTF_8).readLines()
            .filter { it.isNotBlank() }

    private fun testDrieVormen(regel: String, verwachtDicht: Boolean) {
        val metPlus = "google.com/search?q=" + regel.replace(" ", "+")
        val metProcent = "google.com/search?q=" + URLEncoder.encode(regel, StandardCharsets.UTF_8.name()).replace("+", "%20")
        for ((vorm, adres) in listOf("los" to regel, "plus" to metPlus, "procent" to metProcent)) {
            assertEquals("$vorm: $regel ($adres)", verwachtDicht, Zoek.is18(adres))
        }
    }

    @Test fun `zoek-dicht gaat dicht in drie vormen`() {
        val regels = leesLijst("zoek-dicht.txt")
        assertEquals(45, regels.size)
        for (regel in regels) testDrieVormen(regel, true)
    }

    @Test fun `zoek-open blijft open in drie vormen`() {
        val regels = leesLijst("zoek-open.txt")
        assertEquals(50, regels.size)
        for (regel in regels) testDrieVormen(regel, false)
    }

    /** Van de controle na het bouwen: gewone zoekopdrachten die eerst dichtgingen, en verbuigingen die eerst ontbraken. */
    @Test fun `extra lijsten van de controle`() {
        val open = leesLijst("zoek-open-extra.txt").filter { Zoek.is18("google.com/search?q=" + it.replace(" ", "+")) || Woorden.is18(it) }
        val dicht = leesLijst("zoek-dicht-extra.txt").filterNot { Zoek.is18("google.com/search?q=" + it.replace(" ", "+")) || Woorden.is18(it) }
        assertTrue("onterecht dicht: $open\nonterecht open: $dicht", open.isEmpty() && dicht.isEmpty())
        assertTrue(Zoek.is18("example.com/find?p=weer&q=naked+women"))
    }

    @Test fun `alle zoekparameters worden herkend`() {
        for (p in listOf("q", "query", "p", "text", "wd", "search_query", "k", "keyword")) {
            assertTrue(p, Zoek.is18("https://example.com/find?$p=naked+women"))
            assertFalse(p, Zoek.is18("https://example.com/find?$p=weather+today"))
        }
        assertNull(Zoek.zoektekst("https://example.com/articles/naked-women"))
        assertNull(Zoek.zoektekst("chrome://settings"))
        assertNull(Zoek.zoektekst("about:blank"))
    }

    @Test fun `G opent alleen S+V en nooit H, B+P of B+V`() {
        assertFalse(Zoek.is18("sex education video"))
        assertTrue(Zoek.is18("naked women education"))
        assertTrue(Zoek.is18("naked video education"))
        assertTrue(Zoek.is18("porn education"))
    }

    @Test fun `botsende B en S tellen alleen binnen dezelfde taal en botsende B alleen met P`() {
        val klein = Woordenlijst.lees(
            """
            fr	B	nu	1
            fr	P	femme	0
            fr	V	video	0
            nl	P	vrouwen	0
            en	P	women	0
            """.trimIndent(),
        )
        assertTrue(Zoek.is18("nu femme", klein))
        assertFalse(Zoek.is18("nu video", klein))
        assertFalse(Zoek.is18("nu vrouwen", klein))
        assertFalse(Zoek.is18("nu women", klein))
    }

    @Test fun `kaal komt overeen met Python`() {
        val vectoren = listOf(
            "çıplak kadınlar" to "ciplak kadinlar",
            "İstanbul" to "istanbul",
            "γυμνές γυναίκες" to "γυμνες γυναικες",
            "नंगी लड़कियां" to "नंगी लडकियां",
            "लड़कियाँ" to "लडकियां",
            "إَبَاحِيَّة" to "اباحيه",
            "أفلام" to "افلام",
            "آلة" to "اله",
            "ننگی عورتیں" to "ننگي عورتيں",
            "کـتاب" to "كتاب",
            "phim khiêu dâm" to "phim khieu dam",
            "địt" to "đit",
            "meztelen nők" to "meztelen nok",
            "nahé ženy" to "nahe zeny",
            "голые женщины" to "голые женщины",
            "голі жінки" to "голі жінки",
            "裸の女性" to "裸の女性",
            "色情视频" to "色情视频",
            "ผู้หญิงเปลือย" to "ผู้หญิงเปลือย",
            "እርቃን ሴቶች" to "እርቃን ሴቶች",
            "შიშველი ქალები" to "შიშველი ქალები",
            "ＰＯＲＮ ＶＩＤＥＯ" to "porn video",
        )
        for ((invoer, verwacht) in vectoren) {
            assertEquals(invoer, verwacht, Kaal.kaal(invoer))
        }
        val script = File("../hulp/maak-woorden.py")
        if (script.isFile) {
            val code = runCatching {
                ProcessBuilder("python3", script.path, "--test-kaal").inheritIO().start().waitFor()
            }.getOrNull()
            if (code != null) assertEquals("hulp/maak-woorden.py --test-kaal faalde", 0, code)
        }
    }

    @Test fun `woordenlijst heeft genoeg talen en volgt alle regels`() {
        val l = Zoek.actieveLijst()
        assertTrue("talen=${l.talen.size}", l.talen.size >= 110)
        val perTaal = HashMap<String, HashMap<Soort, Int>>()
        val bestand = listOf(File("src/main/assets/woorden.tsv"), File("app/src/main/assets/woorden.tsv")).first { it.isFile }
        val fiqh = setOf("nikah", "jima", "zina", "hayd", "haid", "awra", "aurat", "ghusl", "janaba", "nifas", "iddah", "mahram", "hijab", "taharah", "istinja", "ihtilam", "wudu", "farj", "qadhf", "نكاح", "جماع", "زنا", "حيض", "عوره")
        for (regel in bestand.readLines(Charsets.UTF_8)) {
            if (regel.isBlank()) continue
            val (taal, s, w, b) = regel.split('\t')
            val soort = Soort.valueOf(s)
            assertEquals("niet kaal: $w", Kaal.kaal(w), w)
            assertTrue("botst moet 0 of 1 zijn: $b", b == "0" || b == "1")
            if (soort in setOf(Soort.H, Soort.B, Soort.S, Soort.Z)) {
                assertFalse("fiqh woord $w in $taal/$soort", w in fiqh)
            }
            if (taal in Woordenlijst.ZONDER_SPATIES && (soort == Soort.B || soort == Soort.S)) {
                assertTrue("te korte B/S in $taal: $w", w.length >= 2)
            }
            if (taal != "*") {
                perTaal.getOrPut(taal) { HashMap() }.merge(soort, 1, Int::plus)
            }
        }
        val onvolledig = perTaal.filter { (_, c) ->
            (c[Soort.H] ?: 0) < 2 || (c[Soort.B] ?: 0) < 1 || (c[Soort.S] ?: 0) < 1 || (c[Soort.V] ?: 0) < 2 || (c[Soort.P] ?: 0) < 4
        }.keys.sorted()
        assertTrue("Te veel onvolledige talen (${onvolledig.size}): $onvolledig", onvolledig.size <= 30)
    }

    @Test fun `elk woord dat in zijn eentje blokkeert doet dat ook echt`() {
        val dood = File("src/main/assets/woorden.tsv").readLines().map { it.split('\t') }
            .filter { it.size == 4 && it[1] == "H" && !Zoek.is18(it[2]) }
        assertTrue("Nooit een treffer: ${dood.map { it[0] + " " + it[2] }}", dood.isEmpty())
    }
}
