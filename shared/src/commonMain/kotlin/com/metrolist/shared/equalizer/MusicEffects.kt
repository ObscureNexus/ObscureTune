package com.metrolist.shared.equalizer

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tanh

/** How strongly the compressor evens out loud and quiet passages. */
enum class CompressorLevel(
    val thresholdDb: Float,
    val ratio: Float,
    val makeupDb: Float,
) {
    OFF(0f, 1f, 0f),
    LIGHT(-12f, 2f, 3f),
    MEDIUM(-18f, 3f, 6f),
    STRONG(-24f, 4f, 9f),
    ;

    companion object {
        fun fromOrdinal(value: Int): CompressorLevel = entries.getOrElse(value) { OFF }
    }
}

/** The room the reverb imitates: how long the tail rings and how fast it loses brightness. */
enum class ReverbPreset(
    val feedback: Float,
    val damping: Float,
) {
    OFF(0f, 0f),
    ROOM(0.80f, 0.45f),
    HALL(0.90f, 0.30f),
    PLATE(0.86f, 0.15f),
    ;

    companion object {
        fun fromOrdinal(value: Int): ReverbPreset = entries.getOrElse(value) { OFF }
    }
}

/** How hard the soft saturation rounds off the peaks; it adds harmonics and keeps the level of a normal passage. */
enum class WarmthLevel(
    val drive: Float,
) {
    OFF(0f),
    LIGHT(1.5f),
    MEDIUM(2.5f),
    STRONG(4f),
    ;

    companion object {
        fun fromOrdinal(value: Int): WarmthLevel = entries.getOrElse(value) { OFF }
    }
}

data class MusicEffectsConfiguration(
    val compressor: CompressorLevel = CompressorLevel.OFF,
    val reverb: ReverbPreset = ReverbPreset.OFF,
    val reverbMixPercent: Int = DEFAULT_REVERB_MIX_PERCENT,
    val warmth: WarmthLevel = WarmthLevel.OFF,
    val lofi: Boolean = false,
) {
    val isIdentity: Boolean
        get() = compressor == CompressorLevel.OFF && reverb == ReverbPreset.OFF && warmth == WarmthLevel.OFF && !lofi

    companion object {
        const val DEFAULT_REVERB_MIX_PERCENT = 25
    }
}

/**
 * Compressor, warmth, lo-fi, reverb and a closing peak limiter on interleaved 16-bit PCM. The limiter only works while an effect is on, so
 * unprocessed playback stays bit-exact.
 */
class MusicEffects(
    private val sampleRate: Int,
    private val channelCount: Int,
) {
    private val reverbLines = Array(channelCount) { ReverbLine(sampleRate, it) }
    private val frameBuffer = FloatArray(channelCount.coerceAtLeast(1))
    private val lowPassFirst = FloatArray(channelCount.coerceAtLeast(1))
    private val lowPassSecond = FloatArray(channelCount.coerceAtLeast(1))
    private val heldSample = FloatArray(channelCount.coerceAtLeast(1))
    private var holdPosition = 0
    private var compressorEnvelopeDb = 0f
    private var limiterGain = 1f
    private val lowPassCoefficient = 1f - exp(-2f * PI.toFloat() * LOFI_CUTOFF_HZ / sampleRate)
    private val attackCoefficient = smoothing(COMPRESSOR_ATTACK_SECONDS)
    private val releaseCoefficient = smoothing(COMPRESSOR_RELEASE_SECONDS)
    private val limiterReleaseCoefficient = smoothing(LIMITER_RELEASE_SECONDS)

    fun reset() {
        reverbLines.forEach { it.clear() }
        lowPassFirst.fill(0f)
        lowPassSecond.fill(0f)
        heldSample.fill(0f)
        holdPosition = 0
        compressorEnvelopeDb = 0f
        limiterGain = 1f
    }

    fun processPcm16(
        samples: ShortArray,
        count: Int,
        configuration: MusicEffectsConfiguration,
    ) {
        if (configuration.isIdentity || channelCount <= 0) return
        val compressor = configuration.compressor
        val wet = if (configuration.reverb == ReverbPreset.OFF) 0f else configuration.reverbMixPercent.coerceIn(0, 100) / 100f
        val makeup = 10f.pow(compressor.makeupDb / 20f)
        val drive = configuration.warmth.drive
        val warmthMakeup = if (drive > 0f) WARMTH_REFERENCE / saturate(WARMTH_REFERENCE, drive) else 1f
        val lofi = configuration.lofi
        var frame = 0
        while (frame + channelCount <= count) {
            var peak = 0f
            for (channel in 0 until channelCount) peak = maxOf(peak, abs(samples[frame + channel] / PCM16_SCALE))
            var gain = 1f
            if (compressor != CompressorLevel.OFF) {
                gain = compressorGain(peak, compressor) * makeup
            }
            var framePeak = 0f
            for (channel in 0 until channelCount) {
                var dry = samples[frame + channel] / PCM16_SCALE * gain
                if (drive > 0f) dry = saturate(dry, drive) * warmthMakeup
                if (lofi) dry = crush(dry, channel)
                var mixed = dry
                if (wet >
                    0f
                ) {
                    mixed = dry * (1f - wet * DRY_DUCKING) + reverbLines[channel].process(dry, configuration.reverb) * wet * WET_GAIN
                }
                frameBuffer[channel] = mixed
                framePeak = maxOf(framePeak, abs(mixed))
            }
            val limit = limiterGainFor(framePeak)
            for (channel in 0 until channelCount) {
                samples[frame + channel] =
                    (frameBuffer[channel] * limit * PCM16_SCALE)
                        .coerceIn(
                            Short.MIN_VALUE.toFloat(),
                            Short.MAX_VALUE.toFloat(),
                        ).toInt()
                        .toShort()
            }
            if (lofi) holdPosition = (holdPosition + 1) % LOFI_HOLD_FRAMES
            frame += channelCount
        }
    }

    private fun saturate(
        value: Float,
        drive: Float,
    ): Float = tanh(drive * value) / drive

    /** Two low-pass stages, then a sample-and-hold at a lower rate and a coarse quantiser. */
    private fun crush(
        value: Float,
        channel: Int,
    ): Float {
        lowPassFirst[channel] += (value - lowPassFirst[channel]) * lowPassCoefficient
        lowPassSecond[channel] += (lowPassFirst[channel] - lowPassSecond[channel]) * lowPassCoefficient
        if (holdPosition == 0) {
            heldSample[channel] = (lowPassSecond[channel] * LOFI_LEVELS).roundToInt() / LOFI_LEVELS
        }
        return heldSample[channel]
    }

    private fun compressorGain(
        peak: Float,
        level: CompressorLevel,
    ): Float {
        val inputDb = if (peak > SILENCE) 20f * log10(peak) else SILENCE_DB
        val overDb = (inputDb - level.thresholdDb).coerceAtLeast(0f)
        val targetReductionDb = overDb * (1f - 1f / level.ratio)
        val coefficient = if (targetReductionDb > compressorEnvelopeDb) attackCoefficient else releaseCoefficient
        compressorEnvelopeDb += (targetReductionDb - compressorEnvelopeDb) * coefficient
        return 10f.pow(-compressorEnvelopeDb / 20f)
    }

    private fun limiterGainFor(peak: Float): Float {
        val target = if (peak > LIMITER_CEILING) LIMITER_CEILING / peak else 1f
        limiterGain = if (target < limiterGain) target else limiterGain + (target - limiterGain) * limiterReleaseCoefficient
        return limiterGain
    }

    private fun smoothing(seconds: Float): Float = 1f - exp(-1f / (seconds * sampleRate))

    private companion object {
        const val PCM16_SCALE = 32768f
        const val COMPRESSOR_ATTACK_SECONDS = 0.010f
        const val COMPRESSOR_RELEASE_SECONDS = 0.200f
        const val LIMITER_RELEASE_SECONDS = 0.100f
        const val LIMITER_CEILING = 0.95f
        const val SILENCE = 1e-5f
        const val SILENCE_DB = -100f
        const val DRY_DUCKING = 0.5f
        const val WET_GAIN = 0.35f
        const val WARMTH_REFERENCE = 0.25f
        const val LOFI_CUTOFF_HZ = 4500f
        const val LOFI_HOLD_FRAMES = 4
        const val LOFI_LEVELS = 512f
    }
}

/** One channel of a Freeverb-style reverb: eight damped feedback combs in parallel, four allpass filters in series. */
private class ReverbLine(
    sampleRate: Int,
    channel: Int,
) {
    private val scale = sampleRate / REFERENCE_RATE
    private val spread = channel * STEREO_SPREAD
    private val combs = COMB_LENGTHS.map { CombFilter(((it + spread) * scale).toInt().coerceAtLeast(1)) }
    private val allpasses = ALLPASS_LENGTHS.map { AllpassFilter(((it + spread) * scale).toInt().coerceAtLeast(1)) }

    fun clear() {
        combs.forEach { it.clear() }
        allpasses.forEach { it.clear() }
    }

    fun process(
        input: Float,
        preset: ReverbPreset,
    ): Float {
        val fed = input * INPUT_GAIN
        var sum = 0f
        for (comb in combs) sum += comb.process(fed, preset.feedback, preset.damping)
        for (allpass in allpasses) sum = allpass.process(sum)
        return sum
    }

    private class CombFilter(
        size: Int,
    ) {
        private val buffer = FloatArray(size)
        private var index = 0
        private var filtered = 0f

        fun clear() {
            buffer.fill(0f)
            filtered = 0f
        }

        fun process(
            input: Float,
            feedback: Float,
            damping: Float,
        ): Float {
            val output = buffer[index]
            filtered = output * (1f - damping) + filtered * damping
            buffer[index] = input + filtered * feedback
            index = (index + 1) % buffer.size
            return output
        }
    }

    private class AllpassFilter(
        size: Int,
    ) {
        private val buffer = FloatArray(size)
        private var index = 0

        fun clear() = buffer.fill(0f)

        fun process(input: Float): Float {
            val buffered = buffer[index]
            val output = buffered - input
            buffer[index] = input + buffered * ALLPASS_FEEDBACK
            index = (index + 1) % buffer.size
            return output
        }
    }

    private companion object {
        const val REFERENCE_RATE = 44_100f
        const val STEREO_SPREAD = 23
        const val INPUT_GAIN = 0.015f * 8f
        const val ALLPASS_FEEDBACK = 0.5f
        val COMB_LENGTHS = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
        val ALLPASS_LENGTHS = intArrayOf(556, 441, 341, 225)
    }
}
