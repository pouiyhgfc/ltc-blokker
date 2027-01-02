# Referenties (nagekeken 1 januari 2027)

## Apps
| Bron | Licentie | Gebruikt voor |
|---|---|---|
| github.com/DuarteBarbosaDev/Scrolless (1.9.1) | GPL-3.0 | Namen van de schermdelen: Spotlight, Stories, Reels, Shorts |
| github.com/curbox-app/curbox-android | GPL-3.0 | Adresbalken van browsers; idee: nieuwe apps automatisch op slot |
| github.com/astraedus/nudge | GPL-3.0 | Woorden voor 18+ en welke woorden juist niet |
| github.com/EtashTyagi/SelfLock | MIT | Adresbalken; opzet. Het VPN-deel daar wordt niet gebruikt en is hier opnieuw geschreven |
| github.com/WAYYYAW/digipaws | GPL-3.0 | Bekeken, niets gebruikt (niet bijgewerkt sinds juni 2025) |

## Lijsten met 18+ sites
Getest op 28 bekende 18+ sites en ongeveer 55 gewone sites (school, bank, reizen, Koran, sociale media).

| Lijst | Sites | Gewone sites fout | 18+ gemist | Keuze |
|---|---|---|---|---|
| OISD NSFW (nsfw.oisd.nl) | 513.067 | 0 | 0 | Gebruikt |
| HaGeZi NSFW (github.com/hagezi/dns-blocklists) | 311.182 | 0 | 2 | Gebruikt, vult OISD aan |
| StevenBlack porn-only | 76.855 | 0 | 0 | Kleiner, voegt weinig toe |
| Block List Project porn | 953.393 | 0 | 0 | Groot, laatst bijgewerkt juli 2026 |
| HaGeZi DoH | 3.562 | - | - | Gebruikt: voorkomt dat een browser het filter omzeilt |

## Kleine en buitenlandse sites (1 januari 2027, versie 0.4)
- Grote extra lijsten zomaar toevoegen werkt niet: Bon-Appetit, Block List Project, Anti-Porn-HOSTS en UT1 (4,6 miljoen) bevatten ook gewone sites, zoals gob.mx, filmweb.pl en super.cz.
- Gemeten op de 1 miljoen populairste sites (CrUX): woordregels voor de domeinnaam vinden 1.752 sites die op geen lijst stonden. Uitkomst los nagekeken bij 1.1.1.3.
- `hulp/extra-sites.txt`: 2.275 sites zonder herkenbare naam, uit v2fly category-porn (MIT) en de lijsten hierboven, alleen als 1.1.1.3 ze ook weigert. Torrent- en downloadsites zijn eruit gehaald.
- `kern/Pagina.kt`: telt verschillende 18+ woorden op de pagina in ongeveer 20 talen, grens 6 punten. Getest op 113 gewone pagina's (nieuws, islam, voorlichting, winkels): hoogste score 3, op Wikipedia-artikelen over het onderwerp na. Die zijn uitgezonderd.
- Opnieuw testen: `python3 hulp/haal-testpaginas.py`, daarna de tests draaien met `LTC_PAGINAS=paginas.txt`.

## Meertalige woordenlijst (2 januari 2027)
Alle bronnen zijn verenigbaar met GPL-3.0 (geen "niet-commercieel" in de licentie).

| Bron | Licentie | Gebruikt voor |
|---|---|---|
| Toxicity-200 (dl.fbaipublicfiles.com/nllb/NLLB-200_TWL.zip, github.com/facebookresearch/flores/tree/main/toxicity) | CC-BY-SA 4.0 | Geverifieerde seksuele H- en Z-woorden in 151 Google Translate-talen |
| LDNOOBW (github.com/LDNOOBW/List-of-Dirty-Naughty-Obscene-and-Otherwise-Bad-Words) | CC-BY 4.0 | Aanvullende seksuele H- en Z-woorden in meerdere talen |
| Wikidata (wikidata.org, Q291/Q185529 en basisbegrippen) | CC0 | Labels en aliassen voor porno/pornofilm (H) en basisbegrippen voor B, S, V, P en G |
| FrequencyWords `content/2018` (github.com/hermitdave/FrequencyWords) | CC-BY-SA 4.0 | Botsingscontrole tegen de 5.000 meest gebruikte woorden per taal |

- Overzicht per taal, onvolledige talen en zelf vertaalde B- en S-woorden: zie `docs/talen.md`.
- Opnieuw opbouwen: `python3 hulp/maak-woorden.py` (maakt `app/src/main/assets/woorden.tsv` uit `hulp/woorden.tsv`).
