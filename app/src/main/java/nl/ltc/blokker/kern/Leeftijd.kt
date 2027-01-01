package nl.ltc.blokker.kern

/** De leeftijdsgrens van een app volgens de Play Store. */
object Leeftijd {
    enum class Oordeel { GOED, ACHTTIEN, ONBEKEND }

    private val inPagina = Regex(""""contentRating"\s*:\s*"([^"]*)"""")
    private val achttien = Regex(
        """pegi 18|usk[^0-9]{0,12}18|(^|[^0-9])18\s?\+|(^|[^0-9])18 (jaar )?(en ouder|and up|and over)|vanaf 18|mature 17\+|adults? only|alleen (voor )?volwassenen""",
        RegexOption.IGNORE_CASE,
    )

    fun uitPagina(html: String): Pair<Oordeel, String> {
        val grens = inPagina.find(html)?.groupValues?.get(1)?.takeIf { it.isNotBlank() } ?: return Oordeel.ONBEKEND to ""
        // "Unrated" betekent dat niemand hem heeft beoordeeld
        if (grens.contains("unrated", ignoreCase = true)) return Oordeel.ONBEKEND to grens
        return (if (achttien.containsMatchIn(grens)) Oordeel.ACHTTIEN else Oordeel.GOED) to grens
    }

    /**
     * Kijkt of de Play Store een app van 18+ toont. Alleen korte teksten tellen, anders telt "18+" midden in een beschrijving mee.
     * Staan er meer grenzen op het scherm, dan is het een lijst en geen pagina van één app.
     */
    fun appPaginaIs18(teksten: Collection<String>): Boolean {
        val kort = teksten.filter { it.length <= 32 && achttien.containsMatchIn(it) }
        return kort.isNotEmpty() && kort.map { it.lowercase().filter(Char::isDigit) }.distinct().size == 1
    }
}
