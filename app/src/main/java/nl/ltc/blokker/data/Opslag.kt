package nl.ltc.blokker.data

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.util.AtomicFile
import android.util.Log
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Moment
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Verzoek
import nl.ltc.blokker.kern.Wijziging

/** Alle instellingen in één bestand. Elke wijziging staat meteen op schijf. */
object Opslag {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private lateinit var bestand: AtomicFile
    private lateinit var app: Context
    private val stroom = MutableStateFlow(Instellingen())
    val instellingen: StateFlow<Instellingen> = stroom.asStateFlow()
    val nu get() = stroom.value

    fun start(context: Context) {
        app = context.applicationContext
        bestand = AtomicFile(File(app.filesDir, "instellingen.json"))
        if (bestand.baseFile.exists()) {
            try {
                stroom.value = json.decodeFromString<Instellingen>(bestand.readFully().decodeToString()).let { i ->
                    i.copy(nieuw = i.nieuw.mapValues { (_, a) -> a.copy(reden = NieuweApps.oudeRedenen[a.reden] ?: a.reden) })
                }
            } catch (e: Exception) {
                Log.e("LTC", "Instellingen niet leesbaar", e)
            }
        }
    }

    fun moment() = Moment(
        klok = System.currentTimeMillis(),
        sindsStart = SystemClock.elapsedRealtime(),
        start = Settings.Global.getInt(app.contentResolver, Settings.Global.BOOT_COUNT, 0),
    )

    /** Voor strenger maken en bijhouden. Losser maken gaat altijd via [vraag]. */
    @Synchronized
    fun zet(wijzig: (Instellingen) -> Instellingen) {
        val oud = stroom.value
        val nieuw = wijzig(oud)
        if (nieuw == oud) return
        val uit = bestand.startWrite()
        try {
            uit.write(json.encodeToString(Instellingen.serializer(), nieuw).encodeToByteArray())
            bestand.finishWrite(uit)
        } catch (e: Exception) {
            bestand.failWrite(uit)
            Log.e("LTC", "Instellingen niet opgeslagen", e)
        }
        stroom.value = nieuw
    }

    fun vraag(w: Wijziging) = zet { Regels.vraag(it, w, moment()) }
    fun toepassen(v: Verzoek) = zet { Regels.toepassen(it, v, moment()) }
    fun annuleer(v: Verzoek) = zet { Regels.annuleer(it, v) }
    fun opruimen() = zet { Regels.opruimen(it, moment()) }
}
