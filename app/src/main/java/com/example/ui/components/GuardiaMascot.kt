package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.MintAccent
import com.example.ui.theme.PetroleumBgDark
import com.example.ui.theme.SafeBorder
import com.example.ui.theme.SafeSurface
import com.example.ui.theme.SageGreen
import com.example.ui.theme.TextPrimary

/**
 * Compact friendly shield emblem used in headers and app bar.
 */
@Composable
fun GuardiaShieldBadge(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Escudo de EnGuardia"
        }
    ) {
        drawFriendlyShield(
            centerX = size.width * 0.5f,
            topY = size.height * 0.08f,
            shieldWidth = size.width * 0.84f,
            shieldHeight = size.height * 0.84f,
            showCheeks = true
        )
    }
}

/**
 * Full-body EnGuardia mascot illustration for Onboarding Step 1:
 * friendly cream/amber shield sitting with an unplugged USB cable, holding a phone,
 * and displaying a "100% Offline" badge.
 */
@Composable
fun GuardiaHeroMascot(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.semantics {
            contentDescription = "Mascota escudo de EnGuardia 100% sin conexión"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Soft organic backdrop blob
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SageGreen.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.48f, h * 0.52f),
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = Offset(w * 0.48f, h * 0.52f)
            )

            // Unplugged USB cable trailing to bottom left
            val cablePath = Path().apply {
                moveTo(w * 0.30f, h * 0.58f)
                cubicTo(w * 0.14f, h * 0.62f, w * 0.12f, h * 0.84f, w * 0.28f, h * 0.84f)
                lineTo(w * 0.36f, h * 0.84f)
            }
            drawPath(
                path = cablePath,
                color = Color(0xFF759696),
                style = Stroke(width = w * 0.028f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // USB plug head
            drawRoundRect(
                color = Color(0xFF93B2B2),
                topLeft = Offset(w * 0.35f, h * 0.80f),
                size = Size(w * 0.08f, h * 0.075f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = AmberSoft,
                topLeft = Offset(w * 0.43f, h * 0.815f),
                size = Size(w * 0.045f, h * 0.045f),
                cornerRadius = CornerRadius(3f, 3f)
            )

            // Sitting legs (sage green)
            val legStroke = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val leftLeg = Path().apply {
                moveTo(w * 0.39f, h * 0.71f)
                lineTo(w * 0.33f, h * 0.81f)
                lineTo(w * 0.26f, h * 0.80f)
            }
            val rightLeg = Path().apply {
                moveTo(w * 0.56f, h * 0.71f)
                lineTo(w * 0.64f, h * 0.82f)
                lineTo(w * 0.71f, h * 0.80f)
            }
            drawPath(leftLeg, color = SageGreen, style = legStroke)
            drawPath(rightLeg, color = SageGreen, style = legStroke)

            // Left arm resting casually
            val leftArm = Path().apply {
                moveTo(w * 0.30f, h * 0.53f)
                cubicTo(w * 0.21f, h * 0.60f, w * 0.22f, h * 0.69f, w * 0.29f, h * 0.71f)
            }
            drawPath(
                leftArm,
                color = SageGreen,
                style = Stroke(width = w * 0.046f, cap = StrokeCap.Round)
            )

            // Main shield body
            drawFriendlyShield(
                centerX = w * 0.47f,
                topY = h * 0.20f,
                shieldWidth = w * 0.45f,
                shieldHeight = h * 0.53f,
                showCheeks = true
            )

            // Right arm holding phone
            val rightArm = Path().apply {
                moveTo(w * 0.65f, h * 0.52f)
                cubicTo(w * 0.72f, h * 0.56f, w * 0.74f, h * 0.52f, w * 0.76f, h * 0.47f)
            }
            drawPath(
                rightArm,
                color = SageGreen,
                style = Stroke(width = w * 0.046f, cap = StrokeCap.Round)
            )

            // Tiny smartphone in mascot's hand
            rotate(degrees = 14f, pivot = Offset(w * 0.77f, h * 0.44f)) {
                drawRoundRect(
                    color = Color(0xFF28464B),
                    topLeft = Offset(w * 0.71f, h * 0.34f),
                    size = Size(w * 0.13f, h * 0.21f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFF15292D),
                    topLeft = Offset(w * 0.724f, h * 0.362f),
                    size = Size(w * 0.102f, h * 0.165f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Little shield check dot on phone screen
                drawCircle(
                    color = MintAccent,
                    radius = w * 0.018f,
                    center = Offset(w * 0.775f, h * 0.445f)
                )
            }

            // Friendly sparkle stars
            drawSparkle(Offset(w * 0.20f, h * 0.37f), w * 0.032f, AmberGold)
            drawSparkle(Offset(w * 0.28f, h * 0.26f), w * 0.020f, AmberSoft)
            drawSparkle(Offset(w * 0.85f, h * 0.62f), w * 0.025f, AmberGold)
        }

        // Floating "100% Offline" pill badge at top-right
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-8).dp, y = 12.dp),
            shape = RoundedCornerShape(14.dp),
            color = SafeSurface,
            border = BorderStroke(1.dp, SafeBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = MintAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "100% Offline",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = TextPrimary
                )
            }
        }
    }
}

private fun DrawScope.drawFriendlyShield(
    centerX: Float,
    topY: Float,
    shieldWidth: Float,
    shieldHeight: Float,
    showCheeks: Boolean
) {
    val left = centerX - shieldWidth / 2f
    val right = centerX + shieldWidth / 2f
    val shoulderY = topY + shieldHeight * 0.16f
    val midY = topY + shieldHeight * 0.56f
    val bottomY = topY + shieldHeight

    fun shieldPath(inset: Float): Path {
        val l = left + inset
        val r = right - inset
        val t = topY + inset * 1.1f
        val sY = shoulderY + inset * 0.55f
        val mY = midY
        val bY = bottomY - inset * 1.15f
        return Path().apply {
            moveTo(centerX, t)
            cubicTo(
                centerX + (r - centerX) * 0.45f, t + (sY - t) * 0.65f,
                r - (r - centerX) * 0.16f, sY,
                r, sY
            )
            lineTo(r, mY)
            cubicTo(
                r, mY + (bY - mY) * 0.58f,
                centerX + (r - centerX) * 0.35f, bY - (bY - mY) * 0.12f,
                centerX, bY
            )
            cubicTo(
                centerX - (centerX - l) * 0.35f, bY - (bY - mY) * 0.12f,
                l, mY + (bY - mY) * 0.58f,
                l, mY
            )
            lineTo(l, sY)
            cubicTo(
                l + (centerX - l) * 0.16f, sY,
                centerX - (centerX - l) * 0.45f, t + (sY - t) * 0.65f,
                centerX, t
            )
            close()
        }
    }

    // Outer sage green rim
    drawPath(
        path = shieldPath(0f),
        color = SageGreen
    )

    // Cream inner border
    drawPath(
        path = shieldPath(shieldWidth * 0.085f),
        color = AmberSoft
    )

    // Warm golden amber core
    drawPath(
        path = shieldPath(shieldWidth * 0.16f),
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF6C87D), AmberGold),
            start = Offset(left, topY),
            end = Offset(right, bottomY)
        )
    )

    // Cute expressive eyes
    val eyeY = topY + shieldHeight * 0.44f
    val eyeDx = shieldWidth * 0.155f
    val eyeRadius = shieldWidth * 0.055f

    drawCircle(
        color = PetroleumBgDark,
        radius = eyeRadius,
        center = Offset(centerX - eyeDx, eyeY)
    )
    drawCircle(
        color = PetroleumBgDark,
        radius = eyeRadius,
        center = Offset(centerX + eyeDx, eyeY)
    )
    // Tiny eye highlights
    drawCircle(
        color = Color.White,
        radius = eyeRadius * 0.34f,
        center = Offset(centerX - eyeDx - eyeRadius * 0.25f, eyeY - eyeRadius * 0.28f)
    )
    drawCircle(
        color = Color.White,
        radius = eyeRadius * 0.34f,
        center = Offset(centerX + eyeDx - eyeRadius * 0.25f, eyeY - eyeRadius * 0.28f)
    )

    if (showCheeks) {
        drawCircle(
            color = Color(0xFFE07A5F).copy(alpha = 0.35f),
            radius = shieldWidth * 0.055f,
            center = Offset(centerX - eyeDx * 1.48f, eyeY + shieldHeight * 0.075f)
        )
        drawCircle(
            color = Color(0xFFE07A5F).copy(alpha = 0.35f),
            radius = shieldWidth * 0.055f,
            center = Offset(centerX + eyeDx * 1.48f, eyeY + shieldHeight * 0.075f)
        )
    }

    // Friendly smile arc
    val smilePath = Path().apply {
        val smileW = shieldWidth * 0.18f
        val smileY = eyeY + shieldHeight * 0.09f
        moveTo(centerX - smileW * 0.5f, smileY)
        quadraticTo(centerX, smileY + shieldHeight * 0.085f, centerX + smileW * 0.5f, smileY)
    }
    drawPath(
        path = smilePath,
        color = PetroleumBgDark,
        style = Stroke(width = shieldWidth * 0.045f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
