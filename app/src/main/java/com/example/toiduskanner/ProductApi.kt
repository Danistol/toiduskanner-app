package com.example.toiduskanner

import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

// Toote päring Open Food Factsist.
// Võrgupäring blokeerib, seega kutsu seda taustalõimes, mitte põhilõimes.

// Küsib toote ribakoodi järgi. Tagastab null, kui toodet ei leitud või päring ebaõnnestus.
fun fetchProduct(barcode: String): Product? {
    try {
        val url = URL("https://world.openfoodfacts.org/api/v2/product/$barcode.json")
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        // Open Food Facts palub äppidel end tutvustada
        connection.setRequestProperty("User-Agent", "Toiduskanner/1.0 (Android koolitöö)")

        // Tundmatu ribakood annab vastuse 404, siis toodet pole
        if (connection.responseCode != 200) {
            connection.disconnect()
            return null
        }

        val responseText = connection.inputStream.bufferedReader().readText()
        connection.disconnect()
        return parseProduct(responseText, barcode)
    } catch (exception: Exception) {
        // Näiteks internet puudub. Rakendus ei jookse kokku, toode jääb lihtsalt leidmata.
        Log.e("ProductApi", "Toote laadimine ebaõnnestus", exception)
        return null
    }
}

// Teeb serveri vastusest (JSON) toote.
fun parseProduct(responseText: String, barcode: String): Product? {
    val root = JSONObject(responseText)

    // status 1 tähendab, et toode leiti
    if (root.optInt("status") != 1) {
        return null
    }

    val product = root.getJSONObject("product")
    // Kui toitumisandmeid pole, kasutame tühja objekti, siis kõik arvud jäävad null
    val nutriments = product.optJSONObject("nutriments") ?: JSONObject()

    return Product(
        barcode = barcode,
        name = readText(product, "product_name"),
        brand = readText(product, "brands"),
        imageUrl = readText(product, "image_front_url"),
        ingredients = readText(product, "ingredients_text"),
        allergens = readAllergens(product),
        kcal = readNumber(nutriments, "energy-kcal_100g"),
        fat = readNumber(nutriments, "fat_100g"),
        carbs = readNumber(nutriments, "carbohydrates_100g"),
        sugars = readNumber(nutriments, "sugars_100g"),
        protein = readNumber(nutriments, "proteins_100g"),
        salt = readNumber(nutriments, "salt_100g")
    )
}

// Loeb teksti. Tagastab tühja teksti, kui välja pole.
private fun readText(json: JSONObject, key: String): String {
    if (json.isNull(key)) {
        return ""
    }
    return json.getString(key)
}

// Loeb arvu. Tagastab null, kui välja pole või see pole arv.
private fun readNumber(json: JSONObject, key: String): Double? {
    if (json.isNull(key)) {
        return null
    }
    val value = json.optDouble(key)
    if (value.isNaN()) {
        return null
    }
    return value
}

// Allergeenid tulevad siltidena kujul "en:milk". Võtame osa pärast koolonit.
private fun readAllergens(json: JSONObject): String {
    val tags = json.optJSONArray("allergens_tags")
    if (tags == null) {
        return ""
    }

    val names = mutableListOf<String>()
    for (index in 0 until tags.length()) {
        names.add(tags.getString(index).substringAfter(":"))
    }
    return names.joinToString(", ")
}