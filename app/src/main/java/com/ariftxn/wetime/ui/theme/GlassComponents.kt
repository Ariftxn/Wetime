package com.ariftxn.wetime.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariftxn.wetime.data.BottomTab
import com.ariftxn.wetime.data.TimerPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidAuraBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1.0f,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "auraBg")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0516),
                        WetimeColors.BackgroundDeep,
                        Color(0xFF0C071B)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left violet blob
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WetimeColors.PurpleAura.copy(alpha = (0.30f * intensity).coerceAtMost(0.55f)),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.08f + 0.05f * drift), h * 0.14f),
                    radius = w * 0.65f
                ),
                center = Offset(w * (0.08f + 0.05f * drift), h * 0.14f),
                radius = w * 0.65f
            )

            // Right magenta liquid blob
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WetimeColors.PinkGlow.copy(alpha = (0.20f * intensity).coerceAtMost(0.45f)),
                        WetimeColors.PurpleAura.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.98f - 0.04f * drift), h * 0.31f),
                    radius = w * 0.56f
                ),
                center = Offset(w * (0.98f - 0.04f * drift), h * 0.31f),
                radius = w * 0.56f
            )

            // Mid-left subtle pink aura behind timer
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WetimeColors.PinkGlow.copy(alpha = (0.16f * intensity).coerceAtMost(0.35f)),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.12f, h * 0.48f),
                    radius = w * 0.50f
                ),
                center = Offset(w * 0.12f, h * 0.48f),
                radius = w * 0.50f
            )

            // Bottom-left deep orchid wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF701A75).copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.22f, h * 0.84f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.22f, h * 0.84f),
                radius = w * 0.72f
            )

            // Decorative dark translucent floating orbs (matching reference)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4C1D95).copy(alpha = 0.35f), Color(0xFF0A0516).copy(alpha = 0.08f)),
                    center = Offset(w * 0.96f, h * 0.16f),
                    radius = w * 0.16f
                ),
                center = Offset(w * 0.96f, h * 0.16f),
                radius = w * 0.16f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFBE185D).copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(w * 0.02f, h * 0.42f),
                    radius = w * 0.09f
                ),
                center = Offset(w * 0.02f, h * 0.42f),
                radius = w * 0.09f
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    tintColor: Color = Color(0xFF9333EA),
    highlightBorder: Boolean = false,
    padding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (highlightBorder) 0.18f else 0.11f),
            tintColor.copy(alpha = if (highlightBorder) 0.16f else 0.07f),
            Color(0xFF140D24).copy(alpha = 0.68f)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = if (highlightBorder) {
            listOf(
                WetimeColors.PinkBright.copy(alpha = 0.85f),
                WetimeColors.PurpleAura.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.22f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.24f),
                tintColor.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f)
            )
        }
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(width = if (highlightBorder) 1.3.dp else 1.dp, brush = borderBrush, shape = shape)
            .then(clickableModifier)
            .padding(padding),
        content = content
    )
}

@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    tint: Color = WetimeColors.TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color(0xFF1E1633).copy(alpha = 0.68f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.06f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LiquidGlassActionCircle(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = WetimeColors.TextPrimary,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.17f else 0.07f),
                            Color(0xFF211738).copy(alpha = if (enabled) 0.80f else 0.45f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.30f else 0.10f),
                            WetimeColors.PinkGlow.copy(alpha = if (enabled) 0.15f else 0.03f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accent else WetimeColors.TextMuted,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (enabled) WetimeColors.TextSecondary else WetimeColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassPrimaryPillButton(
    isRunning: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brush = if (isRunning) {
        Brush.horizontalGradient(
            listOf(Color(0xFFFF3B6B), Color(0xFFD9267B), Color(0xFF9333EA))
        )
    } else {
        Brush.horizontalGradient(
            listOf(Color(0xFFFF5EB0), Color(0xFFD645EE), Color(0xFF9333EA))
        )
    }
    val glowColor = if (isRunning) WetimeColors.RoseAlert else WetimeColors.PinkGlow

    Box(
        modifier = modifier
            .fillMaxWidth(0.76f)
            .height(60.dp)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                ambientColor = glowColor.copy(alpha = 0.65f),
                spotColor = glowColor.copy(alpha = 0.65f)
            )
            .clip(CircleShape)
            .background(brush)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Liquid glass top specular sheen
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.84f)
                .height(22.dp)
                .padding(top = 3.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.Transparent
                        )
                    )
                )
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Stop" else "Mulai",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isRunning) "Stop" else "Mulai",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
fun LiquidGlassTimerRing(
    progress: Float,
    timeText: String,
    statusLabel: String,
    subtitleText: String,
    phase: TimerPhase,
    iconEmoji: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ringAura")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (phase == TimerPhase.ALARM_RINGING) 260 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val isAlarm = phase == TimerPhase.ALARM_RINGING
    val isCountdown = phase == TimerPhase.COUNTDOWN

    Box(
        modifier = modifier.size(286.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.415f
            val strokePx = 14.dp.toPx()

            // Outer ambient liquid aura halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isAlarm) {
                        listOf(
                            Color(0xFFFF3B6B).copy(alpha = 0.46f * pulse),
                            WetimeColors.PinkGlow.copy(alpha = 0.24f),
                            WetimeColors.PurpleAura.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            WetimeColors.PinkGlow.copy(alpha = 0.25f * pulse),
                            WetimeColors.PurpleAura.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    },
                    center = center,
                    radius = baseRadius * 1.32f
                ),
                center = center,
                radius = baseRadius * 1.32f
            )

            // Outer soft frosted decorative ring
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = baseRadius + 19.dp.toPx(),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Liquid glass translucent interior sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2B1348).copy(alpha = 0.46f),
                        Color(0xFF140A29).copy(alpha = 0.62f),
                        Color(0xFF0A0518).copy(alpha = 0.80f)
                    ),
                    center = Offset(center.x, center.y - baseRadius * 0.25f),
                    radius = baseRadius * 1.1f
                ),
                radius = baseRadius - strokePx * 0.55f,
                center = center
            )

            // Subtle inner glass reflection rim (top crescent)
            drawArc(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.Transparent
                    )
                ),
                startAngle = -160f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - (baseRadius - 15.dp.toPx()), center.y - (baseRadius - 15.dp.toPx())),
                size = Size((baseRadius - 15.dp.toPx()) * 2f, (baseRadius - 15.dp.toPx()) * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Frosted inactive track
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = baseRadius,
                center = center,
                style = Stroke(width = strokePx)
            )

            // Glow stroke underneath active arc
            val sweep = (progress.coerceIn(0.01f, 1f)) * 360f
            val ringColors = if (isAlarm) {
                listOf(Color(0xFFFF3B6B), Color(0xFFFF8BC2), Color(0xFFD946EF), Color(0xFFFF3B6B))
            } else if (isCountdown) {
                listOf(Color(0xFFFBBF24), Color(0xFFFF56A8), Color(0xFF9333EA), Color(0xFFFBBF24))
            } else {
                listOf(Color(0xFFFF54A8), Color(0xFFC64BFF), Color(0xFF7C3AED), Color(0xFFFF54A8))
            }

            rotate(degrees = -90f, pivot = center) {
                // Soft aura glow behind progress arc
                drawArc(
                    brush = Brush.sweepGradient(colors = ringColors.map { it.copy(alpha = 0.40f) }, center = center),
                    startAngle = 0f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = Size(baseRadius * 2f, baseRadius * 2f),
                    style = Stroke(width = strokePx + 10.dp.toPx(), cap = StrokeCap.Round)
                )

                // Crisp main liquid gradient arc
                drawArc(
                    brush = Brush.sweepGradient(colors = ringColors, center = center),
                    startAngle = 0f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = Size(baseRadius * 2f, baseRadius * 2f),
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Glass sheen hairline along arc
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.55f)
                        ),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = Size(baseRadius * 2f, baseRadius * 2f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Glowing liquid orb thumb at active arc tip
            val angleRad = ((-90f + sweep) * PI / 180.0)
            val knobX = center.x + (baseRadius * cos(angleRad)).toFloat()
            val knobY = center.y + (baseRadius * sin(angleRad)).toFloat()
            val knobCenter = Offset(knobX, knobY)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isAlarm) Color(0xFFFF3B6B) else WetimeColors.PinkBright).copy(alpha = 0.85f),
                        Color.Transparent
                    ),
                    center = knobCenter,
                    radius = 18.dp.toPx()
                ),
                center = knobCenter,
                radius = 18.dp.toPx()
            )
            drawCircle(
                color = if (isAlarm) Color(0xFFFF80A0) else Color(0xFFE07BFF),
                radius = 9.5.dp.toPx(),
                center = knobCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 4.5.dp.toPx(),
                center = Offset(knobX - 1.5.dp.toPx(), knobY - 1.5.dp.toPx())
            )
        }

        // Center content inside liquid glass ring
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            if (isAlarm) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Alarm",
                    tint = Color(0xFFFF80A8),
                    modifier = Modifier.size(34.dp)
                )
            } else if (iconEmoji.isNotBlank() && phase != TimerPhase.IDLE) {
                Text(text = iconEmoji, fontSize = 30.sp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Stopwatch",
                    tint = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = timeText,
                style = TextStyle(
                    fontSize = if (isCountdown) 72.sp else if (timeText.length > 5) 42.sp else 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAlarm) Color(0xFFFFD1E0) else Color.White,
                    letterSpacing = (-1).sp,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1
            )

            Spacer(Modifier.height(6.dp))

            // Compact glass status pill (e.g. "SOAL 4 / 30", "ALARM!", "BERSIAP")
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when {
                            isAlarm -> Color(0xFFFF3B6B).copy(alpha = 0.35f)
                            isCountdown -> Color(0xFFFBBF24).copy(alpha = 0.28f)
                            else -> Color.White.copy(alpha = 0.12f)
                        }
                    )
                    .border(
                        width = 0.8.dp,
                        color = when {
                            isAlarm -> Color(0xFFFF6B95).copy(alpha = 0.7f)
                            isCountdown -> Color(0xFFFBBF24).copy(alpha = 0.7f)
                            else -> Color.White.copy(alpha = 0.18f)
                        },
                        shape = CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    text = statusLabel,
                    color = when {
                        isAlarm -> Color(0xFFFFD6E3)
                        isCountdown -> Color(0xFFFDE68A)
                        else -> WetimeColors.TextPrimary
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(5.dp))

            Text(
                text = subtitleText,
                color = WetimeColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LiquidGlassBottomNav(
    activeTab: BottomTab,
    onSelect: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(BottomTab.HOME, Icons.Rounded.Home, "Home"),
        Triple(BottomTab.STATS, Icons.Rounded.BarChart, "Statistik"),
        Triple(BottomTab.HISTORY, Icons.Rounded.History, "Riwayat")
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1F1634).copy(alpha = 0.88f),
                        Color(0xFF0E091A).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .padding(top = 10.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, icon, label) ->
                val isSelected = tab == activeTab
                Column(
                    modifier = Modifier
                        .width(86.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) WetimeColors.PinkGlow else WetimeColors.TextMuted,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        color = if (isSelected) WetimeColors.PinkBright else WetimeColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 48.dp else 0.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderAppBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(46.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(15.dp),
                ambientColor = WetimeColors.PinkGlow.copy(alpha = 0.55f),
                spotColor = WetimeColors.PurpleAura.copy(alpha = 0.55f)
            )
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFF59AD), Color(0xFFB347F5), Color(0xFF7C3AED))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                ),
                shape = RoundedCornerShape(15.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = "Wetime",
            tint = Color.White,
            modifier = Modifier.size(27.dp)
        )
    }
}
