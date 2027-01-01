package nl.ltc.blokker.dienst

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import nl.ltc.blokker.R
import nl.ltc.blokker.data.Herinneringen
import nl.ltc.blokker.data.Opslag

/** Het scherm over een geblokkeerde app of site. Een gewone weergave: vanuit een dienst is dat het lichtst en betrouwbaarst. */
class Blokscherm(private val dienst: AccessibilityService) {
    private val vensters = dienst.getSystemService(WindowManager::class.java)
    private var scherm: View? = null
    val open get() = scherm != null

    fun toon(titel: String, uitleg: String, naSluiten: () -> Unit) {
        if (scherm != null) return
        val v = bouw(titel, uitleg) { sluit(); naSluiten() }
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.OPAQUE,
        )
        p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        try {
            vensters.addView(v, p)
            scherm = v
        } catch (e: RuntimeException) {
            android.util.Log.e("LTC", "Blokscherm niet getoond", e)
        }
    }

    fun sluit() {
        scherm?.let { try { vensters.removeView(it) } catch (_: RuntimeException) { } }
        scherm = null
    }

    private fun bouw(titel: String, uitleg: String, klik: () -> Unit): View {
        fun dp(n: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, n.toFloat(), dienst.resources.displayMetrics).toInt()
        fun letter(id: Int): Typeface = dienst.resources.getFont(id)
        val kolom = LinearLayout(dienst).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(32), 0, dp(24))
        }
        val geheel = LinearLayout(dienst).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(Color.BLACK)
            setPadding(dp(32), dp(24), dp(32), dp(56))
            // Houdt aanrakingen tegen voor wat eronder ligt
            isClickable = true
            // De knop blijft in beeld, ook als de tekst lang is of de letters groot staan
            addView(
                ScrollView(dienst).apply { isFillViewport = true; addView(kolom) },
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f),
            )
        }
        fun tekst(t: String, maat: Float, kleur: Int, lettertype: Int?, onder: Int) = TextView(dienst).apply {
            text = t
            textSize = maat
            setTextColor(kleur)
            lettertype?.let { typeface = letter(it) }
            gravity = Gravity.CENTER
            kolom.addView(this, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(onder) })
        }
        tekst(titel, 26f, 0xFFEDEDED.toInt(), R.font.figtree_bold, 10)
        tekst(uitleg, 16f, 0xFF9E9EA3.toInt(), R.font.figtree_medium, 36)
        if (Opslag.nu.herinneringen) {
            val h = Herinneringen.willekeurig(dienst)
            // Het lettertype van Android zelf: Figtree heeft geen Arabisch
            tekst(h.arabisch, 24f, 0xFFEDEDED.toInt(), null, 14).apply { textDirection = View.TEXT_DIRECTION_RTL; setLineSpacing(0f, 1.25f) }
            tekst(h.vertaling, 17f, 0xFFEDEDED.toInt(), R.font.figtree_medium, 8)
            tekst(h.bron, 14f, 0xFFE8925A.toInt(), R.font.figtree_semibold, 0)
        }
        geheel.addView(
            TextView(dienst).apply {
                text = "Back"
                textSize = 16f
                setTextColor(Color.BLACK)
                typeface = letter(R.font.figtree_bold)
                gravity = Gravity.CENTER
                minHeight = dp(52)
                background = GradientDrawable().apply { setColor(0xFFE8925A.toInt()); cornerRadius = dp(26).toFloat() }
                setOnClickListener { klik() }
            },
            LinearLayout.LayoutParams(dp(180), LinearLayout.LayoutParams.WRAP_CONTENT),
        )
        return geheel
    }
}
