/*
 * Copyright © 2017-2025 WireGuard LLC. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package com.wireguard.android.signal

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import androidx.appcompat.app.AlertDialog
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.wireguard.android.Application
import com.wireguard.android.BuildConfig
import com.wireguard.android.QuickTileService
import com.wireguard.android.R
import com.wireguard.android.activity.LogViewerActivity
import com.wireguard.android.backend.RustBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.android.model.ObservableTunnel
import com.wireguard.android.updater.Updater
import com.wireguard.android.util.ToolsInstaller
import com.wireguard.android.util.TunnelImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.wireguard.config.Config
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets

/** Compose front end for the Android phone UI (SIGNAL, night). */
class SignalActivity : ComponentActivity() {
    private val viewModel: SignalViewModel by viewModels()
    private var pending: Pair<ObservableTunnel, Boolean>? = null
    private var importText: String? = null
    private var showNaming by mutableStateOf(false)
    private lateinit var vpnLauncher: ActivityResultLauncher<Intent>

    private val importLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            var message = ""
            runCatching {
                TunnelImporter.importTunnel(contentResolver, uri) { message = it.toString() }
            }.onFailure { message = it.message ?: "Import failed" }
            if (message.isNotEmpty()) toast(message)
            viewModel.refresh()
        }
    }

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        val text = result.contents ?: return@registerForActivityResult
        importText = text
        showNaming = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vpnLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val pendingToggle = pending
            pending = null
            if (pendingToggle == null) return@registerForActivityResult
            if (result.resultCode == Activity.RESULT_OK) {
                applyState(pendingToggle.first, pendingToggle.second)
            } else {
                viewModel.clearPending(pendingToggle.first.name)
                toast("VPN permission denied")
            }
        }
        setContent {
            SignalTheme {
                SignalApp(
                    viewModel = viewModel,
                    onToggle = ::toggle,
                    onCreateTunnel = ::createTunnel,
                    onImport = { importLauncher.launch("*/*") },
                    onScan = {
                        scanLauncher.launch(
                            ScanOptions()
                                .setOrientationLocked(false)
                                .setBeepEnabled(false)
                                .setPrompt(getString(R.string.qr_code_hint))
                        )
                    },
                    onSave = ::save,
                    onOpenLog = { startActivity(Intent(this, LogViewerActivity::class.java)) },
                    onInstallTools = ::installTools,
                    onDonate = ::donate,
                    onAddTile = ::addQuickTile,
                    addTileAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    pendingImport = showNaming,
                    onConfirmImport = ::confirmImport,
                    onDismissImport = {
                        showNaming = false
                        importText = null
                    },
                    versionName = BuildConfig.VERSION_NAME
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    private fun toggle(tunnel: ObservableTunnel, up: Boolean) {
        Log.d("SignalUi", "toggle ${tunnel.name} -> $up")
        viewModel.markPending(tunnel.name, up)
        lifecycleScope.launch {
            val backend = runCatching { Application.getBackend() }.getOrNull()
            if (backend is RustBackend) {
                val prepare = runCatching { RustBackend.VpnService.prepare(this@SignalActivity) }.getOrNull()
                if (prepare != null) {
                    pending = tunnel to up
                    vpnLauncher.launch(prepare)
                    return@launch
                }
            }
            applyState(tunnel, up)
        }
    }

    private fun applyState(tunnel: ObservableTunnel, up: Boolean) {
        lifecycleScope.launch {
            runCatching { tunnel.setStateAsync(if (up) Tunnel.State.UP else Tunnel.State.DOWN) }
                .onSuccess { Log.d("SignalUi", "state now ${tunnel.state}") }
                .onFailure {
                    viewModel.clearPending(tunnel.name)
                    toast(it.message ?: "Could not change tunnel state")
                }
            viewModel.refresh()
        }
    }

    private fun installTools() {
        lifecycleScope.launch {
            toast(getString(R.string.tools_installer_working))
            val result = withContext(Dispatchers.IO) {
                runCatching { Application.getToolsInstaller().install() }.getOrNull()
            }
            val message = when {
                result == null -> R.string.tools_installer_failure
                result and (ToolsInstaller.YES or ToolsInstaller.MAGISK) == (ToolsInstaller.YES or ToolsInstaller.MAGISK) ->
                    R.string.tools_installer_success_magisk
                result and (ToolsInstaller.YES or ToolsInstaller.SYSTEM) == (ToolsInstaller.YES or ToolsInstaller.SYSTEM) ->
                    R.string.tools_installer_success_system
                else -> R.string.tools_installer_failure
            }
            toast(getString(message))
        }
    }

    private fun createTunnel(name: String, config: Config) {
        lifecycleScope.launch {
            runCatching { Application.getTunnelManager().create(name, config) }
                .onFailure { toast(it.message ?: "Could not create tunnel") }
            viewModel.refresh()
        }
    }

    private fun save(tunnel: ObservableTunnel, name: String, config: Config) {
        lifecycleScope.launch {
            runCatching {
                if (name != tunnel.name) tunnel.setNameAsync(name)
                tunnel.setConfigAsync(config)
            }.onFailure { toast(it.message ?: "Could not save") }
            viewModel.refresh()
        }
    }

    private fun confirmImport(name: String) {
        val text = importText
        showNaming = false
        importText = null
        if (text == null) return
        lifecycleScope.launch {
            runCatching {
                val config = Config.parse(ByteArrayInputStream(text.toByteArray(StandardCharsets.UTF_8)))
                Application.getTunnelManager().create(name, config)
            }.onFailure { toast(it.message ?: "Import failed") }
            viewModel.refresh()
        }
    }

    private fun donate() {
        if (Updater.installerIsGooglePlay(this)) {
            AlertDialog.Builder(this)
                .setTitle(R.string.donate_title)
                .setMessage(R.string.donate_google_play_disappointment)
                .show()
            return
        }
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, "https://www.wireguard.com/donations/".toUri()))
        }.onFailure { toast(it.message ?: "Could not open link") }
    }

    private fun addQuickTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val statusBarManager = getSystemService(StatusBarManager::class.java) ?: return
        statusBarManager.requestAddTileService(
            ComponentName(this, QuickTileService::class.java),
            getString(R.string.quick_settings_tile_action),
            Icon.createWithResource(this, R.drawable.ic_tile),
            mainExecutor
        ) { result ->
            if (result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED &&
                result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
            ) {
                toast(getString(R.string.quick_settings_tile_add_failure, result))
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
