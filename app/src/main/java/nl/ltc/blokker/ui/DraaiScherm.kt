package nl.ltc.blokker.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.dienst.Herstel
import nl.ltc.blokker.dienst.WachtDienst
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Schakel
import nl.ltc.blokker.kern.Wijziging
import nl.ltc.blokker.ui.theme.LtcKleuren

/** Alles om de app aan de gang te houden, met de uitleg over ontwikkelaarsopties. */
@Composable
fun DraaiScherm(i: Instellingen, terug: () -> Unit) {
    val context = LocalContext.current
    val losser = losser()
    var tel by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tel++ }
    val mag = remember(tel) { Herstel.mag(context) }
    val dienst by WachtDienst.actief.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
        Balk("Keep it running", terug)
        Vlak {
            Rij { Tekst(if (dienst) "The blocker is running" else "The blocker is not running", if (dienst) null else "Follow the steps on the main screen.") }
            DoorRij("Show the setup steps again", "After a phone update, or if the blocker keeps stopping") {
                Nodig.opnieuw(context)
                terug()
            }
        }

        Kop("Automatic repair")
        Vlak {
            if (mag) {
                SchakelRij("Turn itself back on", "If your phone stops the blocker, it restarts within about half a minute.", Schakel.HERSTEL in i.aan) { aan ->
                    if (aan) Opslag.zet { it.copy(aan = it.aan + Schakel.HERSTEL) } else losser(Wijziging.Uitzetten(Schakel.HERSTEL))
                }
            } else {
                Rij { Tekst("Needs a permission", "You give it once with a computer. Follow the steps below.") }
            }
        }

        Kop("Developer options")
        Text(
            "You don't need these for blocking itself. Use them for automatic repair, or if the blocker keeps stopping.",
            Modifier.padding(start = 4.dp, end = 4.dp, bottom = 12.dp), style = MaterialTheme.typography.bodyMedium, color = LtcKleuren.neutraal,
        )
        Vlak {
            Uitleg("1. Show them", "Settings > About phone: tap OS version 7 times. Then open Additional settings > Developer options.")
            Uitleg("2. Check two settings", "Background process limit: Standard limit.\nDon't keep activities: off.")
            Uitleg(
                "3. Allow automatic repair (optional)",
                "Turn on USB debugging and USB debugging (Security settings). Xiaomi asks for a SIM card and a Mi account. Connect your phone to your computer and run this command there:",
            )
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val opdracht = "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
                SelectionContainer {
                    Text(
                        opdracht,
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LtcKleuren.vlak4).padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace,
                    )
                }
                StilleKnop("Copy") {
                    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("adb", opdracht))
                }
            }
            Uitleg("4. Turn USB debugging off again", "The permission stays. That is safer, and some banking apps don't open while it is on.")
        }
    }
}

@Composable
private fun Uitleg(titel: String, tekst: String) = Rij { Tekst(titel, tekst) }
