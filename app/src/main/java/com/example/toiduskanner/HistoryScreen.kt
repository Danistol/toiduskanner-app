package com.example.toiduskanner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Ajalugu (Tanel). Skaneeritud toodete nimekiri, uusim eespool.
// Toote peale vajutades avaneb tooteleht uuesti.
@Composable
fun HistoryScreen(
    history: List<Product>,
    onOpenProduct: (String) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    // Kas "Kustuta kõik" kinnitusaken on praegu nähtav?
    var showClearDialog by remember { mutableStateOf(false) }

    if (history.isEmpty()) {
        Text("Ajalugu on tühi", modifier = Modifier.padding(16.dp))
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { showClearDialog = true },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Kustuta kõik")
        }

        // LazyColumn joonistab ainult need read, mis mahuvad ekraanile
        LazyColumn(modifier = Modifier.weight(1f)) {
            // key aitab Compose'il pärast kustutamist read õigesti ära tunda
            items(history, key = { product -> product.barcode }) { product ->
                HistoryRow(
                    product = product,
                    onOpen = { onOpenProduct(product.barcode) },
                    onDelete = { onDeleteProduct(product.barcode) }
                )
                HorizontalDivider()
            }
        }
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
