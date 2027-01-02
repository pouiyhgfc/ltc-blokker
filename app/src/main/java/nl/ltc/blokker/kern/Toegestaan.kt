package nl.ltc.blokker.kern

/**
 * Wat open moet blijven terwijl er een 18+ woord in staat: islamitische uitleg, onderzoek en hulp om te stoppen.
 * Twee lagen: sites die altijd mogen ([site]), en overal elders een zoekopdracht of adres waaruit blijkt dat het over het
 * onderwerp gáát ([adresIs18]). Sites die iemand zelf blokkeert gaan altijd voor.
 */
object Toegestaan {
    // Alleen sites met een redactie. Geen sites waar iedereen iets op kan zetten.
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
            "jmir.org bmj.com thelancet.com jamanetwork.com nejm.org cell.com pnas.org arxiv.org biorxiv.org medrxiv.org ssrn.com osf.io " +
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
        """(?<!\p{L})(?:porn|pornos?|pornogra\p{L}*|onlyfans|hentai|порно|порногра\p{L}*|بورنو|(?:ال)?اباحي(?:ه|ات)?)(?!\p{L})""",
    )
    private val samengesteld = Regex("""(?<!\p{L})porno?(?:verslav|verslaafd|sucht|blocker|blokker)\p{L}*""")

    /** Hiermee zoekt iemand een uitspraak, hulp of een onderzoek, ook als er "film" of "naakt" bij staat. */
    private val sterk = lijst(
        "hadith|hadiths|ahadith|hadeeth|hadis|hadits|fatwa|fatwas|fatawa|fetva|tafsir|tafseer|tefsir|fiqh|fikih|ruling|rulings|hukm|hukmu|hukum|" +
            "sharia|shariah|awrah|aurat|sunnah|bukhari|tirmidhi|repent|repenting|repentance|tawbah|tawba|tawbat|taubat|tovbe|istighfar|berouw|" +
            "block|blocker|blocking|blokkeren|blokker|systematic review|literature review|meta analysis|meta analyse|literatuuronderzoek|" +
            "prevalence|longitudinal|clothed yet naked|clothed but naked|dressed yet naked|gekleed maar naakt|gekleed doch naakt|gekleed en toch naakt|" +
            "حكم|فتوي|فتاوي|التوبه|توبه|الاستغفار|تفسير|الاحاديث|احاديث|صحيح البخاري|صحيح مسلم|كاسيات عاريات|الكاسيات العاريات|شرح حديث|علاج ادمان",
    )

    /** Zegt minder. Geldt niet zodra er een woord uit [beeld] bij staat. */
    private val zwak = lijst(
        "haram|haraam|in islam|the islam|de islam|im islam|dans l islam|en el islam|dalam islam|islamic|islamitisch|islamitische|quran|koran|allah|" +
            "sinful|a sin|zonde|gunah|dosa|peche|pecado|addiction|addict|addicts|addicted|verslaving|verslaafd|verslaafde|suchtig|adiccion|" +
            "bagimliligi|kecanduan|dependance|quit|quitting|stop watching|to stop|stoppen|vermijden|afkicken|overcome|recovery|relapse|arreter|" +
            "aufhoren|dejar de|therapy|therapist|counseling|research|study|studies|studie|studien|onderzoek|recherche|etude|estudio|forschung|" +
            "statistics|statistieken|scriptie|thesis|essay|effects|effecten|gevolgen|impact|consequences|harms|harmful|dangers|schadelijk|brain|" +
            "psychology|neuroscience|sociology|feminism|censorship|history of|law|laws|legislation|wetgeving|verification|objectification|" +
            "حرام|في الاسلام|ادمان|اضرار|التخلص من|ترك|گناه",
    )
    private val beeld = lijst(
        "video|videos|vids|film|films|filmpje|filmpjes|movie|movies|clip|clips|foto|fotos|photo|photos|pic|pics|picture|pictures|image|images|gif|gifs|" +
            "free|gratis|hd|4k|girl|girls|hot|sexy|download|stream|tube|star|stars|site|sites|website|websites|watch|cam|cams|live|best|" +
            "فيديو|فيديوهات|مقاطع|صور|فلم|فيلم|افلام|بنات|تحميل",
    )

    /** Hierbij wordt nooit iets versoepeld. */
    private val kinderen = lijst(
        "child|children|childs|kid|kids|minor|minors|underage|teen|teens|teenage|preteen|loli|kind|kinder|kinderen|tiener|tieners|enfant|enfants|nino|ninos|طفل|اطفال|قاصر|قاصرات",
    )
    private val beeldzoeker = Regex("""[?&](?:tbm=(?:isch|vid)|udm=(?:2|7|39)|iax?=(?:images|videos))|(?:^|[./])(?:images|videos?)[./?]""")

    private class Lijst(val woorden: Set<String>, val zinnen: List<String>) {
        fun raakt(tokens: List<String>, zin: String) = tokens.any { it in woorden } || zinnen.any { it in zin }
    }

    private fun lijst(tekst: String): Lijst {
        val (zinnen, woorden) = tekst.split('|').map(Kaal::kaal).partition { ' ' in it }
        return Lijst(woorden.toSet(), zinnen.map { " $it " })
    }

    /** Het oordeel over wat er in de adresbalk staat: een zoekopdracht of een adres. */
    fun adresIs18(adres: String): Boolean {
        if (!Woorden.is18(adres) && !Zoek.is18(adres)) return false
        val klein = adres.trim().lowercase()
        if (beeldzoeker.containsMatchIn(klein) || Domein.uit(klein)?.let(Woorden::is18) == true) return true

        val tekst = Kaal.kaal(Zoek.zoektekst(klein) ?: Zoek.decodeerProcent(klein.substringAfter("://").substringAfter('/', ""), plusAlsSpatie = true))
        val rest = onderwerp.replace(samengesteld.replace(tekst, " verslaving "), " ")
        val tokens = rest.split(Zoek.scheiding).filter { it.isNotEmpty() }
        val zin = tokens.joinToString(" ", " ", " ")
        if (kinderen.raakt(tokens, zin) || Woorden.is18(rest) || Zoek.heeftH(rest)) return true
        if (sterk.raakt(tokens, zin)) return false
        return !zwak.raakt(tokens, zin) || beeld.raakt(tokens, zin) || Zoek.is18(zin)
    }
}
