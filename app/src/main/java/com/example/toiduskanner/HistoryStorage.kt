package com.example.toiduskanner

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

// Ajaloo salvestamine telefoni
// SharedPreferences hoiab andmeid võtme ja väärtuse paaridena. Kogu ajalugu
// salvestatakse ühe tekstina JSON-kujul, nii jääb see alles ka pärast rakenduse sulgemist.
class HistoryStorage(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences("history", Context.MODE_PRIVATE)

    // Salvestab kogu nimekirja. Eelmine salvestus kirjutatakse üle.
    fun save(history: List<Product>) {
        val jsonArray = JSONArray()
        for (product in history) {
            jsonArray.put(productToJson(product))
        }

        val editor = preferences.edit()
        editor.putString("products", jsonArray.toString())
        // apply() kirjutab faili taustal, nii et ekraan ei hangu
        editor.apply()
    }

    // Loeb salvestatud nimekirja samas järjekorras, nagu see salvestati.
    fun load(): List<Product> {
        val savedText = preferences.getString("products", null)
        if (savedText == null) {
            // Midagi pole veel salvestatud
            return emptyList()
        }

        try {
            val jsonArray = JSONArray(savedText)
            val history = mutableListOf<Product>()
            for (index in 0 until jsonArray.length()) {
                val json = jsonArray.getJSONObject(index)
                history.add(productFromJson(json))
            }
            return history
        } catch (exception: JSONException) {
            // Kui salvestatud andmeid ei saa lugeda, alustame tühja ajalooga,
            // et rakendus ei jookseks iga käivitamise ajal kokku
            Log.e("HistoryStorage", "Ajaloo lugemine ebaõnnestus", exception)
            return emptyList()
        }
    }

    // Teeb ühest tootest JSON-objekti.
    private fun productToJson(product: Product): JSONObject {
        val json = JSONObject()
        json.put("barcode", product.barcode)
        json.put("name", product.name)
        json.put("brand", product.brand)
        json.put("imageUrl", product.imageUrl)
        json.put("ingredients", product.ingredients)
        json.put("allergens", product.allergens)
        // Kui väärtus on null, siis JSONObject seda välja ei salvesta
        json.put("kcal", product.kcal)
        json.put("fat", product.fat)
        json.put("carbs", product.carbs)
        json.put("sugars", product.sugars)
        json.put("protein", product.protein)
        json.put("salt", product.salt)
        return json
    }

    // Teeb JSON-objektist uuesti toote.
    private fun productFromJson(json: JSONObject): Product {
        return Product(
            barcode = json.getString("barcode"),
            name = json.getString("name"),
            brand = json.getString("brand"),
            imageUrl = json.getString("imageUrl"),
            ingredients = json.getString("ingredients"),
            allergens = json.getString("allergens"),
            kcal = readNumber(json, "kcal"),
            fat = readNumber(json, "fat"),
            carbs = readNumber(json, "carbs"),
            sugars = readNumber(json, "sugars"),
            protein = readNumber(json, "protein"),
            salt = readNumber(json, "salt")
        )
    }

    // Loeb arvu. Tagastab null, kui seda välja ei salvestatud.
    private fun readNumber(json: JSONObject, key: String): Double? {
        if (json.has(key)) {
            return json.getDouble(key)
        } else {
            return null
        }
    }
}
