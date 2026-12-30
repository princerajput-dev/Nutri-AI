package com.example.nutri.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.nutri.data.ai.CookingStyle
import com.example.nutri.data.ai.FoodScanResult
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriRose
import com.example.nutri.ui.theme.NutriRoseSoft
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.viewmodel.AiUiState

/**
 * Full-screen Cal AI-style live CameraX food scanner built with `CameraXViewfinder`.
 *
 * Flow:
 * 1. Live plate-framing viewfinder with flash toggle, cooking style pills, and optional note.
 * 2. Tap shutter -> freeze-frame photo + animated orange scan beam while Gemini analyzes.
 * 3. Slide-up result sheet right over the photo with itemized breakdown, quick-fix chips,
 *    `Fix result` input, Retake, and `Review & Save to Meal Log` into Room.
 */
@Composable
fun FoodScannerCameraScreen(
    uiState: AiUiState,
    onClose: () -> Unit,
    onSwitchToAskAi: () -> Unit,
    onSelectCookingStyle: (CookingStyle) -> Unit,
    onUserNoteChange: (String) -> Unit,
    onPhotoCaptured: (Bitmap) -> Unit,
    onGalleryPicked: (Uri) -> Unit,
    onRetryScan: () -> Unit,
    onApplyFollowUpChip: (String) -> Unit,
    onFixInputChange: (String) -> Unit,
    onSubmitFix: () -> Unit,
    onRetake: () -> Unit,
    onSaveToMealLog: (FoodScanResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var flashEnabled by remember { mutableStateOf(false) }
    var showHintField by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onGalleryPicked(uri)
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Bind CameraX Preview + ImageCapture to lifecycle when permission is granted and camera is live.
    val showingCapturedState = uiState.selectedPreviewBitmap != null ||
        uiState.isScanning ||
        uiState.scanResult != null ||
        uiState.scanError != null

    DisposableEffect(hasCameraPermission, lifecycleOwner, showingCapturedState) {
        if (!hasCameraPermission || showingCapturedState) {
            return@DisposableEffect onDispose { }
        }

        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null

        providerFuture.addListener(
            {
                runCatching {
                    val provider = providerFuture.get()
                    boundProvider = provider
                    val preview = Preview.Builder().build().apply {
                        setSurfaceProvider { request ->
                            surfaceRequest = request
                        }
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .setFlashMode(
                            if (flashEnabled) ImageCapture.FLASH_MODE_ON
                            else ImageCapture.FLASH_MODE_OFF
                        )
                        .build()

                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capture
                    )
                    imageCapture = capture
                    cameraError = null
                }.onFailure { error ->
                    cameraError = error.message ?: "Unable to start camera preview."
                }
            },
            mainExecutor
        )

        onDispose {
            runCatching { boundProvider?.unbindAll() }
            surfaceRequest = null
            imageCapture = null
        }
    }

    LaunchedEffect(flashEnabled, imageCapture) {
        imageCapture?.flashMode = if (flashEnabled) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }

    fun triggerShutter() {
        val capture = imageCapture ?: return
        val executor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val upright = runCatching {
                        val raw = image.toBitmap()
                        val rotation = image.imageInfo.rotationDegrees
                        if (rotation != 0) {
                            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                                .also { if (it !== raw) raw.recycle() }
                        } else {
                            raw
                        }
                    }.getOrNull()
                    image.close()
                    if (upright != null) {
                        onPhotoCaptured(upright)
                    } else {
                        cameraError = "Could not capture image. Please retry."
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    cameraError = exception.message ?: "Capture failed. Try again."
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Background layer: frozen captured photo OR live CameraX viewfinder OR permission card
        val frozenBitmap = uiState.selectedPreviewBitmap
        when {
            frozenBitmap != null -> {
                Image(
                    bitmap = frozenBitmap.asImageBitmap(),
                    contentDescription = "Captured meal photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                )
            }

            hasCameraPermission && surfaceRequest != null -> {
                CameraXViewfinder(
                    surfaceRequest = surfaceRequest!!,
                    modifier = Modifier.fillMaxSize()
                )
            }

            hasCameraPermission -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cameraError ?: "Starting camera...",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            else -> {
                PermissionFallbackCard(
                    onGrantClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onGalleryClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )
            }
        }

        // 2. Center framing reticle + animated scan beam
        if (hasCameraPermission || frozenBitmap != null) {
            ScannerReticleOverlay(
                isScanning = uiState.isScanning,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f)
            )
        }

        // 3. Top HUD bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScannerHudCircleButton(
                    icon = NutriIcons.CloseCircle,
                    contentDescription = "Close scanner",
                    onClick = onClose
                )

                // Cooking style toggle right inside the scanner (biggest Indian accuracy lever!)
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CookingStyle.entries.forEach { style ->
                            val selected = uiState.cookingStyle == style
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) NutriOrange else Color.Transparent)
                                    .clickable { onSelectCookingStyle(style) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (style == CookingStyle.HomeCooked) "Home" else "Restaurant",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                ScannerHudCircleButton(
                    icon = NutriIcons.Flame,
                    contentDescription = if (flashEnabled) "Turn flash off" else "Turn flash on",
                    containerColor = if (flashEnabled) NutriOrange else Color.Black.copy(alpha = 0.55f),
                    onClick = { flashEnabled = !flashEnabled }
                )
            }

            if (showHintField && !showingCapturedState) {
                OutlinedTextField(
                    value = uiState.userNote,
                    onValueChange = onUserNoteChange,
                    placeholder = { Text("e.g. 2 phulka with ghee + 1 katori dal") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.94f), RoundedCornerShape(16.dp))
                )
            }
        }

        // 4. Bottom controls OR slide-up scan result / error sheet
        val scanResult = uiState.scanResult
        val scanError = uiState.scanError

        when {
            uiState.isScanning -> {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, NutriOrange.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Analyzing plate scale, portions & hidden fats...",
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            scanResult != null -> {
                ScannerResultBottomSheet(
                    result = scanResult,
                    fixInput = uiState.fixResultInput,
                    isUpdating = uiState.isScanning,
                    onFixInputChange = onFixInputChange,
                    onApplyChip = onApplyFollowUpChip,
                    onSubmitFix = onSubmitFix,
                    onRetake = onRetake,
                    onSave = { onSaveToMealLog(scanResult) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            scanError != null -> {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Scan issue",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = NutriTextPrimary
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NutriRoseSoft
                        ) {
                            Text(
                                text = scanError,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall.copy(color = NutriRose)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onRetake,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Retake", color = NutriTextPrimary)
                            }
                            if (uiState.selectedImageBytes != null) {
                                Button(
                                    onClick = onRetryScan,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = NutriOrange),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Retry", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 26.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showHintField = !showHintField },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = if (uiState.userNote.isNotBlank()) {
                                "Hint: ${uiState.userNote}"
                            } else {
                                "Hold at 45° • Tap to add meal hint"
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScannerBottomActionChip(
                            label = "Gallery",
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )

                        // Big Cal AI-style shutter button
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape)
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(if (imageCapture != null) NutriOrange else Color.Gray)
                                .semantics { contentDescription = "Scan meal" }
                                .clickable(
                                    enabled = hasCameraPermission && imageCapture != null,
                                    role = Role.Button,
                                    onClick = ::triggerShutter
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = NutriIcons.SparkleFilled,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        ScannerBottomActionChip(
                            label = "Ask AI",
                            onClick = onSwitchToAskAi
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(
    isScanning: Boolean,
    modifier: Modifier = Modifier
) {
    val scanProgress by rememberInfiniteTransition(label = "scanBeam").animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanBeamY"
    )

    Canvas(modifier = modifier) {
        val cornerLen = size.minDimension * 0.14f
        val strokePx = 4.dp.toPx()
        val bracketColor = if (isScanning) NutriOrange else Color.White.copy(alpha = 0.92f)

        // Top-left
        drawLine(bracketColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(0f, 0f), Offset(0f, cornerLen), strokePx, StrokeCap.Round)
        // Top-right
        drawLine(bracketColor, Offset(size.width - cornerLen, 0f), Offset(size.width, 0f), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width, 0f), Offset(size.width, cornerLen), strokePx, StrokeCap.Round)
        // Bottom-left
        drawLine(bracketColor, Offset(0f, size.height - cornerLen), Offset(0f, size.height), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(0f, size.height), Offset(cornerLen, size.height), strokePx, StrokeCap.Round)
        // Bottom-right
        drawLine(bracketColor, Offset(size.width - cornerLen, size.height), Offset(size.width, size.height), strokePx, StrokeCap.Round)
        drawLine(bracketColor, Offset(size.width, size.height - cornerLen), Offset(size.width, size.height), strokePx, StrokeCap.Round)

        if (isScanning) {
            val y = size.height * scanProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, NutriOrange, Color.White, NutriOrange, Color.Transparent)
                ),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ScannerHudCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    containerColor: Color = Color.Black.copy(alpha = 0.55f)
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ScannerBottomActionChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        )
    }
}

@Composable
private fun PermissionFallbackCard(
    onGrantClick: () -> Unit,
    onGalleryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Camera access needed",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = NutriTextPrimary
                )
            )
            Text(
                text = "Allow camera access to scan your meal live—or pick a photo from your gallery.",
                style = MaterialTheme.typography.bodySmall.copy(color = NutriTextSecondary)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onGalleryClick,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Gallery", color = NutriTextPrimary)
                }
                Button(
                    onClick = onGrantClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = NutriOrange),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Allow Camera", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ScannerResultBottomSheet(
    result: FoodScanResult,
    fixInput: String,
    isUpdating: Boolean,
    onFixInputChange: (String) -> Unit,
    onApplyChip: (String) -> Unit,
    onSubmitFix: () -> Unit,
    onRetake: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = result.dishTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = NutriTextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(shape = CircleShape, color = NutriOrangeSoft) {
                    Text(
                        text = "${result.overallConfidence.replaceFirstChar(Char::uppercase)} • Est.",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriOrange
                        )
                    )
                }
            }

            Text(
                text = "${result.totals.calories} kcal • P ${result.totals.proteinGrams}g  C ${result.totals.carbsGrams}g  F ${result.totals.fatGrams}g",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = NutriOrange,
                    fontFeatureSettings = TABULAR_NUMS
                )
            )

            if (result.scaleReferenceUsed.isNotBlank()) {
                Text(
                    text = "Scale: ${result.scaleReferenceUsed}",
                    style = MaterialTheme.typography.labelSmall.copy(color = NutriTextSecondary)
                )
            }

            HorizontalDivider(color = NutriDivider)

            result.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = NutriTextPrimary
                            )
                        )
                        Text(
                            text = "${item.estimatedPortion} (~${item.estimatedGrams}g)",
                            style = MaterialTheme.typography.labelSmall.copy(color = NutriTextSecondary)
                        )
                    }
                    Text(
                        text = "${item.calories} kcal",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = NutriTextPrimary,
                            fontFeatureSettings = TABULAR_NUMS
                        )
                    )
                }
            }

            if (result.hiddenFatNotes.isNotBlank()) {
                Text(
                    text = "Hidden fats: ${result.hiddenFatNotes}",
                    style = MaterialTheme.typography.labelSmall.copy(color = NutriTextSecondary)
                )
            }

            result.warning?.let { warning ->
                Text(
                    text = warning,
                    style = MaterialTheme.typography.labelSmall.copy(color = NutriRose)
                )
            }

            if (result.suggestedFollowUpChips.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.suggestedFollowUpChips.forEach { chip ->
                        FilterChip(
                            selected = false,
                            onClick = { onApplyChip(chip) },
                            enabled = !isUpdating,
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NutriSurfaceMuted
                            )
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = fixInput,
                    onValueChange = onFixInputChange,
                    placeholder = { Text("Fix result (e.g. half rice, no ghee)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onSubmitFix,
                    enabled = fixInput.isNotBlank() && !isUpdating,
                    shape = CircleShape
                ) {
                    Text("Fix")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRetake,
                    shape = CircleShape,
                    modifier = Modifier.weight(0.38f)
                ) {
                    Text("Retake", color = NutriTextPrimary)
                }
                Button(
                    onClick = onSave,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = NutriOrange),
                    modifier = Modifier.weight(0.62f)
                ) {
                    Icon(
                        imageVector = NutriIcons.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to Log", color = Color.White, maxLines = 1)
                }
            }
        }
    }
}
