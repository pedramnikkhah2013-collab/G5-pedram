package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AchievementId
import com.example.domain.CheekyTrackerState
import com.example.domain.CollectibleItem
import com.example.domain.CreatureSpecies
import com.example.domain.EquippedLoadout
import com.example.domain.G5GameConfig
import com.example.domain.ItemCategory
import com.example.domain.LinePoolState
import com.example.domain.RewardConfig
import com.example.domain.RewardEngine
import com.example.domain.RewardReviewResult
import com.example.domain.ReviewRating
import com.example.domain.ScreenHintId
import com.example.domain.ShopCatalog
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.util.currentLocalEpochDay
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.rewardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "g5_reward_progress",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class RewardState(
    val chosenSpecies: CreatureSpecies? = null,
    val creatureName: String = "",
    val totalStars: Int = 0,
    val coins: Int = 0,
    val totalCardsReviewed: Int = 0,
    val storedStreak: Int = 0,
    val lastReviewEpochDay: Long = -1L,
    val lastOpenedEpochDay: Long = -1L,
    val hasSeenIntroStory: Boolean = false,
    val unlockedItemIds: Set<String> = ShopCatalog.STARTER_UNLOCKED_IDS,
    val unlockedAchievementIds: Set<String> = emptySet(),
    val equippedLoadout: EquippedLoadout = EquippedLoadout(),
    val cheekyTrackerState: CheekyTrackerState = CheekyTrackerState(),
    val linePoolDecks: Map<String, LinePoolState> = emptyMap(),
    val tutorialState: TutorialState = TutorialState(),
    val dataVersion: Int = RewardPreferences.CURRENT_DATA_VERSION
)

data class AppOpenResult(
    val isFirstEverOpen: Boolean,
    val welcomeBackGiftCoins: Int
)

enum class BuyItemOutcome {
    SUCCESS,
    NOT_ENOUGH_COINS,
    ALREADY_OWNED,
    ACHIEVEMENT_LOCKED
}

class RewardPreferences(private val context: Context) {
    companion object {
        const val CURRENT_DATA_VERSION = 3
        val REMOVED_ITEM_REFUND_COINS: Map<String, Int> = mapOf(
            "glasses_star_pop" to 72,
            "glasses_sparkle_stars" to 120,
            "acc_angel_wings" to 80,
            "acc_butterfly_wings" to 160
        )
        private val VALID_CATALOG_ITEM_IDS: Set<String> =
            ShopCatalog.ITEMS.map { it.id }.toSet() + ShopCatalog.STARTER_UNLOCKED_IDS
    }

    private object Keys {
        val DATA_VERSION = intPreferencesKey("reward_data_version")
        val LEGACY_JEWELS = intPreferencesKey("total_jewels")
        val CHOSEN_SPECIES = stringPreferencesKey("chosen_creature_species")
        val CREATURE_NAME = stringPreferencesKey("creature_custom_name")
        val TOTAL_STARS = intPreferencesKey("total_memory_stars")
        val COINS = intPreferencesKey("spendable_coins")
        val TOTAL_CARDS_REVIEWED = intPreferencesKey("total_cards_reviewed")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LAST_REVIEW_DAY = longPreferencesKey("last_review_epoch_day")
        val LAST_OPENED_DAY = longPreferencesKey("last_opened_epoch_day")
        val HAS_SEEN_INTRO_STORY = booleanPreferencesKey("has_seen_intro_story")
        val UNLOCKED_ITEMS = stringSetPreferencesKey("unlocked_item_ids")
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievement_ids")
        val EQUIPPED_HAT = stringPreferencesKey("equipped_hat_id")
        val EQUIPPED_GLASSES = stringPreferencesKey("equipped_glasses_id")
        val EQUIPPED_CAPE = stringPreferencesKey("equipped_cape_id")
        val EQUIPPED_ACCESSORY = stringPreferencesKey("equipped_accessory_id")
        val EQUIPPED_BACKGROUND = stringPreferencesKey("equipped_background_id")
        val CHEEKY_EASY_STREAK = intPreferencesKey("cheeky_consecutive_easy_count")
        val TUTORIAL_ACTIVE = booleanPreferencesKey("tutorial_active")
        val TUTORIAL_STEP = stringPreferencesKey("tutorial_step")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val TUTORIAL_SKIPPED = booleanPreferencesKey("tutorial_skipped")
        val TUTORIAL_GIFT_CLAIMED = booleanPreferencesKey("tutorial_welcome_gift_claimed")
        val SEEN_SCREEN_HINTS = stringSetPreferencesKey("seen_screen_hints")
        fun deckKey(poolKey: String) = stringPreferencesKey("line_deck_$poolKey")
    }

    val rewardStateFlow: Flow<RewardState> = context.rewardDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            val migratedStars = (prefs[Keys.TOTAL_STARS] ?: prefs[Keys.LEGACY_JEWELS] ?: 0).coerceAtLeast(0)
            val migratedCoins = (prefs[Keys.COINS] ?: migratedStars).coerceAtLeast(0)
            val unlocked = ((prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) intersect VALID_CATALOG_ITEM_IDS) +
                ShopCatalog.STARTER_UNLOCKED_IDS
            val bgId = prefs[Keys.EQUIPPED_BACKGROUND]
                ?.takeIf { it in unlocked }
                ?: ShopCatalog.DEFAULT_BACKGROUND_ID

            val decks = buildMap<String, LinePoolState> {
                val allPoolKeys = buildList {
                    add("egg_tease")
                    add("egg_normal")
                    CreatureSpecies.entries.forEach { sp ->
                        add("${sp.id}_tease")
                        add("${sp.id}_normal")
                        add("${sp.id}_tap")
                        add("${sp.id}_sleepy")
                    }
                }
                allPoolKeys.forEach { poolKey ->
                    val raw = prefs[Keys.deckKey(poolKey)]
                    if (!raw.isNullOrBlank()) {
                        put(poolKey, LinePoolState.deserialize(raw))
                    }
                }
            }

            RewardState(
                chosenSpecies = CreatureSpecies.fromId(prefs[Keys.CHOSEN_SPECIES]),
                creatureName = prefs[Keys.CREATURE_NAME] ?: "",
                totalStars = migratedStars,
                coins = migratedCoins,
                totalCardsReviewed = (prefs[Keys.TOTAL_CARDS_REVIEWED] ?: 0).coerceAtLeast(0),
                storedStreak = (prefs[Keys.CURRENT_STREAK] ?: 0).coerceAtLeast(0),
                lastReviewEpochDay = prefs[Keys.LAST_REVIEW_DAY] ?: -1L,
                lastOpenedEpochDay = prefs[Keys.LAST_OPENED_DAY] ?: -1L,
                hasSeenIntroStory = prefs[Keys.HAS_SEEN_INTRO_STORY] ?: false,
                unlockedItemIds = unlocked,
                unlockedAchievementIds = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet(),
                equippedLoadout = EquippedLoadout(
                    hatId = prefs[Keys.EQUIPPED_HAT]?.takeIf { it in unlocked },
                    glassesId = prefs[Keys.EQUIPPED_GLASSES]?.takeIf { it in unlocked },
                    capeId = prefs[Keys.EQUIPPED_CAPE]?.takeIf { it in unlocked },
                    accessoryId = prefs[Keys.EQUIPPED_ACCESSORY]?.takeIf { it in unlocked },
                    backgroundId = bgId
                ),
                cheekyTrackerState = CheekyTrackerState(
                    consecutiveEasyCount = (prefs[Keys.CHEEKY_EASY_STREAK] ?: 0).coerceAtLeast(0)
                ),
                linePoolDecks = decks,
                tutorialState = TutorialState(
                    isActive = prefs[Keys.TUTORIAL_ACTIVE] ?: false,
                    currentStep = TutorialStep.fromName(prefs[Keys.TUTORIAL_STEP]) ?: TutorialStep.WELCOME,
                    completed = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
                    skipped = prefs[Keys.TUTORIAL_SKIPPED] ?: false,
                    welcomeGiftClaimed = prefs[Keys.TUTORIAL_GIFT_CLAIMED] ?: false,
                    seenScreenHints = (prefs[Keys.SEEN_SCREEN_HINTS] ?: emptySet())
                        .mapNotNull { ScreenHintId.fromName(it) }
                        .toSet()
                ),
                dataVersion = prefs[Keys.DATA_VERSION] ?: 0
            )
        }

    suspend fun getRewardState(): RewardState = rewardStateFlow.first()

    suspend fun ensureMigrated(): Int {
        var resultingVersion = CURRENT_DATA_VERSION
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            resultingVersion = prefs[Keys.DATA_VERSION] ?: CURRENT_DATA_VERSION
        }
        return resultingVersion
    }

    internal suspend fun resetAllForTesting() {
        context.rewardDataStore.edit { it.clear() }
    }

    internal suspend fun seedLegacyAndInvalidForTesting(legacyJewels: Int) {
        context.rewardDataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.LEGACY_JEWELS] = legacyJewels
            prefs[Keys.COINS] = -5
            prefs[Keys.TOTAL_CARDS_REVIEWED] = -2
            prefs[Keys.CURRENT_STREAK] = -3
            prefs[Keys.CHEEKY_EASY_STREAK] = -1
            prefs[Keys.CHOSEN_SPECIES] = "unknown_species"
            prefs[Keys.UNLOCKED_ITEMS] = setOf("nonexistent_item")
            prefs[Keys.EQUIPPED_HAT] = "nonexistent_item"
            prefs[Keys.TUTORIAL_STEP] = "BROKEN_STEP"
            prefs[Keys.SEEN_SCREEN_HINTS] = setOf("BROKEN_HINT")
        }
    }

    internal suspend fun seedRemovedItemsForTesting(
        coins: Int,
        unlockedIds: Set<String>,
        equippedGlassesId: String?,
        equippedAccessoryId: String?
    ) {
        context.rewardDataStore.edit { prefs ->
            prefs.clear()
            prefs[Keys.DATA_VERSION] = 2
            prefs[Keys.COINS] = coins
            prefs[Keys.UNLOCKED_ITEMS] = unlockedIds
            if (equippedGlassesId != null) {
                prefs[Keys.EQUIPPED_GLASSES] = equippedGlassesId
            }
            if (equippedAccessoryId != null) {
                prefs[Keys.EQUIPPED_ACCESSORY] = equippedAccessoryId
            }
        }
    }

    private fun sanitizeAndMigrate(prefs: MutablePreferences) {
        val legacyJewels = prefs[Keys.LEGACY_JEWELS]?.coerceAtLeast(0)
        if (prefs[Keys.TOTAL_STARS] == null && legacyJewels != null) {
            prefs[Keys.TOTAL_STARS] = legacyJewels
        }
        val safeStars = (prefs[Keys.TOTAL_STARS] ?: 0).coerceAtLeast(0)
        if (prefs[Keys.TOTAL_STARS] != null && prefs[Keys.TOTAL_STARS] != safeStars) {
            prefs[Keys.TOTAL_STARS] = safeStars
        }
        val rawCoins = prefs[Keys.COINS]
        if (rawCoins == null && legacyJewels != null) {
            prefs[Keys.COINS] = safeStars
        } else if (rawCoins != null && rawCoins < 0) {
            prefs[Keys.COINS] = 0
        }
        prefs[Keys.TOTAL_CARDS_REVIEWED]?.let { if (it < 0) prefs[Keys.TOTAL_CARDS_REVIEWED] = 0 }
        prefs[Keys.CURRENT_STREAK]?.let { if (it < 0) prefs[Keys.CURRENT_STREAK] = 0 }
        prefs[Keys.CHEEKY_EASY_STREAK]?.let { if (it < 0) prefs[Keys.CHEEKY_EASY_STREAK] = 0 }

        val rawSpecies = prefs[Keys.CHOSEN_SPECIES]
        if (rawSpecies != null && CreatureSpecies.fromId(rawSpecies) == null) {
            prefs.remove(Keys.CHOSEN_SPECIES)
        }

        val rawStep = prefs[Keys.TUTORIAL_STEP]
        if (rawStep != null && TutorialStep.fromName(rawStep) == null) {
            prefs[Keys.TUTORIAL_STEP] = TutorialStep.WELCOME.name
        }

        val rawHints = prefs[Keys.SEEN_SCREEN_HINTS]
        if (rawHints != null) {
            val validHints = rawHints.filter { ScreenHintId.fromName(it) != null }.toSet()
            if (validHints.size != rawHints.size) {
                prefs[Keys.SEEN_SCREEN_HINTS] = validHints
            }
        }

        val rawUnlocked = prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()
        val refundCoins = REMOVED_ITEM_REFUND_COINS.entries.sumOf { (removedId, refundPrice) ->
            if (removedId in rawUnlocked) refundPrice else 0
        }
        if (refundCoins > 0) {
            val baseCoins = (prefs[Keys.COINS] ?: safeStars).coerceAtLeast(0)
            prefs[Keys.COINS] = baseCoins + refundCoins
        }

        val rawAchSet: Set<String> = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet<String>()
        val earnedFromAchievements: Set<String> = rawAchSet
            .mapNotNull { achId: String -> AchievementId.entries.firstOrNull { it.id == achId } }
            .flatMap { ach: AchievementId ->
                listOf(ach.rewardItemId) + ShopCatalog.ITEMS.filter { it.achievementRequirement == ach }.map { it.id }
            }.toSet()
        val validUnlocked = (rawUnlocked intersect VALID_CATALOG_ITEM_IDS) +
            ShopCatalog.STARTER_UNLOCKED_IDS + earnedFromAchievements
        if (rawUnlocked != validUnlocked || Keys.UNLOCKED_ITEMS !in prefs) {
            prefs[Keys.UNLOCKED_ITEMS] = validUnlocked
        }
        listOf(
            Keys.EQUIPPED_HAT,
            Keys.EQUIPPED_GLASSES,
            Keys.EQUIPPED_CAPE,
            Keys.EQUIPPED_ACCESSORY
        ).forEach { key ->
            val id = prefs[key]
            if (id != null && id !in validUnlocked) {
                prefs.remove(key)
            }
        }
        val bg = prefs[Keys.EQUIPPED_BACKGROUND]
        if (bg != null && bg !in validUnlocked) {
            prefs[Keys.EQUIPPED_BACKGROUND] = ShopCatalog.DEFAULT_BACKGROUND_ID
        }

        if ((prefs[Keys.DATA_VERSION] ?: 0) < CURRENT_DATA_VERSION) {
            prefs[Keys.DATA_VERSION] = CURRENT_DATA_VERSION
        }
    }

    suspend fun recordAppOpen(todayEpochDay: Long = currentLocalEpochDay()): AppOpenResult {
        var result = AppOpenResult(isFirstEverOpen = false, welcomeBackGiftCoins = 0)
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)

            val seenIntro = prefs[Keys.HAS_SEEN_INTRO_STORY] ?: false
            val lastOpened = prefs[Keys.LAST_OPENED_DAY] ?: -1L
            val chosen = CreatureSpecies.fromId(prefs[Keys.CHOSEN_SPECIES])
            val giftCoins = if (chosen != null && RewardEngine.shouldGiveWelcomeBackGift(lastOpened, todayEpochDay)) {
                RewardConfig.WELCOME_BACK_GIFT_COINS
            } else {
                0
            }
            if (giftCoins > 0) {
                val currentCoins = (prefs[Keys.COINS] ?: (prefs[Keys.TOTAL_STARS] ?: 0)).coerceAtLeast(0)
                prefs[Keys.COINS] = currentCoins + giftCoins
            }
            prefs[Keys.LAST_OPENED_DAY] = todayEpochDay
            result = AppOpenResult(
                isFirstEverOpen = !seenIntro,
                welcomeBackGiftCoins = giftCoins
            )
        }
        return result
    }

    suspend fun markIntroStorySeen() {
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.HAS_SEEN_INTRO_STORY] = true
        }
    }

    suspend fun chooseEggSpecies(species: CreatureSpecies) {
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            if (prefs[Keys.CHOSEN_SPECIES] == null) {
                prefs[Keys.CHOSEN_SPECIES] = species.id
                prefs[Keys.HAS_SEEN_INTRO_STORY] = true
            }
        }
    }

    suspend fun setCreatureName(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        context.rewardDataStore.edit { prefs ->
            prefs[Keys.CREATURE_NAME] = clean
        }
    }

    suspend fun setTutorialProgress(
        active: Boolean,
        step: TutorialStep,
        completed: Boolean? = null,
        skipped: Boolean? = null
    ) {
        context.rewardDataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_ACTIVE] = active
            prefs[Keys.TUTORIAL_STEP] = step.name
            if (completed != null) {
                prefs[Keys.TUTORIAL_COMPLETED] = completed
            }
            if (skipped != null) {
                prefs[Keys.TUTORIAL_SKIPPED] = skipped
            }
        }
    }

    suspend fun claimTutorialWelcomeGift(giftCoins: Int): Boolean {
        var newlyClaimed = false
        context.rewardDataStore.edit { prefs ->
            val alreadyClaimed = prefs[Keys.TUTORIAL_GIFT_CLAIMED] ?: false
            if (!alreadyClaimed && giftCoins > 0) {
                val currentCoins = prefs[Keys.COINS] ?: (prefs[Keys.TOTAL_STARS] ?: 0)
                prefs[Keys.COINS] = currentCoins + giftCoins
                prefs[Keys.TUTORIAL_GIFT_CLAIMED] = true
                newlyClaimed = true
            }
        }
        return newlyClaimed
    }

    suspend fun markScreenHintSeen(hintId: ScreenHintId) {
        context.rewardDataStore.edit { prefs ->
            val existing = prefs[Keys.SEEN_SCREEN_HINTS] ?: emptySet()
            if (hintId.name !in existing) {
                prefs[Keys.SEEN_SCREEN_HINTS] = existing + hintId.name
            }
        }
    }

    suspend fun saveLinePoolDeck(poolKey: String, deckState: LinePoolState) {
        context.rewardDataStore.edit { prefs ->
            prefs[Keys.deckKey(poolKey)] = deckState.serialize()
        }
    }

    suspend fun recordReview(
        rating: ReviewRating,
        todayEpochDay: Long = currentLocalEpochDay(),
        updatedCheekyState: CheekyTrackerState? = null,
        updatedPoolKey: String? = null,
        updatedPoolState: LinePoolState? = null,
        isTutorialReview: Boolean = false
    ): RewardReviewResult {
        var computedResult: RewardReviewResult? = null
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            val species = CreatureSpecies.fromId(prefs[Keys.CHOSEN_SPECIES])
            val creatureName = prefs[Keys.CREATURE_NAME] ?: ""
            val currentStars = (prefs[Keys.TOTAL_STARS] ?: prefs[Keys.LEGACY_JEWELS] ?: 0).coerceAtLeast(0)
            val currentCoins = (prefs[Keys.COINS] ?: currentStars).coerceAtLeast(0)
            val currentReviews = (prefs[Keys.TOTAL_CARDS_REVIEWED] ?: 0).coerceAtLeast(0)
            val currentStreak = (prefs[Keys.CURRENT_STREAK] ?: 0).coerceAtLeast(0)
            val lastDay = prefs[Keys.LAST_REVIEW_DAY] ?: -1L
            val existingAchievements = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
            val existingItems = ((prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) intersect VALID_CATALOG_ITEM_IDS) +
                ShopCatalog.STARTER_UNLOCKED_IDS

            val result = RewardEngine.applyReviewReward(
                species = species,
                creatureName = creatureName,
                currentTotalStars = currentStars,
                currentCoins = currentCoins,
                currentTotalCardsReviewed = currentReviews,
                storedStreak = currentStreak,
                lastReviewEpochDay = lastDay,
                unlockedAchievementIds = existingAchievements,
                rating = rating,
                todayEpochDay = todayEpochDay
            )
            computedResult = result

            prefs[Keys.TOTAL_STARS] = result.newTotalStars
            prefs[Keys.COINS] = result.newCoins
            prefs[Keys.TOTAL_CARDS_REVIEWED] = result.newTotalCardsReviewed
            prefs[Keys.CURRENT_STREAK] = result.newStreak
            prefs[Keys.LAST_REVIEW_DAY] = todayEpochDay
            prefs[Keys.LAST_OPENED_DAY] = todayEpochDay

            if (!isTutorialReview && updatedCheekyState != null) {
                prefs[Keys.CHEEKY_EASY_STREAK] = updatedCheekyState.consecutiveEasyCount
            }
            if (updatedPoolKey != null && updatedPoolState != null) {
                prefs[Keys.deckKey(updatedPoolKey)] = updatedPoolState.serialize()
            }

            if (result.newlyUnlockedAchievements.isNotEmpty()) {
                val newAchIds = result.newlyUnlockedAchievements.map { it.id }.toSet()
                val newRewardItems = result.newlyUnlockedAchievements.flatMap { ach ->
                    listOf(ach.rewardItemId) + ShopCatalog.ITEMS.filter { it.achievementRequirement == ach }.map { it.id }
                }.toSet()
                prefs[Keys.UNLOCKED_ACHIEVEMENTS] = existingAchievements + newAchIds
                prefs[Keys.UNLOCKED_ITEMS] = existingItems + newRewardItems
            }
        }
        return computedResult!!
    }

    suspend fun buyItem(item: CollectibleItem): BuyItemOutcome {
        var outcome = BuyItemOutcome.NOT_ENOUGH_COINS
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            val existingItems = ((prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) intersect VALID_CATALOG_ITEM_IDS) +
                ShopCatalog.STARTER_UNLOCKED_IDS
            if (item.id in existingItems) {
                outcome = BuyItemOutcome.ALREADY_OWNED
                return@edit
            }
            if (item.isAchievementExclusive) {
                outcome = BuyItemOutcome.ACHIEVEMENT_LOCKED
                return@edit
            }
            val currentCoins = (prefs[Keys.COINS] ?: (prefs[Keys.TOTAL_STARS] ?: 0)).coerceAtLeast(0)
            if (currentCoins < item.priceCoins) {
                outcome = BuyItemOutcome.NOT_ENOUGH_COINS
                return@edit
            }

            prefs[Keys.COINS] = currentCoins - item.priceCoins
            prefs[Keys.UNLOCKED_ITEMS] = existingItems + item.id
            applyEquipInMutablePrefs(prefs, item, equip = true)
            outcome = BuyItemOutcome.SUCCESS
        }
        return outcome
    }

    suspend fun toggleOrEquipItem(item: CollectibleItem) {
        context.rewardDataStore.edit { prefs ->
            val unlocked = (prefs[Keys.UNLOCKED_ITEMS] ?: emptySet()) + ShopCatalog.STARTER_UNLOCKED_IDS
            if (item.id !in unlocked) return@edit

            val currentlyEquipped = when (item.category) {
                ItemCategory.HAT -> prefs[Keys.EQUIPPED_HAT] == item.id
                ItemCategory.GLASSES -> prefs[Keys.EQUIPPED_GLASSES] == item.id
                ItemCategory.CAPE -> prefs[Keys.EQUIPPED_CAPE] == item.id
                ItemCategory.ACCESSORY -> prefs[Keys.EQUIPPED_ACCESSORY] == item.id
                ItemCategory.BACKGROUND -> (prefs[Keys.EQUIPPED_BACKGROUND] ?: ShopCatalog.DEFAULT_BACKGROUND_ID) == item.id
            }
            if (item.category == ItemCategory.BACKGROUND) {
                applyEquipInMutablePrefs(prefs, item, equip = true)
            } else {
                applyEquipInMutablePrefs(prefs, item, equip = !currentlyEquipped)
            }
        }
    }

    private fun applyEquipInMutablePrefs(
        prefs: MutablePreferences,
        item: CollectibleItem,
        equip: Boolean
    ) {
        when (item.category) {
            ItemCategory.HAT -> if (equip) prefs[Keys.EQUIPPED_HAT] = item.id else prefs.remove(Keys.EQUIPPED_HAT)
            ItemCategory.GLASSES -> if (equip) prefs[Keys.EQUIPPED_GLASSES] = item.id else prefs.remove(Keys.EQUIPPED_GLASSES)
            ItemCategory.CAPE -> if (equip) prefs[Keys.EQUIPPED_CAPE] = item.id else prefs.remove(Keys.EQUIPPED_CAPE)
            ItemCategory.ACCESSORY -> if (equip) prefs[Keys.EQUIPPED_ACCESSORY] = item.id else prefs.remove(Keys.EQUIPPED_ACCESSORY)
            ItemCategory.BACKGROUND -> prefs[Keys.EQUIPPED_BACKGROUND] = if (equip) item.id else ShopCatalog.DEFAULT_BACKGROUND_ID
        }
    }

    suspend fun adminAddStars(amount: Int): Int {
        var updated = 0
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            val current = (prefs[Keys.TOTAL_STARS] ?: 0).coerceAtLeast(0)
            updated = (current + amount).coerceAtLeast(0)
            prefs[Keys.TOTAL_STARS] = updated
        }
        return updated
    }

    suspend fun adminSetStars(total: Int): Int {
        val safeTotal = total.coerceAtLeast(0)
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.TOTAL_STARS] = safeTotal
        }
        return safeTotal
    }

    suspend fun adminAddCoins(amount: Int): Int {
        var updated = 0
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            val current = (prefs[Keys.COINS] ?: (prefs[Keys.TOTAL_STARS] ?: 0)).coerceAtLeast(0)
            updated = (current + amount).coerceAtLeast(0)
            prefs[Keys.COINS] = updated
        }
        return updated
    }

    suspend fun adminSetCoins(total: Int): Int {
        val safeTotal = total.coerceAtLeast(0)
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.COINS] = safeTotal
        }
        return safeTotal
    }

    suspend fun adminSetCreatureStage(stage: Int): Int {
        val targetStars = when (stage) {
            1 -> 0
            2 -> G5GameConfig.STAGE_2_BABY_STARS
            3 -> G5GameConfig.STAGE_3_KID_STARS
            4 -> G5GameConfig.STAGE_4_TEEN_STARS
            5 -> G5GameConfig.STAGE_5_GROWN_STARS
            6 -> G5GameConfig.STAGE_6_LEGENDARY_STARS
            else -> 0
        }
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.TOTAL_STARS] = targetStars
        }
        return targetStars
    }

    suspend fun adminUnlockAllItems(): Set<String> {
        val allCatalogIds = ShopCatalog.ITEMS.map { it.id }.toSet() + ShopCatalog.STARTER_UNLOCKED_IDS
        context.rewardDataStore.edit { prefs ->
            sanitizeAndMigrate(prefs)
            prefs[Keys.UNLOCKED_ITEMS] = allCatalogIds
        }
        return allCatalogIds
    }

    suspend fun adminResetItemsToNormal(): Set<String> {
        var normalUnlocked: Set<String> = emptySet()
        context.rewardDataStore.edit { prefs ->
            val earnedFromAchievements: Set<String> = (prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet<String>())
                .mapNotNull { achId: String -> AchievementId.entries.firstOrNull { it.id == achId } }
                .flatMap { ach: AchievementId ->
                    listOf(ach.rewardItemId) + ShopCatalog.ITEMS.filter { it.achievementRequirement == ach }.map { it.id }
                }.toSet()
            normalUnlocked = ShopCatalog.STARTER_UNLOCKED_IDS + earnedFromAchievements
            prefs[Keys.UNLOCKED_ITEMS] = normalUnlocked

            listOf(
                Keys.EQUIPPED_HAT,
                Keys.EQUIPPED_GLASSES,
                Keys.EQUIPPED_CAPE,
                Keys.EQUIPPED_ACCESSORY
            ).forEach { key ->
                val id = prefs[key]
                if (id != null && id !in normalUnlocked) {
                    prefs.remove(key)
                }
            }
            val bg = prefs[Keys.EQUIPPED_BACKGROUND]
            if (bg != null && bg !in normalUnlocked) {
                prefs[Keys.EQUIPPED_BACKGROUND] = ShopCatalog.DEFAULT_BACKGROUND_ID
            }
        }
        return normalUnlocked
    }
}
