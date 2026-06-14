package com.testtotalinpro.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.testtotalinpro.app.data.NetworkClient

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf(NetworkClient.getBaseUrl()) }
    var currentUrl by remember { mutableStateOf(NetworkClient.getBaseUrl()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Pengaturan",
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Pengaturan API",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Divider()

        // Info Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.infoContainer(alpha = 0.2f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Informasi",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Tentang Base URL",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Secara default, emulator Android menggunakan IP 10.0.2.2 untuk mengakses localhost komputer host Anda. Jika Anda menggunakan perangkat fisik, pastikan perangkat terhubung ke Wi-Fi yang sama dan gunakan alamat IP lokal komputer Anda (contoh: 192.168.1.100:8000).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Configuration Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Konfigurasi Koneksi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // Current Active URL Display
                Text(
                    text = "URL Aktif Saat Ini: $currentUrl",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Base URL API") },
                    placeholder = { Text("http://10.0.2.2:8000/") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val defaultUrl = "http://10.0.2.2:8000/"
                            urlInput = defaultUrl
                            NetworkClient.updateBaseUrl(context, defaultUrl)
                            currentUrl = NetworkClient.getBaseUrl()
                            Toast.makeText(context, "Reset ke URL default sukses!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset Default")
                    }

                    Button(
                        onClick = {
                            if (urlInput.isNotBlank()) {
                                NetworkClient.updateBaseUrl(context, urlInput)
                                currentUrl = NetworkClient.getBaseUrl()
                                urlInput = currentUrl
                                Toast.makeText(context, "URL berhasil disimpan!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = urlInput.isNotBlank()
                    ) {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}

// Helper extension for styled info container
@Composable
fun ColorScheme.infoContainer(alpha: Float): androidx.compose.ui.graphics.Color {
    return this.primaryContainer.copy(alpha = alpha)
}
