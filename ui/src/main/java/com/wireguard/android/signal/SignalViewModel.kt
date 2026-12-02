/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.databinding.Observable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wireguard.android.Application
import com.wireguard.android.model.ObservableTunnel
import com.wireguard.config.Config
import kotlinx.coroutines.launch

class SignalViewModel : ViewModel() {
    var tunnels by mutableStateOf<List<ObservableTunnel>>(emptyList())
        private set
    var configs by mutableStateOf<Map<String, Config>>(emptyMap())
        private set

    /** Bumped whenever a tunnel property changes, so Compose recomposes. */
    var revision by mutableIntStateOf(0)
        private set

    /** Optimistic on/off while the backend or the VPN permission is still working. */
    var optimistic by mutableStateOf<Map<String, Boolean>>(emptyMap())
        private set

    fun isUp(tunnel: ObservableTunnel): Boolean =
        optimistic[tunnel.name] ?: (tunnel.state == com.wireguard.android.backend.Tunnel.State.UP)

    fun markPending(name: String, up: Boolean) {
        optimistic = optimistic + (name to up)
    }

    fun clearPending(name: String) {
        if (optimistic.containsKey(name)) optimistic = optimistic - name
    }

    private val callbacks = HashMap<String, Observable.OnPropertyChangedCallback>()
    private var loaded = false

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching {
                val list = Application.getTunnelManager().getTunnels().toList()
                tunnels = list
                list.forEach { tunnel -> observe(tunnel) }
                val map = HashMap<String, Config>()
                list.forEach { tunnel ->
                    runCatching { map[tunnel.name] = tunnel.getConfigAsync() }
                }
                configs = map
                loaded = true
                revision++
            }
        }
    }

    private fun observe(tunnel: ObservableTunnel) {
        if (callbacks.containsKey(tunnel.name)) return
        val callback = object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable, propertyId: Int) {
                revision++
                val wanted = optimistic[tunnel.name]
                if (wanted != null && wanted == (tunnel.state == com.wireguard.android.backend.Tunnel.State.UP))
                    clearPending(tunnel.name)
                viewModelScope.launch {
                    runCatching {
                        configs = configs + (tunnel.name to tunnel.getConfigAsync())
                    }
                }
            }
        }
        tunnel.addOnPropertyChangedCallback(callback)
        callbacks[tunnel.name] = callback
    }

    fun isLoaded() = loaded

    fun findByKey(key: String): ObservableTunnel? = tunnels.firstOrNull { it.name == key }
}
