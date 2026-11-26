package com.example.toiduskanner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Skanner (Vaiko). Siia tuleb ribakoodi lugemine kaameraga.
// Käsitsi sisestamine jääb alles, sest emulaatoris on kaameraga raske testida.
@Composable
fun ScannerScreen(onBarcodeFound: (String) -> Unit) {
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Skanner tuleb siia")
        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("Ribakood") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Button(onClick = { onBarcodeFound(code.trim()) }, enabled = code.isNotBlank()) {
            Text("Ava toode")
        }
    }
}
