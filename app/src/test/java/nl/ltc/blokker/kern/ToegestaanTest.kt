package nl.ltc.blokker.kern

import java.io.File
import java.net.URLEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToegestaanTest {
    private fun regels(naam: String) = File("src/test/resources/$naam").readLines().filter { it.isNotBlank() }

    /** De zoekregel zelf, en zoals hij bij Google in de balk staat. */
    private fun vormen(r: String) = if ('/' in r) listOf(r) else listOf(r, "google.com/search?q=" + URLEncoder.encode(r, "UTF-8"))

    @Test fun `islam, onderzoek en hulp blijven open`() {
        val fout = regels("context-open.txt").flatMap(::vormen).filter(Toegestaan::adresIs18)
        assertTrue("onterecht dicht: $fout", fout.isEmpty())
    }

    @Test fun `echte pagina's over het onderwerp blijven open`() {
        val fout = regels("context-adressen.txt").filterNot { Toegestaan.site(Domein.uit(it)!!) }.filter(Toegestaan::adresIs18)
        assertTrue("onterecht dicht: $fout", fout.isEmpty())
    }

    @Test fun `een vroom woord erbij opent geen porno`() {
        val fout = regels("context-dicht.txt").flatMap(::vormen).filterNot(Toegestaan::adresIs18)
        assertTrue("onterecht open: $fout", fout.isEmpty())
    }

    @Test fun `alle andere zoekopdrachten houden hun uitkomst`() {
        for (naam in listOf("zoek-dicht.txt", "zoek-dicht-extra.txt")) {
            val anders = regels(naam).filter { (Woorden.is18(it) || Zoek.is18(it)) && !Toegestaan.adresIs18(it) }
            assertEquals(naam, emptyList<String>(), anders)
        }
    }

    @Test fun `vertrouwde sites, maar niet hun naamgenoten`() {
        for (d in listOf("sunnah.com", "www.sunnah.com", "pmc.ncbi.nlm.nih.gov", "scholar.google.com", "truthaboutporn.org")) assertTrue(d, Toegestaan.site(d))
        for (d in listOf("google.com", "notsunnah.com", "sunnah.com.pornsite.net", "stanford.edu", "nih.gov")) assertFalse(d, Toegestaan.site(d))
    }

    @Test fun `eigen blokkade en verstopt adres gaan voor een vertrouwde site`() {
        val is18 = { d: String -> d == "literotica.com" }
        assertEquals(true, Regels.zelfGekozen("sunnah.com", Instellingen(sites = setOf("sunnah.com")), is18))
        assertNotNull(Domein.verstoptDicht("sunnah.com/?ref=https://literotica.com", Instellingen(), is18))
    }
}
