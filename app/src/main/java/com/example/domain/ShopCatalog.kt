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
            id = "bg_starry_garden",
            namePersian = "باغ ستاره‌باران",
            descriptionPersian = "شب آبی پرستاره برای خیال‌پردازی و مرور شبانه.",
            category = ItemCategory.BACKGROUND,
            rarity = ItemRarity.RARE,
            priceCoins = 55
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
            id = "hat_wizard_star",
            namePersian = "کلاه جادوگر ستاره‌ای",
            descriptionPersian = "کلاه سرمه‌ای با نقش ستاره‌های طلایی درخشان.",
            category = ItemCategory.HAT,
            rarity = ItemRarity.RARE,
            priceCoins = 42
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
            id = "glasses_cool_shades",
            namePersian = "عینک آفتابی خفن",
            descriptionPersian = "مخصوص لحظه‌هایی که همه‌ی کارت‌ها را آسان می‌زنی!",
            category = ItemCategory.GLASSES,
            rarity = ItemRarity.RARE,
            priceCoins = 38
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
            id = "cape_midnight_blue",
            namePersian = "شنل آبی شب",
            descriptionPersian = "شنل سرمه‌ای بلند با حاشیه‌ی نقره‌ای مهتاب.",
            category = ItemCategory.CAPE,
            rarity = ItemRarity.RARE,
            priceCoins = 48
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
            id = "acc_cozy_scarf",
            namePersian = "شال‌گردن گرم پاییزی",
            descriptionPersian = "شال‌گردن نرم طلایی-نارنجی برای روزهای خنک.",
            category = ItemCategory.ACCESSORY,
            rarity = ItemRarity.RARE,
            priceCoins = 34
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

    fun findItem(id: String?): CollectibleItem? = if (id == null) null else ITEMS.firstOrNull { it.id == id }
}
