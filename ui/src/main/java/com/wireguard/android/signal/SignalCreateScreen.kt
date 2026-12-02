/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.sp
import com.wireguard.android.viewmodel.ConfigProxy
import com.wireguard.config.Config

@Composable
fun SignalCreateScreen(
    onBack: () -> Unit,
    onCreate: (String, Config) -> Unit
) {
    BackHandler { onBack() }
    val proxy = remember {
        ConfigProxy().apply { `interface`.generateKeyPair() }
    }
    var name by remember { mutableStateOf("") }
    var addresses by remember { mutableStateOf("") }
    var dns by remember { mutableStateOf("") }
    var listenPort by remember { mutableStateOf("") }
    var mtu by remember { mutableStateOf("") }
    var peerKey by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("") }
    var allowedIps by remember { mutableStateOf("") }
    var keepalive by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(SignalGround)
            .safeDrawingPadding()
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                Modifier.clickable(onClick = onBack).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("\u2190", color = SignalInk, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text("TUNNELS / NEW", color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "New tunnel",
                    color = SignalInk,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.04).sp
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("KEYPAIR", color = SignalMuted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                    Text("GENERATED", color = SignalMuted, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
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
            MonoLabel("01 INTERFACE", SignalMuted)
            HorizontalDivider(color = SignalRule)
            CreateField("Name", name, "e.g. office") { name = it }
            CreateField("Addresses", addresses, "10.7.0.2/32") { addresses = it }
            CreateField("DNS servers", dns, "10.7.0.1") { dns = it }
            CreateField("Listen port", listenPort, "empty = random") { listenPort = it }
            CreateField("MTU", mtu, "empty = default") { mtu = it }

            Spacer(Modifier.height(12.dp))
            MonoLabel("PUBLIC KEY (beri ke server)", SignalMuted)
            HorizontalDivider(color = SignalRule)
            Text(
                proxy.`interface`.publicKey,
                color = SignalInk,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            HorizontalDivider(color = SignalRule)

            Spacer(Modifier.height(14.dp))
            MonoLabel("02 PEER 1", SignalMuted)
            HorizontalDivider(color = SignalRule)
            CreateField("Public key", peerKey, "server public key") { peerKey = it }
            CreateField("Endpoint", endpoint, "host:port") { endpoint = it }
            CreateField("Allowed IPs", allowedIps, "0.0.0.0/0, ::/0") { allowedIps = it }
            CreateField("Persistent keepalive", keepalive, "empty = off") { keepalive = it }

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
                    if (name.isBlank()) {
                        error = "Name is required"
                        return@clickable
                    }
                    if (peerKey.isBlank()) {
                        error = "Peer public key is required"
                        return@clickable
                    }
                    val peer = proxy.peers.firstOrNull() ?: proxy.addPeer()
                    proxy.`interface`.addresses = addresses
                    proxy.`interface`.dnsServers = dns
                    proxy.`interface`.listenPort = listenPort
                    proxy.`interface`.mtu = mtu
                    peer.publicKey = peerKey
                    peer.endpoint = endpoint
                    peer.allowedIps = allowedIps
                    peer.persistentKeepalive = keepalive
                    runCatching { proxy.resolve() }
                        .onSuccess { onCreate(name, it) }
                        .onFailure { error = it.message ?: "Invalid config" }
                }
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                "Create",
                color = SignalGround,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MonoLabel(text: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text,
        color = color,
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun CreateField(label: String, value: String, placeholder: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(label, color = SignalMuted, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
            cursorBrush = SolidColor(SignalYellow),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, color = SignalMuted.copy(alpha = 0.6f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
                inner()
            }
        )
        HorizontalDivider(color = SignalRule, thickness = 1.dp)
    }
}
