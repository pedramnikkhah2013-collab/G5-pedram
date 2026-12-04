package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.CollectibleItem
import com.example.domain.ItemCategory

@Composable
fun CollectibleItemThumbnail(
    item: CollectibleItem,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val silhouetteColor = Color(0xFF232C38)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val u = minOf(w, h) * 0.42f

            fun col(c: Color): Color = if (isLocked) silhouetteColor else c

            when (item.category) {
                ItemCategory.BACKGROUND -> {
                    val colors = if (isLocked) {
                        listOf(Color(0xFF252D38), Color(0xFF192028))
                    } else {
                        when (item.id) {
                            "bg_cozy_forest" -> listOf(Color(0xFFD8F3DC), Color(0xFF52B788))
                            "bg_starry_garden" -> listOf(Color(0xFF10203D), Color(0xFF285580))
                            "bg_aurora_snow" -> listOf(Color(0xFF1B4965), Color(0xFF72EFDD))
                            "bg_memory_galaxy" -> listOf(Color(0xFF240046), Color(0xFF7209B7))
                            else -> listOf(Color(0xFF2E3C5C), Color(0xFF8C512A))
                        }
                    }
                    drawRoundRect(
                        brush = Brush.verticalGradient(colors),
                        topLeft = Offset(w * 0.1f, h * 0.15f),
                        size = Size(w * 0.8f, h * 0.7f),
                        cornerRadius = CornerRadius(u * 0.3f, u * 0.3f)
                    )
                    if (!isLocked) {
                        drawStarDot(Offset(cx, cy), u * 0.45f, Color(0xFFFFD166).copy(alpha = 0.8f))
                    }
                }
                ItemCategory.HAT -> {
                    when (item.id) {
                        "hat_paper_boat" -> {
                            val boat = Path().apply {
                                moveTo(cx - u * 0.95f, cy + u * 0.35f)
                                lineTo(cx + u * 0.95f, cy + u * 0.35f)
                                lineTo(cx + u * 0.62f, cy - u * 0.16f)
                                lineTo(cx, cy - u * 0.62f)
                                lineTo(cx - u * 0.62f, cy - u * 0.16f)
                                close()
                            }
                            drawPath(boat, col(Color(0xFFFFFBF2)))
                            drawPath(boat, col(Color(0xFF284B63)), style = Stroke(width = u * 0.09f))
                        }
                        "hat_wizard_star" -> {
                            drawOval(col(Color(0xFF244068)), Offset(cx - u * 0.95f, cy + u * 0.22f), Size(u * 1.90f, u * 0.36f))
                            val cone = Path().apply {
                                moveTo(cx - u * 0.60f, cy + u * 0.34f)
                                lineTo(cx + u * 0.12f, cy - u * 0.85f)
                                lineTo(cx + u * 0.60f, cy + u * 0.34f)
                                close()
                            }
                            drawPath(cone, col(Color(0xFF3E6BA8)))
                            if (!isLocked) {
                                drawStarDot(Offset(cx, cy - u * 0.12f), u * 0.24f, Color(0xFFFFE07D))
                            }
                        }
                        "hat_astronaut" -> {
                            drawCircle(col(Color(0xFF90E0EF)).copy(alpha = 0.45f), radius = u * 0.78f, center = Offset(cx, cy))
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.78f, center = Offset(cx, cy), style = Stroke(width = u * 0.14f))
                        }
                        "hat_streak_7" -> {
                            drawRoundRect(col(Color(0xFFE63946)), Offset(cx - u * 0.78f, cy - u * 0.16f), Size(u * 1.56f, u * 0.56f), CornerRadius(u * 0.20f, u * 0.20f))
                            if (!isLocked) {
                                drawStarDot(Offset(cx, cy - u * 0.36f), u * 0.30f, Color(0xFFFFBE0B))
                            }
                        }
                        else -> {
                            val shape = Path().apply {
                                moveTo(cx - u * 0.9f, cy + u * 0.45f)
                                lineTo(cx - u * 0.45f, cy - u * 0.65f)
                                lineTo(cx, cy - u * 0.28f)
                                lineTo(cx + u * 0.45f, cy - u * 0.65f)
                                lineTo(cx + u * 0.9f, cy + u * 0.45f)
                                close()
                            }
                            drawPath(shape, col(Color(0xFFFFD166)))
                            drawPath(shape, col(Color(0xFFAD6D0B)), style = Stroke(width = u * 0.10f))
                        }
                    }
                }
                ItemCategory.GLASSES -> {
                    val frameColor = when (item.id) {
                        "glasses_round_scholar" -> col(Color(0xFF5C3A21))
                        "glasses_cool_shades" -> col(Color(0xFF141820))
                        "glasses_star_pop" -> col(Color(0xFFFFB703))
                        else -> col(Color(0xFF4CC9F0))
                    }
                    drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                    drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                    drawLine(frameColor, Offset(cx - u * 0.1f, cy), Offset(cx + u * 0.1f, cy), strokeWidth = u * 0.12f)
                }
                ItemCategory.CAPE -> {
                    val capeColor = when (item.id) {
                        "cape_leaf_green" -> col(Color(0xFF2D6A4F))
                        "cape_midnight_blue" -> col(Color(0xFF1D3557))
                        "cape_streak_30" -> col(Color(0xFFD62828))
                        else -> col(Color(0xFF560BAD))
                    }
                    val path = Path().apply {
                        moveTo(cx - u * 0.55f, cy - u * 0.72f)
                        lineTo(cx + u * 0.55f, cy - u * 0.72f)
                        lineTo(cx + u * 0.92f, cy + u * 0.78f)
                        lineTo(cx - u * 0.92f, cy + u * 0.78f)
                        close()
                    }
                    drawPath(path, capeColor)
                }
                ItemCategory.ACCESSORY -> {
                    when (item.id) {
                        "acc_red_bowtie" -> {
                            drawCircle(col(Color(0xFFD62828)), radius = u * 0.42f, center = Offset(cx - u * 0.42f, cy))
                            drawCircle(col(Color(0xFFD62828)), radius = u * 0.42f, center = Offset(cx + u * 0.42f, cy))
                            drawCircle(col(Color(0xFFFFB703)), radius = u * 0.22f, center = Offset(cx, cy))
                        }
                        "acc_cozy_scarf" -> {
                            drawRoundRect(col(Color(0xFFF77F00)), Offset(cx - u * 0.8f, cy - u * 0.45f), Size(u * 1.6f, u * 0.45f), CornerRadius(u * 0.2f, u * 0.2f))
                            drawRoundRect(col(Color(0xFFD62828)), Offset(cx + u * 0.15f, cy - u * 0.1f), Size(u * 0.42f, u * 0.9f), CornerRadius(u * 0.15f, u * 0.15f))
                        }
                        "acc_reviews_100" -> {
                            drawRoundRect(col(Color(0xFF1D3E5D)), Offset(cx - u * 0.45f, cy - u * 0.6f), Size(u * 0.9f, u * 1.2f), CornerRadius(u * 0.2f, u * 0.2f))
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.28f, center = Offset(cx, cy))
                        }
                        else -> {
                            drawStarDot(Offset(cx, cy), u * 0.85f, col(Color(0xFF4CC9F0)))
                        }
                    }
                }
            }
        }

        if (isLocked) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "قفل شده",
                tint = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}
