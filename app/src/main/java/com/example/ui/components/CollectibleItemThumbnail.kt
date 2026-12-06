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
                            "bg_spring_garden" -> listOf(Color(0xFFE8F5E9), Color(0xFF81C784))
                            "bg_starry_garden" -> listOf(Color(0xFF10203D), Color(0xFF285580))
                            "bg_sunset_beach" -> listOf(Color(0xFFFF7043), Color(0xFF1D3557))
                            "bg_library_nook" -> listOf(Color(0xFF8D6E63), Color(0xFF3E2723))
                            "bg_starry_crescent_night" -> listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                            "bg_aurora_snow" -> listOf(Color(0xFF1B4965), Color(0xFF72EFDD))
                            "bg_autumn_golden_forest" -> listOf(Color(0xFFF4A261), Color(0xFFE76F51))
                            "bg_lantern_treehouse" -> listOf(Color(0xFF2D6A4F), Color(0xFFD4A373))
                            "bg_cloud_castle" -> listOf(Color(0xFFFDE2E4), Color(0xFFB5E2FA))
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
                        when (item.id) {
                            "bg_spring_garden" -> {
                                drawCircle(Color(0xFFFFB4D6), radius = u * 0.22f, center = Offset(cx - u * 0.32f, cy))
                                drawCircle(Color.White, radius = u * 0.08f, center = Offset(cx - u * 0.32f, cy))
                                drawCircle(Color(0xFF81C784), radius = u * 0.26f, center = Offset(cx + u * 0.28f, cy + u * 0.20f))
                            }
                            "bg_sunset_beach" -> {
                                drawCircle(Color(0xFFFFD166), radius = u * 0.32f, center = Offset(cx, cy - u * 0.10f))
                                drawRoundRect(
                                    color = Color(0xFF2A9D8F),
                                    topLeft = Offset(w * 0.15f, cy + u * 0.15f),
                                    size = Size(w * 0.7f, u * 0.25f),
                                    cornerRadius = CornerRadius(u * 0.1f, u * 0.1f)
                                )
                            }
                            "bg_library_nook" -> {
                                drawRoundRect(
                                    color = Color(0xFFFFB703),
                                    topLeft = Offset(cx - u * 0.35f, cy - u * 0.35f),
                                    size = Size(u * 0.70f, u * 0.70f),
                                    cornerRadius = CornerRadius(u * 0.15f, u * 0.15f)
                                )
                                drawCircle(Color(0xFFE76F51), radius = u * 0.18f, center = Offset(cx, cy))
                            }
                            "bg_starry_crescent_night" -> {
                                drawCircle(Color(0xFFFFD166), radius = u * 0.32f, center = Offset(cx, cy))
                                drawCircle(Color(0xFF0F172A), radius = u * 0.28f, center = Offset(cx + u * 0.12f, cy - u * 0.08f))
                                drawStarDot(Offset(cx - u * 0.35f, cy - u * 0.20f), u * 0.18f, Color.White)
                            }
                            "bg_autumn_golden_forest" -> {
                                drawCircle(Color(0xFFE76F51), radius = u * 0.28f, center = Offset(cx, cy))
                                drawStarDot(Offset(cx + u * 0.30f, cy - u * 0.20f), u * 0.20f, Color(0xFFFFD166))
                            }
                            "bg_lantern_treehouse" -> {
                                drawRoundRect(
                                    color = Color(0xFF6B4226),
                                    topLeft = Offset(cx - u * 0.30f, cy - u * 0.20f),
                                    size = Size(u * 0.60f, u * 0.50f),
                                    cornerRadius = CornerRadius(u * 0.1f, u * 0.1f)
                                )
                                drawCircle(Color(0xFFFFE07D), radius = u * 0.18f, center = Offset(cx, cy - u * 0.30f))
                            }
                            "bg_cloud_castle" -> {
                                drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = u * 0.26f, center = Offset(cx - u * 0.20f, cy + u * 0.10f))
                                drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = u * 0.30f, center = Offset(cx + u * 0.15f, cy + u * 0.10f))
                                drawRoundRect(
                                    color = Color(0xFFFFD166),
                                    topLeft = Offset(cx - u * 0.12f, cy - u * 0.35f),
                                    size = Size(u * 0.24f, u * 0.45f),
                                    cornerRadius = CornerRadius(u * 0.06f, u * 0.06f)
                                )
                            }
                            else -> {
                                drawStarDot(Offset(cx, cy), u * 0.45f, Color(0xFFFFD166).copy(alpha = 0.8f))
                            }
                        }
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
                        "hat_chef" -> {
                            drawRoundRect(
                                col(Color(0xFFECEFF1)),
                                Offset(cx - u * 0.65f, cy + u * 0.15f),
                                Size(u * 1.30f, u * 0.30f),
                                CornerRadius(u * 0.08f, u * 0.08f)
                            )
                            drawCircle(col(Color.White), radius = u * 0.42f, center = Offset(cx - u * 0.36f, cy - u * 0.15f))
                            drawCircle(col(Color.White), radius = u * 0.46f, center = Offset(cx, cy - u * 0.30f))
                            drawCircle(col(Color.White), radius = u * 0.42f, center = Offset(cx + u * 0.36f, cy - u * 0.15f))
                            drawRoundRect(
                                col(Color(0xFFB0BEC5)),
                                Offset(cx - u * 0.65f, cy + u * 0.15f),
                                Size(u * 1.30f, u * 0.30f),
                                CornerRadius(u * 0.08f, u * 0.08f),
                                style = Stroke(width = u * 0.08f)
                            )
                        }
                        "hat_pom_beanie" -> {
                            drawRoundRect(
                                col(Color(0xFFE76F51)),
                                Offset(cx - u * 0.70f, cy - u * 0.20f),
                                Size(u * 1.40f, u * 0.70f),
                                CornerRadius(u * 0.40f, u * 0.40f)
                            )
                            drawRoundRect(
                                col(Color(0xFF264653)),
                                Offset(cx - u * 0.75f, cy + u * 0.25f),
                                Size(u * 1.50f, u * 0.25f),
                                CornerRadius(u * 0.08f, u * 0.08f)
                            )
                            drawCircle(col(Color(0xFFF4A261)), radius = u * 0.24f, center = Offset(cx, cy - u * 0.38f))
                        }
                        "hat_straw_summer" -> {
                            drawOval(col(Color(0xFFE9C46A)), Offset(cx - u * 0.95f, cy + u * 0.18f), Size(u * 1.90f, u * 0.32f))
                            drawRoundRect(
                                col(Color(0xFFE9C46A)),
                                Offset(cx - u * 0.52f, cy - u * 0.35f),
                                Size(u * 1.04f, u * 0.60f),
                                CornerRadius(u * 0.20f, u * 0.20f)
                            )
                            drawRoundRect(
                                col(Color(0xFFE63946)),
                                Offset(cx - u * 0.54f, cy + u * 0.08f),
                                Size(u * 1.08f, u * 0.16f),
                                CornerRadius(u * 0.04f, u * 0.04f)
                            )
                        }
                        "hat_wizard_star", "hat_wizard_purple_stars" -> {
                            val hatColor = if (item.id == "hat_wizard_purple_stars") Color(0xFF6A0DAD) else Color(0xFF244068)
                            drawOval(col(hatColor), Offset(cx - u * 0.95f, cy + u * 0.22f), Size(u * 1.90f, u * 0.36f))
                            val cone = Path().apply {
                                moveTo(cx - u * 0.60f, cy + u * 0.34f)
                                lineTo(cx + u * 0.12f, cy - u * 0.85f)
                                lineTo(cx + u * 0.60f, cy + u * 0.34f)
                                close()
                            }
                            drawPath(cone, col(if (item.id == "hat_wizard_purple_stars") Color(0xFF8A2BE2) else Color(0xFF3E6BA8)))
                            if (!isLocked) {
                                drawStarDot(Offset(cx, cy - u * 0.12f), u * 0.24f, Color(0xFFFFE07D))
                                if (item.id == "hat_wizard_purple_stars") {
                                    drawStarDot(Offset(cx - u * 0.24f, cy + u * 0.10f), u * 0.14f, Color(0xFFFFE07D))
                                    drawStarDot(Offset(cx + u * 0.20f, cy - u * 0.38f), u * 0.14f, Color(0xFFFFE07D))
                                }
                            }
                        }
                        "hat_flower_crown" -> {
                            drawOval(col(Color(0xFF2D6A4F)), Offset(cx - u * 0.85f, cy - u * 0.15f), Size(u * 1.70f, u * 0.50f), style = Stroke(width = u * 0.12f))
                            if (!isLocked) {
                                drawCircle(Color(0xFFFFB4D6), radius = u * 0.18f, center = Offset(cx - u * 0.55f, cy))
                                drawCircle(Color(0xFFFFD166), radius = u * 0.18f, center = Offset(cx, cy - u * 0.15f))
                                drawCircle(Color(0xFF80ED99), radius = u * 0.18f, center = Offset(cx + u * 0.55f, cy))
                            }
                        }
                        "hat_aviator_cap" -> {
                            drawRoundRect(
                                col(Color(0xFF5C3A21)),
                                Offset(cx - u * 0.70f, cy - u * 0.30f),
                                Size(u * 1.40f, u * 0.80f),
                                CornerRadius(u * 0.35f, u * 0.35f)
                            )
                            drawRoundRect(
                                col(Color(0xFF4CC9F0)),
                                Offset(cx - u * 0.50f, cy - u * 0.05f),
                                Size(u * 1.00f, u * 0.25f),
                                CornerRadius(u * 0.08f, u * 0.08f)
                            )
                            drawCircle(col(Color(0xFF8D6E63)), radius = u * 0.16f, center = Offset(cx - u * 0.65f, cy + u * 0.35f))
                            drawCircle(col(Color(0xFF8D6E63)), radius = u * 0.16f, center = Offset(cx + u * 0.65f, cy + u * 0.35f))
                        }
                        "hat_astronaut" -> {
                            drawCircle(col(Color(0xFF90E0EF)).copy(alpha = 0.45f), radius = u * 0.78f, center = Offset(cx, cy))
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.78f, center = Offset(cx, cy), style = Stroke(width = u * 0.14f))
                        }
                        "hat_tiny_golden_crown" -> {
                            val crown = Path().apply {
                                moveTo(cx - u * 0.55f, cy + u * 0.35f)
                                lineTo(cx - u * 0.60f, cy - u * 0.20f)
                                lineTo(cx - u * 0.20f, cy + u * 0.05f)
                                lineTo(cx, cy - u * 0.35f)
                                lineTo(cx + u * 0.20f, cy + u * 0.05f)
                                lineTo(cx + u * 0.60f, cy - u * 0.20f)
                                lineTo(cx + u * 0.55f, cy + u * 0.35f)
                                close()
                            }
                            drawPath(crown, col(Color(0xFFFFD166)))
                            drawPath(crown, col(Color(0xFFB8860B)), style = Stroke(width = u * 0.08f))
                            if (!isLocked) {
                                drawCircle(Color(0xFFE63946), radius = u * 0.08f, center = Offset(cx, cy + u * 0.15f))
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
                            drawPath(mortarboard, col(Color(0xFF1E293B)))
                            drawRoundRect(
                                col(Color(0xFF0F172A)),
                                Offset(cx - u * 0.40f, cy + u * 0.10f),
                                Size(u * 0.80f, u * 0.35f),
                                CornerRadius(u * 0.08f, u * 0.08f)
                            )
                            drawLine(
                                color = col(Color(0xFFFFD166)),
                                start = Offset(cx, cy - u * 0.15f),
                                end = Offset(cx + u * 0.65f, cy + u * 0.25f),
                                strokeWidth = u * 0.09f
                            )
                            drawCircle(col(Color(0xFFFFD166)), radius = u * 0.10f, center = Offset(cx + u * 0.65f, cy + u * 0.25f))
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
                    when (item.id) {
                        "glasses_gold_round" -> {
                            val frameColor = col(Color(0xFFFFD166))
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.12f))
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.12f))
                            drawLine(frameColor, Offset(cx - u * 0.1f, cy), Offset(cx + u * 0.1f, cy), strokeWidth = u * 0.10f)
                        }
                        "glasses_heart_pink" -> {
                            val heartColor = col(Color(0xFFFF69B4))
                            drawCircle(heartColor, radius = u * 0.38f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                            drawCircle(heartColor, radius = u * 0.38f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                            drawLine(heartColor, Offset(cx - u * 0.14f, cy), Offset(cx + u * 0.14f, cy), strokeWidth = u * 0.10f)
                        }
                        "glasses_scientist_goggles" -> {
                            val brassColor = col(Color(0xFFC67D28))
                            drawCircle(brassColor, radius = u * 0.44f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.18f))
                            drawCircle(brassColor, radius = u * 0.44f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.18f))
                            drawLine(brassColor, Offset(cx - u * 0.08f, cy), Offset(cx + u * 0.08f, cy), strokeWidth = u * 0.14f)
                            drawCircle(col(Color(0xFF4CC9F0)), radius = u * 0.22f, center = Offset(cx + u * 0.52f, cy))
                        }
                        "glasses_sparkle_stars", "glasses_star_pop" -> {
                            val starColor = col(Color(0xFFFFC300))
                            drawStarDot(Offset(cx - u * 0.52f, cy), u * 0.48f, starColor)
                            drawStarDot(Offset(cx + u * 0.52f, cy), u * 0.48f, starColor)
                            drawLine(starColor, Offset(cx - u * 0.15f, cy), Offset(cx + u * 0.15f, cy), strokeWidth = u * 0.12f)
                        }
                        else -> {
                            val frameColor = when (item.id) {
                                "glasses_round_scholar" -> col(Color(0xFF5C3A21))
                                "glasses_cool_shades" -> col(Color(0xFF141820))
                                else -> col(Color(0xFF4CC9F0))
                            }
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx - u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                            drawCircle(frameColor, radius = u * 0.42f, center = Offset(cx + u * 0.52f, cy), style = Stroke(width = u * 0.14f))
                            drawLine(frameColor, Offset(cx - u * 0.1f, cy), Offset(cx + u * 0.1f, cy), strokeWidth = u * 0.12f)
                        }
                    }
                }
                ItemCategory.CAPE -> {
                    val capeColor = when (item.id) {
                        "cape_leaf_green" -> col(Color(0xFF2D6A4F))
                        "cape_classic_red" -> col(Color(0xFFE63946))
                        "cape_midnight_blue" -> col(Color(0xFF1D3557))
                        "cape_starry_night" -> col(Color(0xFF0F172A))
                        "cape_streak_30" -> col(Color(0xFFD62828))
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
                            "cape_classic_red" -> {
                                drawCircle(Color(0xFFFFD166), radius = u * 0.14f, center = Offset(cx, cy - u * 0.55f))
                            }
                            "cape_starry_night" -> {
                                drawStarDot(Offset(cx - u * 0.30f, cy + u * 0.10f), u * 0.16f, Color.White)
                                drawStarDot(Offset(cx + u * 0.30f, cy - u * 0.10f), u * 0.14f, Color(0xFFFFE07D))
                                drawStarDot(Offset(cx, cy + u * 0.40f), u * 0.16f, Color.White)
                            }
                            "cape_royal_purple" -> {
                                drawRoundRect(
                                    Color.White,
                                    Offset(cx - u * 0.60f, cy - u * 0.78f),
                                    Size(u * 1.20f, u * 0.22f),
                                    CornerRadius(u * 0.10f, u * 0.10f)
                                )
                            }
                            "cape_rainbow_shimmer" -> {
                                drawLine(Color(0xFFFFD166), Offset(cx - u * 0.40f, cy - u * 0.10f), Offset(cx + u * 0.40f, cy - u * 0.10f), strokeWidth = u * 0.10f)
                                drawLine(Color(0xFF4CC9F0), Offset(cx - u * 0.50f, cy + u * 0.20f), Offset(cx + u * 0.50f, cy + u * 0.20f), strokeWidth = u * 0.10f)
                            }
                        }
                    }
                }
                ItemCategory.ACCESSORY -> {
                    when (item.id) {
                        "acc_red_bowtie", "acc_red_bowtie_simple" -> {
                            drawCircle(col(Color(0xFFD62828)), radius = u * 0.42f, center = Offset(cx - u * 0.42f, cy))
                            drawCircle(col(Color(0xFFD62828)), radius = u * 0.42f, center = Offset(cx + u * 0.42f, cy))
                            drawCircle(col(Color(0xFFFFB703)), radius = u * 0.22f, center = Offset(cx, cy))
                        }
                        "acc_striped_wool_scarf" -> {
                            drawRoundRect(col(Color(0xFFE76F51)), Offset(cx - u * 0.8f, cy - u * 0.45f), Size(u * 1.6f, u * 0.45f), CornerRadius(u * 0.2f, u * 0.2f))
                            drawRoundRect(col(Color(0xFF264653)), Offset(cx - u * 0.3f, cy - u * 0.45f), Size(u * 0.25f, u * 0.45f), CornerRadius(u * 0.05f, u * 0.05f))
                            drawRoundRect(col(Color(0xFF264653)), Offset(cx + u * 0.2f, cy - u * 0.45f), Size(u * 0.25f, u * 0.45f), CornerRadius(u * 0.05f, u * 0.05f))
                            drawRoundRect(col(Color(0xFFF4A261)), Offset(cx + u * 0.15f, cy - u * 0.1f), Size(u * 0.42f, u * 0.9f), CornerRadius(u * 0.15f, u * 0.15f))
                        }
                        "acc_cozy_scarf" -> {
                            drawRoundRect(col(Color(0xFFF77F00)), Offset(cx - u * 0.8f, cy - u * 0.45f), Size(u * 1.6f, u * 0.45f), CornerRadius(u * 0.2f, u * 0.2f))
                            drawRoundRect(col(Color(0xFFD62828)), Offset(cx + u * 0.15f, cy - u * 0.1f), Size(u * 0.42f, u * 0.9f), CornerRadius(u * 0.15f, u * 0.15f))
                        }
                        "acc_angel_wings" -> {
                            val wingColor = col(Color(0xFFE8F1F5))
                            drawCircle(wingColor, radius = u * 0.45f, center = Offset(cx - u * 0.45f, cy))
                            drawCircle(wingColor, radius = u * 0.45f, center = Offset(cx + u * 0.45f, cy))
                            drawCircle(col(Color.White), radius = u * 0.30f, center = Offset(cx - u * 0.42f, cy - u * 0.12f))
                            drawCircle(col(Color.White), radius = u * 0.30f, center = Offset(cx + u * 0.42f, cy - u * 0.12f))
                        }
                        "acc_star_necklace" -> {
                            drawArc(
                                col(Color(0xFFFFD166)),
                                startAngle = 20f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(cx - u * 0.65f, cy - u * 0.65f),
                                size = Size(u * 1.30f, u * 1.10f),
                                style = Stroke(width = u * 0.10f)
                            )
                            drawStarDot(Offset(cx, cy + u * 0.25f), u * 0.38f, col(Color(0xFFFFBE0B)))
                        }
                        "acc_butterfly_wings" -> {
                            val wLeft = Path().apply {
                                moveTo(cx, cy)
                                cubicTo(cx - u * 0.85f, cy - u * 0.75f, cx - u * 0.95f, cy + u * 0.45f, cx, cy + u * 0.35f)
                                close()
                            }
                            val wRight = Path().apply {
                                moveTo(cx, cy)
                                cubicTo(cx + u * 0.85f, cy - u * 0.75f, cx + u * 0.95f, cy + u * 0.45f, cx, cy + u * 0.35f)
                                close()
                            }
                            drawPath(wLeft, col(Color(0xFFFF007F)))
                            drawPath(wRight, col(Color(0xFF00F5D4)))
                            drawCircle(col(Color(0xFF7B2CBF)), radius = u * 0.14f, center = Offset(cx, cy + u * 0.15f))
                        }
                        "acc_glowing_halo" -> {
                            drawOval(
                                col(Color(0xFFFFD166)),
                                Offset(cx - u * 0.80f, cy - u * 0.25f),
                                Size(u * 1.60f, u * 0.50f),
                                style = Stroke(width = u * 0.16f)
                            )
                            if (!isLocked) {
                                drawStarDot(Offset(cx - u * 0.50f, cy - u * 0.25f), u * 0.18f, Color(0xFFFFF3B0))
                                drawStarDot(Offset(cx + u * 0.50f, cy - u * 0.25f), u * 0.18f, Color(0xFFFFF3B0))
                            }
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
