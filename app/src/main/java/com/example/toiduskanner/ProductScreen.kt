package com.example.toiduskanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

// Tooteleht (Daniil). Küsib Open Food Factsist toote ribakoodi järgi,
// näitab toote andmeid ning annab leitud toote ajaloole.
@Composable
fun ProductScreen(
    barcode: String,
    onBack: () -> Unit,
    onProductLoaded: (Product) -> Unit
) {
    // Kas päring käib veel?
    var isLoading by remember { mutableStateOf(true) }
    // Leitud toode. Null, kui toodet ei leitud või päring ebaõnnestus.
    var product by remember { mutableStateOf<Product?>(null) }

    // Käivitub, kui ekraan avaneb
    LaunchedEffect(barcode) {
        // Võrgupäring käib taustalõimes, et ekraan ei hangu
        val loadedFromServer = withContext(Dispatchers.IO) {
            fetchProduct(barcode)
        }
        product = loadedFromServer
        isLoading = false

        if (loadedFromServer != null) {
            // Anname toote ajaloole teada, ajalugu salvestab selle telefoni
            onProductLoaded(loadedFromServer)
        }
    }

    // Olekumuutujast ei saa otse kontrollida, kas see on null, seega kopeerime selle
    val loadedProduct = product

    // verticalScroll laseb pikka lehte kerida
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onBack) {
            Text("Tagasi")
        }

        if (isLoading) {
            Text("Laadin...")
        } else if (loadedProduct == null) {
            Text("Toodet ei leitud")
            Text("Ribakood: $barcode")
        } else {
            ProductDetails(loadedProduct)
        }
    }
}

// Näitab leitud toote andmeid.
@Composable
private fun ProductDetails(product: Product) {
    if (product.name.isBlank()) {
        Text("Nimi puudub", style = MaterialTheme.typography.titleLarge)
    } else {
        Text(product.name, style = MaterialTheme.typography.titleLarge)
    }
    Text("Bränd: " + product.brand)
    Text("Ribakood: " + product.barcode)

    Text("Koostis", style = MaterialTheme.typography.titleMedium)
    if (product.ingredients.isBlank()) {
        Text("Andmed puuduvad")
    } else {
        Text(product.ingredients)
    }

    Text("Allergeenid", style = MaterialTheme.typography.titleMedium)
    if (product.allergens.isBlank()) {
        Text("Pole märgitud")
    } else {
        Text(product.allergens)
    }

    Text("Toitumisinfo 100 g kohta", style = MaterialTheme.typography.titleMedium)
    Text(nutritionLine("Energia", product.kcal, "kcal"))
    Text(nutritionLine("Rasv", product.fat, "g"))
    Text(nutritionLine("Süsivesikud", product.carbs, "g"))
    Text(nutritionLine("Suhkrud", product.sugars, "g"))
    Text(nutritionLine("Valk", product.protein, "g"))
    Text(nutritionLine("Sool", product.salt, "g"))
}

// Teeb ühe toitumisinfo rea. Kui arvu pole, ütleb, et andmed puuduvad.
private fun nutritionLine(name: String, value: Double?, unit: String): String {
    if (value == null) {
        return name + ": andmed puuduvad"
    }
    return name + ": " + String.format("%.1f", value) + " " + unit
}