package com.flivo.feature.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import com.flivo.core.designsystem.components.FiButton
import com.flivo.core.designsystem.components.FiButtonStyle
import com.flivo.core.designsystem.components.StatusBadge
import com.flivo.core.designsystem.theme.FiColors
import com.flivo.core.designsystem.theme.poppins
import com.flivo.core.network.StoreLinkService
import com.flivo.core.network.TiendaDetalleQr
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@Composable
fun LinkStoreScannerSheet(
    storeLinkService: StoreLinkService,
    onDismiss: () -> Unit,
    onStoreLinked: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var torchIsOn by remember { mutableStateOf(false) }
    var hasDetectedCode by remember { mutableStateOf(false) }
    var validToken by remember { mutableStateOf<String?>(null) }
    var storeInfo by remember { mutableStateOf<TiendaDetalleQr?>(null) }
    var isAlreadyLinked by remember { mutableStateOf(false) }
    var isLoadingInfo by remember { mutableStateOf(false) }
    var isLinking by remember { mutableStateOf(false) }
    var linkSuccessMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var resetTrigger by remember { mutableIntStateOf(0) }

    fun resetScanner() {
        hasDetectedCode = false
        validToken = null
        storeInfo = null
        isAlreadyLinked = false
        isLoadingInfo = false
        isLinking = false
        linkSuccessMessage = null
        errorMessage = null
        resetTrigger += 1
    }

    fun handleCode(rawCode: String) {
        if (hasDetectedCode) return
        val token = storeLinkService.extractToken(rawCode)
        if (token == null) {
            hasDetectedCode = true
            validToken = null
            storeInfo = null
            errorMessage = "El código escaneado no corresponde a un QR válido de tienda."
            return
        }

        hasDetectedCode = true
        validToken = token
        isLoadingInfo = true
        errorMessage = null

        scope.launch {
            try {
                val (tienda, already) = storeLinkService.fetchStoreInfo(token)
                storeInfo = tienda
                isAlreadyLinked = already
                isLoadingInfo = false
            } catch (e: Exception) {
                isLoadingInfo = false
                storeInfo = null
                errorMessage = e.message ?: "No se pudo verificar la tienda."
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (!hasPermission) {
                PermissionDeniedContent(
                    onOpenSettings = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }
                )
            } else {
                LinkCameraPreview(
                    torchIsOn = torchIsOn,
                    isPaused = hasDetectedCode,
                    resetTrigger = resetTrigger,
                    onCodeDetected = ::handleCode
                )
                LinkScannerOverlay(showLaser = !hasDetectedCode)
            }

            // Barra superior
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Vincular Tienda",
                    style = poppins(17.sp, FontWeight.SemiBold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable { torchIsOn = !torchIsOn }
                ) {
                    Icon(
                        imageVector = if (torchIsOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = "Linterna",
                        tint = if (torchIsOn) FiColors.FiGold else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Tarjeta de resultado
            AnimatedVisibility(
                visible = hasDetectedCode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .padding(20.dp)
                ) {
                    when {
                        linkSuccessMessage != null -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = FiColors.FiTeal,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = linkSuccessMessage.orEmpty(),
                                    style = poppins(17.sp, FontWeight.SemiBold),
                                    color = FiColors.FiTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        isLoadingInfo -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp)
                            ) {
                                CircularProgressIndicator(color = FiColors.FiTeal)
                                Text(
                                    text = "Verificando tienda...",
                                    style = poppins(14.sp, FontWeight.Medium),
                                    color = FiColors.FiTextSecondary
                                )
                            }
                        }

                        errorMessage != null && storeInfo == null -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = FiColors.FiDanger,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = poppins(14.sp, FontWeight.Medium),
                                    color = FiColors.FiTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = ::resetScanner,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = FiColors.FiTeal),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Escanear otro código",
                                        style = poppins(14.sp, FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        storeInfo != null && validToken != null -> {
                            val store = storeInfo!!
                            val token = validToken!!
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                StoreAvatar(url = store.imagenUrl)

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = store.nombre,
                                        style = poppins(17.sp, FontWeight.SemiBold),
                                        color = FiColors.FiTextPrimary
                                    )
                                    if (!store.direccion.isNullOrEmpty()) {
                                        Text(
                                            text = store.direccion.orEmpty(),
                                            style = poppins(12.sp),
                                            color = FiColors.FiTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isAlreadyLinked) {
                                        StatusBadge(
                                            text = "Ya vinculado",
                                            icon = Icons.Filled.CheckCircle,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }

                            when {
                                errorMessage != null -> {
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        style = poppins(13.sp),
                                        color = FiColors.FiDanger,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                isAlreadyLinked -> {
                                    Text(
                                        text = "Ya te encuentras vinculado a esta tienda. Puedes consultar tus fiados y registrar pagos.",
                                        style = poppins(13.sp),
                                        color = FiColors.FiTextSecondary
                                    )
                                }
                                else -> {
                                    Text(
                                        text = "¿Deseas vincular tu cuenta con esta tienda para solicitar fiados y realizar tus pagos?",
                                        style = poppins(13.sp),
                                        color = FiColors.FiTextSecondary
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (isAlreadyLinked) {
                                    FiButton(
                                        title = "Entendido",
                                        style = FiButtonStyle.ACCENT,
                                        onClick = onDismiss
                                    )
                                } else {
                                    FiButton(
                                        title = if (isLinking) "Vinculando..." else "Vincular con la tienda",
                                        style = FiButtonStyle.ACCENT,
                                        icon = Icons.Filled.AddLink,
                                        isEnabled = !isLinking,
                                        onClick = {
                                            scope.launch {
                                                isLinking = true
                                                errorMessage = null
                                                try {
                                                    val result = storeLinkService.linkStore(token)
                                                    isLinking = false
                                                    linkSuccessMessage = result.msg
                                                    val storeName = result.tienda?.nombre ?: store.nombre
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onStoreLinked(storeName)
                                                    delay(1400L)
                                                    onDismiss()
                                                } catch (e: Exception) {
                                                    isLinking = false
                                                    errorMessage = e.message ?: "No se pudo vincular con la tienda."
                                                }
                                            }
                                        }
                                    )
                                }

                                Text(
                                    text = "Escanear otro código",
                                    style = poppins(14.sp, FontWeight.SemiBold),
                                    color = FiColors.FiTeal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = ::resetScanner)
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreAvatar(url: String?) {
    if (!url.isNullOrEmpty()) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            loading = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(FiColors.FiTealSoft)
                ) {
                    CircularProgressIndicator(
                        color = FiColors.FiTeal,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            error = { DefaultStoreIcon() },
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
        )
    } else {
        DefaultStoreIcon()
    }
}

@Composable
private fun DefaultStoreIcon() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(FiColors.FiTealSoft)
    ) {
        Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = FiColors.FiTeal,
            modifier = Modifier.size(24.dp)
        )
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun LinkCameraPreview(
    torchIsOn: Boolean,
    isPaused: Boolean,
    resetTrigger: Int,
    onCodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var camera by remember { mutableStateOf<Camera?>(null) }
    var lastHandledCode by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resetTrigger) { lastHandledCode = null }
    LaunchedEffect(torchIsOn, camera) { camera?.cameraControl?.enableTorch(torchIsOn) }

    val previewView = remember { PreviewView(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) { onDispose { executor.shutdown() } }

    LaunchedEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val scanner = BarcodeScanning.getClient(
                BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                    .build()
            )
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(executor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null && !isPaused) {
                    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val value = barcodes.firstOrNull()?.rawValue
                            if (!value.isNullOrBlank() && value != lastHandledCode) {
                                lastHandledCode = value
                                onCodeDetected(value)
                            }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                } else {
                    imageProxy.close()
                }
            }

            runCatching {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

@Composable
private fun LinkScannerOverlay(showLaser: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "LinkLaserAnim")
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = -110f,
        targetValue = 110f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LinkLaserOffset"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(3.dp, FiColors.FiTeal, RoundedCornerShape(24.dp))
        ) {
            if (showLaser) {
                Box(
                    modifier = Modifier
                        .offset(y = laserOffset.dp)
                        .width(240.dp)
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, FiColors.FiTeal, FiColors.FiTealSoft, Color.Transparent)
                            )
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Apunta al código QR del tendero para vincularte",
            style = poppins(14.sp, FontWeight.Medium),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp)
        )
    }
}

@Composable
private fun PermissionDeniedContent(onOpenSettings: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Acceso a la cámara requerido",
            style = poppins(18.sp, FontWeight.SemiBold),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Para vincular una tienda, permite el acceso a la cámara en Ajustes.",
            style = poppins(14.sp),
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onOpenSettings,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text(
                text = "Abrir Ajustes",
                style = poppins(15.sp, FontWeight.SemiBold),
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
