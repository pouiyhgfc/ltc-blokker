package nl.ltc.blokker.kern

import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Herkent 18+ zoekopdrachten in alle talen op basis van de meertalige woordenlijst (woorden.tsv).
 * Staat naast [Woorden.is18]. Op Android laadt [nl.ltc.blokker.data.WoordenLader] de lijst op een achtergronddraad.
 */
object Zoek {
    private val parameters = setOf("q", "query", "p", "text", "wd", "search_query", "k", "keyword")
    internal val scheiding = Regex("""[^\p{L}\p{M}\p{N}]+""")

    @Volatile var lijst: Woordenlijst = Woordenlijst.leeg
        private set

    @Volatile private var jvmGeladen = false

    fun zet(nieuw: Woordenlijst) {
        lijst = nieuw
        jvmGeladen = true
    }

    /** Geeft de geladen woordenlijst terug; laadt in JVM-unit-tests éénmalig uit assets/woorden.tsv. */
    fun actieveLijst(): Woordenlijst {
        val huidig = lijst
        if (huidig !== Woordenlijst.leeg || jvmGeladen) return huidig
        if (System.getProperty("java.vm.name") == "Dalvik") return huidig
        synchronized(this) {
            if (lijst === Woordenlijst.leeg && !jvmGeladen) {
                jvmGeladen = true
                val bestand = listOf(File("src/main/assets/woorden.tsv"), File("app/src/main/assets/woorden.tsv"))
                    .firstOrNull { it.isFile }
                if (bestand != null) lijst = Woordenlijst.lees(bestand.readText(Charsets.UTF_8))
            }
            return lijst
        }
    }

    /**
     * Haalt de zoektekst uit de adresbalk: de waarde van q, query, p, text, wd, search_query, k of keyword
     * bij een echt adres, of de losse tekst als er geen adres staat.
     */
    fun zoektekst(adres: String): String? {
        val t = adres.trim()
        if (t.isEmpty() || t.startsWith("chrome://", ignoreCase = true) || t.startsWith("about:", ignoreCase = true)) {
            return null
        }
        val isAdres = Domein.uit(t) != null || (t.contains('?') && Domein.uit(t.substringBefore('?')) != null)
        if (!isAdres) return decodeerProcent(t, plusAlsSpatie = false)

        val naVraag = if ('?' in t) t.substringAfter('?').substringBefore('#') else ""
        val uitQuery = zoekParameter(naVraag)
        if (uitQuery != null) return uitQuery
        if ('#' in t) {
            val naHek = t.substringAfter('#')
            val fragQuery = if ('?' in naHek) naHek.substringAfter('?') else naHek
            return zoekParameter(fragQuery)
        }
        return null
    }

    /** Alle zoekvelden samen: met alleen het eerste zou ?p=x&q=… erlangs glippen. */
    private fun zoekParameter(query: String): String? = query.split('&')
        .filter { it.substringBefore('=').lowercase() in parameters && '=' in it }
        .joinToString(" | ") { decodeerProcent(it.substringAfter('='), plusAlsSpatie = true) }
        .ifEmpty { null }

    internal fun decodeerProcent(tekst: String, plusAlsSpatie: Boolean): String {
        if ('%' !in tekst && (!plusAlsSpatie || '+' !in tekst)) return tekst
        val uit = ByteArrayOutputStream(tekst.length)
        var i = 0
        while (i < tekst.length) {
            val ch = tekst[i]
            if (plusAlsSpatie && ch == '+') {
                uit.write(' '.code)
                i++
            } else if (ch == '%' && i + 2 < tekst.length) {
                val h1 = hexWaarde(tekst[i + 1])
                val h2 = hexWaarde(tekst[i + 2])
                if (h1 >= 0 && h2 >= 0) {
                    uit.write((h1 shl 4) or h2)
                    i += 3
                } else {
                    uit.write('%'.code)
                    i++
                }
            } else {
                val bytes = ch.toString().toByteArray(Charsets.UTF_8)
                uit.write(bytes)
                i++
            }
        }
        return uit.toString(Charsets.UTF_8.name())
    }

    private fun hexWaarde(c: Char): Int = when (c) {
        in '0'..'9' -> c - '0'
        in 'a'..'f' -> c - 'a' + 10
        in 'A'..'F' -> c - 'A' + 10
        else -> -1
    }

    /** Staat er een woord in dat in zijn eentje al blokkeert? */
    fun heeftH(tekst: String): Boolean {
        val tokens = Kaal.kaal(tekst).split(scheiding).filter { it.isNotEmpty() }
        val treffers = ArrayList<Woord>()
        actieveLijst().zoekTokens(tokens, treffers)
        actieveLijst().zoekZonderSpaties(tokens.joinToString(" "), treffers)
        return treffers.any { it.soort == Soort.H }
    }

    fun is18(adres: String, woorden: Woordenlijst = actieveLijst()): Boolean {
        val ruw = zoektekst(adres) ?: return false
        val kale = Kaal.kaal(ruw)
        if (kale.isEmpty()) return false
        val tokens = kale.split(scheiding).filter { it.isNotEmpty() }

        val treffers = ArrayList<Woord>()
        woorden.zoekTokens(tokens, treffers)
        woorden.zoekZonderSpaties(tokens.joinToString(" "), treffers)

        // 1. Eén H is altijd dicht
        if (treffers.any { it.soort == Soort.H }) return true

        val paren = ArrayList<Pair<Woord, Woord>>()
        for (tok in tokens) woorden.zoekSamengesteld(tok, paren)

        val bs = treffers.filter { it.soort == Soort.B || it.soort == Soort.S }
        val pv = treffers.filter { it.soort == Soort.P || it.soort == Soort.V }
        val gs = treffers.filter { it.soort == Soort.G }

        // 2. B+P of B+V (G heft bloot nooit op)
        for (b in bs) {
            if (b.soort != Soort.B) continue
            for (x in pv) {
                if (paarMag(b, x)) return true
            }
        }
        for ((l, r) in paren) {
            if (l.soort == Soort.B && paarMag(l, r)) return true
        }

        // 3. S+V (alleen als er geen G bij hoort)
        for (s in bs) {
            if (s.soort != Soort.S) continue
            for (v in pv) {
                if (v.soort != Soort.V) continue
                if (paarMag(s, v) && !heeftG(s, v, gs)) return true
            }
        }
        for ((l, r) in paren) {
            if (l.soort == Soort.S && r.soort == Soort.V && paarMag(l, r) && !heeftG(l, r, gs)) return true
        }
        return false
    }

    private fun paarMag(eerste: Woord, tweede: Woord): Boolean {
        if (eerste.soort == Soort.B && eerste.botst && tweede.soort != Soort.P) return false
        // "video" en "film" zijn overal hetzelfde. Een los woord uit een kleine taal mag daar niet mee blokkeren; "naked" en "sex" wel.
        return eerste.taal == tweede.taal || (!eerste.botst && eerste.taal == "en")
    }

    private fun heeftG(eerste: Woord, tweede: Woord, gs: List<Woord>): Boolean =
        gs.any { it.taal == eerste.taal || it.taal == tweede.taal || it.taal == "en" }
}
