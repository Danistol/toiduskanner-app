package com.example.toiduskanner

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppUiState(
    val history: List<Product> = emptyList(), // skaneeritud tooted, uusim eespool
    val darkTheme: Boolean = false // kas tume teema on sees
)

// Jagatud ViewModel. Olekut saab muuta ainult siin (MutableStateFlow on privaatne),
// ekraanid näevad seda ainult lugemiseks (StateFlow).

// AndroidViewModel annab meile Application objekti, mida on vaja telefoni salvestamiseks
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val historyStorage = HistoryStorage(application)

    // Rakenduse käivitamisel loeme salvestatud ajaloo sisse
    private val _uiState = MutableStateFlow(AppUiState(history = historyStorage.load()))
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    // Teema valik salvestatakse telefoni eraldi seadete faili
    private val settings = application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // init käivitub ViewModeli loomisel: loeme salvestatud teema, vaikimisi hele
    init {
        val savedDarkTheme = settings.getBoolean("darkTheme", false)
        _uiState.update { state ->
            state.copy(darkTheme = savedDarkTheme)
        }
    }

    //Syndmus: tooteleht laadis toote. Lisame selle ajaloo algusesse, et sama toode ei tule kaks korda.
    fun onProductLoaded(product: Product) {
        _uiState.update { state ->
            val otherProducts = state.history.filter { oldProduct ->
                oldProduct.barcode != product.barcode
            }
            state.copy(history = listOf(product) + otherProducts)
        }
        saveHistory()
    }

    // Syndmus: kasutaja kustutas ühe toote.
    fun onDeleteProduct(barcode: String) {
        _uiState.update { state ->
            val remainingProducts = state.history.filter { product ->
                product.barcode != barcode
            }
            state.copy(history = remainingProducts)
        }
        saveHistory()
    }

    // Syndmus: kasutaja vajutas "Võta tagasi". Toode läheb tagasi oma endisele kohale.
    fun onRestoreProduct(product: Product, index: Int) {
        _uiState.update { state ->
            if (state.history.any { it.barcode == product.barcode }) {
                state
            } else {
                val position = index.coerceIn(0, state.history.size)
                state.copy(history = state.history.toMutableList().apply { add(position, product) })
            }
        }
        saveHistory()
    }

    // Syndmus: kasutaja kustutas kogu ajaloo.
    fun onClearHistory() {
        _uiState.update { state ->
            state.copy(history = emptyList())
        }
        saveHistory()
    }

    // Sündmus: kasutaja vajutas teema vahetamise nuppu.
    fun onToggleTheme() {
        _uiState.update { state ->
            state.copy(darkTheme = !state.darkTheme)
        }
        // Jätame valiku meelde, et rakendus avaneks järgmine kord sama teemaga
        settings.edit().putBoolean("darkTheme", _uiState.value.darkTheme).apply()
    }

    // Salvestab praeguse ajaloo telefoni. Kutsutakse pärast iga muudatust.
    private fun saveHistory() {
        historyStorage.save(_uiState.value.history)
    }
}
