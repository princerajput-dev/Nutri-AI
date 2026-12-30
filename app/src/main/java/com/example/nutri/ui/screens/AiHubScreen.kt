package com.example.nutri.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutri.data.ai.AiChatMessage
import com.example.nutri.data.ai.AiTabMode
import com.example.nutri.data.ai.CookingStyle
import com.example.nutri.data.ai.FoodScanResult
import com.example.nutri.data.ai.NutritionContextSnapshot
import com.example.nutri.ui.components.NutriCard
import com.example.nutri.ui.icons.NutriIcons
import com.example.nutri.ui.theme.NutriBlue
import com.example.nutri.ui.theme.NutriBorder
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriDivider
import com.example.nutri.ui.theme.NutriGreenSoft
import com.example.nutri.ui.theme.NutriGreenText
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriRose
import com.example.nutri.ui.theme.NutriRoseSoft
import com.example.nutri.ui.theme.NutriSkyBlue
import com.example.nutri.ui.theme.NutriSurface
import com.example.nutri.ui.theme.NutriSurfaceMuted
import com.example.nutri.ui.theme.NutriTextPrimary
import com.example.nutri.ui.theme.NutriTextSecondary
import com.example.nutri.ui.theme.NutriTextTertiary
import com.example.nutri.ui.theme.TABULAR_NUMS
import com.example.nutri.ui.viewmodel.AiUiState

@Composable
fun AiHubScreen(
    uiState: AiUiState,
    nutritionContext: NutritionContextSnapshot,
    onSelectMode: (AiTabMode) -> Unit,
    onPromptChange: (String) -> Unit,
    onSendQuestion: () -> Unit,
    onSelectCookingStyle: (CookingStyle) -> Unit,
    onUserNoteChange: (String) -> Unit,
    onFixResultInputChange: (String) -> Unit,
    onPhotoPicked: (android.net.Uri) -> Unit,
    onCameraBitmapCaptured: (android.graphics.Bitmap) -> Unit,
    onRetryScan: () -> Unit,
    onApplyFollowUpChip: (String) -> Unit,
    onSubmitFixCorrection: () -> Unit,
    onClearScan: () -> Unit,
    onSaveScanToMealLog: (FoodScanResult) -> Unit,
    onScannerVisibilityChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 108.dp
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

    var isCameraScannerOpen by remember { mutableStateOf(false) }
    BackHandler(enabled = isCameraScannerOpen) {
        isCameraScannerOpen = false
        onScannerVisibilityChanged(false)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NutriCanvas)
    ) {
        val horizontalPadding = when {
            maxWidth < 360.dp -> 14.dp
            maxWidth > 600.dp -> 28.dp
            else -> 18.dp
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "ai_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nutri AI",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = NutriTextPrimary
                        )
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (uiState.isLiveAiConfigured) NutriGreenSoft else NutriOrangeSoft
                    ) {
                        Text(
                            text = if (uiState.isLiveAiConfigured) "Gemini live" else "Setup pending",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (uiState.isLiveAiConfigured) NutriGreenText else NutriOrange
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            item(key = "mode_toggle") {
                AiModeSegmentedToggle(
                    activeMode = uiState.activeMode,
                    onSelectMode = onSelectMode
                )
            }

            when (uiState.activeMode) {
                AiTabMode.ScanFood -> {
                    item(key = "scan_controls") {
                        ScanFoodControlsCard(
                            uiState = uiState,
                            onSelectCookingStyle = onSelectCookingStyle,
                            onUserNoteChange = onUserNoteChange,
                            onTakePhotoClick = {
                                onClearScan()
                                isCameraScannerOpen = true
                                onScannerVisibilityChanged(true)
                            },
                            onPickGalleryClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearScan = onClearScan
                        )
                    }

                    if (uiState.isScanning) {
                        item(key = "scan_loading") {
                            NutriCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = NutriOrange,
                                        strokeWidth = 2.5.dp
                                    )
                                    Text(
                                        text = "Analyzing plate scale, portions & hidden fats...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = NutriTextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }

                    val error = uiState.scanError
                    if (error != null) {
                        item(key = "scan_error") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = NutriRoseSoft,
                                border = BorderStroke(1.dp, NutriRose.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = error,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = NutriRose,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    if (uiState.selectedImageBytes != null) {
                                        Text(
                                            text = "Retry scan",
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color.White)
                                                .clickable(onClick = onRetryScan)
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = NutriTextPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val scanResult = uiState.scanResult
                    if (scanResult != null) {
                        item(key = "scan_result") {
                            ScanResultCard(
                                result = scanResult,
                                fixInput = uiState.fixResultInput,
                                isUpdating = uiState.isScanning,
                                onFixInputChange = onFixResultInputChange,
                                onApplyChip = onApplyFollowUpChip,
                                onSubmitFix = onSubmitFixCorrection,
                                onSaveToLog = { onSaveScanToMealLog(scanResult) }
                            )
                        }
                    }
                }

                AiTabMode.AskAi -> {
                    item(key = "ask_context") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = NutriSkyBlue
                        ) {
                            Text(
                                text = "Today's context: ${nutritionContext.consumedCalories}/${nutritionContext.targetCalories} kcal (${nutritionContext.remainingCalories} left) • ${nutritionContext.proteinGrams}g P • ${nutritionContext.waterConsumedMl} ml water",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NutriBlue,
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = TABULAR_NUMS
                                )
                            )
                        }
                    }

                    item(key = "ask_starters") {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "High-protein Indian dinner for my remaining macros",
                                "Quick vegetarian snack under 300 kcal",
                                "Explain my macro split today"
                            ).forEach { suggestion ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onPromptChange(suggestion) },
                                    label = {
                                        Text(
                                            text = suggestion,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = NutriSurface
                                    )
                                )
                            }
                        }
                    }

                    items(items = uiState.messages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }

                    if (uiState.isAsking) {
                        item(key = "ask_loading") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = NutriOrange,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Nutri AI is thinking...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = NutriTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    item(key = "ask_input") {
                        NutriCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = uiState.promptInput,
                                    onValueChange = onPromptChange,
                                    placeholder = { Text("Ask about Indian meals, macros, or swaps...") },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 3
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estimates only • not medical advice",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = NutriTextTertiary
                                        )
                                    )
                                    Button(
                                        onClick = onSendQuestion,
                                        enabled = uiState.promptInput.isNotBlank() && !uiState.isAsking,
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
                                    ) {
                                        Text("Ask", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isCameraScannerOpen) {
            FoodScannerCameraScreen(
                uiState = uiState,
                onClose = {
                    isCameraScannerOpen = false
                    onScannerVisibilityChanged(false)
                },
                onSwitchToAskAi = {
                    onSelectMode(AiTabMode.AskAi)
                    isCameraScannerOpen = false
                    onScannerVisibilityChanged(false)
                },
                onSelectCookingStyle = onSelectCookingStyle,
                onUserNoteChange = onUserNoteChange,
                onPhotoCaptured = onCameraBitmapCaptured,
                onGalleryPicked = { uri ->
                    onPhotoPicked(uri)
                    isCameraScannerOpen = false
                    onScannerVisibilityChanged(false)
                },
                onRetryScan = onRetryScan,
                onApplyFollowUpChip = onApplyFollowUpChip,
                onFixInputChange = onFixResultInputChange,
                onSubmitFix = onSubmitFixCorrection,
                onRetake = onClearScan,
                onSaveToMealLog = { result ->
                    onSaveScanToMealLog(result)
                    isCameraScannerOpen = false
                    onScannerVisibilityChanged(false)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun AiModeSegmentedToggle(
    activeMode: AiTabMode,
    onSelectMode: (AiTabMode) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        color = NutriSurface,
        border = BorderStroke(1.dp, NutriBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AiTabMode.entries.forEach { mode ->
                val isSelected = mode == activeMode
                val bg by animateColorAsState(
                    targetValue = if (isSelected) NutriOrange else Color.Transparent,
                    label = "aiModeBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) Color.White else NutriTextSecondary,
                    label = "aiModeFg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = fg
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanFoodControlsCard(
    uiState: AiUiState,
    onSelectCookingStyle: (CookingStyle) -> Unit,
    onUserNoteChange: (String) -> Unit,
    onTakePhotoClick: () -> Unit,
    onPickGalleryClick: () -> Unit,
    onClearScan: () -> Unit
) {
    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Scan Indian or any meal",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = NutriTextPrimary
                )
            )
            Text(
                text = "Tip: Hold camera at a slight 45° angle so bowl depth & ghee/oil sheen are visible.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = NutriTextSecondary
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CookingStyle.entries.forEach { style ->
                    FilterChip(
                        selected = uiState.cookingStyle == style,
                        onClick = { onSelectCookingStyle(style) },
                        label = { Text(style.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NutriOrangeSoft,
                            selectedLabelColor = NutriOrange
                        )
                    )
                }
            }

            OutlinedTextField(
                value = uiState.userNote,
                onValueChange = onUserNoteChange,
                label = { Text("Optional hint (boosts accuracy)") },
                placeholder = { Text("e.g. 2 phulka with ghee + 1 katori dal tadka") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.selectedPreviewBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Selected meal preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            if (uiState.lastImageSizeKb != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Compressed photo ready (${uiState.lastImageSizeKb} KB)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NutriGreenText,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "Clear",
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onClearScan)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NutriTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onTakePhotoClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = NutriOrange),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Take Photo", color = Color.White, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPickGalleryClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, NutriBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Gallery", color = NutriTextPrimary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ScanResultCard(
    result: FoodScanResult,
    fixInput: String,
    isUpdating: Boolean,
    onFixInputChange: (String) -> Unit,
    onApplyChip: (String) -> Unit,
    onSubmitFix: () -> Unit,
    onSaveToLog: () -> Unit
) {
    NutriCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = result.dishTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(shape = CircleShape, color = NutriOrangeSoft) {
                    Text(
                        text = "${result.overallConfidence.replaceFirstChar(Char::uppercase)} confidence • Est.",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NutriOrange
                        )
                    )
                }
            }

            if (result.scaleReferenceUsed.isNotBlank()) {
                Text(
                    text = "Scale: ${result.scaleReferenceUsed}",
                    style = MaterialTheme.typography.labelSmall.copy(color = NutriTextSecondary)
                )
            }

            Text(
                text = "${result.totals.calories} kcal • P ${result.totals.proteinGrams}g  C ${result.totals.carbsGrams}g  F ${result.totals.fatGrams}g",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = NutriOrange,
                    fontFeatureSettings = TABULAR_NUMS
                )
            )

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
                Text(
                    text = "Quick fix",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = NutriTextSecondary
                    )
                )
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

            Button(
                onClick = onSaveToLog,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = NutriIcons.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Review & Save to Meal Log", color = Color.White)
            }
        }
    }
}

@Composable
private fun ChatBubble(message: AiChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = when {
                message.isUser -> NutriOrange
                message.isError -> NutriRoseSoft
                else -> NutriSurface
            },
            border = if (message.isUser) null else BorderStroke(
                1.dp,
                if (message.isError) NutriRose.copy(alpha = 0.25f) else NutriBorder
            )
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = when {
                        message.isUser -> Color.White
                        message.isError -> NutriRose
                        else -> NutriTextPrimary
                    }
                )
            )
        }
    }
}
