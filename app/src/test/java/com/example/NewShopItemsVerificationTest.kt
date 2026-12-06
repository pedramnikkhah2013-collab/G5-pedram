package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.RewardPreferences
import com.example.domain.AchievementId
import com.example.domain.CreatureSpecies
import com.example.domain.ItemCategory
import com.example.domain.ItemRarity
import com.example.domain.ShopCatalog
import com.example.ui.screens.formatHomeSubtitle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NewShopItemsVerificationTest {

    @Test
    fun noDuplicateNamesInCatalog() {
        val names = ShopCatalog.ITEMS.map { it.namePersian }
        val duplicates = names.groupingBy { it }.eachCount().filter { it.value > 1 }
        assertTrue("Found duplicate Persian item names: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun verifySpecificNewHats() {
        val chef = ShopCatalog.findItem("hat_chef")
        assertNotNull(chef)
        assertEquals("کلاه آشپز", chef!!.namePersian)
        assertEquals(ItemCategory.HAT, chef.category)
        assertEquals(ItemRarity.COMMON, chef.rarity)
        assertEquals(15, chef.priceCoins)

        val beanie = ShopCatalog.findItem("hat_pom_beanie")
        assertNotNull(beanie)
        assertEquals("کلاه بافتنی پمپومی", beanie!!.namePersian)
        assertEquals(ItemCategory.HAT, beanie.category)
        assertEquals(ItemRarity.COMMON, beanie.rarity)
        assertEquals(20, beanie.priceCoins)

        val straw = ShopCatalog.findItem("hat_straw_summer")
        assertNotNull(straw)
        assertEquals("کلاه حصیری تابستونی", straw!!.namePersian)
        assertEquals(ItemCategory.HAT, straw.category)
        assertEquals(ItemRarity.COMMON, straw.rarity)
        assertEquals(20, straw.priceCoins)

        val wizard = ShopCatalog.findItem("hat_wizard_purple_stars")
        assertNotNull(wizard)
        assertEquals("کلاه جادوگر ستاره‌دار", wizard!!.namePersian)
        assertEquals(ItemCategory.HAT, wizard.category)
        assertEquals(ItemRarity.RARE, wizard.rarity)
        assertEquals(60, wizard.priceCoins)

        val flowers = ShopCatalog.findItem("hat_flower_crown")
        assertNotNull(flowers)
        assertEquals("تاج گل", flowers!!.namePersian)
        assertEquals(ItemCategory.HAT, flowers.category)
        assertEquals(ItemRarity.RARE, flowers.rarity)
        assertEquals(50, flowers.priceCoins)

        val aviator = ShopCatalog.findItem("hat_aviator_cap")
        assertNotNull(aviator)
        assertEquals("کلاه خلبان", aviator!!.namePersian)
        assertEquals(ItemCategory.HAT, aviator.category)
        assertEquals(ItemRarity.RARE, aviator.rarity)
        assertEquals(70, aviator.priceCoins)

        val crown = ShopCatalog.findItem("hat_tiny_golden_crown")
        assertNotNull(crown)
        assertEquals("تاج طلایی کوچولو", crown!!.namePersian)
        assertEquals(ItemCategory.HAT, crown.category)
        assertEquals(ItemRarity.EPIC, crown.rarity)
        assertEquals(150, crown.priceCoins)

        val grad = ShopCatalog.findItem("hat_graduation_cap")
        assertNotNull(grad)
        assertEquals("کلاه فارغ‌التحصیلی", grad!!.namePersian)
        assertEquals(ItemCategory.HAT, grad.category)
        assertEquals(ItemRarity.EPIC, grad.rarity)
        assertEquals(0, grad.priceCoins)
        assertEquals(AchievementId.REVIEWS_100, grad.achievementRequirement)
        assertTrue(grad.isAchievementExclusive)
    }

    @Test
    fun verifySpecificNewGlasses() {
        val gold = ShopCatalog.findItem("glasses_gold_round")
        assertNotNull(gold)
        assertEquals("عینک گرد قاب‌طلایی", gold!!.namePersian)
        assertEquals(ItemCategory.GLASSES, gold.category)
        assertEquals(ItemRarity.COMMON, gold.rarity)
        assertEquals(15, gold.priceCoins)

        val heart = ShopCatalog.findItem("glasses_heart_pink")
        assertNotNull(heart)
        assertEquals("عینک آفتابی قلبی", heart!!.namePersian)
        assertEquals(ItemCategory.GLASSES, heart.category)
        assertEquals(ItemRarity.COMMON, heart.rarity)
        assertEquals(25, heart.priceCoins)

        val sci = ShopCatalog.findItem("glasses_scientist_goggles")
        assertNotNull(sci)
        assertEquals("عینک دانشمند", sci!!.namePersian)
        assertEquals(ItemCategory.GLASSES, sci.category)
        assertEquals(ItemRarity.RARE, sci.rarity)
        assertEquals(55, sci.priceCoins)

        assertNull(ShopCatalog.findItem("glasses_star_pop"))
        assertNull(ShopCatalog.findItem("glasses_sparkle_stars"))
        assertTrue(ShopCatalog.ITEMS.none { it.namePersian.contains("عینک ستاره‌ای") })
    }

    @Test
    fun verifySpecificNewCapes() {
        val red = ShopCatalog.findItem("cape_classic_red")
        assertNotNull(red)
        assertEquals("شنل قرمز ساده", red!!.namePersian)
        assertEquals(ItemCategory.CAPE, red.category)
        assertEquals(ItemRarity.COMMON, red.rarity)
        assertEquals(25, red.priceCoins)

        val starry = ShopCatalog.findItem("cape_starry_night")
        assertNotNull(starry)
        assertEquals("شنل شب پرستاره", starry!!.namePersian)
        assertEquals(ItemCategory.CAPE, starry.category)
        assertEquals(ItemRarity.RARE, starry.rarity)
        assertEquals(70, starry.priceCoins)

        val royal = ShopCatalog.findItem("cape_royal_purple")
        assertNotNull(royal)
        assertEquals("شنل سلطنتی", royal!!.namePersian)
        assertEquals(ItemCategory.CAPE, royal.category)
        assertEquals(ItemRarity.EPIC, royal.rarity)
        assertEquals(180, royal.priceCoins)

        val rainbow = ShopCatalog.findItem("cape_rainbow_shimmer")
        assertNotNull(rainbow)
        assertEquals("شنل رنگین‌کمانی", rainbow!!.namePersian)
        assertEquals(ItemCategory.CAPE, rainbow.category)
        assertEquals(ItemRarity.LEGENDARY, rainbow.rarity)
        assertEquals(0, rainbow.priceCoins)
        assertEquals(AchievementId.STREAK_30, rainbow.achievementRequirement)
        assertTrue(rainbow.isAchievementExclusive)
    }

    @Test
    fun verifySpecificNewAccessories() {
        val bowtie = ShopCatalog.findItem("acc_red_bowtie_simple")
        assertNotNull(bowtie)
        assertEquals("پاپیون قرمز", bowtie!!.namePersian)
        assertEquals(ItemCategory.ACCESSORY, bowtie.category)
        assertEquals(ItemRarity.COMMON, bowtie.rarity)
        assertEquals(15, bowtie.priceCoins)

        val scarf = ShopCatalog.findItem("acc_striped_wool_scarf")
        assertNotNull(scarf)
        assertEquals("شال پشمی راه‌راه", scarf!!.namePersian)
        assertEquals(ItemCategory.ACCESSORY, scarf.category)
        assertEquals(ItemRarity.COMMON, scarf.rarity)
        assertEquals(20, scarf.priceCoins)

        assertNull(ShopCatalog.findItem("acc_angel_wings"))
        assertNull(ShopCatalog.findItem("acc_butterfly_wings"))
        assertTrue(ShopCatalog.ITEMS.none { it.namePersian.contains("بال‌های") })

        val rubyBowtie = ShopCatalog.findItem("acc_red_bowtie")
        assertNotNull(rubyBowtie)
        assertEquals("پاپیون یاقوتی", rubyBowtie!!.namePersian)
        assertEquals(ItemRarity.EPIC, rubyBowtie.rarity)
        assertEquals(120, rubyBowtie.priceCoins)

        val necklace = ShopCatalog.findItem("acc_star_necklace")
        assertNotNull(necklace)
        assertEquals("گردنبند ستاره", necklace!!.namePersian)
        assertEquals(ItemCategory.ACCESSORY, necklace.category)
        assertEquals(ItemRarity.RARE, necklace.rarity)
        assertEquals(60, necklace.priceCoins)

        val halo = ShopCatalog.findItem("acc_glowing_halo")
        assertNotNull(halo)
        assertEquals("هاله‌ی نورانی", halo!!.namePersian)
        assertEquals(ItemCategory.ACCESSORY, halo.category)
        assertEquals(ItemRarity.LEGENDARY, halo.rarity)
        assertEquals(0, halo.priceCoins)
        assertEquals(AchievementId.STREAK_100, halo.achievementRequirement)
        assertTrue(halo.isAchievementExclusive)
    }

    @Test
    fun verifySpecificNewBackgrounds() {
        val garden = ShopCatalog.findItem("bg_spring_garden")
        assertNotNull(garden)
        assertEquals("باغ بهاری", garden!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, garden.category)
        assertEquals(ItemRarity.COMMON, garden.rarity)
        assertEquals(30, garden.priceCoins)

        val beach = ShopCatalog.findItem("bg_sunset_beach")
        assertNotNull(beach)
        assertEquals("ساحل غروب", beach!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, beach.category)
        assertEquals(ItemRarity.RARE, beach.rarity)
        assertEquals(70, beach.priceCoins)

        val nook = ShopCatalog.findItem("bg_library_nook")
        assertNotNull(nook)
        assertEquals("گوشه‌ی کتاب‌خونه", nook!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, nook.category)
        assertEquals(ItemRarity.RARE, nook.rarity)
        assertEquals(75, nook.priceCoins)

        val starryNight = ShopCatalog.findItem("bg_starry_crescent_night")
        assertNotNull(starryNight)
        assertEquals("آسمون پرستاره", starryNight!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, starryNight.category)
        assertEquals(ItemRarity.RARE, starryNight.rarity)
        assertEquals(80, starryNight.priceCoins)

        val autumn = ShopCatalog.findItem("bg_autumn_golden_forest")
        assertNotNull(autumn)
        assertEquals("جنگل پاییزی", autumn!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, autumn.category)
        assertEquals(ItemRarity.EPIC, autumn.rarity)
        assertEquals(150, autumn.priceCoins)

        val treehouse = ShopCatalog.findItem("bg_lantern_treehouse")
        assertNotNull(treehouse)
        assertEquals("خونه‌ی درختی", treehouse!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, treehouse.category)
        assertEquals(ItemRarity.EPIC, treehouse.rarity)
        assertEquals(180, treehouse.priceCoins)

        val castle = ShopCatalog.findItem("bg_cloud_castle")
        assertNotNull(castle)
        assertEquals("قصر ابری", castle!!.namePersian)
        assertEquals(ItemCategory.BACKGROUND, castle.category)
        assertEquals(ItemRarity.EPIC, castle.rarity)
        assertEquals(0, castle.priceCoins)
        assertEquals(AchievementId.STREAK_7, castle.achievementRequirement)
        assertTrue(castle.isAchievementExclusive)
    }

    @Test
    fun defaultBackgroundRemainsUnlocked() {
        val defaultBg = ShopCatalog.findItem(ShopCatalog.DEFAULT_BACKGROUND_ID)
        assertNotNull(defaultBg)
        assertEquals("میز چوبی کنار پنجره", defaultBg!!.namePersian)
        assertTrue(defaultBg.starterUnlocked)
        assertEquals(0, defaultBg.priceCoins)
    }

    @Test
    fun expensiveItemsStrictlyCorrespondToHigherRaritiesInEveryCategory() {
        ItemCategory.entries.forEach { category ->
            val paidItems = ShopCatalog.ITEMS.filter {
                it.category == category && !it.isAchievementExclusive && !it.starterUnlocked
            }
            val orderedTiers = listOf(ItemRarity.COMMON, ItemRarity.RARE, ItemRarity.EPIC, ItemRarity.LEGENDARY)
            var maxPrevPrice = 0
            orderedTiers.forEach { rarity ->
                val tierItems = paidItems.filter { it.rarity == rarity }
                if (tierItems.isNotEmpty()) {
                    val minTierPrice = tierItems.minOf { it.priceCoins }
                    assertTrue(
                        "$category $rarity min price ($minTierPrice) must exceed previous tier max ($maxPrevPrice)",
                        minTierPrice > maxPrevPrice
                    )
                    maxPrevPrice = tierItems.maxOf { it.priceCoins }
                }
            }
        }
    }

    @Test
    fun removedBadItemsAreRefundedOnceAndClearedFromEquippedLoadout() {
        runBlocking {
            val app = ApplicationProvider.getApplicationContext<android.app.Application>()
            val rewardPrefs = RewardPreferences(app)
            rewardPrefs.resetAllForTesting()

            rewardPrefs.seedRemovedItemsForTesting(
                coins = 25,
                unlockedIds = setOf(
                    "bg_old_library",
                    "glasses_star_pop",
                    "glasses_sparkle_stars",
                    "acc_angel_wings",
                    "acc_butterfly_wings"
                ),
                equippedGlassesId = "glasses_sparkle_stars",
                equippedAccessoryId = "acc_butterfly_wings"
            )
            rewardPrefs.ensureMigrated()

            val firstRead = rewardPrefs.getRewardState()
            assertEquals(RewardPreferences.CURRENT_DATA_VERSION, firstRead.dataVersion)
            assertEquals(25 + 72 + 120 + 80 + 160, firstRead.coins)
            assertFalse("glasses_star_pop" in firstRead.unlockedItemIds)
            assertFalse("glasses_sparkle_stars" in firstRead.unlockedItemIds)
            assertFalse("acc_angel_wings" in firstRead.unlockedItemIds)
            assertFalse("acc_butterfly_wings" in firstRead.unlockedItemIds)
            assertNull(firstRead.equippedLoadout.glassesId)
            assertNull(firstRead.equippedLoadout.accessoryId)

            // Re-running migration and reading must NOT double refund
            rewardPrefs.ensureMigrated()
            val secondRead = rewardPrefs.getRewardState()
            assertEquals(firstRead.coins, secondRead.coins)

            rewardPrefs.resetAllForTesting()
        }
    }

    @Test
    fun homeSubtitleDoesNotDuplicateSpeciesNameWhenUnnamed() {
        val speciesLabel = CreatureSpecies.MOSS.speciesLabelPersian
        assertEquals(
            speciesLabel,
            formatHomeSubtitle(
                companionName = speciesLabel,
                hasHatched = true,
                speciesLabel = speciesLabel
            )
        )
        assertEquals(
            "خزه‌جان • $speciesLabel",
            formatHomeSubtitle(
                companionName = "خزه‌جان",
                hasHatched = true,
                speciesLabel = speciesLabel
            )
        )
        assertEquals(
            "همراه و کمک‌دست یادگیری تو",
            formatHomeSubtitle(
                companionName = CreatureSpecies.MOSS.eggTitlePersian,
                hasHatched = false,
                speciesLabel = speciesLabel
            )
        )
    }
}
