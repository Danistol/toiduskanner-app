package com.example.toiduskanner

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// TopAppBar on Material 3 teegis veel katsejärgus, seepärast OptIn
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav(appViewModel: AppViewModel) {
    // Üks ViewModel kogu rakenduse jaoks, kõik ekraanid näevad sama olekut.
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // Ülemise riba pealkiri sõltub sellest, milline ekraan on avatud
    val title = when (currentRoute) {
        "history" -> "Ajalugu"
        "product/{barcode}" -> "Toode"
        else -> "Toiduskanner"
    }

    // Valitud vaheleht põhivärviga, et see paistaks mõlemas teemas silma
    val tabColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    // Tagasinool ainult tootelehel
                    if (currentRoute == "product/{barcode}") {
                        IconButton(onClick = { goBackFrom(navController, "product/{barcode}") }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = "Tagasi"
                            )
                        }
                    }
                },
                actions = {
                    // Vahetab heleda ja tumeda teema vahel
                    IconButton(onClick = { appViewModel.onToggleTheme() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_palette),
                            contentDescription = "Vaheta teemat"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute != "history",
                    onClick = { goTab(navController, "scanner") },
                    icon = { Icon(painterResource(R.drawable.ic_barcode), contentDescription = null) },
                    colors = tabColors,
                    label = { Text("Skanner") }
                )
                NavigationBarItem(
                    selected = currentRoute == "history",
                    onClick = { goTab(navController, "history") },
                    icon = { Icon(painterResource(R.drawable.ic_history), contentDescription = null) },
                    colors = tabColors,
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
                    onBarcodeFound = { barcode -> openProduct(navController, barcode, "scanner") }
                )
            }
            // Tooteleht saab ribakoodi marsruudi (route) kaudu, seega saab seda avada nii skannerist kui ka ajaloost
            composable(
                route = "product/{barcode}",
                arguments = listOf(navArgument("barcode") { type = NavType.StringType })
            ) { entry ->
                ProductScreen(
                    barcode = entry.arguments?.getString("barcode") ?: "",
                    onProductLoaded = { product -> appViewModel.onProductLoaded(product) }
                )
            }
            composable("history") {
                HistoryScreen(
                    history = uiState.history,
                    onOpenProduct = { barcode -> openProduct(navController, barcode, "history") },
                    onDeleteProduct = { barcode -> appViewModel.onDeleteProduct(barcode) },
                    onRestoreProduct = { product, index -> appViewModel.onRestoreProduct(product, index) },
                    onClearHistory = { appViewModel.onClearHistory() }
                )
            }
        }
    }
}

// Avab alumise riba vahelehe. Vahelehe peal avatud tooteleht suletakse.
// Olekut me ei salvesta ega taasta, muidu avaks "Ajalugu" vana tootelehe uuesti.
private fun goTab(navController: NavController, route: String) {
    navController.navigate(route) {
        // Eemaldab kõik ekraanid kuni skannerini, nii ei kogune vahelehti virna
        popUpTo("scanner")
        launchSingleTop = true
    }
}

// Avab tootelehe ainult siis, kui ollakse veel ekraanil "from".
// Nii ei ava kiire topeltpuudutus sama lehte kaks korda.
private fun openProduct(navController: NavController, barcode: String, from: String) {
    if (navController.currentBackStackEntry?.destination?.route == from) {
        navController.navigate("product/$barcode")
    }
}

// Läheb tagasi ainult siis, kui ollakse veel ekraanil "from".
// navigateUp ei eemalda kunagi esimest ekraani, seega tühja ekraani ei teki.
private fun goBackFrom(navController: NavController, from: String) {
    if (navController.currentBackStackEntry?.destination?.route == from) {
        navController.navigateUp()
    }
}
