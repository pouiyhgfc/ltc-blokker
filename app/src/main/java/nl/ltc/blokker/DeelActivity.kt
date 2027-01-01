package nl.ltc.blokker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.Domein

/** Deel een pagina vanuit de browser naar LTC Blokker en de site staat op slot. */
class DeelActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tekst = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val site = tekst.split(Regex("\\s+")).firstNotNullOfOrNull { w -> if ("://" in w || "." in w) Domein.uit(w) else null }?.removePrefix("www.")
        val melding = when {
            site == null -> "No site found in what you shared"
            site in gedeeld -> "$site is used by many sites. Add it in LTC Blokker if you're sure."
            else -> {
                Opslag.zet { it.copy(sites = it.sites + site) }
                "$site is blocked"
            }
        }
        Toast.makeText(this, melding, Toast.LENGTH_LONG).show()
        finish()
    }

    private companion object {
        /** Wie per ongeluk een zoekpagina deelt, wil niet heel Google kwijt zijn. */
        val gedeeld = setOf("google.com", "google.nl", "share.google", "bing.com", "duckduckgo.com", "youtube.com", "youtu.be", "wa.me", "t.me")
    }
}
