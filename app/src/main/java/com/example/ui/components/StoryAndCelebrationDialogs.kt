package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.AchievementId
import com.example.domain.CreatureSpecies
import com.example.domain.CreatureStageSpec
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import com.example.domain.ShopCatalog
import com.example.domain.StoryCatalog
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.util.toPersianDigits

@Composable
fun GeeEvolutionDialog(
    species: CreatureSpecies?,
    creatureName: String,
    newStage: CreatureStageSpec,
    hatched: Boolean,
    loadout: EquippedLoadout,
    onDismissWithName: (enteredName: String?) -> Unit
) {
    val needsCustomName = hatched && creatureName.isBlank()
    Dialog(
        onDismissRequest = {
            if (!needsCustomName) {
                onDismissWithName(null)
            }
        }
    ) {
        GeeEvolutionDialogContent(
            species = species,
            creatureName = creatureName,
            newStage = newStage,
            hatched = hatched,
            loadout = loadout,
            onDismissWithName = onDismissWithName
        )
    }
}

@Composable
internal fun GeeEvolutionDialogContent(
    species: CreatureSpecies?,
    creatureName: String,
    newStage: CreatureStageSpec,
    hatched: Boolean,
    loadout: EquippedLoadout,
    onDismissWithName: (enteredName: String?) -> Unit
) {
    val activeSpecies = species ?: CreatureSpecies.SPARK
    val needsCustomName = hatched && creatureName.isBlank()
    var nameInput by remember(hatched, creatureName) { mutableStateOf(creatureName) }
    val cleanName = nameInput.trim()
    val canProceed = !needsCustomName || cleanName.isNotEmpty()
    val displayName = creatureName.ifBlank { activeSpecies.speciesLabelPersian }
    val voiceQuote = remember(activeSpecies, newStage.stage) {
        StoryCatalog.voiceFor(activeSpecies).evolvingLines.random()
    }
    val popScale = remember { Animatable(0.65f) }.also { anim ->
        LaunchedEffect(newStage.stage) {
            anim.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 240f))
        }
    }.value
    val onNameInputChange: (String) -> Unit = { if (it.length <= 24) nameInput = it }
    val onContinue = { onDismissWithName(if (needsCustomName) cleanName else null) }
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, SaffronGold.copy(alpha = 0.7f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = popScale
                    scaleY = popScale
                }
                .testTag("evolution_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(SaffronGold.copy(alpha = 0.16f), Color.Transparent))
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SaffronGold)
                    Text(
                        text = if (hatched) {
                            "تخم شکست! همراه‌ت به دنیا اومد!"
                        } else {
                            "$displayName بزرگ‌تر و قوی‌تر شد!"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SaffronGold)
                }

                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                ) {
                    GeeStageScene(
                        species = activeSpecies,
                        stage = newStage.stage,
                        mood = GeeMood.HAPPY,
                        loadout = loadout,
                        cue = GeeAnimationCue.REACT_EASY,
                        cueTriggerId = 1L,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SaffronGold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "${activeSpecies.speciesLabelPersian} • مرحله ${newStage.stage.toPersianDigits()} (${newStage.titlePersian})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = "«$voiceQuote»",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                if (needsCustomName) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "برای موجود کوچولوت یه اسم دلخواه بذار:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = onNameInputChange,
                                placeholder = { Text("مثلاً: فندق، شهاب، پشمک...") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creature_name_input")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                val continueInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onContinue,
                    enabled = canProceed,
                    interactionSource = continueInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .pressScale(continueInteraction, enabled = canProceed)
                        .testTag("evolution_continue_button")
                ) {
                    Text(if (needsCustomName) "ثبت نام و ادامه" else "عالیه!")
                }
            }
        }
}

@Composable
fun WelcomeBackGiftDialog(
    species: CreatureSpecies?,
    creatureName: String,
    giftCoins: Int,
    stage: Int,
    loadout: EquippedLoadout,
    onClaim: () -> Unit
) {
    Dialog(onDismissRequest = onClaim) {
        WelcomeBackGiftDialogContent(
            species = species,
            creatureName = creatureName,
            giftCoins = giftCoins,
            stage = stage,
            loadout = loadout,
            onClaim = onClaim
        )
    }
}

@Composable
internal fun WelcomeBackGiftDialogContent(
    species: CreatureSpecies?,
    creatureName: String,
    giftCoins: Int,
    stage: Int,
    loadout: EquippedLoadout,
    onClaim: () -> Unit
) {
    val activeSpecies = species ?: CreatureSpecies.SPARK
    val displayName = when {
        stage <= 1 -> activeSpecies.eggTitlePersian
        creatureName.isNotBlank() -> creatureName
        else -> activeSpecies.speciesLabelPersian
    }
    val welcomeLine = remember(activeSpecies, stage) {
        if (stage <= 1) {
            "تخم جادویی دوباره گرم شد و منتظر ستاره‌های خاطره‌ته! 🥚✨"
        } else {
            StoryCatalog.voiceFor(activeSpecies).welcomeBackLines.random()
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, EmeraldSage.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = EmeraldSage,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = if (stage <= 1) {
                        "$displayName با دیدنت گرم‌تر شد!"
                    } else {
                        "$displayName بیدار شد و خوشحاله که برگشتی!"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                ) {
                    GeeStageScene(
                        species = activeSpecies,
                        stage = stage.coerceAtLeast(1),
                        mood = GeeMood.HAPPY,
                        loadout = loadout,
                        cue = GeeAnimationCue.GIGGLE,
                        cueTriggerId = 1L,
                        modifier = Modifier.matchParentSize()
                    )
                }
                Text(
                    text = "«$welcomeLine»",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "هیچ ستاره‌ای کم نشده! برای خوش‌آمدگویی، ${giftCoins.toPersianDigits()} سکه هدیه برای خرید توی فروشگاه گرفتی 🎁",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                val claimInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onClaim,
                    interactionSource = claimInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .pressScale(claimInteraction)
                ) {
                    Text("ممنون! دریافت هدیه")
                }
            }
        }
}

@Composable
fun AchievementUnlockedDialog(
    achievement: AchievementId,
    onDismiss: () -> Unit
) {
    val rewardItem = remember(achievement) { ShopCatalog.findItem(achievement.rewardItemId) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, SaffronGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = SaffronGold,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "دستاورد ویژه باز شد!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = achievement.titlePersian,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = achievement.descriptionPersian,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (rewardItem != null) {
                    CollectibleItemThumbnail(
                        item = rewardItem,
                        isLocked = false,
                        modifier = Modifier.size(72.dp)
                    )
                    Text(
                        text = "آیتم ویژه «${rewardItem.namePersian}» به مجموعه‌ی من اضافه شد!",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSage,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                val dismissAchInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onDismiss,
                    interactionSource = dismissAchInteraction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .pressScale(dismissAchInteraction)
                ) {
                    Text("باشه، هورا!")
                }
            }
        }
    }
}
