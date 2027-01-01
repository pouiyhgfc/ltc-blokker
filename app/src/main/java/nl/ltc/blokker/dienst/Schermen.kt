package nl.ltc.blokker.dienst

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import nl.ltc.blokker.kern.Schakel

/**
 * Waaraan je een scrolscherm herkent. Deze namen geeft de app zelf aan zijn schermdelen; na een update kunnen ze veranderen.
 * Bron: Scrolless (github.com/DuarteBarbosaDev/Scrolless, GPL-3.0), BlockableApp.kt, versie 1.9.1.
 */
class Scrolscherm(val pakket: String, val onderdeel: String, val schakel: Schakel) {
    val id get() = "$pakket:id/$onderdeel"
}

val scrolschermen = listOf(
    Scrolscherm("com.snapchat.android", "spotlight_container", Schakel.SPOTLIGHT),
    Scrolscherm("com.snapchat.android", "opera_viewer", Schakel.SNAP_STORIES),
    Scrolscherm("com.instagram.android", "clips_viewer_view_pager", Schakel.REELS),
    Scrolscherm("com.google.android.youtube", "reel_player_page_container", Schakel.SHORTS),
).groupBy { it.pakket }

/**
 * Waar de adresbalk van een browser zit. Bron: Curbox (github.com/curbox-app/curbox-android, GPL-3.0), BrowserUrlBarIds.kt, en
 * SelfLock (github.com/EtashTyagi/SelfLock, MIT). Andere browsers vallen alleen onder het websitefilter.
 */
val adresbalken: Map<String, String> = buildMap {
    for (p in listOf(
        "com.android.chrome", "com.chrome.beta", "com.brave.browser", "com.vivaldi.browser", "com.microsoft.emmx",
        "app.vanadium.browser", "org.cromite.cromite",
    )) put(p, "$p:id/url_bar")
    put("com.opera.browser", "com.opera.browser:id/url_field")
    put("com.sec.android.app.sbrowser", "com.sec.android.app.sbrowser:id/location_bar_edit_text")
    put("org.mozilla.focus", "org.mozilla.focus:id/mozac_browser_toolbar_url_view")
    for (p in listOf("org.mozilla.firefox", "org.mozilla.fennec_fdroid", "org.ironfoxoss.ironfox")) put(p, "ADDRESSBAR_URL_BOX")
}

/** Schermen waar je de blokker zou kunnen uitzetten of verwijderen. */
val instellingSchermen = setOf(
    "com.android.settings", "com.miui.securitycenter", "com.miui.packageinstaller", "com.android.packageinstaller",
    "com.google.android.packageinstaller", "com.google.android.permissioncontroller", "com.android.permissioncontroller",
    // Het venster met "Verbinding verbreken" voor de VPN
    "com.android.vpndialogs",
)
val startschermen = setOf("com.miui.home", "com.mi.android.globallauncher", "com.android.launcher3", "com.google.android.apps.nexuslauncher")

/** Alle browsers op de telefoon waarvan de adresbalk niet te lezen is. Zo bepaalt Android zelf ook wat een browser is. */
fun onleesbareBrowsers(context: Context): Map<String, String> {
    val pm = context.packageManager
    return pm.queryIntentActivities(
        Intent(Intent.ACTION_VIEW, Uri.fromParts("http", "", null)).addCategory(Intent.CATEGORY_BROWSABLE),
        PackageManager.MATCH_ALL,
    ).map { it.activityInfo.applicationInfo }.distinctBy { it.packageName }
        .filter { it.packageName !in adresbalken && it.packageName != context.packageName && pm.getLaunchIntentForPackage(it.packageName) != null }
        .associate { it.packageName to pm.getApplicationLabel(it).toString() }
}

const val PLAY_STORE = "com.android.vending"
