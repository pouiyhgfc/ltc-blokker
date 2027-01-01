package nl.ltc.blokker.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nl.ltc.blokker.data.NieuweApps
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.Domein
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Wijziging
import nl.ltc.blokker.ui.theme.LtcKleuren

@Composable
fun AppsScherm(i: Instellingen, terug: () -> Unit) {
    val context = LocalContext.current
    val losser = losser()
    val strenger = strenger()
    var zoek by rememberSaveable { mutableStateOf("") }
    val eerst = remember { i.apps }
    val apps by produceState<List<NieuweApps.Companion.App>?>(null) {
        value = withContext(Dispatchers.IO) {
            val nooit = NieuweApps.onmisbaar(context)
            NieuweApps.geinstalleerd(context).filter { it.pakket !in nooit }
                .sortedWith(compareBy({ it.pakket !in eerst }, { it.naam.lowercase() }))
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Balk("Blocked apps", terug)
        Veld(zoek, { zoek = it }, "Search for an app")
        LazyColumn(Modifier.fillMaxSize().padding(top = 8.dp)) {
            items(apps.orEmpty().filter { it.naam.contains(zoek.trim(), ignoreCase = true) }, key = { it.pakket }) { app ->
                val dicht = app.pakket in i.apps
                Rij(
                    Modifier.toggleable(dicht, role = Role.Checkbox) { aan ->
                        if (aan) strenger(app.naam) { Opslag.zet { it.copy(apps = it.apps + app.pakket) } } else losser(Wijziging.AppVrij(app.pakket, app.naam))
                    },
                ) {
                    Icoon(app.pakket)
                    Tekst(app.naam)
                    Checkbox(dicht, null, colors = CheckboxDefaults.colors(uncheckedColor = LtcKleuren.neutraal))
                }
            }
        }
    }
}

@Composable
private fun Icoon(pakket: String) {
    val context = LocalContext.current
    val beeld by produceState<Bitmap?>(null, pakket) {
        value = withContext(Dispatchers.IO) {
            try {
                context.packageManager.getApplicationIcon(pakket).toBitmap(120, 120)
            } catch (_: Exception) {
                null
            }
        }
    }
    Box(Modifier.size(40.dp)) { beeld?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize()) } }
}

@Composable
private fun Veld(waarde: String, zet: (String) -> Unit, uitleg: String, klaar: (() -> Unit)? = null) = OutlinedTextField(
    waarde, zet, Modifier.fillMaxWidth(),
    placeholder = { Text(uitleg) }, singleLine = true, shape = RoundedCornerShape(16.dp),
    keyboardOptions = KeyboardOptions(
        autoCorrectEnabled = false,
        keyboardType = if (klaar != null) KeyboardType.Uri else KeyboardType.Text,
        imeAction = if (klaar != null) ImeAction.Done else ImeAction.Search,
    ),
    keyboardActions = KeyboardActions(onDone = { klaar?.invoke() }),
)

@Composable
fun SitesScherm(i: Instellingen, terug: () -> Unit) {
    val losser = losser()
    val strenger = strenger()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Balk("Your own sites", terug)
        SiteLijst("Always block", "tiktok.com", i.sites, { d -> strenger(d) { Opslag.zet { it.copy(sites = it.sites + d) } } }) { losser(Wijziging.SiteVrij(it)) }
        SiteLijst("Never block as 18+", "Site blocked by mistake", i.uitzonderingen, { losser(Wijziging.Uitzondering(it)) }) { d ->
            Opslag.zet { it.copy(uitzonderingen = it.uitzonderingen - d) }
        }
    }
}

@Composable
private fun SiteLijst(titel: String, voorbeeld: String, sites: Set<String>, erbij: (String) -> Unit, weg: (String) -> Unit) {
    var tekst by rememberSaveable { mutableStateOf("") }
    var fout by remember { mutableStateOf(false) }
    val voegToe = {
        val d = Domein.uit(tekst)?.removePrefix("www.")
        fout = d == null || Domein.teBreed(d)
        if (d != null && !fout) {
            erbij(d)
            tekst = ""
        }
    }
    Kop(titel)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Veld(tekst, { tekst = it; fout = false }, voorbeeld, voegToe) }
        Knop("Add", voegToe)
    }
    if (fout) Text("Enter the address of one site, like tiktok.com", Modifier.padding(start = 4.dp, top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.accent)
    if (sites.isNotEmpty()) {
        Box(Modifier.padding(top = 10.dp)) {
            Vlak {
                sites.sorted().forEach { d ->
                    Rij {
                        Tekst(d)
                        StilleKnop("Remove") { weg(d) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Keuze(titel: String, uitleg: String?, gekozen: Boolean, klik: () -> Unit) =
    Rij(Modifier.selectable(gekozen, role = Role.RadioButton, onClick = klik)) {
        Tekst(titel, uitleg)
        RadioButton(gekozen, null)
    }

@Composable
fun SlotScherm(i: Instellingen, terug: () -> Unit) {
    val context = LocalContext.current
    val losser = losser()
    var tel by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tel++ }
    val beheerder = remember(tel) { Nodig.beheerder(context) }
    val vast = listOf(0, 1, 24, 72)
    val langSlot = langSlot()
    var dagenOpen by rememberSaveable { mutableStateOf(false) }
    var dagen by rememberSaveable { mutableStateOf("") }
    var vraagPermanent by rememberSaveable { mutableStateOf(false) }
    val kies = { uren: Int -> if (uren > i.slotUren) langSlot(uren) { Opslag.slotStrenger(uren) } else if (uren < i.slotUren) losser(Wijziging.SlotLosser(uren)) }
    if (vraagPermanent) {
        AlertDialog(
            onDismissRequest = { vraagPermanent = false },
            title = { Text("Lock permanently?") },
            text = {
                Text(
                    "You can never turn off or unblock what you block, now or later, and you can't undo this in the app.\n\n" +
                        "A normal site or new app that gets blocked by mistake can still be allowed after 3 days. " +
                        "Browsers the app can't read stay blocked, unless you allow them first.\n\n" +
                        "The only way back is a computer or a factory reset. Try a normal lock for a few days first.",
                )
            },
            confirmButton = { StilleKnop("Lock permanently") { vraagPermanent = false; Opslag.slotStrenger(Regels.PERMANENT) } },
            dismissButton = { Knop("Cancel") { vraagPermanent = false } },
            containerColor = LtcKleuren.vlak3, textContentColor = LtcKleuren.tekst,
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Balk("Lock", terug)
        Text(
            "With the lock on, you have to wait before you can turn something off. Making it stricter always works right away. The settings that turn off or uninstall the blocker close too, so finish the setup steps first.",
            Modifier.padding(4.dp, 4.dp, 4.dp, 14.dp), style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.neutraal,
        )
        Vlak {
            vast.forEach { uren ->
                Keuze(if (uren == 0) "No lock" else "Wait ${duur(uren)}", null, i.slotUren == uren) { kies(uren) }
            }
            val eigen = i.slotUren !in vast && i.slotUren != Regels.PERMANENT
            Keuze("Your own number of days", if (eigen) "Wait ${duur(i.slotUren)}" else null, eigen) { dagenOpen = !dagenOpen }
            if (dagenOpen) {
                Row(Modifier.padding(16.dp, 0.dp, 16.dp, 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        dagen, { t -> dagen = t.filter { it.isDigit() }.take(3) }, Modifier.weight(1f),
                        placeholder = { Text("1 to 365 days") }, singleLine = true, shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    )
                    Knop("Set") {
                        dagen.toIntOrNull()?.takeIf { it in 1..365 }?.let {
                            kies(it * 24)
                            dagen = ""
                            dagenOpen = false
                        }
                    }
                }
            }
            Keuze("Permanent", "Your blocks can't be turned off any more", i.slotUren == Regels.PERMANENT) {
                if (i.slotUren != Regels.PERMANENT) vraagPermanent = true
            }
        }
        Kop("Prevent uninstalling")
        Vlak {
            if (beheerder) Rij { Tekst("On", "Android won't uninstall the app while this is on.") }
            else DoorRij("Turn on", "Android asks you to make LTC Blokker a device admin.") { Nodig.open(context, Nodig.beheerVragen(context)) }
        }
    }
}
