package nl.ltc.blokker.kern

/** Een vers, hadith of uitspraak. De bronnen staan in docs/herinneringen.md. */
class Herinnering(val arabisch: String, val vertaling: String, val bron: String) {
    companion object {
        /** Eén per regel: Arabisch, vertaling en bron, met een tab ertussen. */
        fun lees(tekst: String) = tekst.lines().filter { it.isNotBlank() }.map { r -> r.split('\t').let { (a, v, b) -> Herinnering(a, v, b) } }
    }
}
