package com.example.toiduskanner

// Kontrollib käsitsi sisestatud ribakoodi. Kaamerast tulevaid koode kontrollib ML Kit ise.
// EAN-13 (13 numbrit), EAN-8 (8) ja UPC-A (12): viimane number on kontrollnumber,
// mis arvutatakse teistest. Nii leiab kirjavea.
object BarcodeValidator {

    private val allowedLengths = setOf(8, 12, 13)

    fun isValid(code: String): Boolean {
        if (code.length !in allowedLengths || !code.all { it.isDigit() }) return false
        return checkDigit(code.dropLast(1)) == code.last().digitToInt()
    }

    // Paremalt alustades korrutatakse numbreid kordamööda 3 ja 1-ga ja liidetakse kokku.
    // Kontrollnumber on see, mis viib summa järgmise kümneni.
    // Näide 400638133393(1): summa on 89, järgmine kümme on 90, kontrollnumber 1.
    private fun checkDigit(digits: String): Int {
        val sum = digits.reversed().mapIndexed { index, ch ->
            val weight = if (index % 2 == 0) 3 else 1
            ch.digitToInt() * weight
        }.sum()
        return (10 - sum % 10) % 10
    }
}