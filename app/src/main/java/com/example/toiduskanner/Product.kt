package com.example.toiduskanner

// Ühe toote andmed. Tooteleht täidab selle Open Food Factsi vastusest,
// ajalugu salvestab samad objektid telefoni. Kui tekstiväli puudub, jääb see tühjaks,
// arvuväljal on siis väärtus null (väärtust pole).
data class Product(
    val barcode: String,
    val name: String = "",
    val brand: String = "",
    val imageUrl: String = "",
    val ingredients: String = "",
    // Koostise keele kood, näiteks "et", "en" või "fr"
    val ingredientsLanguage: String = "",
    val allergens: String = "",
    // Nutri-Score'i täht "a" kuni "e", tühi, kui hinnet pole
    val nutriScore: String = "",
    // Toiteväärtus 100 g kohta, null, kui andmeid pole
    val kcal: Double? = null,
    val fat: Double? = null,
    val carbs: Double? = null,
    val sugars: Double? = null,
    val protein: Double? = null,
    val salt: Double? = null
)
