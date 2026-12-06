package com.example.toiduskanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode


// Skanner (Vaiko). Kaamera (CameraX) näitab pilti ja ML Kit otsib sealt ribakoodi
// Kui kood leitakse, telefon väriseb ja avatakse tooteleht.
// Käsitsi sisestamine jääb alles, sest emulaatoris on kaameraga raske testida.
@Composable
fun ScannerScreen(onBarcodeFound: (String) -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // KAAMERA LUBA

    // Kas kaamera luba on juba olemas?
    var hasCameraPermission by remember { mutableStateOf(context.hasCameraPermission()) }
    // Kas kasutaja on vähemalt korra "Keela" vajutanud?
    var permissionDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDenied = true
    }

    // Kui kasutaja on loa kaks korda keelanud, ei näita Android dialoogi enam.
    // Siis saab luba anda ainult telefoni seadetes.
    val activity = context.findActivity()
    val permanentlyDenied = permissionDenied && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)

    // Küsime luba üks kord, kui ekraan avaneb
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    // Kui rakendus tuleb esiplaanile (näiteks seadetest tagasi), kontrollime luba uuesti
    LifecycleResumeEffect(Unit) {
        hasCameraPermission = context.hasCameraPermission()
        onPauseOrDispose { }
    }

    // TOOTELEHE AVAMINE

    // ML Kit leiab sama koodi mitu korda sekundis. See flag tagab, et tooteleht avatakse ainult üks kord.
    var handled by remember { mutableStateOf(false) }
    // viimati avatud kood jääb meelde ka tootelehel käies
    var lastOpenedCode by rememberSaveable { mutableStateOf<String?>(null) }
    // millal ekraan viimati avanes
    val shownAt = remember { SystemClock.elapsedRealtime() }

    fun openProduct(code: String) {
        if (handled) return
        handled = true
        lastOpenedCode = code
        onBarcodeFound(code)
    }
    fun onBarcodeScanned(code: String) {
        // Tootelehelt tagasi tulles on kaamera veel sama paki peal.
        // Ilma selle kontrollita avaneks sama tooteleht kohe uuesti.
        val justReturned = SystemClock.elapsedRealtime() - shownAt < 3000
        if (code == lastOpenedCode && justReturned) return
        if (!handled) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        openProduct(code)
    }

    // TASKULAMP
    val hasFlash = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
    }
    var torchOn by remember { mutableStateOf(false) }

    // KÄSITSI SISESTAMINE
    var code by remember { mutableStateOf("") }
    var manualError by remember { mutableStateOf(false) }

    fun submitManualCode() {
        if (BarcodeValidator.isValid(code)) openProduct(code) else manualError = true
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kaamera ala võtab kogu vaba ruumi
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                BarcodeCamera(
                    torchOn = torchOn,
                    onBarcode = ::onBarcodeScanned,
                    modifier = Modifier.fillMaxSize(),
                )
                if (hasFlash) {
                    // Ümmargune lülitinupp: sisse lülitatult täidetud värviga, välja lülitatult hall
                    FilledIconToggleButton(
                        checked = torchOn,
                        onCheckedChange = { torchOn = it },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (torchOn) R.drawable.ic_flashlight_on else R.drawable.ic_flashlight_off
                            ),
                            contentDescription = if (torchOn) "Lülita taskulamp välja" else "Lülita taskulamp sisse"
                        )
                    }
                }
                Text(
                    text = "Suuna kaamera ribakoodile",
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (permanentlyDenied) {
                            "Kaamera luba on keelatud. Selle saab anda telefoni seadetes. " +
                                    "Ribakoodi saab ka allpool käsitsi sisestada."
                        } else {
                            "Skaneerimiseks on vaja kaamera luba. " +
                                    "Ribakoodi saab ka allpool käsitsi sisestada."
                        },
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = {
                        if (permanentlyDenied) context.openAppSettings()
                        else permissionLauncher.launch(Manifest.permission.CAMERA)
                    }) {
                        Text(if (permanentlyDenied) "Ava seaded" else "Luba kaamera")
                    }
                }
            }
        }

        // KÄSITSI SISESTAMINE
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = code,
                onValueChange = {
                    code = it.filter(Char::isDigit) // ainult numbrid
                    manualError = false             // viga kaob, kui kasutaja parandab
                    code = it.filter(Char::isDigit).take(13) // ainult numbrid, kuni 13
                },
                label = { Text("Ribakood") },
                isError = manualError,
                supportingText = {
                    if (manualError) Text("Vale ribakood. Kontrolli numbreid.")
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = { submitManualCode() }),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { submitManualCode() }, enabled = code.isNotBlank()) {
                Text("Ava")
            }
        }
    }
}
// Kaamerapilt koos ribakoodi tuvastusega.
// LifecycleCameraController seob kaamera ekraani elutsükliga: kaamera paneb end ise kinni,
// kui rakendus taustale läheb või ekraanilt lahkutakse.
@Composable
private fun BarcodeCamera(
    torchOn: Boolean,
    onBarcode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Analüsaator luuakse üks kord, aga onBarcode võib muutuda. rememberUpdatedState
    // hoiab alati uusimat versiooni, nii et analüsaator ei kutsu vana funktsiooni.
    val currentOnBarcode by rememberUpdatedState(onBarcode)
    val controller = remember { LifecycleCameraController(context) }

    DisposableEffect(lifecycleOwner) {
        // Toidupakenditel on EAN/UPC koodid, teisi formaate ei otsi (kiirem ja vähem valetuvastusi)
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E
                )
                .build()
        )
        val mainExecutor = ContextCompat.getMainExecutor(context)

        // MlKitAnalyzer võtab kaamerast kaadreid, annab need ML Kitile
        // ja kutsub lambda välja tulemusega
        controller.setImageAnalysisAnalyzer(
            mainExecutor,
            MlKitAnalyzer(
                listOf(scanner),
                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                mainExecutor
            ) { result ->
                val value = result.getValue(scanner)?.firstNotNullOfOrNull { it.rawValue }
                if (value != null) currentOnBarcode(value)
            }
        )
        controller.bindToLifecycle(lifecycleOwner)

        onDispose {
            controller.unbind()
            controller.clearImageAnalysisAnalyzer()
            scanner.close()
        }
    }

    // Lülitab taskulambi sisse või välja iga kord, kui torchOn muutub
    LaunchedEffect(torchOn) {
        controller.enableTorch(torchOn)
    }

    // PreviewView on tavaline Androidi View, AndroidView paneb selle Compose'i sisse
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                this.controller = controller
            }
        }
    )
}

private fun Context.hasCameraPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

// Avab selle rakenduse lehe telefoni seadetes, kus saab kaamera loa anda
private fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null)
    )
    startActivity(intent)
}

// Compose'i context on tavaliselt Activity, aga võib olla ka selle ümber "mähitud".
// Kerime mähised lahti, kuni jõuame Activity'ni.
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
