package nl.ltc.blokker.kern

/** Een DNS-vraag die als IPv4/UDP-pakket uit het VPN-kanaal komt. */
class DnsVraag private constructor(
    private val van: ByteArray,
    private val naar: ByteArray,
    private val vanPoort: Int,
    private val naarPoort: Int,
    val dns: ByteArray,
    val naam: String,
    val soort: Int,
    private val eindeVraag: Int,
) {
    /** Zet een DNS-antwoord terug in een pakket voor wie het vroeg. */
    fun pakket(antwoord: ByteArray): ByteArray {
        val lengte = 28 + antwoord.size
        val p = ByteArray(lengte)
        p[0] = 0x45
        p.zet16(2, lengte)
        p[6] = 0x40
        p[8] = 64
        p[9] = 17
        naar.copyInto(p, 12)
        van.copyInto(p, 16)
        p.zet16(10, controlesom(p, 20))
        p.zet16(20, naarPoort)
        p.zet16(22, vanPoort)
        p.zet16(24, 8 + antwoord.size)
        // De UDP-controlesom mag bij IPv4 leeg blijven
        antwoord.copyInto(p, 28)
        return p
    }

    fun bestaatNiet() = kaal(NXDOMAIN)
    fun leeg() = kaal(0)
    fun storing() = kaal(SERVFAIL)

    private fun kaal(code: Int): ByteArray = dns.copyOf(eindeVraag).also {
        it[2] = (0x80 or (dns[2].toInt() and 0x01)).toByte()
        it[3] = (0x80 or code).toByte()
        it.zet16(4, 1); it.zet16(6, 0); it.zet16(8, 0); it.zet16(10, 0)
    }

    /** Dezelfde vraag, maar dan voor een ander adres (voor veilig zoeken). */
    fun vraagVoor(ander: String): ByteArray = kopVraag(dns.lees16(0), ander, A)

    /** Geeft de adressen uit het antwoord op [vraagVoor] als antwoord op de echte vraag. */
    fun metAdressenUit(ander: ByteArray): ByteArray {
        val adressen = adressen(ander)
        if (adressen.isEmpty()) return storing()
        val uit = kaal(0).copyOf(eindeVraag + adressen.size * 16)
        uit.zet16(6, adressen.size)
        adressen.forEachIndexed { i, a ->
            val o = eindeVraag + i * 16
            uit.zet16(o, 0xC00C); uit.zet16(o + 2, A); uit.zet16(o + 4, 1)
            uit.zet16(o + 8, 300); uit.zet16(o + 10, 4)
            a.copyInto(uit, o + 12)
        }
        return uit
    }

    companion object {
        const val A = 1
        private const val NXDOMAIN = 3
        private const val SERVFAIL = 2

        /** Null als het geen gewone DNS-vraag is. */
        fun lees(p: ByteArray, lengte: Int): DnsVraag? {
            if (lengte < 28 || (p[0].toInt() and 0xf0) != 0x40 || p[9].toInt() != 17) return null
            val ip = (p[0].toInt() and 0x0f) * 4
            // Alleen hele pakketten
            if (ip < 20 || (p.lees16(6) and 0x3fff) != 0 || lengte < ip + 8 + 12 || p.lees16(ip + 2) != 53) return null
            val einde = minOf(lengte, ip + p.lees16(ip + 4))
            if (einde < ip + 8 + 12) return null
            val dns = p.copyOfRange(ip + 8, einde)
            if (dns[2].toInt() and 0x80 != 0 || dns.lees16(4) != 1) return null
            val (naam, na) = leesNaam(dns, 12) ?: return null
            if (na + 4 > dns.size) return null
            return DnsVraag(
                p.copyOfRange(12, 16), p.copyOfRange(16, 20), p.lees16(ip), 53,
                dns, naam.lowercase(), dns.lees16(na), na + 4,
            )
        }

        private fun leesNaam(d: ByteArray, begin: Int): Pair<String, Int>? {
            val uit = StringBuilder()
            var o = begin
            while (o < d.size) {
                val n = d[o].toInt() and 0xff
                if (n == 0) return uit.toString() to o + 1
                if (n > 63 || o + 1 + n > d.size) return null
                if (uit.isNotEmpty()) uit.append('.')
                uit.append(String(d, o + 1, n, Charsets.ISO_8859_1))
                o += n + 1
            }
            return null
        }

        private fun naNaam(d: ByteArray, begin: Int): Int {
            var o = begin
            while (o < d.size) {
                val n = d[o].toInt() and 0xff
                if (n == 0) return o + 1
                if (n >= 0xC0) return o + 2
                o += n + 1
            }
            return d.size
        }

        fun kopVraag(id: Int, naam: String, soort: Int): ByteArray {
            val delen = naam.split('.').map { it.encodeToByteArray() }
            val uit = ByteArray(12 + delen.sumOf { it.size + 1 } + 1 + 4)
            uit.zet16(0, id); uit.zet16(2, 0x0100); uit.zet16(4, 1)
            var o = 12
            for (deel in delen) {
                uit[o++] = deel.size.toByte()
                deel.copyInto(uit, o)
                o += deel.size
            }
            uit.zet16(o + 1, soort); uit.zet16(o + 3, 1)
            return uit
        }

        fun adressen(d: ByteArray): List<ByteArray> {
            if (d.size < 12) return emptyList()
            var o = 12
            repeat(d.lees16(4)) { o = naNaam(d, o) + 4 }
            val uit = mutableListOf<ByteArray>()
            repeat(d.lees16(6)) {
                o = naNaam(d, o)
                if (o + 10 > d.size) return uit
                val n = d.lees16(o + 8)
                if (d.lees16(o) == A && n == 4 && o + 14 <= d.size) uit += d.copyOfRange(o + 10, o + 14)
                o += 10 + n
            }
            return uit
        }
    }
}

/** Zoekmachines vaste veilige adressen geven, zoals ze dat zelf voor scholen aanraden. */
object VeiligZoeken {
    private val google = Regex("""(www\.)?google\.((com?|org)\.)?[a-z]{2,3}""")

    fun adres(naam: String): String? = when {
        google.matches(naam) -> "forcesafesearch.google.com"
        naam == "www.bing.com" || naam == "bing.com" -> "strict.bing.com"
        naam == "duckduckgo.com" || naam == "www.duckduckgo.com" -> "safe.duckduckgo.com"
        else -> null
    }
}

internal fun ByteArray.lees16(o: Int) = ((this[o].toInt() and 0xff) shl 8) or (this[o + 1].toInt() and 0xff)
internal fun ByteArray.zet16(o: Int, w: Int) {
    this[o] = (w shr 8).toByte()
    this[o + 1] = w.toByte()
}

internal fun controlesom(p: ByteArray, lengte: Int): Int {
    var som = 0
    for (i in 0 until lengte step 2) som += p.lees16(i)
    while (som shr 16 != 0) som = (som and 0xffff) + (som shr 16)
    return som.inv() and 0xffff
}
