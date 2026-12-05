package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ShoppingBag
import com.example.ui.components.MysteryEggCanvas
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CollectibleItem
import com.example.domain.EquippedLoadout
import com.example.domain.GeeMood
import com.example.domain.ItemCategory
import com.example.domain.ScreenHintId
import com.example.domain.ShopCatalog
import com.example.ui.MainUiState
import com.example.ui.components.CoinBadgeIcon
import com.example.ui.components.CollectibleItemThumbnail
import com.example.ui.components.GeeAnimationCue
import com.example.ui.components.GeeStageScene
import com.example.ui.components.LibrarianScreenHintCard
import com.example.ui.components.pressScale
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.util.toPersianDigits

private enum class WardrobeTab(val label: String) {
    SHOP("فروشگاه"),
    MY_COLLECTION("مجموعه‌ی من")
}

@Composable
fun CollectionShopScreen(
    uiState: MainUiState,
    onBuyItem: (CollectibleItem) -> Unit,
    onToggleEquipItem: (CollectibleItem) -> Unit,
    onDismissScreenHint: (ScreenHintId) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(WardrobeTab.SHOP) }
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }

    val unlockedIds = uiState.unlockedItemIds
    val loadout = uiState.equippedLoadout

    val displayedItems = remember(activeTab, selectedCategory, unlockedIds) {
        ShopCatalog.ITEMS.filter { item ->
            val categoryMatch = selectedCategory == null || item.category == selectedCategory
            val tabMatch = when (activeTab) {
                WardrobeTab.SHOP -> !item.isAchievementExclusive || item.id in unlockedIds
                WardrobeTab.MY_COLLECTION -> true
            }
            categoryMatch && tabMatch
        }
    }

    val hasHatched = uiState.creatureProgress.currentStage.stage >= 2

    if (!hasHatched) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .testTag("locked_shop_screen"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, SaffronGold.copy(alpha = 0.45f)),
                tonalElevation = 2.dp,
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SaffronGold.copy(alpha = 0.16f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "فروشگاه و مجموعه قفل است",
                                tint = SaffronGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    MysteryEggCanvas(
                        species = uiState.chosenSpecies ?: com.example.domain.CreatureSpecies.SPARK,
                        isPickedUp = false,
                        modifier = Modifier.size(124.dp)
                    )

                    Text(
                        text = "اول باید تخمت باز بشه 🥚",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "با مرور فلش‌کارت‌ها به ${uiState.chosenSpecies?.eggTitlePersian ?: "تخمت"} گرما بده تا از تخم بیرون بیاد! فقط ${uiState.creatureProgress.starsRemainingForNext.toPersianDigits()} ستاره‌ی خاطره دیگه تا باز شدن تخم مونده.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Surface(
                        shape = CircleShape,
                        color = SaffronGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CoinBadgeIcon(modifier = Modifier.size(18.dp))
                            Text(
                                text = "${uiState.creatureProgress.coins.toPersianDigits()} سکه ذخیره شده برای بعد از باز شدن تخم",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "فروشگاه و مجموعه‌ی من",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${unlockedIds.size.toPersianDigits()} از ${ShopCatalog.ITEMS.size.toPersianDigits()} آیتم جمع‌آوری شده",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = SaffronGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CoinBadgeIcon(modifier = Modifier.size(18.dp))
                            Text(
                                text = "${uiState.creatureProgress.coins.toPersianDigits()} سکه",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.testTag("shop_coins_text")
                            )
                        }
                    }
                }
            }

            if (!uiState.tutorialState.isActive) {
                val activeHint = when {
                    activeTab == WardrobeTab.SHOP && ScreenHintId.SHOP !in uiState.tutorialState.seenScreenHints ->
                        ScreenHintId.SHOP
                    activeTab == WardrobeTab.MY_COLLECTION && ScreenHintId.COLLECTION !in uiState.tutorialState.seenScreenHints ->
                        ScreenHintId.COLLECTION
                    else -> null
                }
                if (activeHint != null) {
                    item(key = "screen_hint_${activeHint.name}") {
                        LibrarianScreenHintCard(
                            hintId = activeHint,
                            onDismiss = { onDismissScreenHint(activeHint) }
                        )
                    }
                }
            }

            // Live Creature Dressing Preview (only reachable after hatching)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    GeeStageScene(
                        species = uiState.chosenSpecies,
                        stage = uiState.creatureProgress.currentStage.stage,
                        mood = GeeMood.HAPPY,
                        loadout = loadout,
                        cue = if (uiState.shopReactionText != null) GeeAnimationCue.GIGGLE else GeeAnimationCue.IDLE,
                        cueTriggerId = uiState.shopReactionText?.hashCode()?.toLong() ?: 0L,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }

            // Creature-voiced shopping reaction bubble
            item {
                AnimatedVisibility(visible = uiState.shopReactionText != null) {
                    uiState.shopReactionText?.let { quote ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SaffronGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_reaction_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SaffronGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = quote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Shop vs My Collection switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WardrobeTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val tabInteraction = remember(tab) { MutableInteractionSource() }
                        Surface(
                            onClick = { activeTab = tab },
                            interactionSource = tabInteraction,
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .pressScale(tabInteraction)
                                .testTag("wardrobe_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (tab == WardrobeTab.SHOP) Icons.Rounded.ShoppingBag else Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("همه") }
                        )
                    }
                    items(ItemCategory.entries.toList()) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.titlePersian) }
                        )
                    }
                }
            }

            if (displayedItems.isEmpty()) {
                item(key = "shop_empty_category") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "در این دسته هنوز آیتمی پیدا نشد",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { selectedCategory = null }) {
                                Text("نمایش همه دسته‌ها")
                            }
                        }
                    }
                }
            } else {
                items(displayedItems, key = { it.id }) { item ->
                    val isOwned = item.id in unlockedIds
                    val isEquipped = isItemEquipped(item, loadout)
                    val showSilhouette = activeTab == WardrobeTab.MY_COLLECTION && !isOwned

                    CollectibleItemRowCard(
                        item = item,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        showSilhouette = showSilhouette,
                        userCoins = uiState.creatureProgress.coins,
                        onBuy = { onBuyItem(item) },
                        onToggleEquip = { onToggleEquipItem(item) }
                    )
                }
            }
        }
    }
}

private fun isItemEquipped(item: CollectibleItem, loadout: EquippedLoadout): Boolean = when (item.category) {
    ItemCategory.HAT -> loadout.hatId == item.id
    ItemCategory.GLASSES -> loadout.glassesId == item.id
    ItemCategory.CAPE -> loadout.capeId == item.id
    ItemCategory.ACCESSORY -> loadout.accessoryId == item.id
    ItemCategory.BACKGROUND -> loadout.backgroundId == item.id
}

@Composable
private fun CollectibleItemRowCard(
    item: CollectibleItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    showSilhouette: Boolean,
    userCoins: Int,
    onBuy: () -> Unit,
    onToggleEquip: () -> Unit
) {
    val rarityColor = Color(item.rarity.badgeColorHex)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isEquipped) 2.dp else 1.dp,
            color = if (isEquipped) EmeraldSage else rarityColor.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("collectible_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (showSilhouette) Color(0xFF151C24) else rarityColor.copy(alpha = 0.12f),
                modifier = Modifier.size(66.dp)
            ) {
                CollectibleItemThumbnail(
                    item = item,
                    isLocked = showSilhouette,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = rarityColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = item.rarity.titlePersian,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = rarityColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = item.category.titlePersian,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = if (showSilhouette) "آیتم مرموز (${item.category.titlePersian})" else item.namePersian,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (item.isAchievementExclusive && !isOwned) {
                        "دستاورد ویژه: ${item.achievementRequirement?.descriptionPersian ?: ""}"
                    } else {
                        item.descriptionPersian
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            when {
                isOwned -> {
                    val equipInteraction = remember { MutableInteractionSource() }
                    if (isEquipped) {
                        OutlinedButton(
                            onClick = onToggleEquip,
                            enabled = item.category != ItemCategory.BACKGROUND,
                            interactionSource = equipInteraction,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .widthIn(min = 76.dp)
                                .heightIn(min = 48.dp)
                                .pressScale(equipInteraction, enabled = item.category != ItemCategory.BACKGROUND)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (item.category == ItemCategory.BACKGROUND) "فعال" else "درآوردن",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    } else {
                        Button(
                            onClick = onToggleEquip,
                            interactionSource = equipInteraction,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .widthIn(min = 76.dp)
                                .heightIn(min = 48.dp)
                                .pressScale(equipInteraction)
                        ) {
                            Text(
                                text = "پوشیدن",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
                item.isAchievementExclusive -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "قفل دستاورد",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }
                else -> {
                    val canAfford = userCoins >= item.priceCoins
                    val buyInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onBuy,
                        enabled = canAfford,
                        interactionSource = buyInteraction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronGold,
                            contentColor = Color(0xFF1A1204)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .widthIn(min = 76.dp)
                            .heightIn(min = 48.dp)
                            .pressScale(buyInteraction, enabled = canAfford)
                    ) {
                        CoinBadgeIcon(modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.priceCoins.toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
