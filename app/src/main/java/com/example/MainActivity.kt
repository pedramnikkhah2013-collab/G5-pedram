package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.FlashcardEntity
import com.example.domain.ScreenHintId
import com.example.domain.TutorialHighlightTarget
import com.example.domain.TutorialStep
import com.example.notifications.NotificationHelper
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.components.AchievementUnlockedDialog
import com.example.ui.components.FlashcardEditorSheet
import com.example.ui.components.GeeEvolutionDialog
import com.example.ui.components.HowItWorksDialog
import com.example.ui.components.ReminderSettingsSheet
import com.example.ui.components.ShortStoryIntroScreen
import com.example.ui.components.TutorialBoundsRegistry
import com.example.ui.components.TutorialSkipConfirmDialog
import com.example.ui.components.TutorialSpotlightOverlay
import com.example.ui.components.WelcomeBackGiftDialog
import com.example.ui.components.pressScale
import com.example.ui.components.tutorialTarget
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.CollectionShopScreen
import com.example.ui.screens.EggSelectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.theme.G5BoxTheme
import com.example.ui.theme.SaffronGold
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            G5BoxTheme {
                G5BoxApp()
            }
        }
    }
}

private enum class RootViewPhase {
    SPLASH,
    INTRO_STORY,
    EGG_SELECTION,
    MAIN_APP
}

@Composable
fun G5BoxApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showEditorSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<FlashcardEntity?>(null) }
    var showReminderSheet by remember { mutableStateOf(false) }
    var hasAskedNotificationOnSave by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showSkipConfirmDialog by remember { mutableStateOf(false) }
    var tutorialHasPreviewedEgg by remember { mutableStateOf(false) }
    val tutorialBoundsRegistry = remember { TutorialBoundsRegistry() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val tutorialReminderPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onTutorialReminderChoice(enable = granted)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onForegroundStateChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onForegroundStateChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.errorMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val phase = when {
        uiState.showSplash -> RootViewPhase.SPLASH
        uiState.showIntroStory -> RootViewPhase.INTRO_STORY
        uiState.chosenSpecies == null -> RootViewPhase.EGG_SELECTION
        else -> RootViewPhase.MAIN_APP
    }

    val inNavTourStep = uiState.tutorialState.isActive && uiState.tutorialState.currentStep in listOf(
        TutorialStep.TOUR_CREATURE,
        TutorialStep.TOUR_CARDS,
        TutorialStep.TOUR_SHOP,
        TutorialStep.TOUR_SETTINGS
    )
    BackHandler(
        enabled = phase == RootViewPhase.MAIN_APP &&
            uiState.reviewSession == null &&
            !showEditorSheet &&
            !showReminderSheet &&
            !showHelpDialog &&
            !showSkipConfirmDialog &&
            !inNavTourStep &&
            uiState.selectedTab != MainTab.BOX
    ) {
        viewModel.selectTab(MainTab.BOX)
    }

    val companionNavLabel = when {
        uiState.creatureProgress.currentStage.stage <= 1 -> "تخم من"
        uiState.creatureName.isNotBlank() -> uiState.creatureName
        else -> "همراه"
    }

    fun onNavTabClick(tab: MainTab, tourStep: TutorialStep) {
        if (uiState.tutorialState.isActive && uiState.tutorialState.currentStep == tourStep) {
            viewModel.advanceTutorialFromTarget(tourStep)
        } else {
            viewModel.selectTab(tab)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = phase,
            animationSpec = tween(durationMillis = 500),
            label = "root_phase_fade"
        ) { currentPhase ->
            when (currentPhase) {
                RootViewPhase.SPLASH -> {
                    SplashScreen(
                        message = uiState.splashMessage,
                        species = uiState.chosenSpecies,
                        creatureName = uiState.creatureName,
                        geeStage = uiState.creatureProgress.currentStage.stage,
                        loadout = uiState.equippedLoadout
                    )
                }
                RootViewPhase.INTRO_STORY -> {
                    ShortStoryIntroScreen(
                        onOpenBox = viewModel::completeIntroStoryAndStartTutorial,
                        onRequestSkip = { showSkipConfirmDialog = true },
                        onTypeBlip = viewModel::onLibrarianTypeBlip,
                        onStepBeatSound = viewModel::triggerButtonHaptic
                    )
                }
                RootViewPhase.EGG_SELECTION -> {
                    DisposableEffect(Unit) {
                        onDispose { tutorialHasPreviewedEgg = false }
                    }
                    EggSelectionScreen(
                        onInspectEgg = viewModel::inspectEgg,
                        onConfirmEgg = viewModel::confirmChosenEgg,
                        isTutorialActive = uiState.tutorialState.isActive,
                        onTypeBlip = viewModel::onLibrarianTypeBlip,
                        onLibrarianCelebrate = viewModel::onLibrarianCelebrateSound,
                        onRequestSkipTutorial = { showSkipConfirmDialog = true },
                        tutorialBoundsRegistry = tutorialBoundsRegistry,
                        onPreviewedEggChanged = { tutorialHasPreviewedEgg = it }
                    )
                }
                RootViewPhase.MAIN_APP -> {
                    val activeSession = uiState.reviewSession
                    if (activeSession != null) {
                        ReviewScreen(
                            session = activeSession,
                            species = uiState.chosenSpecies,
                            creatureName = uiState.creatureName,
                            geeStage = uiState.creatureProgress.currentStage.stage,
                            loadout = uiState.equippedLoadout,
                            lastStarFeed = uiState.lastStarFeed,
                            cheekyBanner = uiState.cheekyReactionBanner,
                            streakEncouragement = uiState.streakEncouragement,
                            onRevealAnswer = viewModel::revealAnswer,
                            onRateCard = viewModel::rateCurrentCard,
                            onCloseReview = viewModel::closeReviewSession,
                            tutorialState = uiState.tutorialState,
                            tutorialBoundsRegistry = tutorialBoundsRegistry,
                            onTutorialRatingExplainTap = viewModel::onTutorialRatingExplainStepTap
                        )
                    } else {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useNavigationRail = maxWidth >= 600.dp

                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                                floatingActionButton = {
                                    if (uiState.selectedTab == MainTab.BOX || uiState.selectedTab == MainTab.CARDS) {
                                        val fabInteraction = remember { MutableInteractionSource() }
                                        ExtendedFloatingActionButton(
                                            onClick = {
                                                viewModel.triggerButtonHaptic()
                                                editingCard = null
                                                showEditorSheet = true
                                            },
                                            interactionSource = fabInteraction,
                                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                            text = { Text("کارت جدید") },
                                            containerColor = SaffronGold,
                                            contentColor = Color(0xFF1A1204),
                                            modifier = Modifier
                                                .pressScale(fabInteraction)
                                                .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NEW_CARD_FAB)
                                                .testTag("new_card_fab")
                                        )
                                    }
                                },
                                bottomBar = {
                                    if (!useNavigationRail) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ) {
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == MainTab.BOX,
                                                onClick = { onNavTabClick(MainTab.BOX, TutorialStep.TOUR_CREATURE) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.BOX) {
                                                            Icons.Rounded.Pets
                                                        } else {
                                                            Icons.Outlined.Pets
                                                        },
                                                        contentDescription = companionNavLabel
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = companionNavLabel,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_CREATURE)
                                                    .testTag("nav_tab_box")
                                            )
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == MainTab.CARDS,
                                                onClick = { onNavTabClick(MainTab.CARDS, TutorialStep.TOUR_CARDS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.CARDS) {
                                                            Icons.Rounded.Style
                                                        } else {
                                                            Icons.Outlined.Style
                                                        },
                                                        contentDescription = "کارت‌ها"
                                                    )
                                                },
                                                label = { Text("کارت‌ها", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_CARDS)
                                                    .testTag("nav_tab_cards")
                                            )
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == MainTab.STATISTICS,
                                                onClick = { viewModel.selectTab(MainTab.STATISTICS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.STATISTICS) {
                                                            Icons.Rounded.Insights
                                                        } else {
                                                            Icons.Outlined.Insights
                                                        },
                                                        contentDescription = "آمار"
                                                    )
                                                },
                                                label = { Text("آمار", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier.testTag("nav_tab_statistics")
                                            )
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == MainTab.COLLECTION,
                                                onClick = { onNavTabClick(MainTab.COLLECTION, TutorialStep.TOUR_SHOP) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.COLLECTION) {
                                                            Icons.Rounded.Storefront
                                                        } else {
                                                            Icons.Outlined.Storefront
                                                        },
                                                        contentDescription = "فروشگاه و مجموعه‌ی من"
                                                    )
                                                },
                                                label = { Text("فروشگاه") },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_SHOP)
                                                    .testTag("nav_tab_collection")
                                            )
                                            NavigationBarItem(
                                                selected = uiState.selectedTab == MainTab.SETTINGS,
                                                onClick = { onNavTabClick(MainTab.SETTINGS, TutorialStep.TOUR_SETTINGS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.SETTINGS) {
                                                            Icons.Rounded.Settings
                                                        } else {
                                                            Icons.Outlined.Settings
                                                        },
                                                        contentDescription = "تنظیمات"
                                                    )
                                                },
                                                label = { Text("تنظیمات") },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_SETTINGS)
                                                    .testTag("nav_tab_settings")
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (useNavigationRail) {
                                        NavigationRail(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ) {
                                            NavigationRailItem(
                                                selected = uiState.selectedTab == MainTab.BOX,
                                                onClick = { onNavTabClick(MainTab.BOX, TutorialStep.TOUR_CREATURE) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.BOX) {
                                                            Icons.Rounded.Pets
                                                        } else {
                                                            Icons.Outlined.Pets
                                                        },
                                                        contentDescription = companionNavLabel
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = companionNavLabel,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_CREATURE)
                                                    .testTag("nav_tab_box")
                                            )
                                            NavigationRailItem(
                                                selected = uiState.selectedTab == MainTab.CARDS,
                                                onClick = { onNavTabClick(MainTab.CARDS, TutorialStep.TOUR_CARDS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.CARDS) {
                                                            Icons.Rounded.Style
                                                        } else {
                                                            Icons.Outlined.Style
                                                        },
                                                        contentDescription = "کارت‌ها"
                                                    )
                                                },
                                                label = { Text("کارت‌ها", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_CARDS)
                                                    .testTag("nav_tab_cards")
                                            )
                                            NavigationRailItem(
                                                selected = uiState.selectedTab == MainTab.STATISTICS,
                                                onClick = { viewModel.selectTab(MainTab.STATISTICS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.STATISTICS) {
                                                            Icons.Rounded.Insights
                                                        } else {
                                                            Icons.Outlined.Insights
                                                        },
                                                        contentDescription = "آمار"
                                                    )
                                                },
                                                label = { Text("آمار", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier.testTag("nav_tab_statistics")
                                            )
                                            NavigationRailItem(
                                                selected = uiState.selectedTab == MainTab.COLLECTION,
                                                onClick = { onNavTabClick(MainTab.COLLECTION, TutorialStep.TOUR_SHOP) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.COLLECTION) {
                                                            Icons.Rounded.Storefront
                                                        } else {
                                                            Icons.Outlined.Storefront
                                                        },
                                                        contentDescription = "فروشگاه و مجموعه‌ی من"
                                                    )
                                                },
                                                label = { Text("فروشگاه") },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_SHOP)
                                                    .testTag("nav_tab_collection")
                                            )
                                            NavigationRailItem(
                                                selected = uiState.selectedTab == MainTab.SETTINGS,
                                                onClick = { onNavTabClick(MainTab.SETTINGS, TutorialStep.TOUR_SETTINGS) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (uiState.selectedTab == MainTab.SETTINGS) {
                                                            Icons.Rounded.Settings
                                                        } else {
                                                            Icons.Outlined.Settings
                                                        },
                                                        contentDescription = "تنظیمات"
                                                    )
                                                },
                                                label = { Text("تنظیمات") },
                                                modifier = Modifier
                                                    .tutorialTarget(tutorialBoundsRegistry, TutorialHighlightTarget.NAV_TAB_SETTINGS)
                                                    .testTag("nav_tab_settings")
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        when (uiState.selectedTab) {
                                            MainTab.BOX -> HomeScreen(
                                                uiState = uiState,
                                                onTapGee = viewModel::onTapGee,
                                                onOpenCollection = { viewModel.selectTab(MainTab.COLLECTION) },
                                                onStartReview = viewModel::startDueReviewSession,
                                                onCreateCard = {
                                                    viewModel.triggerButtonHaptic()
                                                    editingCard = null
                                                    showEditorSheet = true
                                                },
                                                onOpenReminderSettings = {
                                                    viewModel.triggerButtonHaptic()
                                                    showReminderSheet = true
                                                },
                                                onOpenHelp = {
                                                    viewModel.triggerButtonHaptic()
                                                    showHelpDialog = true
                                                },
                                                onDismissStreakEncouragement = viewModel::dismissStreakEncouragement,
                                                onAdvanceTutorialStep = viewModel::advanceTutorialFromTarget,
                                                tutorialBoundsRegistry = tutorialBoundsRegistry
                                            )
                                            MainTab.CARDS -> CardsScreen(
                                                uiState = uiState,
                                                onFilterChange = viewModel::updateFilter,
                                                onSearchQueryChange = viewModel::updateSearchQuery,
                                                onEditCard = { card ->
                                                    viewModel.triggerButtonHaptic()
                                                    editingCard = card
                                                    showEditorSheet = true
                                                },
                                                onDeleteCard = { id ->
                                                    viewModel.deleteFlashcard(id)
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("کارت حذف شد")
                                                    }
                                                },
                                                onDismissScreenHint = viewModel::dismissScreenHint
                                            )
                                            MainTab.STATISTICS -> StatisticsScreen(
                                                summary = uiState.statisticsSummary,
                                                companionName = uiState.companionDisplayName
                                            )
                                            MainTab.COLLECTION -> CollectionShopScreen(
                                                uiState = uiState,
                                                onBuyItem = { item ->
                                                    viewModel.buyShopItem(item) { msg ->
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onToggleEquipItem = viewModel::toggleEquipItem,
                                                onDismissScreenHint = viewModel::dismissScreenHint
                                            )
                                            MainTab.SETTINGS -> SettingsScreen(
                                                settings = uiState.reminderSettings,
                                                companionName = uiState.companionDisplayName,
                                                onToggleSound = viewModel::setSoundEnabled,
                                                onToggleVibration = viewModel::setVibrationEnabled,
                                                onToggleBgMusic = viewModel::setBgMusicEnabled,
                                                onToggleTeasing = viewModel::setTeasingEnabled,
                                                onOpenReminderSettings = {
                                                    viewModel.triggerButtonHaptic()
                                                    showReminderSheet = true
                                                },
                                                onSendTestNotification = {
                                                    viewModel.sendTestNotification {
                                                        scope.launch {
                                                            snackbarHostState.showSnackbar(
                                                                "اعلان آزمایشی از طرف ${uiState.companionDisplayName} ارسال شد"
                                                            )
                                                        }
                                                    }
                                                },
                                                onNotificationPermissionDenied = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            "دسترسی اعلان هنوز فعال نیست؛ لطفاً اعلان‌ها را در تنظیمات گوشی اجازه بده."
                                                        )
                                                    }
                                                },
                                                showScreenHint = !uiState.tutorialState.isActive &&
                                                    ScreenHintId.SETTINGS !in uiState.tutorialState.seenScreenHints,
                                                onDismissScreenHint = { viewModel.dismissScreenHint(ScreenHintId.SETTINGS) },
                                                onReplayTutorial = viewModel::replayTutorial,
                                                currentStars = uiState.creatureProgress.totalStars,
                                                currentCoins = uiState.creatureProgress.coins,
                                                currentStage = uiState.creatureProgress.currentStage.stage,
                                                onAdminAddStars = { amount, onMsg ->
                                                    viewModel.adminAddStars(amount) { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminSetStars = { total, onMsg ->
                                                    viewModel.adminSetStars(total) { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminAddCoins = { amount, onMsg ->
                                                    viewModel.adminAddCoins(amount) { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminSetCoins = { total, onMsg ->
                                                    viewModel.adminSetCoins(total) { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminSetStage = { stage, onMsg ->
                                                    viewModel.adminSetCreatureStage(stage) { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminUnlockAllItems = { onMsg ->
                                                    viewModel.adminUnlockAllItems { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                },
                                                onAdminResetItems = { onMsg ->
                                                    viewModel.adminResetItemsToNormal { msg ->
                                                        onMsg(msg)
                                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val tutorial = uiState.tutorialState
        val blockingModalOpen = uiState.pendingEvolution != null ||
            uiState.pendingAchievement != null ||
            uiState.welcomeBackGiftCoins > 0 ||
            showEditorSheet ||
            showReminderSheet ||
            showHelpDialog
        val starFlightInProgress = tutorial.currentStep == TutorialStep.RATING_TRY &&
            uiState.lastStarFeed != null

        if (tutorial.isActive &&
            phase != RootViewPhase.SPLASH &&
            phase != RootViewPhase.INTRO_STORY &&
            phase != RootViewPhase.EGG_SELECTION &&
            !blockingModalOpen &&
            !starFlightInProgress
        ) {
            val activeTarget = when (tutorial.currentStep) {
                TutorialStep.WELCOME -> TutorialHighlightTarget.NONE
                TutorialStep.CHOOSE_EGG ->
                    if (tutorialHasPreviewedEgg) TutorialHighlightTarget.CHOOSE_EGG_BUTTON
                    else TutorialHighlightTarget.EGG_SHELF
                TutorialStep.CREATE_CARD -> TutorialHighlightTarget.NEW_CARD_FAB
                TutorialStep.FIRST_REVIEW ->
                    when {
                        uiState.reviewSession == null -> TutorialHighlightTarget.START_REVIEW_BUTTON
                        !uiState.reviewSession!!.isAnswerRevealed -> TutorialHighlightTarget.REVEAL_ANSWER_BUTTON
                        else -> TutorialHighlightTarget.RATING_HARD
                    }
                TutorialStep.RATING_HARD -> TutorialHighlightTarget.RATING_HARD
                TutorialStep.RATING_MEDIUM -> TutorialHighlightTarget.RATING_MEDIUM
                TutorialStep.RATING_EASY -> TutorialHighlightTarget.RATING_EASY
                TutorialStep.RATING_TRY -> TutorialHighlightTarget.RATING_ROW
                TutorialStep.STARS_AND_COINS -> TutorialHighlightTarget.STARS_AND_COINS_ROW
                TutorialStep.HATCHING -> TutorialHighlightTarget.LOCKED_SHOP_BUTTON
                TutorialStep.DAILY_STREAK -> TutorialHighlightTarget.STREAK_FLAME
                TutorialStep.REMINDERS -> TutorialHighlightTarget.NONE
                TutorialStep.TOUR_CREATURE -> TutorialHighlightTarget.NAV_TAB_CREATURE
                TutorialStep.TOUR_CARDS -> TutorialHighlightTarget.NAV_TAB_CARDS
                TutorialStep.TOUR_SHOP -> TutorialHighlightTarget.NAV_TAB_SHOP
                TutorialStep.TOUR_SETTINGS -> TutorialHighlightTarget.NAV_TAB_SETTINGS
                TutorialStep.FINISH -> TutorialHighlightTarget.NONE
            }

            TutorialSpotlightOverlay(
                tutorialState = tutorial,
                registry = tutorialBoundsRegistry,
                activeTarget = activeTarget,
                hasPreviewedEgg = tutorialHasPreviewedEgg,
                isAnswerRevealed = uiState.reviewSession?.isAnswerRevealed == true,
                onRequestSkip = { showSkipConfirmDialog = true },
                onNudgeTap = viewModel::onTutorialNudgeTap,
                onTypeBlip = viewModel::onLibrarianTypeBlip,
                onWelcomeStart = viewModel::advanceTutorialFromWelcome,
                onReminderEnableClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !NotificationHelper.hasNotificationPermission(context)
                    ) {
                        tutorialReminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.onTutorialReminderChoice(enable = true)
                    }
                },
                onReminderDeclineClick = { viewModel.onTutorialReminderChoice(enable = false) },
                onReminderContinueAfterDecline = viewModel::continueTutorialAfterReminderDecline,
                onFinishTutorial = viewModel::finishTutorial
            )
        }
    }

    // Story, Evolution, Achievement & Welcome-Back Dialogs (only after splash & egg chosen)
    if (!uiState.showSplash && uiState.chosenSpecies != null) {
        uiState.pendingEvolution?.let { evo ->
            GeeEvolutionDialog(
                species = uiState.chosenSpecies,
                creatureName = uiState.creatureName,
                newStage = evo.newStage,
                hatched = evo.hatched,
                loadout = uiState.equippedLoadout,
                onDismissWithName = { enteredName ->
                    viewModel.dismissEvolutionWithName(enteredName)
                }
            )
        } ?: uiState.pendingAchievement?.let { ach ->
            AchievementUnlockedDialog(
                achievement = ach,
                onDismiss = viewModel::dismissAchievementDialog
            )
        } ?: if (uiState.welcomeBackGiftCoins > 0) {
            WelcomeBackGiftDialog(
                species = uiState.chosenSpecies,
                creatureName = uiState.creatureName,
                giftCoins = uiState.welcomeBackGiftCoins,
                stage = uiState.creatureProgress.currentStage.stage,
                loadout = uiState.equippedLoadout,
                onClaim = viewModel::dismissWelcomeBackGift
            )
        } else Unit
    }

    if (showEditorSheet) {
        val isTutorialCreateCard = uiState.tutorialState.isActive &&
            uiState.tutorialState.currentStep == TutorialStep.CREATE_CARD &&
            editingCard == null
        FlashcardEditorSheet(
            editingCard = editingCard,
            isTutorialCreateCard = isTutorialCreateCard,
            onAddSampleCards = {
                viewModel.addTutorialSampleCards()
                showEditorSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("۳ کارت نمونه ذخیره شد و آماده مرور است")
                }
            },
            onSkipTutorial = { showSkipConfirmDialog = true },
            onDismiss = { showEditorSheet = false },
            onSave = { question, answer, addAnother ->
                val target = editingCard
                if (target == null) {
                    viewModel.addFlashcard(question, answer)
                    if (!uiState.tutorialState.isActive &&
                        !hasAskedNotificationOnSave &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !NotificationHelper.hasNotificationPermission(context)
                    ) {
                        hasAskedNotificationOnSave = true
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    scope.launch {
                        snackbarHostState.showSnackbar("کارت جدید ذخیره شد و آماده مرور است")
                    }
                } else {
                    viewModel.updateFlashcard(target, question, answer)
                    scope.launch {
                        snackbarHostState.showSnackbar("تغییرات کارت ذخیره شد")
                    }
                }
                if (!addAnother) {
                    showEditorSheet = false
                }
            }
        )
    }

    if (showReminderSheet) {
        ReminderSettingsSheet(
            settings = uiState.reminderSettings,
            onDismiss = { showReminderSheet = false },
            onSave = { enabled, hour, minute ->
                viewModel.updateReminderSettings(enabled, hour, minute)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (enabled) "اعلان‌های یادآور فعال شد" else "اعلان‌های مرور غیرفعال شد"
                    )
                }
            },
            onSendTestNotification = {
                viewModel.sendTestNotification {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "اعلان آزمایشی از طرف ${uiState.companionDisplayName} ارسال شد"
                        )
                    }
                }
            }
        )
    }

    if (showHelpDialog) {
        HowItWorksDialog(
            onReplayTutorial = {
                showHelpDialog = false
                viewModel.replayTutorial()
            },
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showSkipConfirmDialog) {
        TutorialSkipConfirmDialog(
            onConfirmSkip = {
                showSkipConfirmDialog = false
                showEditorSheet = false
                viewModel.skipTutorial()
            },
            onContinueTutorial = { showSkipConfirmDialog = false }
        )
    }
}
