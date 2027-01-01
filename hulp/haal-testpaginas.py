# gewone pagina's, ook lastige: voorlichting, medisch, artikelen over porno, islam, nieuws, winkels
import subprocess,html,re,sys,urllib.parse
from html.parser import HTMLParser
from concurrent.futures import ThreadPoolExecutor
U=[]
for l,t in {'en':['Pornography','Human sexuality','Sexual intercourse','Breast cancer','BDSM','Cockfight','Anal sex','Sex education','Prostitution','Nudity','Hentai','Japanese pornography','Masturbation','Chameleon','Main Page'],
 'nl':['Pornografie','Seksualiteit','Seksuele voorlichting','Prostitutie','Naaktheid','Borstkanker','Geslachtsgemeenschap'],'de':['Pornografie','Sexualität','Prostitution','Nacktheit'],'es':['Pornografía','Sexualidad humana','Prostitución'],
 'fr':['Pornographie','Sexualité humaine','Prostitution'],'pt':['Pornografia','Sexualidade humana'],'it':['Pornografia','Sessualità'],'tr':['Pornografi','Cinsellik'],'id':['Pornografi','Jilbab','Seksualitas manusia'],'ar':['إباحية','زواج','محارم','جماع','حجاب'],
 'fa':['پورنوگرافی','ازدواج'],'ru':['Порнография','Секс','Проституция'],'ja':['ポルノグラフィ','アダルトビデオ','人妻','性教育','メインページ'],'zh':['色情','自慰','性教育','台灣','Wikipedia:首页'],'ko':['포르노','성교육','대한민국'],'th':['สื่อลามก','ประเทศไทย'],'vi':['Khiêu dâm','Việt Nam','Giáo dục giới tính'],'hi':['अश्लीलता','भारत'],'pl':['Pornografia','Kury'],'cs':['Pornografie','Kozy']}.items():
    U+=[f'https://{l}.wikipedia.org/wiki/'+urllib.parse.quote(x.replace(' ','_')) for x in t]
U+='''https://www.nhs.uk/live-well/sexual-health/ https://www.plannedparenthood.org/learn https://www.sense.info/ https://www.thuisarts.nl/soa https://www.seksualiteit.nl/ https://www.nu.nl/ https://nos.nl/ https://www.telegraaf.nl/ https://www.ad.nl/
https://www.bbc.com/news https://www.bbc.com/arabic https://www.bbc.com/russian https://www.bbc.com/japanese https://www.bbc.com/zhongwen/trad https://www.bbc.com/korean https://www.bbc.com/vietnamese https://www.bbc.com/indonesia https://www.bbc.com/turkce https://www.bbc.com/hindi https://www.bbc.com/persian https://www.bbc.com/thai https://www.bbc.com/portuguese https://www.bbc.com/mundo
https://quran.com/ https://quran.com/2 https://sunnah.com/ https://sunnah.com/tirmidhi:1 https://sunnah.com/bukhari/67 https://sunnah.com/tirmidhi/11 https://islamqa.info/en https://islamqa.info/ar https://www.islamweb.net/ar/ https://dorar.net/ https://www.ntu.edu.tw/ https://www.hogeschoolrotterdam.nl/ https://www.udn.com/news/index https://www.yahoo.co.jp/ https://tw.yahoo.com/ https://www.naver.com/ https://www.daum.net/ https://www.ettoday.net/ https://www.dcard.tw/f https://www.hunkemoller.nl/ https://www.zalando.nl/dames-home/ https://www.shein.com/ https://www.reddit.com/ https://www.9gag.com/ https://www.dailymail.co.uk/ https://www.thesun.co.uk/ https://www.bild.de/ https://www.cosmopolitan.com/ https://www.menshealth.com/ https://www.imdb.com/ https://www.detik.com/ https://www.kompas.com/ https://www.hurriyet.com.tr/ https://www.globo.com/ https://www.uol.com.br/ https://www.marca.com/ https://www.repubblica.it/ https://lenta.ru/ https://www.mk.ru/ https://vnexpress.net/ https://www.sanook.com/ https://www.pantip.com/ https://www.sina.com.cn/ https://www.sohu.com/ https://www.163.com/ https://www.bilibili.com/ https://www.nicovideo.jp/ https://www.amazon.co.jp/ https://www.onet.pl/ https://index.hu/ https://www.farmersweekly.co.nz/ https://www.thepoultrysite.com/ https://yourbrainonporn.com/ https://fightthenewdrug.org/ https://easypeasymethod.org/'''.split()
class P(HTMLParser):
    def __init__(s): super().__init__(); s.o=[]; s.skip=0; s.b=''
    BL={'div','p','li','h1','h2','h3','h4','td','th','a','button','span','br','tr','ul','section','img','title','label','option'}
    def fl(s):
        t=' '.join(s.b.split()); s.b=''
        if t: s.o.append(t)
    def handle_starttag(s,t,a):
        if t in('script','style','noscript','svg'): s.skip+=1
        if t in s.BL: s.fl()
        for k,v in a:
            if k in('alt','aria-label') and v: s.o.append(v)
    def handle_endtag(s,t):
        if t in('script','style','noscript','svg'): s.skip=max(0,s.skip-1)
        if t in s.BL: s.fl()
    def handle_data(s,d):
        if not s.skip: s.b+=d
def f(u):
    try:
        r=subprocess.run(['curl','-sL','-m','25','--compressed','-A','Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/142 Mobile Safari/537.36',u],capture_output=True).stdout.decode('utf8','ignore')
        p=P(); p.feed(r); p.fl(); return u,p.o
    except Exception: return u,[]
with ThreadPoolExecutor(12) as x: res=list(x.map(f,U))
with open('paginas.txt','w') as o:
    for u,t in res:
        if len(t)>15: o.write('#URL '+urllib.parse.unquote(u)+'\n'+'\n'.join(y.replace('\n',' ') for y in t)+'\n')
print(len(U),sum(len(t)>15 for _,t in res))
