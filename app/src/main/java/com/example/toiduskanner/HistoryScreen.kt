package com.example.toiduskanner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Ajalugu (Tanel). Skaneeritud toodete nimekiri, uusim eespool.
// Toote peale vajutades avaneb tooteleht uuesti.
@Composable
fun HistoryScreen(
    history: List<Product>,
    onOpenProduct: (String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onRestoreProduct: (Product, Int) -> Unit,
    onClearHistory: () -> Unit
) {
    // Kas "Kustuta kõik" kinnitusaken on praegu nähtav?
    var showClearDialog by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    // false = uusim eespool, true = nime järgi A-Z
    var sortByName by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Otsing nime, brändi ja ribakoodi järgi
    val filtered = history.filter { product ->
        product.name.contains(query, ignoreCase = true) ||
            product.brand.contains(query, ignoreCase = true) ||
            product.barcode.contains(query)
    }

    val shown = if (sortByName) filtered.sortedBy { it.name.lowercase() } else filtered

    // Kustutab toote ja pakub 5 sekundit "Võta tagasi" nuppu
    fun deleteWithUndo(product: Product) {
        val index = history.indexOf(product)
        onDeleteProduct(product.barcode)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Toode kustutatud",
                actionLabel = "Võta tagasi",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreProduct(product, index)
            }
        }
    }

    // Box hoiab teadet all ka siis, kui viimane toode kustutati ja nimekiri on tühi
    Box(modifier = Modifier.fillMaxSize()) {
        if (history.isEmpty()) {
            Text("Ajalugu on tühi", modifier = Modifier.padding(16.dp))
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Otsi") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { sortByName = !sortByName }) {
                        Text(if (sortByName) "A-Z" else "Uuemad enne")
                    }
                }

                if (shown.isEmpty()) {
                    Text("Midagi ei leitud", modifier = Modifier.padding(16.dp))
                }

                // LazyColumn joonistab ainult need read, mis mahuvad ekraanile
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // key aitab Compose'il pärast kustutamist read õigesti ära tunda
                    items(shown, key = { product -> product.barcode }) { product ->
                        HistoryRow(
                            product = product,
                            onOpen = { onOpenProduct(product.barcode) },
                            onDelete = { deleteWithUndo(product) }
                        )
                    }
                    // "Kustuta kõik" on nimekirja lõpus ja hall, et seda kogemata ei vajutaks
                    item {
                        TextButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Kustuta kõik",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showClearDialog) {
        ClearHistoryDialog(
            onConfirm = {
                onClearHistory()
                showClearDialog = false
            },
            onCancel = { showClearDialog = false }
        )
    }
}

// Üks rida nimekirjas: vasakul toote nimi ja bränd, paremal kustutamise nupp.
@Composable
private fun HistoryRow(product: Product, onOpen: () -> Unit, onDelete: () -> Unit) {
    // Kui nime pole, näitame ribakoodi
    var title = product.name
    if (title.isBlank()) {
        title = product.barcode
    }

    // Iga toode on eraldi kaart
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpen() }) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pisipilt; tühja URL-i või vea korral hall kast, et read jääksid joondatuks
        SubcomposeAsyncImage(
            model = product.imageUrl.ifBlank { null },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(56.dp),
            loading = { ThumbnailPlaceholder() },
            error = { ThumbnailPlaceholder() }
        )
        Spacer(modifier = Modifier.width(12.dp))
        // weight(1f) annab tekstile kogu ruumi, mis nupust üle jääb
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (product.brand.isNotBlank()) {
                Text(text = product.brand, style = MaterialTheme.typography.bodyMedium)
            }
        }
        TextButton(onClick = onDelete) {
            Text("Kustuta")
        }
    }
    }
}

@Composable
private fun ThumbnailPlaceholder() {
    Box(modifier = Modifier.size(56.dp).background(MaterialTheme.colorScheme.surfaceVariant))
}

// Küsib kinnitust enne kogu ajaloo kustutamist.
@Composable
private fun ClearHistoryDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        // Käivitub, kui kasutaja vajutab aknast väljapoole või tagasi nuppu
        onDismissRequest = onCancel,
        title = { Text("Kustuta kogu ajalugu?") },
        text = { Text("Seda ei saa tagasi võtta.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Kustuta")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Loobu")
            }
        }
    )
}
