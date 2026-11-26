package com.example.toiduskanner

// Ühe toote andmed. Tooteleht täidab selle Open Food Factsi vastusest,
// ajalugu salvestab sama klassi telefoni. Kui väli puudub, jääb see tühjaks.
data class Product(
    val barcode: String,
    val name: String = "",
    val brand: String = "",
    val imageUrl: String = "",
    val ingredients: String = "",
    val allergens: String = "",
    // Toitumisinfo 100 g kohta, null kui andmeid pole
    val kcal: Double? = null,
    val fat: Double? = null,
    val carbs: Double? = null,
    val sugars: Double? = null,
    val protein: Double? = null,
    val salt: Double? = null
)
