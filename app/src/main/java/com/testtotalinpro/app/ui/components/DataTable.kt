package com.testtotalinpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed

data class DataColumn(
    val title: String,
    val width: Dp = 120.dp,
    val weight: Float? = null
)

@Composable
fun <T> DataTable(
    columns: List<DataColumn>,
    items: List<T>,
    isLoading: Boolean,
    currentPage: Int,
    totalPages: Int,
    pageSize: Int,
    totalItems: Int,
    onPageChanged: (Int) -> Unit,
    onPageSizeChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    rowContent: @Composable (T) -> List<String>
) {
    var sizeMenuExpanded by remember { mutableStateOf(false) }
    val pageSizes = listOf(5, 10, 20, 50)
    val horizontalScrollState = rememberScrollState()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Table content (scrollable horizontally if columns exceed screen width)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState)
            ) {
                Column(
                    modifier = Modifier.width(
                        columns.map { it.width.value }.sum().dp
                    )
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                            )
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        columns.forEach { col ->
                            val cellModifier = if (col.weight != null) {
                                Modifier.weight(col.weight)
                            } else {
                                Modifier.width(col.width)
                            }
                            Text(
                                text = col.title,
                                modifier = cellModifier.padding(horizontal = 4.dp),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        }
                    }

                    // Body Rows
                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada data tersedia",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 400.dp)
                        ) {
                            itemsIndexed(items) { index, item ->
                                val rowData = rowContent(item)
                                val isEven = index % 2 == 0

                                val rowBackground = if (isEven) {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowBackground)
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    columns.forEachIndexed { colIndex, col ->
                                        val cellModifier = if (col.weight != null) {
                                            Modifier.weight(col.weight)
                                        } else {
                                            Modifier.width(col.width)
                                        }

                                        val textValue = rowData.getOrNull(colIndex) ?: ""

                                        Text(
                                            text = textValue,
                                            modifier = cellModifier.padding(horizontal = 4.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            overflow = TextOverflow.Ellipsis,
                                            maxLines = 2
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pagination Controls Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Entries Info
                val startEntry = if (totalItems == 0) 0 else (currentPage - 1) * pageSize + 1
                val endEntry = minOf(currentPage * pageSize, totalItems)
                Text(
                    text = "Menampilkan $startEntry - $endEntry dari $totalItems data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Page navigation and page size selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Page Size Dropdown
                    Box {
                        OutlinedButton(
                            onClick = { sizeMenuExpanded = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "$pageSize / hal",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Icon(
                                imageVector = if (sizeMenuExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Pilih ukuran halaman",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = sizeMenuExpanded,
                            onDismissRequest = { sizeMenuExpanded = false }
                        ) {
                            pageSizes.forEach { size ->
                                DropdownMenuItem(
                                    text = { Text(text = "$size item / hal") },
                                    onClick = {
                                        onPageSizeChanged(size)
                                        sizeMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Navigation buttons
                    IconButton(
                        onClick = { onPageChanged(currentPage - 1) },
                        enabled = currentPage > 1 && !isLoading,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Halaman Sebelumnya",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "$currentPage / $totalPages",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = { onPageChanged(currentPage + 1) },
                        enabled = currentPage < totalPages && !isLoading,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Halaman Selanjutnya",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
