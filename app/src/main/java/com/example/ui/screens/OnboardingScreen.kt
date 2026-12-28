package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GuardiaHeroMascot
import com.example.ui.components.GuardiaShieldBadge
import com.example.ui.theme.AmberDarkText
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AnalyzeButtonGreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralBright
import com.example.ui.theme.DangerSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintAccent
import com.example.ui.theme.PetroleumBgDark
import com.example.ui.theme.PetroleumBgLight
import com.example.ui.theme.SafeBorder
import com.example.ui.theme.SafeSurface
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    canExitOnBack: Boolean = false
) {
    var step by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = step > 0 || canExitOnBack) {
        if (step > 0) {
            step -= 1
        } else {
            onFinish()
        }
    }

    val stepTitle = when (step) {
        0 -> "1 / 3 · Bienvenido"
        1 -> "2 / 3 · ¿Cómo te engañan?"
        else -> "3 / 3 · Listo para empezar"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PetroleumBgDark, PetroleumBgLight, PetroleumBgDark)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top progress indicator
            OnboardingProgressBar(
                currentStep = step,
                stepLabel = stepTitle,
                onSelectStep = { step = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "onboarding_step_content"
            ) { current ->
                when (current) {
                    0 -> OnboardingStepOne(
                        onNext = { step = 1 },
                        onSkip = onFinish
                    )
                    1 -> OnboardingStepTwo(
                        onNext = { step = 2 },
                        onSkip = onFinish
                    )
                    else -> OnboardingStepThree(
                        onStart = onFinish
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingProgressBar(
    currentStep: Int,
    stepLabel: String,
    onSelectStep: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            for (idx in 0..2) {
                val isCompletedOrCurrent = idx <= currentStep
                val isCurrent = idx == currentStep
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 16.dp else 12.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) MintAccent else if (isCompletedOrCurrent) SageGreen else BorderSubtle
                        )
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) TextPrimary.copy(alpha = 0.7f) else BorderSubtle,
                            shape = CircleShape
                        )
                        .clickable { onSelectStep(idx) }
                )
                if (idx < 2) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(2.dp)
                            .background(if (idx < currentStep) SageGreen else BorderSubtle)
                    )
                }
            }
        }
        Text(
            text = stepLabel,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun OnboardingStepOne(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GuardiaShieldBadge(modifier = Modifier.size(34.dp))
            Text(
                text = "EnGuardia",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        GuardiaHeroMascot(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tu guardián offline contra estafas",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Analizamos SMS, WhatsApp y enlaces 100% en tu dispositivo. Sin internet, sin nubes, sin registrarte y con total privacidad.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SafeSurface,
            border = BorderStroke(1.dp, SafeBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                            append("Cero datos enviados")
                        }
                        append(" · Nadie puede ver lo que analizas")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        GoldenCtaButton(
            text = "Siguiente",
            onClick = onNext,
            modifier = Modifier.testTag("onboarding_next_button")
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .height(48.dp)
                .testTag("onboarding_skip_button")
        ) {
            Text(
                text = "Omitir",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OnboardingStepTwo(
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    var inspectedTrick by remember { mutableIntStateOf(0) }
    val trickLabel = when (inspectedTrick) {
        0 -> "¡Letra rusa/cirílica U+0430!"
        1 -> "¡Carácter invisible ZWSP U+200B!"
        else -> "¡Control BiDi RLO U+202E!"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "El truco de las letras ocultas",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left column: Lo que ves
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Lo que ves:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Text(
                                text = "\"banco\"",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "(Parece normal)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(120.dp)
                            .background(BorderSubtle)
                    )

                    // Right column: Lo que esconde (interactive magnifying lens)
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .padding(start = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Lo que esconde:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SurfaceElevated)
                                .border(2.5.dp, SageGreen, CircleShape)
                                .clickable { inspectedTrick = (inspectedTrick + 1) % 3 }
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SafeSurface,
                                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            append("\"b")
                                            withStyle(
                                                SpanStyle(
                                                    color = if (inspectedTrick == 0) AmberGold else CoralBright,
                                                    fontWeight = FontWeight.Bold,
                                                    background = CoralBright.copy(alpha = 0.22f)
                                                )
                                            ) {
                                                append(
                                                    when (inspectedTrick) {
                                                        0 -> "\u0430"
                                                        1 -> "a\u200B"
                                                        else -> "a\u202E"
                                                    }
                                                )
                                            }
                                            append("nco\"")
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = trickLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Toca la lupa para probar",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Los estafadores cambian letras latinas por caracteres rusos, griegos o invisibles para saltarse filtros.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "EnGuardia desarma estas trampas en un segundo y te dice lo que realmente hay escrito.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        GoldenCtaButton(
            text = "Entendido, ¡vamos!",
            onClick = onNext,
            modifier = Modifier.testTag("onboarding_understood_button")
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onSkip,
            modifier = Modifier.height(48.dp)
        ) {
            Text(
                text = "Omitir",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OnboardingStepThree(
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Pega, analiza y sal de dudas",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "En un solo toque ves el nivel de riesgo, las letras falsas y el enlace real oculto.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Mini visual preview card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = "\"C\u043Erre\u043Es: Paga 1,99€ en b\u0430nco-correos.xyz\"",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AnalyzeButtonGreen
                    ) {
                        Text(
                            text = "Analizar ahora (0,01s offline)",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DangerSurface,
                    border = BorderStroke(1.dp, CoralBright.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = CoralBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "82/100 · Riesgo Alto",
                                style = MaterialTheme.typography.labelLarge,
                                color = CoralBright
                            )
                        }
                        Text(
                            text = "Alerta: Letras camufladas detectadas",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Texto real: banco-correos.xyz · No pulses el enlace.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = SafeSurface,
            border = BorderStroke(1.dp, SafeBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MintAccent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "6 capas forenses activas sin permiso de red ni servidores externos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        GoldenCtaButton(
            text = "Empezar a analizar",
            onClick = onStart,
            showArrow = false,
            modifier = Modifier.testTag("onboarding_start_button")
        )
    }
}

@Composable
private fun GoldenCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showArrow: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AmberGold,
            contentColor = AmberDarkText
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        )
        if (showArrow) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
