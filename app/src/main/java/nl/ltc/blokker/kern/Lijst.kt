package nl.ltc.blokker.kern

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.LongBuffer

/** Domeinnamen netjes maken en vergelijken. */
object Domein {
    private val geldig = Regex("""([\p{L}\p{N}_]([\p{L}\p{N}_-]*[\p{L}\p{N}_])?\.)+[\p{L}][\p{L}\p{N}-]*[\p{L}\p{N}]""")

    /** Haalt de domeinnaam uit wat iemand typt of wat in een adresbalk staat. Null als het geen adres is. */
    fun uit(tekst: String): String? {
        var t = tekst.trim().lowercase()
        if (t.isEmpty() || t.any { it.isWhitespace() }) return null
        val schema = schema(t)
        if (schema.isNotEmpty() && schema != "http" && schema != "https") return null
        t = naSchema(t).substringBefore('/').substringBefore('?').substringBefore('#')
            .substringAfterLast('@').substringBefore(':').trimEnd('.')
        return t.takeIf { it.length <= 253 && geldig.matches(it) }
    }

    /**
     * Wat er voor :// staat, maar alleen vooraan. Chrome laat https:// weg, en dan kan de eerste :// van een ander adres
     * zijn: web.archive.org/web/2024/https://voorbeeld.nl.
     */
    private fun schema(adres: String) = adres.substringBefore("://", "").takeIf { s -> s.none { it in "/?#" } }.orEmpty()

    private fun naSchema(adres: String) = if (schema(adres).isEmpty()) adres else adres.substringAfter("://")

    /** a.b.nl geeft a.b.nl, b.nl. Alleen de laatste naam (nl) telt niet. */
    fun metOuders(domein: String): Sequence<String> = generateSequence(domein) { it.substringAfter('.', "") }
        .takeWhile { it.contains('.') }

    private val gedeeld = setOf("goo.gl", "share.google", "bing.com", "duckduckgo.com", "youtube.com", "youtu.be", "wa.me", "t.me")
    private val google = Regex("""(.+\.)?google\.[a-z]{2,3}(\.[a-z]{2})?""")

    /** Wie per ongeluk een zoekpagina deelt, wil niet heel Google of de Play Store kwijt zijn. */
    fun veelgebruikt(domein: String) = google.matches(domein) || valtOnder(domein, gedeeld)

    private val achtervoegsel = Regex("""(co|com|org|net|gov|edu|ac|or|ne|go|gob)\.[a-z]{2}""")
    private val verzamel = setOf("blogspot.com", "wordpress.com", "github.io", "web.app", "pages.dev", "netlify.app", "vercel.app", "weebly.com")

    /** Hier vallen duizenden losse sites onder, zoals co.uk of blogspot.com. */
    fun teBreed(domein: String) = achtervoegsel.matches(domein) || domein in verzamel

    fun valtOnder(domein: String, lijst: Set<String>) = lijst.isNotEmpty() && metOuders(domein).any { it in lijst }

    private val ingebedAdres = Regex("""https?://([^\s/?#&"'<>]+)""", RegexOption.IGNORE_CASE)
    private val archief = Regex("""^/web/[^/]+/(?:https?:/+)?([^/?#]+)""", RegexOption.IGNORE_CASE)
    private val translateU = Regex("""(?:[?&#]|^)u=([^&#]+)""", RegexOption.IGNORE_CASE)

    /**
     * Haalt verstopte domeinen uit proxy- en vertaaladressen:
     * - a-b--c-com.translate.goog wordt a.b-c.com ('--' is '-', '-' is '.')
     * - elk http:// of https:// verderop in het adres, ook met %-codes (en bij translate.google.* ook u= zonder schema)
     */
    fun verstopt(adres: String): List<String> {
        val buiten = uit(adres)
        val gevondene = LinkedHashSet<String>()

        fun voegToe(kandidaat: String?) {
            val d = kandidaat?.let(::uit) ?: return
            if (d != buiten) gevondene += d
            if (d.endsWith(".translate.goog")) {
                val kop = d.removeSuffix(".translate.goog")
                val hersteld = kop.split("--").joinToString("-") { it.replace('-', '.') }
                uit(hersteld)?.takeIf { it != buiten }?.let(gevondene::add)
            }
        }

        if (buiten != null && buiten.endsWith(".translate.goog")) {
            val kop = buiten.removeSuffix(".translate.goog")
            val hersteld = kop.split("--").joinToString("-") { it.replace('-', '.') }
            uit(hersteld)?.takeIf { it != buiten }?.let(gevondene::add)
        }

        // Zoek verderop in de tekst (na het buitenste schema + domein)
        val pad = naSchema(adres.trim()).let { zonder ->
            val padStart = zonder.indexOfFirst { c -> c == '/' || c == '?' || c == '#' }
            if (padStart >= 0) zonder.substring(padStart) else ""
        }
        val varianten = ArrayList<String>(3)
        varianten += pad
        val dec1 = Zoek.decodeerProcent(pad, plusAlsSpatie = false)
        if (dec1 != pad) {
            varianten += dec1
            val dec2 = Zoek.decodeerProcent(dec1, plusAlsSpatie = false)
            if (dec2 != dec1) varianten += dec2
        }
        for (v in varianten) {
            for (m in ingebedAdres.findAll(v)) {
                voegToe(m.groupValues[1])
            }
        }
        if (buiten == "web.archive.org") varianten.forEach { v -> archief.find(v)?.let { voegToe(it.groupValues[1]) } }
        if (buiten != null && google.matches(buiten) && "translate" in buiten) {
            val query = pad.substringAfter('?', "").substringBefore('#')
            for (m in translateU.findAll(query)) {
                val w = Zoek.decodeerProcent(Zoek.decodeerProcent(m.groupValues[1], plusAlsSpatie = true), plusAlsSpatie = false)
                voegToe(w)
            }
        }
        return gevondene.toList()
    }

    /**
     * Controleert elk verstopt domein afzonderlijk (eigen sites, uitzonderingen, lijsten, naam).
     * Een uitzondering voor de buitenste site geldt nooit voor de binnenste.
     */
    fun verstoptDicht(adres: String, i: Instellingen, opLijst: (String) -> Boolean): String? {
        val is18 = { d: String -> !Toegestaan.site(d) && (opLijst(d) || Woorden.domeinIs18(d)) }
        for (d in verstopt(adres)) {
            val dicht = Regels.zelfGekozen(d, i, is18) ?: (Schakel.SITES18 in i.aan && is18(d))
            if (dicht) return d
        }
        return null
    }
}

/**
 * Een lijst met honderdduizenden domeinen als gesorteerde getallen van 8 bytes. Dat is klein en snel te doorzoeken zonder
 * alles in het werkgeheugen te zetten. hulp/maak-lijsten.py gebruikt dezelfde berekening.
 */
class HashLijst(private val getallen: LongBuffer) {
    val aantal get() = getallen.limit()

    fun bevat(domein: String) = Domein.metOuders(domein).any { zoek(hash(it)) }

    private fun zoek(h: Long): Boolean {
        var laag = 0
        var hoog = getallen.limit() - 1
        while (laag <= hoog) {
            val midden = (laag + hoog) ushr 1
            val w = getallen.get(midden)
            if (w == h) return true
            if (w < h) laag = midden + 1 else hoog = midden - 1
        }
        return false
    }

    companion object {
        val leeg = HashLijst(LongBuffer.allocate(0))

        fun van(bytes: ByteBuffer) = HashLijst(bytes.order(ByteOrder.BIG_ENDIAN).asLongBuffer())

        /** FNV-1a van 64 bits. */
        fun hash(domein: String): Long {
            var h = -0x340d631b7bdddcdbL
            for (b in domein.encodeToByteArray()) h = (h xor (b.toLong() and 0xff)) * 0x100000001b3L
            return h
        }

        /** Leest een regel uit een lijst van internet: "site.com", "*.site.com" of "0.0.0.0 site.com". */
        fun regel(regel: String): String? {
            val delen = regel.substringBefore('#').trim().lowercase().split(' ', '\t').filter { it.isNotEmpty() }
            val d = (if (delen.size > 1) delen[1] else delen.firstOrNull())?.removePrefix("*.") ?: return null
            return d.takeIf { it.contains('.') && !it.last().isDigit() && !it.contains('/') }
        }

        fun maak(regels: Sequence<String>): ByteBuffer {
            var a = LongArray(1 shl 16)
            var n = 0
            for (r in regels) {
                val d = regel(r) ?: continue
                if (n == a.size) a = a.copyOf(n * 2)
                a[n++] = hash(d)
            }
            a.sort(0, n)
            val uit = ByteBuffer.allocate(n * 8)
            for (i in 0 until n) if (i == 0 || a[i] != a[i - 1]) uit.putLong(a[i])
            uit.flip()
            return uit
        }
    }
}
