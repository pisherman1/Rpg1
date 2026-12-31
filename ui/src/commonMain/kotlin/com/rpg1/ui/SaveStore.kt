package com.rpg1.ui

import com.rpg1.core.Game

/** Persistence for one autosave plus numbered manual slots. */
interface SaveStore {
    data class SlotInfo(val summary: String, val savedAt: Long)

    fun save(slot: Int, game: Game)
    fun load(slot: Int): Game
    fun info(slot: Int): SlotInfo?
    fun delete(slot: Int)

    companion object {
        const val AUTOSAVE = 0
        val MANUAL_SLOTS = 1..3
    }
}
