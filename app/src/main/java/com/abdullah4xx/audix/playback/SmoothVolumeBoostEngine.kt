package com.abdullah4xx.audix.playback

import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.media3.common.C
import kotlin.math.abs

/**
 * Combined mastering + 5-band Equalizer DSP chain for Audix.
 *
 * Uses a single [DynamicsProcessing] instance per audio session on Android 9+:
 * - 5-band Pre-EQ (60 Hz, 230 Hz, 910 Hz, 3.6 kHz, 14 kHz) summing subtle boost voicing with user EQ bands.
 * - 3-band soft-knee Multi-Band Compressor when Volume Boost > 100%.
 * - Lookahead safety Limiter whenever boost > 100% or positive EQ gain is active to prevent digital clipping.
 *
 * Falls back cleanly to [Equalizer] + [LoudnessEnhancer] on older APIs or HALs without [DynamicsProcessing].
 */
internal class SmoothVolumeBoostEngine {
    internal data class SmoothBoostProfile(
        val boostPercent: Int,
        val inputGainDb: Float,
        val mbcRatio: Float,
        val mbcThresholdDb: Float,
        val mbcPreGainDb: Float,
        val mbcPostGainDb: Float,
        val bandContoursDb: List<Float>,
        val limiterThresholdDb: Float,
        val assistMillibels: Int,
        val fallbackMillibels: Int,
    )

    private var boundSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var legacyEqualizer: Equalizer? = null
    private var dynamicsUnavailableForSession = false

    fun apply(
        audioSessionId: Int,
        boostPercent: Float,
        eqEnabled: Boolean = false,
        eqBandLevelsMb: List<Int> = emptyList(),
    ) {
        val clampedBoost = boostPercent.coerceIn(100f, 400f)
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId <= 0) return

        if (boundSessionId != audioSessionId) {
            releaseEffectsOnly()
            boundSessionId = audioSessionId
            dynamicsUnavailableForSession = false
        }

        val normalizedEqMb = List(5) { idx -> eqBandLevelsMb.getOrElse(idx) { 0 }.coerceIn(-1200, 1200) }
        val boostActive = clampedBoost > 100.5f
        val profile = profileForBoost(clampedBoost)

        if (!boostActive && !eqEnabled) {
            runCatching { dynamicsProcessing?.enabled = false }
            runCatching {
                loudnessEnhancer?.apply {
                    setTargetGain(0)
                    enabled = false
                }
            }
            runCatching { legacyEqualizer?.enabled = false }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !dynamicsUnavailableForSession) {
            val appliedDynamics =
                runCatching {
                    applyDynamicsProcessing(
                        audioSessionId = audioSessionId,
                        profile = profile,
                        boostActive = boostActive,
                        eqEnabled = eqEnabled,
                        eqBandsMb = normalizedEqMb,
                    )
                }.getOrElse { false }
            if (appliedDynamics) {
                runCatching {
                    if (boostActive && profile.assistMillibels > 0) {
                        val enhancer =
                            loudnessEnhancer ?: LoudnessEnhancer(audioSessionId).also { loudnessEnhancer = it }
                        enhancer.setTargetGain(profile.assistMillibels)
                        enhancer.enabled = true
                    } else {
                        loudnessEnhancer?.apply {
                            setTargetGain(0)
                            enabled = false
                        }
                    }
                }
                runCatching { legacyEqualizer?.enabled = false }
                return
            }
            dynamicsUnavailableForSession = true
        }

        // Legacy / fallback path: Equalizer + LoudnessEnhancer
        runCatching {
            if (boostActive) {
                val enhancer =
                    loudnessEnhancer ?: LoudnessEnhancer(audioSessionId).also { loudnessEnhancer = it }
                enhancer.setTargetGain(profile.fallbackMillibels)
                enhancer.enabled = true
            } else {
                loudnessEnhancer?.apply {
                    setTargetGain(0)
                    enabled = false
                }
            }
        }

        runCatching {
            if (eqEnabled) {
                val eq = legacyEqualizer ?: Equalizer(0, audioSessionId).also { legacyEqualizer = it }
                applyLegacyEqualizer(eq, normalizedEqMb)
                eq.enabled = true
            } else {
                legacyEqualizer?.enabled = false
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun applyDynamicsProcessing(
        audioSessionId: Int,
        profile: SmoothBoostProfile,
        boostActive: Boolean,
        eqEnabled: Boolean,
        eqBandsMb: List<Int>,
    ): Boolean {
        val dp =
            dynamicsProcessing ?: run {
                val config =
                    DynamicsProcessing.Config.Builder(
                        DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                        /* channelCount = */ 2,
                        /* preEqInUse = */ true,
                        /* preEqBandCount = */ 5,
                        /* mbcInUse = */ true,
                        /* mbcBandCount = */ 3,
                        /* postEqInUse = */ false,
                        /* postEqBandCount = */ 0,
                        /* limiterInUse = */ true,
                    ).build()
                DynamicsProcessing(100, audioSessionId, config).also { dynamicsProcessing = it }
            }

        dp.setInputGainAllChannelsTo(if (boostActive) profile.inputGainDb else 0f)

        val preEq =
            DynamicsProcessing.Eq(true, true, 5).apply {
                BAND_CUTOFFS_HZ.forEachIndexed { idx, freqHz ->
                    val boostContour = if (boostActive) profile.bandContoursDb[idx] else 0f
                    val userEqDb = if (eqEnabled) (eqBandsMb[idx] / 100f) else 0f
                    val totalGainDb = (boostContour + userEqDb).coerceIn(-15f, 15f)
                    setBand(idx, DynamicsProcessing.EqBand(true, freqHz, totalGainDb))
                }
            }
        dp.setPreEqAllChannelsTo(preEq)

        val mbc =
            DynamicsProcessing.Mbc(true, boostActive, 3).apply {
                setBand(
                    0,
                    DynamicsProcessing.MbcBand(
                        boostActive,
                        250f,
                        14f,
                        150f,
                        profile.mbcRatio,
                        profile.mbcThresholdDb + 1.5f,
                        8f,
                        -85f,
                        1f,
                        profile.mbcPreGainDb * 0.85f,
                        profile.mbcPostGainDb * 0.85f,
                    ),
                )
                setBand(
                    1,
                    DynamicsProcessing.MbcBand(
                        boostActive,
                        3200f,
                        10f,
                        130f,
                        profile.mbcRatio,
                        profile.mbcThresholdDb,
                        8f,
                        -85f,
                        1f,
                        profile.mbcPreGainDb,
                        profile.mbcPostGainDb,
                    ),
                )
                setBand(
                    2,
                    DynamicsProcessing.MbcBand(
                        boostActive,
                        20000f,
                        8f,
                        115f,
                        profile.mbcRatio + 0.15f,
                        profile.mbcThresholdDb - 0.5f,
                        8f,
                        -85f,
                        1f,
                        profile.mbcPreGainDb * 0.9f,
                        profile.mbcPostGainDb * 0.85f,
                    ),
                )
            }
        dp.setMbcAllChannelsTo(mbc)

        val limiterEnabled = boostActive || (eqEnabled && eqBandsMb.any { it > 0 })
        val limiter =
            DynamicsProcessing.Limiter(
                true,
                limiterEnabled,
                0,
                2f,
                85f,
                10f,
                if (boostActive) profile.limiterThresholdDb else -0.4f,
                0f,
            )
        dp.setLimiterAllChannelsTo(limiter)
        dp.enabled = true
        return true
    }

    private fun applyLegacyEqualizer(eq: Equalizer, targetBandsMb: List<Int>) {
        val bandCount = eq.numberOfBands.toInt().coerceAtLeast(0)
        if (bandCount <= 0) return
        val range = eq.bandLevelRange
        val minLv = range.getOrElse(0) { -1500 }.toInt()
        val maxLv = range.getOrElse(1) { 1500 }.toInt()
        val targetFreqsMHz = intArrayOf(60_000, 230_000, 910_000, 3_600_000, 14_000_000)

        for (b in 0 until bandCount) {
            val centerMHz = eq.getCenterFreq(b.toShort())
            var nearestIdx = 0
            var bestDist = Int.MAX_VALUE
            targetFreqsMHz.forEachIndexed { idx, freq ->
                val dist = abs(centerMHz - freq)
                if (dist < bestDist) {
                    bestDist = dist
                    nearestIdx = idx
                }
            }
            val level = targetBandsMb[nearestIdx].coerceIn(minLv, maxLv).toShort()
            eq.setBandLevel(b.toShort(), level)
        }
    }

    fun release() {
        releaseEffectsOnly()
        boundSessionId = C.AUDIO_SESSION_ID_UNSET
        dynamicsUnavailableForSession = false
    }

    private fun releaseEffectsOnly() {
        runCatching { dynamicsProcessing?.release() }
        dynamicsProcessing = null
        runCatching { loudnessEnhancer?.release() }
        loudnessEnhancer = null
        runCatching { legacyEqualizer?.release() }
        legacyEqualizer = null
    }

    companion object {
        private val BAND_CUTOFFS_HZ = floatArrayOf(60f, 230f, 910f, 3600f, 14000f)

        internal fun profileForBoost(boostPercent: Float): SmoothBoostProfile {
            val t = ((boostPercent.coerceIn(100f, 400f) - 100f) / 300f).coerceIn(0f, 1f)
            return SmoothBoostProfile(
                boostPercent = boostPercent.toInt().coerceIn(100, 400),
                inputGainDb = 12.0f * t,
                mbcRatio = 1.3f + 0.9f * t,
                mbcThresholdDb = -8f - 10f * t,
                mbcPreGainDb = 6.0f * t,
                mbcPostGainDb = 9.5f * t,
                bandContoursDb =
                    listOf(
                        -0.8f * t,
                        1.4f * t,
                        1.2f * t,
                        1.8f * t,
                        -0.4f * t,
                    ),
                limiterThresholdDb = -1.0f,
                assistMillibels = (900f * t).toInt(),
                fallbackMillibels = (2400f * t).toInt(),
            )
        }
    }
}
