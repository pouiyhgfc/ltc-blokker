# LTC Blokker: techniek

Eigen Android-app die apps, 18+ sites, nieuwe 18+ apps en scrolschermen (Snapchat Spotlight en Stories, Instagram Reels, YouTube Shorts) blokkeert. Voor eigen gebruik. Geen account, geen reclame, geen eigen server.

De schermen zijn in het Engels (sinds 0.3), de code en uitleg in het Nederlands.

## Hoe het werkt
| Onderdeel | Techniek | Code |
|---|---|---|
| Apps en scrolschermen | Toegankelijkheidsdienst ziet welke app of welk schermdeel open is | `dienst/WachtDienst.kt`, `dienst/Schermen.kt` |
| Websites (standaard) | Adresbalk van de browser lezen en vergelijken met ruim 630.000 sites en woorden. Browsers zonder leesbare adresbalk gaan dicht. Privé-DNS op family.cloudflare-dns.com dekt de rest | `dienst/WachtDienst.kt`, `dienst/Schermen.kt` |
| Filter via VPN (keuze, standaard uit) | Lokale VPN die alleen DNS-vragen bekijkt. Strenger, maar dan kan er geen andere VPN naast | `dienst/FilterDienst.kt`, `kern/Dns.kt` |
| Nieuwe apps | Nieuwe app gaat dicht, leeftijd komt van de Play Store-pagina (Nederland), onder 18 gaat hij vanzelf open | `data/NieuweApps.kt`, `kern/Leeftijd.kt` |
| Blijven draaien | Vaste melding, controle bij ontgrendelen en elke 5 minuten, vangnet elk kwartier. Met WRITE_SECURE_SETTINGS (via adb) zet de app zijn eigen toegang weer aan | `dienst/Waak.kt`, `ui/Nodig.kt` |
| Slot | Losser maken komt in een wachtrij; strenger maken kan altijd meteen. Bij een permanent slot kan alleen een vergissing nog terug, na 72 uur (`Regels.mag`) | `kern/Regels.kt` |
| Herinneringen | Vers, hadith of uitspraak op het blokscherm en het beginscherm, zie `herinneringen.md` | `data/Herinneringen.kt` |

## Bouwen
Android SDK (platform 37) en Gradle 9.9.4. `LTC_BUILD_NUMBER` moet bij elke versie hoger zijn.

    python3 hulp/maak-lijsten.py app/src/main/assets   # nieuwste sitelijsten in de app
    LTC_BUILD_NUMBER=6 gradle :app:testDebugUnitTest :app:assembleRelease

De sleutel voor officiële versies staat niet in de repo. Zet hem als `app/proef.p12` neer (of wijs hem aan met `LTC_SLEUTEL`) en geef het wachtwoord mee in `LTC_SLEUTEL_WACHTWOORD`. Alleen met deze sleutel kan een nieuwe versie over de oude heen.

## Als iets niet meer blokkeert
Snapchat, Instagram en YouTube kunnen na een update hun schermdelen anders noemen. Pas dan de naam aan in `dienst/Schermen.kt`; kijk eerst of Scrolless de nieuwe naam al heeft.

## Licentie
GPL-3.0, want er zit werk uit GPL-3.0-projecten in (zie `referenties.md`).

## Uitgeven
1. Hoog `LTC_BUILD_NUMBER` op en bouw met de echte sleutel. Controleer de handtekening met `apksigner verify --print-certs` (SHA-256 begint met 3a4d7480).
2. Maak de branch `uitgave` vanaf `main`, want de workflow moet er zelf ook op staan. Zet `LTC-Blokker.apk` en `uitgave.txt` (eerste regel het versienummer, daarna wat er nieuw is) erop en push. De workflow `uitgave.yml` maakt er een release van.
