package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.CollectibleItem
import com.example.domain.ItemCategory
import com.example.domain.ItemRarity

@Composable
fun CollectibleItemThumbnail(
    item: CollectibleItem,
    isLocked: Boolean,
    modifier: Modifier = Modifier
) {
    val silhouetteColor = Color(0xFF232C38)
    val isHighRarity = !isLocked && (item.rarity == ItemRarity.EPIC || item.rarity == ItemRarity.LEGENDARY)
    val shimmer = if (isHighRarity) {
        val transition = rememberInfiniteTransition(label = "thumb_${item.id}")
        val pulse by transition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "thumb_shimmer"
        )
        pulse
    } else {
        0.90f
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val u = minOf(w, h) * 0.42f

            fun col(c: Color): Color = if (isLocked) silhouetteColor else c

            if (isHighRarity && item.category != ItemCategory.BACKGROUND) {
                val aura = if (item.rarity == ItemRarity.LEGENDARY) Color(0xFFFFD166) else Color(0xFF9D4EDD)
                drawCircle(
                    brush = Brush.radialGradient(listOf(aura.copy(alpha = 0.24f * shimmer), Color.Transparent), Offset(cx, cy), u * 1.15f),
                    radius = u * 1.15f,
                    center = Offset(cx, cy)
                )
            }

            when (item.category) {
                ItemCategory.BACKGROUND -> {
                    val colors = if (isLocked) {
                        listOf(Color(0xFF252D38), Color(0xFF192028))
                    } else {
                        when (item.id) {
                            "bg_cozy_forest" -> listOf(Color(0xFFD6F0E0), Color(0xFF52B788))
                            "bg_spring_garden" -> listOf(Color(0xFFD6F1FF), Color(0xFF72C574))
                            "bg_starry_garden" -> listOf(Color(0xFF0E1B38), Color(0xFF214A6B))
                            "bg_sunset_beach" -> listOf(Color(0xFFFF7A59), Color(0xFF234D6E))
                            "bg_library_nook" -> listOf(Color(0xFF6D4532), Color(0xFF2C1812))
                            "bg_starry_crescent_night" -> listOf(Color(0xFF091128), Color(0xFF2F4574))
                            "bg_aurora_snow" -> listOf(Color(0xFF0A1931), Color(0xFF64DFDF))
                            "bg_autumn_golden_forest" -> listOf(Color(0xFFE09F67), Color(0xFFA8541A))
                            "bg_lantern_treehouse" -> listOf(Color(0xFF15382C), Color(0xFF582F0E))
                            "bg_cloud_castle" -> listOf(Color(0xFFFCD5CE), Color(0xFFB5E2FA))
                            "bg_memory_galaxy" -> listOf(Color(0xFF140729), Color(0xFF7209B7))
                            else -> listOf(Color(0xFF212D47), Color(0xFF7B4724))
                        }
                    }
                    drawRoundRect(
                        brush = Brush.verticalGradient(colors),
                        topLeft = Offset(w * 0.10f, h * 0.14f),
                        size = Size(w * 0.80f, h * 0.72f),
                        cornerRadius = CornerRadius(u * 0.30f, u * 0.30f)
                    )
                    if (!isLocked) {
                        when (item.id) {
                            "bg_cozy_forest" -> {
                                drawOval(Color(0xFF4E9150), Offset(w * 0.12f, cy + u * 0.20f), Size(w * 0.76f, u * 0.45f))
                                drawRoundRect(Color(0xFF7F4F24), Offset(cx - u * 0.45f, cy - u * 0.10f), Size(u * 0.44f, u * 0.38f), CornerRadius(u * 0.05f, u * 0.05f))
                                drawCircle(Color(0xFFFFE58F), u * 0.14f, Offset(cx + u * 0.40f, cy - u * 0.25f))
                            }
                            "bg_spring_garden" -> {
                                drawCircle(Color(0xFFFF9EC2), radius = u * 0.20f, center = Offset(cx - u * 0.30f, cy))
                                drawCircle(Color.White, radius = u * 0.08f, center = Offset(cx - u * 0.30f, cy))
                                drawOval(Color(0xFF68B669), Offset(w * 0.10f, cy + u * 0.24f), Size(w * 0.80f, u * 0.38f))
                            }
                            "bg_sunset_beach" -> {
                                drawCircle(Color(0xFFFFE590), radius = u * 0.30f, center = Offset(cx, cy - u * 0.08f))
                                drawRect(Color(0xFF2B6F8A), Offset(w * 0.12f, cy + u * 0.14f), Size(w * 0.76f, u * 0.22f))
                                drawRoundRect(Color(0xFFF3D289), Offset(w * 0.12f, cy + u * 0.34f), Size(w * 0.76f, u * 0.24f), CornerRadius(u * 0.1f, u * 0.1f))
                            }
                            "bg_library_nook" -> {
                                drawRoundRect(Color(0xFF5D3A28), Offset(cx - u * 0.56f, cy - u * 0.44f), Size(u * 0.45f, u * 0.82f), CornerRadius(u * 0.06f, u * 0.06f))
                                drawCircle(Color(0xFFFF9E00), radius = u * 0.26f, center = Offset(cx + u * 0.30f, cy + u * 0.10f))
                                drawCircle(Color(0xFFFFEA8A), radius = u * 0.12f, center = Offset(cx + u * 0.30f, cy + u * 0.12f))
                            }
                            "bg_starry_crescent_night" -> {
                                drawCircle(Color(0xFFFFDC73), radius = u * 0.30f, center = Offset(cx, cy))
                                drawCircle(Color(0xFF0E1834), radius = u * 0.25f, center = Offset(cx + u * 0.12f, cy - u * 0.08f))
                                drawStarDot(Offset(cx - u * 0.38f, cy - u * 0.22f), u * 0.18f, Color.White)
                            }
                            "bg_aurora_snow" -> {
                                drawOval(Color(0xFF80FFDB).copy(alpha = 0.65f), Offset(cx - u * 0.65f, cy - u * 0.45f), Size(u * 1.30f, u * 0.38f))
                                drawOval(Color(0xFFF6FCFA), Offset(w * 0.12f, cy + u * 0.24f), Size(w * 0.76f, u * 0.38f))
                            }
                            "bg_autumn_golden_forest" -> {
                                drawCircle(Color(0xFFE76F51), radius = u * 0.28f, center = Offset(cx - u * 0.18f, cy - u * 0.05f))
                                drawCircle(Color(0xFFE9C46A), radius = u * 0.24f, center = Offset(cx + u * 0.22f, cy + u * 0.06f))
                            }
                            "bg_lantern_treehouse" -> {
                                drawRoundRect(Color(0xFF7F4F24), Offset(cx - u * 0.34f, cy - u * 0.12f), Size(u * 0.68f, u * 0.44f), CornerRadius(u * 0.1f, u * 0.1f))
                                drawCircle(Color(0xFFFFE58F), radius = u * 0.18f, center = Offset(cx + u * 0.24f, cy - u * 0.28f))
                            }
                            "bg_cloud_castle" -> {
                                drawRoundRect(Color(0xFFB5E2FA), Offset(cx - u * 0.18f, cy - u * 0.42f), Size(u * 0.36f, u * 0.56f), CornerRadius(u * 0.06f, u * 0.06f))
                                drawCircle(Color.White, radius = u * 0.26f, center = Offset(cx - u * 0.20f, cy + u * 0.20f))
                                drawCircle(Color.White, radius = u * 0.28f, center = Offset(cx + u * 0.18f, cy + u * 0.20f))
                            }
                            "bg_memory_galaxy" -> {
                                drawCircle(Color(0xFFFF9F1C), radius = u * 0.22f, center = Offset(cx + u * 0.25f, cy - u * 0.12f))
                                drawStarDot(Offset(cx - u * 0.25f, cy + u * 0.05f), u * 0.28f, Color(0xFFFFD166).copy(alpha = shimmer))
                            }
                            else -> {
                                drawStarDot(Offset(cx, cy - u * 0.06f), u * 0.40f, Color(0xFFFFD166).copy(alpha = 0.85f))
                            }
                        }
                    }
                }
                ItemCategory.HAT -> {
                    when (item.id) {
                        "hat_paper_boat" -> {
                            val boat = Path().apply {
                                moveTo(cx - u * 0.92f, cy + u * 0.35f)
                                lineTo(cx + u * 0.92f, cy + u * 0.35f)
                                lineTo(cx + u * 0.58f, cy - u * 0.16f)
                                lineTo(cx, cy - u * 0.58f)
                                lineTo(cx - u * 0.58f, cy - u * 0.16f)
                                close()
                            }
                            drawPath(boat, col(Color(0xFFFFFBF2)))
                            drawPath(boat, col(Color(0xFF284B63)), style = Stroke(width = u * 0.09f))
                        }
                        "hat_chef" -> {
                            drawRoundRect(col(Color(0xFFECEFF1)), Offset(cx - u * 0.62f, cy + u * 0.15f), Size(u * 1.24f, u * 0.28f), CornerRadius(u * 0.08f, u * 0.08f))
                            drawCircle(col(Color.White), radius = u * 0.40f, center = Offset(cx - u * 0.34f, cy - u * 0.14f))
                            drawCircle(col(Color.White), radius = u * 0.44f, center = Offset(cx, cy - u * 0.28f))
                            drawCircle(col(Color.White), radius = u * 0.40f, center = Offset(cx + u * 0.34f, cy - u * 0.14f))
                            drawRoundRect(col(Color(0xFFB0BEC5)), Offset(cx - u * 0.62f, cy + u * 0.15f), Size(u * 1.24f, u * 0.28f), CornerRadius(u * 0.08f, u * 0.08f), style = Stroke(width = u * 0.07f))
                        }
                        "hat_pom_beanie" -> {
                            drawRoundRect(col(Color(0xFFE76F51)), Offset(cx - u * 0.68f, cy - u * 0.18f), Size(u * 1.36f, u * 0.68f), CornerRadius(u * 0.40f, u * 0.40f))
                            drawRoundRect(col(Color(0xFF264653)), Offset(cx - u * 0.72f, cy + u * 0.25f), Size(u * 1.44f, u * 0.24f), CornerRadius(u * 0.08f, u * 0.08f))
                            drawCircle(col(Color(0xFFF4A261)), radius = u * 0.22f, center = Offset(cx, cy - u * 0.36f))
                        }
                        "hat_straw_summer" -> {
                            drawOval(col(Color(0xFFE9C46A)), Offset(cx - u * 0.92f, cy + u * 0.18f), Size(u * 1.84f, u * 0.30f))
                            drawRoundRect(col(Color(0xFFF1D483)), Offset(cx - u * 0.50f, cy - u * 0.32f), Size(u * 1.00f, u * 0.56f), CornerRadius(u * 0.18f, u * 0.18f))
                            drawRoundRect(col(Color(0xFFE63946)), Offset(cx - u * 0.52f, cy + u * 0.08f), Size(u * 1.04f, u * 0.15f), CornerRadius(u * 0.04f, u * 0.04f))
                        }
                        "hat_wizard_star" -> {
                            drawOval(col(Color(0xFF1D3557)), Offset(cx - u * 0.90f, cy + u * 0.22f), Size(u * 1.80f, u * 0.32f))
                            val cone = Path().apply {
                                moveTo(cx - u * 0.56f, cy + u * 0.32f)
                                lineTo(cx, cy - u * 0.80f)
                                lineTo(cx + u * 0.56f, cy + u * 0.32f)
                                close()
                            }
                            drawPath(cone, col(Color(0xFF3E6BA8)))
                            if (!isLocked) {
                                drawStarDot(Offset(cx, cy - u * 0.10f), u * 0.22f, Color(0xFFFFE07D))
                            }
                        }
                        "hat_wizard_purple_stars" -> {
                            drawOval(col(Color(0xFF4A1078)), Offset(cx - u * 0.94f, cy + u * 0.22f), Size(u * 1.88f, u * 0.34f))
                            val bentCone = Path().apply {
                                moveTo(cx - u * 0.58f, cy + u * 0.32f)
                                cubicTo(cx - u * 0.32f, cy - u * 0.20f, cx, cy - u * 0.72f, cx + u * 0.42f, cy - u * 0.82f)
                                cubicTo(cx + u * 0.22f, cy - u * 0.44f, cx + u * 0.42f, cy - u * 0.05f, cx + u * 0.58f, cy + u * 0.32f)
                                close()
                            }
                            drawPath(bentCone, col(Color(0xFF8A2BE2)))
                            if (!isLocked) {
                                drawStarDot(Offset(cx - u * 0.02f, cy - u * 0.14f), u * 0.22f, Color(0xFFFFE07D))
                                drawStarDot(Offset(cx - u * 0.26f, cy + u * 0.12f), u * 0.13f, Color(0xFFFFE07D))
                                drawStarDot(Offset(cx + u * 0.22f, cy - u * 0.42f), u * 0.14f, Color.White)
                            }
                        }
                        "hat_flower_crown" -> {
                            drawOval(col(Color(0xFF2D6A4F)), Offset(cx - u * 0.82f, cy - u * 0.15f), Size(u * 1.64f, u * 0.48f), style = Stroke(width = u * 0.12f))
                            if (!isLocked) {
                                drawCircle(Color(0xFFFFB4D6), radius = u * 0.17f, center = Offset(cx - u * 0.52f, cy))
                                drawCircle(Color(0xFFFFD166), radius = u * 0.17f, center = Offset(cx, cy - u * 0.15f))
                                drawCircle(Color(0xFF80ED99), radius = u * 0.17f, center = Offset(cx + u * 0.52f, cy))
                            }
                        }
                        "hat_aviator_cap" -> {
                            drawRoundRect(col(Color(0xFF5C3A21)), Offset(cx - u * 0.68f, cy - u * 0.28f), Size(u * 1.36f, u * 0.76f), CornerRadius(u * 0.34f, u * 0.34f))
                            drawRoundRect(col(Color(0xFF90E0EF)), Offset(cx - u * 0.48f, cy - u * 0.05f), Size(u * 0.96f, u * 0.24f), CornerRadius(u * 0.08f, u * 0.08f))
                            drawCircle(col(Color(0xFF8D6E63)), radius = u * 0.15f, center = Offset(cx - u * 0.62f, cy + u * 0.34f))
                            drawCircle(col(Color(0xFF8D6E63)), radius = u * 0.15f, center = Offset(cx + u * 0.62f, cy + u * 0.34f))
                        }
                        "hat_astronaut" -> {
                            drawLine(col(Color(0xFF94A3B8)), Offset(cx, cy - u * 0.72f), Offset(cx, cy - u * 0.94f), strokeWidth = u * 0.08f, cap = StrokeCap.Round)
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.12f, center = Offset(cx, cy - u * 0.96f))
                            drawCircle(col(Color(0xFF90E0EF)).copy(alpha = 0.42f), radius = u * 0.72f, center = Offset(cx, cy + u * 0.06f))
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.72f, center = Offset(cx, cy + u * 0.06f), style = Stroke(width = u * 0.13f))
                        }
                        "hat_tiny_golden_crown" -> {
                            val crown = Path().apply {
                                moveTo(cx - u * 0.55f, cy + u * 0.35f)
                                lineTo(cx - u * 0.60f, cy - u * 0.20f)
                                lineTo(cx - u * 0.20f, cy + u * 0.05f)
                                lineTo(cx, cy - u * 0.38f)
                                lineTo(cx + u * 0.20f, cy + u * 0.05f)
                                lineTo(cx + u * 0.60f, cy - u * 0.20f)
                                lineTo(cx + u * 0.55f, cy + u * 0.35f)
                                close()
                            }
                            drawPath(crown, col(Color(0xFFFFD166)))
                            drawPath(crown, col(Color(0xFF9E6408)), style = Stroke(width = u * 0.08f, join = StrokeJoin.Round))
                            if (!isLocked) {
                                drawCircle(Color(0xFFE63946), radius = u * 0.09f, center = Offset(cx, cy + u * 0.15f))
                                drawStarDot(Offset(cx, cy - u * 0.46f), u * 0.14f, Color.White.copy(alpha = shimmer))
                            }
                        }
                        "hat_graduation_cap" -> {
                            val mortarboard = Path().apply {
                                moveTo(cx, cy - u * 0.55f)
                                lineTo(cx + u * 0.85f, cy - u * 0.15f)
                                lineTo(cx, cy + u * 0.25f)
                                lineTo(cx - u * 0.85f, cy - u * 0.15f)
                                close()
                            }
                            drawRoundRect(col(Color(0xFF0F172A)), Offset(cx - u * 0.40f, cy + u * 0.10f), Size(u * 0.80f, u * 0.34f), CornerRadius(u * 0.08f, u * 0.08f))
                            drawPath(mortarboard, col(Color(0xFF1E293B)))
                            drawLine(col(Color(0xFFFFD166)), Offset(cx, cy - u * 0.15f), Offset(cx + u * 0.65f, cy + u * 0.26f), strokeWidth = u * 0.09f)
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.10f, center = Offset(cx + u * 0.65f, cy + u * 0.26f))
                        }
                        "hat_streak_7" -> {
                            drawRoundRect(col(Color(0xFFE63946)), Offset(cx - u * 0.76f, cy - u * 0.14f), Size(u * 1.52f, u * 0.52f), CornerRadius(u * 0.18f, u * 0.18f))
                            if (!isLocked) {
                                drawStarDot(Offset(cx, cy - u * 0.34f), u * 0.30f, Color(0xFFFFBE0B))
                            }
                        }
                        else -> {
                            val shape = Path().apply {
                                moveTo(cx - u * 0.86f, cy + u * 0.44f)
                                lineTo(cx - u * 0.44f, cy - u * 0.62f)
                                lineTo(cx, cy - u * 0.26f)
                                lineTo(cx + u * 0.44f, cy - u * 0.62f)
                                lineTo(cx + u * 0.86f, cy + u * 0.44f)
                                close()
                            }
                            drawPath(shape, col(Color(0xFFFFD166)))
                            drawPath(shape, col(Color(0xFF9E6408)), style = Stroke(width = u * 0.10f, join = StrokeJoin.Round))
                            if (!isLocked) {
                                drawCircle(Color(0xFFD90429), radius = u * 0.12f, center = Offset(cx, cy + u * 0.14f))
                                drawStarDot(Offset(cx, cy - u * 0.64f), u * 0.18f, Color(0xFFFFF3B0).copy(alpha = shimmer))
                            }
                        }
                    }
                }
                ItemCategory.GLASSES -> {
                    when (item.id) {
                        "glasses_gold_round" -> {
                            val frameColor = col(Color(0xFFFFD166))
                            drawCircle(frameColor, radius = u * 0.40f, center = Offset(cx - u * 0.50f, cy), style = Stroke(width = u * 0.09f))
                            drawCircle(frameColor, radius = u * 0.40f, center = Offset(cx + u * 0.50f, cy), style = Stroke(width = u * 0.09f))
                            drawLine(frameColor, Offset(cx - u * 0.10f, cy), Offset(cx + u * 0.10f, cy), strokeWidth = u * 0.08f)
                        }
                        "glasses_round_scholar" -> {
                            val frameColor = col(Color(0xFF5C3A21))
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.15f))
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.15f))
                            drawLine(frameColor, Offset(cx - u * 0.10f, cy), Offset(cx + u * 0.10f, cy), strokeWidth = u * 0.12f)
                        }
                        "glasses_heart_pink" -> {
                            val heartFrame = col(Color(0xFFFF4D8D))
                            val heartFill = col(Color(0xFFFF9EC2)).copy(alpha = 0.55f)
                            val r = u * 0.42f
                            listOf(-1f, 1f).forEach { dir ->
                                val lx = cx + dir * u * 0.50f
                                val heart = Path().apply {
                                    moveTo(lx, cy + r * 0.85f)
                                    cubicTo(lx - r * 1.32f, cy + r * 0.08f, lx - r * 1.12f, cy - r * 0.90f, lx, cy - r * 0.30f)
                                    cubicTo(lx + r * 1.12f, cy - r * 0.90f, lx + r * 1.32f, cy + r * 0.08f, lx, cy + r * 0.85f)
                                    close()
                                }
                                drawPath(heart, heartFill)
                                drawPath(heart, heartFrame, style = Stroke(width = u * 0.11f, join = StrokeJoin.Round))
                            }
                            drawLine(heartFrame, Offset(cx - u * 0.14f, cy - u * 0.06f), Offset(cx + u * 0.14f, cy - u * 0.06f), strokeWidth = u * 0.09f)
                        }
                        "glasses_cool_shades" -> {
                            val shadeColor = col(Color(0xFF0F172A))
                            drawRoundRect(shadeColor, Offset(cx - u * 0.92f, cy - u * 0.28f), Size(u * 0.78f, u * 0.54f), CornerRadius(u * 0.12f, u * 0.12f))
                            drawRoundRect(shadeColor, Offset(cx + u * 0.14f, cy - u * 0.28f), Size(u * 0.78f, u * 0.54f), CornerRadius(u * 0.12f, u * 0.12f))
                            drawLine(col(Color(0xFFFFD166)), Offset(cx - u * 0.14f, cy - u * 0.10f), Offset(cx + u * 0.14f, cy - u * 0.10f), strokeWidth = u * 0.12f)
                        }
                        "glasses_scientist_goggles" -> {
                            val brassColor = col(Color(0xFFC67D28))
                            drawCircle(brassColor, radius = u * 0.44f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.16f))
                            drawCircle(brassColor, radius = u * 0.44f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.16f))
                            drawLine(brassColor, Offset(cx - u * 0.08f, cy), Offset(cx + u * 0.08f, cy), strokeWidth = u * 0.13f)
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.22f, center = Offset(cx + u * 0.52f, cy))
                        }
                        else -> {
                            // Legendary glasses_cosmic_monocle
                            drawCircle(col(Color(0xFF90E0EF)).copy(alpha = 0.45f), radius = u * 0.50f, center = Offset(cx - u * 0.10f, cy - u * 0.08f))
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.52f, center = Offset(cx - u * 0.10f, cy - u * 0.08f), style = Stroke(width = u * 0.13f))
                            drawLine(col(Color(0xFFFFD166)), Offset(cx + u * 0.40f, cy + u * 0.04f), Offset(cx + u * 0.62f, cy + u * 0.68f), strokeWidth = u * 0.08f, cap = StrokeCap.Round)
                            if (!isLocked) {
                                drawStarDot(Offset(cx + u * 0.62f, cy + u * 0.72f), u * 0.16f, Color(0xFFFFE588).copy(alpha = shimmer))
                            }
                        }
                    }
                }
                ItemCategory.CAPE -> {
                    val capeColor = when (item.id) {
                        "cape_leaf_green" -> col(Color(0xFF2D6A4F))
                        "cape_classic_red" -> col(Color(0xFFE63946))
                        "cape_midnight_blue" -> col(Color(0xFF1D3557))
                        "cape_starry_night" -> col(Color(0xFF0F172A))
                        "cape_streak_30" -> col(Color(0xFFFF5400))
                        "cape_royal_purple" -> col(Color(0xFF6A0DAD))
                        "cape_rainbow_shimmer" -> col(Color(0xFFFF85A1))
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
                    if (!isLocked) {
                        when (item.id) {
                            "cape_classic_red" -> drawCircle(Color(0xFFFFD166), radius = u * 0.14f, center = Offset(cx, cy - u * 0.54f))
                            "cape_starry_night" -> {
                                drawStarDot(Offset(cx - u * 0.30f, cy + u * 0.10f), u * 0.16f, Color.White)
                                drawStarDot(Offset(cx + u * 0.30f, cy - u * 0.10f), u * 0.14f, Color(0xFFFFE07D))
                            }
                            "cape_streak_30" -> {
                                drawCircle(Color(0xFFFFD166), radius = u * 0.18f, center = Offset(cx, cy - u * 0.50f))
                                drawStarDot(Offset(cx, cy + u * 0.25f), u * 0.22f, Color(0xFFFFE588).copy(alpha = shimmer))
                            }
                            "cape_royal_purple" -> {
                                drawRoundRect(Color.White, Offset(cx - u * 0.60f, cy - u * 0.78f), Size(u * 1.20f, u * 0.22f), CornerRadius(u * 0.10f, u * 0.10f))
                                drawCircle(Color(0xFFD90429), radius = u * 0.12f, center = Offset(cx, cy - u * 0.52f))
                            }
                            "cape_rainbow_shimmer" -> {
                                drawLine(Color(0xFFFFD166), Offset(cx - u * 0.42f, cy - u * 0.10f), Offset(cx + u * 0.42f, cy - u * 0.10f), strokeWidth = u * 0.12f)
                                drawLine(Color(0xFF4CC9F0), Offset(cx - u * 0.52f, cy + u * 0.22f), Offset(cx + u * 0.52f, cy + u * 0.22f), strokeWidth = u * 0.12f)
                            }
                            "cape_nebula_royal" -> {
                                drawStarDot(Offset(cx - u * 0.24f, cy - u * 0.10f), u * 0.18f, Color(0xFFFFE599).copy(alpha = shimmer))
                                drawStarDot(Offset(cx + u * 0.26f, cy + u * 0.24f), u * 0.16f, Color(0xFF90E0EF).copy(alpha = shimmer))
                            }
                        }
                    }
                }
                ItemCategory.ACCESSORY -> {
                    when (item.id) {
                        "acc_red_bowtie_simple" -> {
                            drawCircle(col(Color(0xFFE63946)), radius = u * 0.40f, center = Offset(cx - u * 0.42f, cy))
                            drawCircle(col(Color(0xFFE63946)), radius = u * 0.40f, center = Offset(cx + u * 0.42f, cy))
                            if (!isLocked) {
                                drawCircle(Color.White, radius = u * 0.08f, center = Offset(cx - u * 0.50f, cy - u * 0.12f))
                                drawCircle(Color.White, radius = u * 0.08f, center = Offset(cx + u * 0.50f, cy - u * 0.12f))
                            }
                            drawCircle(col(Color(0xFFC1121F)), radius = u * 0.18f, center = Offset(cx, cy))
                        }
                        "acc_red_bowtie" -> {
                            val left = Path().apply {
                                moveTo(cx, cy)
                                lineTo(cx - u * 0.84f, cy - u * 0.46f)
                                lineTo(cx - u * 0.84f, cy + u * 0.46f)
                                close()
                            }
                            val right = Path().apply {
                                moveTo(cx, cy)
                                lineTo(cx + u * 0.84f, cy - u * 0.46f)
                                lineTo(cx + u * 0.84f, cy + u * 0.46f)
                                close()
                            }
                            drawPath(left, col(Color(0xFF9B0622)))
                            drawPath(right, col(Color(0xFF9B0622)))
                            drawPath(left, col(Color(0xFFFFD166)), style = Stroke(width = u * 0.08f, join = StrokeJoin.Round))
                            drawPath(right, col(Color(0xFFFFD166)), style = Stroke(width = u * 0.08f, join = StrokeJoin.Round))
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.24f, center = Offset(cx, cy))
                            if (!isLocked) {
                                drawCircle(Color(0xFFFF4D6D), radius = u * 0.16f, center = Offset(cx, cy))
                                drawStarDot(Offset(cx + u * 0.62f, cy - u * 0.44f), u * 0.16f, Color(0xFFFFE599).copy(alpha = shimmer))
                            }
                        }
                        "acc_striped_wool_scarf" -> {
                            drawRoundRect(col(Color(0xFFE76F51)), Offset(cx - u * 0.78f, cy - u * 0.44f), Size(u * 1.56f, u * 0.44f), CornerRadius(u * 0.20f, u * 0.20f))
                            drawRoundRect(col(Color(0xFF264653)), Offset(cx - u * 0.30f, cy - u * 0.44f), Size(u * 0.24f, u * 0.44f), CornerRadius(u * 0.05f, u * 0.05f))
                            drawRoundRect(col(Color(0xFF264653)), Offset(cx + u * 0.20f, cy - u * 0.44f), Size(u * 0.24f, u * 0.44f), CornerRadius(u * 0.05f, u * 0.05f))
                            drawRoundRect(col(Color(0xFFF4A261)), Offset(cx + u * 0.15f, cy - u * 0.10f), Size(u * 0.40f, u * 0.86f), CornerRadius(u * 0.14f, u * 0.14f))
                        }
                        "acc_cozy_scarf" -> {
                            drawRoundRect(col(Color(0xFFF77F00)), Offset(cx - u * 0.80f, cy - u * 0.44f), Size(u * 1.60f, u * 0.46f), CornerRadius(u * 0.20f, u * 0.20f))
                            drawRoundRect(col(Color(0xFFD62828)), Offset(cx + u * 0.15f, cy - u * 0.10f), Size(u * 0.42f, u * 0.88f), CornerRadius(u * 0.15f, u * 0.15f))
                            if (!isLocked) {
                                drawOval(Color(0xFFFFE07D), Offset(cx - u * 0.18f, cy - u * 0.32f), Size(u * 0.36f, u * 0.22f))
                            }
                        }
                        "acc_star_necklace" -> {
                            drawArc(col(Color(0xFFFFD166)), 20f, 140f, false, Offset(cx - u * 0.65f, cy - u * 0.65f), Size(u * 1.30f, u * 1.10f), style = Stroke(width = u * 0.10f))
                            drawStarDot(Offset(cx, cy + u * 0.25f), u * 0.38f, col(Color(0xFFFFB703)))
                        }
                        "acc_glowing_halo" -> {
                            drawOval(col(Color(0xFFFFD166)), Offset(cx - u * 0.80f, cy - u * 0.25f), Size(u * 1.60f, u * 0.50f), style = Stroke(width = u * 0.16f))
                            if (!isLocked) {
                                drawStarDot(Offset(cx - u * 0.50f, cy - u * 0.25f), u * 0.18f, Color(0xFFFFF3B0).copy(alpha = shimmer))
                                drawStarDot(Offset(cx + u * 0.50f, cy - u * 0.25f), u * 0.18f, Color(0xFFFFF3B0).copy(alpha = shimmer))
                            }
                        }
                        "acc_reviews_100" -> {
                            drawRoundRect(col(Color(0xFF1D3E5D)), Offset(cx - u * 0.45f, cy - u * 0.6f), Size(u * 0.9f, u * 1.2f), CornerRadius(u * 0.2f, u * 0.2f))
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.28f, center = Offset(cx, cy))
                        }
                        else -> {
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.72f, center = Offset(cx, cy), style = Stroke(width = u * 0.14f))
                            drawStarDot(Offset(cx, cy), u * 0.56f, col(Color(0xFFFFD166)))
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
