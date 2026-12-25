package space.thefive.workplace

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

internal class Connection @Inject constructor(@ApplicationContext context: Context) {
    private val networks = context.getSystemService(ConnectivityManager::class.java)

    /** True while the phone has no working internet, for example on a Wi-Fi that leads nowhere. */
    val offline: Flow<Boolean> = callbackFlow {
        val watcher = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(!networkCapabilities.reachTheInternet())
            }

            override fun onLost(network: Network) {
                trySend(true)
            }
        }
        trySend(networks.getNetworkCapabilities(networks.activeNetwork)?.reachTheInternet() != true)
        networks.registerDefaultNetworkCallback(watcher)
        awaitClose { networks.unregisterNetworkCallback(watcher) }
    }.distinctUntilChanged()

    private fun NetworkCapabilities.reachTheInternet(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
