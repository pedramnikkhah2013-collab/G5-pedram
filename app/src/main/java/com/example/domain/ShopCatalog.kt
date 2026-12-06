package com.example.domain

enum class ItemCategory(val titlePersian: String) {
    HAT("کلاه"),
    GLASSES("عینک"),
    CAPE("شنل"),
    ACCESSORY("اکسسوری"),
    BACKGROUND("پس‌زمینه")
}

enum class ItemRarity(val titlePersian: String, val badgeColorHex: Long) {
    COMMON("معمولی", 0xFF5D7A99),
    RARE("کمیاب", 0xFF287D9C),
    EPIC("حماسی", 0xFF8338EC),
    LEGENDARY("افسانه‌ای", 0xFFD98A2B)
}

enum class AchievementId(
    val id: String,
    val titlePersian: String,
    val descriptionPersian: String,
    val rewardItemId: String
) {
    STREAK_7(
        id = "ach_streak_7",
        titlePersian = "شعله‌ی ۷ روزه",
        descriptionPersian = "۷ روز پشت سر هم کارت مرور کن",
        rewardItemId = "hat_streak_7"
    ),
    STREAK_30(
        id = "ach_streak_30",
        titlePersian = "قهرمان ۳۰ روزه",
        descriptionPersian = "۳۰ روز پشت سر هم به جی سر بزن و مرور کن",
        rewardItemId = "cape_streak_30"
    ),
    STREAK_100(
        id = "ach_streak_100",
        titlePersian = "اسطوره‌ی ۱۰۰ روزه",
        descriptionPersian = "۱۰۰ روز استمرار پیاپی در مرور خاطره‌ها",
        rewardItemId = "acc_streak_100"
    ),
    REVIEWS_100(
        id = "ach_reviews_100",
        titlePersian = "جمع‌آورنده‌ی ۱۰۰ خاطره",
        descriptionPersian = "۱۰۰ کارت را با موفقیت مرور کن",
        rewardItemId = "acc_reviews_100"
    )
}

data class CollectibleItem(
    val id: String,
    val namePersian: String,
    val descriptionPersian: String,
    val category: ItemCategory,
    val rarity: ItemRarity,
    val priceCoins: Int,
    val achievementRequirement: AchievementId? = null,
    val starterUnlocked: Boolean = false
) {
    val isAchievementExclusive: Boolean
        get() = achievementRequirement != null
}

data class EquippedLoadout(
    val hatId: String? = null,
    val glassesId: String? = null,
    val capeId: String? = null,
    val accessoryId: String? = null,
    val backgroundId: String = ShopCatalog.DEFAULT_BACKGROUND_ID
)

object ShopCatalog {
    const val DEFAULT_BACKGROUND_ID = "bg_old_library"

    val ITEMS: List<CollectibleItem> = listOf(
        // --- BACKGROUNDS ---
        CollectibleItem(
            id = "bg_old_library",
            namePersian = "میز چوبی کنار پنجره",
            descriptionPersian = "یک میز چوبی گرم و دنج کنار پنجره‌ای با نور ملایم عصر.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.COMMON,
            priceCoins = 0,
            starterUnlocked = true
        ),
        CollectibleItem(
            id = "bg_cozy_forest",
            namePersian = "کلبه جنگلی آرام",
            descriptionPersian = "اتاقی پر از برگ‌های پاییزی و نور گرم خورشید.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.COMMON,
            priceCoins = 25
        ),
        CollectibleItem(
            id = "bg_spring_garden",
            namePersian = "باغ بهاری",
            descriptionPersian = "باغچه‌ای سرسبز و شاداب پر از شکوفه‌های صورتی و پروانه‌های رقصان.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.COMMON,
            priceCoins = 30
        ),
        CollectibleItem(
            id = "bg_starry_garden",
            namePersian = "باغ ستاره‌باران",
            descriptionPersian = "شب آبی پرستاره برای خیال‌پردازی و مرور شبانه.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.RARE,
            priceCoins = 55
        ),
        CollectibleItem(
            id = "bg_sunset_beach",
            namePersian = "ساحل غروب",
            descriptionPersian = "ساحل آرام و دل‌نشین هنگام غروب خورشید با امواج ملایم دریا.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.RARE,
            priceCoins = 70
        ),
        CollectibleItem(
            id = "bg_library_nook",
            namePersian = "گوشه‌ی کتاب‌خونه",
            descriptionPersian = "کنج دنج مطالعه کنار شومینه گرم، قفسه‌های چوبی کتاب و نور ملایم چراغ.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.RARE,
            priceCoins = 75
        ),
        CollectibleItem(
            id = "bg_starry_crescent_night",
            namePersian = "آسمون پرستاره",
            descriptionPersian = "آسمان شب بی‌کران پر از ستاره‌های نقره‌ای و هلال ماه طلایی تابان.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.RARE,
            priceCoins = 80
        ),
        CollectibleItem(
            id = "bg_aurora_snow",
            namePersian = "دشت شفق و برف",
            descriptionPersian = "آسمان سبز و بنفش شفق قطبی روی برف‌های درخشان.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.EPIC,
            priceCoins = 95
        ),
        CollectibleItem(
            id = "bg_autumn_golden_forest",
            namePersian = "جنگل پاییزی",
            descriptionPersian = "جنگلی با درختان نارنجی و طلایی و برگ‌های پاییزی معلق در هوا.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.EPIC,
            priceCoins = 150
        ),
        CollectibleItem(
            id = "bg_lantern_treehouse",
            namePersian = "خونه‌ی درختی",
            descriptionPersian = "کلبه‌ی چوبی بالای درخت تنومند با فانوس‌های درخشان و محیطی جادویی.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.EPIC,
            priceCoins = 180
        ),
        CollectibleItem(
            id = "bg_cloud_castle",
            namePersian = "قصر ابری",
            descriptionPersian = "قصری رویایی و باشکوه معلق روی ابرهای صورتی نرم؛ هدیه‌ی استمرار ۷ روزه!",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.EPIC,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_7
        ),
        CollectibleItem(
            id = "bg_memory_galaxy",
            namePersian = "تالار ستاره‌های درخشان",
            descriptionPersian = "آسمان شب بنفش و آبی پر از سحابی‌های طلایی و درخشان.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 160
        ),

        // --- HATS ---
        CollectibleItem(
            id = "hat_paper_boat",
            namePersian = "کلاه کاغذی یادداشت",
            descriptionPersian = "یک کلاه بامزه‌ی کاغذی ساخته شده از برگه‌های تمرین.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.COMMON,
            priceCoins = 18
        ),
        CollectibleItem(
            id = "hat_chef",
            namePersian = "کلاه آشپز",
            descriptionPersian = "یک کلاه سفید پفی سرآشپز برای آماده‌کردن لقمه‌های خوشمزه‌ی یادگیری.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.COMMON,
            priceCoins = 15
        ),
        CollectibleItem(
            id = "hat_pom_beanie",
            namePersian = "کلاه بافتنی پمپومی",
            descriptionPersian = "کلاه گرم و نرم زمستانی با یک پم‌پم پشمالو بالای آن.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.COMMON,
            priceCoins = 20
        ),
        CollectibleItem(
            id = "hat_straw_summer",
            namePersian = "کلاه حصیری تابستونی",
            descriptionPersian = "کلاه حصیری خنک با روبان قرمز برای روزهای آفتابی تابستان.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.COMMON,
            priceCoins = 20
        ),
        CollectibleItem(
            id = "hat_wizard_star",
            namePersian = "کلاه جادوگر ستاره‌ای",
            descriptionPersian = "کلاه سرمه‌ای با نقش ستاره‌های طلایی درخشان.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 42
        ),
        CollectibleItem(
            id = "hat_wizard_purple_stars",
            namePersian = "کلاه جادوگر ستاره‌دار",
            descriptionPersian = "کلاه مخملی بنفش جادویی پوشیده از ستاره‌های طلایی درخشان.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 60
        ),
        CollectibleItem(
            id = "hat_flower_crown",
            namePersian = "تاج گل",
            descriptionPersian = "حلقه‌ای زیبا بافته شده از شکوفه‌ها و برگ‌های رنگارنگ بهاری.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 50
        ),
        CollectibleItem(
            id = "hat_aviator_cap",
            namePersian = "کلاه خلبان",
            descriptionPersian = "کلاه چرمی ماجراجویانه خلبانی همراه با عینک کوچک محافظ پرواز.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 70
        ),
        CollectibleItem(
            id = "hat_astronaut",
            namePersian = "کلاهخود فضانورد",
            descriptionPersian = "برای کنجکاوی‌های بین‌ستاره‌ای و یادگیری‌های هیجان‌انگیز!",
            category = ItemCategory.HAT,
            rarity = ItemRarity.EPIC,
            priceCoins = 80
        ),
        CollectibleItem(
            id = "hat_tiny_golden_crown",
            namePersian = "تاج طلایی کوچولو",
            descriptionPersian = "یک تاج طلایی کوچک و ظریف با نگین‌های درخشان روی سر جی.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.EPIC,
            priceCoins = 150
        ),
        CollectibleItem(
            id = "hat_graduation_cap",
            namePersian = "کلاه فارغ‌التحصیلی",
            descriptionPersian = "کلاه مشکی چهارگوش با منگوله‌ی طلایی؛ هدیه‌ی ارزشمند مرور ۱۰۰ کارت!",
            category = ItemCategory.HAT,
            rarity = ItemRarity.EPIC,
            priceCoins = 0,
            achievementRequirement = AchievementId.REVIEWS_100
        ),
        CollectibleItem(
            id = "hat_guardian_crown",
            namePersian = "تاج ستاره‌ای طلایی",
            descriptionPersian = "تاج طلایی مزین به یاقوت و ستاره‌ی درخشان.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 140
        ),
        CollectibleItem(
            id = "hat_streak_7",
            namePersian = "کلاه شعله‌ی ۷ روزه",
            descriptionPersian = "هدیه‌ی ویژه برای ۷ روز استمرار پیاپی!",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_7
        ),

        // --- GLASSES ---
        CollectibleItem(
            id = "glasses_round_scholar",
            namePersian = "عینک گرد کتابخوان",
            descriptionPersian = "جی را شبیه دانشمندهای کوچک و باهوش می‌کند.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.COMMON,
            priceCoins = 15
        ),
        CollectibleItem(
            id = "glasses_gold_round",
            namePersian = "عینک گرد قاب‌طلایی",
            descriptionPersian = "عینک گرد با فریم فلزی طلایی و براق برای مطالعه‌ی دقیق کارت‌ها.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.COMMON,
            priceCoins = 15
        ),
        CollectibleItem(
            id = "glasses_heart_pink",
            namePersian = "عینک آفتابی قلبی",
            descriptionPersian = "عینک آفتابی فانتزی صورتی با فریم قلبی شکل و مهربان.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.COMMON,
            priceCoins = 25
        ),
        CollectibleItem(
            id = "glasses_cool_shades",
            namePersian = "عینک آفتابی خفن",
            descriptionPersian = "مخصوص لحظه‌هایی که همه‌ی کارت‌ها را آسان می‌زنی!",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.RARE,
            priceCoins = 38
        ),
        CollectibleItem(
            id = "glasses_scientist_goggles",
            namePersian = "عینک دانشمند",
            descriptionPersian = "عینک گرد پژوهشگری با ذره‌بین کوچکی روی لنز برای کنجکاوی علمی.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.RARE,
            priceCoins = 55
        ),
        CollectibleItem(
            id = "glasses_star_pop",
            namePersian = "عینک ستاره‌ای درخشان",
            descriptionPersian = "عینک طلایی به شکل ستاره برای روزهای پرانرژی.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.EPIC,
            priceCoins = 72
        ),
        CollectibleItem(
            id = "glasses_sparkle_stars",
            namePersian = "عینک ستاره‌ای",
            descriptionPersian = "عینک ستاره‌ای پر زرق‌وبرق و درخشان برای درخشش بی‌نهایت جی.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.EPIC,
            priceCoins = 120
        ),
        CollectibleItem(
            id = "glasses_cosmic_monocle",
            namePersian = "تک‌چشمی کهکشانی",
            descriptionPersian = "عدسی کریستالی باستانی برای دیدن خاطره‌های پنهان.",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 120
        ),

        // --- CAPES ---
        CollectibleItem(
            id = "cape_leaf_green",
            namePersian = "شنل سبز جنگلی",
            descriptionPersian = "شنل نرم و سبک به رنگ برگ‌های بهاری.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.COMMON,
            priceCoins = 22
        ),
        CollectibleItem(
            id = "cape_classic_red",
            namePersian = "شنل قرمز ساده",
            descriptionPersian = "شنل کلاسیک مخملی قرمز رنگ با سگک طلایی درخشان دور گردن.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.COMMON,
            priceCoins = 25
        ),
        CollectibleItem(
            id = "cape_midnight_blue",
            namePersian = "شنل آبی شب",
            descriptionPersian = "شنل سرمه‌ای بلند با حاشیه‌ی نقره‌ای مهتاب.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.RARE,
            priceCoins = 48
        ),
        CollectibleItem(
            id = "cape_starry_night",
            namePersian = "شنل شب پرستاره",
            descriptionPersian = "شنل آبی عمیق و شب‌رنگ پر از ستاره‌های چشمک‌زن نقره‌ای.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.RARE,
            priceCoins = 70
        ),
        CollectibleItem(
            id = "cape_streak_30",
            namePersian = "شنل قهرمان ۳۰ روزه",
            descriptionPersian = "شنل آتشین و باشکوه برای قهرمانان ۳۰ روز استمرار!",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.EPIC,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_30
        ),
        CollectibleItem(
            id = "cape_royal_purple",
            namePersian = "شنل سلطنتی",
            descriptionPersian = "شنل باشکوه ارغوانی سلطنتی با لبه‌های نرم و خزدار سفید.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.EPIC,
            priceCoins = 180
        ),
        CollectibleItem(
            id = "cape_rainbow_shimmer",
            namePersian = "شنل رنگین‌کمانی",
            descriptionPersian = "شنل لطیف و هفت‌رنگ شگفت‌انگیز برای قهرمانان استمرار ۳۰ روزه!",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_30
        ),
        CollectibleItem(
            id = "cape_nebula_royal",
            namePersian = "شنل کهکشانی افسانه‌ای",
            descriptionPersian = "بافته شده از نور ستاره‌ها و گرد طلا.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 150
        ),

        // --- ACCESSORIES ---
        CollectibleItem(
            id = "acc_red_bowtie",
            namePersian = "پاپیون یاقوتی",
            descriptionPersian = "یک پاپیون خوش‌رنگ برای شیک‌پوش شدن جی.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.COMMON,
            priceCoins = 14
        ),
        CollectibleItem(
            id = "acc_red_bowtie_simple",
            namePersian = "پاپیون قرمز",
            descriptionPersian = "پاپیون کوچک قرمز و شاداب برای استایل مرتب و آراسته.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.COMMON,
            priceCoins = 15
        ),
        CollectibleItem(
            id = "acc_striped_wool_scarf",
            namePersian = "شال پشمی راه‌راه",
            descriptionPersian = "شال‌گردن بافتنی با راه‌راه‌های رنگی برای روزهای برفی و خنک.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.COMMON,
            priceCoins = 20
        ),
        CollectibleItem(
            id = "acc_cozy_scarf",
            namePersian = "شال‌گردن گرم پاییزی",
            descriptionPersian = "شال‌گردن نرم طلایی-نارنجی برای روزهای خنک.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.RARE,
            priceCoins = 34
        ),
        CollectibleItem(
            id = "acc_angel_wings",
            namePersian = "بال‌های فرشته‌ای",
            descriptionPersian = "یک جفت بال کوچک پروانه‌ای پردار سفید و آسمانی پشت کمر جی.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.RARE,
            priceCoins = 80
        ),
        CollectibleItem(
            id = "acc_star_necklace",
            namePersian = "گردنبند ستاره",
            descriptionPersian = "گردنبند ظریف با پلاک ستاره‌ی طلایی تابان و روشن.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.RARE,
            priceCoins = 60
        ),
        CollectibleItem(
            id = "acc_reviews_100",
            namePersian = "فانوس دانایی",
            descriptionPersian = "فانوس نورانی ویژه پس از مرور ۱۰۰ فلش‌کارت!",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.EPIC,
            priceCoins = 0,
            achievementRequirement = AchievementId.REVIEWS_100
        ),
        CollectibleItem(
            id = "acc_butterfly_wings",
            namePersian = "بال‌های پروانه‌ای",
            descriptionPersian = "بال‌های بزرگ رنگارنگ و خیره‌کننده با نقش‌های ظریف پروانه‌ای.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.EPIC,
            priceCoins = 160
        ),
        CollectibleItem(
            id = "acc_glowing_halo",
            namePersian = "هاله‌ی نورانی",
            descriptionPersian = "هاله‌ی نور طلایی شناور بالای سر با درخشش‌های ملایم و ماندگار!",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_100
        ),
        CollectibleItem(
            id = "acc_streak_100",
            namePersian = "هاله‌ی شفق اسطوره‌ای",
            descriptionPersian = "نشان افتخار جاودانه برای ۱۰۰ روز استمرار شگفت‌انگیز!",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.LEGENDARY,
            priceCoins = 0,
            achievementRequirement = AchievementId.STREAK_100
        )
    )

    val STARTER_UNLOCKED_IDS: Set<String> = ITEMS.filter { it.starterUnlocked }.map { it.id }.toSet()

    fun findItem(id: String?): CollectibleItem? = when (id) {
        null -> null
        "bg_sunny_window_desk" -> ITEMS.firstOrNull { it.id == "bg_old_library" }
        else -> ITEMS.firstOrNull { it.id == id }
    }
}
