package com.example.toiduskanner

import android.util.Log
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

// Toote päring Open Food Factsist.
// Võrgupäring blokeerib, seega kutsu seda taustalõimes, mitte põhilõimes.

// Päringu tulemus: toode leiti, toodet ei leitud või ühendus ebaõnnestus.
enum class LoadStatus { FOUND, NOT_FOUND, NETWORK_ERROR }

// Päringu vastus. Toode on olemas ainult siis, kui status on FOUND.
data class ProductResult(val status: LoadStatus, val product: Product?)

// Küsib toote ribakoodi järgi.
fun fetchProduct(barcode: String): ProductResult {
    var connection: HttpURLConnection? = null
    try {
        val url = URL("https://world.openfoodfacts.org/api/v2/product/$barcode.json")
        connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        // Open Food Facts palub rakendustel end tutvustada
        connection.setRequestProperty("User-Agent", "Toiduskanner/1.0 (Android koolitöö)")

        val code = connection.responseCode
        // Tundmatu ribakood annab vastuse 404, siis toodet pole
        if (code == 404) {
            return ProductResult(LoadStatus.NOT_FOUND, null)
        }
        // Muu viga (näiteks server ei tööta) on samuti ühenduse probleem
        if (code != 200) {
            return ProductResult(LoadStatus.NETWORK_ERROR, null)
        }

        val responseText = connection.inputStream.bufferedReader().readText()
        val product = parseProduct(responseText, barcode)
        if (product == null) {
            return ProductResult(LoadStatus.NOT_FOUND, null)
        }
        return ProductResult(LoadStatus.FOUND, product)
    } catch (exception: IOException) {
        // Näiteks internet puudub. Rakendus ei jookse kokku, näitame lihtsalt teadet.
        Log.e("ProductApi", "Toote laadimine ebaõnnestus", exception)
        return ProductResult(LoadStatus.NETWORK_ERROR, null)
    } catch (exception: JSONException) {
        // Vastus polnud JSON (näiteks wifi sisselogimisleht), seega ühendus ei toiminud
        Log.e("ProductApi", "Vigane vastus", exception)
        return ProductResult(LoadStatus.NETWORK_ERROR, null)
    } finally {
        // finally käivitub alati, nii läheb ühendus kinni ka vea korral
        connection?.disconnect()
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
    // Kui toiteväärtuse andmeid pole, kasutame tühja objekti, siis on kõik arvud null
    val nutriments = product.optJSONObject("nutriments") ?: JSONObject()

    return Product(
        barcode = barcode,
        name = readText(product, "product_name"),
        brand = readText(product, "brands"),
        imageUrl = readText(product, "image_front_url"),
        ingredients = readIngredients(product),
        ingredientsLanguage = readIngredientsLanguage(product),
        allergens = readAllergens(product),
        nutriScore = readNutriScore(product),
        kcal = readNumber(nutriments, "energy-kcal_100g"),
        fat = readNumber(nutriments, "fat_100g"),
        carbs = readNumber(nutriments, "carbohydrates_100g"),
        sugars = readNumber(nutriments, "sugars_100g"),
        protein = readNumber(nutriments, "proteins_100g"),
        salt = readNumber(nutriments, "salt_100g")
    )
}

// Koostis eesti keeles, kui seda pole, siis inglise keeles, muidu toote enda keeles.
private fun readIngredients(json: JSONObject): String {
    val estonian = readText(json, "ingredients_text_et")
    if (estonian.isNotBlank()) {
        return estonian
    }
    val english = readText(json, "ingredients_text_en")
    if (english.isNotBlank()) {
        return english
    }
    return readText(json, "ingredients_text")
}

// Ütleb, mis keeles readIngredients koostise leidis.
// Toote enda keel on väljal "lang", näiteks "fr".
private fun readIngredientsLanguage(json: JSONObject): String {
    if (readText(json, "ingredients_text_et").isNotBlank()) {
        return "et"
    }
    if (readText(json, "ingredients_text_en").isNotBlank()) {
        return "en"
    }
    return readText(json, "lang")
}

// Keelte nimed, et näidata, mis keeles tekst on, kui see pole eesti keeles.
val languageNames = mapOf(
    "en" to "inglise",
    "fr" to "prantsuse",
    "de" to "saksa",
    "it" to "itaalia",
    "es" to "hispaania",
    "nl" to "hollandi",
    "pl" to "poola",
    "fi" to "soome",
    "sv" to "rootsi",
    "ru" to "vene",
    "lv" to "läti",
    "lt" to "leedu"
)

// Nutri-Score'i hinne tuleb väiketähena. Muud väärtused (näiteks "unknown") jätame tühjaks.
private fun readNutriScore(json: JSONObject): String {
    val grade = readText(json, "nutriscore_grade").lowercase()
    if (grade in listOf("a", "b", "c", "d", "e")) {
        return grade
    }
    return ""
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
    // optDouble annab NaN (not a number), kui väärtus pole arv
    val value = json.optDouble(key)
    if (value.isNaN()) {
        return null
    }
    return value
}

// EL 14 peamise allergeeni eestikeelsed nimed. Võti on Open Food Factsi silt ilma "en:" osata.
private val estonianAllergens = mapOf(
    "gluten" to "gluteen",
    "crustaceans" to "koorikloomad",
    "eggs" to "munad",
    "fish" to "kala",
    "peanuts" to "maapähklid",
    "soybeans" to "soja",
    "milk" to "piim",
    "nuts" to "pähklid",
    "celery" to "seller",
    "mustard" to "sinep",
    "sesame-seeds" to "seesamiseemned",
    "sulphur-dioxide-and-sulphites" to "sulfitid",
    "lupin" to "lupiin",
    "molluscs" to "limused"
)

// Allergeenid tulevad siltidena kujul "en:milk". Tunnustatud sildid algavad "en:",
// need tõlgime eesti keelde (kui tõlget pole, jääb ingliskeelne nimi).
// Muud sildid (näiteks "fr:avoine") on kellegi käsitsi lisatud sõnad,
// need jätame keele koodiga alles, et ekraan saaks neid eristada.
private fun readAllergens(json: JSONObject): String {
    val tags = json.optJSONArray("allergens_tags")
    if (tags == null) {
        return ""
    }

    val names = mutableListOf<String>()
    for (index in 0 until tags.length()) {
        val tag = tags.getString(index)
        if (tag.startsWith("en:")) {
            val englishName = tag.substringAfter(":")
            val estonianName = estonianAllergens[englishName]
            if (estonianName != null) {
                names.add(estonianName)
            } else {
                names.add(englishName)
            }
        } else {
            names.add(tag)
        }
    }
    return names.joinToString(", ")
}