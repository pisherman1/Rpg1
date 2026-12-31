package com.rpg1.web

import com.rpg1.core.Game
import com.rpg1.core.Json
import com.rpg1.ui.SaveStore

class WebSaveStore : SaveStore {
    override fun save(slot: Int, game: Game) {
        val data = game.toSave() + ("savedAt" to jsNow().toLong())
        jsSaveSlot(slot, Json.write(data))
    }

    override fun load(slot: Int): Game {
        val text = jsLoadSlot(slot) ?: throw IllegalArgumentException("That slot is empty")
        return Game.fromJson(text)
    }

    override fun info(slot: Int): SaveStore.SlotInfo? {
        val text = jsLoadSlot(slot) ?: return null
        return try {
            val map = Json.parse(text) as Map<*, *>
            SaveStore.SlotInfo(map["summary"] as? String ?: "Saved game", (map["savedAt"] as? Number)?.toLong() ?: 0L)
        } catch (_: Exception) {
            SaveStore.SlotInfo("Unreadable save", 0L)
        }
    }

    override fun delete(slot: Int) = jsDeleteSlot(slot)
}

internal fun jsNow(): Double = js("DungeonDelver.now()")
internal fun jsLoadSlot(slot: Int): String? = js("DungeonDelver.loadSlot(slot)")
internal fun jsSaveSlot(slot: Int, text: String) { js("DungeonDelver.saveSlot(slot, text)") }
internal fun jsDeleteSlot(slot: Int) { js("DungeonDelver.deleteSlot(slot)") }
internal fun jsFormatTime(ms: Double): String = js("DungeonDelver.formatTime(ms)")
internal fun jsPref(key: String, fallback: String): String = js("DungeonDelver.pref(key, fallback)")
internal fun jsSetPref(key: String, value: String) { js("DungeonDelver.setPref(key, value)") }
