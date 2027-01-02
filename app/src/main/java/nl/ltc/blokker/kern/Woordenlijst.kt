package nl.ltc.blokker.kern

enum class Soort { H, B, S, V, P, G, Z }

data class Woord(val taal: String, val soort: Soort, val tekst: String, val botst: Boolean)

/**
 * Ingelezen woordenlijst uit assets/woorden.tsv (taal, soort, woord, botst).
 * Talen zonder spaties (zh, yue, ja, th, lo, km, my) worden op eerste teken geïndexeerd.
 */
class Woordenlijst private constructor(
    val enkel: Map<String, List<Woord>>,
    val meer: Map<String, List<Woord>>,
    val maxWoorden: Int,
    private val zonderSpaties: Map<Char, List<Woord>>,
    val aantal: Int,
    val talen: Set<String>,
) {
    /** Zoekt losse woorden en meerwoord-regels op basis van kale tokens. */
    fun zoekTokens(tokens: List<String>, uit: MutableList<Woord>) {
        for (i in tokens.indices) {
            enkel[tokens[i]]?.let(uit::addAll)
            if (maxWoorden >= 2) {
                var zin = tokens[i]
                val tot = minOf(tokens.size, i + maxWoorden)
                for (j in i + 1 until tot) {
                    zin = "$zin ${tokens[j]}"
                    meer[zin]?.let(uit::addAll)
                }
            }
        }
    }

    /** Zoekt termen uit spatievrije schriften overal in een kale tekst. */
    fun zoekZonderSpaties(kaleTekst: String, uit: MutableList<Woord>) {
        if (zonderSpaties.isEmpty()) return
        for (i in kaleTekst.indices) {
            val ch = kaleTekst[i]
            val kandidaten = zonderSpaties[ch] ?: continue
            for (w in kandidaten) {
                if (kaleTekst.startsWith(w.tekst, i)) uit += w
            }
        }
    }

    /** Zoekt een B of S direct gevolgd door een V binnen één samengesteld woord (zoals "seksvideo"). */
    fun zoekSamengesteld(token: String, paren: MutableList<Pair<Woord, Woord>>) {
        if (token.length < 4 || token.any { it.code >= 0x0E00 && it.code in 0x0E00..0x17FF || it.code >= 0x2E80 }) return
        for (i in 2 until token.length - 1) {
            val links = enkel[token.substring(0, i)] ?: continue
            val rechts = enkel[token.substring(i)] ?: continue
            for (l in links) {
                if (l.soort != Soort.B && l.soort != Soort.S) continue
                for (r in rechts) {
                    if (r.soort == Soort.V) paren += l to r
                }
            }
        }
    }

    companion object {
        val ZONDER_SPATIES = setOf("zh", "yue", "ja", "th", "lo", "km", "my")
        val leeg = Woordenlijst(emptyMap(), emptyMap(), 0, emptyMap(), 0, emptySet())

        fun lees(inhoud: String): Woordenlijst {
            val enkel = HashMap<String, MutableList<Woord>>()
            val meer = HashMap<String, MutableList<Woord>>()
            val zonder = HashMap<Char, MutableList<Woord>>()
            val talen = HashSet<String>()
            var maxWoorden = 0
            var aantal = 0
            for (regel in inhoud.lineSequence()) {
                if (regel.isBlank() || regel.startsWith("#")) continue
                val delen = regel.split('\t')
                if (delen.size != 4) continue
                val taal = delen[0].trim()
                val soort = runCatching { Soort.valueOf(delen[1].trim()) }.getOrNull() ?: continue
                // Zelfde knippen als bij de zoektekst, anders past een woord met een streepje of apostrof nooit
                val tekst = Kaal.kaal(delen[2]).split(Zoek.scheiding).filter { it.isNotEmpty() }.joinToString(" ")
                if (tekst.isEmpty()) continue
                val botst = delen[3].trim() == "1"
                val woord = Woord(taal, soort, tekst, botst)
                aantal++
                if (taal != "*") talen += taal
                // Een woord als av女優 begint met gewone letters
                if (taal in ZONDER_SPATIES && tekst.any { it.code >= 0x0E00 }) {
                    zonder.getOrPut(tekst[0]) { ArrayList() } += woord
                } else if (' ' in tekst) {
                    val aantalWoorden = tekst.count { it == ' ' } + 1
                    if (aantalWoorden > maxWoorden) maxWoorden = aantalWoorden
                    meer.getOrPut(tekst) { ArrayList() } += woord
                } else {
                    enkel.getOrPut(tekst) { ArrayList() } += woord
                }
            }
            return Woordenlijst(enkel, meer, maxWoorden, zonder, aantal, talen)
        }
    }
}
