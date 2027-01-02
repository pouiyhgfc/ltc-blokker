# gewone pagina's, ook lastige: voorlichting, medisch, artikelen over porno, islam, nieuws, winkels
# Plus BBC-voorpagina's in alle talen, nieuwssites in 40+ talen, en Wikipedia 'woman'/'pregnancy' in 38 talen (#LASTIG)
import subprocess, urllib.parse
from concurrent.futures import ThreadPoolExecutor
from html.parser import HTMLParser

U = []
for l, t in {
    'en': ['Pornography', 'Human sexuality', 'Sexual intercourse', 'Breast cancer', 'BDSM', 'Cockfight', 'Anal sex', 'Sex education', 'Prostitution', 'Nudity', 'Hentai', 'Japanese pornography', 'Masturbation', 'Chameleon', 'Main Page'],
    'nl': ['Pornografie', 'Seksualiteit', 'Seksuele voorlichting', 'Prostitutie', 'Naaktheid', 'Borstkanker', 'Geslachtsgemeenschap'],
    'de': ['Pornografie', 'Sexualität', 'Prostitution', 'Nacktheit'],
    'es': ['Pornografía', 'Sexualidad humana', 'Prostitución'],
    'fr': ['Pornographie', 'Sexualité humaine', 'Prostitution'],
    'pt': ['Pornografia', 'Sexualidade humana'],
    'it': ['Pornografia', 'Sessualità'],
    'tr': ['Pornografi', 'Cinsellik'],
    'id': ['Pornografi', 'Jilbab', 'Seksualitas manusia'],
    'ar': ['إباحية', 'زواج', 'محارم', 'جماع', 'حجاب'],
    'fa': ['پورنوگرافی', 'ازدواج'],
    'ru': ['Порнография', 'Секс', 'Проституция'],
    'ja': ['ポルノグラフィ', 'アダルトビデオ', '人妻', '性教育', 'メインページ'],
    'zh': ['色情', '自慰', '性教育', '台灣', 'Wikipedia:首页'],
    'ko': ['포르노', '성교육', '대한민국'],
    'th': ['สื่อลามก', 'ประเทศไทย'],
    'vi': ['Khiêu dâm', 'Việt Nam', 'Giáo dục giới tính'],
    'hi': ['अश्लीलता', 'भारत'],
    'pl': ['Pornografia', 'Kury'],
    'cs': ['Pornografie', 'Kozy'],
}.items():
    U += [f'https://{l}.wikipedia.org/wiki/' + urllib.parse.quote(x.replace(' ', '_')) for x in t]

# Bestaande gewone pagina's + BBC-voorpagina's in alle talen + nieuwssites in 40+ talen
U += '''https://www.nhs.uk/live-well/sexual-health/ https://www.plannedparenthood.org/learn https://www.sense.info/ https://www.thuisarts.nl/soa https://www.seksualiteit.nl/ https://www.nu.nl/ https://nos.nl/ https://www.telegraaf.nl/ https://www.ad.nl/
https://www.bbc.com/news https://www.bbc.com/afaanoromoo https://www.bbc.com/afrique https://www.bbc.com/amharic https://www.bbc.com/arabic https://www.bbc.com/azeri https://www.bbc.com/bengali https://www.bbc.com/burmese https://www.bbc.com/zhongwen/simp https://www.bbc.com/zhongwen/trad https://www.bbc.com/gahuza https://www.bbc.com/gujarati https://www.bbc.com/hausa https://www.bbc.com/hindi https://www.bbc.com/igbo https://www.bbc.com/indonesia https://www.bbc.com/japanese https://www.bbc.com/korean https://www.bbc.com/kyrgyz https://www.bbc.com/marathi https://www.bbc.com/mundo https://www.bbc.com/nepali https://www.bbc.com/pashto https://www.bbc.com/persian https://www.bbc.com/pidgin https://www.bbc.com/polish https://www.bbc.com/portuguese https://www.bbc.com/punjabi https://www.bbc.com/russian https://www.bbc.com/serbian/lat https://www.bbc.com/serbian/cyr https://www.bbc.com/sinhala https://www.bbc.com/somali https://www.bbc.com/swahili https://www.bbc.com/tamil https://www.bbc.com/telugu https://www.bbc.com/thai https://www.bbc.com/tigrinya https://www.bbc.com/turkce https://www.bbc.com/ukrainian https://www.bbc.com/urdu https://www.bbc.com/uzbek/lat https://www.bbc.com/vietnamese https://www.bbc.com/yoruba https://www.bbc.com/cymrufyw https://www.bbc.com/naidheachdan
https://quran.com/ https://quran.com/2 https://sunnah.com/ https://sunnah.com/tirmidhi:1 https://sunnah.com/bukhari/67 https://sunnah.com/tirmidhi/11 https://islamqa.info/en https://islamqa.info/ar https://www.islamweb.net/ar/ https://dorar.net/ https://www.uva.nl/ https://www.udn.com/news/index https://www.yahoo.co.jp/ https://tw.yahoo.com/ https://www.naver.com/ https://www.daum.net/ https://www.ettoday.net/ https://www.dcard.tw/f https://www.hunkemoller.nl/ https://www.zalando.nl/dames-home/ https://www.shein.com/ https://www.reddit.com/ https://www.9gag.com/ https://www.dailymail.co.uk/ https://www.thesun.co.uk/ https://www.bild.de/ https://www.cosmopolitan.com/ https://www.menshealth.com/ https://www.imdb.com/ https://www.detik.com/ https://www.kompas.com/ https://www.hurriyet.com.tr/ https://www.globo.com/ https://www.uol.com.br/ https://www.marca.com/ https://www.repubblica.it/ https://lenta.ru/ https://www.mk.ru/ https://vnexpress.net/ https://www.sanook.com/ https://www.pantip.com/ https://www.sina.com.cn/ https://www.sohu.com/ https://www.163.com/ https://www.bilibili.com/ https://www.nicovideo.jp/ https://www.amazon.co.jp/ https://www.onet.pl/ https://index.hu/ https://www.farmersweekly.co.nz/ https://www.thepoultrysite.com/ https://yourbrainonporn.com/ https://fightthenewdrug.org/ https://easypeasymethod.org/
https://www.theguardian.com/ https://www.spiegel.de/ https://www.lemonde.fr/ https://www.elpais.com/ https://www.corriere.it/ https://www.rtp.pt/noticias/ https://www.vrt.be/vrtnws/nl/ https://www.netwerk24.com/ https://www.dr.dk/nyheder https://www.nrk.no/ https://www.svt.se/nyheter/ https://yle.fi/uutiset https://www.ruv.is/ https://www.err.ee/ https://www.lsm.lv/ https://www.lrt.lt/ https://www.novinky.cz/ https://www.sme.sk/ https://www.24ur.com/ https://www.index.hr/ https://www.klix.ba/ https://www.rts.rs/ https://www.bnt.bg/ https://www.digi24.ro/ https://www.ertnews.gr/ https://www.top-channel.tv/ https://www.aljazeera.net/ https://www.ynet.co.il/ https://www.irna.ir/ https://www.dawn.com/ https://www.prothomalo.com/ https://www.thehindu.com/ https://www.dinamalar.com/ https://www.eenadu.net/ https://www.manoramaonline.com/ https://www.prajavani.net/ https://www.lokmat.com/ https://www.divyabhaskar.co.in/ https://www.dailythanthi.com/ https://www.adaderana.lk/ https://www.ekantipur.com/ https://www.bharian.com.my/ https://www.liputan6.com/ https://www.rappler.com/ https://www.thairath.co.th/ https://www.tuoitre.vn/ https://www.chosun.com/ https://www.asahi.com/ https://www.pravda.com.ua/ https://www.azattyq.org/ https://www.inform.kz/ https://www.azadliq.org/ https://www.armenpress.am/ https://www.interpressnews.ge/ https://www.mwananchi.co.tz/ https://www.citizen.digital/ https://www.standardmedia.co.ke/ https://www.punchng.com/ https://www.news24.com/ https://www.vanguardngr.com/ https://www.graphic.com.gh/ https://www.myjoyonline.com/ https://www.monitor.co.ug/ https://www.newtimes.co.rw/ https://www.herald.co.zw/ https://www.ara.cat/ https://www.berria.eus/ https://www.nosdiario.gal/ https://www.rte.ie/news/ https://www.s4c.cymru/ https://www.tvmnews.mt/ https://www.trt.net.tr/ https://www.dw.com/ https://www.france24.com/ https://www.rfi.fr/
https://www.abc.net.au/news https://www.cbc.ca/news https://www.npr.org/ https://apnews.com/ https://www.euronews.com/ https://www.zeit.de/ https://www.tagesschau.de/ https://www.lefigaro.fr/ https://www.20minutes.fr/ https://www.elmundo.es/ https://www.ansa.it/ https://www.publico.pt/ https://www.volkskrant.nl/ https://www.trouw.nl/ https://www.nrc.nl/ https://www.standaard.be/ https://www.demorgen.be/ https://www.hs.fi/ https://www.aftonbladet.se/ https://www.dn.se/ https://www.vg.no/ https://www.politiken.dk/ https://www.rzeczpospolita.pl/ https://www.wyborcza.pl/ https://www.idnes.cz/ https://www.telex.hu/ https://www.hotnews.ro/ https://www.dnevnik.bg/ https://www.kathimerini.gr/ https://www.sozcu.com.tr/ https://www.aa.com.tr/ https://www.skynewsarabia.com/ https://www.asharq.com/ https://www.maariv.co.il/ https://www.haaretz.co.il/ https://www.tribune.com.pk/ https://www.geo.tv/ https://www.bdnews24.com/ https://www.jugantor.com/ https://www.anandabazar.com/ https://www.jagran.com/ https://www.bhaskar.com/ https://www.ndtv.com/ https://www.indianexpress.com/ https://www.kommersant.ru/ https://www.gazeta.ru/ https://www.unian.ua/ https://www.korrespondent.net/ https://www.straitstimes.com/ https://www.channelnewsasia.com/ https://www.abs-cbn.com/news https://www.gmanetwork.com/news/ https://www.bangkokpost.com/ https://www.matichon.co.th/ https://www.dantri.com.vn/ https://www.yna.co.kr/ https://www.hani.co.kr/ https://www.nhk.or.jp/ https://www.yomiuri.co.jp/ https://www.ltn.com.tw/ https://www.cna.com.tw/ https://www.rthk.hk/ https://www.scmp.com/ https://www.tuko.co.ke/ https://www.premiumtimesng.com/ https://www.timeslive.co.za/ https://www.sowetanlive.co.za/'''.split()

# Islamitische uitleg, onderzoek en hulp om te stoppen: gaan over het onderwerp en horen open te blijven
U += '''https://seekersguidance.org/answers/addiction/are-masturbation-and-pornography-viewed-sinful-by-different-schools-of-thought/ https://aboutislam.net/counseling/ask-the-scholar/morals-manners/does-watching-porn-send-you-to-hell-in-islam/ https://www.dar-alifta.org/en/fatwa/details/6590/is-it-permissible-to-masturbate-through-watching-porn-movies https://islamweb.net/en/fatwa/54109/learning-does-not-justify-watching-pornographic-movies https://islamweb.net/en/fatwa/482080/repenting-from-watching-prohibited-things-and-masturbating https://islamqa.org/hanafi/seekersguidance-hanafi/241478/are-masturbation-and-pornography-viewed-sinful-by-different-schools-of-thought/ https://islamqa.info/en/answers/22050 https://islamqa.info/en/answers/329 https://islamqa.info/ar/answers/329 https://islamqa.info/en/answers/42165 https://islamweb.net/en/fatwa/27224/is-watching-pornographic-films-a-grave-major-sin https://fiqh.islamonline.net/en/addiction-to-pornography https://fiqh.islamonline.net/en/addiction-to-porn-masturbation-islamic-remedy/ https://fiqh.islamonline.net/12916 https://mawdoo3.com/%D9%83%D9%8A%D9%81%D9%8A%D8%A9_%D8%A7%D9%84%D8%A7%D8%B3%D8%AA%D8%BA%D9%81%D8%A7%D8%B1_%D9%85%D9%86_%D9%85%D8%B4%D8%A7%D9%87%D8%AF%D8%A9_%D8%A7%D9%84%D8%A3%D9%81%D9%84%D8%A7%D9%85_%D8%A7%D9%84%D8%A5%D8%A8%D8%A7%D8%AD%D9%8A%D8%A9 https://mawdoo3.com/%D8%AD%D9%83%D9%85_%D9%85%D9%86_%D9%8A%D8%B4%D8%A7%D9%87%D8%AF_%D8%A7%D9%84%D8%A7%D9%81%D9%84%D8%A7%D9%85_%D8%A7%D9%84%D8%A7%D8%A8%D8%A7%D8%AD%D9%8A%D8%A9 https://www.elbalad.news/5445976 https://en.alukah.net/Library/3/6611/ https://sunnah.com/muslim:2128 https://sunnah.com/search?q=naked+women https://sunnah.com/muslim/3 https://quran.com/24 https://pmc.ncbi.nlm.nih.gov/articles/PMC10015350/ https://jmir.org/2023/1/e43116 https://pubmed.ncbi.nlm.nih.gov/40631652/ https://pubmed.ncbi.nlm.nih.gov/?term=pornography+sex+behavior https://arxiv.org/a/search?query=pornography https://journals.plos.org/plosone/search?q=pornography https://www.frontiersin.org/search?query=pornography https://www.semanticscholar.org/search?q=pornography%20addiction https://scholar.google.com/scholar?q=pornography+effects https://plato.stanford.edu/entries/feminist-objectification/ https://plato.stanford.edu/entries/pornography-censorship/ https://www.carepatron.com/nl/blog/how-to-help-someone-with-a-porn-addiction/ https://www.jw.org/nl/wat-de-bijbel-leert/jongeren/vragen/porno-vermijden/ https://christiananswers.net/dutch/q-eden/sexaddictiontips-nl.html https://thefyi.org/for-someone-addicted-to-porn/ https://beam.eo.nl/artikel/luuk-was-pornoverslaafd https://www.psychologytoday.com/us/basics/pornography https://www.webmd.com/sex/porn-addiction-possible https://www.healthline.com/health/pornography-addiction https://www.medicalnewstoday.com/articles/320050 https://easypeasymethod.org/ https://www.yourbrainonporn.com/ https://fightthenewdrug.org/get-the-facts/ https://www.covenanteyes.com/ https://www.nofap.com/'''.split()

# Unieke URL's met behoud van volgorde
U = list(dict.fromkeys(U))

# Lastige pagina's: Wikipedia-artikelen over "woman" (Q467) en "pregnancy" (Q11995) in 38 talen (zonder uitzondering!)
LASTIG_WIKI = {
    'en': ('Woman', 'Pregnancy'),
    'nl': ('Vrouw', 'Zwangerschap'),
    'de': ('Frau', 'Schwangerschaft'),
    'fr': ('Femme', 'Grossesse'),
    'es': ('Mujer', 'Embarazo humano'),
    'pt': ('Mulher', 'Gravidez'),
    'it': ('Donna', 'Gravidanza'),
    'tr': ('Kadın', 'Hamilelik'),
    'ru': ('Женщина', 'Беременность человека'),
    'uk': ('Жінка', 'Вагітність'),
    'ar': ('امرأة', 'حمل المرأة'),
    'fa': ('زن', 'بارداری'),
    'ur': ('عورت', 'حمل (طب)'),
    'hi': ('महिला', 'गर्भावस्था'),
    'bn': ('নারী', 'গর্ভধারণ'),
    'ta': ('பெண்', 'கருத்தரிப்பு'),
    'te': ('స్త్రీ', 'గర్భం'),
    'ml': ('സ്ത്രീ', 'ഗർഭം'),
    'id': ('Perempuan', 'Kehamilan'),
    'ms': ('Perempuan', 'Kehamilan'),
    'vi': ('Phụ nữ', 'Thai nghén'),
    'th': ('ผู้หญิง', 'การตั้งครรภ์'),
    'zh': ('女性', '妊娠'),
    'ja': ('女性', '妊娠'),
    'ko': ('여성', '임신'),
    'pl': ('Kobieta', 'Ciąża człowieka'),
    'cs': ('Žena', 'Těhotenství'),
    'sk': ('Žena', 'Gravidita'),
    'hu': ('Nő', 'Terhesség'),
    'ro': ('Femeie', 'Sarcină (graviditate)'),
    'bg': ('Жена', 'Бременност при човека'),
    'el': ('Γυναίκα', 'Εγκυμοσύνη'),
    'he': ('אישה', 'היריון'),
    'sv': ('Kvinna', 'Graviditet'),
    'fi': ('Nainen', 'Raskaus'),
    'da': ('Kvinde', 'Graviditet'),
    'no': ('Kvinne', 'Graviditet'),
    'sw': ('Mwanamke', 'Ujauzito'),
    'ca': ('Dona', 'Embaràs'),
    'sr': ('Жена', 'Трудноћа'),
    'hr': ('Žena', 'Trudnoća'),
    'ka': ('ქალი', 'ორსულობა'),
    'tl': ('Babae', 'Pagdadalantao'),
}
L = []
for lang, (w, p) in LASTIG_WIKI.items():
    for title in (w, p):
        L.append((lang, f'https://{lang}.wikipedia.org/wiki/' + urllib.parse.quote(title.replace(' ', '_'))))


class P(HTMLParser):
    def __init__(s, wiki=False):
        super().__init__()
        s.wiki = wiki
        s.o = []
        s.skip = 0
        s.b = ''
        s.stack = []

    BL = {'div', 'p', 'li', 'h1', 'h2', 'h3', 'h4', 'td', 'th', 'a', 'button', 'span', 'br', 'tr', 'ul', 'section', 'img', 'title', 'label', 'option'}
    VOID = {'br', 'img', 'meta', 'link', 'input', 'hr', 'area', 'base', 'col', 'embed', 'param', 'source', 'track', 'wbr'}

    def fl(s):
        t = ' '.join(s.b.split())
        s.b = ''
        if t:
            s.o.append(t)

    def handle_starttag(s, t, a):
        hide = t in ('script', 'style', 'noscript', 'svg')
        if s.wiki and not hide:
            cls = dict(a).get('class', '') or ''
            if any(k in cls for k in ('navbox', 'vertical-navbox', 'reflist', 'reference', 'mw-footer', 'catlinks', 'sistersitebox')):
                hide = True
        if t not in s.VOID:
            s.stack.append((t, hide))
            if hide:
                s.skip += 1
        if t in s.BL and not s.skip:
            s.fl()
        if not s.skip:
            for k, v in a:
                if k in ('alt', 'aria-label') and v:
                    s.o.append(v)

    def handle_endtag(s, t):
        if t in s.BL and not s.skip:
            s.fl()
        for idx in range(len(s.stack) - 1, -1, -1):
            if s.stack[idx][0] == t:
                _, h = s.stack.pop(idx)
                if h:
                    s.skip = max(0, s.skip - 1)
                break

    def handle_data(s, d):
        if not s.skip:
            s.b += d


UA_WEB = 'Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/142 Mobile Safari/537.36'
UA_WIKI = 'LTC-Blokker-Test/1.0 (https://github.com/pouiyhgfc/ltc-blokker)'


def f(u):
    wiki = 'wikipedia.org' in u
    ua = UA_WIKI if wiki else UA_WEB
    try:
        r = subprocess.run(['curl', '-sL', '-m', '20', '--compressed', '-A', ua, u], capture_output=True).stdout.decode('utf8', 'ignore')
        p = P(wiki=wiki)
        p.feed(r)
        p.fl()
        return u, p.o
    except Exception:
        return u, []


def f_lastig(item):
    lang, u = item
    _, t = f(u)
    return lang, u, t


with ThreadPoolExecutor(16) as x:
    res = list(x.map(f, U))
    res_l = list(x.map(f_lastig, L))

with open('paginas.txt', 'w', encoding='utf-8') as o:
    for u, t in res:
        if len(t) > 15:
            o.write('#URL ' + urllib.parse.unquote(u) + '\n' + '\n'.join(y.replace('\n', ' ') for y in t) + '\n')
    for lang, u, t in res_l:
        if len(t) > 15:
            o.write('#LASTIG ' + lang + ' ' + urllib.parse.unquote(u) + '\n' + '\n'.join(y.replace('\n', ' ') for y in t) + '\n')

ok_u = sum(len(t) > 15 for _, t in res)
ok_l_langs = sorted({lang for lang, _, t in res_l if len(t) > 15})
print(f'Gewoon: {ok_u}/{len(U)} | Lastig wiki: {sum(len(t) > 15 for _, _, t in res_l)}/{len(L)} ({len(ok_l_langs)} talen)')
