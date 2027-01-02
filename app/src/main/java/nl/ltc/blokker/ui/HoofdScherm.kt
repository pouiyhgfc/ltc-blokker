package nl.ltc.blokker.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread
import kotlinx.coroutines.delay
import nl.ltc.blokker.R
import nl.ltc.blokker.data.Herinneringen
import nl.ltc.blokker.data.Lijsten
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.dienst.FilterDienst
import nl.ltc.blokker.dienst.WachtDienst
import nl.ltc.blokker.dienst.WaakDienst
import nl.ltc.blokker.dienst.filterWerkt
import nl.ltc.blokker.dienst.onleesbareBrowsers
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Schakel
import nl.ltc.blokker.kern.Verzoek
import nl.ltc.blokker.kern.Wijziging
import nl.ltc.blokker.ui.theme.LtcKleuren
import nl.ltc.updates.Taal
import nl.ltc.updates.UpdateInstelling
import nl.ltc.updates.UpdateRegel

@Composable
fun HoofdScherm(i: Instellingen, ga: (Scherm) -> Unit) {
    val context = LocalContext.current
    var tel by remember { mutableIntStateOf(0) }
    var stappen by remember { mutableStateOf(emptyList<Stap>()) }
    // Terug uit de Android-instellingen: opnieuw kijken wat er nog moet
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tel++ }
    val dienst by WachtDienst.actief.collectAsStateWithLifecycle()
    val filter by FilterDienst.actief.collectAsStateWithLifecycle()
    LaunchedEffect(tel, i.filterNodig, dienst, filter) {
        FilterDienst.gelijkzetten(context)
        WaakDienst.start(context)
        stappen = Nodig.stappen(context, i, dienst)
    }
    val browsers = remember(tel) { onleesbareBrowsers(context) }
    val filterWerkt = remember(tel, filter) { filterWerkt(context) }
    val losser = losser()
    val strenger = strenger()
    fun zet(s: Schakel, aan: Boolean) = if (aan) strenger(s.naam) { Opslag.zet { it.copy(aan = it.aan + s) } } else losser(Wijziging.Uitzetten(s))

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Text("LTC Blokker", Modifier.padding(start = 4.dp, top = 20.dp, bottom = 14.dp), style = MaterialTheme.typography.headlineMedium)
        UpdateRegel(Taal.EN, Modifier.padding(bottom = 10.dp))
        if (stappen.isEmpty()) {
            Vlak {
                Rij {
                    Icon(painterResource(R.drawable.ic_vink), null, tint = LtcKleuren.accent)
                    Tekst("Everything is set up", when (i.slotUren) {
                        0 -> null
                        Regels.PERMANENT -> "The lock is permanent."
                        else -> "The lock is on: loosening takes ${duur(i.slotUren)}."
                    })
                }
            }
        } else {
            StapKaart(stappen.first(), stappen.size) { tel++ }
        }

        if (i.wachtrij.isNotEmpty()) Wachtrij(i.wachtrij)

        Kop("Apps")
        Vlak {
            DoorRij("Blocked apps", if (i.apps.isEmpty()) "None yet" else "${i.apps.size} blocked") { ga(Scherm.APPS) }
            SchakelRij("New 18+ apps", "Checks the age rating in the Play Store", Schakel.APPS18 in i.aan) { zet(Schakel.APPS18, it) }
            if (Schakel.APPS18 in i.aan) i.nieuw.forEach { (pakket, app) ->
                Rij {
                    Tekst(app.naam, app.reden)
                    StilleKnop("Allow") { losser(Wijziging.NieuweAppGoed(pakket, app.naam)) }
                }
            }
        }

        Kop("Scrolling")
        Vlak {
            SchakelRij("Snapchat Spotlight", "Chats and camera keep working", Schakel.SPOTLIGHT in i.aan) { zet(Schakel.SPOTLIGHT, it) }
            SchakelRij("Snapchat Stories", "May also close photos in your chats", Schakel.SNAP_STORIES in i.aan) { zet(Schakel.SNAP_STORIES, it) }
            SchakelRij("Instagram Reels", null, Schakel.REELS in i.aan) { zet(Schakel.REELS, it) }
            SchakelRij("YouTube Shorts", null, Schakel.SHORTS in i.aan) { zet(Schakel.SHORTS, it) }
        }

        Kop("Websites")
        val lijst by Lijsten.stand.collectAsStateWithLifecycle()
        Vlak {
            SchakelRij("18+ sites", "Checks the address and the words on the page", Schakel.SITES18 in i.aan) { zet(Schakel.SITES18, it) }
            browsers.filterKeys { i.browserDicht(it, filterWerkt) }.forEach { (pakket, naam) ->
                Rij {
                    Tekst("$naam is blocked", "18+ sites can't be recognised here")
                    StilleKnop("Allow") { losser(Wijziging.BrowserGoed(pakket, naam)) }
                }
            }
            DoorRij("Your own sites", if (i.sites.isEmpty()) "Or share a site from your browser to LTC Blokker" else "${i.sites.size} blocked") { ga(Scherm.SITES) }
            Rij {
                val aantal = NumberFormat.getIntegerInstance(Locale.ENGLISH).format(lijst.aantal)
                Tekst(
                    "$aantal sites on the list",
                    when {
                        lijst.bezig -> "Updating"
                        lijst.fout -> "Update failed. The old list still works."
                        lijst.bijgewerkt > 0 -> "Updated on " + SimpleDateFormat("d MMMM", Locale.ENGLISH).format(Date(lijst.bijgewerkt))
                        else -> "Updates itself on Wi-Fi"
                    },
                )
                if (!lijst.bezig) StilleKnop("Update") { thread { Lijsten.werkBij() } }
            }
        }

        if (i.sitesDicht) {
            Box(Modifier.padding(top = 10.dp)) {
                Vlak {
                    SchakelRij(
                        "VPN filter", "Stricter: covers every browser and app. You can't use another VPN then.",
                        Schakel.VPNFILTER in i.aan,
                    ) { zet(Schakel.VPNFILTER, it) }
                }
            }
        }

        Kop("Lock")
        Vlak {
            DoorRij("Lock your blocks", when (i.slotUren) {
                0 -> "Off: you can turn everything off right away"
                Regels.PERMANENT -> "Permanent: your blocks can't be turned off"
                else -> "Turning off takes ${duur(i.slotUren)}"
            }) { ga(Scherm.SLOT) }
        }

        Kop("Reminders")
        Vlak {
            SchakelRij("Islamic reminders", "Quran, hadith and Ibn al-Qayyim, also on the block screen", i.herinneringen) { aan ->
                Opslag.zet { it.copy(herinneringen = aan) }
            }
            if (i.herinneringen) {
                val h = remember(tel) { Herinneringen.vanVandaag(context) }
                Column(Modifier.fillMaxWidth().padding(16.dp, 4.dp, 16.dp, 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        h.arabisch, Modifier.fillMaxWidth(), fontSize = 24.sp, lineHeight = 42.sp, fontFamily = FontFamily.Default,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl), textAlign = TextAlign.Start,
                    )
                    Text(h.vertaling, style = MaterialTheme.typography.bodyLarge)
                    Text(h.bron, style = MaterialTheme.typography.labelMedium, color = LtcKleuren.accent)
                }
            }
        }

        Kop("Setup")
        Vlak { DoorRij("Keep it running", "Automatic repair and developer options") { ga(Scherm.DRAAIEN) } }

        Kop("Updates")
        Vlak { UpdateInstelling(Taal.EN, Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) }
    }
}

@Composable
private fun StapKaart(s: Stap, nog: Int, ververs: () -> Unit) {
    val context = LocalContext.current
    // Na twee keer weigeren vraagt Android niets meer. Dan openen we het scherm met meldingen.
    val vraagRecht = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { gegeven ->
        if (!gegeven) s.intent?.let { Nodig.open(context, it) }
        ververs()
    }
    Vlak {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (nog == 1) "1 step left" else "$nog steps left", style = MaterialTheme.typography.labelMedium, color = LtcKleuren.accent)
            Text(s.titel, style = MaterialTheme.typography.titleLarge)
            Text(s.uitleg, style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.neutraal)
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                s.knop?.let { tekst ->
                    Knop(tekst) {
                        s.kopieer?.let { context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(s.titel, it)) }
                        when {
                            s.actie != null -> { s.actie(); ververs() }
                            s.recht != null -> vraagRecht.launch(s.recht)
                            s.intent != null -> Nodig.open(context, s.intent)
                        }
                    }
                }
                s.extra?.let { (tekst, intent) -> StilleKnop(tekst) { Nodig.open(context, intent) } }
                s.gedaan?.let { StilleKnop(s.gedaanTekst) { it(); ververs() } }
            }
        }
    }
}

@Composable
private fun Wachtrij(rij: List<Verzoek>) {
    var nu by remember { mutableStateOf(Opslag.moment()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000)
            nu = Opslag.moment()
        }
    }
    Kop("Requested")
    Vlak {
        rij.forEach { v ->
            val rest = v.nogTeWachten(nu)
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row { Tekst(omschrijf(v.wijziging), if (rest > 0) "Possible in ${wachttijd(rest)}" else if (v.dagenKlaar == 1) "Ready now, for one day" else "Ready now, for ${v.dagenKlaar} days") }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StilleKnop("Cancel") { Opslag.annuleer(v) }
                    if (rest <= 0) Knop("Apply") { Opslag.toepassen(v) }
                }
            }
        }
    }
}

private fun wachttijd(ms: Long): String {
    val minuten = (ms + 59_999) / 60_000
    val uren = minuten / 60
    val rest = minuten % 60
    return if (uren == 0L) "$minuten min" else if (rest == 0L) "$uren h" else "$uren h $rest min"
}

private fun omschrijf(w: Wijziging) = when (w) {
    is Wijziging.Uitzetten -> if (w.schakel == Schakel.HERSTEL || w.schakel == Schakel.VPNFILTER) "Turn off ${w.schakel.naam}" else "Stop blocking ${w.schakel.naam}"
    is Wijziging.AppVrij -> "Unblock ${w.naam}"
    is Wijziging.NieuweAppGoed -> "Allow ${w.naam}"
    is Wijziging.BrowserGoed -> "Allow ${w.naam}"
    is Wijziging.SiteVrij -> "Unblock ${w.domein}"
    is Wijziging.Uitzondering -> "Always allow ${w.domein}"
    is Wijziging.SlotLosser -> if (w.uren == 0) "Turn off the lock" else "Lock to ${duur(w.uren)}"
}
