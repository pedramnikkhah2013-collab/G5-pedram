package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.CreatureSpecies
import com.example.domain.ReviewRating
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object FeedbackManager {
    private const val SAMPLE_RATE = 44100
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val bgMusicLock = Any()
    private var bgTrack: AudioTrack? = null
    private var bgLoopRunning = false
    @Volatile
    private var desiredBgMusicActive = false
    @Volatile
    private var cachedBgMusicPcm: ShortArray? = null

    private const val MAX_CONCURRENT_SFX_TRACKS = 2
    private const val DUPLICATE_SFX_DEBOUNCE_MS = 85L

    private val pcmCache = ConcurrentHashMap<List<Note>, ShortArray>()
    private val lastPlayedNoteAtMs = ConcurrentHashMap<List<Note>, Long>()
    private val activeSfxTracks = CopyOnWriteArraySet<AudioTrack>()
    private val activeSfxLock = Any()
    private var lastBlipTimeMs: Long = 0L
    private var activeBlipJob: Job? = null
    @Volatile
    private var isPreloaded = false

    private data class Note(
        val freqHz: Double,
        val startMs: Int,
        val durationMs: Int,
        val amplitude: Double = 0.20,
        val slideEndHz: Double? = null,
        val harmonicWeight: Double = 0.15
    )

    private val splashNotes = listOf(
        Note(freqHz = 523.25, startMs = 0, durationMs = 150, amplitude = 0.16),
        Note(freqHz = 659.25, startMs = 95, durationMs = 180, amplitude = 0.17),
        Note(freqHz = 783.99, startMs = 200, durationMs = 220, amplitude = 0.15)
    )

    private val flipNotes = listOf(
        Note(freqHz = 587.33, startMs = 0, durationMs = 68, amplitude = 0.13)
    )

    private val hardNotes = listOf(
        Note(freqHz = 329.63, startMs = 0, durationMs = 110, amplitude = 0.15),
        Note(freqHz = 987.77, startMs = 80, durationMs = 85, amplitude = 0.08)
    )

    private val mediumNotes = listOf(
        Note(freqHz = 440.00, startMs = 0, durationMs = 85, amplitude = 0.14),
        Note(freqHz = 523.25, startMs = 65, durationMs = 100, amplitude = 0.15)
    )

    private val easyNotes = listOf(
        Note(freqHz = 523.25, startMs = 0, durationMs = 80, amplitude = 0.14),
        Note(freqHz = 659.25, startMs = 60, durationMs = 95, amplitude = 0.15),
        Note(freqHz = 783.99, startMs = 125, durationMs = 120, amplitude = 0.15)
    )

    private val buyItemNotes = listOf(
        Note(freqHz = 987.77, startMs = 0, durationMs = 85, amplitude = 0.15),
        Note(freqHz = 1318.51, startMs = 75, durationMs = 160, amplitude = 0.17)
    )

    private val successNotes = listOf(
        Note(freqHz = 523.25, startMs = 0, durationMs = 110, amplitude = 0.16),
        Note(freqHz = 659.25, startMs = 85, durationMs = 120, amplitude = 0.17),
        Note(freqHz = 783.99, startMs = 170, durationMs = 150, amplitude = 0.18),
        Note(freqHz = 1046.50, startMs = 255, durationMs = 220, amplitude = 0.17)
    )

    private val levelUpNotes = listOf(
        Note(freqHz = 523.25, startMs = 0, durationMs = 105, amplitude = 0.18),
        Note(freqHz = 659.25, startMs = 80, durationMs = 105, amplitude = 0.19),
        Note(freqHz = 783.99, startMs = 160, durationMs = 115, amplitude = 0.20),
        Note(freqHz = 1046.50, startMs = 240, durationMs = 145, amplitude = 0.21),
        Note(freqHz = 1318.51, startMs = 340, durationMs = 260, amplitude = 0.20)
    )

    private val librarianStepNotes = listOf(
        Note(freqHz = 587.33, startMs = 0, durationMs = 75, amplitude = 0.13, harmonicWeight = 0.08),
        Note(freqHz = 783.99, startMs = 68, durationMs = 110, amplitude = 0.14, harmonicWeight = 0.06)
    )

    private val librarianNudgeNotes = listOf(
        Note(freqHz = 440.00, startMs = 0, durationMs = 55, amplitude = 0.11, slideEndHz = 523.25, harmonicWeight = 0.05)
    )

    private val tutorialCelebrationNotes = listOf(
        Note(freqHz = 523.25, startMs = 0, durationMs = 95, amplitude = 0.16, harmonicWeight = 0.12),
        Note(freqHz = 659.25, startMs = 75, durationMs = 95, amplitude = 0.17, harmonicWeight = 0.12),
        Note(freqHz = 783.99, startMs = 150, durationMs = 105, amplitude = 0.18, harmonicWeight = 0.12),
        Note(freqHz = 1046.50, startMs = 230, durationMs = 135, amplitude = 0.20, harmonicWeight = 0.14),
        Note(freqHz = 1318.51, startMs = 330, durationMs = 240, amplitude = 0.19, harmonicWeight = 0.14)
    )

    private val typeBlipNotesPool = listOf(640.0, 710.0, 680.0, 750.0).map { base ->
        listOf(
            Note(
                freqHz = base,
                startMs = 0,
                durationMs = 24,
                amplitude = 0.048,
                slideEndHz = base * 1.12,
                harmonicWeight = 0.04
            )
        )
    }

    fun preload() {
        if (isPreloaded) return
        isPreloaded = true
        audioScope.launch {
            runCatching {
                listOf(
                    splashNotes,
                    flipNotes,
                    hardNotes,
                    mediumNotes,
                    easyNotes,
                    buyItemNotes,
                    successNotes,
                    levelUpNotes,
                    librarianStepNotes,
                    librarianNudgeNotes,
                    tutorialCelebrationNotes
                ).forEach { notes ->
                    pcmCache.getOrPut(notes) { synthesizeChimePcm(notes) }
                }
                typeBlipNotesPool.forEach { notes ->
                    pcmCache.getOrPut(notes) { synthesizeChimePcm(notes) }
                }
                if (cachedBgMusicPcm == null) {
                    cachedBgMusicPcm = synthesizeGentleMusicLoopPcm()
                }
            }
        }
    }

    fun stopAllSfx() {
        synchronized(activeSfxLock) {
            activeBlipJob?.cancel()
            activeBlipJob = null
        }
        activeSfxTracks.toList().forEach { track ->
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
            activeSfxTracks.remove(track)
        }
    }

    fun playSplashSound(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        if (species == null) {
            playNotesAsync(splashNotes)
        } else {
            playCreatureHappyChirp(species, enabled = true)
        }
    }

    /** Each of the 5 eggs has its own soft heartbeat sound character */
    fun playEggHeartbeatSound(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val notes = when (species) {
            CreatureSpecies.SPARK -> listOf(
                Note(145.0, 0, 85, 0.28, slideEndHz = 95.0),
                Note(160.0, 100, 95, 0.24, slideEndHz = 105.0),
                Note(1320.0, 105, 65, 0.06, slideEndHz = 1640.0, harmonicWeight = 0.30) // bright crackle
            )
            CreatureSpecies.MOSS -> listOf(
                Note(96.0, 0, 130, 0.26, slideEndHz = 74.0, harmonicWeight = 0.06),
                Note(110.0, 165, 145, 0.22, slideEndHz = 82.0, harmonicWeight = 0.06),
                Note(392.0, 170, 180, 0.06, harmonicWeight = 0.05) // warm wooden chime
            )
            CreatureSpecies.WAVE -> listOf(
                Note(116.0, 0, 115, 0.24, slideEndHz = 88.0),
                Note(128.0, 145, 125, 0.20, slideEndHz = 96.0),
                Note(587.33, 120, 140, 0.06, slideEndHz = 783.99), // bubbly harp swell
                Note(880.00, 210, 150, 0.05)
            )
            CreatureSpecies.STAR -> listOf(
                Note(124.0, 0, 95, 0.24, slideEndHz = 92.0),
                Note(138.0, 125, 110, 0.21, slideEndHz = 98.0),
                Note(1046.5, 90, 90, 0.07),
                Note(1396.9, 170, 110, 0.06) // twinkling blips
            )
            CreatureSpecies.SHADOW -> listOf(
                Note(86.0, 0, 135, 0.28, slideEndHz = 62.0, harmonicWeight = 0.08),
                Note(94.0, 175, 145, 0.22, slideEndHz = 68.0, harmonicWeight = 0.08),
                Note(420.0, 180, 160, 0.06, slideEndHz = 330.0) // soft mysterious whisper
            )
            null -> listOf(
                Note(118.0, 0, 105, 0.26, slideEndHz = 82.0),
                Note(132.0, 135, 125, 0.22, slideEndHz = 88.0)
            )
        }
        playNotesAsync(notes)
    }

    fun playHatchSound(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val tailFreq = when (species) {
            CreatureSpecies.SPARK -> 1318.51
            CreatureSpecies.MOSS -> 783.99
            CreatureSpecies.WAVE -> 987.77
            CreatureSpecies.STAR -> 1567.98
            CreatureSpecies.SHADOW -> 880.00
            null -> 1108.73
        }
        val notes = listOf(
            Note(440.0, 0, 80, 0.16),
            Note(554.37, 70, 90, 0.17),
            Note(659.25, 150, 110, 0.18),
            Note(880.00, 240, 160, 0.20),
            Note(tailFreq, 350, 250, 0.19)
        )
        playNotesAsync(notes)
    }

    fun playCreatureHappyChirp(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val notes = when (species) {
            CreatureSpecies.SPARK -> listOf(
                Note(880.0, 0, 70, 0.15, slideEndHz = 1180.0, harmonicWeight = 0.24),
                Note(1046.5, 75, 95, 0.16, slideEndHz = 1396.0, harmonicWeight = 0.24)
            )
            CreatureSpecies.MOSS -> listOf(
                Note(392.0, 0, 140, 0.14, harmonicWeight = 0.04),
                Note(523.25, 115, 175, 0.15, harmonicWeight = 0.04)
            )
            CreatureSpecies.WAVE -> listOf(
                Note(587.33, 0, 110, 0.13, slideEndHz = 740.0, harmonicWeight = 0.08),
                Note(783.99, 95, 140, 0.14, slideEndHz = 987.77, harmonicWeight = 0.08)
            )
            CreatureSpecies.STAR -> listOf(
                Note(987.77, 0, 75, 0.14, harmonicWeight = 0.18),
                Note(1318.51, 75, 80, 0.14, harmonicWeight = 0.18),
                Note(1567.98, 150, 115, 0.13, harmonicWeight = 0.16)
            )
            CreatureSpecies.SHADOW -> listOf(
                Note(440.0, 0, 120, 0.13, slideEndHz = 540.0, harmonicWeight = 0.08),
                Note(493.88, 125, 140, 0.13, slideEndHz = 392.0, harmonicWeight = 0.08)
            )
            null -> listOf(
                Note(740.0, 0, 90, 0.15, slideEndHz = 940.0),
                Note(987.77, 95, 120, 0.16, slideEndHz = 1140.0)
            )
        }
        playNotesAsync(notes)
    }

    fun playCreatureSleepyChirp(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val baseFreq = when (species) {
            CreatureSpecies.SPARK -> 620.0
            CreatureSpecies.MOSS -> 330.0
            CreatureSpecies.WAVE -> 493.88
            CreatureSpecies.STAR -> 740.0
            CreatureSpecies.SHADOW -> 360.0
            null -> 520.0
        }
        playNotesAsync(
            listOf(
                Note(baseFreq, 0, 180, 0.12, slideEndHz = baseFreq * 0.78),
                Note(baseFreq * 0.82, 190, 210, 0.10, slideEndHz = baseFreq * 0.62)
            )
        )
    }

    fun playCreatureTapSound(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val notes = when (species) {
            CreatureSpecies.SPARK -> listOf(
                Note(920.0, 0, 60, 0.15, slideEndHz = 1220.0, harmonicWeight = 0.25),
                Note(1100.0, 65, 65, 0.15, slideEndHz = 1420.0, harmonicWeight = 0.25),
                Note(1320.0, 130, 85, 0.14, slideEndHz = 1580.0, harmonicWeight = 0.25)
            )
            CreatureSpecies.MOSS -> listOf(
                Note(349.23, 0, 130, 0.15, harmonicWeight = 0.04),
                Note(440.00, 110, 160, 0.15, harmonicWeight = 0.04),
                Note(523.25, 220, 180, 0.13, harmonicWeight = 0.04)
            )
            CreatureSpecies.WAVE -> listOf(
                Note(523.25, 0, 90, 0.13, slideEndHz = 659.25),
                Note(659.25, 80, 100, 0.13, slideEndHz = 880.0),
                Note(880.00, 165, 135, 0.12, slideEndHz = 1046.5)
            )
            CreatureSpecies.STAR -> listOf(
                Note(1046.5, 0, 65, 0.13, harmonicWeight = 0.2),
                Note(1396.9, 70, 65, 0.13, harmonicWeight = 0.2),
                Note(1174.6, 140, 65, 0.13, harmonicWeight = 0.2),
                Note(1567.9, 210, 105, 0.12, harmonicWeight = 0.2)
            )
            CreatureSpecies.SHADOW -> listOf(
                Note(392.0, 0, 110, 0.14, slideEndHz = 493.88, harmonicWeight = 0.08),
                Note(440.0, 120, 140, 0.12, slideEndHz = 329.63, harmonicWeight = 0.08)
            )
            null -> listOf(
                Note(780.0, 0, 75, 0.14, slideEndHz = 960.0),
                Note(880.0, 80, 75, 0.15, slideEndHz = 1080.0)
            )
        }
        playNotesAsync(notes)
    }

    fun playEatStarSound(species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val sparkle = when (species) {
            CreatureSpecies.SPARK -> 1396.91
            CreatureSpecies.MOSS -> 783.99
            CreatureSpecies.WAVE -> 1046.50
            CreatureSpecies.STAR -> 1567.98
            CreatureSpecies.SHADOW -> 880.00
            null -> 1174.66
        }
        playNotesAsync(
            listOf(
                Note(340.0, 0, 58, 0.18, slideEndHz = 520.0),
                Note(440.0, 72, 62, 0.17, slideEndHz = 680.0),
                Note(sparkle, 142, 125, 0.12)
            )
        )
    }

    /** Short funny sound in each creature's own sound character (or neutral mysterious wiggle for egg) */
    fun playCreatureTeaseSound(
        species: CreatureSpecies?,
        isEgg: Boolean,
        enabled: Boolean
    ) {
        if (!enabled) return
        val notes = if (isEgg) {
            listOf(
                Note(392.0, 0, 70, 0.14, slideEndHz = 493.88, harmonicWeight = 0.08),
                Note(523.25, 95, 85, 0.13, slideEndHz = 415.30, harmonicWeight = 0.08)
            )
        } else {
            when (species) {
                CreatureSpecies.SPARK -> listOf(
                    Note(780.0, 0, 65, 0.15, slideEndHz = 1180.0, harmonicWeight = 0.24),
                    Note(1120.0, 75, 95, 0.15, slideEndHz = 640.0, harmonicWeight = 0.22)
                )
                CreatureSpecies.MOSS -> listOf(
                    Note(330.0, 0, 85, 0.14, harmonicWeight = 0.04),
                    Note(440.0, 95, 90, 0.14, harmonicWeight = 0.04),
                    Note(392.0, 195, 115, 0.13, slideEndHz = 466.16, harmonicWeight = 0.04)
                )
                CreatureSpecies.WAVE -> listOf(
                    Note(520.0, 0, 80, 0.14, slideEndHz = 780.0, harmonicWeight = 0.06),
                    Note(740.0, 95, 105, 0.13, slideEndHz = 480.0, harmonicWeight = 0.06)
                )
                CreatureSpecies.STAR -> listOf(
                    Note(880.0, 0, 55, 0.13, harmonicWeight = 0.20),
                    Note(1318.5, 65, 60, 0.13, harmonicWeight = 0.20),
                    Note(987.8, 135, 60, 0.12, harmonicWeight = 0.20),
                    Note(1480.0, 205, 85, 0.13, slideEndHz = 1174.66, harmonicWeight = 0.18)
                )
                CreatureSpecies.SHADOW -> listOf(
                    Note(415.30, 0, 95, 0.14, slideEndHz = 311.13, harmonicWeight = 0.09),
                    Note(349.23, 115, 110, 0.13, slideEndHz = 523.25, harmonicWeight = 0.09)
                )
                null -> listOf(
                    Note(493.88, 0, 80, 0.14, slideEndHz = 659.25),
                    Note(622.25, 90, 100, 0.13, slideEndHz = 440.0)
                )
            }
        }
        playNotesAsync(notes)
    }

    fun playCreatureNormalLineSound(
        species: CreatureSpecies?,
        isEgg: Boolean,
        enabled: Boolean
    ) {
        if (!enabled) return
        if (isEgg) {
            playNotesAsync(
                listOf(
                    Note(523.25, 0, 85, 0.12),
                    Note(659.25, 80, 115, 0.13)
                )
            )
        } else {
            playCreatureHappyChirp(species, enabled = true)
        }
    }

    fun playCardFlipSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(flipNotes)
    }

    fun playRatingSound(rating: ReviewRating, enabled: Boolean) {
        if (!enabled) return
        val notes = when (rating) {
            ReviewRating.HARD -> hardNotes
            ReviewRating.MEDIUM -> mediumNotes
            ReviewRating.EASY -> easyNotes
        }
        playNotesAsync(notes)
    }

    fun playBuyItemSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(buyItemNotes)
    }

    fun playSuccessSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(successNotes)
    }

    fun playLevelUpSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(levelUpNotes)
    }

    fun playLibrarianStepSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(librarianStepNotes)
    }

    fun playLibrarianNudgeSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(librarianNudgeNotes)
    }

    fun playTutorialCelebrationSound(enabled: Boolean) {
        if (!enabled) return
        playNotesAsync(tutorialCelebrationNotes)
    }

    /** Soft animal-crossing-style typewriter blip for the Librarian's speech bubble */
    fun playLibrarianTypeBlipSound(tickIndex: Int, enabled: Boolean) {
        if (!enabled) return
        val nowMs = System.currentTimeMillis()
        synchronized(activeSfxLock) {
            if (nowMs - lastBlipTimeMs < 72L) return
            lastBlipTimeMs = nowMs
            val notes = typeBlipNotesPool[tickIndex.mod(typeBlipNotesPool.size)]
            activeBlipJob?.cancel()
            activeBlipJob = playNotesAsync(notes, isTypeBlip = true)
        }
    }

    fun setBackgroundMusicActive(shouldPlay: Boolean) {
        desiredBgMusicActive = shouldPlay
        audioScope.launch {
            synchronized(bgMusicLock) {
                val targetPlay = desiredBgMusicActive
                if (targetPlay && !bgLoopRunning) {
                    runCatching {
                        val pcm = cachedBgMusicPcm ?: synthesizeGentleMusicLoopPcm().also {
                            cachedBgMusicPcm = it
                        }
                        val bufferBytes = pcm.size * 2
                        val attributes = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                        val format = AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()

                        val track = AudioTrack.Builder()
                            .setAudioAttributes(attributes)
                            .setAudioFormat(format)
                            .setBufferSizeInBytes(bufferBytes)
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .build()

                        track.write(pcm, 0, pcm.size)
                        track.setLoopPoints(0, pcm.size, -1)
                        track.play()
                        bgTrack = track
                        bgLoopRunning = true
                    }
                } else if (!targetPlay && bgLoopRunning) {
                    runCatching {
                        bgTrack?.pause()
                        bgTrack?.flush()
                        bgTrack?.stop()
                        bgTrack?.release()
                    }
                    bgTrack = null
                    bgLoopRunning = false
                }
            }
        }
    }

    fun vibrateLight(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amp = if (vibrator.hasAmplitudeControl()) 65 else VibrationEffect.DEFAULT_AMPLITUDE
                vibrator.vibrate(VibrationEffect.createOneShot(14L, amp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(14L)
            }
        }
    }

    /** Each of the 5 eggs has a unique heartbeat vibration pattern */
    fun vibrateEggHeartbeat(context: Context, species: CreatureSpecies?, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val (pattern, amplitudes) = when (species) {
            CreatureSpecies.SPARK ->
                longArrayOf(0L, 26L, 62L, 34L, 58L, 22L) to intArrayOf(0, 105, 0, 130, 0, 85)
            CreatureSpecies.MOSS ->
                longArrayOf(0L, 50L, 140L, 58L) to intArrayOf(0, 78, 0, 96)
            CreatureSpecies.WAVE ->
                longArrayOf(0L, 38L, 82L, 50L, 76L, 32L) to intArrayOf(0, 70, 0, 98, 0, 70)
            CreatureSpecies.STAR ->
                longArrayOf(0L, 20L, 62L, 20L, 62L, 34L) to intArrayOf(0, 82, 0, 100, 0, 120)
            CreatureSpecies.SHADOW ->
                longArrayOf(0L, 42L, 160L, 32L) to intArrayOf(0, 92, 0, 70)
            null ->
                longArrayOf(0L, 34L, 95L, 46L) to intArrayOf(0, 82, 0, 112)
        }

        vibrateWaveformSafe(vibrator, pattern, amplitudes)
    }

    fun vibrateEatStar(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val pattern = longArrayOf(0L, 24L, 52L, 32L)
        val amplitudes = intArrayOf(0, 92, 0, 122)
        vibrateWaveformSafe(vibrator, pattern, amplitudes)
    }

    fun vibrateCheekyDoubleTap(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val pattern = longArrayOf(0L, 18L, 70L, 18L)
        val amplitudes = intArrayOf(0, 76, 0, 92)
        vibrateWaveformSafe(vibrator, pattern, amplitudes)
    }

    fun vibrateNotification(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val pattern = longArrayOf(0L, 120L, 70L, 150L)
        val amplitudes = intArrayOf(0, 130, 0, 155)
        vibrateWaveformSafe(vibrator, pattern, amplitudes)
    }

    fun vibrateLevelUpCelebration(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        val pattern = longArrayOf(0L, 75L, 55L, 95L, 55L, 145L)
        val amplitudes = intArrayOf(0, 120, 0, 145, 0, 170)
        vibrateWaveformSafe(vibrator, pattern, amplitudes)
    }

    private fun vibrateWaveformSafe(
        vibrator: Vibrator,
        pattern: LongArray,
        amplitudes: IntArray
    ) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(pattern, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(pattern, -1)
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun playNotesAsync(notes: List<Note>, isTypeBlip: Boolean = false): Job {
        if (!isTypeBlip) {
            val nowMs = System.currentTimeMillis()
            val previousMs = lastPlayedNoteAtMs[notes] ?: 0L
            if (nowMs - previousMs < DUPLICATE_SFX_DEBOUNCE_MS) {
                return Job().apply { complete() }
            }
            lastPlayedNoteAtMs[notes] = nowMs
        }
        return audioScope.launch {
            var track: AudioTrack? = null
            try {
                val pcm = pcmCache.getOrPut(notes) { synthesizeChimePcm(notes) }
                val bufferBytes = pcm.size * 2
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()

                val createdTrack = AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track = createdTrack
                synchronized(activeSfxLock) {
                    val excess = activeSfxTracks.size - (MAX_CONCURRENT_SFX_TRACKS - 1)
                    if (excess > 0) {
                        activeSfxTracks.take(excess).forEach { oldTrack ->
                            activeSfxTracks.remove(oldTrack)
                            runCatching {
                                oldTrack.pause()
                                oldTrack.flush()
                                oldTrack.stop()
                                oldTrack.release()
                            }
                        }
                    }
                    activeSfxTracks.add(createdTrack)
                }

                createdTrack.write(pcm, 0, pcm.size)
                createdTrack.play()
                val totalMs = (pcm.size * 1000L) / SAMPLE_RATE
                delay(totalMs + 60L)
            } catch (_: Throwable) {
                // Ignore audio device or cancellation issues gracefully
            } finally {
                track?.let { created ->
                    activeSfxTracks.remove(created)
                    runCatching { created.pause() }
                    runCatching { created.flush() }
                    runCatching { created.stop() }
                    runCatching { created.release() }
                }
            }
        }
    }

    private fun synthesizeChimePcm(notes: List<Note>): ShortArray {
        val totalDurationMs = notes.maxOf { it.startMs + it.durationMs } + 25
        val totalSamples = (SAMPLE_RATE * totalDurationMs) / 1000
        val mix = DoubleArray(totalSamples)

        for (note in notes) {
            val startSample = (SAMPLE_RATE * note.startMs) / 1000
            val noteSamples = (SAMPLE_RATE * note.durationMs) / 1000
            val attackSamples = ((SAMPLE_RATE * 10) / 1000).coerceAtLeast(1)

            var phase = 0.0
            for (i in 0 until noteSamples) {
                val idx = startSample + i
                if (idx >= totalSamples) break
                val progress = i.toDouble() / noteSamples
                val currentFreq = if (note.slideEndHz != null) {
                    note.freqHz + (note.slideEndHz - note.freqHz) * progress
                } else {
                    note.freqHz
                }
                phase += 2.0 * PI * currentFreq / SAMPLE_RATE
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-4.8 * progress)
                val wave = (1.0 - note.harmonicWeight) * sin(phase) +
                    note.harmonicWeight * sin(phase * 2.0)
                mix[idx] += wave * note.amplitude * attack * decay
            }
        }

        return ShortArray(totalSamples) { idx ->
            val clamped = mix[idx].coerceIn(-0.95, 0.95)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun synthesizeGentleMusicLoopPcm(): ShortArray {
        val totalMs = 6400
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val mix = DoubleArray(totalSamples)
        val melody = listOf(
            Note(523.25, 0, 700, 0.045),
            Note(659.25, 400, 700, 0.042),
            Note(783.99, 800, 800, 0.045),
            Note(659.25, 1200, 700, 0.038),
            Note(587.33, 1600, 800, 0.044),
            Note(659.25, 2000, 700, 0.040),
            Note(523.25, 2400, 900, 0.045),
            Note(392.00, 2800, 700, 0.038),
            Note(523.25, 3200, 700, 0.045),
            Note(783.99, 3600, 750, 0.044),
            Note(880.00, 4000, 800, 0.042),
            Note(783.99, 4400, 700, 0.040),
            Note(659.25, 4800, 750, 0.042),
            Note(587.33, 5200, 750, 0.040),
            Note(523.25, 5600, 900, 0.045)
        )

        for (note in melody) {
            val startSample = (SAMPLE_RATE * note.startMs) / 1000
            val noteSamples = (SAMPLE_RATE * note.durationMs) / 1000
            val attackSamples = (SAMPLE_RATE * 25) / 1000
            for (i in 0 until noteSamples) {
                val idx = (startSample + i) % totalSamples
                val t = i.toDouble() / SAMPLE_RATE
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decay = exp(-4.2 * (i.toDouble() / noteSamples))
                val wave = 0.92 * sin(2.0 * PI * note.freqHz * t) +
                    0.08 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                mix[idx] += wave * note.amplitude * attack * decay
            }
        }

        return ShortArray(totalSamples) { idx ->
            val clamped = mix[idx].coerceIn(-0.4, 0.4)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
