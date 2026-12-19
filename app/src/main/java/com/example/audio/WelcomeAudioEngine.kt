package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.model.WelcomeSoundStyle
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WelcomeAudioEngine(private val context: Context) {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var hasPlayedSessionWelcome = false
  private var onboardingJob: Job? = null
  private var onboardingTrack: AudioTrack? = null
  private var focusRequest: AudioFocusRequest? = null
  private val focusChangeListener =
    AudioManager.OnAudioFocusChangeListener { focusChange ->
      if (focusChange == AudioManager.AUDIOFOCUS_LOSS ||
        focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
      ) {
        stopOnboardingAmbient()
      }
    }

  fun playSessionWelcomeIfEligible(style: WelcomeSoundStyle) {
    if (hasPlayedSessionWelcome || style == WelcomeSoundStyle.OFF) return
    hasPlayedSessionWelcome = true
    playChime(style)
  }

  /**
   * Plays an original, lightweight procedural 4.0-second ambient acoustic harmonic bed
   * exclusively during the first-launch onboarding experience, respecting AudioFocus.
   */
  fun startOnboardingAmbient() {
    if (onboardingJob?.isActive == true) return
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
      return
    }
    if (!requestTransientAudioFocus(audioManager)) return

    onboardingJob =
      scope.launch {
        runCatching {
          val sampleRate = 22050
          val loopSec = 4.0
          val totalSamples = (sampleRate * loopSec).toInt()
          val pcm = ShortArray(totalSamples)

          // Original warm pentatonic suspended pad (D3 - A3 - E4 - F#4 - B4)
          val notes = doubleArrayOf(146.83, 220.00, 329.63, 369.99, 493.88)
          for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            // Seamless crossfade/envelope so loop points are click-free
            val env = sin(PI * (i.toDouble() / totalSamples)).let { it * it }
            val sway = 0.7 + 0.3 * sin(2.0 * PI * 0.25 * t)
            var sum = 0.0
            for (nIdx in notes.indices) {
              val f = notes[nIdx]
              val voiceLfo = 0.55 + 0.45 * sin(2.0 * PI * (0.18 + nIdx * 0.07) * t + nIdx)
              sum += sin(2.0 * PI * f * t) * voiceLfo * (1.0 / (1.0 + nIdx * 0.25))
            }
            val sampleVal = ((sum / notes.size) * env * sway * 0.28).coerceIn(-0.9, 0.9)
            pcm[i] = (sampleVal * Short.MAX_VALUE).toInt().toShort()
          }

          val track =
            AudioTrack.Builder()
              .setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_MEDIA)
                  .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                  .build()
              )
              .setAudioFormat(
                AudioFormat.Builder()
                  .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                  .setSampleRate(sampleRate)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build()
              )
              .setBufferSizeInBytes(pcm.size * 2)
              .setTransferMode(AudioTrack.MODE_STATIC)
              .build()

          track.write(pcm, 0, pcm.size)
          track.setLoopPoints(0, totalSamples, -1)
          onboardingTrack = track
          if (isActive) {
            track.play()
          }
          while (isActive) {
            delay(250L)
          }
        }.onFailure {
          stopOnboardingAmbient()
        }
      }
  }

  fun stopOnboardingAmbient() {
    onboardingJob?.cancel()
    onboardingJob = null
    runCatching {
      onboardingTrack?.pause()
      onboardingTrack?.flush()
      onboardingTrack?.stop()
      onboardingTrack?.release()
    }
    onboardingTrack = null
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    abandonAudioFocus(audioManager)
  }

  private fun requestTransientAudioFocus(audioManager: AudioManager?): Boolean {
    if (audioManager == null) return true
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val req =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setOnAudioFocusChangeListener(focusChangeListener)
          .build()
      focusRequest = req
      audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    } else {
      @Suppress("DEPRECATION")
      audioManager.requestAudioFocus(
        focusChangeListener,
        AudioManager.STREAM_MUSIC,
        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
      ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }
  }

  private fun abandonAudioFocus(audioManager: AudioManager?) {
    if (audioManager == null) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      focusRequest?.let { req -> runCatching { audioManager.abandonAudioFocusRequest(req) } }
      focusRequest = null
    } else {
      @Suppress("DEPRECATION")
      runCatching { audioManager.abandonAudioFocus(focusChangeListener) }
    }
  }

  fun playChime(style: WelcomeSoundStyle) {
    if (style == WelcomeSoundStyle.OFF) return
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
      return
    }

    scope.launch {
      runCatching {
        val sampleRate = 22050
        val durationSec = 1.35
        val totalSamples = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(totalSamples)

        val freqs =
          when (style) {
            WelcomeSoundStyle.WARM_CHORD -> doubleArrayOf(261.63, 329.63, 392.00, 493.88)
            WelcomeSoundStyle.CRYSTAL_HARP -> doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
            WelcomeSoundStyle.SOFT_BELL -> doubleArrayOf(440.0, 659.25, 880.0)
            WelcomeSoundStyle.OFF -> doubleArrayOf()
          }

        val staggerSec =
          when (style) {
            WelcomeSoundStyle.WARM_CHORD -> 0.055
            WelcomeSoundStyle.CRYSTAL_HARP -> 0.085
            WelcomeSoundStyle.SOFT_BELL -> 0.0
            WelcomeSoundStyle.OFF -> 0.0
          }

        for (i in 0 until totalSamples) {
          val t = i.toDouble() / sampleRate
          var mix = 0.0
          for (idx in freqs.indices) {
            val localT = t - idx * staggerSec
            if (localT >= 0.0) {
              val attack = (localT / 0.035).coerceIn(0.0, 1.0)
              val decay = exp(-localT * 3.1)
              val tone = sin(2.0 * PI * freqs[idx] * localT) * 0.72 +
                sin(4.0 * PI * freqs[idx] * localT) * 0.14
              mix += tone * attack * decay
            }
          }
          val normalized = (mix / freqs.size.coerceAtLeast(1)) * 0.42
          pcm[i] = (normalized * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        delay(1450L)
        runCatching {
          track.stop()
          track.release()
        }
      }
    }
  }
}
