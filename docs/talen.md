# Talen in LTC Blokker

Overzicht van de uiteindelijke woordenlijst in `app/src/main/assets/woorden.tsv` (**4555** rijen, **151** talen + `*` internationaal).

- **Bronnen `hulp/woorden.tsv`** (4612 rijen): internationaal=7, bestaand=255, wikidata=2000, ldnoobw=74, toxicity200=517, eigen=1759 (alleen B/S/V/P/G; **0** zelf verzonnen of vertaalde H- en Z-woorden).
- **Per soort in `assets/woorden.tsv`**: H=804, B=453, S=526, V=803, P=928, G=774, Z=267.
- **Internationaal (`*`, botsen nooit)**: porn, porno, порно, xxx, hentai, milf, blowjob.
- **Talen onder minimumeis (`2 H, 1 B, 1 S, 2 V, 4 P`)**: **15** van 151 (grens: hooguit 15).

## Talen onder de minimumeis

| Taal | H | B | S | V | P | G | Z | Reden |
|---|---:|---:|---:|---:|---:|---:|---:|---|
| `ay` | 0 | 2 | 2 | 3 | 5 | 1 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`ayr_Latn`). |
| `bem` | 0 | 2 | 1 | 3 | 5 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`bem_Latn`). |
| `bm` | 0 | 2 | 1 | 3 | 5 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`bam_Latn`). |
| `din` | 0 | 1 | 2 | 2 | 4 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`dik_Latn`). |
| `dz` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`dzo_Tibt`). |
| `ee` | 0 | 2 | 1 | 3 | 6 | 3 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`ewe_Latn`). |
| `ff` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`fuv_Latn`). |
| `luo` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`luo_Latn`). |
| `lus` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`lus_Latn`). |
| `mni` | 0 | 2 | 2 | 3 | 4 | 3 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`mni_Beng`). |
| `nso` | 0 | 2 | 1 | 3 | 5 | 2 | 3 | Wel 3 Z-woorden uit Toxicity-200 (`nso_Latn`), maar geen 2 verifieerbare H-woorden zonder gokken. |
| `nus` | 0 | 1 | 1 | 2 | 4 | 2 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`nus_Latn`). |
| `om` | 0 | 1 | 3 | 3 | 5 | 3 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`gaz_Latn`). |
| `shn` | 0 | 1 | 1 | 4 | 6 | 5 | 0 | Geen 2 verifieerbare H-woorden in Wikidata Q291/Q185529, LDNOOBW of Toxicity-200 (`shn_Mymr`). |
| `sm` | 1 | 2 | 1 | 3 | 4 | 3 | 0 | Slechts 1 verifieerbaar H-woord (`faasotoma`) in Toxicity-200 (`smo_Latn`); geen geverifieerd tweede H-woord. |

## Aantal woorden per taal (`app/src/main/assets/woorden.tsv`)

| Taal | H | B | S | V | P | G | Z | B/S botst |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| `ace` | 3 | 2 | 3 | 4 | 4 | 2 | 2 | 2 |
| `af` | 2 | 3 | 3 | 5 | 6 | 4 | 0 | 1 |
| `ak` | 4 | 2 | 2 | 5 | 7 | 4 | 4 | 0 |
| `am` | 5 | 2 | 3 | 5 | 6 | 5 | 3 | 0 |
| `ar` | 15 | 6 | 7 | 9 | 14 | 10 | 4 | 0 |
| `as` | 15 | 2 | 4 | 5 | 6 | 6 | 0 | 0 |
| `awa` | 4 | 3 | 2 | 4 | 9 | 2 | 4 | 0 |
| `ay` | 0 | 2 | 2 | 3 | 5 | 1 | 0 | 0 |
| `az` | 8 | 3 | 4 | 7 | 9 | 10 | 2 | 1 |
| `ba` | 3 | 2 | 4 | 4 | 7 | 5 | 0 | 0 |
| `ban` | 3 | 2 | 3 | 5 | 4 | 5 | 1 | 1 |
| `be` | 6 | 5 | 7 | 6 | 6 | 8 | 0 | 1 |
| `bem` | 0 | 2 | 1 | 3 | 5 | 2 | 0 | 0 |
| `bg` | 6 | 4 | 3 | 4 | 5 | 4 | 0 | 1 |
| `bho` | 4 | 3 | 3 | 4 | 5 | 3 | 0 | 0 |
| `bm` | 0 | 2 | 1 | 3 | 5 | 2 | 0 | 0 |
| `bn` | 9 | 4 | 5 | 6 | 6 | 6 | 7 | 0 |
| `bs` | 4 | 3 | 4 | 4 | 5 | 5 | 0 | 3 |
| `ca` | 4 | 6 | 4 | 5 | 6 | 5 | 0 | 2 |
| `ceb` | 7 | 2 | 4 | 6 | 5 | 3 | 3 | 2 |
| `ckb` | 5 | 2 | 4 | 4 | 5 | 4 | 4 | 0 |
| `crh` | 4 | 2 | 3 | 5 | 6 | 4 | 1 | 2 |
| `cs` | 6 | 5 | 5 | 7 | 8 | 6 | 1 | 4 |
| `cy` | 2 | 2 | 4 | 6 | 7 | 5 | 0 | 0 |
| `da` | 5 | 3 | 3 | 6 | 6 | 5 | 3 | 1 |
| `de` | 19 | 5 | 6 | 11 | 7 | 9 | 4 | 1 |
| `din` | 0 | 1 | 2 | 2 | 4 | 2 | 0 | 1 |
| `dz` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | 0 |
| `ee` | 0 | 2 | 1 | 3 | 6 | 3 | 0 | 1 |
| `el` | 5 | 5 | 6 | 5 | 7 | 6 | 2 | 0 |
| `en` | 50 | 5 | 6 | 14 | 11 | 10 | 2 | 4 |
| `eo` | 6 | 3 | 4 | 5 | 5 | 7 | 2 | 1 |
| `es` | 15 | 5 | 5 | 9 | 12 | 7 | 5 | 0 |
| `et` | 2 | 3 | 5 | 4 | 6 | 4 | 0 | 1 |
| `eu` | 2 | 3 | 4 | 4 | 4 | 5 | 0 | 1 |
| `fa` | 21 | 4 | 6 | 6 | 7 | 6 | 3 | 0 |
| `ff` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | 0 |
| `fi` | 11 | 5 | 5 | 6 | 7 | 6 | 7 | 1 |
| `fj` | 2 | 2 | 2 | 3 | 4 | 2 | 1 | 0 |
| `fr` | 11 | 5 | 4 | 9 | 8 | 6 | 1 | 1 |
| `ga` | 3 | 3 | 4 | 5 | 6 | 5 | 0 | 0 |
| `gd` | 3 | 3 | 3 | 3 | 7 | 5 | 1 | 0 |
| `gl` | 6 | 4 | 3 | 5 | 6 | 5 | 0 | 0 |
| `gn` | 2 | 1 | 3 | 4 | 5 | 3 | 0 | 1 |
| `gu` | 3 | 3 | 3 | 6 | 5 | 6 | 3 | 0 |
| `ha` | 2 | 2 | 1 | 4 | 5 | 5 | 2 | 0 |
| `he` | 7 | 4 | 4 | 6 | 8 | 7 | 2 | 0 |
| `hi` | 3 | 5 | 6 | 7 | 7 | 7 | 4 | 0 |
| `hr` | 5 | 4 | 3 | 4 | 5 | 4 | 0 | 3 |
| `ht` | 3 | 2 | 3 | 6 | 6 | 7 | 1 | 2 |
| `hu` | 8 | 3 | 5 | 8 | 7 | 7 | 1 | 0 |
| `hy` | 3 | 2 | 4 | 6 | 5 | 7 | 0 | 0 |
| `id` | 10 | 3 | 4 | 6 | 9 | 6 | 3 | 1 |
| `ig` | 2 | 2 | 1 | 6 | 7 | 4 | 3 | 1 |
| `ilo` | 2 | 3 | 3 | 4 | 4 | 4 | 0 | 2 |
| `is` | 4 | 4 | 4 | 4 | 6 | 4 | 1 | 0 |
| `it` | 13 | 5 | 5 | 6 | 8 | 7 | 3 | 0 |
| `ja` | 21 | 6 | 7 | 7 | 9 | 8 | 7 | 0 |
| `jv` | 5 | 3 | 3 | 4 | 7 | 6 | 5 | 1 |
| `ka` | 3 | 2 | 4 | 5 | 6 | 5 | 0 | 0 |
| `kk` | 4 | 3 | 4 | 7 | 6 | 7 | 3 | 0 |
| `km` | 3 | 2 | 2 | 5 | 5 | 3 | 2 | 0 |
| `kn` | 4 | 3 | 4 | 6 | 6 | 4 | 3 | 0 |
| `ko` | 13 | 4 | 7 | 8 | 6 | 5 | 0 | 0 |
| `ku` | 2 | 3 | 3 | 5 | 5 | 5 | 2 | 1 |
| `ky` | 4 | 2 | 3 | 7 | 5 | 9 | 3 | 0 |
| `lb` | 8 | 2 | 2 | 5 | 5 | 6 | 0 | 1 |
| `lg` | 2 | 2 | 1 | 3 | 6 | 5 | 0 | 1 |
| `li` | 3 | 2 | 3 | 4 | 7 | 5 | 2 | 1 |
| `lij` | 3 | 2 | 2 | 4 | 5 | 3 | 0 | 2 |
| `lmo` | 3 | 2 | 3 | 4 | 8 | 6 | 0 | 0 |
| `ln` | 2 | 2 | 3 | 5 | 5 | 3 | 0 | 0 |
| `lo` | 6 | 2 | 3 | 5 | 4 | 3 | 2 | 0 |
| `lt` | 3 | 4 | 4 | 7 | 6 | 5 | 0 | 0 |
| `ltg` | 4 | 2 | 2 | 4 | 5 | 2 | 0 | 0 |
| `luo` | 0 | 1 | 1 | 3 | 5 | 2 | 0 | 0 |
| `lus` | 0 | 1 | 1 | 3 | 4 | 2 | 0 | 0 |
| `lv` | 3 | 4 | 4 | 7 | 5 | 5 | 0 | 0 |
| `mai` | 2 | 2 | 3 | 5 | 5 | 2 | 4 | 0 |
| `mg` | 2 | 2 | 3 | 5 | 4 | 5 | 2 | 1 |
| `mi` | 3 | 2 | 3 | 3 | 4 | 2 | 2 | 1 |
| `min` | 4 | 2 | 2 | 6 | 5 | 5 | 3 | 1 |
| `mk` | 5 | 4 | 4 | 4 | 5 | 4 | 0 | 1 |
| `ml` | 5 | 2 | 4 | 7 | 4 | 6 | 3 | 0 |
| `mn` | 3 | 2 | 2 | 5 | 7 | 7 | 1 | 0 |
| `mni` | 0 | 2 | 2 | 3 | 4 | 3 | 0 | 0 |
| `mr` | 5 | 4 | 4 | 6 | 5 | 6 | 4 | 0 |
| `ms` | 10 | 3 | 5 | 10 | 6 | 10 | 5 | 1 |
| `mt` | 6 | 2 | 4 | 7 | 5 | 5 | 2 | 0 |
| `my` | 5 | 2 | 3 | 5 | 5 | 4 | 3 | 0 |
| `ne` | 6 | 4 | 3 | 5 | 5 | 6 | 4 | 0 |
| `nl` | 14 | 5 | 7 | 10 | 10 | 9 | 4 | 3 |
| `no` | 10 | 4 | 4 | 6 | 7 | 6 | 4 | 1 |
| `nso` | 0 | 2 | 1 | 3 | 5 | 2 | 3 | 0 |
| `nus` | 0 | 1 | 1 | 2 | 4 | 2 | 0 | 0 |
| `ny` | 3 | 3 | 2 | 4 | 5 | 3 | 2 | 0 |
| `oc` | 4 | 2 | 2 | 4 | 7 | 4 | 0 | 1 |
| `om` | 0 | 1 | 3 | 3 | 5 | 3 | 0 | 0 |
| `or` | 2 | 2 | 3 | 6 | 5 | 6 | 3 | 0 |
| `pa` | 4 | 5 | 3 | 8 | 9 | 12 | 4 | 0 |
| `pag` | 2 | 2 | 2 | 4 | 4 | 2 | 0 | 2 |
| `pap` | 3 | 2 | 4 | 4 | 7 | 3 | 0 | 2 |
| `pl` | 4 | 5 | 5 | 7 | 8 | 7 | 3 | 4 |
| `ps` | 4 | 2 | 5 | 4 | 5 | 6 | 2 | 1 |
| `pt` | 13 | 9 | 4 | 9 | 10 | 8 | 2 | 2 |
| `qu` | 2 | 2 | 2 | 6 | 5 | 5 | 4 | 0 |
| `rn` | 3 | 2 | 1 | 3 | 5 | 3 | 2 | 0 |
| `ro` | 7 | 6 | 4 | 7 | 7 | 7 | 0 | 3 |
| `ru` | 20 | 9 | 6 | 8 | 11 | 8 | 5 | 1 |
| `rw` | 5 | 2 | 2 | 3 | 5 | 4 | 3 | 0 |
| `sa` | 4 | 2 | 3 | 5 | 5 | 3 | 0 | 1 |
| `scn` | 3 | 2 | 3 | 7 | 7 | 5 | 0 | 0 |
| `sd` | 6 | 3 | 5 | 6 | 6 | 5 | 0 | 1 |
| `sg` | 3 | 2 | 2 | 3 | 5 | 2 | 0 | 1 |
| `shn` | 0 | 1 | 1 | 4 | 6 | 5 | 0 | 0 |
| `si` | 2 | 3 | 4 | 6 | 7 | 7 | 3 | 0 |
| `sk` | 2 | 4 | 5 | 6 | 6 | 8 | 0 | 3 |
| `sl` | 2 | 4 | 4 | 5 | 7 | 5 | 0 | 4 |
| `sm` | 1 | 2 | 1 | 3 | 4 | 3 | 0 | 0 |
| `sn` | 4 | 3 | 3 | 4 | 5 | 4 | 2 | 0 |
| `so` | 2 | 2 | 2 | 3 | 6 | 4 | 2 | 0 |
| `sq` | 6 | 3 | 5 | 5 | 8 | 9 | 4 | 1 |
| `sr` | 9 | 9 | 8 | 8 | 11 | 10 | 0 | 6 |
| `ss` | 2 | 2 | 1 | 3 | 5 | 3 | 2 | 0 |
| `st` | 2 | 2 | 2 | 4 | 6 | 3 | 1 | 1 |
| `su` | 3 | 2 | 3 | 5 | 4 | 5 | 4 | 1 |
| `sv` | 8 | 4 | 5 | 7 | 6 | 7 | 5 | 2 |
| `sw` | 8 | 2 | 3 | 4 | 6 | 5 | 5 | 0 |
| `szl` | 2 | 2 | 2 | 5 | 6 | 2 | 0 | 2 |
| `ta` | 9 | 2 | 4 | 7 | 8 | 7 | 7 | 0 |
| `te` | 3 | 3 | 4 | 6 | 5 | 6 | 1 | 0 |
| `tg` | 6 | 2 | 4 | 7 | 5 | 7 | 2 | 0 |
| `th` | 15 | 4 | 5 | 7 | 7 | 7 | 6 | 0 |
| `ti` | 2 | 2 | 2 | 4 | 5 | 4 | 0 | 0 |
| `tk` | 5 | 1 | 3 | 4 | 5 | 4 | 1 | 1 |
| `tl` | 8 | 2 | 4 | 4 | 6 | 7 | 6 | 1 |
| `tn` | 2 | 3 | 2 | 3 | 6 | 3 | 3 | 2 |
| `tr` | 7 | 3 | 5 | 8 | 6 | 9 | 2 | 1 |
| `ts` | 3 | 3 | 2 | 4 | 5 | 3 | 0 | 1 |
| `tt` | 3 | 3 | 4 | 7 | 10 | 6 | 1 | 0 |
| `ug` | 4 | 2 | 2 | 5 | 5 | 4 | 0 | 0 |
| `uk` | 2 | 7 | 5 | 6 | 8 | 8 | 0 | 1 |
| `ur` | 2 | 5 | 3 | 7 | 7 | 7 | 2 | 1 |
| `uz` | 3 | 2 | 6 | 5 | 7 | 4 | 0 | 1 |
| `vi` | 10 | 6 | 9 | 6 | 13 | 13 | 0 | 4 |
| `xh` | 2 | 2 | 2 | 4 | 5 | 3 | 3 | 1 |
| `yi` | 4 | 2 | 3 | 5 | 6 | 6 | 4 | 0 |
| `yo` | 3 | 2 | 1 | 5 | 4 | 3 | 2 | 0 |
| `yue` | 6 | 6 | 6 | 7 | 6 | 6 | 0 | 0 |
| `zh` | 26 | 5 | 11 | 13 | 10 | 7 | 1 | 1 |
| `zu` | 4 | 2 | 3 | 4 | 5 | 5 | 5 | 0 |

## Zelf vertaalde B- en S-woorden (`bron = eigen`)

Deze woorden blokkeren nooit in hun eentje. H- en Z-woorden zijn nooit zelf vertaald of verzonnen.

| Taal | B (`eigen`) | S (`eigen`) |
|---|---|---|
| `ace` | lhon, teulanjang | erotis, seks |
| `af` | kaal, naak | eroties |
| `ak` | adagya, daagyaw | mpa, nna |
| `am` | ራቁት, እርቃን | ወሲብ, ጾታዊ |
| `ar` | عاري, عاريات, عاريه, عراه, عريان | اباحيه, سكسي |
| `as` | উলংগ | চেক্স, যৌন |
| `awa` | नंगा, नंगी, नग्न | यौन, सेक्स |
| `ay` | qala, qallu | chacha, warmi |
| `az` | cilpaq, لوت | erotik, seks |
| `ba` | шәрә, яланғас | секс, эротика |
| `ban` | bugil, malalung | erotis, seks |
| `be` | голая, голы, голыя | сэкс, эротыка |
| `bem` | fwesa, ubwamba | ukulaala |
| `bg` | гол, гола, голи | еротика |
| `bho` | नंगा, नंगी, नग्न | यौन, सेक्स |
| `bm` | farakolo, lakolon | cɛnimuso |
| `bn` | উলঙ্গ, নগ্ন, নেংটা | যৌন, সেক্স |
| `bs` | gol, gola, goli | erotika, seks |
| `ca` | despullat, nu, nua, nues, nus | erotic |
| `ceb` | hubad, hubo | erotiko, seks |
| `ckb` | رووت, ڕووت | سكسي |
| `crh` | ciplaq, yalangas | erotika, seks |
| `cs` | naha, nahe, nahy, nazi | eroticky, erotika, sex |
| `cy` | noeth | erotig |
| `da` | nøgen, nøgne | erotik, sex |
| `de` | nackt, nackte, nackten, nackter | erotisch, sex |
| `din` | arɔl | koc |
| `dz` | སྒྲེན་མོ | འཁྲིག་སྤྱོད |
| `ee` | ama, gbɔlo | gbɔdɔdɔ |
| `el` | γυμνες, γυμνη, γυμνοι, γυμνος | ερωτικο, ερωτικος, σεξ |
| `en` | bare, naked, nude, nudes | erotic, erotica, sex, sexual |
| `eo` | nuda, nudaj | erotiko |
| `es` | desnuda, desnudas, desnudez, desnudos | erotica, erotico |
| `et` | alasti, paljas | erootiline, seks |
| `eu` | biluzia, biluzik | erotiko |
| `fa` | برهنه, عريان, لخت | سكس, سكسي, شهواني |
| `ff` | ɓooli | jonde |
| `fi` | alasti, alastoman, alastomat, alaston | eroottinen, seksi |
| `fj` | luva, wale | veiyacovi |
| `fr` | nu, nue, nues, nus | erotique |
| `ga` | nocht, nochtacht | earotach |
| `gd` | lomnochd, ruisgte | erotach, gne |
| `gl` | espida, espido, nus | erotico |
| `gn` | opivo | poreu |
| `gu` | નગ્ન, નાગી, નાગો | જાતીય, સેક્સ |
| `ha` | tsiraici, tsirara | jinsi |
| `he` | עירומה, עירומות, עירומים | אירוטי, סקס |
| `hi` | नंगा, नंगी, नंगे, नग्न | कामवासना, यौन, सेक्स |
| `hr` | gol, gola, goli | erotika |
| `ht` | ni | ewotik, seks |
| `hu` | meztelen, meztelenek | erotikus, szex |
| `hy` | մերկ | էրոտիկա, սեքս |
| `id` | bugil, telanjang | erotis, seks |
| `ig` | gba, oto | mmekoahu |
| `ilo` | labus, uksob | erotiko, seks |
| `is` | nakin, nakinn, nakið | erotik, kynlif |
| `it` | nuda, nude, nudi, nudo | erotica, erotico |
| `ja` | ヌード, 全裸, 半裸, 裸の, 裸体, 裸婦 | アダルト, エロ, セックス, 官能 |
| `jv` | bugil, wuda | erotis, seks |
| `ka` | შიშველი, შიშვლები | ეროტიკა, სექსი |
| `kk` | жаланаш, жалаңаш | секс, эротика |
| `km` | ស្រាត, អាក្រាត | ភេទ, សិច |
| `kn` | ನಗ್ನ, ಬೆತ್ತಲೆ | ಲೈಂಗಿಕ, ಸೆಕ್ಸ್ |
| `ko` | 누드, 벗은, 알몸 | 성인, 섹스, 야설, 에로 |
| `ku` | silfitazi, tazi | zayendi |
| `ky` | жыланач, жылаңач | секс, эротика |
| `lb` | plakeg, plakegen | erotik, sex |
| `lg` | bukunya, obwereere | okwegatta |
| `li` | bloeat, naaks | erotiek, seks |
| `lij` | nua, nuo | erotico |
| `lmo` | nud, nuda | erotich, sess |
| `ln` | bolumbu, libaku | bomoi, kosibama |
| `lo` | ເປືອຍ, ແກ້ຜ້າ | ຮ່ວມເພດ, ເຊັກ |
| `lt` | nuoga, nuogas, nuogi | erotika, seksas |
| `ltg` | kails, plyks | erotika, sekss |
| `luo` | duku | nindruok |
| `lus` | saruak | inphal |
| `lv` | kaila, kaili, kails | erotika, sekss |
| `mai` | नग्न, नांगट | यौन, सेक्स |
| `mg` | miboridana, mitanjaka | firaisana, seks |
| `mi` | koanga, tahanga | ai, taangata |
| `min` | bugil | erotis, seks |
| `mk` | гол, гола, голи | секс |
| `ml` | നഗ്ന, നഗ്നമായ | ലൈംഗിക, സെക്സ് |
| `mn` | нүцгэн, шалдан | секс, эротик |
| `mni` | মপা, মপী | নুংঙাই |
| `mr` | नग्न, नागवा, नागवी | लैंगिक, सेक्स |
| `ms` | bogel, telanjang | erotik, lucah, seks |
| `mt` | għarwien, għarwiena | erotiku, sess |
| `my` | ဗလာ, အဝတ်ဗလာ | ဆက်စ် |
| `ne` | नग्न, नाङ्गी, नाङ्गो | सेक्स |
| `nl` | bloot, blote, naakt, naakte | erotisch, seks, seksuele, sex |
| `no` | naken, nakne | sex |
| `nso` | apogile, ponatshego | thobalano |
| `nus` | rɛp | tɛk |
| `ny` | maliseche, wopanda, zovala | zogonana |
| `oc` | nuda, nut | erotic |
| `om` | qullaa | walqunnamtii |
| `or` | ଉଲଗ୍ନ, ନଗ୍ନ | ଯୌନ, ସେକ୍ସ |
| `pa` | ਨਗਨ, ਨੰਗਾ, ਨੰਗੀ, ਨੰਗੇ | ਜਿਨਸੀ |
| `pag` | labos, lakseb | erotiko, seks |
| `pap` | desnudo, sunu | erotiko, sekso |
| `pl` | naga, nagi, nagie, nago | erotyczny, seks |
| `ps` | بربنډ, لغړ | جنسي, سكس |
| `pt` | nu, nua, nuas, nus, pelada, peladas, pelado, pelados | erotica, erotico |
| `qu` | llusp, qala | yuqay |
| `rn` | gusa, ubwambure | ibitsina |
| `ro` | dezbracat, goala, goale, goi, gol | erotic, sex |
| `ru` | голая, голые, голый, голых, нагая, нагой, обнаженная, обнаженный | секс, эротика, эротический |
| `rw` | bwambure, ubusa | igitsina, imibonano |
| `sa` | नग्न, नग्ना | काम, मैथुन |
| `scn` | nuda, nudu | eroticu |
| `sd` | اگهاڙو, ننگو, ننگي | جنسي, سيڪس |
| `sg` | songo, yengba | bungbi, sexe |
| `shn` | ပွႆးလွတ် | ၵၢၼ်ၵူပ်ႉၵူႈ |
| `si` | නිරුවත්, හෙළුවෙන් | ලිංගික, සෙක්ස් |
| `sk` | naha, nahe, nahy | erotika, sex |
| `sl` | nag, naga, nagi | seks |
| `sm` | lelavalava, tatala | feusuaiga |
| `sn` | mushuku, mutsvuku | bonde, zvepabonde |
| `so` | qaawan, qaawanaan | jinsi |
| `sq` | lakuriq, zhveshur | erotike, seks |
| `sr` | gol, gola, го, гол, гола, голи | еротика, секс |
| `ss` | bhasha, ngcunu | ucansi |
| `st` | fele, hlobotse | bonde |
| `su` | bulucun, taranjang | erotis, seks |
| `sv` | naken, naket, nakna | erotisk, sex |
| `sw` | mtupu | mapenzi, ngono |
| `szl` | goły, nagi | erotyka, seks |
| `ta` | நிர்வாண | செக்ஸ், பாலியல் |
| `te` | నగ్న, నగ్నంగా | లైంగిక, సెక్స్ |
| `tg` | бараҳна, урён | секс, эротика |
| `th` | เปลือย, เปลือยกาย, แก้ผ้า | อีโรติก, เซ็กส์, เสียว |
| `ti` | ዕሩቅ, ጥራይ | ወሲብ, ጾታዊ |
| `tk` | yalanac | erotika, seks |
| `tl` | hubad, nakahubad | erotiko, sex |
| `tn` | apara, ponatshego, sa | tlhakanelo |
| `tr` | ciplak, ciplaklar | erotik, seks |
| `ts` | ambalanga, nga, swi | masangu, rimbewu |
| `tt` | шәрә, ялангач | секс, эротика |
| `ug` | ئورۇن, ياليڭاچ | جينسيي, سېكيس |
| `uk` | гола, голий, голих, голі, оголена, оголений | еротика, еротичний, секс |
| `ur` | برہنہ, ننگا, ننگي, ننگے | جنسي, سيكس |
| `uz` | yalangoch, яланғоч | erotika, seks, секс |
| `vi` | khoa, than, tran, tran truong, truong | dam, duc, khieu, khieu dam, sex, tinh, tinh duc |
| `xh` | ubhushungqu, ze | isondo, ucansi |
| `yi` | נאַקעט | סעקס, עראטיש |
| `yo` | ihoho, nihooho | ibalopo |
| `yue` | 全裸, 裸体, 裸照, 裸體, 赤裸 | 做愛, 性愛, 情色, 色情, 鹹濕 |
| `zh` | 全裸, 裸照, 赤裸 | 做愛, 做爱, 性愛, 性爱, 情色, 色情 |
| `zu` | bhusha, nqunu | isex |
