package nl.ltc.blokker.kern

/**
 * Herkent 18+ aan woorden in de adresbalk of zoekopdracht, voor sites die nog niet op een lijst staan.
 * De woordenkeuze komt uit Nudge (github.com/astraedus/nudge, GPL-3.0), ContentFilterMatcher.kt: woorden die ook in gewone
 * zoekopdrachten voorkomen ("escort", "hardcore", "sex" in Sussex) staan er bewust niet in.
 */
object Woorden {
    private val overal = listOf(
        "nsfw", "xvideos", "xhamster", "redtube", "brazzers", "onlyfans", "hentai", "rule34", "camgirl", "camsoda",
        "chaturbate", "bukkake", "bdsm", "deepthroat", "cumshot", "blowjob", "handjob", "fapello", "spankbang", "nudez",
        "redgifs", "xnxx", "tnaflix", "youjizz", "spankwire", "keezmovies", "hqporner", "faphouse", "stripchat", "bongacams",
        "livejasmin", "myfreecams", "gangbang", "gloryhole", "sexgif", "sextube", "camwhore",
    )
    /** Pornic is een badplaats in Frankrijk. */
    private val porn = Regex("""porn(?!ic(?![a-z]))""")
    private val los = Regex("""(?:(?<!\p{L})|(?<=%[0-9a-f]{2}))(?:milf|xxx|sexvideo|seksfilm|neukfilm|naaktfoto)s?(?!\p{L})""")

    /**
     * Regels voor alleen de domeinnaam, ook in andere talen. Gemeten op de 1 miljoen populairste sites (CrUX, januari 2027): 1.752
     * treffers die nog op geen lijst stonden, met nauwelijks gewone sites ertussen. De uitzonderingen in de regels (pornic, essex,
     * xxxlutz, java, milford) komen uit die meting. hulp/extra-sites.txt vult aan wat geen herkenbare naam heeft.
     */
    private val domein = Regex(
        """porn(?!ic)|hentai|bokep|xnxx|xvideos|xhamster|youporn|redtube|spankbang|eporner|tnaflix|xxnx|vlxx|missav|""" +
            """jav(?:hd|most|db|lib|bus|sub|tube)|avgle|phim-?sex|phim-?xxx|clip-?sex|sexviet|viet-?sex|hindi-?sex|""" +
            """tamil-?sex|desi-?sex|arab-?sex|sex-?arab|indian-?sex|sex-?cam|live-?sex|sex-?chat|sexkontakt|sex-?video|""" +
            """videos?-?sex|sexfilm|seksfilm|onlyfans|nsfw|rule34|faphouse|cam4|camgirl|camsoda|chaturbate|stripchat|""" +
            """bongacams|blowjob|handjob|cumshot|creampie|gangbang|shemale|upskirt|voyeur|femdom|bigtits|buceta|novinha|""" +
            """putaria|gostosa|chudai|antarvasna|bhabhi|colmek|ngentot|memek|hotgirl|heovl|avtube|doujin|brazzers|""" +
            """bangbros|fapello|ebalovo|porevo|trahal|sikis(?!h)|turk-?ifsa|nudes(?![a-z])|escort-?(?:girl|bayan)|""" +
            """call-?girl""" +
            """|""" +
            // Alleen aan het begin van een woord
            """(?:^|[.\-0-9])(?:sex(?!am|t(?:a|e[nrt]|o|u|ing)|p(?:e|l|r|o)|ual|uel|ol|ed|cel|ch|wijz|agon|on(?![a-z])|and)|seks(?!u)|xxx(?!l|tent)|jav(?!a|el|v|er|ie|ni|ad|id|i(?![a-z]))|milfs?(?!o|ey|i|ay|ield|l)|erot(?:ik|ic|iek|ism)|hanime(?![a-z])|incest|pussy(?!cat|willow|hat)|yadong|91av|18av|av01)""" +
            """|""" +
            // Alleen aan het eind van een woord
            """(?:(?<!e[sr]s)(?<!us)(?<!les)(?<!wes)(?<!es)(?<!uni)(?<!ni)(?<!bi)sex|xxx)(?=[.\-0-9]|$)""",
    )
    private val einden = setOf("xxx", "porn", "sex", "adult", "sexy")

    /** Sites die juist helpen om te stoppen. Die hebben vaak een 18+ woord in de naam. */
    private val hulp = setOf(
        "yourbrainonporn.com", "fightthenewdrug.org", "easypeasymethod.org", "nofap.com", "rebootnation.org", "pornhelp.org",
        "quitpornaddiction.com", "sexaa.org", "sa.org", "covenanteyes.com", "purifyyourgaze.com",
    )

    fun domeinIs18(naam: String): Boolean = !Domein.valtOnder(naam, hulp) && heeft18Woord(naam)

    private fun heeft18Woord(naam: String) =
        naam.substringAfterLast('.') in einden || domein.containsMatchIn(naam.substringBeforeLast('.'))

    fun is18(tekst: String): Boolean {
        val t = tekst.trim().lowercase()
        if (t.isEmpty() || t.startsWith("chrome://") || t.startsWith("about:")) return false
        return porn.containsMatchIn(t) || overal.any { it in t } || los.containsMatchIn(t)
    }
}
