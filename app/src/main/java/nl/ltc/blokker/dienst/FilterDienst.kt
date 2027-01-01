package nl.ltc.blokker.dienst

import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.VpnService
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.system.StructPollfd
import android.util.Log
import java.io.DataInputStream
import java.io.FileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow
import nl.ltc.blokker.R
import nl.ltc.blokker.data.Lijsten
import nl.ltc.blokker.data.Opslag
import nl.ltc.blokker.kern.DnsVraag
import nl.ltc.blokker.kern.Domein
import nl.ltc.blokker.kern.Regels
import nl.ltc.blokker.kern.Schakel
import nl.ltc.blokker.kern.VeiligZoeken
import nl.ltc.blokker.kern.Woorden

/**
 * Het filter voor websites. Android ziet dit als een VPN, maar er gaat niets naar een VPN-server: alleen de vragen "waar staat deze
 * site?" (DNS) komen hier langs. Al het andere internetverkeer gaat er gewoon buitenom.
 */
class FilterDienst : VpnService() {
    @Volatile private var kanaal: ParcelFileDescriptor? = null
    private var stopSein: FileDescriptor? = null

    @Volatile private var netwerkDns: List<InetAddress> = emptyList()

    /** De server die de gebruiker zelf bij Privé-DNS heeft ingevuld. Die moet vindbaar blijven, anders valt alle internet weg. */
    @Volatile private var eigenDns: String? = null
    private val familieFouten = AtomicInteger()

    @Volatile private var familiePauzeTot = 0L

    private val netwerk = object : ConnectivityManager.NetworkCallback() {
        override fun onLinkPropertiesChanged(n: Network, eigenschappen: LinkProperties) {
            netwerkDns = eigenschappen.dnsServers
            eigenDns = eigenschappen.privateDnsServerName?.lowercase()
            familieFouten.set(0)
            familiePauzeTot = 0
        }
    }

    override fun onCreate() {
        super.onCreate()
        // Het netwerk onder de VPN, voor als 1.1.1.3 daar niet bereikbaar is (zoals in sommige hotels)
        getSystemService(ConnectivityManager::class.java).registerBestMatchingNetworkCallback(
            NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN).build(),
            netwerk, Handler(Looper.getMainLooper()),
        )
    }

    override fun onStartCommand(intent: Intent?, vlaggen: Int, id: Int): Int {
        startForeground(Melding.STATUS, Melding.status(this), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        if (intent?.action == STOP || !Opslag.nu.filterNodig) {
            sluit()
            stopSelf()
            return START_NOT_STICKY
        }
        if (kanaal == null) open()
        return START_STICKY
    }

    private fun open() {
        val k = try {
            Builder().setSession(getString(R.string.app_name))
                .addAddress("10.111.222.1", 24)
                .addDnsServer(DNS)
                .addRoute(DNS, 32)
                // IPv6 gaat gewoon buitenom
                .allowFamily(OsConstants.AF_INET6)
                .setMtu(MTU)
                .setMetered(false)
                .establish()
        } catch (e: Exception) {
            Log.e("LTC", "Filter start niet", e)
            null
        }
        if (k == null) {
            stopSelf()
            return
        }
        kanaal = k
        val (hoorStop, stop) = Os.pipe()
        stopSein = stop
        val vragers = ThreadPoolExecutor(4, 24, 20, TimeUnit.SECONDS, LinkedBlockingQueue(200))
            .also { it.allowCoreThreadTimeOut(true) }
        thread(name = "filter") { luister(k, hoorStop, vragers) }
        actief.value = true
    }

    /** Wacht met poll op een pakket of op het stopsein: een gewone leesopdracht houdt de VPN open, ook na sluiten. */
    private fun luister(k: ParcelFileDescriptor, hoorStop: FileDescriptor, vragers: ThreadPoolExecutor) {
        val lezer = FileInputStream(k.fileDescriptor)
        val schrijver = FileOutputStream(k.fileDescriptor)
        val buffer = ByteArray(MTU)
        val pakket = StructPollfd().apply { fd = k.fileDescriptor; events = OsConstants.POLLIN.toShort() }
        val sein = StructPollfd().apply { fd = hoorStop; events = OsConstants.POLLIN.toShort() }
        try {
            while (true) {
                try {
                    Os.poll(arrayOf(pakket, sein), -1)
                } catch (e: ErrnoException) {
                    if (e.errno == OsConstants.EINTR) continue
                    break
                }
                if (sein.revents.toInt() != 0 || pakket.revents.toInt() and OsConstants.POLLIN.inv() != 0) break
                val n = lezer.read(buffer)
                if (n <= 0) continue
                val vraag = DnsVraag.lees(buffer, n) ?: continue
                try {
                    vragers.execute {
                        val antwoord = try {
                            beantwoord(vraag)
                        } catch (e: Exception) {
                            Log.w("LTC", "DNS-vraag mislukt", e)
                            vraag.storing()
                        }
                        try {
                            synchronized(schrijver) { schrijver.write(vraag.pakket(antwoord)) }
                        } catch (_: java.io.IOException) {
                            // kanaal net gesloten
                        }
                    }
                } catch (_: RejectedExecutionException) {
                    // te druk: de vrager probeert het zelf opnieuw
                }
            }
        } catch (e: java.io.IOException) {
            Log.w("LTC", "Filterkanaal gestopt", e)
        } finally {
            vragers.shutdownNow()
            try {
                k.close()
                Os.close(hoorStop)
            } catch (_: Exception) {
            }
            if (kanaal === k) {
                kanaal = null
                actief.value = false
            }
        }
    }

    private fun beantwoord(vraag: DnsVraag): ByteArray {
        val i = Opslag.nu
        val achttien = Schakel.SITES18 in i.aan
        if (vraag.naam == eigenDns) return vraagBuiten(vraag.dns, achttien = false) ?: vraag.storing()
        if (Regels.siteDicht(vraag.naam, i, Lijsten.achttien) || Regels.siteDicht(vraag.naam, i, Lijsten.extra)) return vraag.bestaatNiet()
        if (achttien && Woorden.domeinIs18(vraag.naam) && !Domein.valtOnder(vraag.naam, i.uitzonderingen)) return vraag.bestaatNiet()
        // Browsers mogen het filter niet omzeilen met eigen versleuteld DNS. Firefox luistert naar de eerste naam.
        if (vraag.naam == "use-application-dns.net" || Lijsten.omwegen.bevat(vraag.naam)) return vraag.bestaatNiet()
        val veilig = if (achttien) VeiligZoeken.adres(vraag.naam) else null
        if (veilig != null) {
            if (vraag.soort != DnsVraag.A) return vraag.leeg()
            return vraagBuiten(vraag.vraagVoor(veilig), achttien)?.let(vraag::metAdressenUit) ?: vraag.storing()
        }
        return vraagBuiten(vraag.dns, achttien) ?: vraag.storing()
    }

    /** 1.1.1.3 van Cloudflare weigert zelf ook 18+ sites, dus die vangt op wat nog niet op de lijst staat. */
    private fun vraagBuiten(dns: ByteArray, achttien: Boolean): ByteArray? {
        val familieKan = System.currentTimeMillis() > familiePauzeTot
        if (achttien && familieKan) {
            for (server in FAMILIE) {
                vraagServer(dns, server, 1_500)?.let { familieFouten.set(0); return it }
            }
            if (familieFouten.incrementAndGet() >= 3) familiePauzeTot = System.currentTimeMillis() + 60_000
        }
        for (server in netwerkDns.take(2)) vraagServer(dns, server, 2_500)?.let { return it }
        if (!achttien || !familieKan) for (server in FAMILIE) vraagServer(dns, server, 2_500)?.let { return it }
        return null
    }

    private fun vraagServer(dns: ByteArray, server: InetAddress, wacht: Int): ByteArray? = try {
        DatagramSocket().use { s ->
            protect(s)
            s.soTimeout = wacht
            // connect: alleen antwoorden van deze server tellen
            s.connect(server, 53)
            s.send(DatagramPacket(dns, dns.size))
            val p = DatagramPacket(ByteArray(4096), 4096)
            do s.receive(p) while (p.length < 12 || p.data[0] != dns[0] || p.data[1] != dns[1])
            // Te lang voor één pakket: dan via TCP opnieuw
            if (p.data[2].toInt() and 0x02 != 0) viaTcp(dns, server, wacht) ?: p.data.copyOf(p.length) else p.data.copyOf(p.length)
        }
    } catch (_: java.io.IOException) {
        null
    }

    private fun viaTcp(dns: ByteArray, server: InetAddress, wacht: Int): ByteArray? = try {
        Socket().use { s ->
            protect(s)
            s.soTimeout = wacht
            s.connect(InetSocketAddress(server, 53), wacht)
            s.getOutputStream().write(byteArrayOf((dns.size shr 8).toByte(), dns.size.toByte()) + dns)
            val d = DataInputStream(s.getInputStream())
            ByteArray(d.readUnsignedShort()).also(d::readFully).takeIf { it.size <= MTU - 28 }
        }
    } catch (_: java.io.IOException) {
        null
    }

    private fun sluit() {
        actief.value = false
        kanaal = null
        stopSein?.let {
            try {
                Os.write(it, byteArrayOf(1), 0, 1)
                Os.close(it)
            } catch (_: ErrnoException) {
            }
        }
        stopSein = null
    }

    /** Een andere VPN heeft het overgenomen, of het is in Android uitgezet. */
    override fun onRevoke() {
        sluit()
        stopSelf()
    }

    override fun onDestroy() {
        sluit()
        getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(netwerk)
        super.onDestroy()
    }

    companion object {
        private const val STOP = "stop"
        private const val DNS = "10.111.222.2"
        private const val MTU = 4096
        private val FAMILIE = listOf(1, 0).map { InetAddress.getByAddress(byteArrayOf(1, it.toByte(), it.toByte(), 3)) }

        val actief = MutableStateFlow(false)

        /** Zet het filter aan of uit, zoals de instellingen het willen. Doet niets zolang Android nog geen toestemming heeft. */
        fun gelijkzetten(context: Context) {
            val nodig = Opslag.nu.filterNodig
            if (nodig == actief.value || (nodig && prepare(context) != null)) return
            val intent = Intent(context, FilterDienst::class.java)
            if (!nodig) intent.action = STOP
            try {
                context.startForegroundService(intent)
            } catch (e: Exception) {
                Log.w("LTC", "Filter mag nu niet starten", e)
            }
        }
    }
}
