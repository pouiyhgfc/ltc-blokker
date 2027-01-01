package nl.ltc.blokker.dienst

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import nl.ltc.blokker.MainActivity
import nl.ltc.blokker.R
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.Bewaking
import nl.ltc.blokker.kern.Schakel

/** De vaste melding en de waarschuwing als de blokker is gestopt. */
object Melding {
    const val STATUS = 1
    private const val ALARM = 2

    private fun beheer(c: Context) = c.getSystemService(NotificationManager::class.java)

    private fun basis(c: Context, kanaal: String) = Notification.Builder(c, kanaal)
        .setSmallIcon(R.drawable.ic_launcher_mono)
        .setContentIntent(PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))

    fun status(c: Context, aan: Boolean = WachtDienst.actief.value): Notification {
        beheer(c).createNotificationChannel(NotificationChannel("status", "Blocker status", NotificationManager.IMPORTANCE_LOW))
        val klaar = Opslag.nu.wachtrij.any { it.nogTeWachten(Opslag.moment()) <= 0 }
        return basis(c, "status").setContentTitle(if (aan) "Blocker is on" else "Blocker is not running")
            .setContentText(if (klaar) "Something you asked for is ready. Tap to see it." else null).setOngoing(true).build()
    }

    fun toonStatus(c: Context, aan: Boolean) = beheer(c).notify(STATUS, status(c, aan))

    fun waarschuw(c: Context) {
        beheer(c).createNotificationChannel(NotificationChannel("alarm", "Blocker stopped", NotificationManager.IMPORTANCE_HIGH))
        beheer(c).notify(
            ALARM,
            basis(c, "alarm").setContentTitle("The blocker has stopped").setContentText("Tap to turn it on again.")
                .setOnlyAlertOnce(true).setAutoCancel(true).build(),
        )
    }

    fun waarschuwingWeg(c: Context) = beheer(c).cancel(ALARM)
}

/**
 * Met het recht WRITE_SECURE_SETTINGS (eenmalig via adb te geven) kan de app zijn eigen toegang weer aanzetten als de telefoon
 * die heeft uitgezet of bevroren.
 */
object Herstel {
    fun mag(c: Context) = c.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    /** Uit en weer aan. Andere toegankelijkheidsdiensten blijven staan. */
    suspend fun probeer(c: Context) {
        val r = c.contentResolver
        val wij = ComponentName(c, WachtDienst::class.java)
        try {
            val anderen = Settings.Secure.getString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
                .split(':').filter { it.isNotBlank() && ComponentName.unflattenFromString(it) != wij }
            Settings.Secure.putString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, anderen.joinToString(":"))
            delay(1_000)
            Settings.Secure.putString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (anderen + wij.flattenToString()).joinToString(":"))
            Settings.Secure.putInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        } catch (e: SecurityException) {
            Log.w("LTC", "Herstellen mag niet", e)
        }
    }

    fun zetDns(c: Context): Boolean = try {
        Settings.Global.putString(c.contentResolver, "private_dns_specifier", Bewaking.GEZINS_DNS)
        Settings.Global.putString(c.contentResolver, "private_dns_mode", "hostname")
    } catch (e: SecurityException) {
        Log.w("LTC", "Privé-DNS zetten mag niet", e)
        false
    }
}

/** Houdt de app in leven met een vaste melding en kijkt of het blokkeren nog werkt. */
class WaakDienst : Service() {
    private val werk = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val schermAan = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            werk.launch { kijk(this@WaakDienst) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        registerReceiver(schermAan, IntentFilter(Intent.ACTION_USER_PRESENT))
        werk.launch {
            // Ook meteen opnieuw kijken als automatisch herstel net is aangezet
            combine(WachtDienst.actief, Opslag.instellingen.map { Schakel.HERSTEL in it.aan }.distinctUntilChanged(), ::Pair).collectLatest { (aan, _) ->
                if (!aan) delay(WACHT)
                while (true) {
                    kijk(this@WaakDienst)
                    delay(5 * 60_000)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, vlaggen: Int, id: Int): Int {
        startForeground(Melding.STATUS, Melding.status(this), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unregisterReceiver(schermAan)
        werk.cancel()
        super.onDestroy()
    }

    companion object {
        /** Na een herstart van de app koppelt Android de dienst zelf weer aan. Zolang niet meteen alarm slaan. */
        const val WACHT = 20_000L

        private fun bewaard(c: Context) = c.getSharedPreferences("waak", Context.MODE_PRIVATE)

        /** Pas waken als het blokkeren ooit heeft gewerkt, dus niet tijdens het instellen. */
        fun ooitAan(c: Context) = bewaard(c).getBoolean("ooit", false)

        fun onthoud(c: Context) = bewaard(c).edit().putBoolean("ooit", true).apply()

        fun start(c: Context) {
            if (!ooitAan(c)) return
            try {
                c.startForegroundService(Intent(c, WaakDienst::class.java))
            } catch (e: Exception) {
                Log.w("LTC", "Waken mag nu niet starten", e)
            }
        }

        suspend fun kijk(c: Context) {
            if (!ooitAan(c)) return
            if (!WachtDienst.actief.value && Herstel.mag(c) && Schakel.HERSTEL in Opslag.nu.aan) {
                Herstel.probeer(c)
                delay(8_000)
            }
            val aan = WachtDienst.actief.value
            if (aan) Melding.waarschuwingWeg(c) else Melding.waarschuw(c)
            Melding.toonStatus(c, aan)
        }
    }
}

/** Vangnet: is de hele app gestopt, dan start dit hem weer op en kijkt het opnieuw. */
@SuppressLint("SpecifyJobSchedulerIdRange")
class WaakTaak : JobService() {
    private val werk = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartJob(p: JobParameters): Boolean {
        WaakDienst.start(this)
        werk.launch {
            if (!WachtDienst.actief.value) delay(WaakDienst.WACHT)
            WaakDienst.kijk(this@WaakTaak)
            jobFinished(p, false)
        }
        return true
    }

    override fun onStopJob(p: JobParameters) = false

    override fun onDestroy() {
        werk.cancel()
        super.onDestroy()
    }

    companion object {
        fun plan(c: Context) {
            val planner = c.getSystemService(JobScheduler::class.java)
            if (planner.getPendingJob(2) != null) return
            planner.schedule(
                JobInfo.Builder(2, ComponentName(c, WaakTaak::class.java)).setPeriodic(15 * 60_000).setPersisted(true).build(),
            )
        }
    }
}
