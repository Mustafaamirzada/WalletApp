package com.example.walletapp.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class ConnectionState { Connected, Offline }

/**
 * Observes device connectivity. Returns a cold Flow that emits on change;
 * never throws, so callers can treat connectivity as best-effort.
 */
fun observeConnectivity(context: Context): Flow<ConnectionState> = callbackFlow {
    val manager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    if (manager == null) {
        trySend(ConnectionState.Connected)
        awaitClose { }
        return@callbackFlow
    }

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            trySend(ConnectionState.Connected)
        }

        override fun onLost(network: Network) {
            trySend(currentState(manager))
        }

        override fun onUnavailable() {
            trySend(ConnectionState.Offline)
        }
    }

    fun emitCurrent() {
        trySend(currentState(manager))
    }

    val request = NetworkRequest.Builder()
        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        .build()
    try {
        manager.registerNetworkCallback(request, callback)
    } catch (_: Exception) {
    }
    emitCurrent()

    awaitClose {
        try {
            manager.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
    }
}.distinctUntilChanged()

private fun currentState(manager: ConnectivityManager): ConnectionState {
    val network = manager.activeNetwork ?: return ConnectionState.Offline
    val caps = manager.getNetworkCapabilities(network) ?: return ConnectionState.Offline
    return if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
        ConnectionState.Connected
    } else {
        ConnectionState.Offline
    }
}
