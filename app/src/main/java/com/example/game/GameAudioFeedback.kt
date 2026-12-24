package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator

class GameAudioFeedback {
  private var toneGenerator: ToneGenerator? = runCatching {
    ToneGenerator(AudioManager.STREAM_MUSIC, 38)
  }.getOrNull()

  fun playCoin(enabled: Boolean) {
    if (!enabled) return
    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 55) }
  }

  fun playNearMiss(enabled: Boolean) {
    if (!enabled) return
    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 90) }
  }

  fun playPowerUp(enabled: Boolean) {
    if (!enabled) return
    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 120) }
  }

  fun playCrash(enabled: Boolean) {
    if (!enabled) return
    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 180) }
  }

  fun playVictory(enabled: Boolean) {
    if (!enabled) return
    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 220) }
  }

  fun release() {
    runCatching { toneGenerator?.release() }
    toneGenerator = null
  }
}
