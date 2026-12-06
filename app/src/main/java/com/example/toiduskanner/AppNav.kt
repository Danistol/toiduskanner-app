package com.example.toiduskanner

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNav(appViewModel: AppViewModel = viewModel()) {
    // Üks ViewModel kogu rakenduse jaoks, kõik ekraanid näevad sama olekut.
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute != "history",
                    onClick = { navController.goTab("scanner") },
                    icon = {},
                    label = { Text("Skanner") }
                )
                NavigationBarItem(
                    selected = currentRoute == "history",
                    onClick = { navController.goTab("history") },
                    icon = {},
                    label = { Text("Ajalugu") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "scanner",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("scanner") {
                ScannerScreen(
                    onBarcodeFound = { barcode -> navController.navigate("product/$barcode") }
                )
            }
            // Tooteleht saab ribakoodi route'i kaudu, nii saab seda avada nii skannerist kui ajaloost
            composable(
                route = "product/{barcode}",
                arguments = listOf(navArgument("barcode") { type = NavType.StringType })
            ) { entry ->
                ProductScreen(
                    barcode = entry.arguments?.getString("barcode") ?: "",
                    onBack = { navController.popBackStack() },
                    onProductLoaded = { product -> appViewModel.onProductLoaded(product) }
                )
            }
            composable("history") {
                HistoryScreen(
                    history = uiState.history,
                    onOpenProduct = { barcode -> navController.navigate("product/$barcode") },
                    onDeleteProduct = { barcode -> appViewModel.onDeleteProduct(barcode) },
                    onRestoreProduct = { product, index -> appViewModel.onRestoreProduct(product, index) },
                    onClearHistory = { appViewModel.onClearHistory() }
                )
            }
        }
    }
}

// Avab alumise riba vahelehe. Vahelehe peal avatud tooteleht pannakse kinni.
// Olekut me ei salvesta ega taasta, muidu avaks "Ajalugu" vana tootelehe uuesti.
private fun NavController.goTab(r: String) {
    navigate(r) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}
