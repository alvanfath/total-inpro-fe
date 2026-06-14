package com.testtotalinpro.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.testtotalinpro.app.ui.components.GroupName
import com.testtotalinpro.app.ui.components.TreeNodeItem
import com.testtotalinpro.app.ui.viewmodel.UserNamaViewModel

@Composable
fun UserNamaScreen(
    viewModel: UserNamaViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userList by viewModel.userList.collectAsState()
    val groupedList by viewModel.groupedList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val pageSize by viewModel.pageSize.collectAsState()
    val totalItems by viewModel.totalItems.collectAsState()
    val columns = listOf(
        DataColumn("ID", width = 200.dp, weight = 1f),
        DataColumn("Nama", width = 200.dp, weight = 1f),
    )
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchData()
        viewModel.fetchGroupedName()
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
                    text = "Fitur 1: User Nama",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { viewModel.fetchData()
                    viewModel.fetchGroupedName()}) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }

                }
            }

            // Realtime Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari berdasarkan nama...") },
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
                items = userList,
                isLoading = isLoading,
                currentPage = currentPage,
                totalPages = totalPages,
                pageSize = pageSize,
                totalItems = totalItems,
                onPageChanged = { viewModel.onPageChanged(it) },
                onPageSizeChanged = { viewModel.onPageSizeChanged(it) },
                modifier = Modifier.fillMaxWidth()
            ) { user ->
                listOf(
                    user.id.toString(),
                    user.nama,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.padding(12.dp)
                ) {

                    items(groupedList) { root ->

                        GroupName(
                            node = root
                        )

                    }
                }
            }

        }
    }
}
