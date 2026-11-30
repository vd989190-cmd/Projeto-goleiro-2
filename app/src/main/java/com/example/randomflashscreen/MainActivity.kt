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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var hasOverlayPermission by remember {
                        mutableStateOf(Settings.canDrawOverlays(this))
                    }
                    var isFlashActive by remember { mutableStateOf(false) }

                    FlashScreenControl(
                        hasOverlayPermission = hasOverlayPermission,
                        isFlashActive = isFlashActive,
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

                            val serviceIntent = Intent(this, FlashOverlayService::class.java)
                            if (isFlashActive) {
                                stopService(serviceIntent)
                                isFlashActive = false
                            } else {
                                startService(serviceIntent)
                                isFlashActive = true
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var hasOverlayPermission by remember {
                        mutableStateOf(Settings.canDrawOverlays(this))
                    }
                    var isFlashActive by remember { mutableStateOf(false) }

                    FlashScreenControl(
                        hasOverlayPermission = hasOverlayPermission,
                        isFlashActive = isFlashActive,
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

                            val serviceIntent = Intent(this, FlashOverlayService::class.java)
                            if (isFlashActive) {
                                stopService(serviceIntent)
                                isFlashActive = false
                            } else {
                                startService(serviceIntent)
                                isFlashActive = true
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashScreenControl(
    hasOverlayPermission: Boolean,
    isFlashActive: Boolean,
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
            text = "Treino de Reflexos - Flash Aleatório",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (hasOverlayPermission) {
                "Permissão de sobreposição ativa."
            } else {
                "Ative a permissão de sobrepor outros apps para usar o flash na tela."
            },
            textAlign = TextAlign.Center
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
