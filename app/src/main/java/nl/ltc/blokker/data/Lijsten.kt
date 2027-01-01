package nl.ltc.blokker.data

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.channels.FileChannel
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow
import nl.ltc.blokker.kern.HashLijst

data class LijstStand(val aantal: Int = 0, val bijgewerkt: Long = 0, val bezig: Boolean = false, val fout: Boolean = false)

/** De lijsten met 18+ sites. Er zit er een in de app; daarna haalt de app zelf nieuwe op bij de makers. */
object Lijsten {
    private class Bron(val naam: String, val adres: String, val minstens: Int)

    private val achttienBronnen = listOf(
        Bron("oisd", "https://nsfw.oisd.nl/domainswild2", 200_000),
        Bron("hagezi", "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/wildcard/nsfw-onlydomains.txt", 100_000),
    )
    private val dohBronnen = listOf(
        Bron("doh", "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/wildcard/doh-onlydomains.txt", 1_000),
    )

    private lateinit var app: Context

    @Volatile var achttien = HashLijst.leeg
        private set

    /** Eigen aanvulling op de lijsten van de makers. Zit vast in de app en gaat dus niet weg bij het bijwerken. */
    @Volatile var extra = HashLijst.leeg
        private set

    /** Adressen waarmee een browser het filter kan omzeilen door zelf versleuteld DNS te gebruiken. */
    @Volatile var omwegen = HashLijst.leeg
        private set

    val stand = MutableStateFlow(LijstStand())

    fun start(context: Context) {
        app = context.applicationContext
        laad()
    }

    private fun bestand(naam: String) = File(app.filesDir, "$naam.bin")

    private fun laad() {
        achttien = open("achttien")
        omwegen = open("doh")
        extra = open("extra")
        stand.value = LijstStand(achttien.aantal + extra.aantal, bestand("achttien").lastModified())
    }

    private fun open(naam: String): HashLijst {
        val eigen = bestand(naam)
        try {
            if (eigen.length() > 0) {
                return FileInputStream(eigen).use { HashLijst.van(it.channel.map(FileChannel.MapMode.READ_ONLY, 0, eigen.length())) }
            }
        } catch (e: Exception) {
            Log.e("LTC", "Lijst $naam niet leesbaar", e)
        }
        return app.assets.openFd("$naam.bin").use { fd ->
            FileInputStream(fd.fileDescriptor).use {
                HashLijst.van(it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.length))
            }
        }
    }

    /** Lukt één bron niet, dan blijft de oude lijst staan. Zo wordt de lijst nooit ongemerkt kleiner. */
    @Synchronized
    fun werkBij(): Boolean {
        stand.value = stand.value.copy(bezig = true, fout = false)
        return try {
            maak("achttien", achttienBronnen)
            maak("doh", dohBronnen)
            laad()
            true
        } catch (e: Exception) {
            Log.w("LTC", "Lijst niet bijgewerkt", e)
            stand.value = stand.value.copy(bezig = false, fout = true)
            false
        }
    }

    private fun maak(naam: String, bronnen: List<Bron>) {
        val delen = bronnen.map { File(app.cacheDir, "${it.naam}.txt") }
        try {
            bronnen.zip(delen).forEach { (bron, deel) ->
                haal(bron.adres, deel)
                val n = deel.useLines { r -> r.count { HashLijst.regel(it) != null } }
                check(n >= bron.minstens) { "${bron.naam} heeft maar $n regels" }
            }
            val lijst = HashLijst.maak(delen.asSequence().flatMap { f -> f.bufferedReader().lineSequence() })
            val tijdelijk = File(app.filesDir, "$naam.tmp")
            tijdelijk.outputStream().use { it.channel.write(lijst); it.fd.sync() }
            check(tijdelijk.renameTo(bestand(naam)))
        } finally {
            delen.forEach { it.delete() }
        }
    }

    private fun haal(adres: String, naar: File) {
        val v = URL(adres).openConnection() as HttpURLConnection
        v.connectTimeout = 20_000
        v.readTimeout = 60_000
        try {
            check(v.responseCode == 200) { "$adres geeft ${v.responseCode}" }
            v.inputStream.use { i -> naar.outputStream().use { i.copyTo(it) } }
        } finally {
            v.disconnect()
        }
    }
}

/** Ververst de lijsten eens per drie dagen, alleen op wifi. */
class LijstTaak : JobService() {
    override fun onStartJob(p: JobParameters): Boolean {
        thread { jobFinished(p, !Lijsten.werkBij()) }
        return true
    }

    override fun onStopJob(p: JobParameters) = true

    companion object {
        fun plan(context: Context) {
            val planner = context.getSystemService(JobScheduler::class.java)
            if (planner.getPendingJob(1) != null) return
            planner.schedule(
                JobInfo.Builder(1, ComponentName(context, LijstTaak::class.java))
                    .setPeriodic(3L * 24 * 3_600_000)
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
                    .setPersisted(true)
                    .build(),
            )
        }
    }
}
