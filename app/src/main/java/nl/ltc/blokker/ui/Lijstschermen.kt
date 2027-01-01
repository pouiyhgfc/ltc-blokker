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
import nl.ltc.blokker.kern.Wijziging
import nl.ltc.blokker.ui.theme.LtcKleuren

/** Zonder deze apps kun je je telefoon niet meer gebruiken of de blokker niet meer regelen. */
private val nooitBlokkeren = setOf("com.android.settings", "com.android.dialer", "com.google.android.dialer", "com.android.contacts")

@Composable
fun AppsScherm(i: Instellingen, terug: () -> Unit) {
    val context = LocalContext.current
    val losser = losser()
    var zoek by rememberSaveable { mutableStateOf("") }
    val eerst = remember { i.apps }
    val apps by produceState<List<NieuweApps.Companion.App>?>(null) {
        value = withContext(Dispatchers.IO) {
            NieuweApps.geinstalleerd(context).filter { it.pakket !in nooitBlokkeren }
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
                        if (aan) Opslag.zet { it.copy(apps = it.apps + app.pakket) } else losser(Wijziging.AppVrij(app.pakket, app.naam))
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Balk("Your own sites", terug)
        SiteLijst("Always block", "tiktok.com", i.sites, { d -> Opslag.zet { it.copy(sites = it.sites + d) } }) { losser(Wijziging.SiteVrij(it)) }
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
        fout = d == null
        if (d != null) {
            erbij(d)
            tekst = ""
        }
    }
    Kop(titel)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Veld(tekst, { tekst = it; fout = false }, voorbeeld, voegToe) }
        Knop("Add", voegToe)
    }
    if (fout) Text("Enter an address, like tiktok.com", Modifier.padding(start = 4.dp, top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.accent)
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
fun SlotScherm(i: Instellingen, terug: () -> Unit) {
    val context = LocalContext.current
    val losser = losser()
    var tel by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tel++ }
    val beheerder = remember(tel) { Nodig.beheerder(context) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Balk("Lock", terug)
        Text(
            "With the lock on, you have to wait before you can turn something off. Making it stricter always works right away. The settings that turn off or uninstall the blocker close too, so finish the setup steps first.",
            Modifier.padding(4.dp, 4.dp, 4.dp, 14.dp), style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.neutraal,
        )
        Vlak {
            listOf(0, 1, 24, 72).forEach { uren ->
                Rij(
                    Modifier.selectable(i.slotUren == uren, role = Role.RadioButton) {
                        if (uren > i.slotUren) Opslag.zet { it.copy(slotUren = uren) } else if (uren < i.slotUren) losser(Wijziging.SlotLosser(uren))
                    },
                ) {
                    Tekst(if (uren == 0) "No lock" else "Wait ${duur(uren)}")
                    RadioButton(i.slotUren == uren, null)
                }
            }
        }
        Kop("Prevent uninstalling")
        Vlak {
            if (beheerder) Rij { Tekst("On", "Android won't uninstall the app while this is on.") }
            else DoorRij("Turn on", "Android asks you to make LTC Blokker a device admin.") { Nodig.open(context, Nodig.beheerVragen(context)) }
        }
    }
}
