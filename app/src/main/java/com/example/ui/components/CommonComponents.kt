package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.ui.theme.LocalNoorColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalNoorColors.current.goldAccent
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val r = 7.dp.toPx()

        drawLine(
            color = color.copy(alpha = 0.35f),
            start = Offset(0f, cy),
            end = Offset(cx - r * 2f, cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = 0.35f),
            start = Offset(cx + r * 2f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )

        // Eight-pointed Islamic star (Rub el Hizb)
        val square1 = Path().apply {
            moveTo(cx - r, cy - r)
            lineTo(cx + r, cy - r)
            lineTo(cx + r, cy + r)
            lineTo(cx - r, cy + r)
            close()
        }
        val diag = r * 1.414f
        val square2 = Path().apply {
            moveTo(cx, cy - diag)
            lineTo(cx + diag, cy)
            lineTo(cx, cy + diag)
            lineTo(cx - diag, cy)
            close()
        }
        drawPath(square1, color = color.copy(alpha = 0.85f), style = Stroke(width = 1.3.dp.toPx()))
        drawPath(square2, color = color.copy(alpha = 0.85f), style = Stroke(width = 1.3.dp.toPx()))
        drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(cx, cy))
    }
}

@Composable
fun NoorTopControlsBar(
    title: String,
    language: AppLanguage,
    themeMode: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Subtle eight-point emblem badge
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, noorColors.goldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.size(36.dp)
            ) {
                Canvas(modifier = Modifier.padding(8.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rad = size.minDimension / 2f
                    for (i in 0 until 8) {
                        val angle = i * Math.PI / 4.0
                        drawLine(
                            color = noorColors.goldAccent,
                            start = Offset(cx, cy),
                            end = Offset(
                                cx + (rad * cos(angle)).toFloat(),
                                cy + (rad * sin(angle)).toFloat()
                            ),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Language pill toggle (AR / EN / FR)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(modifier = Modifier.padding(2.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == language
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectLanguage(lang) }
                                .testTag("lang_toggle_${lang.code}")
                        ) {
                            Text(
                                text = lang.code.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (noorColors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ShimmerLoadingCard(
    modifier: Modifier = Modifier,
    heightDp: Int = 96
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmerAlpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha))
    )
}
