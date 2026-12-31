package com.rpg1.web

import com.rpg1.audio.Music
import com.rpg1.audio.Sfx
import com.rpg1.audio.Synth
import com.rpg1.core.audio.SoundId
import com.rpg1.core.audio.TrackId
import org.khronos.webgl.Float32Array
import org.khronos.webgl.set
import kotlin.random.Random

/** Plays the same synthesised effects and music as the Android app, through Web Audio. */
object WebAudio {
    private val lastPlayed = HashMap<SoundId, Long>()
    private var readySfx = false
    private var readyMusic = false
    private var started = false
    private var wanted: TrackId? = null
    private var playing: TrackId? = null

    var musicOn: Boolean
        get() = jsPref("music", "1") == "1"
        set(v) {
            jsSetPref("music", if (v) "1" else "0")
            applyMusic()
        }

    var soundOn: Boolean
        get() = jsPref("sound", "1") == "1"
        set(v) = jsSetPref("sound", if (v) "1" else "0")

    fun start() {
        started = true
        jsEnsureAudio()
        if (readySfx) {
            applyMusic()
            return
        }
        for (id in SoundId.entries) {
            jsSetSfx(id.name, Sfx.render(id).toFloats(), Synth.RATE)
        }
        readySfx = true
        for (t in TrackId.entries) {
            jsSetMusic(t.name, Music.render(t).toFloats(), Synth.RATE)
        }
        readyMusic = true
        applyMusic()
    }

    fun play(id: SoundId) {
        if (!started || !soundOn || !readySfx) return
        val now = jsNow().toLong()
        val gap = if (id == SoundId.STEP) 190L else 40L
        if (now - (lastPlayed[id] ?: 0L) < gap) return
        lastPlayed[id] = now
        val volume = when (id) {
            SoundId.STEP -> 0.35f
            SoundId.CLICK -> 0.5f
            else -> 0.9f
        }
        val varied = id in setOf(SoundId.STEP, SoundId.HIT, SoundId.MISS, SoundId.BOW, SoundId.COIN, SoundId.MONSTER_DIE)
        val rate = if (varied) 0.92f + Random.nextFloat() * 0.16f else 1f
        jsPlaySfx(id.name, volume, rate)
    }

    fun setMusic(track: TrackId?) {
        if (track == wanted) return
        wanted = track
        applyMusic()
    }

    private fun applyMusic() {
        if (!started) return
        val target = if (musicOn) wanted else null
        if (target == playing && (target == null || readyMusic)) return
        playing = target
        if (target == null) {
            jsStopMusic()
            return
        }
        if (!readyMusic) return
        jsPlayMusic(target.name, target.loop, 0.55f)
    }
}

private fun ShortArray.toFloats(): Float32Array {
    val out = Float32Array(size)
    for (i in indices) out[i] = this[i] / 32768f
    return out
}

private fun jsEnsureAudio() { js("DungeonDelver.ensureAudio()") }
private fun jsSetSfx(name: String, samples: Float32Array, rate: Int) { js("DungeonDelver.setSfx(name, samples, rate)") }
private fun jsSetMusic(name: String, samples: Float32Array, rate: Int) { js("DungeonDelver.setMusic(name, samples, rate)") }
private fun jsPlaySfx(name: String, volume: Float, rate: Float) { js("DungeonDelver.playSfx(name, volume, rate)") }
private fun jsPlayMusic(name: String, loop: Boolean, volume: Float) { js("DungeonDelver.playMusic(name, loop, volume)") }
private fun jsStopMusic() { js("DungeonDelver.stopMusic()") }
