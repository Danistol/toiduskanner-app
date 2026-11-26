package com.example.toiduskanner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Ajalugu (Tanel). Siia tuleb ajaloo salvestamine telefoni ja nimekirja kujundus.
// Toote peale vajutades avaneb tooteleht uuesti.
@Composable
fun HistoryScreen(history: List<Product>, onOpenProduct: (String) -> Unit) {
    if (history.isEmpty()) {
        Text("Ajalugu on tühi", modifier = Modifier.padding(16.dp))
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(history) { product ->
            Text(
                text = product.name.ifBlank { product.barcode },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProduct(product.barcode) }
                    .padding(16.dp)
            )
        }
    }
}
