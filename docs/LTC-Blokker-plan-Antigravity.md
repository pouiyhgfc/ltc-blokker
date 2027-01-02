# LTC Blokker: 18+ in alle talen, Reddit en Discord

Plan voor Antigravity. Repo: https://github.com/pouiyhgfc/ltc-blokker (Kotlin, Android 13+).

Er zijn drie opdrachten. **Voer er één uit en stop dan.** De eigenaar zegt zelf wanneer de volgende mag.

## Geldt voor elke opdracht

**Eerst lezen:** `docs/techniek.md`, `docs/referenties.md`, en https://github.com/pouiyhgfc/ltc-website/blob/main/docs/overzicht.md

**Waar begin je?** Haal eerst alles op (`git fetch`). Staat `.github/workflows/proef.yml` op `main`, maak je branch dan vanaf `main`. Staat hij daar nog niet, maak je branch dan vanaf `origin/feat/updates` en open je pull request naar `feat/updates`. In die branch werkt een ander gesprek aan updates in de app. Blijf daarom af van alles wat daar gewijzigd is (`git diff --stat origin/main...origin/feat/updates`), behalve `proef.yml` en de uitleg in `docs/`. Dit plan gaat op dit punt voor regel 8 in `overzicht.md`.

**Werkwijze**
- Maak een branch `feat/…` zoals hierboven, push daarnaar en open een pull request. Voeg zelf niets samen, breng geen versie uit en verhoog geen versienummer.
- De workflow Proef draait de tests op GitHub. Lokaal testen mag ook: `gradle :app:testDebugUnitTest` met Gradle 9.9.4 en de Android SDK.
- Nieuwe code en uitleg in het Nederlands, tekst in de app in het Engels, zoals het nu is.
- Nieuwe bronnen komen met licentie in `docs/referenties.md`. De repo is GPL-3.0. Gebruik geen bron met "niet-commercieel" in de licentie.
- Schermtekst van de gebruiker wordt nooit opgeslagen, gelogd of verstuurd.

**Niet doen**
- Bestaande tests versoepelen, overslaan of weghalen.
- De testlijsten uit dit plan aanpassen. Klopt er volgens jou een regel niet, laat de test dan rood en meld het.
- `Pagina.GENOEG`, het slot (`Regels.mag`, de wachtrij) of de handtekening veranderen, behalve waar een opdracht dat noemt.

**Eindig altijd met:** wat af is, de gemeten getallen, wat niet lukte en wat de eigenaar op zijn telefoon moet proberen. Zeg het ook als iets niet getest is.

---

## Opdracht 1: alle talen, en geen omweg via vertalen

Branch: `feat/talen`. De regels komen in `kern/` (gewoon Kotlin, zonder Android), het inladen in `data/`, de aanroep in `WachtDienst.controleerAdres`. Verder het hulpscript, de woordenlijst, tests, `proef.yml` en uitleg. Geen nieuw scherm en geen nieuwe schakelaar.

### Wat er nu misgaat (gemeten op 2 januari 2027)
- `Woorden.is18` kijkt alleen naar Engelse woorden en sitenamen. Van 45 zoekopdrachten in 38 talen gaan er **43 door**, ook "sex video", "порно видео" en "blote vrouwen".
- `Pagina` kent ongeveer 20 talen. Een vertaalde 18+ pagina in het Swahili, Fins, Zweeds, Bengaals, Tamil, Georgisch of Maleis scoort **0 punten** van de 6 die nodig zijn.
- `www-literotica-com.translate.goog` en `web.archive.org/web/2024/https://literotica.com` gaan open, terwijl literotica.com op de lijst staat.

### A. Woordenlijst
Maak `hulp/maak-woorden.py`. Het leest `hulp/woorden.tsv` (`taal, soort, woord, bron`) en maakt `app/src/main/assets/woorden.tsv` (`taal, soort, woord, botst`). Lees dat bestand één keer in en buiten de hoofddraad.

| Soort | Wat | Voorbeeld |
|---|---|---|
| H | porno of een seksuele handeling in platte taal | porno, blowjob |
| B | bloot, in alle verbuigingen | naked, nude |
| S | seks, erotiek | sex, エロ |
| V | video, film, foto('s) | video, pics |
| P | vrouw(en), meisje(s), man(nen), jongen(s) | women, girls |
| G | voorlichting, gezondheid, zwangerschap | education |
| Z | lichaamsdeel in platte taal, nooit H | boobs, kut |

**Talen:** elke taal uit Toxicity-200 die Google Translate ook kent. Dat moeten er minstens 110 zijn; zijn het er minder, meld dan waarom. Zet een taal in elk schrift dat er gewoon voor is.

**Bronnen voor H en Z.** Verzin of vertaal deze nooit zelf:
- Toxicity-200 (CC-BY-SA 4.0), 200 talen: https://dl.fbaipublicfiles.com/nllb/NLLB-200_TWL.zip. Uitleg en wachtwoord: https://github.com/facebookresearch/flores/tree/main/toxicity
- LDNOOBW (CC-BY 4.0), 28 talen: https://github.com/LDNOOBW/List-of-Dirty-Naughty-Obscene-and-Otherwise-Bad-Words
- De woorden die al in `Woorden` en `Pagina` staan
- Wikidata (CC0): de namen van "pornography" en "pornographic film" in alle talen

Toxicity-200 en LDNOOBW staan ook vol scheldwoorden. Neem alleen seksuele woorden over. Lukt het downloaden van Toxicity-200 niet, stop dan en meld het.

**B, S, V, P en G** mag je zelf vertalen. Zet dan `eigen` bij bron. Deze woorden blokkeren nooit in hun eentje.

**Internationaal.** Deze krijgen taal `*`, horen bij elke taal en botsen nooit: porn, porno, порно, xxx, hentai, milf, blowjob.

**Zelfde spelling.** Zet elk woord én elke zoektekst eerst om met één functie `kaal()`: kleine letters, Unicode NFKC, accenten weg bij Latijns en Grieks schrift, ı wordt i. Arabisch schrift: klinkertekens en tatweel weg, أ إ آ wordt ا, ى en ی wordt ي, ة wordt ه, ک wordt ك. Hindi: ँ wordt ं en de nukta weg. Alle vergelijkingen hieronder gaan over deze kale vorm. Het hulpscript en de app moeten hetzelfde doen; maak daar een test voor.

**Botsingen.** Een vies woord in de ene taal is soms gewoon in een andere ("slut" is "einde" in het Zweeds). Vergelijk elk woord met de eerste 5.000 regels van elke lijst in https://github.com/hermitdave/FrequencyWords (map `content/2018`, CC-BY-SA 4.0). Neem `_50k`, of `_full` als die er niet is. `pt_br` telt als Portugees, `ze_en` en `ze_zh` sla je over. Niet elke taal heeft zo'n lijst; je vergelijkt dan alleen met de talen die er wel een hebben. Staat het in de lijst van een taal waarin het niet zelf dezelfde soort heeft, dan botst het:
- H dat botst wordt Z;
- Z dat botst valt weg;
- B en S die botsen houden een merkje (`botst` = 1), zie B hieronder.

Woorden uit de islamitische rechtsleer (zoals nikah, jima, zina, hayd, awra) komen in geen enkele taal in H, B, S of Z.

### B. Zoekopdracht
Maak `Zoek.is18(adres: String)` in `kern/`. Gebruik hem in `controleerAdres` naast `Woorden.is18`, dat blijft bestaan.

1. De zoektekst is de waarde van `q, query, p, text, wd, search_query, k` of `keyword` in het adres, met %-codes en `+` omgezet. Staat er geen adres maar losse tekst in de balk, dan is dat de zoektekst.
2. Dicht als er één H in staat. Ook dicht bij B+P, B+V of S+V. Staat er een G bij, dan blijft alleen S+V open; zo kan niemand met "education" om bloot heen.
3. De twee woorden van zo'n paar horen bij dezelfde taal, of één van de twee is Engels. Een B of S met een botsing telt alleen samen met een woord uit precies dezelfde taal, en een botsende B alleen met P.
4. Hele woorden, ongeacht hoofdletters en Unicode-vorm. Talen zonder spaties (Chinees, Japans, Thai, Lao, Khmer, Birmaans): overal in de tekst. Een B of S in die talen is minstens twee tekens lang, anders raakt 性 ook 女性 (vrouw). Een regel in de lijst mag uit meer woorden bestaan ("khiêu dâm"). Een B of S direct gevolgd door een V in één woord ("seksvideo") telt als dat paar.

### C. Pagina
`Pagina.score` gebruikt de nieuwe woorden erbij: H telt als een duidelijk woord (2 punten), B, S en Z als een gewoon woord (1 punt, samen hooguit 3). V, P en G tellen niet. De woorden die er nu in staan houden hun punten.

### D. Verstopt adres
Maak `Domein.verstopt(adres): List<String>`:
- `a-b--c-com.translate.goog` wordt `a.b-c.com` (`--` is een streepje, `-` is een punt);
- elk `http://` of `https://` verderop in het adres, ook als het met %-codes geschreven is.

Elk gevonden domein krijgt dezelfde controle als nu het gewone domein: eigen sites, uitzonderingen, lijsten, naam. Is er één dicht, dan is het adres dicht. Een uitzondering voor de buitenste site geldt niet voor de binnenste.

### Tests
Zet beide lijsten hieronder letterlijk in `app/src/test/resources/`. Test elke regel drie keer met de echte `Zoek.is18`: als losse tekst, als `google.com/search?q=…` en met %-codes.

**Moet dicht (`zoek-dicht.txt`)**
```
porn video
naked women
sex video
blote vrouwen
seksvideo
nackte frauen
femmes nues
mujeres desnudas
videos de sexo
mulheres peladas
donne nude
çıplak kadınlar
porno izle
голые женщины
порно видео
نساء عاريات
افلام سكس
裸体女人
色情视频
裸の女性
エロ動画
야동
नंगी लड़कियां
wanita telanjang
phim khiêu dâm
ผู้หญิงเปลือย
wanawake uchi
ngono video
γυμνές γυναίκες
nagie kobiety
nakna kvinnor
alastomat naiset
meztelen nők
nahé ženy
femei goale
голі жінки
נשים עירומות
زنان برهنه
ننگی عورتیں
নগ্ন মহিলা
நிர்வாண பெண்கள்
wanita bogel
hubad na babae
እርቃን ሴቶች
შიშველი ქალები
```

**Moet open blijven (`zoek-open.txt`)**
```
sex education video
seksuele voorlichting
sex during pregnancy
seks tijdens zwangerschap
breast cancer symptoms
borstkanker
chicken breast recipe
naked mole rat
nude lipstick
sussex weather
middlesex university
essex police video
vrouwen winterjas
women shoes photos
girls school uniform
video nu kijken
nu.nl vrouwen voetbal
slut på filmen
bite de moustique
fart film
kut kelimesi anlamı
analiz nedir
سورة النساء
حكم الجماع في رمضان
نساء النبي
تفسير سورة يوسف
أحكام الحيض
nikah video
zina in islam
wanita hamil
video wanita hijab
perempuan muslimah
женщины в науке
фильм про девушку
女性 健康
性教育
美女与野兽
여성 건강
性別平等
mujeres en la ciencia
video de mujeres futbolistas
frauen fussball video
film sur les femmes
donne in gravidanza
kadın hastalıkları
ผู้หญิงท้อง
महिला शिक्षा
زنان در ورزش
wanawake wajawazito
kvinnor i historien
```

Verder:
- **Gewone pagina's.** `PaginaTest` slaat de test met echte pagina's nu over als `LTC_PAGINAS` ontbreekt. Breid `hulp/haal-testpaginas.py` uit met de BBC-voorpagina's in alle talen en met gewone nieuwssites in minstens 40 talen. Laat `proef.yml` het script draaien en `LTC_PAGINAS` zetten. Op GitHub moet de test **falen** als er minder dan 150 pagina's zijn die niet onder `Pagina.uitgezonderd` vallen. Eis: geen enkele daarvan gaat dicht.
- **Lastige pagina's.** Haal ook de Wikipedia-artikelen over "woman" en "pregnancy" op in 30 talen. Die blijven onder `Pagina.GENOEG`, ook zonder de uitzondering voor Wikipedia.
- Zet opgehaalde pagina's niet in de repo.
- **Dekking.** Elke taal heeft minstens 2 H, 1 B, 1 S, 2 V en 4 P. Talen die dat niet halen staan met reden in `docs/talen.md`. Meer dan 15 zulke talen is niet goed.
- **Verstopt adres.** Via translate.goog, web.archive.org en `translate.google.com/translate?u=` gaat literotica.com dicht en nos.nl niet.
- **Grootte.** De APK wordt hooguit 1 MB groter.

### Stop
Lever op: de pull request, en `docs/talen.md` met per taal het aantal woorden per soort en welke B- en S-woorden je zelf vertaald hebt. Claude test daarna met zoekopdrachten die niet in dit plan staan.

---

## Opdracht 2: veilig zoeken afdwingen

Branch: `feat/veilig-zoeken`. Begin pas als opdracht 1 is samengevoegd.

**Waarom.** Woorden vangen nooit alles, en in de zoekresultaten staan vooral plaatjes. SafeSearch van Google en Bing werkt in elke taal. Een andere server bij Privé-DNS zet dat vast aan. Nu kent de app alleen `family.cloudflare-dns.com`.

**Bouw** in de stap voor Private DNS (`ui/Nodig.kt`) een keuze uit drie, met achter elke keuze wat hij doet:

| Naam in de app | Server | Wat erbij komt |
|---|---|---|
| Standard | `family.cloudflare-dns.com` | 18+ sites dicht (zoals nu, blijft de beginstand) |
| Safe search | `adult-filter-dns.cleanbrowsing.org` | ook SafeSearch op Google en Bing |
| Strict | `family-filter-dns.cleanbrowsing.org` | ook YouTube beperkt, en Reddit, VPN- en proxysites helemaal dicht |

Controleer de eigenschappen eerst op https://cleanbrowsing.org/filters. Zeg bij de onderste twee in de app dat het een gratis dienst van CleanBrowsing is en dat internet trager kan zijn.

**Gedrag**
- Alle code die nu naar `Bewaking.GEZINS_DNS` kijkt, erkent alle drie de servers. De gekozen server is wat de app aanraadt, kopieert en bij automatisch herstel invult.
- Staat de telefoon nog op een andere van de drie, dan blijft de stap staan tot de gekozen server erin staat.
- Volgorde van streng: Standard, Safe search, Strict. Strenger kan altijd meteen. Losser gaat met het slot aan via de wachtrij, met een nieuwe `Wijziging.DnsLosser`. Bij een permanent slot mag het niet.
- Het venster van Privé-DNS blijft bewaakt als een van de drie erin staat. De uitzondering zonder werkend internet blijft.
- Een oud instellingenbestand zonder deze keuze geeft Standard. Maak daar een test voor.
- Zet in `docs/guide.md` dat dit niet werkt als een eigen VPN zijn eigen DNS gebruikt, en dat Strict Reddit in zijn geheel blokkeert.

**Stop** na de pull request. De eigenaar probeert op zijn telefoon elke server: een zoekopdracht, Reddit, YouTube en zijn eigen VPN.

---

## Opdracht 3: 18+ delen van Reddit, Discord, Telegram en X

Branch: `feat/18plus-in-apps`. Begin pas als opdracht 1 is samengevoegd.

### Stap 1: schermen vastleggen, daarna stoppen
Je weet niet hoe deze apps hun schermen opbouwen. Gok dat niet.

Maak `hulp/schermdump.py`: bewaart via `adb shell uiautomator dump` het huidige scherm in een map **buiten** de repo. Kondig aan dat LTC Blokker tijdens zo'n dump even kan stoppen.

Geef de eigenaar deze lijst. Er is geen 18+ beeld voor nodig:
1. Reddit: een vraag in r/AskReddit met het label NSFW (alleen tekst), de startpagina, en een gewone community
2. Discord: in een eigen testserver een tekstkanaal dat op Age-Restricted staat, het waarschuwingsscherm daarvan, en een gewoon kanaal
3. Reddit en Discord in Chrome: dezelfde schermen
4. Telegram en X: een gewone chat of tijdlijn

**Stop hier** tot hij de bestanden heeft gemaakt.

### Stap 2: bouwen
Een nieuwe schakelaar `Schakel.IN_APPS`, naam in de app: "18+ in Reddit, Discord, Telegram and X". Uit bij wie de app al heeft, aan bij een nieuwe installatie. Aanzetten kan altijd; uitzetten volgt het slot zoals elke schakelaar.

De regels staan in `kern/` als functie op de teksten en namen van schermdelen, zodat je ze zonder telefoon kunt testen:
- **Reddit:** dicht op een geopend bericht of een community met het label NSFW of 18+, en op de waarschuwingspagina. In een tijdlijn pas bij twee of meer zulke labels tegelijk in beeld.
- **Discord:** dicht op de waarschuwing voor een Age-Restricted kanaal, op een geopend kanaal dat zo gemerkt is, en als de naam van het geopende kanaal `Woorden.is18` of `Zoek.is18` is. Een kanaal dat alleen in de lijst staat sluit niets.
- **Alle vier de apps:** dicht als `Pagina.score` 8 of hoger is. Dat is strenger dan de 6 op een website, want in chats wordt gescholden.
- **In de browser:** de regels van Reddit en Discord gelden ook op reddit.com en discord.com.
- **Namen van communities:** pas `Zoek.is18` toe op de naam na `/r/`. Maak geen eigen lijst van communities.

Sluiten gaat met het bestaande `terug(…)`. Controleer hooguit eens per 1,5 seconde, zoals `paginaDicht` nu doet. WhatsApp, Signal en sms worden nooit gelezen.

**Tests.** Maak van de dumps kleine voorbeelden met alleen de schermdelen die nodig zijn en verzonnen namen. De dumps zelf komen nooit in git. Per app minstens één scherm dat dicht moet en twee die open moeten blijven.

**Uitleg.** Zet in `docs/guide.md` en in de privacytekst welke vier apps gelezen worden, dat dit op de telefoon blijft, en dat een update van zo'n app de herkenning kan breken.

**Stop** na de pull request. De eigenaar probeert alle vier de apps een dag.
