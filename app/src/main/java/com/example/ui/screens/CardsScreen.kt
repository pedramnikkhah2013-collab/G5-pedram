package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FlashcardEntity
import com.example.domain.ScreenHintId
import com.example.ui.CardsFilter
import com.example.ui.MainUiState
import com.example.ui.components.LibrarianScreenHintCard
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.SaffronGold
import com.example.util.formatTimeUntilDuePersian

@Composable
fun CardsScreen(
    uiState: MainUiState,
    onFilterChange: (CardsFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onEditCard: (FlashcardEntity) -> Unit,
    onDeleteCard: (Long) -> Unit,
    onDismissScreenHint: (ScreenHintId) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var pendingDeleteCard by remember { mutableStateOf<FlashcardEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(top = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "همه فلش‌کارت‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("جست‌وجو در پرسش یا پاسخ...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "پاک کردن جست‌وجو"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_cards_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FilterChipsRow(
                selectedFilter = uiState.cardsFilter,
                onFilterChange = onFilterChange
            )

            if (!uiState.tutorialState.isActive && ScreenHintId.CARDS !in uiState.tutorialState.seenScreenHints) {
                Spacer(modifier = Modifier.height(8.dp))
                LibrarianScreenHintCard(
                    hintId = ScreenHintId.CARDS,
                    onDismiss = { onDismissScreenHint(ScreenHintId.CARDS) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val displayed = uiState.filteredCards
            if (displayed.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = if (uiState.allCards.isEmpty()) {
                                "هنوز هیچ کارتی نساخته‌اید"
                            } else {
                                "کارتی با این فیلتر پیدا نشد"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (uiState.allCards.isEmpty()) {
                                "با دکمه «کارت جدید» می‌توانید پرسش و پاسخ دلخواهتان را اضافه کنید."
                            } else {
                                "عبارت جست‌وجو یا فیلتر را تغییر دهید تا همه کارت‌ها دیده شوند."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        if (uiState.allCards.isNotEmpty() &&
                            (uiState.searchQuery.isNotBlank() || uiState.cardsFilter != CardsFilter.ALL)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    onFilterChange(CardsFilter.ALL)
                                },
                                modifier = Modifier.testTag("reset_cards_filter_button")
                            ) {
                                Text("نمایش همه کارت‌ها")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayed, key = { it.id }) { card ->
                        FlashcardListItem(
                            card = card,
                            nowMillis = uiState.nowMillis,
                            onEdit = { onEditCard(card) },
                            onRequestDelete = { pendingDeleteCard = card }
                        )
                    }
                }
            }
        }
    }

    pendingDeleteCard?.let { cardToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCard = null },
            title = { Text("حذف فلش‌کارت") },
            text = { Text("آیا مطمئنی که می‌خواهی کارت «${cardToDelete.question}» را حذف کنی؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCard(cardToDelete.id)
                        pendingDeleteCard = null
                    }
                ) {
                    Text("حذف", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCard = null }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: CardsFilter,
    onFilterChange: (CardsFilter) -> Unit
) {
    val filters = listOf(
        CardsFilter.ALL to "همه",
        CardsFilter.DUE_NOW to "آماده مرور"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { (filter, label) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                label = { Text(label) },
                modifier = Modifier.testTag("cards_filter_${filter.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun FlashcardListItem(
    card: FlashcardEntity,
    nowMillis: Long,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val isNew = card.reviewCount == 0
    val isDue = card.dueAtMillis <= nowMillis
    val accent = when {
        isNew -> SaffronGold
        isDue -> EmeraldSage
        else -> DeepIndigo
    }
    val badgeText = when {
        isNew -> "کارت جدید"
        isDue -> "آماده مرور"
        else -> "برنامه‌ریزی شده"
    }
    val statusText = formatTimeUntilDuePersian(card.dueAtMillis, nowMillis)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_item_${card.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isDue) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "ویرایش کارت",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onRequestDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف کارت",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(
                text = card.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = card.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
