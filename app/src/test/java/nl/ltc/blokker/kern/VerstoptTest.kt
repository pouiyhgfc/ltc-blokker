package nl.ltc.blokker.kern

import java.io.File
import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerstoptTest {
    private val lijst = HashLijst.van(ByteBuffer.wrap(File("src/main/assets/achttien.bin").readBytes()))
    private val opLijst = { d: String -> lijst.bevat(d) }

    @Test fun `translate goog dubbele streepjes en gewone streepjes`() {
        assertEquals(listOf("a.b-c.com"), Domein.verstopt("https://a-b--c-com.translate.goog/pad"))
        assertEquals(listOf("www.literotica.com"), Domein.verstopt("https://www-literotica-com.translate.goog/"))
        assertEquals(listOf("nos.nl"), Domein.verstopt("https://nos-nl.translate.goog/nieuws"))
    }

    @Test fun `literotica gaat dicht en nos blijft open via alle drie omwegen`() {
        val standaard = Instellingen()
        val dicht = listOf(
            "https://www-literotica-com.translate.goog/",
            "https://literotica-com.translate.goog/?_x_tr_sl=en&_x_tr_tl=nl",
            "https://web.archive.org/web/2024/https://literotica.com",
            "https://web.archive.org/web/2024/https%3A%2F%2Fliterotica.com",
            "https://translate.google.com/translate?sl=en&tl=nl&u=https://literotica.com",
            "https://translate.google.com/translate?sl=en&tl=nl&u=https%3A%2F%2Fliterotica.com",
        )
        for (adres in dicht) {
            assertNotNull(adres, Domein.verstoptDicht(adres, standaard, opLijst))
        }

        val open = listOf(
            "https://nos-nl.translate.goog/",
            "https://web.archive.org/web/2024/https://nos.nl",
            "https://translate.google.com/translate?sl=nl&tl=en&u=https://nos.nl",
            "https://translate.google.com/translate?sl=nl&tl=en&u=https%3A%2F%2Fnos.nl",
        )
        for (adres in open) {
            assertNull(adres, Domein.verstoptDicht(adres, standaard, opLijst))
        }
    }

    @Test fun `uitzondering voor buitenste site opent binnenste niet`() {
        val i = Instellingen(uitzonderingen = setOf("web.archive.org", "translate.google.com"))
        assertNotNull(Domein.verstoptDicht("https://web.archive.org/web/2024/https://literotica.com", i, opLijst))
        assertNotNull(Domein.verstoptDicht("https://translate.google.com/translate?u=https%3A%2F%2Fliterotica.com", i, opLijst))
        // Eigen geblokkeerde site binnenin gaat ook dicht
        val eigen = i.copy(sites = setOf("example.com"))
        assertNotNull(Domein.verstoptDicht("https://example-com.translate.goog/", eigen, opLijst))
        assertTrue(Domein.verstopt("https://translate.google.com/translate?u=literotica.com").contains("literotica.com"))
    }

    /** Chrome, Edge en Brave laten https:// vooraan weg. Dan staat de eerste :// pas in het pad. */
    @Test fun `adressen zoals Chrome ze toont`() {
        val standaard = Instellingen()
        for (adres in listOf(
            "web.archive.org/web/2024/https://literotica.com",
            "web.archive.org/web/20240101000000/https://www.literotica.com/",
            "translate.google.com/translate?sl=en&tl=nl&u=https://literotica.com",
            "translate.google.com/translate?sl=en&tl=nl&u=https%3A%2F%2Fliterotica.com",
            "www-literotica-com.translate.goog/",
            "web.archive.org/web/2024/literotica.com",
            "web.archive.org/web/2024id_/http:/literotica.com/",
        )) assertNotNull(adres, Domein.verstoptDicht(adres, standaard, opLijst))
        for (adres in listOf("web.archive.org/web/2024/https://nos.nl", "web.archive.org/web/2024/nos.nl", "nos.nl/?ref=https://nu.nl", "nos-nl.translate.goog/")) {
            assertNull(adres, Domein.verstoptDicht(adres, standaard, opLijst))
        }
        assertEquals("web.archive.org", Domein.uit("web.archive.org/web/2024/https://literotica.com"))
        assertEquals("literotica.com", Domein.uit("literotica.com/?ref=https://nos.nl"))
        assertEquals("literotica.com", Domein.uit("literotica.com?ref=https://nos.nl"))
        assertEquals("literotica.com", Domein.uit("literotica.com#https://nos.nl"))
        assertEquals("nos.nl", Domein.uit("HTTPS://nos.nl/a"))
        assertNull(Domein.uit("chrome://settings"))
        assertNull(Domein.uit("ftp://nos.nl"))
    }
}
