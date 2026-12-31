package com.rpg1.app

import android.content.Context
import com.rpg1.core.Game
import com.rpg1.core.Json
import com.rpg1.ui.SaveStore
import java.io.File

/** Save files in the app's private storage: one autosave plus numbered manual slots. */
class AndroidSaveStore(context: Context) : SaveStore {
    private val dir = File(context.filesDir, "saves").apply { mkdirs() }

    private fun file(slot: Int) = File(dir, if (slot == SaveStore.AUTOSAVE) "autosave.json" else "slot$slot.json")

    override fun save(slot: Int, game: Game) {
        val data = game.toSave() + ("savedAt" to System.currentTimeMillis())
        val target = file(slot)
        val tmp = File(dir, "${target.name}.tmp")
        tmp.writeText(Json.write(data))
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    override fun load(slot: Int): Game {
        val f = file(slot)
        if (!f.exists()) throw IllegalArgumentException("That slot is empty")
        return Game.fromJson(f.readText())
    }

    override fun info(slot: Int): SaveStore.SlotInfo? {
        val f = file(slot)
        if (!f.exists()) return null
        return try {
            val map = Json.parse(f.readText()) as Map<*, *>
            SaveStore.SlotInfo(map["summary"] as? String ?: "Saved game", (map["savedAt"] as? Number)?.toLong() ?: f.lastModified())
        } catch (_: Exception) {
            SaveStore.SlotInfo("Unreadable save", f.lastModified())
        }
    }

    override fun delete(slot: Int) {
        file(slot).delete()
    }
}
