package com.testtotalinpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.testtotalinpro.app.data.NetworkClient
import com.testtotalinpro.app.ui.screens.SettingsScreen
import com.testtotalinpro.app.ui.screens.TransaksiScreen
import com.testtotalinpro.app.ui.screens.TreeScreen
import com.testtotalinpro.app.ui.screens.UserNamaScreen
import com.testtotalinpro.app.ui.theme.TestTotalinproTheme
import com.testtotalinpro.app.ui.viewmodel.TransaksiViewModel
import com.testtotalinpro.app.ui.viewmodel.TreeViewModel
import com.testtotalinpro.app.ui.viewmodel.UserNamaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize network client with dynamic base URL settings
        NetworkClient.initialize(applicationContext)
        
        enableEdgeToEdge()
        setContent {
            TestTotalinproTheme {
                TestTotalinproApp()
            }
        }
    }
}

@Composable
fun TestTotalinproApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.USER_NAMA) }

    // Instantiate ViewModels
    val userNamaViewModel: UserNamaViewModel = viewModel()
    val transaksiViewModel: TransaksiViewModel = viewModel()
    val treeViewModel: TreeViewModel = viewModel()

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            imageVector = it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { androidx.compose.material3.Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (currentDestination) {
                    AppDestinations.USER_NAMA -> UserNamaScreen(viewModel = userNamaViewModel)
                    AppDestinations.TRANSAKSI -> TransaksiScreen(viewModel = transaksiViewModel)
                    AppDestinations.TREE -> TreeScreen(viewModel = treeViewModel)
                    AppDestinations.SETTINGS -> SettingsScreen()
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    USER_NAMA("User Nama", Icons.Default.Person),
    TRANSAKSI("Transaksi", Icons.Default.Favorite),
    TREE("Tree Node", Icons.Default.Home),
    SETTINGS("Settings", Icons.Default.Settings),
}