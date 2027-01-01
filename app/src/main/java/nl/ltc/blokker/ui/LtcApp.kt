package nl.ltc.blokker.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Wijziging
import nl.ltc.blokker.ui.theme.LtcKleuren

enum class Scherm { HOOFD, APPS, SITES, SLOT, DRAAIEN }

@Composable
fun LtcApp() {
    var scherm by rememberSaveable { mutableStateOf(Scherm.HOOFD) }
    val i by Opslag.instellingen.collectAsStateWithLifecycle()
    BackHandler(scherm != Scherm.HOOFD) { scherm = Scherm.HOOFD }
    var vraag by remember { mutableStateOf<Vraag?>(null) }
    vraag?.let { v ->
        AlertDialog(
            onDismissRequest = { vraag = null }, title = { Text(v.titel) }, text = { Text(v.uitleg) },
            confirmButton = { StilleKnop(v.knop) { vraag = null; v.actie() } }, dismissButton = { Knop("Cancel") { vraag = null } },
            containerColor = LtcKleuren.vlak3, textContentColor = LtcKleuren.tekst,
        )
    }
    CompositionLocalProvider(LokaleVraag provides { vraag = it }, LocalContentColor provides LtcKleuren.tekst, LocalTextStyle provides MaterialTheme.typography.bodyLarge) {
        Box(Modifier.fillMaxSize().background(LtcKleuren.vlak0).windowInsetsPadding(WindowInsets.safeDrawing)) {
            when (scherm) {
                Scherm.HOOFD -> HoofdScherm(i) { scherm = it }
                Scherm.APPS -> AppsScherm(i) { scherm = Scherm.HOOFD }
                Scherm.SITES -> SitesScherm(i) { scherm = Scherm.HOOFD }
                Scherm.DRAAIEN -> DraaiScherm(i) { scherm = Scherm.HOOFD }
                Scherm.SLOT -> SlotScherm(i) { scherm = Scherm.HOOFD }
            }
        }
    }
}

/** Een nieuwe blokkade bij een permanent slot is voorgoed. Daarom dan eerst een vraag, want een verkeerde tik is zo gemaakt. */
private class Vraag(val titel: String, val uitleg: String, val knop: String, val actie: () -> Unit)
private val LokaleVraag = staticCompositionLocalOf<(Vraag) -> Unit> { { } }

@Composable
fun strenger(): (String, () -> Unit) -> Unit {
    val stel = LokaleVraag.current
    return { wat, actie ->
        if (Opslag.nu.slotUren != Regels.PERMANENT) actie()
        else stel(Vraag("Block $wat permanently?", "Your lock is permanent, so you can't turn this off any more.", "Block permanently", actie))
    }
}

/** Een slot van meer dan drie dagen eerst laten bevestigen: 300 in plaats van 30 is snel getypt. */
@Composable
fun langSlot(): (Int, () -> Unit) -> Unit {
    val stel = LokaleVraag.current
    return { uren, actie ->
        if (uren <= 72) actie()
        else stel(Vraag("Wait ${duur(uren)}?", "From now on, turning something off takes ${duur(uren)}. You can't make this shorter without waiting that long.", "Lock for ${duur(uren)}", actie))
    }
}

/** Losser maken: meteen zonder slot, anders in de wachtrij met uitleg. */
@Composable
fun losser(): (Wijziging) -> Unit {
    val context = LocalContext.current
    return { w ->
        val uren = Regels.wachtUren(Opslag.nu)
        val melding = when {
            uren == 0 -> null
            Opslag.mag(w) -> "Possible in ${duur(uren)}. You'll find it at the top of the main screen."
            else -> "The lock is permanent. This can't be turned off any more."
        }
        Opslag.vraag(w)
        melding?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }
}

fun duur(uren: Int) = when {
    uren == 1 -> "1 hour"
    uren <= 24 -> "$uren hours"
    else -> "${uren / 24} days"
}
