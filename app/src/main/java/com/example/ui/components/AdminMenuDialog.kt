package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.RewardConfig
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.util.toPersianDigits

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminMenuDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    currentStars: Int,
    currentCoins: Int,
    currentStage: Int,
    onAddStars: (Int, (String) -> Unit) -> Unit,
    onSetStars: (Int, (String) -> Unit) -> Unit,
    onAddCoins: (Int, (String) -> Unit) -> Unit,
    onSetCoins: (Int, (String) -> Unit) -> Unit,
    onSetStage: (Int, (String) -> Unit) -> Unit,
    onUnlockAllItems: ((String) -> Unit) -> Unit,
    onResetItems: ((String) -> Unit) -> Unit
) {
    if (!show) return

    var confirmationMessage by remember { mutableStateOf<String?>(null) }
    var starsAddInput by remember { mutableStateOf("") }
    var starsSetInput by remember { mutableStateOf("") }
    var coinsAddInput by remember { mutableStateOf("") }
    var coinsSetInput by remember { mutableStateOf("") }

    val onActionSuccess: (String) -> Unit = { msg ->
        confirmationMessage = msg
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, SaffronGold.copy(alpha = 0.5f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(max = 680.dp)
                .testTag("admin_menu_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SaffronGold.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = SaffronGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "منوی مدیریت",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ابزارهای آزمایشی و تست بازی",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("admin_header_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "بستن",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Confirmation message banner
                AnimatedVisibility(visible = confirmationMessage != null) {
                    confirmationMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSage.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .testTag("admin_confirmation_message")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = EmeraldSage,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Scrollable Admin Options
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // SECTION 1: STARS
                    AdminSectionCard(
                        icon = Icons.Rounded.Star,
                        iconTint = SaffronGold,
                        title = "ستاره‌های خاطره",
                        subtitle = "ستاره‌های فعلی: ${currentStars.toPersianDigits()}"
                    ) {
                        // Quick add buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 100, 1000).forEach { amount ->
                                OutlinedButton(
                                    onClick = { onAddStars(amount, onActionSuccess) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .testTag("admin_stars_quick_$amount")
                                ) {
                                    Text("+${amount.toPersianDigits()}")
                                }
                            }
                        }

                        // Custom add row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = starsAddInput,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) starsAddInput = input
                                },
                                placeholder = { Text("مقدار دلخواه...") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_stars_add_input")
                            )
                            Button(
                                onClick = {
                                    val amount = starsAddInput.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
                                    if (amount > 0) {
                                        onAddStars(amount, onActionSuccess)
                                        starsAddInput = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_stars_add_button")
                            ) {
                                Text("افزودن")
                            }
                        }

                        // Set total stars row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = starsSetInput,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) starsSetInput = input
                                },
                                placeholder = { Text("مجموع جدید...") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_stars_set_input")
                            )
                            OutlinedButton(
                                onClick = {
                                    val total = starsSetInput.trim().toIntOrNull()?.coerceAtLeast(0)
                                    if (total != null) {
                                        onSetStars(total, onActionSuccess)
                                        starsSetInput = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_stars_set_button")
                            ) {
                                Text("تنظیم")
                            }
                        }
                    }

                    // SECTION 2: COINS
                    AdminSectionCard(
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = SaffronGold,
                        title = "سکه‌ها",
                        subtitle = "سکه‌های فعلی: ${currentCoins.toPersianDigits()}"
                    ) {
                        // Quick add buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10, 100, 1000).forEach { amount ->
                                OutlinedButton(
                                    onClick = { onAddCoins(amount, onActionSuccess) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .testTag("admin_coins_quick_$amount")
                                ) {
                                    Text("+${amount.toPersianDigits()}")
                                }
                            }
                        }

                        // Custom add row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = coinsAddInput,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) coinsAddInput = input
                                },
                                placeholder = { Text("مقدار دلخواه...") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_coins_add_input")
                            )
                            Button(
                                onClick = {
                                    val amount = coinsAddInput.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
                                    if (amount > 0) {
                                        onAddCoins(amount, onActionSuccess)
                                        coinsAddInput = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_coins_add_button")
                            ) {
                                Text("افزودن")
                            }
                        }

                        // Set total coins row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = coinsSetInput,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) coinsSetInput = input
                                },
                                placeholder = { Text("مجموع جدید...") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_coins_set_input")
                            )
                            OutlinedButton(
                                onClick = {
                                    val total = coinsSetInput.trim().toIntOrNull()?.coerceAtLeast(0)
                                    if (total != null) {
                                        onSetCoins(total, onActionSuccess)
                                        coinsSetInput = ""
                                    }
                                },
                                modifier = Modifier.testTag("admin_coins_set_button")
                            ) {
                                Text("تنظیم")
                            }
                        }
                    }

                    // SECTION 3: CREATURE STAGE
                    AdminSectionCard(
                        icon = Icons.Rounded.Pets,
                        iconTint = EmeraldSage,
                        title = "سن موجود",
                        subtitle = "مرحله‌ی فعلی: ${currentStage.toPersianDigits()} (${RewardConfig.CREATURE_STAGES.firstOrNull { it.stage == currentStage }?.titlePersian ?: ""})"
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RewardConfig.CREATURE_STAGES.forEach { stageSpec ->
                                val isSelected = currentStage == stageSpec.stage
                                val tag = when (stageSpec.stage) {
                                    1 -> "admin_stage_1_egg"
                                    2 -> "admin_stage_2_baby"
                                    3 -> "admin_stage_3_kid"
                                    4 -> "admin_stage_4_teen"
                                    5 -> "admin_stage_5_grown"
                                    6 -> "admin_stage_6_legendary"
                                    else -> "admin_stage_${stageSpec.stage}"
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSetStage(stageSpec.stage, onActionSuccess) },
                                    label = {
                                        Text("${stageSpec.titlePersian} (${stageSpec.minStars.toPersianDigits()})")
                                    },
                                    modifier = Modifier.testTag(tag)
                                )
                            }
                        }
                    }

                    // SECTION 4: SHOP & ITEMS
                    AdminSectionCard(
                        icon = Icons.Rounded.LockOpen,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "فروشگاه و آیتم‌ها",
                        subtitle = "مدیریت دسترسی به آیتم‌ها و مجموعه‌ی لباس‌ها"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onUnlockAllItems(onActionSuccess) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .testTag("admin_unlock_all_items_button")
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("باز کردن همه‌ی آیتم‌ها", style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = { onResetItems(onActionSuccess) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .testTag("admin_reset_items_button")
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("قفل کردن آیتم‌ها", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Close Button
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_close_button")
                ) {
                    Text("بستن", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AdminSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}
