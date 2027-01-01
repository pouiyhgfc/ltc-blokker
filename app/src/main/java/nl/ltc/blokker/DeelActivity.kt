package nl.ltc.blokker

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.Domein
import nl.ltc.blokker.kern.Regels

/** Deel een pagina vanuit de browser naar LTC Blokker en de site staat op slot. */
class DeelActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tekst = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val site = tekst.split(Regex("\\s+")).firstNotNullOfOrNull { w -> if ("://" in w || "." in w) Domein.uit(w) else null }?.removePrefix("www.")
        when {
            site == null -> klaar("No site found in what you shared")
            Domein.veelgebruikt(site) || Domein.teBreed(site) -> klaar("$site is used by many sites. Add it in LTC Blokker if you're sure.")
            // Eerst vragen: met het slot aan kun je het niet meteen terugdraaien, en andere apps kunnen dit scherm ook openen
            else -> AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(if (Opslag.nu.slotUren == Regels.PERMANENT) "Block $site permanently?" else "Block $site?")
                .setPositiveButton("Block") { _, _ ->
                    Opslag.zet { it.copy(sites = it.sites + site) }
                    klaar("$site is blocked")
                }
                .setNegativeButton("Cancel", null)
                .setOnDismissListener { finish() }
                .show()
        }
    }

    private fun klaar(melding: String) {
        Toast.makeText(this, melding, Toast.LENGTH_LONG).show()
        finish()
    }
}
