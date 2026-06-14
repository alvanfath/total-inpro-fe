package com.testtotalinpro.app.ui.screens

import android.widget.Space
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.testtotalinpro.app.data.TreeNode
import com.testtotalinpro.app.data.TreeNodeAll
import com.testtotalinpro.app.ui.components.DataColumn
import com.testtotalinpro.app.ui.components.DataTable
import com.testtotalinpro.app.ui.components.TreeNodeItem
import com.testtotalinpro.app.ui.viewmodel.TreeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreeScreen(
    viewModel: TreeViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val treeNodes by viewModel.treeNodes.collectAsState()
    val treePaths by viewModel.treePath.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedParentPath by remember { mutableStateOf<String?>(null) }
    var selectedParentId by remember { mutableStateOf<Int?>(null) }
    var inputChildName by remember { mutableStateOf("") }
    var parentDropdownExpanded by remember { mutableStateOf(false) }

    // Toggle between Table View and Interactive Tree View
    var isTreeViewMode by remember { mutableStateOf(false) }

    // Client-side pagination states for the Table View since API does not paginate Tree
    var currentPage by remember { mutableIntStateOf(1) }
    var pageSize by remember { mutableIntStateOf(10) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.fetchData()
        viewModel.fetchDataTree()
    }

    // Prepare columns for Table View
    val columns = listOf(
        DataColumn("Path", width = 360.dp, weight = 1f)
    )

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
                    text = "Fitur 3: Tree Path",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.fetchData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }

                    // Mode Toggle Button
                    IconToggleButton(
                        checked = isTreeViewMode,
                        onCheckedChange = { isTreeViewMode = it }
                    ) {
                        if (isTreeViewMode) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Tampilan Tabel")
                        } else {
                            Icon(Icons.Default.Share, contentDescription = "Tampilan Pohon")
                        }
                    }

                    Button(
                        onClick = {
                            selectedParentPath = null
                            inputChildName = ""
                            showAddDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Path",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah")
                    }
                }
            }

            // Realtime Search Input (by full_path)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari berdasarkan full path...") },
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

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (treeNodes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada data tree",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                if (isTreeViewMode) {
                    // Premium Interactive Tree Layout
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Struktur Folder Hirarki",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // Find root nodes (parent is null or not found in current list keys)
                                // Let's check: a root node in our DB typically has parent null.
                                val rootNodes = treeNodes.filter { it.parentId == null }
                                items(rootNodes) { root ->
                                    InteractiveTreeNodeItem(
                                        node = root,
                                        allNodes = treeNodes,
                                        level = 0
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Datatable Layout with client-side pagination
                    val totalItems = treeNodes.size
                    val totalPages = (totalItems + pageSize - 1) / pageSize
                    val startIdx = (currentPage - 1) * pageSize
                    val endIdx = minOf(startIdx + pageSize, totalItems)
                    val paginatedNodes = if (startIdx < totalItems) {
                        treeNodes.subList(startIdx, endIdx)
                    } else {
                        emptyList()
                    }

                    DataTable(
                        columns = columns,
                        items = paginatedNodes,
                        isLoading = false,
                        currentPage = currentPage,
                        totalPages = maxOf(totalPages, 1),
                        pageSize = pageSize,
                        totalItems = totalItems,
                        onPageChanged = { currentPage = it },
                        onPageSizeChanged = {
                            pageSize = it
                            currentPage = 1
                        },
                        modifier = Modifier.weight(1f)
                    ) { node ->
                        listOf(
                            node.fullPath,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if(isLoading){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }else if(treePaths.isEmpty()){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada data tree",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }else{
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        items(treePaths) { root ->

                            TreeNodeItem(
                                node = root
                            )

                        }
                    }
                }
            }
        }

        // Add Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Tambah Tree") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Silakan pilih parent path dan masukkan nama child baru.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Parent Selector Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ExposedDropdownMenuBox(
                                expanded = parentDropdownExpanded,
                                onExpandedChange = { parentDropdownExpanded = !parentDropdownExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedParentPath ?: "None (Root - null)",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Parent (Path)") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = parentDropdownExpanded,
                                    onDismissRequest = { parentDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("None (Root - null)") },
                                        onClick = {
                                            selectedParentPath = null
                                            parentDropdownExpanded = false
                                        }
                                    )
                                    // Generate parents from unique full_paths in treeNodes
                                    val availableParents = treeNodes.map { it }.distinct()
                                    availableParents.forEach { node ->
                                        DropdownMenuItem(
                                            text = { Text(node.fullPath) },
                                            onClick = {
                                                selectedParentId = node.id
                                                selectedParentPath = node.fullPath
                                                parentDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Child Node Name Input
                        OutlinedTextField(
                            value = inputChildName,
                            onValueChange = { inputChildName = it },
                            label = { Text("Nama Node Baru (Child)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputChildName.isNotBlank()) {
                                viewModel.addTreeNode(selectedParentId, inputChildName) {
                                    showAddDialog = false
                                }
                            }
                        },
                        enabled = inputChildName.isNotBlank() && !isLoading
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

@Composable
fun InteractiveTreeNodeItem(
    node: TreeNode,
    allNodes: List<TreeNode>,
    level: Int
) {
    // Find direct children of this node
    // Let's check: in the response, a child's parent points to the child name of its parent,
    // or does it point to parent's full_path?
    // According to line 536: "parent": "Root", "child": "FolderA", "full_path": "/Root/FolderA"
    // So parent field in database seems to store the "child name" of parent, e.g. "Root".
    // Wait, if it stores child name, does it link child to parent.child?
    // Let's find children of this node:
    // If this node is "Root" (full_path: "/Root"), its children will have parent = "Root"
    val children = allNodes.filter { it.fullPath != node.fullPath }
    
    var isExpanded by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded }
                .padding(start = (level * 16).dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (children.isNotEmpty()) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.PlayArrow,
                    contentDescription = "Expand/Collapse",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Spacer(modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (children.isNotEmpty()) Icons.Default.Folder else Icons.Default.Build,
                contentDescription = "Folder",
                modifier = Modifier.size(18.dp),
                tint = if (children.isNotEmpty()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${node.name} (Path: ${node.fullPath})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (children.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (children.isNotEmpty() && isExpanded) {
            children.forEach { child ->
                InteractiveTreeNodeItem(
                    node = child,
                    allNodes = allNodes,
                    level = level + 1
                )
            }
        }
    }
}

