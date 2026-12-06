package com.example.toiduskanner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Tooteleht (Daniil). Küsib Open Food Factsist toote ribakoodi järgi,
// näitab toote andmeid ning annab leitud toote ajaloole.
@Composable
fun ProductScreen(
    barcode: String,
    onProductLoaded: (Product) -> Unit
) {
    // Päringu vastus. Null, kuni päring käib.
    var result by remember { mutableStateOf<ProductResult?>(null) }
    // Suureneb "Proovi uuesti" vajutamisel, see käivitab päringu uuesti
    var attempt by remember { mutableStateOf(0) }

    // Käivitub, kui ekraan avaneb või kui barcode või attempt muutub
    LaunchedEffect(barcode, attempt) {
        // Tühi vastus tähendab, et näidatakse laadimisringi
        result = null
        // Võrgupäring käib taustalõimes, et ekraan ei hanguks
        val loadedResult = withContext(Dispatchers.IO) {
            fetchProduct(barcode)
        }
        result = loadedResult

        val loadedProduct = loadedResult.product
        if (loadedProduct != null) {
            // Anname toote ajaloole teada, ajalugu salvestab selle telefoni
            onProductLoaded(loadedProduct)
        }
    }

    // Kotlin ei usalda "by" muutujat pärast null-kontrolli,
    // seega teeme tavalise koopia ja kontrollime seda
    val loadedResult = result

    if (loadedResult == null) {
        // Ootamise ajal keerlev ring keset ekraani
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text("Laadin toodet...", modifier = Modifier.padding(top = 16.dp))
            }
        }
        return
    }

    // verticalScroll laseb pikka lehte kerida
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ka toode kopeeritakse eraldi muutujasse, siis on null-kontroll selgelt näha
        val product = loadedResult.product
        if (loadedResult.status == LoadStatus.NETWORK_ERROR) {
            InfoCard("Ühendus ebaõnnestus") {
                Text("Toodet ei saanud laadida. Kontrolli internetiühendust ja proovi uuesti.")
                Button(onClick = { attempt = attempt + 1 }) {
                    Text("Proovi uuesti")
                }
            }
        } else if (product == null) {
            InfoCard("Toodet ei leitud") {
                Text("Open Food Factsis pole toodet ribakoodiga $barcode.")
            }
        } else {
            ProductDetails(product)
        }
    }
}

// Näitab leitud toote andmeid kaartidena.
@Composable
private fun ProductDetails(product: Product) {
    ProductHeader(product)

    InfoCard("Allergeenid") {
        if (product.allergens.isBlank()) {
            Text("Pole märgitud")
        } else {
            AllergenChips(product.allergens)
        }
    }

    InfoCard(ingredientsTitle(product.ingredientsLanguage)) {
        if (product.ingredients.isBlank()) {
            Text("Andmed puuduvad")
        } else {
            // Open Food Facts märgib allergeenid koostises alakriipsudega, näiteks _piim_
            Text(product.ingredients.replace("_", ""))
        }
    }

    InfoCard("Toiteväärtus 100 g kohta") {
        NutritionRow("Energia", product.kcal, "kcal")
        HorizontalDivider()
        NutritionRow("Rasvad", product.fat, "g")
        HorizontalDivider()
        NutritionRow("Süsivesikud", product.carbs, "g")
        HorizontalDivider()
        NutritionRow("sh suhkrud", product.sugars, "g")
        HorizontalDivider()
        NutritionRow("Valgud", product.protein, "g")
        HorizontalDivider()
        NutritionRow("Sool", product.salt, "g")
    }
}

// Ülemine osa: pilt, nimi, bränd ja ribakood.
@Composable
private fun ProductHeader(product: Product) {
    // Pildi taust on mõlemas teemas valge, sest tootepildid on enamasti valge taustaga
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(220.dp)
    ) {
        if (product.imageUrl.isBlank()) {
            Box(contentAlignment = Alignment.Center) {
                Text("Pilt puudub", color = Color.DarkGray)
            }
        } else {
            // Coil laadib pildi ise taustal ja jätab selle meelde, nii näeb pilti ka ilma internetita
            AsyncImage(
                model = product.imageUrl,
                contentDescription = "Tootepilt",
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    Column {
        if (product.name.isBlank()) {
            Text("Nimi puudub", style = MaterialTheme.typography.headlineSmall)
        } else {
            Text(product.name, style = MaterialTheme.typography.headlineSmall)
        }
        if (product.brand.isNotBlank()) {
            Text(
                product.brand,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            "Ribakood: " + product.barcode,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (product.nutriScore.isNotBlank()) {
        NutriScoreBadge(product.nutriScore)
    }
}

// Nutri-Score'i märk: värviline täht ja sõna kõrval, et tähendus oleks selge ka ilma värvita.
@Composable
private fun NutriScoreBadge(grade: String) {
    // Nutri-Score'i ametlikud värvid, need ei sõltu teemast
    val color = when (grade) {
        "a" -> Color(0xFF038141)
        "b" -> Color(0xFF85BB2F)
        "c" -> Color(0xFFFECB02)
        "d" -> Color(0xFFEE8100)
        else -> Color(0xFFE63E11)
    }
    // Valge tekst on loetav ainult tumerohelisel taustal, teistel taustadel on tekst must
    val textColor = if (grade == "a") Color.White else Color.Black
    val meaning = when (grade) {
        "a" -> "väga hea"
        "b" -> "hea"
        "c" -> "keskmine"
        "d" -> "kehv"
        else -> "väga kehv"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = color, shape = RoundedCornerShape(8.dp)) {
            Text(
                grade.uppercase(),
                color = textColor,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }
        Text(
            "Nutri-Score " + grade.uppercase() + ": " + meaning,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

// Kaart pealkirjaga. Sisu antakse lambdana, nii saab sama kaarti igal pool kasutada.
@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

// Iga allergeen eraldi "kiibina". FlowRow viib kiibid järgmisele reale, kui ruum saab otsa.
// FlowRow on veel katsejärgus, seepärast OptIn
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AllergenChips(allergens: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Allergeenid on salvestatud ühe tekstina, eraldajaks koma ja tühik
            for (allergen in allergens.split(", ")) {
                // Tühja nime ei näita, muidu substring jookseks kokku
                if (allergen.isNotBlank()) {
                    if (allergen.contains(":")) {
                        UntranslatedChip(allergen)
                    } else {
                        TranslatedChip(allergen)
                    }
                }
            }
        }
        // Tõlgitud nimedes koolonit pole, seega koolon tähendab tõlkimata märget
        if (allergens.contains(":")) {
            Text(
                "Ääristatud märge on Open Food Factsis tõlkimata.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Tõlgitud allergeen: täidetud kiip.
@Composable
private fun TranslatedChip(name: String) {
    // Surface annab kiibile tausta ja ümarad nurgad
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        // 50 tähendab 50%, see teeb otsad täiesti ümaraks
        shape = RoundedCornerShape(50)
    ) {
        // Esimene täht suureks, nagu mujal rakenduses
        val label = name.substring(0, 1).uppercase() + name.substring(1)
        Text(
            label,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// Tõlkimata märge (näiteks "fr:avoine"): ääristatud kiip, sõna ja keel sulgudes.
@Composable
private fun UntranslatedChip(tag: String) {
    val word = tag.substringAfter(":")
    val language = languageNames[tag.substringBefore(":")]
    var label = word
    if (language != null) {
        label = word + " (" + language + " k.)"
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// Koostise pealkiri. Kui tekst pole eesti keeles, ütleb pealkiri, mis keeles see on.
private fun ingredientsTitle(language: String): String {
    if (language == "et" || language.isBlank()) {
        return "Koostis"
    }
    val name = languageNames[language]
    if (name == null) {
        return "Koostis (muus keeles)"
    }
    return "Koostis ($name keeles)"
}

// Üks toiteväärtuse rida: nimi vasakul, väärtus paremal.
@Composable
private fun NutritionRow(name: String, value: Double?, unit: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(name)
        Text(nutritionValue(value, unit))
    }
}

// Teeb väärtuse teksti. Kui arvu pole, ütleb, et see puudub.
private fun nutritionValue(value: Double?, unit: String): String {
    if (value == null) {
        return "puudub"
    }
    // Täisarvu näitame ilma komakohata (539 kcal), muidu ühe komakohaga (6,3 g)
    if (value % 1.0 == 0.0) {
        return value.toInt().toString() + " " + unit
    }
    return String.format("%.1f", value) + " " + unit
}
