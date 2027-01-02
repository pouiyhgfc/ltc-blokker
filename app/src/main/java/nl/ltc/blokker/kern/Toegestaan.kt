package nl.ltc.blokker.kern

/**
 * Wat open moet blijven terwijl er een 18+ woord in staat: islamitische uitleg, onderzoek en hulp om te stoppen.
 * Twee lagen: sites die altijd mogen ([site]), en overal elders een zoekopdracht of adres waaruit blijkt dat het over het
 * onderwerp gáát ([adresIs18]). Sites die iemand zelf blokkeert gaan altijd voor.
 *
 * Een zoekopdracht gaat alleen open als élk woord erin bekend is ([Woordkeus]). Andersom, met een lijst van wat niet mag, is er
 * altijd wel een taal of een woord dat ontbreekt.
 */
object Toegestaan {
    // Alleen sites met een redactie. Geen sites waar iedereen beeld op kan zetten.
    private val sites = (
        // Islam
        "sunnah.com quran.com islamqa.info islamqa.org islamweb.net islamway.net dorar.net binbaz.org.sa binothaimeen.net alukah.net " +
            "seekersguidance.org yaqeeninstitute.org aboutislam.net islamonline.net dar-alifta.org alifta.gov.sa aliftaa.jo islamhouse.com " +
            "shamela.ws hadithanswers.com askimam.org daruliftaa.com darulifta-deoband.com muftiwp.gov.my assimalhakeem.net muslimmatters.org " +
            "islamreligion.com islam21c.com abukhadeejah.com salafipublications.com almunajjid.com saaid.net almoslim.net islamstory.com " +
            "qurancomplex.gov.sa tanzil.net quranenc.com hadeethenc.com ahadith.co.uk altafsir.com surahquran.com thefyi.org mawdoo3.com " +
            "al-yaqeen.com fatwaonline.nl " +
            // Onderzoek
            "scholar.google.com ncbi.nlm.nih.gov europepmc.org sciencedirect.com jstor.org springer.com springeropen.com biomedcentral.com " +
            "nature.com science.org tandfonline.com wiley.com sagepub.com academic.oup.com cambridge.org frontiersin.org mdpi.com plos.org " +
            "jmir.org bmj.com thelancet.com jamanetwork.com nejm.org cell.com pnas.org arxiv.org biorxiv.org medrxiv.org ssrn.com " +
            "doaj.org core.ac.uk semanticscholar.org openalex.org consensus.app elicit.com researchgate.net doi.org scielo.org " +
            "cochranelibrary.com apa.org eric.ed.gov hbo-kennisbank.nl proquest.com emerald.com degruyter.com brill.com karger.com " +
            "liebertpub.com plato.stanford.edu iep.utm.edu pewresearch.org " +
            // Gezondheid
            "psychologytoday.com webmd.com healthline.com medicalnewstoday.com mayoclinic.org clevelandclinic.org verywellmind.com " +
            "thuisarts.nl jellinek.nl trimbos.nl nhs.uk who.int cdc.gov " +
            // Stoppen met porno
            "yourbrainonporn.com fightthenewdrug.org easypeasymethod.org nofap.com rebootnation.org pornhelp.org quitpornaddiction.com " +
            "sexaa.org sa.org covenanteyes.com purifyyourgaze.com brainbuddyapp.com truthaboutporn.org culturereframed.org " +
            "defendyoungminds.com endsexualexploitation.org"
        ).split(' ').toSet()

    fun site(domein: String) = Domein.valtOnder(domein, sites)

    /** Het onderwerp zelf. "pornhub" of "pornstar" hoort er niet bij. */
    private val onderwerp = Regex(
        """(?<!\p{L})(?:porn|(?:wraak)?pornos?|porno(?:gebruik|kijken|konsum)|pornogra\p{L}*|onlyfans|hentai|порно|порногра\p{L}*|بورنو|(?:[وفبلك]?ال|لل|[وفبلك])?اباحي(?:ه|ات)?|(?:me)?nonton (?:(?:film|video) porno?(?:grafi)?|(?:film |video )?bokep))(?!\p{L})""",
    )
    private val samengesteld = Regex("""(?<!\p{L})porno?(?:verslav|verslaafd|sucht|blocker|blokker)\p{L}*""")

    private val beeldzoeker = Regex(
        """[?&](?:tbm=(?:isch|vid)|udm=(?:2|7|39)|iax?=(?:images|videos)|(?:cat|t|where)=(?:images?|videos?)|as_eq=)|(?:^|[./])(?:images|imgres|pics|videos?)(?:[./?]|$)""",
    )
    /** Hier zet iedereen van alles op. Een net woord in het adres zegt dan niets over wat je te zien krijgt. */
    private val iedereen = setOf(
        "reddit.com", "x.com", "twitter.com", "t.me", "telegram.me", "discord.com", "discord.gg", "tumblr.com", "pinterest.com", "giphy.com",
        "tenor.com", "vk.com", "facebook.com", "instagram.com", "tiktok.com", "imgur.com", "flickr.com", "deviantart.com", "bsky.app", "mastodon.social", "redd.it", "dailymotion.com", "vimeo.com", "archive.org", "blogspot.com",
    )
    /** Google haalt het woord met een min ervoor juist weg, en bij OR hoeft het er niet in te staan. */
    private val zoekteken = Regex("""(?:^|[^\p{L}\p{M}\p{N}])[-–—−~][^\s]|\bOR\b|\bNOT\b|\|""")
    /** Wat je zelf typte voordat je een voorstel koos. Telt niet mee voor wat je te zien krijgt. */
    private val getypt = setOf("oq", "pq")

    private class Stuk(val tekst: String, val zoek: Boolean)

    /** Het pad en elk veld apart, zodat ?q=hadith achter een ander adres niets opent. */
    private fun stukken(adres: String): List<Stuk> {
        if (Domein.uit(adres) == null) return listOf(Stuk(Zoek.decodeerProcent(adres, plusAlsSpatie = false), true))
        val na = adres.substring(adres.indexOf("://").let { if (it in 0..5) it + 3 else 0 })
        val velden = na.substringAfter('?', "").substringBefore('#').split('&').filter { it.substringBefore('=').lowercase() !in getypt }
        return velden.map { Stuk(Zoek.decodeerProcent(it.substringAfter('='), plusAlsSpatie = true), true) } +
            Stuk(Zoek.decodeerProcent(na.substringBefore('?').substringBefore('#').substringAfter('/', ""), plusAlsSpatie = true), false) +
            Stuk(Zoek.decodeerProcent(na.substringAfter('#', ""), plusAlsSpatie = true), false)
    }

    /** Het oordeel over wat er in de adresbalk staat: een zoekopdracht of een adres. */
    fun adresIs18(adres: String): Boolean {
        if (!Woorden.is18(adres) && !Zoek.is18(adres)) return false
        val domein = Domein.uit(adres)
        if (domein != null && (Domein.valtOnder(domein, iedereen) || Woorden.is18(domein))) return true
        if (beeldzoeker.containsMatchIn(Zoek.decodeerProcent(adres.trim(), plusAlsSpatie = false).lowercase())) return true
        val verdacht = stukken(adres.trim()).filter { Woorden.is18(it.tekst) || Zoek.is18(" ${it.tekst} ") }
        return verdacht.isEmpty() || !verdacht.all(::gaatErover)
    }

    private fun gaatErover(stuk: Stuk): Boolean {
        if (stuk.zoek && zoekteken.containsMatchIn(stuk.tekst)) return false
        val rest = onderwerp.replace(samengesteld.replace(Kaal.kaal(stuk.tekst), " verslaving "), " ")
        if (Woorden.is18(rest) || Zoek.heeftH(rest)) return false
        val tokens = rest.split(Zoek.scheiding).filter { it.isNotEmpty() }
        return if (stuk.zoek) Woordkeus.zoekopdrachtMag(tokens) else Woordkeus.padMag(tokens)
    }
}
