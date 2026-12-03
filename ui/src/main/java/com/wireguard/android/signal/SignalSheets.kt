/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.wireguard.android.Application
import com.wireguard.android.R
import com.wireguard.android.util.UserKnobs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTunnelSheet(onCreate: () -> Unit, onImport: () -> Unit, onScan: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SignalCard,
        contentColor = SignalInk
    ) {
        Column(Modifier.padding(bottom = 24.dp)) {
            SheetRow("Create tunnel", "Name it, then fill the interface and one peer", onCreate)
            HorizontalDivider(color = SignalRule, thickness = 1.dp)
            SheetRow("Import from file", ".conf or .zip", onImport)
            HorizontalDivider(color = SignalRule, thickness = 1.dp)
            SheetRow("Scan QR code", "Point at a WireGuard config", onScan)
        }
    }
}

@Composable
private fun SheetRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(title, color = SignalInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = SignalMuted, fontSize = 11.sp)
    }
}

@Composable
fun NamingDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("imported") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SignalCard,
        titleContentColor = SignalInk,
        textContentColor = SignalMuted,
        title = { Text("Name this tunnel", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Imported from QR / text", fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                BasicTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    textStyle = TextStyle(color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 14.sp),
                    cursorBrush = SolidColor(SignalYellow),
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = SignalInk, thickness = 1.dp)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) {
                Text("SAVE", color = SignalYellow, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = SignalMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }
    )
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenLog: () -> Unit,
    onInstallTools: () -> Unit,
    onDonate: () -> Unit,
    onAddTile: () -> Unit,
    addTileAvailable: Boolean,
    versionName: String
) {

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier.clickable(onClick = onBack).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("\u2190", color = SignalInk, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text("TUNNELS", color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        }
        Text(
            "Settings",
            color = SignalInk,
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.04).sp
        )
        Spacer(Modifier.height(14.dp))
        SettingsGroup("01", "Tunnel") {
            ToggleKnob(
                flow = UserKnobs.restoreOnBoot,
                setter = UserKnobs::setRestoreOnBoot,
                title = "Restore on boot",
                subtitle = "Bring tunnels up after a reboot"
            )
            ToggleKnob(
                flow = UserKnobs.multipleTunnels,
                setter = UserKnobs::setMultipleTunnels,
                title = "Multiple simultaneous tunnels",
                subtitle = "Kernel module backend only — the Rust backend runs one tunnel"
            )
        }
        Spacer(Modifier.height(14.dp))
        SettingsGroup("02", "Advanced") {
            ToggleKnob(
                flow = UserKnobs.allowRemoteControlIntents,
                setter = UserKnobs::setAllowRemoteControlIntents,
                title = "Allow remote control apps",
                subtitle = null
            )
            LinkRow(
                stringResource(R.string.tools_installer_title),
                stringResource(R.string.tools_installer_initial),
                onInstallTools
            )
            LinkRow("View application log", "Logs may assist with debugging", onOpenLog)
            if (addTileAvailable) LinkRow("Add tile to quick settings panel", null, onAddTile)
        }
        Spacer(Modifier.height(14.dp))
        SettingsGroup("03", "About") {
            LinkRow("\u2665 Donate to the WireGuard Project", null, onDonate)
        }
        Spacer(Modifier.height(18.dp))
        Text("WireGuard for Android", color = SignalInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "v$versionName \u00B7 RUST USERSPACE",
            color = SignalMuted,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsGroup(number: String, title: String, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = SignalDanger, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        Spacer(Modifier.width(8.dp))
        Text(title.uppercase(), color = SignalInk, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
    }
    HorizontalDivider(color = SignalInk, thickness = 1.dp)
    content()
}

/**
 * A preference row that flips immediately and persists on the application scope, so
 * leaving the screen right after tapping cannot cancel the write.
 */
@Composable
private fun ToggleKnob(
    flow: Flow<Boolean>,
    setter: suspend (Boolean) -> Unit,
    title: String,
    subtitle: String?
) {
    val rememberedFlow = remember { flow }
    val stored by rememberedFlow.collectAsState(initial = false)
    var local by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(stored) { if (local == stored) local = null }
    val appScope = remember { Application.getCoroutineScope() }
    ToggleRow(title, subtitle, local ?: stored) { value ->
        android.util.Log.d("SignalUi", "pref $title -> $value (stored=$stored)")
        local = value
        appScope.launch {
            runCatching { setter(value) }.onFailure {
                android.util.Log.e("SignalUi", "pref $title failed", it)
                local = null
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = SignalInk, fontSize = 13.sp)
            if (subtitle != null) Text(subtitle, color = SignalMuted, fontSize = 10.sp)
        }
        SignalSwitch(checked = checked, onCheckedChange = onChange)
    }
    HorizontalDivider(color = SignalRule, thickness = 1.dp)
}

@Composable
private fun LinkRow(title: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = SignalInk, fontSize = 13.sp)
            if (subtitle != null) Text(subtitle, color = SignalMuted, fontSize = 10.sp)
        }
        Text("\u203A", color = SignalMuted, fontSize = 16.sp)
    }
    HorizontalDivider(color = SignalRule, thickness = 1.dp)
}
