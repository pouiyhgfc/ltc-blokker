package nl.ltc.blokker.kern

/** De woorden waaraan [Toegestaan] ziet dat iemand een uitspraak, onderzoek of hulp zoekt. Alles wordt vergeleken na [Kaal.kaal]. */
internal object Woordkeus {
    /** Een vraag aan de islam, een vorm van onderzoek, of blokkeren. Hierbij mogen ook de woorden uit [beeld] en [bloot]. */
    private val sterk = woorden(
        "hadith hadiths ahadith hadeeth hadis hadits fatwa fatwas fatawa fetva tafsir tafseer tefsir fiqh fikih ruling rulings hukm hukmu hukum " +
            "sharia shariah shariat awrah aurat sunnah bukhari tirmidhi repent repenting repentance tawbah tawba taubat tobat tovbe istighfar berouw " +
            "ghusl wudu wudhu abdest boydes ramadan ramadhan ramazan puasa oruc orucu vasten fasting islamqa mufti " +
            "block blocker blocking blokkeren blokkeer blokker prevalence longitudinal " +
            "حكم فتوي فتاوي التوبه توبه اتوب الاستغفار تفسير الاحاديث احاديث علاج الصيام رمضان الوضوء الغسل",
    )
    private val sterkeZinnen = listOf(
        "break your fast", "breaks your fast", "break my fast", "breaks my fast", "breaks fast", "break fast", "clothed yet naked", "clothed but naked", "dressed yet naked", "dressed but naked", "gekleed maar naakt", "gekleed doch naakt",
        "gekleed en toch naakt", "كاسيات عاريات", "الكاسيات العاريات", "systematic review", "literature review", "meta analysis", "meta analyse",
    ).map(Kaal::kaal)

    /** Zegt minder: dan mag er geen woord uit [beeld] of [bloot] bij staan. */
    private val zwak = woorden(
        "haram haraam quran koran allah sin sins sinful zonde gunah " +
            "dosa peche pecado sunde gaze addiction addict addicted verslaving verslaafd verslaafde suchtig abhangig adiccion adicto bagimlilik " +
            "bagimliligi bagimliligindan kecanduan dependance addictif quit quitting stop stopping stoppen gestopt vermijden afkicken overcome recovery relapse " +
            "withdrawal detox rehab arreter aufhoren aufhoren dejar birakmak birakirim kurtulma kurtulmak berhenti therapy therapist counseling counselor " +
            "help hulp hilfe aide ayuda yardim bantuan research researcher studies study studie studien onderzoek onderzoeken etude etudes estudio " +
            "estudios forschung penelitian arastirma statistics statistieken cijfers scriptie thesis essay article effects effect effecten gevolgen invloed " +
            "impact consequences harms harmful dangers schadelijk schade dampak bahaya zararlari effets folgen auswirkungen efectos brain hersenen otak psychology " +
            "psychologie neuroscience sociology feminism feminist censorship history geschiedenis law laws legal legislation wetgeving verification " +
            "objectification dysfunction problematic invalidate invalidates breaks nullify membatalkan bozar breekt " +
            "حرام ادمان اضرار التخلص ترك گناه الله",
    )

    private val zwakkeZinnen = listOf(
        "in islam", "the islam", "de islam", "l islam", "el islam", "im islam", "dalam islam", "menurut islam", "islamic view", "islamic perspective", "في الاسلام",
    ).map(Kaal::kaal)

    /** Gewone woorden die in zulke vragen staan en zelf niets bloot geven. */
    private val neutraal = woorden(
        "islam islamic islamitisch islamitische islamique islamda islama gore muslim muslims moslim moslims halal imam sheikh shaykh " +
            "a about after all allowed already always am an and answer any are as at avoid away bad be because been before being believe between break broken " +
            "but by can cause causes come consider considered could cure day days deal definition did dating difference divorce do does doing done dr during easy " +
            "erectile even ever explained exposure fast faith feel feeling for forgive forgiven from get getting give go god good got grave guide guilt guilty " +
            "habit had happens has have he health her here him his how husband i if in induced industry internet into is it its job journal just know life like long " +
            "look looking lower major make makes man marriage married masturbation masturbating may me means men mental method methods more most movement my " +
            "near need never no not of off ok okay on one online or our out over overview own paper papers pdf permissible permitted person phone android iphone " +
            "possible pray prayer prevent prevention problem problems prohibited punishment question questions quotes really reasons reduce relationship " +
            "relationships religion results risk risks sad salah satisfaction say says scale scholar scholars school science scientific self serious shame should " +
            "signs since someone social society spouse start steps still struggle struggling students support symptoms than that the their them then theory there " +
            "these they this time tips to treatment trying type types under us use used user users using valid verse verses versus vs want was watched watching we what when " +
            "where whether which while who whom why wife will with without woman women work world would years you your yourself revenge lower induced " +
            "app apps software ask asks watches among college adults husbands wives broke regret alone stuck urge urges lust temptation desire control willpower " +
            "motivation advice story stories prophet messenger said wrong right legally country countries netherlands dutch europe health depression anxiety stress " +
            "sleep loneliness libido dopamine testosterone memory focus percentage average age rate facts numbers revenue business economy moral morality ethics " +
            "ethical philosophy correlation attitudes behavior behaviour consumption viewing intimacy trust cheating betrayal dreams dream zina " +
            "marital partner partners couple couples lowering private parts number reply forum tell parents parent wallah hellfire hell jannah dua duas akhirah " +
            "punished accepted accept sincere tahajjud fasted invalid valid nullifies broken janaba janabah impurity wash need obligatory compulsory major " +
            // Nederlands
            "app apps ga gaat bang eerlijk vertellen ouders helpt helpen hulplijn huisarts psycholoog behandeling oorzaak oorzaken symptomen ontwenning " +
            "ontwenningsverschijnselen depressie angst stress eenzaamheid erectieproblemen invalshoek wetenschap wetenschappelijk feiten percentage gemiddelde " +
            "hoeveel mensen nederlanders volwassenen dua gebed bidden bid vastend breken gebroken geldig ongeldig rein reinheid wassing grote kleine zonden " +
            "vergeving vergeeft vergeef hel paradijs huwelijksproblemen scheiden scheiding vertrouwen bedrog vreemdgaan beschermen bescherming " +
            "aan afstand al alleen alles als altijd bij blijven ben bent betekenis dagen dan dat de der deze die dit doe doen door drang een en er erg ermee " +
            "gaan geen gebruik geloof goed haar hebben heb heeft hem het hij hoe hoor huwelijk iemand ik in invloed is jaar je jezelf jou kan kijk kijken " +
            "kijkt komen kun kunnen man mannen mag masturbatie maken me meer met mezelf mij mijn mogelijk moet moeten na naar niet nederland nederlandse nog nooit nu " +
            "of om omgaan onder ons ook op over partner probleem problemen regels relatie relaties relatieproblemen slecht steeds straf studenten " +
            "tegen tijdens tips toegestaan toestaan tot uit uitleg uitspraak van vanaf vergeven verboden voor voorkomen vraag vragen vrouw vrouwen waarom waar wanneer " +
            "wat weg welke werkt wie wil worden ze zelf zijn zo zonder kwijt leren leeftijd samenleving " +
            // Frans, Duits, Spaans
            "au aux avec c ce ces comment cest dans de des d du elle en est et il je l la le les ma mari mes mon ne pas pendant peut pour pourquoi qu que quel quels qui " +
            "regarder sa se si son sur un une vous religion jugement interdit " +
            "ab alkohol am auf bei das dem den der die durch ein eine erlaubt fur gegen gucken hat hore ich im ist man mein mit nach nicht oder schauen schaut sie und " +
            "uber verboten von warum was welche wenn wie wird zu zum zur beziehung gehirn " +
            "al como con del es el en es esta la las lo los mi mis o para pecado por porque que se ser su ver y cerebro efectos prohibido " +
            // Turks, Indonesisch
            "izlemek izleme izlemeyi izleyen seyretmek mi mu midir mudur nedir nasil ne icin ile ve bir bu cok buyuk caiz namaz diyanet kitap dini var " +
            "etkisi etkileri nasıl kurtulunur kurtulurum yapmaliyim etmek etmeliyim affeder affedilir kocam karim esim evlilik izledim izliyorum abdesti abdest " +
            "suamiku istriku saya aku puasaku sah solusi doa mengapa kenapa hilang ampunan diampuni efek terhadap kesehatan mental pernikahan wudhu " +
            "adalah agama akibat apa apakah bagaimana bagi cara dalam dan dari di dengan istri suami jika kah ke ketika melihat menonton nonton menurut mengatasi " +
            "orang otak pada saat secara siang solat sholat shalat tentang untuk yang malam boleh batal besar termasuk " +
            // Geleerden en boeken
            "menk nouman ali khan zakir naik ibn baz uthaymeen uthaimin qayyim taymiyyah taymiyya albani muslim nasai dawud majah ahmad shafi hanafi maliki hanbali " +
            "nu muhammadiyah mui yaqeen seekersguidance tawaf bath bathing kaaba day judgement judgment seeing see",
    )
    private val beeld = woorden(
        "video videos film films filmpje filmpjes movie movies clip clips foto fotos photo photos picture pictures image images site sites website websites " +
            "situs filmi filmleri filme filmes فيديو فيديوهات مقاطع صور الصور فلم فيلم افلام الافلام المواقع مواقع",
    )
    private val bloot = woorden("naked nude nudity nakedness naakt naakte naaktheid bloot blote sex sexual seks seksuele telanjang ciplak nue nackt عاريات عاريه العاريه العاري عاري")

    // Alleen voor het pad van een gewone site. Daar staan namen en titels in, dus daar kan niet elk woord bekend zijn.
    private val reclame = woorden("free gratis hd 4k girl girls hot sexy download stream tube star stars watch cam cams live best amateur lesbian anal teen بنات تحميل")
    private val kind = woorden(
        "child children childs childhood kid kids minor minors underage teen teens teenage teenager teenagers preteen tween toddler toddlers baby babies infant " +
            "schoolgirl schoolgirls schoolboy schoolboys lolita loli shota jailbait young younger youngest boy boys girl girls daughter son jb cp " +
            "kind kinder kinderen kindje meisje meisjes jongen jongens jong jonge minderjarig minderjarige minderjarigen kleuter kleuters peuter peuters puber pubers " +
            "scholier scholieren tiener tieners dochter minderjahrig minderjahrige madchen junge jungen jugendliche " +
            "mineur mineure mineurs mineures fillette fillettes enfant enfants garcon adolescente adolescentes ado ados nina ninas nino ninos menor menores chica " +
            "crianca criancas menina meninas menino bambina bambine bambino bambini ragazzina minorenne cocuk cocuklar kiz liseli anak bocah remaja abg gadis " +
            "طفل طفله اطفال قاصر قاصرات مراهقات مراهقه مراهق صغيره صغار بنت ولد дети ребенок детское малолетка малолетки подросток подростки школьница девочка девочки",
    )
    private val kindTekens = listOf("儿童", "兒童", "児童", "幼女", "少女", "小学生", "未成年", "萝莉", "아동", "미성년", "เด็ก", "बच्च", "শিশু")

    private fun woorden(tekst: String) = tekst.split(' ').map(Kaal::kaal).toSet()

    private fun arabisch(t: String) = t[0].code in 0x0600..0x06FF

    private fun kinderwoord(t: String) = t in kind || t.removePrefix("ال") in kind || kindTekens.any { it in t }

    /** Elk woord moet bekend zijn. Alleen in het Arabisch niet: daar heeft een woord te veel vormen, en het gewone pornowoord is er een ander. */
    fun zoekopdrachtMag(tokens: List<String>): Boolean {
        if (tokens.any { arabisch(it) && kinderwoord(it) }) return false
        var zin = tokens.joinToString(" ", " ", " ")
        val met = sterkeZinnen.any { " $it " in zin }
        if (met) for (z in sterkeZinnen) zin = zin.replace(" $z ", " ")
        val over = zin.split(' ').filter { it.isNotEmpty() }
        val isSterk = met || over.any { it in sterk }
        if (!isSterk && over.none { it in zwak } && zwakkeZinnen.none { " $it " in zin }) return false
        return over.all { t ->
            when (t) {
                in beeld, in bloot -> isSterk
                in sterk, in zwak, in neutraal -> true
                else -> t.length == 1 || t.all(Char::isDigit) || arabisch(t) && t !in reclame
            }
        }
    }

    /** Voor het adres van één pagina. De woorden op die pagina worden daarna nog gekeurd. */
    fun padMag(tokens: List<String>): Boolean {
        if (tokens.any(::kinderwoord)) return false
        val zin = tokens.joinToString(" ", " ", " ")
        if (tokens.any { it in sterk } || sterkeZinnen.any { " $it " in zin }) return true
        return (tokens.any { it in zwak } || zwakkeZinnen.any { " $it " in zin }) && tokens.none { it in beeld || it in bloot || it in reclame }
    }
}
