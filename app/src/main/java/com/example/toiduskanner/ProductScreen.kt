package com.example.toiduskanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Tooteleht (Daniil). Siia tuleb Open Food Factsi päring ribakoodi järgi
// ning toote nimi, pilt, koostis, allergeenid ja toitumisinfo.
@Composable
fun ProductScreen(barcode: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ribakood: $barcode")
        Text("Toote info tuleb siia")
        Button(onClick = onBack) {
            Text("Tagasi")
        }
    }
}
