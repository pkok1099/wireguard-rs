/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wireguard.android.backend.Tunnel
import com.wireguard.android.model.ObservableTunnel
import com.wireguard.android.viewmodel.ConfigProxy
import com.wireguard.config.Config

@Composable
private fun Mono(text: String, color: androidx.compose.ui.graphics.Color = SignalMuted, size: Int = 10) {
    Text(
        text,
        color = color,
        style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = size.sp, letterSpacing = 0.04.em)
    )
}

/* ------------------------------------------------------------------ list */

@Suppress("UNUSED_PARAMETER")
@Composable
fun SignalListScreen(
    tunnels: List<ObservableTunnel>,
    configs: Map<String, Config>,
    optimistic: Map<String, Boolean>,
    revision: Int,
    onToggle: (ObservableTunnel, Boolean) -> Unit,
    onOpen: (ObservableTunnel) -> Unit,
    onAdd: () -> Unit,
    onSettings: () -> Unit
) {
    val active = tunnels.firstOrNull { it.state == Tunnel.State.UP }
    Scaffold(
        containerColor = SignalGround,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = SignalYellow,
                contentColor = SignalOnSignal
            ) { Text("+", fontSize = 26.sp, fontWeight = FontWeight.Normal) }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Mono("WIREGUARD", SignalInk, 9)
                Spacer(Modifier.weight(1f))
                Text(
                    "\u2699",
                    color = SignalInk,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .clickable(onClick = onSettings)
                        .padding(6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "Tunnels",
                    color = SignalInk,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.04).em
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    SignalWord(
                        word = if (active != null) "UP" else "DOWN",
                        fontSize = 52.sp
                    )
                    Mono((active?.name ?: "none active").uppercase(), SignalMuted, 10)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "One at a time \u2014 starting another turns this one off.",
                color = SignalMuted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = SignalInk, thickness = 2.dp)

            LazyColumn(Modifier.weight(1f)) {
                items(tunnels, key = { it.name }) { tunnel ->
                    val up = optimistic[tunnel.name] ?: (tunnel.state == Tunnel.State.UP)
                    val endpoint = configs[tunnel.name]?.let { c ->
                        c.peers.firstOrNull()?.endpoint?.orElse(null)?.toString()
                    }
                    Column {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (up) SignalYellow else SignalGround)
                                .clickable { onOpen(tunnel) }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.width(34.dp)) {
                                Text(
                                    if (up) "\u2191" else "\u2193",
                                    color = if (up) SignalOnSignal else SignalMuted,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Mono(if (up) "UP" else "DOWN", if (up) SignalOnSignal else SignalMuted, 9)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    tunnel.name,
                                    color = if (up) SignalOnSignal else SignalInk,
                                    fontSize = if (up) 28.sp else 24.sp,
                                    fontWeight = if (up) FontWeight.Black else FontWeight.SemiBold,
                                    letterSpacing = (-0.03).em
                                )
                                Spacer(Modifier.height(3.dp))
                                Mono(
                                    endpoint ?: "no endpoint",
                                    if (up) SignalOnSignal.copy(alpha = 0.75f) else SignalMuted,
                                    10
                                )
                            }
                            Box(Modifier.width(60.dp), contentAlignment = Alignment.CenterEnd) {
                                SignalSwitch(
                                    checked = up,
                                    onCheckedChange = { onToggle(tunnel, it) },
                                    onSignal = up
                                )
                            }
                        }
                        HorizontalDivider(
                            color = if (up) SignalOnSignal.copy(alpha = 0.3f) else SignalRule,
                            thickness = 1.dp
                        )
                    }
                }
            }
            Mono("BACKEND \u2014 RUST USERSPACE (GOTATUN)", SignalMuted, 10)
            Spacer(Modifier.height(72.dp))
        }
    }
}

/* ---------------------------------------------------------------- detail */

@Suppress("UNUSED_PARAMETER")
@Composable
fun SignalDetailScreen(
    tunnel: ObservableTunnel,
    config: Config?,
    optimistic: Map<String, Boolean>,
    revision: Int,
    onBack: () -> Unit,
    onToggle: (ObservableTunnel, Boolean) -> Unit,
    onEdit: () -> Unit
) {
    BackHandler { onBack() }
    val up = optimistic[tunnel.name] ?: (tunnel.state == Tunnel.State.UP)
    Column(
        Modifier
            .fillMaxSize()
            .background(SignalGround)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.clickable(onClick = onBack), verticalAlignment = Alignment.CenterVertically) {
            Text("\u2190", color = SignalInk, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Mono("ALL TUNNELS", SignalInk, 10)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tunnel.name,
                color = SignalInk,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.04).em
            )
            Spacer(Modifier.weight(1f))
            SignalSwitch(
                checked = up,
                onCheckedChange = { onToggle(tunnel, it) }
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(SignalYellow)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SignalWord(if (up) "UP" else "DOWN", onSignal = true, fontSize = 64.sp)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Mono("WG0.CONF", SignalOnSignal, 10)
                Mono(if (up) "RUNNING" else "STOPPED", SignalOnSignal, 10)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Stat("PEERS", (config?.peers?.size ?: 0).toString())
            Stat("LISTEN", config?.`interface`?.listenPort?.orElse(null)?.toString() ?: "\u2014")
            Stat("MTU", config?.`interface`?.mtu?.orElse(null)?.toString() ?: "\u2014")
        }
        Spacer(Modifier.height(16.dp))
        Section("Interface")
        KV("Public key", config?.`interface`?.keyPair?.publicKey?.toBase64() ?: "")
        KV("Addresses", config?.let { c -> c.`interface`.addresses.joinToString(", ") { it.toString() } } ?: "")
        KV("DNS servers", config?.let { c -> c.`interface`.dnsServers.joinToString(", ") { it.hostAddress ?: "" } } ?: "")
        Spacer(Modifier.height(16.dp))
        config?.peers?.forEachIndexed { index, peer ->
            Section("Peer ${index + 1}")
            KV("Public key", peer.publicKey.toBase64())
            KV("Endpoint", peer.endpoint.orElse(null)?.toString() ?: "\u2014")
            KV("Allowed IPs", peer.allowedIps.joinToString(", ") { it.toString() })
            KV("Keepalive", peer.persistentKeepalive.orElse(null)?.let { "$it s" } ?: "\u2014")
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .weight(1f)
                    .clickable(onClick = onBack)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) { Mono("DONE", SignalInk, 11) }
            Box(Modifier.width(1.dp).height(48.dp).background(SignalRule))
            Box(
                Modifier
                    .weight(1f)
                    .clickable(onClick = onEdit)
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) { Mono("EDIT", SignalDanger, 11) }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Mono(label, SignalMuted, 10)
        Text(value, color = SignalInk, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun Section(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Mono(title.uppercase(), SignalMuted, 10)
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(Modifier.weight(1f), color = SignalRule, thickness = 1.dp)
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun KV(key: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.width(96.dp)) { Mono(key, SignalMuted, 10) }
        Text(
            value,
            color = SignalInk,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
    }
    HorizontalDivider(color = SignalRule, thickness = 1.dp)
}

/* ---------------------------------------------------------------- editor */

@Composable
fun SignalEditorScreen(
    tunnel: ObservableTunnel,
    config: Config?,
    onBack: () -> Unit,
    onSave: (ObservableTunnel, String, Config) -> Unit
) {
    BackHandler { onBack() }
    val initial = remember(config) {
        EditForm(
            name = tunnel.name,
            addresses = config?.let { c -> c.`interface`.addresses.joinToString(", ") { it.toString() } } ?: "",
            dns = config?.let { c -> c.`interface`.dnsServers.joinToString(", ") { it.hostAddress ?: "" } } ?: "",
            listenPort = config?.`interface`?.listenPort?.orElse(null)?.toString() ?: "",
            mtu = config?.`interface`?.mtu?.orElse(null)?.toString() ?: "",
            endpoint = config?.peers?.firstOrNull()?.endpoint?.orElse(null)?.toString() ?: "",
            allowedIps = config?.peers?.firstOrNull()?.allowedIps?.joinToString(", ") { it.toString() } ?: "",
            keepalive = config?.peers?.firstOrNull()?.persistentKeepalive?.orElse(null)?.toString() ?: ""
        )
    }
    var form by remember(config) { mutableStateOf(initial) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(SignalGround)
            .safeDrawingPadding()
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(Modifier.clickable(onClick = onBack).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("\u2190", color = SignalInk, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Mono("TUNNELS / EDIT", SignalInk, 10)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "Edit tunnel",
                    color = SignalInk,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.04).em
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Mono("SAVES TO", SignalMuted, 9)
                    Mono(tunnel.name.uppercase() + ".CONF", SignalMuted, 9)
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = SignalInk, thickness = 2.dp)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Mono("01 INTERFACE", SignalMuted, 10)
            HorizontalDivider(color = SignalRule)
            EditField("Name", form.name) { form = form.copy(name = it) }
            EditField("Addresses", form.addresses) { form = form.copy(addresses = it) }
            EditField("DNS servers", form.dns) { form = form.copy(dns = it) }
            EditField("Listen port", form.listenPort) { form = form.copy(listenPort = it) }
            EditField("MTU", form.mtu) { form = form.copy(mtu = it) }
            if (config != null) {
                Spacer(Modifier.height(8.dp))
                KV("Public key", config.`interface`.keyPair.publicKey.toBase64())
            }
            Spacer(Modifier.height(14.dp))
            Mono("02 PEER 1", SignalMuted, 10)
            HorizontalDivider(color = SignalRule)
            EditField("Endpoint", form.endpoint) { form = form.copy(endpoint = it) }
            EditField("Allowed IPs", form.allowedIps) { form = form.copy(allowedIps = it) }
            EditField("Persistent keepalive", form.keepalive) { form = form.copy(keepalive = it) }
            error?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = SignalDanger, fontSize = 11.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(SignalInk)
                .clickable {
                    val base = config ?: return@clickable
                    val proxy = ConfigProxy(base)
                    proxy.`interface`.addresses = form.addresses
                    proxy.`interface`.dnsServers = form.dns
                    proxy.`interface`.listenPort = form.listenPort
                    proxy.`interface`.mtu = form.mtu
                    proxy.peers.firstOrNull()?.apply {
                        endpoint = form.endpoint
                        allowedIps = form.allowedIps
                        persistentKeepalive = form.keepalive
                    }
                    runCatching { proxy.resolve() }
                        .onSuccess { onSave(tunnel, form.name, it) }
                        .onFailure { error = it.message ?: "Invalid config" }
                }
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Save", color = SignalGround, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}

private data class EditForm(
    val name: String,
    val addresses: String,
    val dns: String,
    val listenPort: String,
    val mtu: String,
    val endpoint: String,
    val allowedIps: String,
    val keepalive: String
)

@Composable
private fun EditField(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Mono(label, SignalMuted, 10)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
            cursorBrush = SolidColor(SignalYellow),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
        )
        HorizontalDivider(color = SignalRule, thickness = 1.dp)
    }
}

/* ------------------------------------------------------------------ root */

@Composable
fun SignalApp(
    viewModel: SignalViewModel,
    onToggle: (ObservableTunnel, Boolean) -> Unit,
    onCreateTunnel: (String, Config) -> Unit,
    onImport: () -> Unit,
    onScan: () -> Unit,
    onSave: (ObservableTunnel, String, Config) -> Unit,
    onOpenLog: () -> Unit,
    onDonate: () -> Unit,
    onAddTile: () -> Unit,
    addTileAvailable: Boolean,
    pendingImport: Boolean,
    onConfirmImport: (String) -> Unit,
    onDismissImport: () -> Unit,
    versionName: String
) {
    var detail by remember { mutableStateOf<ObservableTunnel?>(null) }
    var editing by remember { mutableStateOf<ObservableTunnel?>(null) }
    var settings by remember { mutableStateOf(false) }
    var addSheet by remember { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    // Touch revision so state changes recompose this scope.
    val revision = viewModel.revision
    val tunnels = viewModel.tunnels
    val configs = viewModel.configs
    val optimistic = viewModel.optimistic

    val openTunnel = detail?.let { viewModel.findByKey(it.name) } ?: detail
    val editTunnel = editing?.let { viewModel.findByKey(it.name) } ?: editing

    when {
        creating -> SignalCreateScreen(
            onBack = { creating = false },
            onCreate = { name, config ->
                onCreateTunnel(name, config)
                creating = false
            }
        )

        settings -> Box(
            Modifier
                .fillMaxSize()
                .background(SignalGround)
                .safeDrawingPadding()
        ) {
            SettingsScreen(
                onBack = { settings = false },
                onOpenLog = onOpenLog,
                onDonate = onDonate,
                onAddTile = onAddTile,
                addTileAvailable = addTileAvailable,
                versionName = versionName
            )
        }

        editTunnel != null -> SignalEditorScreen(
            tunnel = editTunnel,
            config = configs[editTunnel.name],
            onBack = { editing = null },
            onSave = { tunnel, name, config ->
                onSave(tunnel, name, config)
                editing = null
            }
        )

        openTunnel != null -> SignalDetailScreen(
            tunnel = openTunnel,
            config = configs[openTunnel.name],
            optimistic = optimistic,
            revision = revision,
            onBack = { detail = null },
            onToggle = onToggle,
            onEdit = { editing = openTunnel }
        )

        else -> SignalListScreen(
            tunnels = tunnels,
            configs = configs,
            optimistic = optimistic,
            revision = revision,
            onToggle = onToggle,
            onOpen = { detail = it },
            onAdd = { addSheet = true },
            onSettings = { settings = true }
        )
    }

    if (addSheet) {
        AddTunnelSheet(
            onCreate = { addSheet = false; creating = true },
            onImport = { addSheet = false; onImport() },
            onScan = { addSheet = false; onScan() },
            onDismiss = { addSheet = false }
        )
    }
    if (pendingImport) {
        NamingDialog(
            onConfirm = onConfirmImport,
            onDismiss = onDismissImport
        )
    }
}
