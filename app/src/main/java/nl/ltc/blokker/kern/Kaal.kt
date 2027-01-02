package nl.ltc.blokker.kern

import java.text.Normalizer
import java.util.Locale

/**
 * Normaliseert tekst en woorden zodat accenten, hoofdletters, Unicode-vorm en schriftvarianten overeenkomen.
 * Identiek aan kaal() in hulp/maak-woorden.py.
 */
object Kaal {
    fun kaal(tekst: String): String {
        val s = Normalizer.normalize(tekst, Normalizer.Form.NFKC).lowercase(Locale.ROOT)
        val out = StringBuilder(s.length)
        var stripMn = false
        for (ch in s) {
            val code = ch.code
            if (code < 0x80) {
                // Snelle weg: dit wordt bij elke pagina voor duizenden letters gevraagd
                stripMn = true
                out.append(ch)
            } else if (isLatijnOfGrieks(code)) {
                stripMn = true
                val nfd = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
                for (c in nfd) {
                    if (Character.getType(c) == Character.NON_SPACING_MARK.toInt()) continue
                    if (c == '\u0131') out.append('i') else out.append(c)
                }
            } else if (Character.getType(ch) == Character.NON_SPACING_MARK.toInt()) {
                when {
                    stripMn -> Unit
                    isArabischDiakritisch(code) -> Unit
                    ch == '\u0901' -> out.append('\u0902')
                    ch == '\u093C' -> Unit
                    else -> out.append(ch)
                }
            } else {
                stripMn = false
                when (ch) {
                    '\u0640' -> Unit
                    '\u0623', '\u0625', '\u0622' -> out.append('\u0627')
                    '\u0649', '\u06CC' -> out.append('\u064A')
                    '\u0629' -> out.append('\u0647')
                    '\u06A9' -> out.append('\u0643')
                    else -> out.append(ch)
                }
            }
        }
        return out.toString().trim()
    }

    private fun isLatijnOfGrieks(code: Int): Boolean =
        code in 0x0041..0x024F || code in 0x1E00..0x1EFF || code in 0x0370..0x03FF || code in 0x1F00..0x1FFF

    private fun isArabischDiakritisch(code: Int): Boolean =
        code in 0x0610..0x061A || code in 0x064B..0x065F || code == 0x0670 ||
            code in 0x06D6..0x06DC || code in 0x06DF..0x06E4 ||
            code == 0x06E7 || code == 0x06E8 || code in 0x06EA..0x06ED
}
