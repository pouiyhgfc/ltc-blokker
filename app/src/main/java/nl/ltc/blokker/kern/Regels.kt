package nl.ltc.blokker.kern

import kotlinx.serialization.Serializable

@Serializable
enum class Schakel(val naam: String) {
    SPOTLIGHT("Snapchat Spotlight"),
    SNAP_STORIES("Snapchat Stories"),
    REELS("Instagram Reels"),
    SHORTS("YouTube Shorts"),
    SITES18("18+ sites"),
    APPS18("18+ apps"),

    /** Het filter via de VPN-plek van Android. Staat standaard uit, want dan kan er geen andere VPN naast. */
    VPNFILTER("VPN filter"),

    /** Zichzelf weer aanzetten. Werkt alleen met het recht uit [nl.ltc.blokker.dienst.Herstel]. */
    HERSTEL("Automatic repair"),
}

/** Een nieuwe app die dicht zit, met de reden zoals die op het scherm komt. */
@Serializable
data class NieuweApp(val naam: String, val reden: String)

@Serializable
data class Instellingen(
    val aan: Set<Schakel> = setOf(Schakel.SPOTLIGHT, Schakel.SITES18, Schakel.APPS18),
    val apps: Set<String> = emptySet(),
    val sites: Set<String> = emptySet(),
    val uitzonderingen: Set<String> = emptySet(),
    /** Nieuwe apps die dicht zitten: 18+, of nog niet te beoordelen. */
    val nieuw: Map<String, NieuweApp> = emptyMap(),
    /** Apps die al gecontroleerd zijn of er al stonden. Null: nog nooit gekeken. */
    val bekend: Set<String>? = null,
    /** Zoveel uur wachten voordat iets losser mag. 0: geen slot. [Regels.PERMANENT]: nooit meer. */
    val slotUren: Int = 0,
    val wachtrij: List<Verzoek> = emptyList(),
    /** Browsers zonder leesbare adresbalk die toch open mogen. */
    val browsersGoed: Set<String> = emptySet(),
    /** Een vers, hadith of uitspraak op het blokscherm en het beginscherm. */
    val herinneringen: Boolean = true,
) {
    val sitesDicht get() = Schakel.SITES18 in aan || sites.isNotEmpty()
    val filterNodig get() = sitesDicht && Schakel.VPNFILTER in aan

    /**
     * Zonder VPN-filter moet de adresbalk leesbaar zijn. Browsers waarbij dat niet kan gaan dan dicht. Het gaat erom of het filter
     * echt draait: alleen de schakelaar omzetten en de vraag van Android weigeren mag geen browser openen.
     */
    fun browserDicht(pakket: String, filterDraait: Boolean) = sitesDicht && !(filterNodig && filterDraait) && pakket !in browsersGoed

    fun appDicht(pakket: String) = pakket in apps || (Schakel.APPS18 in aan && pakket in nieuw)
}

/** Een moment, opgeslagen zo dat de klok verzetten zonder herstart niet helpt. */
@Serializable
data class Moment(val klok: Long, val sindsStart: Long, val start: Int)

@Serializable
data class Verzoek(val wijziging: Wijziging, val op: Moment, val uren: Int) {
    /** Nog te wachten in milliseconden, 0 of minder als het mag. */
    fun nogTeWachten(nu: Moment): Long {
        val voorbij = if (nu.start == op.start) nu.sindsStart - op.sindsStart else nu.klok - op.klok
        return uren * UUR - voorbij
    }

    /** Niet op tijd toegepast: dan vervalt het, zodat er niet altijd een oude aanvraag klaarstaat. Na lang wachten heb je een week. */
    val dagenKlaar get() = if (uren > 72) 7 else 1
    fun verlopen(nu: Moment) = nogTeWachten(nu) < -24 * dagenKlaar * UUR

    companion object {
        const val UUR = 3_600_000L
    }
}

/** Alles wat de blokkade losser maakt. Strenger maken mag altijd meteen en staat hier dus niet bij. */
@Serializable
sealed interface Wijziging {
    fun toepassen(i: Instellingen): Instellingen

    @Serializable
    data class Uitzetten(val schakel: Schakel) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(aan = i.aan - schakel)
    }

    @Serializable
    data class AppVrij(val pakket: String, val naam: String) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(apps = i.apps - pakket)
    }

    @Serializable
    data class NieuweAppGoed(val pakket: String, val naam: String) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(nieuw = i.nieuw - pakket, bekend = i.bekend.orEmpty() + pakket)
    }

    @Serializable
    data class BrowserGoed(val pakket: String, val naam: String) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(browsersGoed = i.browsersGoed + pakket)
    }

    @Serializable
    data class SiteVrij(val domein: String) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(sites = i.sites - domein)
    }

    @Serializable
    data class Uitzondering(val domein: String) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(uitzonderingen = i.uitzonderingen + domein)
    }

    @Serializable
    data class SlotLosser(val uren: Int) : Wijziging {
        override fun toepassen(i: Instellingen) = i.copy(slotUren = uren)
    }
}

object Regels {
    const val PERMANENT = Int.MAX_VALUE

    /** Zo lang duurt het herstellen van een vergissing als het slot permanent is. */
    private const val VERGISSING_UREN = 72

    fun wachtUren(i: Instellingen) = if (i.slotUren == PERMANENT) VERGISSING_UREN else i.slotUren

    /**
     * Met een permanent slot kan alleen een vergissing nog terug: een gewone site of app die per ongeluk dicht zit. Wat echt 18+ is
     * ([is18]) en wat je zelf koos blijft dicht.
     */
    fun mag(i: Instellingen, w: Wijziging, is18: (String) -> Boolean): Boolean = i.slotUren != PERMANENT || when (w) {
        is Wijziging.Uitzondering -> !is18(w.domein) && !Domein.teBreed(w.domein)
        is Wijziging.NieuweAppGoed -> i.nieuw[w.pakket]?.reden?.startsWith("Play Store:") != true
        is Wijziging.Uitzetten -> w.schakel == Schakel.HERSTEL || w.schakel == Schakel.VPNFILTER
        is Wijziging.AppVrij, is Wijziging.BrowserGoed, is Wijziging.SiteVrij, is Wijziging.SlotLosser -> false
    }

    /** Zonder slot meteen, met slot in de wachtrij. Twee keer vragen begint niet opnieuw. */
    fun vraag(i: Instellingen, w: Wijziging, nu: Moment, is18: (String) -> Boolean): Instellingen = when {
        i.slotUren == 0 -> w.toepassen(i)
        !mag(i, w, is18) || i.wachtrij.any { it.wijziging == w } -> i
        else -> i.copy(wachtrij = i.wachtrij + Verzoek(w, nu, wachtUren(i)))
    }

    fun toepassen(i: Instellingen, v: Verzoek, nu: Moment, is18: (String) -> Boolean): Instellingen =
        if (v !in i.wachtrij || v.nogTeWachten(nu) > 0 || !mag(i, v.wijziging, is18)) i
        else v.wijziging.toepassen(i.copy(wachtrij = i.wachtrij - v))

    /** Het slot strenger zetten. Wordt het permanent, dan vervallen de aanvragen die dan niet meer mogen. */
    fun slotStrenger(i: Instellingen, uren: Int, is18: (String) -> Boolean): Instellingen {
        if (uren <= i.slotUren) return i
        val nieuw = i.copy(slotUren = uren)
        return nieuw.copy(wachtrij = nieuw.wachtrij.filter { mag(nieuw, it.wijziging, is18) })
    }

    fun annuleer(i: Instellingen, v: Verzoek) = i.copy(wachtrij = i.wachtrij - v)

    fun opruimen(i: Instellingen, nu: Moment) =
        if (i.wachtrij.none { it.verlopen(nu) }) i else i.copy(wachtrij = i.wachtrij.filterNot { it.verlopen(nu) })

    /**
     * Wat je zelf koos gaat voor: eerst je eigen sites, dan je uitzonderingen. Null: daar staat hij niet bij. Bij een permanent slot
     * opent een uitzondering voor een hele site geen adressen daaronder die zelf 18+ zijn.
     */
    fun zelfGekozen(domein: String, i: Instellingen, is18: (String) -> Boolean): Boolean? = when {
        Domein.valtOnder(domein, i.sites) -> true
        domein.removePrefix("www.") in i.uitzonderingen -> false
        Domein.valtOnder(domein, i.uitzonderingen) -> if (i.slotUren == PERMANENT && is18(domein)) null else false
        else -> null
    }

    fun siteDicht(domein: String, i: Instellingen, lijst18: HashLijst): Boolean =
        zelfGekozen(domein, i, lijst18::bevat) ?: (Schakel.SITES18 in i.aan && !Toegestaan.site(domein) && lijst18.bevat(domein))
}

/** Schermen vol instellingen herkennen waarmee je de blokker kunt uitzetten. */
object Bewaking {
    /** Cloudflare voor gezinnen: weigert 18+ sites en zet veilig zoeken aan in Google. Werkt ook naast een VPN. */
    const val GEZINS_DNS = "family.cloudflare-dns.com"
    private val opslaan = setOf("opslaan", "save")

    private val gevaar = Regex(
        """verwijder|uninstall|de-?ïnstall|gedwongen|geforceerd|force stop|deactiv|uitschakel|gegevens wissen|clear data|vergeet|forget|verbinding verbreken|disconnect""",
        RegexOption.IGNORE_CASE,
    )

    fun isGevaarlijk(teksten: Collection<String>, appNaam: String, dienstUitleg: String, dnsStaat: Boolean): Boolean {
        if (teksten.any { it.contains(dienstUitleg, ignoreCase = true) }) return true
        // Alleen het venster waarin je Privé-DNS wijzigt. De server staat ook als bijschrift op de gewone pagina met verbindingen.
        // Staat hij er nog niet, dan moet je hem juist kunnen invullen.
        if (dnsStaat && teksten.any { it.contains(GEZINS_DNS) } && teksten.any { it.trim().lowercase() in opslaan }) return true
        return teksten.any { it.contains(appNaam, ignoreCase = true) } && teksten.any { gevaar.containsMatchIn(it) }
    }

    /** Op het startscherm staat de naam altijd in beeld. Daar telt alleen een vraag als "LTC Blokker verwijderen?". */
    fun isVerwijdervraag(teksten: Collection<String>, appNaam: String) =
        teksten.any { it.contains(appNaam, ignoreCase = true) && gevaar.containsMatchIn(it) }
}
