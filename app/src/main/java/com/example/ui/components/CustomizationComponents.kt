package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.example.data.local.ThemeAccentPreset
import com.example.ui.theme.tabularNums
import kotlin.math.roundToInt

@Composable
fun DailyGoalProgressRing(
    wordsToday: Int,
    goalWords: Int,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    strokeWidth: Dp = 9.dp,
    trackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
    progressColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val safeGoal = goalWords.coerceAtLeast(1)
    val rawRatio = wordsToday.toFloat() / safeGoal.toFloat()
    val clampedProgress = rawRatio.coerceIn(0f, 1f)
    val percentInt = (rawRatio * 100f).roundToInt()
    val reached = wordsToday >= safeGoal

    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "daily_goal_progress"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "Kemajuan menulis hari ini $percentInt persen, $wordsToday dari $safeGoal kata"
            }
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Track ring
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Progress arc
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (reached) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = progressColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${percentInt.coerceAtMost(999)}%",
                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            } else {
                Text(
                    text = "$percentInt%",
                    style = MaterialTheme.typography.titleMedium.tabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    text = "target",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = contentColor.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyGoalDialog(
    currentGoal: Int,
    wordsToday: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val presets = listOf(300, 500, 1000, 1500, 2000, 3000)
    var inputText by remember(currentGoal) { mutableStateOf(currentGoal.toString()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Target Menulis Harian") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Hari ini sudah tertulis $wordsToday kata baru. Target otomatis direset setiap pergantian hari.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = inputText.toIntOrNull() == preset,
                            onClick = {
                                inputText = preset.toString()
                                errorText = null
                            },
                            label = { Text("$preset kata") }
                        )
                    }
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        inputText = raw.filter { it.isDigit() }.take(5)
                        errorText = null
                    },
                    label = { Text("Target Kustom (100 - 20.000)") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_goal_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = inputText.toIntOrNull()
                    if (parsed == null || parsed !in 100..20000) {
                        errorText = "Masukkan angka antara 100 hingga 20.000 kata."
                    } else {
                        onSave(parsed)
                    }
                },
                modifier = Modifier.testTag("save_daily_goal_button")
            ) {
                Text("Simpan Target")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccentColorPickerContent(
    accentPreset: ThemeAccentPreset,
    customAccentHex: Long?,
    onSelectPreset: (ThemeAccentPreset) -> Unit,
    onApplyCustomColor: (Long) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var showCustomPanel by remember(customAccentHex) { mutableStateOf(customAccentHex != null) }

    val initialArgb = remember(customAccentHex, accentPreset, isDark) {
        val hex = customAccentHex ?: if (isDark) accentPreset.darkSeedHex else accentPreset.lightSeedHex
        (hex or 0xFF000000L).toInt()
    }
    val initialHsl = remember(initialArgb) {
        FloatArray(3).also { ColorUtils.colorToHSL(initialArgb, it) }
    }

    var hue by remember(initialArgb) { mutableFloatStateOf(initialHsl[0]) }
    var sat by remember(initialArgb) { mutableFloatStateOf(initialHsl[1].coerceIn(0.2f, 0.95f)) }
    var light by remember(initialArgb) { mutableFloatStateOf(initialHsl[2].coerceIn(0.28f, 0.78f)) }

    val previewArgb = remember(hue, sat, light) {
        ColorUtils.HSLToColor(floatArrayOf(hue, sat, light))
    }
    val previewColor = Color(previewArgb)
    val previewHexString = remember(previewArgb) {
        String.format("#%06X", 0xFFFFFF and previewArgb)
    }

    var hexInput by remember(previewHexString) { mutableStateOf(previewHexString) }
    var hexError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Palet Kurasi",
            style = MaterialTheme.typography.labelLarge
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ThemeAccentPreset.entries.forEach { preset ->
                val selected = customAccentHex == null && accentPreset == preset
                val swatchColor = Color(if (isDark) preset.darkSeedHex else preset.lightSeedHex)

                Surface(
                    onClick = {
                        showCustomPanel = false
                        onSelectPreset(preset)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    border = if (selected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        hairlineBorder()
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.48f)
                        .testTag("accent_preset_${preset.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (swatchColor.luminance() > 0.45f) Color(0xFF1A1410) else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Custom color toggle button
        OutlinedButton(
            onClick = { showCustomPanel = !showCustomPanel },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toggle_custom_accent_button")
        ) {
            Icon(
                imageVector = Icons.Default.Colorize,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (customAccentHex != null) {
                    "Warna Bebas Aktif (${String.format("#%06X", 0xFFFFFF and customAccentHex.toInt())})"
                } else {
                    "Pilih Warna Bebas (Kustom)"
                }
            )
        }

        AnimatedVisibility(visible = showCustomPanel) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(16.dp),
                border = hairlineBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Hue gradient preview strip
                    Text("Spektrum Warna (Hue)", style = MaterialTheme.typography.labelMedium)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFF4D4D),
                                        Color(0xFFFFB84D),
                                        Color(0xFFFFFF4D),
                                        Color(0xFF4DFF88),
                                        Color(0xFF4DA6FF),
                                        Color(0xFF9B4DFF),
                                        Color(0xFFFF4DC4),
                                        Color(0xFFFF4D4D)
                                    )
                                )
                            )
                    )
                    Slider(
                        value = hue,
                        onValueChange = {
                            hue = it
                            hexError = null
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(thumbColor = previewColor, activeTrackColor = previewColor)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Kepekatan (Saturasi): ${(sat * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = sat,
                        onValueChange = {
                            sat = it
                            hexError = null
                        },
                        valueRange = 0.2f..0.95f
                    )

                    Text("Kecerahan: ${(light * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = light,
                        onValueChange = {
                            light = it
                            hexError = null
                        },
                        valueRange = 0.28f..0.78f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewColor)
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        )
                        OutlinedTextField(
                            value = hexInput,
                            onValueChange = { raw ->
                                val cleaned = raw.uppercase().filter { it in "0123456789ABCDEF#" }.take(7)
                                hexInput = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
                                hexError = null
                                if (hexInput.length == 7) {
                                    runCatching { android.graphics.Color.parseColor(hexInput) }
                                        .onSuccess { parsed ->
                                            val hsl = FloatArray(3)
                                            ColorUtils.colorToHSL(parsed, hsl)
                                            hue = hsl[0]
                                            sat = hsl[1].coerceIn(0.2f, 0.95f)
                                            light = hsl[2].coerceIn(0.28f, 0.78f)
                                        }
                                }
                            },
                            label = { Text("Kode Hex") },
                            placeholder = { Text("#2E6F5B") },
                            isError = hexError != null,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (hexError != null) {
                        Text(
                            text = hexError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Mini preview row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pratinjau aksen otomatis menyesuaikan kontras ${if (isDark) "Mode Gelap" else "Mode Terang/Sepia"}.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = {
                                val candidate = hexInput.trim()
                                val parsed = if (candidate.matches(Regex("^#[0-9A-Fa-f]{6}$"))) {
                                    runCatching { android.graphics.Color.parseColor(candidate) }.getOrNull()
                                } else null
                                if (parsed == null) {
                                    hexError = "Format hex harus 6 digit, misalnya #2E6F5B."
                                } else {
                                    onApplyCustomColor(parsed.toLong() and 0xFFFFFFFFL)
                                }
                            },
                            modifier = Modifier.testTag("apply_custom_accent_button")
                        ) {
                            Text("Terapkan")
                        }
                    }
                }
            }
        }
    }
}
