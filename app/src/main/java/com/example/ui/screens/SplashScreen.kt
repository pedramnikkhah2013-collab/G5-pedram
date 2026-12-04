package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import com.example.ui.components.BoxVelvetTheme
import com.example.ui.components.FiveEggsInsideG5BoxContent
import com.example.ui.components.GeeStageScene
import com.example.ui.components.HandcraftedG5WoodenBox
import com.example.ui.components.MemoryStarIcon
import com.example.ui.components.SingleEggInsideG5BoxContent
import com.example.ui.theme.SaffronGold

@Composable
fun SplashScreen(
    message: String,
    species: CreatureSpecies? = null,
    creatureName: String = "",
    geeStage: Int = 1,
    loadout: EquippedLoadout = EquippedLoadout(),
    durationMillis: Long = 1850L,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (durationMillis - 120L).coerceAtLeast(800L).toInt(),
                easing = FastOutSlowInEasing
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating_stars"
    )

    val subtitleLabel = when {
        species == null -> "چیزی که یاد می‌گیری، تو ذهنت می‌مونه ✨"
        geeStage <= 1 -> "${species.eggTitlePersian} در جعبه‌ی چوبی جی ۵"
        creatureName.isNotBlank() -> "همراهی با $creatureName • کمک‌دست یادگیری"
        else -> "همراهی با ${species.speciesLabelPersian}"
    }

    val footerLabel = when {
        species == null -> "پنج تخم مرموز توی جعبه‌ی چوبی جی ۵ می‌درخشن..."
        geeStage <= 1 -> "${species.eggTitlePersian} داره گرم و درخشان می‌شه..."
        creatureName.isNotBlank() -> "$creatureName داره از جعبه‌ی جی ۵ سرک می‌کشه..."
        else -> "همراه‌ت داره از جعبه‌ی جی ۵ سرک می‌کشه..."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1A365D),
                        Color(0xFF235789),
                        Color(0xFF1F8A70)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 2000f)
                )
            )
            .testTag("splash_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = SaffronGold.copy(alpha = 0.16f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.88f, size.height * 0.16f)
            )
            drawCircle(
                color = Color(0xFF72D4BA).copy(alpha = 0.14f),
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.12f, size.height * 0.82f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                BoxPeekingLogo(
                    species = species,
                    geeStage = geeStage.coerceAtLeast(1),
                    loadout = loadout,
                    floatOffsetDp = floatOffset
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "جعبه جی ۵",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = subtitleLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFE4BA),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(18.dp)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFFD18A),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("splash_greeting_text")
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 280.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.04f, 1f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFFFD18A),
                                        SaffronGold,
                                        Color(0xFF72D4BA)
                                    )
                                )
                            )
                    )
                }

                Text(
                    text = footerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun BoxPeekingLogo(
    species: CreatureSpecies?,
    geeStage: Int,
    loadout: EquippedLoadout,
    floatOffsetDp: Float
) {
    Box(
        modifier = Modifier.size(width = 272.dp, height = 216.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(196.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.09f))
        )

        MemoryStarIcon(
            modifier = Modifier
                .offset(x = (-92).dp, y = (-64 + floatOffsetDp).dp)
                .size(22.dp)
        )
        MemoryStarIcon(
            modifier = Modifier
                .offset(x = 92.dp, y = (-56 - floatOffsetDp).dp)
                .size(18.dp)
        )

        HandcraftedG5WoodenBox(
            lidOpenFraction = 0.88f,
            enableIdleAnimation = true,
            velvetTheme = BoxVelvetTheme.BURGUNDY,
            glowIntensity = 1.18f,
            showFrontG5Plate = true,
            modifier = Modifier
                .size(width = 260.dp, height = 200.dp)
                .testTag("splash_wooden_box")
        ) {
            when {
                species == null -> {
                    FiveEggsInsideG5BoxContent(
                        rowTag = "splash_five_eggs_row",
                        eggTagPrefix = "splash_egg_"
                    )
                }
                geeStage <= 1 -> {
                    SingleEggInsideG5BoxContent(
                        species = species,
                        modifier = Modifier.testTag("splash_chosen_egg")
                    )
                }
                else -> {
                    GeeStageScene(
                        species = species,
                        stage = geeStage,
                        mood = GeeMood.HAPPY,
                        loadout = loadout,
                        showRoomBackground = false,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 52.dp)
                            .offset(y = (floatOffsetDp * 0.35f).dp)
                            .size(104.dp)
                    )
                }
            }
        }
    }
}
