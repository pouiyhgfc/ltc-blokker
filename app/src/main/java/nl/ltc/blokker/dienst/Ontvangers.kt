package nl.ltc.blokker.dienst

import android.app.admin.DeviceAdminReceiver
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/** Zet het filter weer aan na herstarten en na een update van de app. */
class StartOntvanger : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = FilterDienst.gelijkzetten(context).also { WaakDienst.start(context) }
}

/** Als apparaatbeheerder kan de app niet zomaar verwijderd worden. Hij gebruikt verder geen enkel beheerrecht. */
class BeheerOntvanger : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent) =
        "After this, LTC Blokker can be uninstalled and your blocks stop working."

    companion object {
        fun naam(context: Context) = ComponentName(context, BeheerOntvanger::class.java)
    }
}
