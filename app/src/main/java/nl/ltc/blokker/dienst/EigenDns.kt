package nl.ltc.blokker.dienst

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import nl.ltc.blokker.kern.Bewaking

/** De ingevulde server bij Privé-DNS, van het echte netwerk en niet van het eigen filter. */
@Suppress("DEPRECATION")
fun eigenDns(c: Context): String? {
    val m = c.getSystemService(ConnectivityManager::class.java)
    return m.allNetworks.filter { m.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == false }
        .firstNotNullOfOrNull { m.getLinkProperties(it)?.privateDnsServerName }
}

/**
 * Of er een netwerk is met echt internet. Sommige netwerken weigeren Privé-DNS. Dan moet je het kunnen uitzetten, ook met het slot
 * aan, anders zit je dagen zonder internet.
 */
@Suppress("DEPRECATION")
fun internetWerkt(c: Context): Boolean {
    val m = c.getSystemService(ConnectivityManager::class.java)
    return m.allNetworks.mapNotNull { m.getNetworkCapabilities(it) }
        .any {
            // Het netwerk voor bellen via 4G telt ook als gecontroleerd, maar heeft geen gewoon internet
            !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
}

/** Of het VPN-filter aanstaat en ook echt iets doet: met een andere server bij Privé-DNS slaat Android het filter over. */
fun filterWerkt(c: Context) = FilterDienst.actief.value && eigenDns(c).let { it == null || it == Bewaking.GEZINS_DNS }
