package com.testtotalinpro.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.testtotalinpro.app.ui.components.DataColumn
import com.testtotalinpro.app.ui.components.DataTable
import com.testtotalinpro.app.ui.viewmodel.TransaksiViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransaksiScreen(
    viewModel: TransaksiViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val transaksiList by viewModel.transaksiList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val pageSize by viewModel.pageSize.collectAsState()
    val totalItems by viewModel.totalItems.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var inputTanggal by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    val columns = listOf(
        DataColumn("ID", width = 60.dp),
        DataColumn("No Transaksi", width = 150.dp, weight = 1f),
        DataColumn("Tanggal", width = 180.dp),
    )

    LaunchedEffect(Unit) {
        viewModel.fetchData()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fitur 2: Transaksi",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { viewModel.fetchData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    Button(
                        onClick = {
                            // Prefill with current date/time
                            inputTanggal = dateFormat.format(Date())
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Transaksi",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah")
                    }
                }
            }

            // Realtime Search Input (by transaction number)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari berdasarkan nomor transaksi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )

            // Error Message
            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // Datatable
            DataTable(
                columns = columns,
                items = transaksiList,
                isLoading = isLoading,
                currentPage = currentPage,
                totalPages = totalPages,
                pageSize = pageSize,
                totalItems = totalItems,
                onPageChanged = { viewModel.onPageChanged(it) },
                onPageSizeChanged = { viewModel.onPageSizeChanged(it) },
                modifier = Modifier.weight(1f)
            ) { transaksi ->
                listOf(
                    transaksi.id.toString(),
                    transaksi.noTransaksi,
                    transaksi.tanggal,
                )
            }
        }

        // Add Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Tambah Transaksi Baru") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Format tanggal: YYYY-MM-DD HH:MM:SS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = inputTanggal,
                            onValueChange = { inputTanggal = it },
                            label = { Text("Tanggal Transaksi") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = { inputTanggal = dateFormat.format(Date()) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Gunakan Waktu Sekarang")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputTanggal.isNotBlank()) {
                                viewModel.addTransaksi(inputTanggal) {
                                    showAddDialog = false
                                }
                            }
                        },
                        enabled = inputTanggal.isNotBlank() && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Simpan")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}
