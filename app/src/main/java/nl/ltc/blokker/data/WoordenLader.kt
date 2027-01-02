package nl.ltc.blokker.data

import android.content.Context
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import nl.ltc.blokker.kern.Woordenlijst
import nl.ltc.blokker.kern.Zoek

/** Laadt assets/woorden.tsv één keer en buiten de hoofddraad. */
object WoordenLader {
    private val gestart = AtomicBoolean(false)

    fun start(context: Context) {
        if (!gestart.compareAndSet(false, true)) return
        val app = context.applicationContext
        thread(isDaemon = true, name = "ltc-woorden") {
            try {
                val inhoud = app.assets.open("woorden.tsv").bufferedReader(Charsets.UTF_8).use { it.readText() }
                Zoek.zet(Woordenlijst.lees(inhoud))
            } catch (e: Exception) {
                Log.e("LTC", "Woordenlijst niet leesbaar", e)
            }
        }
    }
}
