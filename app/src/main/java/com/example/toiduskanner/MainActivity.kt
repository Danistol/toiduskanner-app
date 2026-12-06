package com.example.toiduskanner

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toiduskanner.ui.theme.ToiduskannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // ViewModel luuakse siin, et teemavalik oleks teada juba enne ekraanide joonistamist
            val appViewModel: AppViewModel = viewModel()
            val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

            // Vanadel telefonidel (Android 7) ei saa alumise riba ikoone tumedaks teha,
            // seega pannakse nende alla poolläbipaistev tumehall taust (128 = 50% läbipaistvus)
            val oldPhoneNavBar = Color.argb(128, 27, 27, 27)

            // enableEdgeToEdge määrab, kas olekuriba ikoonid on heledad või tumedad.
            // Teema valitakse rakenduses, mitte telefoni seadetes, seega kutsume seda
            // uuesti iga kord, kui teema muutub.
            LaunchedEffect(uiState.darkTheme) {
                if (uiState.darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, oldPhoneNavBar)
                    )
                }
            }

            ToiduskannerTheme(darkTheme = uiState.darkTheme) {
                AppNav(appViewModel)
            }
        }
    }
}
