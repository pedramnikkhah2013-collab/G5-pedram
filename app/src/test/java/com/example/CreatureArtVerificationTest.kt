package com.example

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.domain.CreatureSpecies
import com.example.domain.GeeMood
import com.example.domain.ItemCategory
import com.example.domain.ShopCatalog
import com.example.ui.components.computeAnchorSpec
import com.example.ui.components.drawEquippedAccessory
import com.example.ui.components.drawEquippedCape
import com.example.ui.components.drawEquippedGlasses
import com.example.ui.components.drawEquippedHat
import com.example.ui.components.drawMysteryEgg
import com.example.ui.components.drawRoomBackground
import com.example.ui.components.drawSpeciesCreatureBody
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CreatureArtVerificationTest {

    @Test
    fun allSpeciesAndStages_haveValidProportionalAnchorsWithinCanvas() {
        val w = 360f
        val h = 360f
        val cx = w * 0.5f
        val cy = h * 0.60f
        val unit = minOf(w, h) * 0.285f

        CreatureSpecies.entries.forEach { species ->
            var previousScale = 0f
            for (stage in 2..6) {
                val anchor = computeAnchorSpec(species, stage, cx, cy, unit)
                assertTrue("${species.id} s$stage headTopY >= 0", anchor.headTopY > 0f)
                assertTrue("${species.id} s$stage headTopY < eyeY", anchor.headTopY < anchor.eyeY)
                assertTrue("${species.id} s$stage eyeY < mouthY", anchor.eyeY < anchor.mouthY)
                assertTrue("${species.id} s$stage mouthY < neckY", anchor.mouthY < anchor.neckY)
                assertTrue("${species.id} s$stage capeTop < capeBottom", anchor.capeTopY < anchor.capeBottomY)
                assertTrue("${species.id} s$stage eyes don't overlap", anchor.eyeDx > anchor.eyeR * 1.05f)
                assertTrue("${species.id} s$stage stage grows", anchor.itemScale > previousScale)
                previousScale = anchor.itemScale
            }
        }
    }

    @Test
    fun allEggs_renderDistinctlyWithoutOverlapErrors() {
        val rendered = CreatureSpecies.entries.associateWith { species ->
            renderEggBitmap(species)
        }

        val speciesList = CreatureSpecies.entries
        for (i in speciesList.indices) {
            for (j in i + 1 until speciesList.size) {
                val a = rendered[speciesList[i]]!!
                val b = rendered[speciesList[j]]!!
                val diff = countDifferentPixels(a, b)
                assertTrue(
                    "Eggs ${speciesList[i].id} and ${speciesList[j].id} should look distinct (diff=$diff)",
                    diff > 800
                )
            }
        }
    }

    @Test
    fun allCreaturesAcrossAllStagesMoodsAndWearables_renderDistinctlyAndEvolveVisibly() {
        val hats = ShopCatalog.ITEMS.filter { it.category == com.example.domain.ItemCategory.HAT }.map { it.id }
        val glasses = ShopCatalog.ITEMS.filter { it.category == com.example.domain.ItemCategory.GLASSES }.map { it.id }
        val capes = ShopCatalog.ITEMS.filter { it.category == com.example.domain.ItemCategory.CAPE }.map { it.id }
        val accs = ShopCatalog.ITEMS.filter { it.category == com.example.domain.ItemCategory.ACCESSORY }.map { it.id }

        // 1. Every species x stage (2..6) visibly evolves from stage to stage
        val stageBitmaps = mutableMapOf<Pair<CreatureSpecies, Int>, ImageBitmap>()
        CreatureSpecies.entries.forEach { species ->
            for (stage in 2..6) {
                val bmp = renderCreatureBitmap(
                    species = species,
                    stage = stage,
                    mood = GeeMood.HAPPY,
                    hatId = hats[(stage - 2) % hats.size],
                    glassesId = if (species == CreatureSpecies.STAR && stage >= 3) null else glasses[(stage - 2) % glasses.size],
                    capeId = capes[(stage - 2) % capes.size],
                    accId = accs[(stage - 2) % accs.size]
                )
                stageBitmaps[species to stage] = bmp
                assertTrue("${species.id} s$stage drew non-empty pixels", countNonTransparentPixels(bmp) > 2000)
            }
            for (stage in 2..5) {
                val diff = countDifferentPixels(stageBitmaps[species to stage]!!, stageBitmaps[species to (stage + 1)]!!)
                assertTrue("${species.id} stage $stage -> ${stage + 1} should visibly change (diff=$diff)", diff > 500)
            }
        }

        // 2. At each growth stage, every species looks distinct from every other species
        val speciesList = CreatureSpecies.entries
        for (stage in 2..6) {
            for (i in speciesList.indices) {
                for (j in i + 1 until speciesList.size) {
                    val bmpA = renderCreatureBitmap(speciesList[i], stage, GeeMood.COZY)
                    val bmpB = renderCreatureBitmap(speciesList[j], stage, GeeMood.COZY)
                    val diff = countDifferentPixels(bmpA, bmpB)
                    assertTrue(
                        "Stage $stage ${speciesList[i].id} vs ${speciesList[j].id} should look distinct (diff=$diff)",
                        diff > 1500
                    )
                }
            }
        }

        // 3. Sleepy, blinking, and star-eating moods render cleanly for every species without border clipping at Stage 6
        CreatureSpecies.entries.forEach { species ->
            val sleepyBmp = renderCreatureBitmap(species, 4, GeeMood.SLEEPY)
            assertTrue("${species.id} sleepy drew pixels", countNonTransparentPixels(sleepyBmp) > 2000)

            val blinkBmp = renderCreatureBitmap(species, 4, GeeMood.HAPPY, isBlinking = true)
            assertTrue("${species.id} blink drew pixels", countNonTransparentPixels(blinkBmp) > 2000)

            val eatBmp = renderCreatureBitmap(species, 4, GeeMood.HAPPY, mouthOpen = 0.8f)
            assertTrue("${species.id} eatStar drew pixels", countNonTransparentPixels(eatBmp) > 2000)

            val cheekyBmp = renderCreatureBitmap(species, 4, GeeMood.HAPPY, isCheekyTease = true)
            val normalBmp = renderCreatureBitmap(species, 4, GeeMood.HAPPY, isCheekyTease = false)
            assertTrue(
                "${species.id} cheeky tease expression should visibly differ from normal face",
                countDifferentPixels(cheekyBmp, normalBmp) > 20
            )

            val normalEggBmp = renderEggBitmap(species, isCheekyTease = false)
            val cheekyEggBmp = renderEggBitmap(species, isCheekyTease = true)
            assertTrue(
                "${species.id} cheeky egg squint should visibly differ from calm egg",
                countDifferentPixels(normalEggBmp, cheekyEggBmp) > 20
            )

            val maxStageBmp = renderCreatureBitmap(
                species = species,
                stage = 6,
                mood = GeeMood.HAPPY,
                hatId = hats.last(),
                glassesId = glasses.first(),
                capeId = capes.last(),
                accId = accs.last()
            )
            assertTrue(
                "${species.id} Stage 6 fits cleanly inside canvas edges without clipping",
                countEdgeBorderPixels(maxStageBmp) == 0
            )
        }
    }

    @Test
    fun allShopBackgroundsRenderDistinctlyAndRedesignBowTiesDifferVisibly() {
        val bgItems = ShopCatalog.ITEMS.filter { it.category == ItemCategory.BACKGROUND }
        val bgBitmaps = bgItems.associate { item ->
            val size = 240
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
            CanvasDrawScope().draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Rtl,
                canvas = Canvas(bmp),
                size = Size(size.toFloat(), size.toFloat())
            ) {
                drawRoomBackground(item.id, size.toFloat(), size.toFloat(), shimmer = 0.85f, idleWave = 0.9f)
            }
            item.id to bmp
        }
        val bgIds = bgBitmaps.keys.toList()
        for (i in bgIds.indices) {
            for (j in i + 1 until bgIds.size) {
                val diff = countDifferentPixels(bgBitmaps[bgIds[i]]!!, bgBitmaps[bgIds[j]]!!)
                assertTrue(
                    "Background ${bgIds[i]} and ${bgIds[j]} should look distinct (diff=$diff)",
                    diff > 300
                )
            }
        }

        // Verify Simple Red Bow Tie vs Ruby Bow Tie render visibly different on all 5 creatures
        CreatureSpecies.entries.forEach { species ->
            val simpleBmp = renderCreatureBitmap(species, stage = 4, mood = GeeMood.HAPPY, accId = "acc_red_bowtie_simple")
            val rubyBmp = renderCreatureBitmap(species, stage = 4, mood = GeeMood.HAPPY, accId = "acc_red_bowtie")
            val diff = countDifferentPixels(simpleBmp, rubyBmp)
            assertTrue(
                "${species.id}: acc_red_bowtie and acc_red_bowtie_simple should look visually distinct (diff=$diff)",
                diff > 15
            )
        }
    }

    private fun renderEggBitmap(species: CreatureSpecies, isCheekyTease: Boolean = false): ImageBitmap {
        val size = 240
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
        val drawScope = CanvasDrawScope()
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Rtl,
            canvas = Canvas(bmp),
            size = Size(size.toFloat(), size.toFloat())
        ) {
            drawMysteryEgg(
                species = species,
                cx = size * 0.5f,
                cy = size * 0.56f,
                unit = size * 0.30f,
                shimmer = 0.9f,
                breath = 0.5f,
                showNest = true,
                isCheekyTease = isCheekyTease
            )
        }
        return bmp
    }

    private fun renderCreatureBitmap(
        species: CreatureSpecies,
        stage: Int,
        mood: GeeMood,
        hatId: String? = null,
        glassesId: String? = null,
        capeId: String? = null,
        accId: String? = null,
        isBlinking: Boolean = false,
        mouthOpen: Float = 0f,
        isCheekyTease: Boolean = false
    ): ImageBitmap {
        val size = 300
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
        val drawScope = CanvasDrawScope()
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Rtl,
            canvas = Canvas(bmp),
            size = Size(size.toFloat(), size.toFloat())
        ) {
            val cx = size * 0.5f
            val cy = size * 0.60f
            val unit = size * 0.285f
            val anchor = computeAnchorSpec(species, stage, cx, cy, unit)
            capeId?.let { drawEquippedCape(it, cx, anchor, species = species, stage = stage) }
            drawSpeciesCreatureBody(
                species = species,
                stage = stage,
                mood = mood,
                cx = cx,
                cy = cy,
                unit = unit,
                anchor = anchor,
                idleWave = 0.8f,
                lookX = 0f,
                isBlinking = isBlinking,
                mouthOpen = mouthOpen,
                shimmer = 0.9f,
                hasEquippedGlasses = glassesId != null,
                isCheekyTease = isCheekyTease
            )
            accId?.let { drawEquippedAccessory(it, cx, anchor, 0.9f, species = species) }
            glassesId?.let { drawEquippedGlasses(it, cx, anchor) }
            hatId?.let { drawEquippedHat(it, cx, anchor, species = species, stage = stage) }
        }
        return bmp
    }

    private fun countEdgeBorderPixels(bmp: ImageBitmap): Int {
        val pixels = bmp.toPixelMap()
        var edge = 0
        for (x in 0 until pixels.width) {
            if (pixels[x, 0].alpha > 0.25f) edge++
            if (pixels[x, pixels.height - 1].alpha > 0.25f) edge++
        }
        for (y in 0 until pixels.height) {
            if (pixels[0, y].alpha > 0.25f) edge++
            if (pixels[pixels.width - 1, y].alpha > 0.25f) edge++
        }
        return edge
    }

    private fun countNonTransparentPixels(bmp: ImageBitmap): Int {
        val pixels = bmp.toPixelMap()
        var count = 0
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                if (pixels[x, y].alpha > 0.05f) count++
            }
        }
        return count
    }

    private fun countDifferentPixels(a: ImageBitmap, b: ImageBitmap): Int {
        val pa = a.toPixelMap()
        val pb = b.toPixelMap()
        var diff = 0
        for (y in 0 until pa.height step 2) {
            for (x in 0 until pa.width step 2) {
                if (pa[x, y] != pb[x, y]) diff++
            }
        }
        return diff
    }
}
