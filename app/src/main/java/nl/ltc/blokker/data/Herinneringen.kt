package nl.ltc.blokker.data

import android.content.Context
import java.time.LocalDate
import nl.ltc.blokker.kern.Herinnering

object Herinneringen {
    private var lijst: List<Herinnering>? = null

    private fun alle(c: Context) = lijst ?: c.assets.open("herinneringen.tsv").use { Herinnering.lees(it.readBytes().decodeToString()) }.also { lijst = it }

    fun willekeurig(c: Context) = alle(c).random()

    /** De hele dag dezelfde. */
    fun vanVandaag(c: Context) = alle(c).let { it[(LocalDate.now().toEpochDay() % it.size).toInt()] }
}
