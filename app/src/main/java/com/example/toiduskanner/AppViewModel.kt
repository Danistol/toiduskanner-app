package com.example.toiduskanner

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val history: List<Product> = emptyList() // skaneeritud tooted, uusim eespool
)

//Jagatud ViewModel. Olekut saab muuta ainult siin (MutableStateFlow on privaatne),
// ekraanid näevad seda ainult lugemiseks (StateFlow).

class AppViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    //Syndmus: tooteleht laadis toote. Lisame selle ajaloo algusesse, sama toode ei tule kaks korda.
    fun onProductLoaded(product: Product) {
        _uiState.update { state ->
            state.copy(history = listOf(product) + state.history.filter { it.barcode != product.barcode })
        }
    }
}
