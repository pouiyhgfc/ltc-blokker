# Talen in LTC Blokker

Zo herkent de blokker 18+ zoekopdrachten en pagina's in 151 talen. De lijst staat in `hulp/woorden.tsv`; `hulp/maak-woorden.py` maakt daar `app/src/main/assets/woorden.tsv` van (4720 regels).

- **Per soort:** H 744, B 490, S 467, V 838, P 1085, G 829, Z 267.
- **H en Z** komen uit Toxicity-200, LDNOOBW, Wikidata en de eerdere lijsten van de app. Ze zijn nooit zelf bedacht.
- **B, S, V, P en G** zijn deels zelf vertaald (`eigen`) en niet door moedertaalsprekers nagekeken.
- **Overal:** porn, porno, порно, xxx, hentai, milf, blowjob.

## Wat de controle heeft veranderd

- Woorden die in hun eentje blokkeerden maar ook iets gewoons betekenen zijn geen H meer. Voorbeelden: zeka (intelligentie, Turks), siker (succes, Hongaars), chích (vaccineren, Vietnamees), 中文字幕 (ondertiteling). Ze staan in `hulp/geen-h.txt` en kunnen er niet per ongeluk weer in.
- Woorden voor geslacht (gender, пол, jenis kelamin) zijn geen S meer, want "geslacht baby foto" is geen 18+.
- Een B of S telt alleen samen met een woord uit dezelfde taal. Alleen Engelse woorden (naked, sex) tellen samen met elke taal.

## Talen met weinig woorden

Bij 28 van de 151 talen ontbreken goede bronnen. Hier werken vooral de woorden die overal gelden, de sitelijsten en SafeSearch: `ay`, `bem`, `bm`, `din`, `dz`, `ee`, `ff`, `fj`, `ha`, `ilo`, `lg`, `li`, `luo`, `lus`, `mn`, `mni`, `nso`, `nus`, `ny`, `om`, `pag`, `qu`, `rn`, `shn`, `sm`, `so`, `ss`, `st`.

Liever een taal met een gat dan een verkeerd woord dat gewone zoekopdrachten tegenhoudt.

## Aantal woorden per taal

"Botst" is het aantal B- en S-woorden dat ook in een andere taal voorkomt.

| Taal | H | B | S | V | P | G | Z | Botst |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| `ace` | 2 | 2 | 4 | 4 | 4 | 2 | 2 | 2 |
| `af` | 2 | 2 | 2 | 5 | 6 | 4 | 0 | 1 |
| `ak` | 4 | 2 | 2 | 5 | 7 | 4 | 4 | 0 |
| `am` | 5 | 2 | 3 | 5 | 6 | 5 | 3 | 0 |
| `ar` | 13 | 7 | 7 | 12 | 17 | 19 | 4 | 1 |
| `as` | 15 | 2 | 3 | 5 | 6 | 6 | 0 | 0 |
| `awa` | 4 | 3 | 2 | 4 | 9 | 2 | 4 | 0 |
| `ay` | 0 | 2 | 0 | 3 | 5 | 1 | 0 | 0 |
| `az` | 8 | 4 | 4 | 7 | 11 | 10 | 2 | 1 |
| `ba` | 3 | 2 | 3 | 4 | 7 | 5 | 0 | 0 |
| `ban` | 2 | 2 | 3 | 5 | 4 | 5 | 1 | 1 |
| `be` | 6 | 5 | 5 | 6 | 8 | 8 | 0 | 0 |
| `bem` | 0 | 2 | 1 | 3 | 5 | 2 | 0 | 0 |
| `bg` | 6 | 4 | 2 | 4 | 7 | 4 | 0 | 0 |
| `bho` | 4 | 3 | 3 | 4 | 5 | 3 | 0 | 0 |
| `bm` | 0 | 2 | 0 | 3 | 5 | 2 | 0 | 0 |
| `bn` | 9 | 4 | 4 | 6 | 9 | 6 | 7 | 0 |
| `bs` | 2 | 5 | 3 | 4 | 7 | 5 | 0 | 3 |
| `ca` | 4 | 6 | 4 | 5 | 6 | 5 | 0 | 2 |
| `ceb` | 6 | 2 | 4 | 6 | 5 | 3 | 3 | 2 |
| `ckb` | 4 | 2 | 3 | 4 | 5 | 4 | 4 | 0 |
| `crh` | 4 | 2 | 2 | 5 | 6 | 4 | 1 | 1 |
| `cs` | 6 | 5 | 4 | 9 | 13 | 6 | 1 | 3 |
| `cy` | 2 | 2 | 3 | 6 | 7 | 5 | 0 | 0 |
| `da` | 5 | 4 | 3 | 6 | 9 | 5 | 3 | 1 |
| `de` | 19 | 7 | 7 | 13 | 12 | 13 | 4 | 2 |
| `din` | 0 | 1 | 1 | 2 | 4 | 2 | 0 | 0 |
| `dz` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | 0 |
| `ee` | 0 | 1 | 1 | 3 | 6 | 3 | 0 | 0 |
| `el` | 5 | 6 | 5 | 5 | 9 | 6 | 2 | 0 |
| `en` | 49 | 5 | 7 | 14 | 22 | 23 | 2 | 4 |
| `eo` | 4 | 3 | 4 | 5 | 5 | 7 | 2 | 1 |
| `es` | 13 | 6 | 8 | 11 | 17 | 10 | 5 | 2 |
| `et` | 2 | 3 | 4 | 4 | 9 | 4 | 0 | 1 |
| `eu` | 2 | 3 | 4 | 4 | 4 | 5 | 0 | 1 |
| `fa` | 21 | 4 | 5 | 6 | 9 | 8 | 3 | 0 |
| `ff` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | 0 |
| `fi` | 11 | 7 | 4 | 6 | 9 | 6 | 7 | 1 |
| `fj` | 0 | 1 | 1 | 3 | 4 | 2 | 1 | 0 |
| `fr` | 10 | 6 | 5 | 9 | 11 | 10 | 1 | 2 |
| `ga` | 3 | 3 | 4 | 5 | 6 | 5 | 0 | 0 |
| `gd` | 3 | 3 | 3 | 3 | 7 | 5 | 1 | 0 |
| `gl` | 6 | 4 | 3 | 5 | 6 | 5 | 0 | 0 |
| `gn` | 2 | 1 | 2 | 4 | 5 | 3 | 0 | 0 |
| `gu` | 3 | 3 | 3 | 6 | 5 | 6 | 3 | 0 |
| `ha` | 2 | 2 | 0 | 4 | 5 | 5 | 2 | 0 |
| `he` | 7 | 8 | 3 | 6 | 10 | 7 | 2 | 0 |
| `hi` | 3 | 5 | 5 | 7 | 11 | 7 | 4 | 0 |
| `hr` | 3 | 6 | 3 | 4 | 8 | 4 | 0 | 3 |
| `ht` | 3 | 1 | 3 | 6 | 6 | 7 | 1 | 1 |
| `hu` | 8 | 4 | 4 | 9 | 10 | 7 | 1 | 0 |
| `hy` | 3 | 2 | 3 | 6 | 5 | 7 | 0 | 0 |
| `id` | 10 | 3 | 4 | 7 | 11 | 9 | 3 | 2 |
| `ig` | 2 | 2 | 1 | 6 | 7 | 4 | 3 | 1 |
| `ilo` | 1 | 3 | 4 | 4 | 4 | 4 | 0 | 2 |
| `is` | 2 | 4 | 3 | 4 | 6 | 4 | 1 | 0 |
| `it` | 13 | 6 | 5 | 6 | 10 | 7 | 3 | 1 |
| `ja` | 21 | 7 | 6 | 7 | 11 | 8 | 7 | 0 |
| `jv` | 4 | 2 | 3 | 4 | 7 | 6 | 5 | 1 |
| `ka` | 3 | 2 | 3 | 5 | 8 | 5 | 0 | 0 |
| `kk` | 4 | 3 | 3 | 7 | 8 | 7 | 3 | 0 |
| `km` | 3 | 2 | 1 | 5 | 5 | 3 | 2 | 0 |
| `kn` | 4 | 3 | 3 | 6 | 6 | 4 | 3 | 0 |
| `ko` | 12 | 5 | 7 | 9 | 8 | 5 | 0 | 0 |
| `ku` | 2 | 3 | 1 | 5 | 5 | 5 | 2 | 1 |
| `ky` | 3 | 2 | 2 | 7 | 6 | 9 | 3 | 0 |
| `lb` | 8 | 2 | 2 | 5 | 5 | 6 | 0 | 1 |
| `lg` | 2 | 2 | 0 | 3 | 6 | 5 | 0 | 1 |
| `li` | 1 | 2 | 3 | 4 | 7 | 5 | 2 | 1 |
| `lij` | 3 | 2 | 2 | 4 | 5 | 3 | 0 | 2 |
| `lmo` | 3 | 2 | 3 | 4 | 8 | 6 | 0 | 0 |
| `ln` | 2 | 2 | 2 | 5 | 5 | 3 | 0 | 0 |
| `lo` | 6 | 2 | 3 | 5 | 4 | 3 | 2 | 0 |
| `lt` | 3 | 6 | 3 | 7 | 10 | 5 | 0 | 0 |
| `ltg` | 3 | 2 | 2 | 4 | 5 | 2 | 0 | 0 |
| `luo` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | 0 |
| `lus` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | 0 |
| `lv` | 3 | 6 | 3 | 7 | 8 | 5 | 0 | 0 |
| `mai` | 2 | 2 | 3 | 5 | 5 | 2 | 4 | 0 |
| `mg` | 2 | 2 | 2 | 5 | 4 | 5 | 2 | 1 |
| `mi` | 3 | 2 | 1 | 3 | 4 | 2 | 2 | 0 |
| `min` | 2 | 2 | 2 | 6 | 5 | 5 | 3 | 1 |
| `mk` | 5 | 5 | 3 | 4 | 7 | 4 | 0 | 0 |
| `ml` | 5 | 2 | 3 | 7 | 4 | 6 | 3 | 0 |
| `mn` | 1 | 2 | 2 | 5 | 7 | 7 | 1 | 0 |
| `mni` | 0 | 2 | 2 | 3 | 4 | 3 | 0 | 0 |
| `mr` | 5 | 4 | 4 | 6 | 5 | 6 | 4 | 0 |
| `ms` | 7 | 3 | 7 | 10 | 7 | 12 | 5 | 1 |
| `mt` | 5 | 2 | 3 | 7 | 5 | 5 | 2 | 0 |
| `my` | 5 | 1 | 2 | 5 | 5 | 4 | 3 | 0 |
| `ne` | 6 | 4 | 3 | 5 | 5 | 6 | 4 | 0 |
| `nl` | 12 | 7 | 7 | 12 | 15 | 15 | 4 | 4 |
| `no` | 10 | 4 | 3 | 6 | 10 | 6 | 4 | 1 |
| `nso` | 0 | 2 | 1 | 3 | 5 | 2 | 3 | 0 |
| `nus` | 0 | 1 | 1 | 2 | 4 | 2 | 0 | 0 |
| `ny` | 1 | 1 | 2 | 4 | 5 | 3 | 2 | 0 |
| `oc` | 4 | 2 | 2 | 4 | 7 | 4 | 0 | 1 |
| `om` | 0 | 1 | 3 | 3 | 5 | 3 | 0 | 0 |
| `or` | 2 | 2 | 3 | 6 | 5 | 6 | 3 | 0 |
| `pa` | 4 | 5 | 2 | 8 | 9 | 12 | 4 | 0 |
| `pag` | 1 | 2 | 3 | 4 | 4 | 2 | 0 | 2 |
| `pap` | 3 | 2 | 4 | 4 | 7 | 3 | 0 | 2 |
| `pl` | 4 | 9 | 5 | 9 | 11 | 7 | 3 | 5 |
| `ps` | 3 | 2 | 4 | 4 | 5 | 6 | 2 | 1 |
| `pt` | 11 | 10 | 7 | 9 | 14 | 8 | 2 | 3 |
| `qu` | 1 | 2 | 2 | 6 | 5 | 5 | 4 | 0 |
| `rn` | 3 | 1 | 0 | 3 | 5 | 3 | 2 | 0 |
| `ro` | 6 | 8 | 4 | 9 | 10 | 7 | 0 | 3 |
| `ru` | 19 | 13 | 7 | 11 | 15 | 11 | 5 | 1 |
| `rw` | 4 | 1 | 1 | 3 | 5 | 4 | 3 | 0 |
| `sa` | 4 | 2 | 2 | 5 | 5 | 3 | 0 | 0 |
| `scn` | 3 | 2 | 3 | 7 | 7 | 5 | 0 | 0 |
| `sd` | 5 | 3 | 4 | 6 | 6 | 5 | 0 | 1 |
| `sg` | 3 | 2 | 2 | 3 | 5 | 2 | 0 | 1 |
| `shn` | 0 | 1 | 1 | 4 | 6 | 5 | 0 | 0 |
| `si` | 2 | 3 | 3 | 6 | 7 | 7 | 3 | 0 |
| `sk` | 2 | 5 | 4 | 8 | 10 | 8 | 0 | 3 |
| `sl` | 2 | 7 | 3 | 5 | 10 | 5 | 0 | 5 |
| `sm` | 1 | 2 | 1 | 3 | 4 | 3 | 0 | 0 |
| `sn` | 4 | 3 | 3 | 4 | 5 | 4 | 2 | 0 |
| `so` | 1 | 2 | 1 | 3 | 6 | 4 | 2 | 0 |
| `sq` | 6 | 6 | 4 | 5 | 12 | 9 | 4 | 1 |
| `sr` | 9 | 13 | 6 | 8 | 15 | 10 | 0 | 4 |
| `ss` | 1 | 2 | 1 | 3 | 5 | 3 | 2 | 0 |
| `st` | 1 | 2 | 2 | 4 | 6 | 3 | 1 | 1 |
| `su` | 2 | 2 | 3 | 5 | 4 | 5 | 4 | 1 |
| `sv` | 7 | 4 | 6 | 8 | 9 | 7 | 5 | 1 |
| `sw` | 8 | 2 | 1 | 4 | 7 | 5 | 5 | 0 |
| `szl` | 2 | 2 | 2 | 5 | 6 | 2 | 0 | 2 |
| `ta` | 9 | 2 | 3 | 7 | 9 | 7 | 7 | 0 |
| `te` | 3 | 3 | 3 | 6 | 8 | 6 | 1 | 0 |
| `tg` | 6 | 2 | 3 | 7 | 5 | 7 | 2 | 0 |
| `th` | 15 | 4 | 7 | 8 | 7 | 7 | 6 | 0 |
| `ti` | 2 | 1 | 2 | 4 | 5 | 4 | 0 | 0 |
| `tk` | 4 | 1 | 3 | 4 | 5 | 4 | 1 | 1 |
| `tl` | 8 | 2 | 4 | 4 | 8 | 7 | 6 | 1 |
| `tn` | 2 | 1 | 2 | 3 | 6 | 3 | 3 | 0 |
| `tr` | 7 | 3 | 5 | 17 | 11 | 13 | 2 | 2 |
| `ts` | 3 | 1 | 1 | 4 | 5 | 3 | 0 | 0 |
| `tt` | 3 | 3 | 3 | 7 | 10 | 6 | 1 | 0 |
| `ug` | 4 | 2 | 2 | 5 | 5 | 4 | 0 | 0 |
| `uk` | 2 | 9 | 5 | 6 | 11 | 8 | 0 | 0 |
| `ur` | 2 | 5 | 2 | 7 | 10 | 9 | 2 | 1 |
| `uz` | 3 | 3 | 5 | 5 | 10 | 4 | 0 | 1 |
| `vi` | 8 | 2 | 4 | 6 | 15 | 13 | 0 | 1 |
| `xh` | 2 | 1 | 2 | 4 | 5 | 3 | 3 | 0 |
| `yi` | 4 | 2 | 2 | 5 | 6 | 6 | 4 | 0 |
| `yo` | 2 | 2 | 1 | 5 | 4 | 3 | 2 | 0 |
| `yue` | 6 | 7 | 6 | 7 | 7 | 6 | 0 | 0 |
| `zh` | 24 | 7 | 11 | 14 | 13 | 7 | 1 | 1 |
| `zu` | 3 | 2 | 2 | 4 | 5 | 5 | 5 | 0 |

## Zelf vertaalde B- en S-woorden

| Taal | B | S |
|---|---|---|
| `ace` | lhon, teulanjang | erotis, seks |
| `af` | naak | eroties |
| `ak` | adagya, daagyaw | mpa, nna |
| `am` | ራቁት, እርቃን | ወሲብ, ጾታዊ |
| `ar` | عاري, عاريات, عاريه, عاريين, عراه, عريان | اباحيه, سكسي, سكسيه |
| `as` | উলংগ | চেক্স, যৌন |
| `awa` | नंगा, नंगी, नग्न | यौन, सेक्स |
| `ay` | qala, qallu | - |
| `az` | cilpaq, cilpaqlar, لوت | erotik, seks |
| `ba` | шәрә, яланғас | секс, эротика |
| `ban` | bugil, malalung | erotis, seks |
| `be` | голая, голы, голыя | сэкс, эротыка |
| `bem` | fwesa, ubwamba | ukulaala |
| `bg` | гол, гола, голи | еротика |
| `bho` | नंगा, नंगी, नग्न | यौन, सेक्स |
| `bm` | farakolo, lakolon | - |
| `bn` | উলঙ্গ, নগ্ন, নেংটা | যৌন, সেক্স |
| `bs` | gol, gola, gole, goli, golih | erotika, seks |
| `ca` | despullat, nu, nua, nues, nus | erotic |
| `ceb` | hubad, hubo | erotiko, seks |
| `ckb` | رووت, ڕووت | سكسي |
| `crh` | ciplaq, yalangas | erotika, seks |
| `cs` | naha, nahe, nahy, nahych | eroticky, erotika, sex |
| `cy` | noeth | erotig |
| `da` | nøgen, nøgent, nøgne | erotik, sex |
| `de` | nackt, nackte, nackten, nackter, nacktes | erotisch, sex, sexy |
| `din` | arɔl | - |
| `dz` | སྒྲེན་མོ | འཁྲིག་སྤྱོད |
| `ee` | gbɔlo | gbɔdɔdɔ |
| `el` | γυμνα, γυμνες, γυμνη, γυμνοι, γυμνος | ερωτικο, ερωτικος, σεξ |
| `en` | naked, nude, nudes | erotic, erotica, sex, sexual, sexy |
| `eo` | nuda, nudaj | erotiko |
| `es` | desnuda, desnudas, desnudez, desnudos | erotica, erotico, sexual, sexy |
| `et` | alasti, paljas | erootiline, seks |
| `eu` | biluzia, biluzik | erotiko |
| `fa` | برهنه, عريان, لخت | سكس, سكسي, شهواني |
| `ff` | ɓooli | jonde |
| `fi` | alasti, alastoman, alastomat, alastomia, alastomien, alaston | eroottinen, seksi |
| `fj` | luva | veiyacovi |
| `fr` | nu, nue, nues, nus | erotique, sexy |
| `ga` | nocht, nochtacht | earotach |
| `gd` | lomnochd, ruisgte | erotach, gne |
| `gl` | espida, espido, nus | erotico |
| `gn` | opivo | poreu |
| `gu` | નગ્ન, નાગી, નાગો | જાતીય, સેક્સ |
| `ha` | tsiraici, tsirara | - |
| `he` | עירומה, עירומות, עירומים, ערום, ערומה, ערומות, ערומים | אירוטי, סקס |
| `hi` | नंगा, नंगी, नंगे, नग्न | कामवासना, यौन, सेक्स |
| `hr` | gol, gola, gole, goli, golih | erotika |
| `ht` | - | ewotik, seks |
| `hu` | meztelen, meztelenek, meztelenul | erotikus, szex |
| `hy` | մերկ | էրոտիկա, սեքս |
| `id` | bugil, telanjang | erotis, seks, seksi |
| `ig` | gba, oto | mmekoahu |
| `ilo` | labus, uksob | erotiko, seks |
| `is` | nakin, nakinn, nakið | erotik, kynlif |
| `it` | nuda, nude, nudi, nudo | erotica, erotico, sexy |
| `ja` | ヌード, ヌード写真, 全裸, 半裸, 裸の, 裸体, 裸婦 | アダルト, エロ, セックス, 官能 |
| `jv` | bugil, wuda | erotis, seks |
| `ka` | შიშველი, შიშვლები | ეროტიკა, სექსი |
| `kk` | жаланаш, жалаңаш | секс, эротика |
| `km` | ស្រាត, អាក្រាត | សិច |
| `kn` | ನಗ್ನ, ಬೆತ್ತಲೆ | ಲೈಂಗಿಕ, ಸೆಕ್ಸ್ |
| `ko` | 나체의, 누드, 벗은, 알몸 | 성인, 섹스, 야설, 에로 |
| `ku` | silfitazi, tazi | - |
| `ky` | жыланач, жылаңач | секс, эротика |
| `lb` | plakeg, plakegen | erotik, sex |
| `lg` | bukunya, obwereere | - |
| `li` | bloeat, naaks | erotiek, seks |
| `lij` | nua, nuo | erotico |
| `lmo` | nud, nuda | erotich, sess |
| `ln` | bolumbu, libaku | kosibama |
| `lo` | ເປືອຍ, ແກ້ຜ້າ | ຮ່ວມເພດ, ເຊັກ |
| `lt` | nuoga, nuogas, nuogi, nuogos, nuogu | erotika, seksas |
| `ltg` | kails, plyks | erotika, sekss |
| `luo` | duku | nindruok |
| `lus` | saruak | inphal |
| `lv` | kaila, kailas, kaili, kails, kailu | erotika, sekss |
| `mai` | नग्न, नांगट | यौन, सेक्स |
| `mg` | miboridana, mitanjaka | seks |
| `mi` | koanga, tahanga | - |
| `min` | bugil | erotis, seks |
| `mk` | гол, гола, голи, голите | секс |
| `ml` | നഗ്ന, നഗ്നമായ | ലൈംഗിക, സെക്സ് |
| `mn` | нүцгэн, шалдан | секс, эротик |
| `mni` | মপা, মপী | নুংঙাই |
| `mr` | नग्न, नागवा, नागवी | लैंगिक, सेक्स |
| `ms` | bogel, telanjang | erotik, lucah, seks |
| `mt` | għarwien, għarwiena | erotiku, sess |
| `my` | အဝတ်ဗလာ | ဆက်စ် |
| `ne` | नग्न, नाङ्गी, नाङ्गो | सेक्स |
| `nl` | bloot, blote, naakt, naakte, naakten | erotisch, seks, seksuele, sex, sexy |
| `no` | naken, nakne | sex |
| `nso` | apogile, ponatshego | thobalano |
| `nus` | rɛp | tɛk |
| `ny` | maliseche | zogonana |
| `oc` | nuda, nut | erotic |
| `om` | qullaa | walqunnamtii |
| `or` | ଉଲଗ୍ନ, ନଗ୍ନ | ଯୌନ, ସେକ୍ସ |
| `pa` | ਨਗਨ, ਨੰਗਾ, ਨੰਗੀ, ਨੰਗੇ | ਜਿਨਸੀ |
| `pag` | labos, lakseb | erotiko, seks |
| `pap` | desnudo, sunu | erotiko, sekso |
| `pl` | goła, gołe, gołych, naga, nagi, nagich, nagie, nago | erotyczny, seks |
| `ps` | بربنډ, لغړ | جنسي, سكس |
| `pt` | nu, nua, nuas, nus, pelada, peladas, pelado, pelados | erotica, erotico, sensual, sexy |
| `qu` | llusp, qala | yuqay |
| `rn` | ubwambure | - |
| `ro` | dezbracat, dezbracata, dezbracate, goala, goale, goi, gol | erotic, sex |
| `ru` | голая, голой, голую, голые, голый, голых, нагая, нагой, обнаженная, обнаженные, обнаженный, обнаженных | секс, сексуальные, эротика, эротический |
| `rw` | bwambure | imibonano |
| `sa` | नग्न, नग्ना | मैथुन |
| `scn` | nuda, nudu | eroticu |
| `sd` | اگهاڙو, ننگو, ننگي | جنسي, سيڪس |
| `sg` | songo, yengba | bungbi, sexe |
| `shn` | ပွႆးလွတ် | ၵၢၼ်ၵူပ်ႉၵူႈ |
| `si` | නිරුවත්, හෙළුවෙන් | ලිංගික, සෙක්ස් |
| `sk` | naha, nahe, nahy, nahych | erotika, sex |
| `sl` | gola, gole, golih, nag, naga, nagi | seks |
| `sm` | lelavalava, tatala | feusuaiga |
| `sn` | mushuku, mutsvuku | bonde, zvepabonde |
| `so` | qaawan, qaawanaan | - |
| `sq` | lakuriq, lakuriqe, nudo, zhveshur, zhveshura | erotike, seks |
| `sr` | gol, gola, gole, golih, го, гол, гола, голе, голи, голих | еротика, секс |
| `ss` | bhasha, ngcunu | ucansi |
| `st` | fele, hlobotse | bonde |
| `su` | bulucun, taranjang | erotis, seks |
| `sv` | naken, naket, nakna | erotisk, sex, sexig, sexiga |
| `sw` | mtupu | ngono |
| `szl` | goły, nagi | erotyka, seks |
| `ta` | நிர்வாண | செக்ஸ், பாலியல் |
| `te` | నగ్న, నగ్నంగా | లైంగిక, సెక్స్ |
| `tg` | бараҳна, урён | секс, эротика |
| `th` | เปลือย, เปลือยกาย, แก้ผ้า | สยิว, อีโรติก, เซ็กส์, เสียว, โป้, โป๊ |
| `ti` | ዕሩቅ | ወሲብ, ጾታዊ |
| `tk` | yalanac | erotika, seks |
| `tl` | hubad, nakahubad | erotiko, sex |
| `tn` | ponatshego | tlhakanelo |
| `tr` | ciplak, ciplaklar | erotik, seks, seksi |
| `ts` | ambalanga | masangu |
| `tt` | шәрә, ялангач | секс, эротика |
| `ug` | ئورۇن, ياليڭاچ | جينسيي, سېكيس |
| `uk` | гола, голий, голих, голої, голі, оголена, оголений, оголені | еротика, еротичний, секс |
| `ur` | برہنہ, ننگا, ننگي, ننگے | جنسي, سيكس |
| `uz` | yalang och, yalangoch, яланғоч | erotika, seks, секс |
| `vi` | tran truong | khieu dam, sex, tinh duc |
| `xh` | ubhushungqu | isondo, ucansi |
| `yi` | נאַקעט | סעקס, עראטיש |
| `yo` | ihoho, nihooho | ibalopo |
| `yue` | 全裸, 裸体, 裸女, 裸照, 裸體, 赤裸 | 做愛, 性愛, 情色, 色情, 鹹濕 |
| `zh` | 全裸, 裸女, 裸照, 裸露, 赤裸 | 做愛, 做爱, 性愛, 性爱, 情色, 色情 |
| `zu` | bhusha, nqunu | isex |
