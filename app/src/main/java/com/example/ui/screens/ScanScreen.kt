package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forensics.AnomalyKind
import com.example.forensics.CharacterAnomaly
import com.example.forensics.HighlightSpan
import com.example.forensics.RiskLevel
import com.example.forensics.SampleMessagePreset
import com.example.forensics.ScanAnalysisResult
import com.example.forensics.ScamDetector
import com.example.ui.components.GuardiaShieldBadge
import com.example.ui.theme.AmberDarkText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AnalyzeButtonGreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralBright
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.DangerBorder
import com.example.ui.theme.DangerSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintAccent
import com.example.ui.theme.PetroleumBgDark
import com.example.ui.theme.SafeBorder
import com.example.ui.theme.SafeSurface
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceInput
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningSurface

@Composable
fun ScanScreen(
    inputText: String,
    result: ScanAnalysisResult?,
    selectedAnomaly: CharacterAnomaly?,
    onInputChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onClear: () -> Unit,
    onPresetClick: (SampleMessagePreset) -> Unit,
    onSelectAnomaly: (CharacterAnomaly?) -> Unit,
    onCopiedSkeleton: (String) -> Unit,
    onOpenTutorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            ScanHeader(onOpenTutorial = onOpenTutorial)

            // Input Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .testTag("scan_input_field"),
                        placeholder = {
                            Text(
                                text = "Pega aquí ese SMS, WhatsApp o enlace sospechoso...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceInput,
                            unfocusedContainerColor = SurfaceInput,
                            focusedBorderColor = SageGreen,
                            unfocusedBorderColor = BorderSubtle,
                            cursorColor = MintAccent
                        )
                    )

                    // Paste & Clear Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipText = clipboard.getText()?.text
                                if (!clipText.isNullOrBlank()) {
                                    onInputChange(clipText)
                                } else {
                                    onCopiedSkeleton("El portapapeles está vacío.")
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("paste_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceElevated,
                                contentColor = TextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pegar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onClear,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clear_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceElevated,
                                contentColor = TextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Limpiar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Quick Sample Presets
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Ejemplos rápidos para probar:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ScamDetector.samplePresets, key = { it.id }) { preset ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onPresetClick(preset) }
                                        .testTag("preset_${preset.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceElevated,
                                    border = BorderStroke(1.dp, BorderSubtle)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.chipLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberGold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Primary Analyze CTA
                    Button(
                        onClick = onAnalyze,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("analyze_now_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AnalyzeButtonGreen,
                            contentColor = TextPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analizar ahora",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                    }
                }
            }

            // Analysis Result Panel
            AnimatedVisibility(
                visible = result != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                if (result != null) {
                    AnalysisResultCard(
                        result = result,
                        selectedAnomaly = selectedAnomaly,
                        onSelectAnomaly = onSelectAnomaly,
                        onCopySkeleton = {
                            clipboard.setText(AnnotatedString(result.skeletonText))
                            onCopiedSkeleton("Texto limpio copiado al portapapeles.")
                        }
                    )
                }
            }

            // Idle helpful hint when no result yet
            if (result == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Pega cualquier SMS sospechoso o toca un ejemplo rápido arriba para ver las 6 capas forenses en acción.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ScanHeader(onOpenTutorial: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            GuardiaShieldBadge(modifier = Modifier.size(40.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "EnGuardia",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SafeSurface,
                    border = BorderStroke(1.dp, SafeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MintAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "100% En tu móvil · Sin conexión",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Right mascot shortcut to open tutorial
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenTutorial)
                .testTag("header_mascot_tutorial_button"),
            shape = CircleShape,
            color = SurfaceElevated,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                GuardiaShieldBadge(modifier = Modifier.size(28.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalysisResultCard(
    result: ScanAnalysisResult,
    selectedAnomaly: CharacterAnomaly?,
    onSelectAnomaly: (CharacterAnomaly?) -> Unit,
    onCopySkeleton: () -> Unit
) {
    var showLayersDetail by remember(result.analyzedAtMillis) { mutableStateOf(false) }

    val (cardBg, cardBorder, badgeColor, statusIcon) = when (result.riskLevel) {
        RiskLevel.HIGH -> Quad(DangerSurface, DangerBorder, CoralDanger, Icons.Rounded.NotificationsActive)
        RiskLevel.MEDIUM -> Quad(WarningSurface, WarningBorder, WarningAmber, Icons.Rounded.Warning)
        RiskLevel.LOW -> Quad(SafeSurface, SafeBorder, SageGreen, Icons.Rounded.CheckCircle)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analysis_result_card"),
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.2.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(badgeColor.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Score Badge + Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = "${result.score}/100 · ${result.riskLevel.labelEs}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (result.riskLevel == RiskLevel.MEDIUM) PetroleumBgDark else TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = result.riskLevel.labelEs,
                        tint = if (result.riskLevel == RiskLevel.LOW) MintAccent else badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Human-friendly headline & explanation
            Text(
                text = result.headlineEs,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "${result.explanationEs} ${result.recommendationEs}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            // Inline Highlighted Text View (shows hidden chars & fake letters directly in context)
            if (result.highlightSpans.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Trampas resaltadas en el texto original",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceInput,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = buildHighlightedAnnotatedText(result.rawText, result.highlightSpans),
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                lineHeight = 22.sp
                            ),
                            color = TextPrimary
                        )
                    }
                }
            }

            // Interactive Character Inspection Chips
            if (result.groupedChips.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Inspección interactiva de caracteres",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        result.groupedChips.forEach { chip ->
                            val isSelected = selectedAnomaly?.id == chip.id
                            val chipBorder = if (isSelected) AmberGold else cardBorder
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectAnomaly(chip) }
                                    .testTag("anomaly_chip_${chip.id}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) SurfaceElevated else SurfaceCard.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, chipBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "[${chip.displayToken}]",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (chip.kind == AnomalyKind.HOMOGLYPH) AmberGold else CoralBright
                                        )
                                        Text(
                                            text = chip.codePointHex,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = if (chip.count > 1 && chip.kind == AnomalyKind.HOMOGLYPH) {
                                            "${chip.scriptOrCategory} (×${chip.count})"
                                        } else {
                                            chip.scriptOrCategory
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Selected Anomaly Forensic Detail Banner
                    AnimatedVisibility(visible = selectedAnomaly != null) {
                        if (selectedAnomaly != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = buildString {
                                            append("${selectedAnomaly.codePointHex} · ${selectedAnomaly.scriptOrCategory}")
                                            if (selectedAnomaly.mappedToLatin != null) {
                                                append(" → '${selectedAnomaly.mappedToLatin}'")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = AmberGold
                                    )
                                    Text(
                                        text = selectedAnomaly.descriptionEs,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clean Text Converter (Skeleton) + Copy Button
            HorizontalDivider(color = cardBorder.copy(alpha = 0.6f))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Conversor a Texto Limpio (Skeleton)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCopySkeleton)
                            .testTag("copy_skeleton_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copiar texto limpio",
                                tint = MintAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Copiar limpio",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceInput,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = result.skeletonText.ifBlank { "(Mensaje vacío tras limpiar caracteres ocultos)" },
                        modifier = Modifier
                            .padding(12.dp)
                            .horizontalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MintAccent
                    )
                }
            }

            // Expandable 6-Layer Technical Breakdown
            if (result.findings.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showLayersDetail = !showLayersDetail }
                        .testTag("toggle_layers_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCard.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Ver desglose forense (${result.findings.size} capas activadas)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Icon(
                            imageVector = if (showLayersDetail) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                }

                AnimatedVisibility(visible = showLayersDetail) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        result.findings.forEach { finding ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceInput,
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = finding.layer.labelEs,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (finding.isCritical) CoralBright else AmberGold
                                        )
                                        Text(
                                            text = "+${finding.points} pts",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = finding.detailEs,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildHighlightedAnnotatedText(
    rawText: String,
    spans: List<HighlightSpan>
): AnnotatedString {
    if (spans.isEmpty()) return AnnotatedString(rawText)
    val sorted = spans.sortedBy { it.start }
    return buildAnnotatedString {
        var cursor = 0
        for (span in sorted) {
            if (span.start < cursor || span.start > rawText.length) continue
            if (span.start > cursor) {
                append(rawText.substring(cursor, span.start))
            }
            val end = span.end.coerceAtMost(rawText.length)
            when (span.kind) {
                AnomalyKind.HOMOGLYPH -> {
                    withStyle(
                        SpanStyle(
                            color = AmberDarkText,
                            background = AmberGold,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(rawText.substring(span.start, end))
                    }
                }
                AnomalyKind.INVISIBLE, AnomalyKind.UNICODE_TAG -> {
                    withStyle(
                        SpanStyle(
                            color = TextPrimary,
                            background = CoralDanger,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("[${span.label}]")
                    }
                }
                AnomalyKind.BIDI_CONTROL -> {
                    withStyle(
                        SpanStyle(
                            color = TextPrimary,
                            background = CoralDanger,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("[BiDi:${span.label}]")
                    }
                }
                AnomalyKind.ANOMALOUS_SPACE -> {
                    withStyle(
                        SpanStyle(
                            color = AmberDarkText,
                            background = WarningAmber,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("[\u2423]")
                    }
                }
            }
            cursor = end
        }
        if (cursor < rawText.length) {
            append(rawText.substring(cursor))
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
