package com.metrolist.android.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.metrolist.shared.equalizer.MusicEffects
import com.metrolist.shared.equalizer.MusicEffectsConfiguration
import com.metrolist.shared.settings.Settings
import java.nio.ByteBuffer

/** Applies the compressor, reverb and limiter; bypasses non-16-bit PCM like the equalizer. */
@OptIn(UnstableApi::class)
internal class MusicEffectsAudioProcessor(
    private val configuration: () -> MusicEffectsConfiguration = { Settings.shared.musicEffects },
) : BaseAudioProcessor() {
    private var effects: MusicEffects? = null
    private var samples = ShortArray(0)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) return AudioProcessor.AudioFormat.NOT_SET
        effects = MusicEffects(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val output = replaceOutputBuffer(size)
        val current = configuration()
        val active = effects
        if (active == null || current.isIdentity) {
            output.put(inputBuffer)
        } else {
            val count = size / 2
            if (samples.size < count) samples = ShortArray(count)
            inputBuffer.asShortBuffer().get(samples, 0, count)
            inputBuffer.position(inputBuffer.limit())
            active.processPcm16(samples, count, current)
            output.asShortBuffer().put(samples, 0, count)
            output.position(count * 2)
        }
        output.flip()
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        effects?.reset()
    }

    override fun onReset() {
        effects = null
    }
}
