# LTC Blokker: techniek

Eigen Android-app die apps, 18+ sites, nieuwe 18+ apps en scrolschermen (Snapchat Spotlight en Stories, Instagram Reels, YouTube Shorts) blokkeert. Voor eigen gebruik. Geen account, geen reclame, geen eigen server.

De schermen zijn in het Engels (sinds 0.3), de code en uitleg in het Nederlands.

## Hoe het werkt
| Onderdeel | Techniek | Code |
|---|---|---|
| Apps en scrolschermen | Toegankelijkheidsdienst ziet welke app of welk schermdeel open is | `dienst/WachtDienst.kt`, `dienst/Schermen.kt` |
| Websites (standaard) | Adresbalk van de browser lezen en vergelijken met ruim 630.000 sites, verstopte adressen (`translate.goog`, `web.archive.org`, `translate.google.com/translate?u=`) en een meertalige woordenlijst in 151 talen (`assets/woorden.tsv`, buiten de hoofddraad geladen via `data/WoordenLader.kt`). Browsers zonder leesbare adresbalk gaan dicht. Privé-DNS op family.cloudflare-dns.com dekt de rest | `dienst/WachtDienst.kt`, `kern/Zoek.kt`, `kern/Kaal.kt`, `kern/Lijst.kt`, `kern/Pagina.kt` |
| Wat open blijft | `kern/Toegestaan.kt`: vertrouwde sites (islam, onderzoek, gezondheid, stoppen met porno) en zoekopdrachten die over het onderwerp gaan, zoals "is porn haram" of "pornography research". Het onderwerpwoord wordt weggedacht en elk ander woord moet bekend en onschuldig zijn (`kern/Woordkeus.kt`); een onbekend woord houdt de zoekopdracht dicht. Nooit bij afbeeldingen- en videozoeken, op platforms waar iedereen plaatst (Reddit, X, Telegram), of in een zoekopdracht met een woord over kinderen. In het adres van een gewone pagina staan namen en titels, dus daar mag een onbekend woord wel. Eigen geblokkeerde sites gaan voor, en de woorden op de pagina tellen buiten de vertrouwde sites gewoon mee |
| Filter via VPN (keuze, standaard uit) | Lokale VPN die alleen DNS-vragen bekijkt. Strenger, maar dan kan er geen andere VPN naast | `dienst/FilterDienst.kt`, `kern/Dns.kt` |
| Nieuwe apps | Nieuwe app gaat dicht, leeftijd komt van de Play Store-pagina (Nederland), onder 18 gaat hij vanzelf open | `data/NieuweApps.kt`, `kern/Leeftijd.kt` |
| Blijven draaien | Vaste melding, controle bij ontgrendelen en elke 5 minuten, vangnet elk kwartier. Met WRITE_SECURE_SETTINGS (via adb) zet de app zijn eigen toegang weer aan | `dienst/Waak.kt`, `ui/Nodig.kt` |
| Slot | Losser maken komt in een wachtrij; strenger maken kan altijd meteen. Bij een permanent slot kan alleen een vergissing nog terug, na 72 uur (`Regels.mag`) | `kern/Regels.kt` |
| Herinneringen | Vers, hadith of uitspraak op het blokscherm en het beginscherm, zie `herinneringen.md` | `data/Herinneringen.kt` |

## Bouwen
Android SDK (platform 37) en Gradle 9.9.4. `versionCode` en `versionName` staan in `app/build.gradle.kts`; `versionCode` moet bij elke versie hoger zijn.

    python3 hulp/maak-lijsten.py app/src/main/assets   # nieuwste sitelijsten in de app
    python3 hulp/maak-woorden.py                       # app/src/main/assets/woorden.tsv
    gradle testDebugUnitTest :app:assembleRelease

De sleutel voor officiële versies staat niet in de repo. Zet hem als `app/proef.p12` neer (of wijs hem aan met `LTC_SLEUTEL`) en geef het wachtwoord mee in `LTC_SLEUTEL_WACHTWOORD`. Alleen met deze sleutel kan een nieuwe versie over de oude heen.

## Als iets niet meer blokkeert
Snapchat, Instagram en YouTube kunnen na een update hun schermdelen anders noemen. Pas dan de naam aan in `dienst/Schermen.kt`; kijk eerst of Scrolless de nieuwe naam al heeft.

## Licentie
GPL-3.0, want er zit werk uit GPL-3.0-projecten in (zie `referenties.md`).

## Updates in de app
De map `updates/` kijkt hooguit één keer per dag bij de releases op GitHub, downloadt de nieuwe versie als je daarop tikt en geeft hem aan Android. Dezelfde map zit in LTC Galerij en LTC Bestanden: verander je iets, doe het dan in alle drie. `proef.yml` speelt een update na op Android 13, 14 en 16.

Het slot houdt een update niet tegen: het installatiescherm bevat geen van de woorden waar `Bewaking` op let (`KernTest`). Op een echte telefoon van Xiaomi is dat nog niet nagekeken; die heeft een eigen installatiescherm.

## Uitgeven
1. Hoog `versionCode` en `versionName` op, en zet in `docs/nieuw.txt` wat de gebruiker ervan merkt.
2. Zet het op `main` en wacht tot `proef.yml` geslaagd is.
3. Draai `hulp/uitgeven.py` uit de repo ltc-website met de echte sleutel (SHA-256 begint met 3a4d7480). Die zet hem op de branch `uitgave`, en `uitgave.yml` maakt de release met `update.txt`.
