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
    CompositionLocalProvider(LocalContentColor provides LtcKleuren.tekst, LocalTextStyle provides MaterialTheme.typography.bodyLarge) {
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
