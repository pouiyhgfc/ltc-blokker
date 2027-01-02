package nl.ltc.blokker.kern

/**
 * Herkent een 18+ pagina aan de tekst op het scherm, voor kleine sites met een neutrale naam die op geen lijst staan.
 * Eén woord zegt niets: een artikel over porno of een seksuele voorlichtingssite noemt er ook een paar. Een 18+ site toont er
 * veel verschillende tegelijk, in titels, labels en menu's. Daarom tellen alleen verschillende woorden, en maar één keer.
 * Woorden uit het nieuws en voorlichting ([gewoon]) tellen half en samen voor hooguit drie punten.
 */
object Pagina {
    /** Drie duidelijke woorden, of twee met een paar gewone erbij. */
    const val GENOEG = 6

    private val gewoon = (
        "sex sexy seks sexo porn porno nude nudes naked erotic erotica topless amateur amateurs masturbation masturbating orgasm anal bdsm " +
            "fetish swinger swingers striptease onlyfans nackt sperma hardcore softcore interracial uncensored fuck fucked fucking slut whore " +
            "orgy ebony horny busty hure huren hoer hoeren neuken geil lul kut puta putas maduras prostitution threesome dildo nsfw liseli ifşa " +
            "секс порно эротика анал голая голые зрелые шлюха инцест سكس نيك اباحية سکس پورن سکسی סקס פורנו सेक्स भाभी " +
            "素人 人妻 エロ アダルト セックス 盗撮 レイプ 中文字幕 国产 國產 自拍 偷拍 色情 情色 援交 自慰 强奸 強姦 做爱 做愛 性爱 性愛 성인 섹스 도촬 몰카 자위"
        ).split(' ').toSet()

    /** Hier gaan artikelen soms over dit onderwerp, zonder dat het een 18+ site is. */
    private val naslag = setOf("wikipedia.org", "wiktionary.org", "wikimedia.org", "britannica.com", "nhs.uk", "who.int", "thuisarts.nl", "sense.info")
    private val overheid = Regex("""(^|\.)(edu|gov|ac|go|gob|gouv)(\.[a-z]{2})?$""")

    fun uitgezonderd(domein: String) = Domein.valtOnder(domein, naslag) || overheid.containsMatchIn(domein)

    // Talen met spaties: alleen als heel woord
    private val woorden = (
        // Engels en wat bijna overal gebruikt wordt
        "porn porno xxx milf milfs blowjob blowjobs handjob creampie cumshot cumshots gangbang threesome deepthroat hentai bdsm femdom " +
            "shemale shemales anal bukkake squirt squirting upskirt voyeur camgirl camgirls webcamsex nsfw onlyfans pornstar pornstars " +
            "hardcore softcore fetish cuckold stepmom stepsis stepsister stepdaughter busty horny pussy tits boobs dildo " +
            "masturbation masturbating orgasm orgy interracial amateur amateurs uncensored jav fuck fucked fucking fucks slut sluts whore bbw " +
            "ebony twink twinks swinger swingers striptease topless nude nudes naked sexy sex erotic erotica " +
            // Nederlands en Duits
            "neuken neukt geneukt geile geil kut kutje lul pijpen pijpt tieten neukfilms sekfilms seksfilms hoer hoeren " +
            "ficken fickt gefickt muschi titten schwanz fotze wichsen sperma blasen arschfick hure huren nackt " +
            // Spaans, Portugees, Italiaans, Frans
            "follando follar culona culonas tetona tetonas coño polla chupando mamada mamadas cogiendo putas maduras colegialas " +
            "buceta bucetuda gostosa gostosas novinha novinhas safada safadas putaria transando boquete punheta gozando " +
            "scopata scopate pompino pompini figa troia troie tettone tette cazzo porca inculata " +
            "salope salopes chatte sodomie branlette enculée fellation partouze beurette " +
            // Turks, Indonesisch, Vietnamees, Pools, Tsjechisch, Hongaars, Roemeens
            "sikiş sikişi sikis sikiyor sikişme amcık götten türbanlı liseli ifşa azgın seks yarrak " +
            "bokep ngentot ngentod memek kontol colmek colok toket bugil crot sepong nenen " +
            "địt chịch lồn cặc vếu sextop vlxx " +
            "cipka cipki ruchanie cycki cycate mamuśka kurwa szprycha " +
            "kundy šukání píča mrdání baszás szopás fasz pizda muie futai " +
            // Russisch, Oekraïens, Grieks
            "порно секс трах трахает трахнул трахнули минет анал анальный сиськи пизда шлюха шлюхи инцест ебля ебет ебут куни кончил " +
            "голые голая зрелые мамки сперма эротика сиски жопа жопу оргия мжм πορνό σεξ μουνί καυλα πίπα τσόντα " +
            // Arabisch, Perzisch, Hebreeuws, Hindi. Woorden die ook in de fiqh voorkomen staan er bewust niet in.
            "سكس نيك طيز كس زب شرموطة قحبة بزاز ينيك تنيك متناكة سكسي بورنو اباحية سکس کوس کون سکسی پورن کیر جنده " +
            "סקס פורנו זין כוס זיונים חרמנית चुदाई चुत लंड सेक्स सेक्सी भाभी देसी गांड चूत चोदा नंगी"
        ).split(' ').toSet()

    // Talen zonder spaties: overal in de tekst
    private val stukken = listOf(
        // Japans
        "無修正", "中出し", "巨乳", "爆乳", "美乳", "痴女", "熟女", "人妻", "素人", "フェラ", "オナニー", "セックス", "エロ", "アダルト", "潮吹き", "レイプ", "盗撮", "女子校生",
        "寝取られ", "ハメ撮り", "顔射", "騎乗位", "パイパン", "乱交", "手コキ", "近親相姦", "おっぱい", "まんこ", "ちんぽ", "av女優", "デカ尻",
        // Chinees
        "无码", "無碼", "有码", "有碼", "中文字幕", "国产", "國產", "自拍", "偷拍", "乱伦", "亂倫", "强奸", "強姦", "人妻", "熟妇", "熟婦", "巨乳", "少妇", "少婦", "口交", "肛交",
        "内射", "內射", "自慰", "做爱", "做愛", "色情", "成人视频", "成人影片", "成人網", "麻豆传媒", "麻豆傳媒", "黄片", "情色", "淫", "约炮", "約炮", "学生妹", "萝莉", "黑丝",
        "白浆", "91porn", "hongkongdoll", "援交", "性爱", "性愛",
        // Koreaans
        "야동", "국산야동", "일본야동", "서양야동", "노모", "한국야동", "자위", "섹스", "성인", "떡방", "도촬", "몰카", "품번", "야설", "망가", "질싸", "펠라",
        // Thais
        "หนังโป๊", "หนังโป้", "คลิปหลุด", "เย็ด", "ควย", "นมใหญ่", "แตกใน", "เงี่ยน", "โม๊ค", "หนังเอ็กซ์", "หนังอาร์", "ชักว่าว", "เอากัน", "สวิงกิ้ง", "นักศึกษา",
    ).map { it.lowercase() }.distinct()

    private val scheiding = Regex("""[^\p{L}\p{M}\p{N}]+""")
    private val verklaring = Regex("""\b2257\b|rta label|restricted to adults""", RegexOption.IGNORE_CASE)
    private val chromosoom = Regex("""47\s*,\s*xxx|chromosom|kromosom|xromosom|хромосом|χρωμοσ|染色體|染色体|核型|karyotyp|syndrome|syndrom|síndrome|σύνδρομο""", RegexOption.IGNORE_CASE)

    /** Punten voor de verschillende woorden op deze pagina. De verklaring die Amerikaanse 18+ sites onderaan zetten telt voor drie punten. */
    fun score(teksten: Collection<String>): Int {
        val (gevonden, nieuweSterk, nieuweZacht, extra) = zoekAlles(teksten)
        val zacht = gevonden.count { it in gewoon } + nieuweZacht.size
        return minOf(zacht, 3) + (gevonden.count { it !in gewoon } + nieuweSterk.size) * 2 + extra
    }

    internal fun welke(teksten: Collection<String>): Set<String> {
        val (gevonden, nieuweSterk, nieuweZacht, _) = zoekAlles(teksten)
        return gevonden + nieuweSterk + nieuweZacht
    }

    private class Treffers(val bestaand: Set<String>, val nieuwH: Set<String>, val nieuwZacht: Set<String>, val extra: Int)

    private operator fun Treffers.component1() = bestaand
    private operator fun Treffers.component2() = nieuwH
    private operator fun Treffers.component3() = nieuwZacht
    private operator fun Treffers.component4() = extra

    private fun zoekAlles(teksten: Collection<String>): Treffers {
        val gevonden = HashSet<String>()
        val bestaandKaal = HashSet<String>()
        val nieuwH = HashSet<String>()
        val nieuwZacht = HashSet<String>()
        val lijst = Zoek.actieveLijst()
        val extraTreffers = ArrayList<Woord>()
        var extra = 0
        for (t in teksten) {
            // Lange teksten zijn artikelen. Titels, labels en knoppen zijn kort.
            if (t.length > 160) continue
            val klein = t.lowercase()
            val isChromosoom = "xxx" in klein && chromosoom.containsMatchIn(klein)
            for (tok in klein.split(scheiding)) {
                if (tok == "xxx" && isChromosoom) continue
                if (tok in woorden && gevonden.add(tok)) bestaandKaal += Kaal.kaal(tok)
            }
            if (klein.any { it.code > 0x0dff }) {
                for (st in stukken) {
                    if (st in klein && gevonden.add(st)) bestaandKaal += Kaal.kaal(st)
                }
            }
            if (lijst.aantal > 0) {
                extraTreffers.clear()
                val kale = Kaal.kaal(t)
                if (kale.isNotEmpty()) {
                    val tokens = kale.split(scheiding).filter { it.isNotEmpty() }
                    lijst.zoekTokens(tokens, extraTreffers)
                    lijst.zoekZonderSpaties(tokens.joinToString(" "), extraTreffers)
                    for (w in extraTreffers) {
                        if (w.tekst == "xxx" && isChromosoom) continue
                        if (w.tekst in bestaandKaal) continue
                        when (w.soort) {
                            Soort.H -> {
                                nieuwZacht.remove(w.tekst)
                                nieuwH += w.tekst
                            }
                            Soort.B, Soort.S, Soort.Z -> {
                                if (!w.botst && w.tekst !in nieuwH) nieuwZacht += w.tekst
                            }
                            Soort.V, Soort.P, Soort.G -> Unit
                        }
                    }
                }
            }
            if (extra == 0 && verklaring.containsMatchIn(t)) extra = 3
        }
        // Tel een spatievrij H-woord niet dubbel als het deel is van een langer gevonden H-woord (zoals ポルノ in ポルノグラフィ)
        val uniekH = nieuwH.filterTo(HashSet()) { h ->
            !(h.any { it.code >= 0x0E00 } && nieuwH.any { o -> o.length > h.length && h in o })
        }
        // pornografie, pornography en порнография zijn hetzelfde woord. Hulppagina's over stoppen noemen ze allemaal.
        val porno = uniekH.filter { "pornogr" in it || "порногр" in it }
        uniekH -= porno.drop(1).toSet()
        return Treffers(gevonden, uniekH, nieuwZacht, extra)
    }

    fun is18(teksten: Collection<String>) = score(teksten) >= GENOEG
}
