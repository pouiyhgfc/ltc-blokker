package nl.ltc.blokker.kern

import java.io.File
import java.net.InetAddress
import java.nio.ByteBuffer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KernTest {
    private val geen18 = { _: String -> false }
    private val lijst = HashLijst.van(ByteBuffer.wrap(File("src/main/assets/achttien.bin").readBytes()))
    private val doh = HashLijst.van(ByteBuffer.wrap(File("src/main/assets/doh.bin").readBytes()))

    @Test fun `echte lijst blokkeert 18+ en laat gewone sites door`() {
        for (d in listOf("pornhub.com", "nl.pornhub.com", "xvideos.com", "onlyfans.com", "missav.ws", "coomer.su", "motherless.com", "kinky.nl")) assertTrue(d, lijst.bevat(d))
        for (d in listOf(
            "google.com", "www.google.com", "youtube.com", "snapchat.com", "app.snapchat.com", "instagram.com", "whatsapp.net", "reddit.com",
            "uva.nl", "mit.edu", "essex.ac.uk", "sussex.ac.uk", "quran.com", "ing.nl", "agoda.com", "grab.com", "play.google.com", "nsfw.oisd.nl",
        )) assertFalse(d, lijst.bevat(d))
        assertTrue(doh.bevat("dns.google"))
        assertFalse(doh.bevat("www.google.com"))
        assertFalse(doh.bevat("play.google.com"))
        // De app moet zijn eigen bronnen kunnen bereiken
        for (d in listOf("nsfw.oisd.nl", "raw.githubusercontent.com", "play.google.com")) assertFalse(d, doh.bevat(d))
    }

    @Test fun `lijst maken uit alle regelvormen`() {
        val l = HashLijst.van(HashLijst.maak(sequenceOf("# kop", "a.com", "*.b.com", "0.0.0.0 c.com # x", "127.0.0.1", "", "A.com", "geenpunt")))
        assertEquals(3, l.aantal)
        for (d in listOf("a.com", "x.b.com", "c.com")) assertTrue(d, l.bevat(d))
        assertFalse(l.bevat("com"))
        assertFalse(l.bevat("xa.com"))
        assertFalse(HashLijst.leeg.bevat("a.com"))
    }

    @Test fun `domein uit adresbalk`() {
        assertEquals("nl.site.com", Domein.uit("https://nl.site.com/pad?x=1"))
        assertEquals("site.com", Domein.uit(" Site.com:443/abc "))
        assertEquals("site.com", Domein.uit("site.com?q=a/b"))
        for (t in listOf("", "wat eten we", "chrome://settings", "file:///x", "site", "1.2.3.4")) assertNull(t, Domein.uit(t))
    }

    @Test fun `woorden zonder valse meldingen`() {
        for (t in listOf("freeporntube.xyz", "google.com/search?q=xxx", "milf videos", "x.com/a%20xxx")) assertTrue(t, Woorden.is18(t))
        for (t in listOf("essex.ac.uk", "milford sound", "maat xxxl", "ford escort", "analyse data", "middlesex", "cumulus", "chrome://history", "")) assertFalse(t, Woorden.is18(t))
    }

    @Test fun `leeftijd uit de Play Store`() {
        fun p(s: String) = Leeftijd.uitPagina("""x,"contentRating":"$s","y""").first
        for (s in listOf("PEGI 18", "Rated for 18+", "Mature 17+", "Adults only 18+", "USK: Ages 18+")) assertEquals(s, Leeftijd.Oordeel.ACHTTIEN, p(s))
        for (s in listOf("PEGI 3", "PEGI 16", "Parental guidance", "Everyone", "Teen", "Rated for 12+")) assertEquals(s, Leeftijd.Oordeel.GOED, p(s))
        assertEquals(Leeftijd.Oordeel.ONBEKEND, p("Unrated"))
        assertEquals(Leeftijd.Oordeel.ONBEKEND, Leeftijd.uitPagina("<html></html>").first)
    }

    @Test fun `app-pagina op het scherm`() {
        assertTrue(Leeftijd.appPaginaIs18(listOf("Tinder", "4,1", "PEGI 18", "Installeren")))
        assertTrue(Leeftijd.appPaginaIs18(listOf("Rated for 18+", "18+")))
        assertFalse(Leeftijd.appPaginaIs18(listOf("PEGI 3", "118+ levels", "Je moet 18+ zijn om deze app te mogen gebruiken van ons")))
        assertFalse(Leeftijd.appPaginaIs18(emptyList()))
    }

    private val nu = Moment(klok = 1_000_000_000, sindsStart = 5_000_000, start = 7)
    private fun na(uren: Double) = nu.copy(klok = nu.klok + (uren * Verzoek.UUR).toLong(), sindsStart = nu.sindsStart + (uren * Verzoek.UUR).toLong())

    @Test fun `zonder slot meteen en met slot pas na wachten`() {
        val w = Wijziging.Uitzetten(Schakel.SITES18)
        assertFalse(Schakel.SITES18 in Regels.vraag(Instellingen(), w, nu, geen18).aan)
        var i = Regels.vraag(Instellingen(slotUren = 24), w, nu, geen18)
        assertTrue(Schakel.SITES18 in i.aan)
        // Nog eens vragen begint niet opnieuw en geeft geen tweede regel
        assertEquals(i, Regels.vraag(i, w, na(5.0), geen18))
        val v = i.wachtrij.single()
        assertEquals(i, Regels.toepassen(i, v, na(23.9), geen18))
        i = Regels.toepassen(i, v, na(24.0), geen18)
        assertFalse(Schakel.SITES18 in i.aan)
        assertTrue(i.wachtrij.isEmpty())
    }

    @Test fun `klok vooruitzetten helpt niet en oude aanvraag vervalt`() {
        val v = Verzoek(Wijziging.SlotLosser(0), nu, 24)
        assertTrue(v.nogTeWachten(nu.copy(klok = nu.klok + 100 * Verzoek.UUR)) > 0)
        // Na herstart telt de klok
        assertTrue(v.nogTeWachten(Moment(nu.klok + 25 * Verzoek.UUR, 1000, 8)) <= 0)
        assertFalse(v.verlopen(na(47.0)))
        assertTrue(v.verlopen(na(49.0)))
        val i = Instellingen(slotUren = 24, wachtrij = listOf(v))
        assertTrue(Regels.opruimen(i, na(49.0)).wachtrij.isEmpty())
        assertEquals(24, Regels.opruimen(i, na(49.0)).slotUren)
    }

    @Test fun `eigen site gaat voor uitzondering en die gaat voor de lijst`() {
        val i = Instellingen(sites = setOf("tiktok.com"), uitzonderingen = setOf("kinky.nl", "tiktok.com"))
        assertTrue(Regels.siteDicht("www.tiktok.com", i, lijst))
        assertFalse(Regels.siteDicht("kinky.nl", i, lijst))
        assertTrue(Regels.siteDicht("pornhub.com", i, lijst))
        assertFalse(Regels.siteDicht("pornhub.com", i.copy(aan = emptySet()), lijst))
    }

    @Test fun `instellingen gaan heel over en weer`() {
        var i = Instellingen(apps = setOf("a"), nieuw = mapOf("b" to NieuweApp("B", "r")), slotUren = 1, bekend = setOf("c"))
        for (w in listOf(Wijziging.AppVrij("a", "A"), Wijziging.NieuweAppGoed("b", "B"), Wijziging.SiteVrij("x.nl"), Wijziging.Uitzondering("y.nl"), Wijziging.SlotLosser(0), Wijziging.Uitzetten(Schakel.REELS))) i = Regels.vraag(i, w, nu, geen18)
        assertEquals(i, Json.decodeFromString<Instellingen>(Json.encodeToString(Instellingen.serializer(), i)))
        assertEquals(6, i.wachtrij.size)
    }

    @Test fun `slot bewaakt alleen de eigen schermen`() {
        val uitleg = "Deze dienst bewaakt je blokkades"
        fun g(vararg t: String) = Bewaking.isGevaarlijk(t.toList(), "LTC Blokker", uitleg, dnsStaat = false)
        assertTrue(g("App-info", "LTC Blokker", "Gedwongen stoppen", "Verwijderen"))
        assertTrue(g("LTC Blokker", "Force stop", "Uninstall"))
        assertTrue(g("Gebruik LTC Blokker", "$uitleg: hij ziet"))
        assertTrue(g("LTC Blokker deactiveren"))
        assertFalse(g("App-info", "Snapchat", "Verwijderen"))
        assertFalse(g("Toegankelijkheid", "LTC Blokker", "Aan", "TalkBack"))
        // een update van de app zelf moet ook met het slot erop kunnen
        assertFalse(g("LTC Blokker", "Do you want to update this app?", "Cancel", "Update"))
        assertFalse(g("LTC Blokker", "Wil je deze app updaten?", "Annuleren", "Updaten"))
        assertFalse(g("Onbekende apps installeren", "LTC Blokker", "Toestaan van deze bron"))
        assertFalse(g("LTC Blokker", "App geïnstalleerd.", "Klaar", "Openen"))
        assertTrue(Bewaking.isVerwijdervraag(listOf("LTC Blokker verwijderen?"), "LTC Blokker"))
        assertFalse(Bewaking.isVerwijdervraag(listOf("LTC Blokker", "Verwijderen"), "LTC Blokker"))
    }

    @Test fun `zonder vpn is de standaard, ook na een update`() {
        assertFalse(Instellingen().filterNodig)
        assertTrue(Instellingen().sitesDicht)
        // Zo stonden de instellingen van versie 0.1 op de telefoon
        val oud = Json.decodeFromString<Instellingen>("""{"aan":["SPOTLIGHT","SITES18","APPS18"],"apps":["a"],"slotUren":24,"wachtrij":[]}""")
        assertFalse(oud.filterNodig)
        assertEquals(setOf("a"), oud.apps)
        assertTrue(oud.browserDicht("onbekend", filterDraait = false))
        val metFilter = oud.copy(aan = oud.aan + Schakel.VPNFILTER)
        assertFalse(metFilter.browserDicht("onbekend", filterDraait = true))
        // De schakelaar aanzetten en de vraag van Android weigeren is geen omweg om het slot
        assertTrue(metFilter.browserDicht("onbekend", filterDraait = false))
        assertFalse(Wijziging.BrowserGoed("onbekend", "X").toepassen(oud).browserDicht("onbekend", filterDraait = false))
        assertFalse(oud.copy(aan = emptySet()).browserDicht("onbekend", filterDraait = false))
    }

    @Test fun `slot bewaakt het venster van prive-dns en niet de pagina erboven`() {
        var dnsStaat = true
        fun g(vararg t: String) = Bewaking.isGevaarlijk(t.toList(), "LTC Blokker", "Deze dienst bewaakt", dnsStaat)
        assertTrue(g("Privé-DNS", "Automatisch", "family.cloudflare-dns.com", "Annuleren", "Opslaan"))
        assertFalse(g("Verbindingen", "VPN", "Privé-DNS", "family.cloudflare-dns.com"))
        assertFalse(g("Privé-DNS", "Uit", "Opslaan"))
        // Invullen moet kunnen met het slot al aan
        dnsStaat = false
        assertFalse(g("Privé-DNS", "family.cloudflare-dns.com", "Opslaan"))
    }

    // Een vraag zoals Android hem in het VPN-kanaal zet
    private fun pakket(naam: String, soort: Int = 1): ByteArray {
        val dns = DnsVraag.kopVraag(0x1234, naam, soort)
        val p = ByteArray(28 + dns.size)
        p[0] = 0x45; p.zet16(2, p.size); p[8] = 64; p[9] = 17
        byteArrayOf(10, 111, -34, 1).copyInto(p, 12); byteArrayOf(10, 111, -34, 2).copyInto(p, 16)
        p.zet16(20, 40000); p.zet16(22, 53); p.zet16(24, 8 + dns.size)
        dns.copyInto(p, 28)
        return p
    }

    @Test fun `dns lezen en weigeren`() {
        val v = DnsVraag.lees(pakket("WWW.Site.com"), pakket("WWW.Site.com").size)!!
        assertEquals("www.site.com", v.naam)
        assertEquals(1, v.soort)
        val nee = v.bestaatNiet()
        assertEquals(0x1234, nee.lees16(0)); assertEquals(3, nee[3].toInt() and 0xf); assertTrue(nee[2].toInt() and 0x80 != 0)
        val p = v.pakket(nee)
        assertArrayEquals(byteArrayOf(10, 111, -34, 2), p.copyOfRange(12, 16))
        assertArrayEquals(byteArrayOf(10, 111, -34, 1), p.copyOfRange(16, 20))
        assertEquals(53, p.lees16(20)); assertEquals(40000, p.lees16(22)); assertEquals(p.size, p.lees16(2)); assertEquals(p.size - 20, p.lees16(24))
        assertEquals(0, controlesom(p, 20))
    }

    @Test fun `kapotte pakketten geven niets en geen fout`() {
        val goed = pakket("www.site.com")
        for (n in 0..goed.size) DnsVraag.lees(goed.copyOf(n), n)
        val r = java.util.Random(1)
        repeat(50_000) {
            val p = goed.copyOf(); repeat(1 + r.nextInt(6)) { p[r.nextInt(p.size)] = r.nextInt().toByte() }
            DnsVraag.lees(p, p.size)?.let { v -> v.pakket(v.bestaatNiet()); v.vraagVoor("a.nl") }
            DnsVraag.adressen(p.copyOfRange(28, p.size))
        }
    }

    @Test fun `veilig zoeken`() {
        assertEquals("forcesafesearch.google.com", VeiligZoeken.adres("www.google.com"))
        assertEquals("forcesafesearch.google.com", VeiligZoeken.adres("www.google.nl"))
        assertEquals("forcesafesearch.google.com", VeiligZoeken.adres("www.google.com.my"))
        for (n in listOf("play.google.com", "maps.google.com", "google-analytics.com", "accounts.google.com", "www.googleapis.com")) assertNull(n, VeiligZoeken.adres(n))
        val v = DnsVraag.lees(pakket("www.google.nl"), pakket("www.google.nl").size)!!
        // Antwoord met twee regels: een CNAME en een A
        val ander = v.vraagVoor("x.nl").let { q ->
            q.zet16(6, 2)
            q + byteArrayOf(0xC0.toByte(), 12, 0, 5, 0, 1, 0, 0, 0, 9, 0, 2, 0xC0.toByte(), 12) + byteArrayOf(0xC0.toByte(), 12, 0, 1, 0, 1, 0, 0, 0, 9, 0, 4, -40, -17, 38, 120)
        }
        val uit = v.metAdressenUit(ander)
        assertEquals("216.239.38.120", InetAddress.getByAddress(DnsVraag.adressen(uit).single()).hostAddress)
        assertEquals("www.google.nl", DnsVraag.lees(v.pakket(uit).also { it[30] = 0; it.zet16(22, 53) }, v.pakket(uit).size)?.naam)
        assertNotNull(v.leeg())
    }

    @Test fun `eigen site gaat voor een uitzondering`() {
        val i = Instellingen(sites = setOf("tiktok.com"), uitzonderingen = setOf("tiktok.com", "reddit.com"))
        assertEquals(true, Regels.zelfGekozen("www.tiktok.com", i, geen18))
        assertEquals(false, Regels.zelfGekozen("reddit.com", i, geen18))
        assertNull(Regels.zelfGekozen("example.com", i, geen18))
    }

    @Test fun `onbekende waarden kosten niet alle instellingen`() {
        val vol = Instellingen(
            apps = setOf("a"), sites = setOf("b.com"), slotUren = 72, bekend = setOf("c"), nieuw = mapOf("d" to NieuweApp("D", "r")),
            wachtrij = listOf(Verzoek(Wijziging.AppVrij("a", "A"), Moment(1, 2, 3), 72)),
        )
        assertEquals(vol, Inlezen.lees(Inlezen.schrijf(vol)))
        val nieuwer = Inlezen.schrijf(vol).replace("\"SPOTLIGHT\"", "\"IETS_NIEUWS\",\"SPOTLIGHT\"").replace("AppVrij", "BestaatNiet")
        assertEquals(vol.copy(wachtrij = emptyList()), Inlezen.lees(nieuwer))
        for (stuk in listOf("", "{", Inlezen.schrijf(vol).dropLast(20))) assertTrue(stuk, runCatching { Inlezen.lees(stuk) }.isFailure)
    }

    @Test fun `extra lijst in de app is dezelfde als het tekstbestand`() {
        val tekst = HashLijst.maak(File("../hulp/extra-sites.txt").readLines().asSequence())
        assertArrayEquals(ByteArray(tekst.remaining()).also(tekst::get), File("src/main/assets/extra.bin").readBytes())
    }

    @Test fun `delen blokkeert geen sites die iedereen nodig heeft`() {
        for (d in listOf("google.com", "google.com.tw", "google.co.uk", "play.google.com", "maps.app.goo.gl", "m.youtube.com", "t.me")) assertTrue(d, Domein.veelgebruikt(d))
        for (d in listOf("tiktok.com", "notgoogle.com", "google.evil-site.com", "reddit.com")) assertFalse(d, Domein.veelgebruikt(d))
    }

    @Test fun `permanent slot laat alleen vergissingen terugdraaien`() {
        val nu = Moment(0, 0, 1)
        val later = Moment(72 * Verzoek.UUR, 72 * Verzoek.UUR, 1)
        val is18 = { d: String -> d == "stout.com" }
        val open = Instellingen(
            apps = setOf("a"), sites = setOf("tiktok.com"), slotUren = 24,
            nieuw = mapOf("bank" to NieuweApp("Bank", "Not in the Play Store"), "stout" to NieuweApp("Stout", "Play Store: PEGI 18")),
        )
        // Een aanvraag die al liep telt niet meer als het slot daarna permanent wordt
        val metVraag = Regels.vraag(Regels.vraag(open, Wijziging.AppVrij("a", "A"), nu, is18), Wijziging.Uitzondering("gewoon.nl"), nu, is18)
        val i = Regels.slotStrenger(metVraag, Regels.PERMANENT, is18)
        assertEquals(listOf<Wijziging>(Wijziging.Uitzondering("gewoon.nl")), i.wachtrij.map { it.wijziging })
        val nooit = listOf(
            Wijziging.AppVrij("a", "A"), Wijziging.SiteVrij("tiktok.com"), Wijziging.SlotLosser(0), Wijziging.SlotLosser(72), Wijziging.BrowserGoed("b", "B"),
            Wijziging.Uitzondering("stout.com"), Wijziging.NieuweAppGoed("stout", "Stout"),
        ) + Schakel.entries.filter { it != Schakel.HERSTEL && it != Schakel.VPNFILTER }.map { Wijziging.Uitzetten(it) }
        for (w in nooit) assertEquals("$w", i, Regels.vraag(i, w, nu, is18))
        // Een vergissing kan na drie dagen wel
        val bank = Regels.vraag(i.copy(wachtrij = emptyList()), Wijziging.NieuweAppGoed("bank", "Bank"), nu, is18)
        assertEquals(bank, Regels.toepassen(bank, bank.wachtrij.single(), Moment(1, 1, 1), is18))
        assertFalse("bank" in Regels.toepassen(bank, bank.wachtrij.single(), later, is18).nieuw)
        // Losser zetten kan nooit via de weg voor strenger
        assertEquals(i, Regels.slotStrenger(i, 24, is18))
        assertEquals(i, Inlezen.lees(Inlezen.schrijf(i)))
    }

    @Test fun `eigen aantal dagen wacht ook echt zo lang`() {
        val i = Regels.slotStrenger(Instellingen(apps = setOf("a")), 30 * 24, geen18)
        val v = Regels.vraag(i, Wijziging.AppVrij("a", "A"), Moment(0, 0, 1), geen18)
        assertTrue(v.wachtrij.single().nogTeWachten(Moment(29 * 24 * Verzoek.UUR, 29 * 24 * Verzoek.UUR, 1)) > 0)
        assertEquals(0, v.wachtrij.single().nogTeWachten(Moment(720 * Verzoek.UUR, 720 * Verzoek.UUR, 1)))
    }

    @Test fun `elke herinnering heeft arabisch, vertaling en bron`() {
        val alle = Herinnering.lees(File("src/main/assets/herinneringen.tsv").readText())
        assertTrue(alle.size >= 25)
        for (h in alle) {
            assertTrue(h.bron, h.arabisch.any { it in '\u0621'..'\u064a' } && h.arabisch.none { it in 'a'..'z' })
            assertTrue(h.bron, h.vertaling.length > 20)
            assertTrue(h.bron, Regex("""Quran \d+:\d+|Bukhari \d+|Muslim \d+|Tirmidhi \d+ \(|Ibn al-Qayyim, """).containsMatchIn(h.bron))
        }
        assertEquals(alle.size, alle.map { it.arabisch }.toSet().size)
    }

    @Test fun `brede uitzondering opent bij een permanent slot geen 18+ sites`() {
        val is18 = { d: String -> d.endsWith("dmm.co.jp") || d == "stout.gewoon.nl" }
        val i = Instellingen(slotUren = Regels.PERMANENT, uitzonderingen = setOf("gewoon.nl"))
        for (d in listOf("co.jp", "com.br", "co.uk", "blogspot.com")) assertFalse(d, Regels.mag(i, Wijziging.Uitzondering(d), is18))
        assertTrue(Regels.mag(i, Wijziging.Uitzondering("amazon.co.jp"), is18))
        assertEquals(false, Regels.zelfGekozen("www.gewoon.nl", i, is18))
        assertEquals(false, Regels.zelfGekozen("nieuws.gewoon.nl", i, is18))
        assertNull(Regels.zelfGekozen("stout.gewoon.nl", i, is18))
        // Zonder permanent slot geldt een uitzondering voor de hele site
        assertEquals(false, Regels.zelfGekozen("stout.gewoon.nl", i.copy(slotUren = 24), is18))
    }

    @Test fun `na lang wachten heb je een week`() {
        fun v(uren: Int) = Verzoek(Wijziging.SlotLosser(0), Moment(0, 0, 1), uren)
        fun na(uren: Int) = Moment(uren * Verzoek.UUR, uren * Verzoek.UUR, 1)
        assertTrue(v(72).verlopen(na(72 + 25)))
        assertFalse(v(365 * 24).verlopen(na(365 * 24 + 6 * 24)))
        assertTrue(v(365 * 24).verlopen(na(365 * 24 + 8 * 24)))
    }

    @Test fun `hulpsites blijven open`() {
        for (d in listOf("yourbrainonporn.com", "www.pornhelp.org", "nofap.com")) assertFalse(d, Woorden.domeinIs18(d))
        assertTrue(Woorden.domeinIs18("freepornsite.com"))
    }
}
