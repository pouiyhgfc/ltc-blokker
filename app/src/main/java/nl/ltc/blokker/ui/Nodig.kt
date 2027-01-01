package nl.ltc.blokker.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.PowerManager
import android.provider.Settings
import nl.ltc.blokker.R
import nl.ltc.blokker.dienst.BeheerOntvanger
import nl.ltc.blokker.dienst.Herstel
import nl.ltc.blokker.dienst.WachtDienst
import nl.ltc.blokker.dienst.WaakDienst
import nl.ltc.blokker.dienst.eigenDns
import nl.ltc.blokker.kern.Bewaking
import nl.ltc.blokker.kern.Instellingen
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Schakel

/** Een stap die in Android zelf geregeld moet worden voordat alles werkt. */
class Stap(
    val titel: String,
    val uitleg: String,
    val knop: String? = null,
    val intent: Intent? = null,
    val extra: Pair<String, Intent>? = null,
    val kopieer: String? = null,
    /** Vraagt Android meteen om dit recht, in plaats van een scherm te openen. */
    val recht: String? = null,
    val actie: (() -> Unit)? = null,
    val gedaan: (() -> Unit)? = null,
    val gedaanTekst: String = "Done",
)

object Nodig {
    private fun bewaard(c: Context) = c.getSharedPreferences("stappen", Context.MODE_PRIVATE)

    fun opnieuw(c: Context) = bewaard(c).edit().clear().apply()

    private fun dienstAan(c: Context): Boolean {
        val aan = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val wij = ComponentName(c, WachtDienst::class.java)
        return aan.split(':').any { ComponentName.unflattenFromString(it) == wij }
    }

    fun beheerder(c: Context) = c.getSystemService(DevicePolicyManager::class.java).isAdminActive(BeheerOntvanger.naam(c))

    /** HyperOS en MIUI herken je aan de beveiligingsapp van Xiaomi. */
    private fun xiaomi(c: Context) = try {
        c.packageManager.getPackageInfo("com.miui.securitycenter", 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    @SuppressLint("BatteryLife")
    fun stappen(c: Context, i: Instellingen, dienst: Boolean): List<Stap> = buildList {
        val eigenPagina = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${c.packageName}"))
        val klaar = bewaard(c)
        // Stappen die de app niet kan nakijken blijven staan tot je zelf op Done tikt
        fun zelf(id: String, maak: (() -> Unit) -> Stap) {
            if (!klaar.getBoolean(id, false)) add(maak { klaar.edit().putBoolean(id, true).apply() })
        }

        if (!dienstAan(c)) {
            add(
                Stap(
                    "Allow blocking",
                    "Under Downloaded apps, choose LTC Blokker and turn it on. Is it greyed out? Open App info first, tap the three dots and choose Allow restricted settings.",
                    "Turn on", Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), extra = "App info" to eigenPagina,
                ),
            )
        } else if (!dienst && WaakDienst.ooitAan(c)) {
            add(
                Stap(
                    "The blocker has stopped",
                    "Your phone paused it, even though it still says On. Turn LTC Blokker off and on again.",
                    "Open", Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                ),
            )
        }
        if (i.filterNodig) {
            VpnService.prepare(c)?.let {
                add(Stap("Allow the VPN filter", "Your traffic still goes straight to the internet. Another VPN won't work at the same time.", "Turn on", it))
            }
            if (eigenDns(c) != null && eigenDns(c) != Bewaking.GEZINS_DNS) {
                add(
                    Stap(
                        "Set Private DNS to Automatic", "A fixed server is filled in now, so Android skips the website filter.",
                        "Open", Intent(Settings.ACTION_WIRELESS_SETTINGS),
                    ),
                )
            }
        }
        if (Schakel.SITES18 in i.aan && !i.filterNodig && eigenDns(c) != Bewaking.GEZINS_DNS) zelf("dns") { gedaan ->
            val waarom = "This also blocks 18+ sites inside apps like Snapchat and Telegram, and it works next to a VPN. No internet on hotel Wi-Fi? Set Private DNS to Automatic for a while."
            if (Herstel.mag(c)) Stap("Turn on Private DNS", waarom, "Turn on", actie = { Herstel.zetDns(c) }, gedaan = gedaan, gedaanTekst = "Skip")
            else Stap(
                "Fill in Private DNS",
                "Search for Private DNS in Settings, choose the option with a hostname and paste ${Bewaking.GEZINS_DNS}. $waarom",
                "Copy and open", Intent(Settings.ACTION_SETTINGS), kopieer = Bewaking.GEZINS_DNS, gedaan = gedaan, gedaanTekst = "Skip",
            )
        }
        if (c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) zelf("melding") {
            Stap(
                "Allow notifications", "You'll see that the blocker is on, and get a warning when it stops.", "Allow",
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName),
                recht = Manifest.permission.POST_NOTIFICATIONS, gedaan = it, gedaanTekst = "Skip",
            )
        }
        if (!c.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(c.packageName)) {
            add(
                Stap(
                    "Let the app run all the time", "Otherwise your phone stops the blocker after a while.", "Allow",
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${c.packageName}")),
                ),
            )
        }
        val xiaomi = xiaomi(c)
        if (xiaomi) zelf("autostart") {
            Stap(
                "Turn on Autostart", "Find LTC Blokker in the list and turn it on.", "Open",
                Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                gedaan = it,
            )
        }
        if (!c.packageManager.isAutoRevokeWhitelisted) zelf("pauze") {
            Stap(
                "Don't pause this app",
                (if (xiaomi) "In App info, turn off Pause app activity if unused. Also set Battery saver to No restrictions."
                else "In App info, turn off Pause app activity if unused.") +
                    when (i.slotUren) {
                        0 -> ""
                        Regels.PERMANENT -> " The permanent lock keeps App info closed, so this can't be done any more."
                        else -> " The lock keeps App info closed, so turn the lock off first."
                    },
                "App info", eigenPagina, gedaan = it,
            )
        }
        if (xiaomi) {
            zelf("recent") {
                Stap("Lock the app in recent apps", "Open your recent apps, hold LTC Blokker and tap the lock. Then it stays on when you clear the list.", gedaan = it)
            }
            zelf("ultra") {
                Stap("Don't use Ultra battery saver", "It stops almost every app in the background, including this one. The normal battery saver is less strict.", gedaan = it, gedaanTekst = "Got it")
            }
        }
    }

    fun beheerVragen(c: Context): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, BeheerOntvanger.naam(c))
        .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "This keeps ${c.getString(R.string.app_name)} from being uninstalled right away. The app uses no other admin rights.")

    fun open(c: Context, intent: Intent) {
        try {
            c.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            c.startActivity(Intent(Settings.ACTION_SETTINGS))
        } catch (_: SecurityException) {
            c.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}
