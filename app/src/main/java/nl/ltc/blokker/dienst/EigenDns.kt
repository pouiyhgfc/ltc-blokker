package nl.ltc.blokker.dienst

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** De ingevulde server bij Privé-DNS, van het echte netwerk en niet van het eigen filter. */
@Suppress("DEPRECATION")
fun eigenDns(c: Context): String? {
    val m = c.getSystemService(ConnectivityManager::class.java)
    return m.allNetworks.filter { m.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == false }
        .firstNotNullOfOrNull { m.getLinkProperties(it)?.privateDnsServerName }
}
