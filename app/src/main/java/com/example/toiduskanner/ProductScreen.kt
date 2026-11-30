package com.example.toiduskanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Tooteleht (Daniil). Küsib Open Food Factsist toote ribakoodi järgi
// ning näitab toote nime ja brändi. Ülejäänud andmed tulevad järgmistes etappides.
@Composable
fun ProductScreen(barcode: String, onBack: () -> Unit) {
    // Kas päring käib veel?
    var isLoading by remember { mutableStateOf(true) }
    // Leitud toode. Null, kui toodet ei leitud või päring ebaõnnestus.
    var product by remember { mutableStateOf<Product?>(null) }

    // Käivitub, kui ekraan avaneb
    LaunchedEffect(barcode) {
        // Võrgupäring käib taustalõimes, et ekraan ei hangu
        product = withContext(Dispatchers.IO) {
            fetchProduct(barcode)
        }
        isLoading = false
    }

    // Olekumuutujast ei saa otse kontrollida, kas see on null, seega kopeerime selle
    val loadedProduct = product

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isLoading) {
            Text("Laadin...")
        } else if (loadedProduct == null) {
            Text("Toodet ei leitud")
            Text("Ribakood: $barcode")
        } else {
            if (loadedProduct.name.isBlank()) {
                Text("Nimi puudub")
            } else {
                Text(loadedProduct.name)
            }
            Text("Bränd: " + loadedProduct.brand)
            Text("Ribakood: $barcode")
        }

        Button(onClick = onBack) {
            Text("Tagasi")
        }
    }
}