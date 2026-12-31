package com.rpg1.ui

import com.rpg1.core.audio.SoundId
import com.rpg1.core.audio.TrackId
import com.rpg1.render.WorldFrame

/** Platform services the shared UI needs: audio, saves, name entry and the world renderer. */
interface GamePlatform {
    val session: GameSession
    var musicOn: Boolean
    var soundOn: Boolean

    fun askName(current: String, onResult: (String) -> Unit)
    fun submitWorld(frame: WorldFrame?)
    fun play(id: SoundId)
    fun setMusic(track: TrackId?)
    fun formatSaveTime(savedAt: Long): String
    fun nowMs(): Long
}
