package com.example.randomflashscreen

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderScreen()
    }

    override fun onResume() {
        super.onResume()
        renderScreen()
    }

    private fun renderScreen() {
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var hasOverlayPermission by remember {
                        mutableStateOf(Settings.canDrawOverlays(this))
                    }
                    var isFlashActive by remember { mutableStateOf(false) }

                    // Tempo que cada luz verde fica acesa (em milissegundos): 100ms a 1500ms
                    var flashDurationMs by remember { mutableFloatStateOf(250f) }

                    // Intervalo entre cada aparição de luz (em milissegundos): 200ms a 3000ms
                    var intervalMs by remember { mutableFloatStateOf(1000f) }

                    FlashScreenControl(
                        hasOverlayPermission = hasOverlayPermission,
                        isFlashActive = isFlashActive,
                        flashDurationMs = flashDurationMs,
                        intervalMs = intervalMs,
                        onFlashDurationChange = { newValue ->
                            flashDurationMs = newValue
                            if (isFlashActive) {
                                sendServiceUpdate(
                                    duration = newValue.roundToInt().toLong(),
                                    interval = intervalMs.roundToInt().toLong()
                                )
                            }
                        },
                        onIntervalChange = { newValue ->
                            intervalMs = newValue
                            if (isFlashActive) {
                                sendServiceUpdate(
                                    duration = flashDurationMs.roundToInt().toLong(),
                                    interval = newValue.roundToInt().toLong()
                                )
                            }
                        },
                        onRequestPermission = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                            startActivity(intent)
                        },
                        onToggleFlash = {
                            hasOverlayPermission = Settings.canDrawOverlays(this)
                            if (!hasOverlayPermission) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName")
                                )
                                startActivity(intent)
                                return@FlashScreenControl
                            }

                            if (isFlashActive) {
                                val stopIntent = Intent(this, FlashOverlayService::class.java).apply {
                                    action = FlashOverlayService.ACTION_STOP
                                }
                                stopService(stopIntent)
                                isFlashActive = false
                            } else {
                                sendServiceUpdate(
                                    duration = flashDurationMs.roundToInt().toLong(),
                                    interval = intervalMs.roundToInt().toLong()
                                )
                                isFlashActive = true
                            }
                        }
                    )
                }
            }
        }
    }

    private fun sendServiceUpdate(duration: Long, interval: Long) {
        val intent = Intent(this, FlashOverlayService::class.java).apply {
            action = FlashOverlayService.ACTION_START
            putExtra(FlashOverlayService.EXTRA_FLASH_DURATION_MS, duration)
            putExtra(FlashOverlayService.EXTRA_INTERVAL_MS, interval)
        }
        startService(intent)
    }
}

@Composable
private fun FlashScreenControl(
    hasOverlayPermission: Boolean,
    isFlashActive: Boolean,
    flashDurationMs: Float,
    intervalMs: Float,
    onFlashDurationChange: (Float) -> Unit,
    onIntervalChange: (Float) -> Unit,
    onRequestPermission: () -> Unit,
    onToggleFlash: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Treino de Reflexos - Grade 6 Zonas",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (hasOverlayPermission) {
                "1 luz verde aleatória por vez (2x3)."
            } else {
                "Ative a permissão de sobrepor outros apps para usar o flash na tela."
            },
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Tempo de cada luz acesa: ${flashDurationMs.roundToInt()} ms",
            style = MaterialTheme.typography.bodyLarge
        )
        Slider(
            value = flashDurationMs,
            onValueChange = onFlashDurationChange,
            valueRange = 100f..1500f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Intervalo entre luzes: ${intervalMs.roundToInt()} ms",
            style = MaterialTheme.typography.bodyLarge
        )
        Slider(
            value = intervalMs,
            onValueChange = onIntervalChange,
            valueRange = 200f..3000f,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!hasOverlayPermission) {
            Button(onClick = onRequestPermission) {
                Text("Permitir sobreposição")
            }
        } else {
            Button(onClick = onToggleFlash) {
                Text(if (isFlashActive) "Parar flash" else "Iniciar flash")
            }
        }
    }
}

