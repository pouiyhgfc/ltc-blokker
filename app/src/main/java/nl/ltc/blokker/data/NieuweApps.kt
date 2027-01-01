package nl.ltc.blokker.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.telecom.TelecomManager
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import nl.ltc.blokker.kern.Leeftijd
import nl.ltc.blokker.kern.NieuweApp
import nl.ltc.blokker.kern.Schakel

/**
 * Elke nieuwe app gaat eerst dicht. Daarna leest de app de leeftijdsgrens op de Play Store-pagina: is die lager dan 18, dan gaat
 * hij vanzelf open. Is hij 18+ of niet te vinden, dan blijft hij dicht tot je hem goedkeurt.
 */
class NieuweApps(private val context: Context) : LauncherApps.Callback() {
    private val werk = Executors.newSingleThreadScheduledExecutor()
    private val apps = context.getSystemService(LauncherApps::class.java)

    /** Apps waarvoor al een nieuwe poging klaarstaat, en hoe vaak het al mislukte. Alleen gebruikt binnen [werk]. */
    private val gepland = HashSet<String>()
    private val mislukt = HashMap<String, Int>()

    fun start() {
        apps.registerCallback(this, Handler(Looper.getMainLooper()))
        // Ook apps die erbij kwamen terwijl de dienst uit stond
        werk.execute(::kijkAlles)
        werk.scheduleWithFixedDelay(::kijkAlles, 15, 15, TimeUnit.MINUTES)
    }

    fun stop() {
        apps.unregisterCallback(this)
        werk.shutdownNow()
    }

    override fun onPackageAdded(pakket: String, gebruiker: UserHandle) {
        werk.execute(::kijkAlles)
    }

    override fun onPackageRemoved(pakket: String, gebruiker: UserHandle) {
        werk.schedule(::kijkAlles, 20, TimeUnit.SECONDS)
    }

    override fun onPackageChanged(pakket: String, gebruiker: UserHandle) = Unit
    override fun onPackagesAvailable(pakketten: Array<out String>, gebruiker: UserHandle, vervangen: Boolean) = Unit
    override fun onPackagesUnavailable(pakketten: Array<out String>, gebruiker: UserHandle, vervangen: Boolean) = Unit

    private fun kijkAlles() {
        try {
            val erOp = geinstalleerd(context).associateBy { it.pakket }
            Opslag.zet { i ->
                val bekend = i.bekend
                when {
                    // De eerste keer telt alles wat er al staat als bekend
                    bekend == null -> i.copy(bekend = erOp.keys.toSet())
                    Schakel.APPS18 !in i.aan -> i.copy(bekend = erOp.keys.toSet(), nieuw = i.nieuw.filterKeys { it in erOp })
                    else -> {
                        val erbij = erOp.values.filter { it.pakket !in bekend && it.pakket !in i.nieuw && !it.vertrouwd }
                        i.copy(
                            // Verwijderde apps vergeten, zodat opnieuw installeren weer een controle geeft
                            bekend = (bekend + erOp.values.filter { it.vertrouwd }.map { it.pakket }).filter { it in erOp }.toSet(),
                            nieuw = i.nieuw.filterKeys { it in erOp } + erbij.associate { it.pakket to NieuweApp(it.naam, CONTROLE) },
                        )
                    }
                }
            }
            mislukt.keys.retainAll(Opslag.nu.nieuw.keys)
            Opslag.nu.nieuw.filter { (p, a) -> p !in gepland && (a.reden == CONTROLE || a.reden == GEEN_INTERNET) }.forEach { (pakket, app) -> beoordeel(pakket, app) }
        } catch (e: Exception) {
            Log.e("LTC", "Nieuwe apps nakijken mislukt", e)
        }
    }

    private fun beoordeel(pakket: String, app: NieuweApp) {
        val (oordeel, reden) = try {
            val v = URL("https://play.google.com/store/apps/details?id=$pakket&hl=en&gl=NL").openConnection() as HttpURLConnection
            v.connectTimeout = 15_000
            v.readTimeout = 20_000
            try {
                when (v.responseCode) {
                    200 -> Leeftijd.uitPagina(v.inputStream.bufferedReader().readText())
                        .let { (o, grens) -> o to if (o == Leeftijd.Oordeel.ACHTTIEN) "Play Store: $grens" else GEEN_GRENS }
                    404 -> Leeftijd.Oordeel.ONBEKEND to NIET_IN_STORE
                    else -> Leeftijd.Oordeel.ONBEKEND to GEEN_INTERNET
                }
            } finally {
                v.disconnect()
            }
        } catch (e: java.io.IOException) {
            Leeftijd.Oordeel.ONBEKEND to GEEN_INTERNET
        }
        Opslag.zet { i ->
            when {
                pakket !in i.nieuw -> i
                oordeel == Leeftijd.Oordeel.GOED -> i.copy(nieuw = i.nieuw - pakket, bekend = i.bekend.orEmpty() + pakket)
                else -> i.copy(nieuw = i.nieuw + (pakket to app.copy(reden = reden)))
            }
        }
        if (reden != GEEN_INTERNET) {
            mislukt -= pakket
            return
        }
        // Steeds wat langer wachten, tot hooguit drie minuten: is er weer internet, dan moet de app snel open
        val keer = (mislukt[pakket] ?: 0) + 1
        mislukt[pakket] = keer
        gepland += pakket
        werk.schedule({
            gepland -= pakket
            if (pakket in Opslag.nu.nieuw) beoordeel(pakket, app)
        }, minOf(keer, 3).toLong(), TimeUnit.MINUTES)
    }

    companion object {
        const val CONTROLE = "Checking the age rating"
        const val GEEN_INTERNET = "Not checked yet: no connection"
        const val NIET_IN_STORE = "Not in the Play Store"
        const val GEEN_GRENS = "No age rating found"

        /** Zo heetten de redenen in versie 0.1 en 0.2. Zonder omzetten zou een app in de wacht nooit meer nagekeken worden. */
        val oudeRedenen = mapOf(
            "Leeftijd wordt nagekeken" to CONTROLE, "Nog niet nagekeken: geen verbinding" to GEEN_INTERNET,
            "Staat niet in de Play Store" to NIET_IN_STORE, "Geen leeftijd gevonden" to GEEN_GRENS,
        )

        class App(val pakket: String, val naam: String, val vertrouwd: Boolean)

        /** Zonder deze apps kun je je telefoon niet meer gebruiken of de blokker niet meer regelen. */
        fun onmisbaar(context: Context): Set<String> = setOfNotNull(
            "com.android.settings", "com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer", "com.android.contacts",
            context.packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo?.packageName,
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage,
        )

        fun geinstalleerd(context: Context): List<App> {
            val pm = context.packageManager
            return pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                .map { it.activityInfo.applicationInfo }.distinctBy { it.packageName }
                .filter { it.packageName != context.packageName }
                .map {
                    val systeem = it.flags and ApplicationInfo.FLAG_SYSTEM != 0
                    App(it.packageName, pm.getApplicationLabel(it).toString(), systeem || it.packageName.startsWith("nl.ltc."))
                }
        }
    }
}
