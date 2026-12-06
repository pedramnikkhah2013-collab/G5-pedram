package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FlashcardRepository
import com.example.data.local.BuyItemOutcome
import com.example.data.local.FlashcardEntity
import com.example.data.local.G5Database
import com.example.data.local.ReminderPreferences
import com.example.data.local.ReminderSettings
import com.example.data.local.ReviewLogEntity
import com.example.data.local.RewardPreferences
import com.example.domain.AchievementId
import com.example.domain.CheekyReactionType
import com.example.domain.CheekyTeaseEngine
import com.example.domain.CheekyTrackerState
import com.example.domain.CollectibleItem
import com.example.domain.CreatureProgress
import com.example.domain.CreatureSpecies
import com.example.domain.CreatureStageSpec
import com.example.domain.EquippedLoadout
import com.example.domain.G5GameConfig
import com.example.domain.GeeMood
import com.example.domain.LinePoolState
import com.example.domain.RewardConfig
import com.example.domain.RewardEngine
import com.example.domain.ReviewRating
import com.example.domain.ScreenHintId
import com.example.domain.ShopCatalog
import com.example.domain.StatisticsEngine
import com.example.domain.StatisticsSummary
import com.example.domain.StoryCatalog
import com.example.domain.TutorialCatalog
import com.example.domain.TutorialState
import com.example.domain.TutorialStep
import com.example.feedback.FeedbackManager
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.components.GeeAnimationCue
import com.example.util.currentLocalEpochDay
import com.example.util.toPersianDigits
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class MainTab {
    BOX,
    CARDS,
    STATISTICS,
    COLLECTION,
    SETTINGS
}

enum class CardsFilter {
    ALL,
    DUE_NOW
}

data class StarFeedEvent(
    val id: Long,
    val starsEarned: Int,
    val rating: ReviewRating
)

data class CheekyReactionBannerEvent(
    val id: Long,
    val type: CheekyReactionType,
    val message: String,
    val isEgg: Boolean
)

data class EvolutionDialogState(
    val newStage: CreatureStageSpec,
    val hatched: Boolean
)

private data class NavUiSubState(
    val showSplash: Boolean,
    val showIntroStory: Boolean,
    val remindersDeniedFollowup: Boolean,
    val selectedTab: MainTab,
    val cardsFilter: CardsFilter,
    val searchQuery: String,
    val reviewSession: ReviewSessionState?,
    val nowMillis: Long
)

private data class InteractiveCreatureSubState(
    val streakEncouragement: String?,
    val lastStarFeed: StarFeedEvent?,
    val pendingEvolution: EvolutionDialogState?,
    val pendingAchievement: AchievementId?,
    val welcomeBackGiftCoins: Int,
    val customHomeBubble: String?,
    val homeCue: GeeAnimationCue,
    val homeCueTriggerId: Long,
    val shopReactionText: String?,
    val cheekyReactionBanner: CheekyReactionBannerEvent? = null
)

data class ReviewSessionState(
    val queue: List<FlashcardEntity>,
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val questionShownAtMillis: Long = System.currentTimeMillis(),
    val revealDurationMs: Long = Long.MAX_VALUE,
    val reviewedCount: Int = 0,
    val hardCount: Int = 0,
    val mediumCount: Int = 0,
    val easyCount: Int = 0,
    val starsEarnedInSession: Int = 0,
    val isCompleted: Boolean = false
) {
    val currentCard: FlashcardEntity?
        get() = queue.getOrNull(currentIndex)
}

data class MainUiState(
    val showSplash: Boolean = true,
    val splashMessage: String = "جعبه‌ی چوبی جی ۵ آماده‌ی مروره... 📦",
    val isLoading: Boolean = true,
    val selectedTab: MainTab = MainTab.BOX,
    val chosenSpecies: CreatureSpecies? = null,
    val creatureName: String = "",
    val allCards: List<FlashcardEntity> = emptyList(),
    val newCardsCount: Int = 0,
    val dueCards: List<FlashcardEntity> = emptyList(),
    val nextUpcomingDueAtMillis: Long? = null,
    val cardsFilter: CardsFilter = CardsFilter.ALL,
    val searchQuery: String = "",
    val nowMillis: Long = System.currentTimeMillis(),
    val reviewSession: ReviewSessionState? = null,
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val creatureProgress: CreatureProgress = RewardEngine.computeCreatureProgress(0, 0, 0),
    val geeMood: GeeMood = GeeMood.COZY,
    val unlockedItemIds: Set<String> = ShopCatalog.STARTER_UNLOCKED_IDS,
    val unlockedAchievementIds: Set<String> = emptySet(),
    val equippedLoadout: EquippedLoadout = EquippedLoadout(),
    val currentStreak: Int = 0,
    val streakEncouragement: String? = null,
    val homeGeeMessage: String = "تخم مرموز توی جعبه‌ی جی ۵ می‌درخشه! ✨",
    val homeGeeCue: GeeAnimationCue = GeeAnimationCue.IDLE,
    val homeGeeCueTriggerId: Long = 0L,
    val lastStarFeed: StarFeedEvent? = null,
    val pendingEvolution: EvolutionDialogState? = null,
    val pendingAchievement: AchievementId? = null,
    val welcomeBackGiftCoins: Int = 0,
    val shopReactionText: String? = null,
    val cheekyReactionBanner: CheekyReactionBannerEvent? = null,
    val cheekyTrackerState: CheekyTrackerState = CheekyTrackerState(),
    val showIntroStory: Boolean = false,
    val tutorialState: TutorialState = TutorialState(),
    val statisticsSummary: StatisticsSummary = StatisticsSummary()
) {
    val companionDisplayName: String
        get() = when {
            chosenSpecies == null -> "جعبه جی ۵"
            creatureProgress.currentStage.stage <= 1 -> chosenSpecies.eggTitlePersian
            creatureName.isNotBlank() -> creatureName
            else -> chosenSpecies.speciesLabelPersian
        }

    val filteredCards: List<FlashcardEntity>
        get() {
            val base = when (cardsFilter) {
                CardsFilter.ALL -> allCards
                CardsFilter.DUE_NOW -> allCards.filter { it.dueAtMillis <= nowMillis }
            }
            val query = searchQuery.trim()
            return if (query.isEmpty()) {
                base
            } else {
                base.filter {
                    it.question.contains(query, ignoreCase = true) ||
                        it.answer.contains(query, ignoreCase = true)
                }
            }
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FlashcardRepository
    private val reminderPreferences: ReminderPreferences
    private val rewardPreferences: RewardPreferences

    private val _showSplash = MutableStateFlow(true)
    private val _showIntroStory = MutableStateFlow(false)
    private val _remindersDeniedFollowup = MutableStateFlow(false)
    private val initialCachedSpecies: CreatureSpecies? = readCachedSpecies(application)
    private val initialCachedHatched: Boolean = readCachedHasHatched(application)
    private val initialCachedStage: Int = readCachedStage(application)
    private val splashGreeting: String = pickFreshSplashMessage(
        app = application,
        species = initialCachedSpecies,
        hasHatched = initialCachedHatched
    )

    private val _selectedTab = MutableStateFlow(MainTab.BOX)
    private val _cardsFilter = MutableStateFlow(CardsFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _reviewSession = MutableStateFlow<ReviewSessionState?>(null)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    private val _streakEncouragement = MutableStateFlow<String?>(null)
    private val _lastStarFeed = MutableStateFlow<StarFeedEvent?>(null)
    private val _pendingEvolution = MutableStateFlow<EvolutionDialogState?>(null)
    private val _pendingAchievement = MutableStateFlow<AchievementId?>(null)
    private val _welcomeBackGiftCoins = MutableStateFlow(0)
    private val _customHomeBubble = MutableStateFlow<String?>(null)
    private val _homeCue = MutableStateFlow(GeeAnimationCue.IDLE)
    private val _homeCueTriggerId = MutableStateFlow(0L)
    private val _shopReactionText = MutableStateFlow<String?>(null)
    private val _cheekyReactionBanner = MutableStateFlow<CheekyReactionBannerEvent?>(null)

    private val _errorMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val errorMessage: SharedFlow<String> = _errorMessage.asSharedFlow()

    private var lastShopQuote: String? = null
    private var inMemoryCheekyState: CheekyTrackerState? = null
    private val inMemoryLineDecks: MutableMap<String, LinePoolState> = mutableMapOf()
    private val pendingTapDeckSaves: MutableMap<String, LinePoolState> = mutableMapOf()
    private val tapDeckLock = Any()
    private val tapPersistMutex = Mutex()
    private val reviewPersistMutex = Mutex()
    @Volatile
    private var lineDecksLoaded: Boolean = false
    private var tapDeckPersistJob: Job? = null
    private var lastTapBubbleChangeAtMs: Long? = null
    private var tapBubbleAutoClearJob: Job? = null
    internal var tapClockMillis: () -> Long = { System.currentTimeMillis() }
    private var cheekyAutoDismissJob: Job? = null
    private var tutorialStarTransitionJob: Job? = null
    @Volatile
    private var tutorialStarTransitionInProgress: Boolean = false
    private var isForeground: Boolean = true

    private data class StatsMemoKey(
        val cards: List<FlashcardEntity>,
        val reviewLogs: List<ReviewLogEntity>,
        val todayEpochDay: Long,
        val currentStreak: Int,
        val totalStars: Int,
        val totalCardsReviewed: Int
    )

    private var cachedStatsKey: StatsMemoKey? = null
    private var cachedStatsSummary: StatisticsSummary = StatisticsSummary()

    private val navSubFlow = combine(
        _showSplash,
        _selectedTab,
        _cardsFilter,
        _searchQuery,
        _reviewSession
    ) { showSplash, tab, filter, query, session ->
        NavUiSubState(
            showSplash = showSplash,
            showIntroStory = false,
            remindersDeniedFollowup = false,
            selectedTab = tab,
            cardsFilter = filter,
            searchQuery = query,
            reviewSession = session,
            nowMillis = System.currentTimeMillis()
        )
    }.combine(_nowMillis) { nav, now ->
        nav.copy(nowMillis = now)
    }.combine(_showIntroStory) { nav, showIntro ->
        nav.copy(showIntroStory = showIntro)
    }.combine(_remindersDeniedFollowup) { nav, declined ->
        nav.copy(remindersDeniedFollowup = declined)
    }

    private val creatureSubFlow = combine(
        _streakEncouragement,
        _lastStarFeed,
        _pendingEvolution,
        _pendingAchievement,
        _welcomeBackGiftCoins
    ) { streak, starFeed, evolution, achievement, giftCoins ->
        InteractiveCreatureSubState(
            streakEncouragement = streak,
            lastStarFeed = starFeed,
            pendingEvolution = evolution,
            pendingAchievement = achievement,
            welcomeBackGiftCoins = giftCoins,
            customHomeBubble = null,
            homeCue = GeeAnimationCue.IDLE,
            homeCueTriggerId = 0L,
            shopReactionText = null,
            cheekyReactionBanner = null
        )
    }.combine(
        combine(_customHomeBubble, _homeCue, _homeCueTriggerId, _shopReactionText) { bubble, cue, tid, shop ->
            listOf(bubble, cue, tid, shop)
        }
    ) { base, extras ->
        base.copy(
            customHomeBubble = extras[0] as String?,
            homeCue = extras[1] as GeeAnimationCue,
            homeCueTriggerId = extras[2] as Long,
            shopReactionText = extras[3] as String?
        )
    }.combine(_cheekyReactionBanner) { base, banner ->
        base.copy(cheekyReactionBanner = banner)
    }

    init {
        val db = G5Database.getInstance(application)
        repository = FlashcardRepository(db.flashcardDao(), db.reviewLogDao())
        reminderPreferences = ReminderPreferences(application)
        rewardPreferences = RewardPreferences(application)

        NotificationHelper.ensureChannel(application)
        FeedbackManager.preload()
        viewModelScope.launch {
            var settings = ReminderSettings()
            var isBrandNewUser = false
            var tutorialActive = false
            var activeSpecies: CreatureSpecies? = initialCachedSpecies
            var hasHatched = initialCachedHatched
            var welcomeBackGiftCoins = 0

            try {
                settings = reminderPreferences.getSettings()
                val rewardState = rewardPreferences.getRewardState()
                if (inMemoryCheekyState == null) {
                    inMemoryCheekyState = rewardState.cheekyTrackerState
                }
                synchronized(tapDeckLock) {
                    rewardState.linePoolDecks.forEach { (key, deck) ->
                        if (key !in inMemoryLineDecks) {
                            inMemoryLineDecks[key] = deck
                        }
                    }
                    lineDecksLoaded = true
                }
                activeSpecies = rewardState.chosenSpecies
                hasHatched = RewardEngine.stageForStars(rewardState.totalStars).stage >= 2
                val currentStage = RewardEngine.stageForStars(rewardState.totalStars).stage
                activeSpecies?.let { species ->
                    cacheSpeciesState(application, species, hasHatched, currentStage)
                }

                FeedbackManager.playSplashSound(
                    species = if (hasHatched) activeSpecies else null,
                    enabled = settings.soundEnabled
                )
                if (settings.enabled) {
                    ReminderScheduler.scheduleDailyReminder(application, settings.hour, settings.minute)
                    ReminderScheduler.syncNextDueAlarmFromDatabase(application)
                }
                val openResult = rewardPreferences.recordAppOpen(currentLocalEpochDay())
                welcomeBackGiftCoins = openResult.welcomeBackGiftCoins
                val tutorial = rewardState.tutorialState
                tutorialActive = tutorial.isActive
                isBrandNewUser = !rewardState.hasSeenIntroStory &&
                    activeSpecies == null &&
                    !tutorial.completed &&
                    !tutorial.skipped &&
                    !tutorial.isActive

                if (tutorial.isActive) {
                    val recoveredStep = when {
                        tutorial.currentStep == TutorialStep.CHOOSE_EGG && activeSpecies != null ->
                            TutorialStep.CREATE_CARD
                        tutorial.currentStep in listOf(
                            TutorialStep.FIRST_REVIEW,
                            TutorialStep.RATING_HARD,
                            TutorialStep.RATING_MEDIUM,
                            TutorialStep.RATING_EASY,
                            TutorialStep.RATING_TRY
                        ) -> {
                            if (repository.getDueCountNow() > 0) TutorialStep.FIRST_REVIEW else TutorialStep.CREATE_CARD
                        }
                        else -> tutorial.currentStep
                    }
                    if (recoveredStep != tutorial.currentStep) {
                        rewardPreferences.setTutorialProgress(active = true, step = recoveredStep)
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در بارگذاری اطلاعات پیش آمد؛ برنامه با حالت امن باز شد.")
            }

            delay(G5GameConfig.SPLASH_DURATION_MS)
            _showSplash.value = false
            if (isBrandNewUser) {
                _showIntroStory.value = true
                FeedbackManager.playEggHeartbeatSound(null, settings.soundEnabled)
                FeedbackManager.vibrateLight(application, settings.vibrationEnabled)
            } else if (tutorialActive) {
                FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
            }
            syncBackgroundMusic(settings)

            if (activeSpecies != null && welcomeBackGiftCoins > 0) {
                if (hasHatched) {
                    FeedbackManager.playCreatureHappyChirp(activeSpecies, settings.soundEnabled)
                } else {
                    FeedbackManager.playEggHeartbeatSound(activeSpecies, settings.soundEnabled)
                }
                _welcomeBackGiftCoins.value = welcomeBackGiftCoins
            }
        }

        // Periodic refresh every 15s so 20-minute Hard cards become due on-screen automatically
        viewModelScope.launch {
            while (true) {
                delay(G5GameConfig.REVIEW_TIME_TICK_MS)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        combine(repository.allCards, repository.allReviewLogs) { cards, logs -> cards to logs },
        reminderPreferences.settingsFlow,
        rewardPreferences.rewardStateFlow,
        navSubFlow,
        creatureSubFlow
    ) { cardsAndLogs, reminder, reward, nav, interactive ->
        val (cards, reviewLogs) = cardsAndLogs
        val now = nav.nowMillis
        val todayEpochDay = currentLocalEpochDay(now)
        val activeStreak = RewardEngine.effectiveStreak(
            storedStreak = reward.storedStreak,
            lastReviewEpochDay = reward.lastReviewEpochDay,
            todayEpochDay = todayEpochDay
        )
        val progress = RewardEngine.computeCreatureProgress(
            totalStars = reward.totalStars,
            coins = reward.coins,
            totalCardsReviewed = reward.totalCardsReviewed
        )
        val mood = RewardEngine.computeMood(
            lastReviewEpochDay = reward.lastReviewEpochDay,
            lastOpenedEpochDay = reward.lastOpenedEpochDay,
            todayEpochDay = todayEpochDay
        )

        val species = reward.chosenSpecies
        val defaultBubble = when {
            species == null -> "توی جعبه‌ی چوبیِ جی ۵ منتظرتیم!"
            progress.currentStage.stage <= 1 ->
                "${species.eggTitlePersian} در جعبه‌ی جی ۵ می‌لرزد و می‌درخشد! ✨"
            mood == GeeMood.SLEEPY ->
                "خمیازه... بیا یه کارت مرور کنیم تا بیدار بشم! 💤"
            else ->
                "توی جعبه‌ی جی ۵ کنارتم؛ برای بازی لمسم کن! ✨"
        }

        val newCardsCount = cards.count { it.reviewCount == 0 }
        val due = cards.filter { it.dueAtMillis <= now }
            .sortedWith(
                compareBy<FlashcardEntity> { if (it.reviewCount == 0) 0 else 1 }
                    .thenBy { it.dueAtMillis }
                    .thenBy { it.createdAtMillis }
            )
        val nextUpcomingDue = cards.filter { it.dueAtMillis > now }
            .minOfOrNull { it.dueAtMillis }

        val statsKey = StatsMemoKey(
            cards = cards,
            reviewLogs = reviewLogs,
            todayEpochDay = todayEpochDay,
            currentStreak = activeStreak,
            totalStars = reward.totalStars,
            totalCardsReviewed = reward.totalCardsReviewed
        )
        val statisticsSummary = if (cachedStatsKey == statsKey) {
            cachedStatsSummary
        } else {
            StatisticsEngine.compute(
                cards = cards,
                reviewLogs = reviewLogs,
                todayEpochDay = todayEpochDay,
                currentStreak = activeStreak,
                totalMemoryStars = reward.totalStars,
                totalCardsReviewedFallback = reward.totalCardsReviewed
            ).also {
                cachedStatsKey = statsKey
                cachedStatsSummary = it
            }
        }

        MainUiState(
            showSplash = nav.showSplash,
            splashMessage = splashGreeting,
            isLoading = false,
            selectedTab = nav.selectedTab,
            chosenSpecies = species,
            creatureName = reward.creatureName,
            allCards = cards,
            newCardsCount = newCardsCount,
            dueCards = due,
            nextUpcomingDueAtMillis = nextUpcomingDue,
            cardsFilter = nav.cardsFilter,
            searchQuery = nav.searchQuery,
            nowMillis = now,
            reviewSession = nav.reviewSession,
            reminderSettings = reminder,
            creatureProgress = progress,
            geeMood = mood,
            unlockedItemIds = reward.unlockedItemIds,
            unlockedAchievementIds = reward.unlockedAchievementIds,
            equippedLoadout = reward.equippedLoadout,
            currentStreak = activeStreak,
            streakEncouragement = interactive.streakEncouragement,
            homeGeeMessage = interactive.customHomeBubble ?: defaultBubble,
            homeGeeCue = interactive.homeCue,
            homeGeeCueTriggerId = interactive.homeCueTriggerId,
            lastStarFeed = interactive.lastStarFeed,
            pendingEvolution = interactive.pendingEvolution,
            pendingAchievement = interactive.pendingAchievement,
            welcomeBackGiftCoins = interactive.welcomeBackGiftCoins,
            shopReactionText = interactive.shopReactionText,
            cheekyReactionBanner = interactive.cheekyReactionBanner,
            cheekyTrackerState = inMemoryCheekyState ?: reward.cheekyTrackerState,
            showIntroStory = nav.showIntroStory,
            tutorialState = reward.tutorialState.copy(remindersDeniedFollowup = nav.remindersDeniedFollowup),
            statisticsSummary = statisticsSummary
        ).also {
            synchronized(tapDeckLock) {
                reward.linePoolDecks.forEach { (key, persistedDeck) ->
                    if (key !in inMemoryLineDecks) {
                        inMemoryLineDecks[key] = persistedDeck
                    }
                }
                lineDecksLoaded = true
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(
            splashMessage = splashGreeting,
            chosenSpecies = initialCachedSpecies,
            creatureProgress = RewardEngine.computeCreatureProgress(
                totalStars = if (initialCachedHatched) com.example.domain.RewardConfig.STAGE_2_BABY_STARS else 0,
                coins = 0,
                totalCardsReviewed = 0
            ).let { base ->
                if (initialCachedHatched && initialCachedStage >= 2) {
                    val stageStars = com.example.domain.RewardConfig.CREATURE_STAGES
                        .firstOrNull { it.stage == initialCachedStage }?.minStars ?: com.example.domain.RewardConfig.STAGE_2_BABY_STARS
                    RewardEngine.computeCreatureProgress(stageStars, 0, 0)
                } else {
                    base
                }
            }
        )
    )

    private fun readCachedSpecies(app: Application): CreatureSpecies? {
        val prefs = app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE)
        return CreatureSpecies.fromId(prefs.getString("last_species_id", null))
    }

    private fun readCachedHasHatched(app: Application): Boolean {
        val prefs = app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("last_has_hatched", false)
    }

    private fun readCachedStage(app: Application): Int {
        val prefs = app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("last_stage", 1)
    }

    private fun cacheSpeciesState(
        app: Application,
        species: CreatureSpecies,
        hasHatched: Boolean,
        stage: Int
    ) {
        app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("last_species_id", species.id)
            .putBoolean("last_has_hatched", hasHatched)
            .putInt("last_stage", stage)
            .apply()
    }

    private fun pickFreshSplashMessage(
        app: Application,
        species: CreatureSpecies?,
        hasHatched: Boolean
    ): String {
        val pool = when {
            species != null && hasHatched -> StoryCatalog.voiceFor(species).loadingMessages
            species != null -> StoryCatalog.EGG_LOADING_MESSAGES
            else -> StoryCatalog.NEUTRAL_LOADING_MESSAGES
        }
        val prefs = app.getSharedPreferences("g5_splash_prefs", Context.MODE_PRIVATE)
        val lastText = prefs.getString("last_message_text", null)
        val chosen = StoryCatalog.pickRandomLine(pool, lastText)
        prefs.edit().putString("last_message_text", chosen).apply()
        return chosen
    }

    private fun syncBackgroundMusic(settings: ReminderSettings = uiState.value.reminderSettings) {
        val shouldPlay = isForeground &&
            settings.bgMusicEnabled &&
            !_showSplash.value &&
            !_showIntroStory.value &&
            uiState.value.chosenSpecies != null &&
            _reviewSession.value == null &&
            (_selectedTab.value == MainTab.BOX || _selectedTab.value == MainTab.SETTINGS)
        FeedbackManager.setBackgroundMusicActive(shouldPlay)
    }

    fun onForegroundStateChanged(foreground: Boolean) {
        isForeground = foreground
        if (foreground) {
            refreshNow()
        }
        syncBackgroundMusic()
    }

    override fun onCleared() {
        FeedbackManager.setBackgroundMusicActive(false)
        super.onCleared()
    }

    fun triggerButtonHaptic() {
        val appContext = getApplication<Application>()
        FeedbackManager.vibrateLight(
            context = appContext,
            enabled = uiState.value.reminderSettings.vibrationEnabled
        )
    }

    fun refreshNow() {
        _nowMillis.value = System.currentTimeMillis()
    }

    fun inspectEgg(species: CreatureSpecies) {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.playEggHeartbeatSound(species, settings.soundEnabled)
        FeedbackManager.vibrateEggHeartbeat(appContext, species, settings.vibrationEnabled)
    }

    fun confirmChosenEgg(species: CreatureSpecies) {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        val inEggTutorial = state.tutorialState.isActive && state.tutorialState.currentStep == TutorialStep.CHOOSE_EGG
        cacheSpeciesState(appContext, species, hasHatched = false, stage = 1)
        FeedbackManager.playEggHeartbeatSound(species, settings.soundEnabled)
        FeedbackManager.vibrateEggHeartbeat(appContext, species, settings.vibrationEnabled)
        _homeCue.value = GeeAnimationCue.HEARTBEAT
        _homeCueTriggerId.value = System.nanoTime()
        viewModelScope.launch {
            try {
                rewardPreferences.chooseEggSpecies(species)
                if (inEggTutorial) {
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.CREATE_CARD)
                    delay(240L)
                    FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
                }
                syncBackgroundMusic(settings)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("خطا در ثبت انتخاب تخم؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun selectTab(tab: MainTab) {
        triggerButtonHaptic()
        _selectedTab.value = tab
        if (tab != MainTab.COLLECTION) {
            _shopReactionText.value = null
        }
        syncBackgroundMusic()
    }

    private fun showTapBubbleForDuration(line: String) {
        _customHomeBubble.value = line
        tapBubbleAutoClearJob?.cancel()
        tapBubbleAutoClearJob = viewModelScope.launch {
            delay(G5GameConfig.TAP_BUBBLE_DURATION_MS)
            if (_customHomeBubble.value == line) {
                _customHomeBubble.value = null
            }
        }
    }

    fun onTapGee() {
        val state = uiState.value
        val species = state.chosenSpecies ?: return
        val appContext = getApplication<Application>()
        val soundEnabled = state.reminderSettings.soundEnabled
        val vibrationEnabled = state.reminderSettings.vibrationEnabled
        val stage = state.creatureProgress.currentStage.stage
        val voice = StoryCatalog.voiceFor(species)

        if (stage <= 1) {
            FeedbackManager.playEggHeartbeatSound(species, soundEnabled)
            FeedbackManager.vibrateEggHeartbeat(appContext, species, vibrationEnabled)
            _homeCue.value = GeeAnimationCue.HEARTBEAT
            _homeCueTriggerId.value = System.nanoTime()
            showTapBubbleForDuration("${species.eggTitlePersian}: ${species.eggHintPersian}")
            return
        }

        val isSleepy = state.geeMood == GeeMood.SLEEPY
        if (isSleepy) {
            FeedbackManager.playCreatureSleepyChirp(species, soundEnabled)
        } else {
            FeedbackManager.playCreatureTapSound(species, soundEnabled)
        }
        FeedbackManager.vibrateLight(appContext, vibrationEnabled)
        _homeCue.value = GeeAnimationCue.GIGGLE
        _homeCueTriggerId.value = System.nanoTime()

        val now = tapClockMillis()
        val shouldAdvanceBubble = synchronized(tapDeckLock) {
            val prev = lastTapBubbleChangeAtMs
            if (prev != null && (now - prev) < G5GameConfig.TAP_BUBBLE_COOLDOWN_MS) {
                false
            } else {
                lastTapBubbleChangeAtMs = now
                true
            }
        }
        if (!shouldAdvanceBubble) {
            return
        }

        val poolKey = if (isSleepy) {
            StoryCatalog.sleepyPoolKeyFor(species)
        } else {
            StoryCatalog.tapPoolKeyFor(species)
        }
        val pool = if (isSleepy) voice.sleepyLines else voice.tapLines

        if (lineDecksLoaded) {
            val pickResult = synchronized(tapDeckLock) {
                val currentDeck = inMemoryLineDecks[poolKey] ?: LinePoolState()
                val picked = StoryCatalog.pickFromDeck(pool, currentDeck)
                inMemoryLineDecks[poolKey] = picked.nextState
                picked
            }
            showTapBubbleForDuration(pickResult.line)
            scheduleTapDeckPersist(poolKey, pickResult.nextState)
        } else {
            viewModelScope.launch {
                val pickResult = synchronized(tapDeckLock) {
                    val currentDeck = inMemoryLineDecks[poolKey] ?: LinePoolState()
                    val picked = StoryCatalog.pickFromDeck(pool, currentDeck)
                    inMemoryLineDecks[poolKey] = picked.nextState
                    picked
                }
                val persistedDecks = runCatching { rewardPreferences.getRewardState().linePoolDecks }
                    .getOrDefault(emptyMap())
                val resolvedPick = synchronized(tapDeckLock) {
                    persistedDecks.forEach { (key, deck) ->
                        if (key !in inMemoryLineDecks) {
                            inMemoryLineDecks[key] = deck
                        }
                    }
                    lineDecksLoaded = true
                    if (poolKey in persistedDecks) {
                        val picked = StoryCatalog.pickFromDeck(pool, persistedDecks.getValue(poolKey))
                        inMemoryLineDecks[poolKey] = picked.nextState
                        picked
                    } else {
                        pickResult
                    }
                }
                showTapBubbleForDuration(resolvedPick.line)
                scheduleTapDeckPersist(poolKey, resolvedPick.nextState)
            }
        }
    }

    private fun scheduleTapDeckPersist(poolKey: String, deckState: LinePoolState) {
        synchronized(tapDeckLock) {
            pendingTapDeckSaves[poolKey] = deckState
            if (tapDeckPersistJob?.isActive == true) return
            tapDeckPersistJob = viewModelScope.launch {
                while (true) {
                    val batch: List<Pair<String, LinePoolState>> = synchronized(tapDeckLock) {
                        if (pendingTapDeckSaves.isEmpty()) {
                            tapDeckPersistJob = null
                            emptyList()
                        } else {
                            pendingTapDeckSaves.entries.map { it.key to it.value }.also {
                                pendingTapDeckSaves.clear()
                            }
                        }
                    }
                    if (batch.isEmpty()) break
                    tapPersistMutex.withLock {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                            batch.forEach { (key, state) ->
                                runCatching {
                                    rewardPreferences.saveLinePoolDeck(key, state)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    internal fun hasPendingTapSavesForTesting(): Boolean = synchronized(tapDeckLock) {
        pendingTapDeckSaves.isNotEmpty() || tapDeckPersistJob?.isActive == true
    }

    fun dismissWelcomeBackGift() {
        triggerButtonHaptic()
        _welcomeBackGiftCoins.value = 0
    }

    fun dismissEvolutionWithName(enteredName: String?) {
        triggerButtonHaptic()
        viewModelScope.launch {
            try {
                if (!enteredName.isNullOrBlank()) {
                    rewardPreferences.setCreatureName(enteredName)
                }
                _pendingEvolution.value = null
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _pendingEvolution.value = null
                _errorMessage.tryEmit("مشکلی در ذخیره نام همراه‌ت پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun dismissAchievementDialog() {
        triggerButtonHaptic()
        _pendingAchievement.value = null
    }

    fun updateFilter(filter: CardsFilter) {
        triggerButtonHaptic()
        _cardsFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun startDueReviewSession() {
        triggerButtonHaptic()
        refreshNow()
        val now = System.currentTimeMillis()
        val due = uiState.value.allCards.filter { it.dueAtMillis <= now }
            .sortedWith(
                compareBy<FlashcardEntity> { if (it.reviewCount == 0) 0 else 1 }
                    .thenBy { it.dueAtMillis }
                    .thenBy { it.createdAtMillis }
            )
        if (due.isEmpty()) return
        _lastStarFeed.value = null
        cheekyAutoDismissJob?.cancel()
        _cheekyReactionBanner.value = null
        _reviewSession.value = ReviewSessionState(
            queue = due,
            questionShownAtMillis = now
        )
        syncBackgroundMusic()
    }

    fun revealAnswer() {
        val state = uiState.value
        val settings = state.reminderSettings
        val appContext = getApplication<Application>()
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playCardFlipSound(settings.soundEnabled)
        val now = System.currentTimeMillis()
        _reviewSession.update { current ->
            if (current == null) {
                null
            } else if (current.isAnswerRevealed) {
                current
            } else {
                val duration = (now - current.questionShownAtMillis).coerceAtLeast(0L)
                current.copy(
                    isAnswerRevealed = true,
                    revealDurationMs = duration
                )
            }
        }
        if (state.tutorialState.isActive && state.tutorialState.currentStep == TutorialStep.FIRST_REVIEW) {
            viewModelScope.launch {
                rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.RATING_HARD)
                FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
            }
        }
    }

    fun rateCurrentCard(rating: ReviewRating) {
        if (tutorialStarTransitionInProgress) return
        val session = _reviewSession.value ?: return
        val card = session.currentCard ?: return
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        val species = state.chosenSpecies
        val earnedStars = RewardEngine.starsForRating(rating)
        val preHatch = state.creatureProgress.currentStage.stage <= 1
        val isTutorialReview = state.tutorialState.isActive &&
            state.tutorialState.currentStep == TutorialStep.RATING_TRY

        var updatedCheekyState: CheekyTrackerState? = null
        var updatedPoolKey: String? = null
        var updatedPoolState: LinePoolState? = null

        if (isTutorialReview) {
            tutorialStarTransitionInProgress = true
            FeedbackManager.vibrateEatStar(appContext, settings.vibrationEnabled)
            FeedbackManager.playEatStarSound(species, settings.soundEnabled)
            cheekyAutoDismissJob?.cancel()
            _cheekyReactionBanner.value = null
        } else {
            val currentTracker = inMemoryCheekyState ?: state.cheekyTrackerState
            val cheekyEval = CheekyTeaseEngine.evaluateReview(
                state = currentTracker,
                rating = rating,
                teasingEnabled = settings.teasingEnabled
            )
            inMemoryCheekyState = cheekyEval.updatedState
            updatedCheekyState = cheekyEval.updatedState

            val isTease = cheekyEval.reactionType == CheekyReactionType.TEASE
            val poolKey = StoryCatalog.poolKeyFor(species, isEgg = preHatch, isTease = isTease)
            val pool = if (isTease) {
                StoryCatalog.teasePoolFor(species, isEgg = preHatch)
            } else {
                StoryCatalog.normalPoolFor(species, isEgg = preHatch)
            }
            val pickResult = synchronized(tapDeckLock) {
                val picked = StoryCatalog.pickFromDeck(
                    pool = pool,
                    deckState = inMemoryLineDecks[poolKey] ?: LinePoolState()
                )
                inMemoryLineDecks[poolKey] = picked.nextState
                picked
            }
            updatedPoolKey = poolKey
            updatedPoolState = pickResult.nextState

            val bannerId = System.nanoTime()
            if (isTease) {
                FeedbackManager.vibrateCheekyDoubleTap(appContext, settings.vibrationEnabled)
                FeedbackManager.playCreatureTeaseSound(species, isEgg = preHatch, enabled = settings.soundEnabled)
            } else {
                FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
                FeedbackManager.playCreatureNormalLineSound(species, isEgg = preHatch, enabled = settings.soundEnabled)
            }

            _cheekyReactionBanner.value = CheekyReactionBannerEvent(
                id = bannerId,
                type = cheekyEval.reactionType,
                message = pickResult.line,
                isEgg = preHatch
            )
            cheekyAutoDismissJob?.cancel()
            cheekyAutoDismissJob = viewModelScope.launch {
                delay(G5GameConfig.CHEEKY_BANNER_DURATION_MS)
                if (_cheekyReactionBanner.value?.id == bannerId) {
                    _cheekyReactionBanner.value = null
                }
            }
        }

        val nextIndex = session.currentIndex + 1
        val isDone = nextIndex >= session.queue.size

        _lastStarFeed.value = StarFeedEvent(
            id = System.nanoTime(),
            starsEarned = earnedStars,
            rating = rating
        )

        val persistJob = viewModelScope.launch {
            try {
                val rewardResult = reviewPersistMutex.withLock {
                    repository.submitReview(card, rating)
                    val now = System.currentTimeMillis()
                    val res = rewardPreferences.recordReview(
                        rating = rating,
                        todayEpochDay = currentLocalEpochDay(now),
                        updatedCheekyState = updatedCheekyState,
                        updatedPoolKey = updatedPoolKey,
                        updatedPoolState = updatedPoolState,
                        isTutorialReview = isTutorialReview
                    )
                    _nowMillis.value = now
                    res
                }
                if (species != null) {
                    cacheSpeciesState(
                        appContext,
                        species,
                        hasHatched = rewardResult.newStage.stage >= 2,
                        stage = rewardResult.newStage.stage
                    )
                }
                tapBubbleAutoClearJob?.cancel()
                _customHomeBubble.value = null

                if (rewardResult.streakEncouragementPersian != null && !isTutorialReview) {
                    _streakEncouragement.value = rewardResult.streakEncouragementPersian
                }

                if (settings.enabled) {
                    ReminderScheduler.syncNextDueAlarmFromDatabase(appContext)
                }

                if (isTutorialReview) {
                    // Let user watch the memory star fly into the egg before stepping back to Home
                    delay(760L)
                    _lastStarFeed.value = null
                    _reviewSession.value = null
                    _selectedTab.value = MainTab.BOX
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.STARS_AND_COINS)
                    FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
                    syncBackgroundMusic(settings)
                } else if (rewardResult.evolved) {
                    delay(380L)
                    _pendingEvolution.value = EvolutionDialogState(
                        newStage = rewardResult.newStage,
                        hatched = rewardResult.hatched
                    )
                    if (rewardResult.hatched) {
                        FeedbackManager.playHatchSound(species, settings.soundEnabled)
                    } else {
                        FeedbackManager.playLevelUpSound(settings.soundEnabled)
                    }
                    FeedbackManager.vibrateLevelUpCelebration(appContext, settings.vibrationEnabled)
                } else if (rewardResult.newlyUnlockedAchievements.isNotEmpty()) {
                    delay(380L)
                    _pendingAchievement.value = rewardResult.newlyUnlockedAchievements.first()
                    FeedbackManager.playLevelUpSound(settings.soundEnabled)
                    FeedbackManager.vibrateLevelUpCelebration(appContext, settings.vibrationEnabled)
                } else if (isDone) {
                    delay(440L)
                    FeedbackManager.playSuccessSound(settings.soundEnabled)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("خطا در ثبت نتیجه مرور؛ لطفاً دوباره امتحان کن.")
            } finally {
                if (isTutorialReview) {
                    tutorialStarTransitionInProgress = false
                }
            }
        }
        if (isTutorialReview) {
            tutorialStarTransitionJob = persistJob
        }

        if (!isTutorialReview) {
            _reviewSession.value = session.copy(
                currentIndex = nextIndex,
                isAnswerRevealed = false,
                questionShownAtMillis = System.currentTimeMillis(),
                revealDurationMs = Long.MAX_VALUE,
                reviewedCount = session.reviewedCount + 1,
                hardCount = session.hardCount + if (rating == ReviewRating.HARD) 1 else 0,
                mediumCount = session.mediumCount + if (rating == ReviewRating.MEDIUM) 1 else 0,
                easyCount = session.easyCount + if (rating == ReviewRating.EASY) 1 else 0,
                starsEarnedInSession = session.starsEarnedInSession + earnedStars,
                isCompleted = isDone
            )
        }
    }

    fun closeReviewSession() {
        triggerButtonHaptic()
        refreshNow()
        tutorialStarTransitionJob?.cancel()
        tutorialStarTransitionJob = null
        tutorialStarTransitionInProgress = false
        cheekyAutoDismissJob?.cancel()
        _cheekyReactionBanner.value = null
        _lastStarFeed.value = null
        _reviewSession.value = null

        viewModelScope.launch {
            runCatching {
                val tutorial = rewardPreferences.getRewardState().tutorialState
                if (tutorial.isActive && tutorial.currentStep in listOf(
                        TutorialStep.FIRST_REVIEW,
                        TutorialStep.RATING_HARD,
                        TutorialStep.RATING_MEDIUM,
                        TutorialStep.RATING_EASY,
                        TutorialStep.RATING_TRY
                    )
                ) {
                    val recoveredStep = if (repository.getDueCountNow() > 0) {
                        TutorialStep.FIRST_REVIEW
                    } else {
                        TutorialStep.CREATE_CARD
                    }
                    if (recoveredStep != tutorial.currentStep) {
                        rewardPreferences.setTutorialProgress(active = true, step = recoveredStep)
                    }
                }
            }
        }
        syncBackgroundMusic()
    }

    fun buyShopItem(item: CollectibleItem, onMessage: (String) -> Unit) {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        val species = state.chosenSpecies ?: CreatureSpecies.SPARK
        viewModelScope.launch {
            try {
                when (rewardPreferences.buyItem(item)) {
                    BuyItemOutcome.SUCCESS -> {
                        FeedbackManager.playBuyItemSound(settings.soundEnabled)
                        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
                        val quote = StoryCatalog.pickRandomLine(
                            StoryCatalog.voiceFor(species).shoppingLines,
                            lastShopQuote
                        )
                        lastShopQuote = quote
                        _shopReactionText.value = quote
                        onMessage("«${item.namePersian}» خریداری و آماده شد!")
                    }
                    BuyItemOutcome.NOT_ENOUGH_COINS -> {
                        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
                        onMessage("سکه کافی نداری! با مرور کارت‌های بیشتر سکه جمع کن.")
                    }
                    BuyItemOutcome.ALREADY_OWNED -> {
                        rewardPreferences.toggleOrEquipItem(item)
                    }
                    BuyItemOutcome.ACHIEVEMENT_LOCKED -> {
                        onMessage("این آیتم با تکمیل دستاورد ویژه باز می‌شود!")
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                onMessage("مشکلی در خرید یا ذخیره آیتم پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun toggleEquipItem(item: CollectibleItem) {
        triggerButtonHaptic()
        viewModelScope.launch {
            try {
                rewardPreferences.toggleOrEquipItem(item)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در تغییر پوشش پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun dismissStreakEncouragement() {
        _streakEncouragement.value = null
    }

    fun addFlashcard(question: String, answer: String) {
        triggerButtonHaptic()
        val state = uiState.value
        val inCreateTutorial = state.tutorialState.isActive &&
            state.tutorialState.currentStep == TutorialStep.CREATE_CARD
        viewModelScope.launch {
            try {
                repository.addFlashcard(question, answer)
                _nowMillis.value = System.currentTimeMillis()
                if (state.reminderSettings.enabled) {
                    ReminderScheduler.syncNextDueAlarmFromDatabase(getApplication())
                }
                if (inCreateTutorial) {
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.FIRST_REVIEW)
                    FeedbackManager.playLibrarianStepSound(state.reminderSettings.soundEnabled)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در ذخیره کارت پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun addTutorialSampleCards() {
        triggerButtonHaptic()
        val state = uiState.value
        val inCreateTutorial = state.tutorialState.isActive &&
            state.tutorialState.currentStep == TutorialStep.CREATE_CARD
        viewModelScope.launch {
            try {
                TutorialCatalog.SAMPLE_CARDS.forEach { sample ->
                    repository.addFlashcard(sample.question, sample.answer)
                }
                _nowMillis.value = System.currentTimeMillis()
                if (state.reminderSettings.enabled) {
                    ReminderScheduler.syncNextDueAlarmFromDatabase(getApplication())
                }
                if (inCreateTutorial) {
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.FIRST_REVIEW)
                    FeedbackManager.playLibrarianStepSound(state.reminderSettings.soundEnabled)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در افزودن کارت‌های نمونه پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun completeIntroStoryAndStartTutorial() {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
        _showIntroStory.value = false
        val firstStep = if (state.chosenSpecies == null) {
            TutorialStep.CHOOSE_EGG
        } else {
            TutorialStep.WELCOME
        }
        viewModelScope.launch {
            runCatching {
                rewardPreferences.markIntroStorySeen()
                rewardPreferences.setTutorialProgress(active = true, step = firstStep)
                syncBackgroundMusic(settings)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun advanceTutorialFromWelcome() {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
        val next = TutorialCatalog.nextStepAfter(
            current = TutorialStep.WELCOME,
            hasChosenEgg = state.chosenSpecies != null
        ) ?: TutorialStep.CREATE_CARD
        viewModelScope.launch {
            runCatching {
                rewardPreferences.setTutorialProgress(active = true, step = next)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun onTutorialRatingExplainStepTap() {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val current = state.tutorialState.currentStep
        val next = when (current) {
            TutorialStep.RATING_HARD -> TutorialStep.RATING_MEDIUM
            TutorialStep.RATING_MEDIUM -> TutorialStep.RATING_EASY
            TutorialStep.RATING_EASY -> TutorialStep.RATING_TRY
            else -> return
        }
        FeedbackManager.vibrateLight(appContext, state.reminderSettings.vibrationEnabled)
        FeedbackManager.playLibrarianStepSound(state.reminderSettings.soundEnabled)
        viewModelScope.launch {
            runCatching {
                rewardPreferences.setTutorialProgress(active = true, step = next)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun advanceTutorialFromTarget(expectedCurrent: TutorialStep) {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val tutorial = state.tutorialState
        if (!tutorial.isActive || tutorial.currentStep != expectedCurrent) return
        val next = TutorialCatalog.nextStepAfter(
            current = expectedCurrent,
            hasChosenEgg = state.chosenSpecies != null
        ) ?: return
        viewModelScope.launch {
            try {
                if (next == TutorialStep.FINISH) {
                    rewardPreferences.claimTutorialWelcomeGift(TutorialCatalog.TUTORIAL_WELCOME_GIFT_COINS)
                    _selectedTab.value = MainTab.BOX
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.FINISH)
                    FeedbackManager.playTutorialCelebrationSound(state.reminderSettings.soundEnabled)
                    FeedbackManager.vibrateLevelUpCelebration(appContext, state.reminderSettings.vibrationEnabled)
                } else {
                    rewardPreferences.setTutorialProgress(active = true, step = next)
                    FeedbackManager.playLibrarianStepSound(state.reminderSettings.soundEnabled)
                    FeedbackManager.vibrateLight(appContext, state.reminderSettings.vibrationEnabled)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در ذخیره مرحله آموزش پیش آمد؛ دوباره امتحان کن.")
            }
        }
    }

    fun onTutorialReminderChoice(enable: Boolean) {
        val appContext = getApplication<Application>()
        val state = uiState.value
        val settings = state.reminderSettings
        if (enable) {
            _remindersDeniedFollowup.value = false
            updateReminderSettings(enabled = true, hour = settings.hour, minute = settings.minute)
            viewModelScope.launch {
                runCatching {
                    rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.TOUR_CREATURE)
                    FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
                }.onFailure {
                    if (it is CancellationException) throw it
                }
            }
        } else {
            FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
            FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
            _remindersDeniedFollowup.value = true
        }
    }

    fun continueTutorialAfterReminderDecline() {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
        _remindersDeniedFollowup.value = false
        viewModelScope.launch {
            runCatching {
                rewardPreferences.setTutorialProgress(active = true, step = TutorialStep.TOUR_CREATURE)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun finishTutorial() {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playSuccessSound(settings.soundEnabled)
        _remindersDeniedFollowup.value = false
        _selectedTab.value = MainTab.BOX
        viewModelScope.launch {
            runCatching {
                rewardPreferences.setTutorialProgress(
                    active = false,
                    step = TutorialStep.FINISH,
                    completed = true
                )
                syncBackgroundMusic(settings)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun skipTutorial() {
        val appContext = getApplication<Application>()
        val state = uiState.value
        FeedbackManager.vibrateLight(appContext, state.reminderSettings.vibrationEnabled)
        _showIntroStory.value = false
        _remindersDeniedFollowup.value = false
        viewModelScope.launch {
            runCatching {
                rewardPreferences.markIntroStorySeen()
                rewardPreferences.setTutorialProgress(
                    active = false,
                    step = state.tutorialState.currentStep,
                    skipped = true
                )
                syncBackgroundMusic(state.reminderSettings)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun replayTutorial() {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playLibrarianStepSound(settings.soundEnabled)
        _reviewSession.value = null
        _remindersDeniedFollowup.value = false
        _selectedTab.value = MainTab.BOX
        viewModelScope.launch {
            runCatching {
                rewardPreferences.setTutorialProgress(
                    active = true,
                    step = TutorialStep.WELCOME
                )
                syncBackgroundMusic(settings)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun onTutorialNudgeTap() {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.vibrateLight(appContext, settings.vibrationEnabled)
        FeedbackManager.playLibrarianNudgeSound(settings.soundEnabled)
    }

    fun onLibrarianTypeBlip(tickIndex: Int) {
        FeedbackManager.playLibrarianTypeBlipSound(
            tickIndex = tickIndex,
            enabled = uiState.value.reminderSettings.soundEnabled
        )
    }

    fun onLibrarianCelebrateSound() {
        val appContext = getApplication<Application>()
        val settings = uiState.value.reminderSettings
        FeedbackManager.playTutorialCelebrationSound(settings.soundEnabled)
        FeedbackManager.vibrateLevelUpCelebration(appContext, settings.vibrationEnabled)
    }

    fun dismissScreenHint(hintId: ScreenHintId) {
        triggerButtonHaptic()
        viewModelScope.launch {
            runCatching {
                rewardPreferences.markScreenHintSeen(hintId)
            }.onFailure {
                if (it is CancellationException) throw it
            }
        }
    }

    fun updateFlashcard(card: FlashcardEntity, question: String, answer: String) {
        triggerButtonHaptic()
        viewModelScope.launch {
            try {
                repository.updateFlashcardContent(card, question, answer)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("خطا در ویرایش کارت؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun deleteFlashcard(id: Long) {
        triggerButtonHaptic()
        val appContext = getApplication<Application>()
        viewModelScope.launch {
            try {
                repository.deleteFlashcard(id)
                if (uiState.value.reminderSettings.enabled) {
                    ReminderScheduler.syncNextDueAlarmFromDatabase(appContext)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("خطا در حذف کارت؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        val appContext = getApplication<Application>()
        val state = uiState.value
        FeedbackManager.vibrateLight(appContext, state.reminderSettings.vibrationEnabled)
        if (enabled) {
            val species = state.chosenSpecies
            if (species != null && state.creatureProgress.currentStage.stage <= 1) {
                FeedbackManager.playEggHeartbeatSound(species, enabled = true)
            } else {
                FeedbackManager.playCreatureHappyChirp(species, enabled = true)
            }
        } else {
            FeedbackManager.stopAllSfx()
        }
        viewModelScope.launch {
            runCatching { reminderPreferences.setSoundEnabled(enabled) }
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        val appContext = getApplication<Application>()
        if (enabled) {
            FeedbackManager.vibrateLight(appContext, enabled = true)
        }
        viewModelScope.launch {
            runCatching { reminderPreferences.setVibrationEnabled(enabled) }
        }
    }

    fun setBgMusicEnabled(enabled: Boolean) {
        triggerButtonHaptic()
        viewModelScope.launch {
            runCatching {
                reminderPreferences.setBgMusicEnabled(enabled)
                syncBackgroundMusic(uiState.value.reminderSettings.copy(bgMusicEnabled = enabled))
            }
        }
    }

    fun setTeasingEnabled(enabled: Boolean) {
        triggerButtonHaptic()
        if (!enabled) {
            cheekyAutoDismissJob?.cancel()
            _cheekyReactionBanner.value = null
        }
        viewModelScope.launch {
            runCatching { reminderPreferences.setTeasingEnabled(enabled) }
        }
    }

    fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        triggerButtonHaptic()
        val context = getApplication<Application>()
        viewModelScope.launch {
            try {
                reminderPreferences.saveSettings(enabled, hour, minute)
                if (enabled) {
                    ReminderScheduler.scheduleDailyReminder(context, hour, minute)
                    ReminderScheduler.syncNextDueAlarmFromDatabase(context)
                } else {
                    ReminderScheduler.cancelDailyReminder(context)
                    ReminderScheduler.scheduleNextDueAlarm(context, null)
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در ذخیره تنظیمات یادآور پیش آمد؛ لطفاً دوباره امتحان کن.")
            }
        }
    }

    fun sendTestNotification(onSent: () -> Unit = {}) {
        triggerButtonHaptic()
        val context = getApplication<Application>()
        if (!NotificationHelper.hasNotificationPermission(context)) {
            _errorMessage.tryEmit("دسترسی اعلان هنوز فعال نیست؛ لطفاً اعلان‌ها را در تنظیمات گوشی اجازه بده.")
            return
        }
        val state = uiState.value
        val settings = state.reminderSettings
        viewModelScope.launch {
            try {
                val dueCount = repository.getDueCountNow()
                val posted = NotificationHelper.showReviewReminder(
                    context = context,
                    dueCount = dueCount,
                    species = state.chosenSpecies,
                    creatureName = state.creatureName,
                    hasHatched = state.creatureProgress.currentStage.stage >= 2,
                    isTest = true,
                    vibrationEnabled = settings.vibrationEnabled
                )
                if (posted) {
                    onSent()
                } else {
                    _errorMessage.tryEmit("دسترسی اعلان هنوز فعال نیست؛ لطفاً اعلان‌ها را در تنظیمات گوشی اجازه بده.")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                _errorMessage.tryEmit("مشکلی در ارسال اعلان آزمایشی پیش آمد.")
            }
        }
    }

    fun adminAddStars(amount: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val safeAmount = amount.coerceAtLeast(0)
            if (safeAmount == 0) {
                onComplete("مقدار ستاره نامعتبر است")
                return@launch
            }
            rewardPreferences.adminAddStars(safeAmount)
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            val updatedState = rewardPreferences.getRewardState()
            val currentStage = RewardEngine.stageForStars(updatedState.totalStars).stage
            val hasHatched = currentStage >= 2
            updatedState.chosenSpecies?.let { sp ->
                cacheSpeciesState(getApplication(), sp, hasHatched, currentStage)
            }
            onComplete("${safeAmount.toPersianDigits()} ستاره اضافه شد ✅")
        }
    }

    fun adminSetStars(total: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val safeTotal = total.coerceAtLeast(0)
            rewardPreferences.adminSetStars(safeTotal)
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            val updatedState = rewardPreferences.getRewardState()
            val currentStage = RewardEngine.stageForStars(updatedState.totalStars).stage
            val hasHatched = currentStage >= 2
            updatedState.chosenSpecies?.let { sp ->
                cacheSpeciesState(getApplication(), sp, hasHatched, currentStage)
            }
            onComplete("مجموع ستاره‌ها روی ${safeTotal.toPersianDigits()} تنظیم شد ✅")
        }
    }

    fun adminAddCoins(amount: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val safeAmount = amount.coerceAtLeast(0)
            if (safeAmount == 0) {
                onComplete("مقدار سکه نامعتبر است")
                return@launch
            }
            rewardPreferences.adminAddCoins(safeAmount)
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            onComplete("${safeAmount.toPersianDigits()} سکه اضافه شد ✅")
        }
    }

    fun adminSetCoins(total: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val safeTotal = total.coerceAtLeast(0)
            rewardPreferences.adminSetCoins(safeTotal)
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            onComplete("مجموع سکه‌ها روی ${safeTotal.toPersianDigits()} تنظیم شد ✅")
        }
    }

    fun adminSetCreatureStage(stage: Int, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val safeStage = stage.coerceIn(1, 6)
            rewardPreferences.adminSetCreatureStage(safeStage)
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            val updatedState = rewardPreferences.getRewardState()
            val currentStage = RewardEngine.stageForStars(updatedState.totalStars).stage
            val hasHatched = currentStage >= 2
            updatedState.chosenSpecies?.let { sp ->
                cacheSpeciesState(getApplication(), sp, hasHatched, currentStage)
            }
            val stageName = RewardConfig.CREATURE_STAGES.firstOrNull { it.stage == safeStage }?.titlePersian ?: "مرحله $safeStage"
            onComplete("سن موجود به «$stageName» تغییر یافت ✅")
        }
    }

    fun adminUnlockAllItems(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            rewardPreferences.adminUnlockAllItems()
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            onComplete("همه‌ی آیتم‌ها باز شدند ✅")
        }
    }

    fun adminResetItemsToNormal(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            rewardPreferences.adminResetItemsToNormal()
            val soundEnabled = uiState.value.reminderSettings.soundEnabled
            val vibrationEnabled = uiState.value.reminderSettings.vibrationEnabled
            FeedbackManager.playSuccessSound(soundEnabled)
            FeedbackManager.vibrateLight(getApplication(), vibrationEnabled)
            onComplete("آیتم‌ها به حالت عادی برگشتند ✅")
        }
    }
}
