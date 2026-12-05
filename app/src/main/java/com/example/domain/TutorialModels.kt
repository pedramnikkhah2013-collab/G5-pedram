package com.example.domain

enum class TutorialStep {
    WELCOME,
    CHOOSE_EGG,
    CREATE_CARD,
    FIRST_REVIEW,
    RATING_HARD,
    RATING_MEDIUM,
    RATING_EASY,
    RATING_TRY,
    STARS_AND_COINS,
    HATCHING,
    DAILY_STREAK,
    REMINDERS,
    TOUR_CREATURE,
    TOUR_CARDS,
    TOUR_SHOP,
    TOUR_SETTINGS,
    FINISH;

    val displayStepNumber: Int
        get() = when (this) {
            WELCOME -> 1
            CHOOSE_EGG -> 2
            CREATE_CARD -> 3
            FIRST_REVIEW -> 4
            RATING_HARD, RATING_MEDIUM, RATING_EASY, RATING_TRY -> 5
            STARS_AND_COINS -> 6
            HATCHING -> 7
            DAILY_STREAK -> 8
            REMINDERS -> 9
            TOUR_CREATURE, TOUR_CARDS, TOUR_SHOP, TOUR_SETTINGS -> 10
            FINISH -> 11
        }

    companion object {
        const val TOTAL_DISPLAY_STEPS = 11

        fun fromName(raw: String?): TutorialStep? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class LibrarianExpression {
    IDLE,
    WAVING,
    POINTING,
    JUMPING_JOY,
    THINKING,
    CHEERING,
    ENCOURAGING_SAD
}

enum class LibrarianProp {
    LANTERN,
    QUILL
}

enum class IntroVisualBeat {
    MIND_LIGHT,
    FOG_SETTLING,
    BOX_CLEARS_FOG,
    FIVE_MYSTERY_EGGS,
    COMPANION_HELPER,
    STAYS_IN_MIND
}

data class IntroStoryBeat(
    val textPersian: String,
    val expression: LibrarianExpression,
    val visualBeat: IntroVisualBeat
)

enum class TutorialHighlightTarget {
    NONE,
    EGG_SHELF,
    CHOOSE_EGG_BUTTON,
    NEW_CARD_FAB,
    START_REVIEW_BUTTON,
    REVEAL_ANSWER_BUTTON,
    RATING_HARD,
    RATING_MEDIUM,
    RATING_EASY,
    RATING_ROW,
    STARS_AND_COINS_ROW,
    LOCKED_SHOP_BUTTON,
    STREAK_FLAME,
    NAV_TAB_CREATURE,
    NAV_TAB_CARDS,
    NAV_TAB_SHOP,
    NAV_TAB_SETTINGS,
    HELP_BUTTON
}

enum class ScreenHintId(val messagePersian: String) {
    CARDS("اینجا همه‌ی کارت‌هات هستن؛ می‌تونی جست‌وجو کنی، فیلتر بذاری یا ویرایش و حذفشون کنی! 🃏"),
    SHOP("توی فروشگاه می‌تونی با سکه‌هات کلاه، عینک، شنل و پس‌زمینه‌ی جدید بخری! 🛍️"),
    COLLECTION("اینجا همه‌ی آیتم‌های بازشده و قفل رو می‌بینی و هر کدوم رو بخوای تنِ همراه‌ت می‌کنی! ✨"),
    SETTINGS("اینجا می‌تونی صدا، لرزش، موسیقی، شوخی‌های موجود و ساعت یادآور رو تنظیم کنی! ⚙️");

    companion object {
        fun fromName(raw: String?): ScreenHintId? =
            entries.firstOrNull { it.name == raw }
    }
}

data class TutorialState(
    val isActive: Boolean = false,
    val currentStep: TutorialStep = TutorialStep.WELCOME,
    val completed: Boolean = false,
    val skipped: Boolean = false,
    val welcomeGiftClaimed: Boolean = false,
    val remindersDeniedFollowup: Boolean = false,
    val seenScreenHints: Set<ScreenHintId> = emptySet()
)

data class SampleFlashcardTemplate(
    val question: String,
    val answer: String
)

data class HowItWorksCardSpec(
    val stepNumber: Int,
    val titlePersian: String,
    val bodyPersian: String,
    val badgeEmoji: String
)

object TutorialCatalog {
    const val TUTORIAL_WELCOME_GIFT_COINS = G5GameConfig.TUTORIAL_WELCOME_GIFT_COINS

    val INTRO_BEATS: List<IntroStoryBeat> = listOf(
        IntroStoryBeat(
            textPersian = "هر چیز تازه‌ای که یاد می‌گیری، مثل یه نور کوچیک تو ذهنته 💡",
            expression = LibrarianExpression.WAVING,
            visualBeat = IntroVisualBeat.MIND_LIGHT
        ),
        IntroStoryBeat(
            textPersian = "ولی اگه مرورش نکنی، کم‌کم مه فراموشی روش می‌شینه و نورش کم می‌شه 🌫️",
            expression = LibrarianExpression.ENCOURAGING_SAD,
            visualBeat = IntroVisualBeat.FOG_SETTLING
        ),
        IntroStoryBeat(
            textPersian = "جعبه‌ی جی ۵ برای اینه که اون نورها خاموش نشن. هر بار که یه کارت رو مرور می‌کنی، مه عقب می‌ره و اون یادگیری تو ذهنت می‌مونه ✨",
            expression = LibrarianExpression.POINTING,
            visualBeat = IntroVisualBeat.BOX_CLEARS_FOG
        ),
        IntroStoryBeat(
            textPersian = "تو جعبه پنج تا تخم مرموز خوابیده و هیچ‌کس نمی‌دونه توی هر کدوم چیه 🥚",
            expression = LibrarianExpression.THINKING,
            visualBeat = IntroVisualBeat.FIVE_MYSTERY_EGGS
        ),
        IntroStoryBeat(
            textPersian = "با حست یکی‌شون رو انتخاب کن. اون می‌شه همراه و کمک‌دستت: یادآوری می‌کنه، تشویقت می‌کنه و کمک می‌کنه مه فراموشی دور بمونه 🤝",
            expression = LibrarianExpression.JUMPING_JOY,
            visualBeat = IntroVisualBeat.COMPANION_HELPER
        ),
        IntroStoryBeat(
            textPersian = "چیزی که یاد می‌گیری، تو ذهنت می‌مونه 🌟",
            expression = LibrarianExpression.CHEERING,
            visualBeat = IntroVisualBeat.STAYS_IN_MIND
        )
    )

    const val EGG_INITIAL_TIP =
        "پس با حست انتخاب کن! هر کدوم از پنج تخم رو لمس کن و تپش قلبش رو بشنو."

    const val EGG_CONFIRM_PROMPT = "مطمئنی؟ این انتخاب قطعیه!"
    const val EGG_CONFIRM_YES = "آره"
    const val EGG_CONFIRM_NO = "یه بار دیگه ببینم"

    const val EGG_CONFIRMED_LINE_1 =
        "عالیه! از این لحظه این تخم همراه و کمک‌دستِ توئه! 🥚💕 کمکت می‌کنه مه فراموشی دور بمونه!"
    const val EGG_CONFIRMED_LINE_2 =
        "حالا بیا بهت یاد بدم چطور با مرور کارت‌ها بهش انرژی بدی و یادگیریت تو ذهنت بمونه! ✨"

    fun eggTapReactionFor(species: CreatureSpecies): String = when (species) {
        CreatureSpecies.SPARK ->
            "وای، حس کردی؟ داره تپ‌تپ می‌کنه! 💓 چه گرمای بامزه و پرانرژی‌ای داره!"
        CreatureSpecies.MOSS ->
            "وای، حس کردی؟ داره تپ‌تپ می‌کنه! 💓 عجب تپشِ آروم و مهربونی!"
        CreatureSpecies.WAVE ->
            "وای، حس کردی؟ داره تپ‌تپ می‌کنه! 💓 انگار صدای قل‌قلِ موج توش می‌پیچه!"
        CreatureSpecies.STAR ->
            "وای، حس کردی؟ داره تپ‌تپ می‌کنه! 💓 درست مثل چشمک یه نورِ کوچولو می‌لرزه!"
        CreatureSpecies.SHADOW ->
            "وای، حس کردی؟ داره تپ‌تپ می‌کنه! 💓 یه نبضِ اسرارآمیز و خیلی باحال داره!"
    }

    val SAMPLE_CARDS: List<SampleFlashcardTemplate> = listOf(
        SampleFlashcardTemplate(
            question = "پایتخت ایران کجاست؟",
            answer = "تهران"
        ),
        SampleFlashcardTemplate(
            question = "۲ + ۳ چند می‌شود؟",
            answer = "۵"
        ),
        SampleFlashcardTemplate(
            question = "بزرگ‌ترین سیاره‌ی منظومه‌ی شمسی چیست؟",
            answer = "مشتری"
        )
    )

    val HOW_IT_WORKS_CARDS: List<HowItWorksCardSpec> = listOf(
        HowItWorksCardSpec(
            stepNumber = 1,
            titlePersian = "ساخت فلش‌کارت",
            bodyPersian = "هر کارت یه سؤال و یه جواب داره که خودت می‌نویسی. با دکمه‌ی «کارت جدید» بسازش.",
            badgeEmoji = "✍️"
        ),
        HowItWorksCardSpec(
            stepNumber = 2,
            titlePersian = "فکر کن، بعد ببین",
            bodyPersian = "موقع مرور، اول فقط سؤال رو می‌بینی تا فکر کنی. بعد دکمه‌ی «نمایش پاسخ» رو بزن.",
            badgeEmoji = "👀"
        ),
        HowItWorksCardSpec(
            stepNumber = 3,
            titlePersian = "زمان‌بندی خودکار",
            bodyPersian = "سخت (۲۰ دقیقه)، متوسط (۱ روز) و آسان (۲ روز). برنامه خودش زمان مرور بعدی رو تنظیم می‌کنه.",
            badgeEmoji = "⏱️"
        ),
        HowItWorksCardSpec(
            stepNumber = 4,
            titlePersian = "ستاره و سکه",
            bodyPersian = "ستاره‌ها به رشد تخم و همراهت کمک می‌کنن و هیچ‌وقت کم نمی‌شن. سکه‌ها هم برای خرید توی فروشگاهن!",
            badgeEmoji = "⭐"
        ),
        HowItWorksCardSpec(
            stepNumber = 5,
            titlePersian = "باز شدن تخم و فروشگاه",
            bodyPersian = "بعد از چند مرور، تخمت باز می‌شه و برای اولین بار همراهت رو می‌بینی. همون موقع فروشگاه هم باز می‌شه!",
            badgeEmoji = "🥚"
        ),
        HowItWorksCardSpec(
            stepNumber = 6,
            titlePersian = "شعله‌ی روزانه و یادآور",
            bodyPersian = "روزی حتی یه کارت مرور کن تا شعله‌ات روشن بمونه. از تنظیمات می‌تونی یادآور، صدا و لرزش رو کنترل کنی.",
            badgeEmoji = "🔥"
        )
    )

    fun librarianMessageFor(
        step: TutorialStep,
        hasPreviewedEgg: Boolean = false,
        isAnswerRevealed: Boolean = false,
        remindersDeniedFollowup: Boolean = false,
        isInReviewSession: Boolean = false
    ): String = when (step) {
        TutorialStep.WELCOME ->
            "سلام سلام! 👋 خوش اومدی رفیق! بیا خیلی سریع و باحال ببینیم جعبه‌ی جی ۵ چطور کمکت می‌کنه هر چی یاد می‌گیری تو ذهنت بمونه! ✨"
        TutorialStep.CHOOSE_EGG ->
            if (!hasPreviewedEgg) {
                EGG_INITIAL_TIP
            } else {
                "اگه حس خوبی بهش داری، دکمه‌ی «این یکی رو انتخاب می‌کنم» پایین صفحه رو بزن تا دوستِ همیشگی تو بشه! 💛"
            }
        TutorialStep.CREATE_CARD ->
            "خب! غذای اصلیِ این تخم، کارت‌های درسِ خودته! دکمه‌ی روشنِ «کارت جدید» رو بزن تا اولین کارت رو بسازیم! ✍️"
        TutorialStep.FIRST_REVIEW ->
            when {
                !isInReviewSession && !isAnswerRevealed ->
                    "ایول! کارتت آماده شد! دکمه‌ی «شروع مرور و غذا دادن» رو بزن تا بریم سراغ اولین امتحان! 🎯"
                !isAnswerRevealed ->
                    "اول به سؤال کارت فکر کن؛ بعد دکمه‌ی «نمایش پاسخ» رو بزن تا جواب رو ببینی! 👀"
                else ->
                    "حالا از بین دکمه‌های پایین، روی دکمه‌ی «سخت» بزن تا معنی هر کدوم رو ببینیم!"
            }
        TutorialStep.RATING_HARD ->
            "«سخت» یعنی ای وای یادم رفته بود! 😅 برنامه ۲۰ دقیقه‌ی دیگه دوباره نشونت می‌ده. روی دکمه‌ی «سخت» بزن تا بعدی رو ببینیم!"
        TutorialStep.RATING_MEDIUM ->
            "«متوسط» یعنی با یه کم فکر یادم اومد! 🤔 کارت ۱ روز دیگه برمی‌گرده. حالا دکمه‌ی «متوسط» رو بزن!"
        TutorialStep.RATING_EASY ->
            "«آسان» یعنی چشم‌بسته بلد بودم! 😎 کارت ۲ روز دیگه می‌ره استراحت. روی دکمه‌ی «آسان» بزن!"
        TutorialStep.RATING_TRY ->
            "هیچ نیازی نیست زمان‌ها رو حفظ کنی، جعبه‌ی جی ۵ همه‌چیز رو خودش می‌چینه! حالا یکی از دکمه‌های «سخت»، «متوسط» یا «آسان» رو بزن تا ستاره بره توی تخم! 🌟"
        TutorialStep.STARS_AND_COINS ->
            "توی نوار «ستاره‌ی خاطره» و «سکه» می‌بینی چی جمع کردی! ⭐ ستاره‌ها هیچ‌وقت کم نمی‌شن و تخمت رو بزرگ می‌کنن؛ سکه‌ها هم برای خریدن! روی همین نوار بزن تا ادامه بدیم."
        TutorialStep.HATCHING ->
            "چند تا مرور دیگه که بگذره، این تخم تَرَک می‌خوره و رازش لو می‌ره! 🥚✨ تا اون موقع دکمه‌ی «فروشگاه (قفل)» فعلاً قفله؛ روش بزن تا ادامه بدیم! 🔒"
        TutorialStep.DAILY_STREAK ->
            "این نشانِ «شعله‌ی روزانه» رفیقِ روزانه‌ته! 🔥 روزی حتی یه دونه کارت مرور کنی، شعله‌ت پرنورتر و بزرگ‌تر می‌شه! روش بزن تا بریم مرحله‌ی بعد."
        TutorialStep.REMINDERS ->
            if (remindersDeniedFollowup) {
                "هیچ اشکالی نداره رفیق! 😊 هر وقت دلت خواست از «تنظیمات» می‌تونی یادآور رو روشن کنی!"
            } else {
                "می‌خوای وقت مرورِ کارت‌هات آروم صدات بزنم؟ 🔔 این‌طوری هیچ کارتی از زیر دستت درنمی‌ره!"
            }
        TutorialStep.TOUR_CREATURE ->
            "اینجا توی تبِ «تخم من» (خانه) خونه‌ی گرمِ همراهته؛ همیشه می‌تونی بیای حالش رو بپرسی و باهاش بازی کنی! 🥚💕 روی همین تب بزن."
        TutorialStep.TOUR_CARDS ->
            "توی تبِ «کارت‌ها» کل کلکسیون کارت‌هات چیده شده؛ می‌تونی جست‌وجو یا ویرایششون کنی! 🃏 روی تبِ «کارت‌ها» بزن."
        TutorialStep.TOUR_SHOP ->
            "تخمت که باز بشه، توی تبِ «فروشگاه» با سکه‌هات براش کلاه، عینک و شنلِ باحال می‌خری! 🛍️ روی تبِ «فروشگاه» بزن."
        TutorialStep.TOUR_SETTINGS ->
            "توی تبِ «تنظیمات» هم کنترل همه‌چیز دست توئه؛ حتی صداها و لرزش‌ها رو می‌تونی کم یا خاموش کنی! ⚙️ روی تبِ «تنظیمات» بزن."
        TutorialStep.FINISH ->
            "اینم ۱۰ سکه هدیه‌ی شروع برای وقتی تخمت باز شد! 🪙 هر وقت کمکی خواستی دکمه‌ی ؟ بالای صفحه رو بزن! ✨🎉"
    }

    fun expressionFor(
        step: TutorialStep,
        isAnswerRevealed: Boolean = false,
        remindersDeniedFollowup: Boolean = false
    ): LibrarianExpression = when (step) {
        TutorialStep.WELCOME -> LibrarianExpression.WAVING
        TutorialStep.CHOOSE_EGG -> LibrarianExpression.THINKING
        TutorialStep.CREATE_CARD -> LibrarianExpression.POINTING
        TutorialStep.FIRST_REVIEW ->
            if (isAnswerRevealed) LibrarianExpression.JUMPING_JOY else LibrarianExpression.POINTING
        TutorialStep.RATING_HARD -> LibrarianExpression.THINKING
        TutorialStep.RATING_MEDIUM -> LibrarianExpression.POINTING
        TutorialStep.RATING_EASY -> LibrarianExpression.JUMPING_JOY
        TutorialStep.RATING_TRY -> LibrarianExpression.POINTING
        TutorialStep.STARS_AND_COINS -> LibrarianExpression.JUMPING_JOY
        TutorialStep.HATCHING -> LibrarianExpression.THINKING
        TutorialStep.DAILY_STREAK -> LibrarianExpression.POINTING
        TutorialStep.REMINDERS ->
            if (remindersDeniedFollowup) LibrarianExpression.ENCOURAGING_SAD else LibrarianExpression.THINKING
        TutorialStep.TOUR_CREATURE,
        TutorialStep.TOUR_CARDS,
        TutorialStep.TOUR_SHOP,
        TutorialStep.TOUR_SETTINGS -> LibrarianExpression.POINTING
        TutorialStep.FINISH -> LibrarianExpression.CHEERING
    }

    fun propFor(step: TutorialStep): LibrarianProp = when (step) {
        TutorialStep.WELCOME,
        TutorialStep.CHOOSE_EGG,
        TutorialStep.HATCHING,
        TutorialStep.FINISH -> LibrarianProp.LANTERN
        else -> LibrarianProp.QUILL
    }

    fun nextStepAfter(
        current: TutorialStep,
        hasChosenEgg: Boolean
    ): TutorialStep? = when (current) {
        TutorialStep.WELCOME -> if (hasChosenEgg) TutorialStep.CREATE_CARD else TutorialStep.CHOOSE_EGG
        TutorialStep.CHOOSE_EGG -> TutorialStep.CREATE_CARD
        TutorialStep.CREATE_CARD -> TutorialStep.FIRST_REVIEW
        TutorialStep.FIRST_REVIEW -> TutorialStep.RATING_HARD
        TutorialStep.RATING_HARD -> TutorialStep.RATING_MEDIUM
        TutorialStep.RATING_MEDIUM -> TutorialStep.RATING_EASY
        TutorialStep.RATING_EASY -> TutorialStep.RATING_TRY
        TutorialStep.RATING_TRY -> TutorialStep.STARS_AND_COINS
        TutorialStep.STARS_AND_COINS -> TutorialStep.HATCHING
        TutorialStep.HATCHING -> TutorialStep.DAILY_STREAK
        TutorialStep.DAILY_STREAK -> TutorialStep.REMINDERS
        TutorialStep.REMINDERS -> TutorialStep.TOUR_CREATURE
        TutorialStep.TOUR_CREATURE -> TutorialStep.TOUR_CARDS
        TutorialStep.TOUR_CARDS -> TutorialStep.TOUR_SHOP
        TutorialStep.TOUR_SHOP -> TutorialStep.TOUR_SETTINGS
        TutorialStep.TOUR_SETTINGS -> TutorialStep.FINISH
        TutorialStep.FINISH -> null
    }
}
