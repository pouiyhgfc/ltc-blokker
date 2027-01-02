package nl.ltc.blokker.dienst

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import nl.ltc.blokker.R
import nl.ltc.blokker.data.Lijsten
import nl.ltc.blokker.data.NieuweApps
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.data.WoordenLader
import nl.ltc.blokker.kern.Bewaking
import nl.ltc.blokker.kern.Domein
import nl.ltc.blokker.kern.Leeftijd
import nl.ltc.blokker.kern.Pagina
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Schakel
import nl.ltc.blokker.kern.Toegestaan
import nl.ltc.blokker.ui.Nodig

/** Kijkt welke app of welk onderdeel open is en grijpt in. Er wordt niets bewaard of verstuurd van wat er op het scherm staat. */
class WachtDienst : AccessibilityService() {
    private val hand = Handler(Looper.getMainLooper())
    private val werk = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val blokscherm by lazy { Blokscherm(this) }
    private var nieuweApps: NieuweApps? = null

    /** Tot dit moment niet opnieuw ingrijpen, zodat je een venster of tabblad kunt sluiten. */
    private var rustTot = 0L
    private var laatsteTerug = 0L
    private var terugTeller = 0
    private var laatsteMelding = 0L

    override fun onServiceConnected() {
        actief.value = true
        WoordenLader.start(this)
        WaakDienst.onthoud(this)
        WaakDienst.start(this)
        nieuweApps?.stop()
        nieuweApps = NieuweApps(this).also { it.start() }
        // Elke wijziging in de instellingen kan het filter aan- of uitzetten
        werk.launch { Opslag.instellingen.collect { FilterDienst.gelijkzetten(this@WachtDienst) } }
        hand.post(waker)
    }

    /** Zet het filter weer aan als het systeem het heeft gestopt. */
    private val waker = object : Runnable {
        override fun run() {
            FilterDienst.gelijkzetten(this@WachtDienst)
            Opslag.opruimen()
            hand.postDelayed(this, 60_000)
        }
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val pakket = e.packageName?.toString()
        val soort = e.eventType
        if (soort == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || soort == AccessibilityEvent.TYPE_WINDOWS_CHANGED) plan(APPS, 0)
        if (pakket == null || pakket == packageName) return
        if (pakket in scrolschermen || pakket in adresbalken || pakket == PLAY_STORE || pakket in instellingSchermen || pakket in startschermen) {
            plan(pakket, WACHT)
        }
    }

    private val gepland = HashMap<String, Runnable>()

    /**
     * Schermen sturen soms tientallen seintjes per seconde. Per app loopt er daarom hooguit één controle. Er komt altijd nog een
     * controle na het laatste seintje, zodat de eindstand nooit gemist wordt.
     */
    private fun plan(wat: String, over: Long) {
        if (wat in gepland) return
        val r = Runnable {
            gepland.remove(wat)
            if (wat == APPS) controleerApps() else controleerOnderdeel(wat)
        }
        gepland[wat] = r
        hand.postDelayed(r, over)
        // Een app die net opent heeft soms nog geen inhoud
        if (wat == APPS && !nakijken) {
            nakijken = true
            hand.postDelayed({ nakijken = false; controleerApps() }, 500)
        }
    }

    private var nakijken = false

    private fun zichtbareApps(): Set<String> {
        val uit = HashSet<String>()
        for (v in windows) {
            if (v.type == AccessibilityWindowInfo.TYPE_APPLICATION) v.root?.packageName?.let { uit += it.toString() }
        }
        rootInActiveWindow?.packageName?.let { uit += it.toString() }
        return uit
    }

    private var gevonden = emptyMap<String, String>()
    private var gezocht = 0L

    /** Het startscherm en de telefoon-app gaan nooit dicht, ook niet als ze eerder zijn aangevinkt. */
    private var onmisbaar = emptySet<String>()

    /** Hooguit eens per minuut opnieuw zoeken: dit wordt bij elk nieuw scherm gevraagd. */
    private fun browsers(): Map<String, String> {
        val nu = SystemClock.uptimeMillis()
        if (gezocht == 0L || nu - gezocht > 60_000) {
            gezocht = nu
            gevonden = onleesbareBrowsers(this)
            onmisbaar = NieuweApps.onmisbaar(this)
        }
        return gevonden
    }

    private fun rust() = SystemClock.uptimeMillis() < rustTot

    private fun controleerApps() {
        val i = Opslag.nu
        if (blokscherm.open || rust() || (i.apps.isEmpty() && i.nieuw.isEmpty() && !i.sitesDicht)) return
        val onleesbaar = browsers()
        val pakket = zichtbareApps().firstOrNull { it != packageName && it !in onmisbaar && (i.appDicht(it) || (it in onleesbaar && i.browserDicht(it, filterWerkt(this)))) } ?: return
        val nieuw = if (pakket in i.apps) null else i.nieuw[pakket]
        val naam = nieuw?.naam ?: try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pakket, 0)).toString()
        } catch (_: Exception) {
            "This app"
        }
        performGlobalAction(GLOBAL_ACTION_HOME)
        blokscherm.toon("$naam is blocked", when {
            nieuw != null -> nieuw.reden
            pakket in i.apps -> "You blocked this app yourself."
            else -> "LTC Blokker can't recognise 18+ sites in this browser. Use Chrome, for example."
        }) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            // Kort de tijd om een zwevend venster te sluiten
            rustTot = SystemClock.uptimeMillis() + 2_500
            hand.postDelayed(::controleerApps, 2_600)
        }
    }

    private fun controleerOnderdeel(pakket: String) {
        if (blokscherm.open || rust()) return
        val wortel = wortelVan(pakket) ?: return
        val i = Opslag.nu
        when (pakket) {
            in scrolschermen -> scrolschermen.getValue(pakket)
                .firstOrNull { it.schakel in i.aan && zichtbaar(wortel, it.id) }
                ?.let { terug(pakket, "${it.schakel.naam} is blocked") }

            in adresbalken -> if (i.sitesDicht) controleerAdres(pakket, wortel)

            PLAY_STORE -> if (Schakel.APPS18 in i.aan && Leeftijd.appPaginaIs18(teksten(wortel))) terug(pakket, "This app is 18+")

            else -> if (i.slotUren > 0) {
                val t = teksten(wortel)
                val naam = getString(R.string.app_name)
                val dicht = if (pakket in startschermen) Bewaking.isVerwijdervraag(t, naam)
                else Bewaking.isGevaarlijk(t, naam, getString(R.string.dienst_herken), eigenDns(this) == Bewaking.GEZINS_DNS && internetWerkt(this))
                // Onze eigen vraag om beheerder te worden noemt de app ook, met een knop om te verwijderen ernaast
                val beheervraag = !Nodig.beheerder(this) && t.any { it.contains(getString(R.string.beheer_uitleg)) }
                if (dicht && !beheervraag) terug(pakket, "The lock is on. Change this in LTC Blokker.")
            }
        }
    }

    private fun wortelVan(pakket: String): AccessibilityNodeInfo? {
        rootInActiveWindow?.let { if (it.packageName == pakket) return it }
        return windows.firstNotNullOfOrNull { v -> v.root?.takeIf { it.packageName == pakket } }
    }

    /** Snapchat houdt schermen naast het beeld klaar. Alleen wat echt een groot deel van het scherm vult telt. */
    private fun zichtbaar(wortel: AccessibilityNodeInfo, id: String): Boolean {
        val scherm = resources.displayMetrics
        val vak = Rect()
        return wortel.findAccessibilityNodeInfosByViewId(id).any { n ->
            n.getBoundsInScreen(vak)
            val breed = minOf(vak.right, scherm.widthPixels) - maxOf(vak.left, 0)
            val hoog = minOf(vak.bottom, scherm.heightPixels) - maxOf(vak.top, 0)
            n.isVisibleToUser && breed > scherm.widthPixels / 2 && hoog > scherm.heightPixels / 3
        }
    }

    private fun controleerAdres(pakket: String, wortel: AccessibilityNodeInfo) {
        val reden = adresDicht(pakket, wortel) ?: return
        performGlobalAction(GLOBAL_ACTION_BACK)
        blokscherm.toon("This site is blocked", reden) {
            // Is hij nog niet weg, dan nog een keer terug. Daarna heb je even om het tabblad te sluiten, en dan wordt er weer gekeken.
            rustTot = SystemClock.uptimeMillis() + 5_000
            hand.postDelayed({ if (wortelVan(pakket)?.let { adresDicht(pakket, it) } != null) performGlobalAction(GLOBAL_ACTION_BACK) }, 300)
            hand.postDelayed({ controleerOnderdeel(pakket) }, 5_100)
        }
    }

    /** Wat er op het blokscherm komt te staan, of null als dit adres open mag. */
    private fun adresDicht(pakket: String, wortel: AccessibilityNodeInfo): String? {
        val id = adresbalken.getValue(pakket)
        val balk = if (":id/" in id) wortel.findAccessibilityNodeInfosByViewId(id).firstOrNull()
        else loop(wortel, zonderPagina = true).firstOrNull { it.viewIdResourceName == id }
        // Tijdens het typen nog niets doen
        if (balk == null || balk.isFocused) return null
        val tekst = balk.text?.toString() ?: balk.contentDescription?.toString() ?: teksten(balk).joinToString(" ")
        val i = Opslag.nu
        val domein = Domein.uit(tekst)
        val verstopt = Domein.verstoptDicht(tekst, i) { Lijsten.achttien.bevat(it) || Lijsten.extra.bevat(it) }
        val dicht = verstopt != null || (domein?.let { Regels.zelfGekozen(it, i, Opslag::is18) } ?: (Schakel.SITES18 in i.aan && is18(wortel, domein, tekst)))
        return if (dicht) verstopt ?: domein ?: "This search is 18+." else null
    }

    private fun is18(wortel: AccessibilityNodeInfo, domein: String?, tekst: String): Boolean {
        if (domein != null && Toegestaan.site(domein)) return false
        return (domein != null && Opslag.is18(domein)) || Toegestaan.adresIs18(tekst) || paginaDicht(wortel, domein)
    }

    private var laatstePagina = 0L

    /**
     * Voor sites die op geen lijst staan: kijkt naar de woorden op de pagina. Dat is meer werk dan het adres lezen, dus hooguit eens
     * per anderhalve seconde.
     */
    private fun paginaDicht(wortel: AccessibilityNodeInfo, domein: String?): Boolean {
        if (domein == null || Pagina.uitgezonderd(domein)) return false
        val nu = SystemClock.uptimeMillis()
        if (nu - laatstePagina < 1_500) {
            // Ook de eindstand nog bekijken als de pagina klaar is met laden
            wortel.packageName?.let { plan(it.toString(), 1_500 - (nu - laatstePagina)) }
            return false
        }
        laatstePagina = nu
        return Pagina.is18(teksten(wortel))
    }

    /** Eén keer terug. Helpt dat drie keer achter elkaar niet, dan naar het startscherm. */
    private fun terug(pakket: String, melding: String) {
        val nu = SystemClock.uptimeMillis()
        // Daarna altijd nog eens kijken of het gelukt is, ook als de app geen seintje meer geeft
        plan(pakket, 600)
        if (nu - laatsteTerug < 400) return
        terugTeller = if (nu - laatsteTerug < 3_000) terugTeller + 1 else 1
        laatsteTerug = nu
        performGlobalAction(if (terugTeller > 3) GLOBAL_ACTION_HOME else GLOBAL_ACTION_BACK)
        if (nu - laatsteMelding > 2_500) {
            laatsteMelding = nu
            Toast.makeText(this, melding, Toast.LENGTH_SHORT).show()
        }
    }

    private fun teksten(wortel: AccessibilityNodeInfo): List<String> = loop(wortel, zonderPagina = false)
        .flatMap { sequenceOf(it.text, it.contentDescription) }.filterNotNull().map { it.toString() }.filter { it.isNotBlank() }.toList()

    private fun loop(wortel: AccessibilityNodeInfo, zonderPagina: Boolean): Sequence<AccessibilityNodeInfo> = sequence {
        val rij = ArrayDeque(listOf(wortel))
        var n = 0
        while (rij.isNotEmpty() && n++ < 700) {
            val k = rij.removeFirst()
            yield(k)
            if (zonderPagina && k.className == "android.webkit.WebView") continue
            for (i in 0 until k.childCount) k.getChild(i)?.let(rij::add)
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        actief.value = false
        nieuweApps?.stop()
        hand.removeCallbacksAndMessages(null)
        werk.cancel()
        blokscherm.sluit()
        super.onDestroy()
    }

    companion object {
        private const val APPS = "apps"
        private const val WACHT = 120L

        val actief = MutableStateFlow(false)
    }
}
