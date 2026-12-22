package pt.umaia.cesto.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

fun internet(context: Context): Flow<Boolean> = callbackFlow {
    val redes = context.getSystemService(ConnectivityManager::class.java)
    val ouvinte = object : ConnectivityManager.NetworkCallback() {
        private var rede: Network? = null
        private var funciona = false
        private var bloqueada = false

        override fun onAvailable(network: Network) {
            if (rede != null && rede != network) trySend(false)
            rede = network
        }

        override fun onCapabilitiesChanged(network: Network, capacidades: NetworkCapabilities) {
            funciona = capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            avisar()
        }

        override fun onBlockedStatusChanged(network: Network, blocked: Boolean) {
            bloqueada = blocked
            avisar()
        }

        override fun onLost(network: Network) {
            rede = null
            funciona = false
            avisar()
        }

        private fun avisar() {
            trySend(funciona && !bloqueada)
        }
    }
    if (redes.activeNetwork == null) trySend(false)
    redes.registerDefaultNetworkCallback(ouvinte)
    awaitClose { redes.unregisterNetworkCallback(ouvinte) }
}.distinctUntilChanged()
