package nl.ltc.blokker.data

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.util.AtomicFile
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import nl.ltc.blokker.kern.Inlezen
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Moment
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Verzoek
import nl.ltc.blokker.kern.Wijziging

/** Alle instellingen in één bestand. Elke wijziging staat meteen op schijf. */
object Opslag {
    private lateinit var bestand: AtomicFile
    private lateinit var app: Context
    private val stroom = MutableStateFlow(Instellingen())
    val instellingen: StateFlow<Instellingen> = stroom.asStateFlow()
    val nu get() = stroom.value

    fun start(context: Context) {
        app = context.applicationContext
        bestand = AtomicFile(File(app.filesDir, "instellingen.json"))
        if (!bestand.baseFile.exists()) return
        // Van de laatste goede stand blijft een kopie staan. Is het bestand stuk, dan ben je zo niet al je blokkades en het slot kwijt.
        val kopie = File(app.filesDir, "instellingen-vorige.json")
        stroom.value = try {
            val tekst = bestand.readFully().decodeToString()
            Inlezen.lees(tekst).also { schrijf(AtomicFile(kopie), tekst) }
        } catch (e: Exception) {
            Log.e("LTC", "Instellingen niet leesbaar", e)
            try {
                bestand.baseFile.copyTo(File(app.filesDir, "instellingen-stuk.json"), overwrite = true)
                Inlezen.lees(AtomicFile(kopie).readFully().decodeToString())
            } catch (e2: Exception) {
                Log.e("LTC", "Ook geen bruikbare kopie", e2)
                Instellingen()
            }
        }.let { i -> i.copy(nieuw = i.nieuw.mapValues { (_, a) -> a.copy(reden = NieuweApps.oudeRedenen[a.reden] ?: a.reden) }) }
    }

    private fun schrijf(waar: AtomicFile, tekst: String) {
        var uit: FileOutputStream? = null
        try {
            uit = waar.startWrite()
            uit.write(tekst.encodeToByteArray())
            waar.finishWrite(uit)
        } catch (e: Exception) {
            waar.failWrite(uit)
            Log.e("LTC", "Instellingen niet opgeslagen", e)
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
        schrijf(bestand, Inlezen.schrijf(nieuw))
        stroom.value = nieuw
    }

    fun vraag(w: Wijziging) = zet { Regels.vraag(it, w, moment()) }
    fun toepassen(v: Verzoek) = zet { Regels.toepassen(it, v, moment()) }
    fun annuleer(v: Verzoek) = zet { Regels.annuleer(it, v) }
    fun opruimen() = zet { Regels.opruimen(it, moment()) }
}
