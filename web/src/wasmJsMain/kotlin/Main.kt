package com.rpg1.web

import com.rpg1.core.audio.SoundId
import com.rpg1.core.audio.TrackId
import com.rpg1.render.Atlas
import com.rpg1.render.WorldFrame
import com.rpg1.render.WorldRenderer
import com.rpg1.ui.GamePlatform
import com.rpg1.ui.GameSession
import com.rpg1.ui.GameUi
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.pointerevents.PointerEvent

fun main() {
    val world = document.getElementById("world") as HTMLCanvasElement
    val uiCanvas = document.getElementById("ui") as HTMLCanvasElement
    val html = HtmlCanvas(uiCanvas)
    val session = GameSession(WebSaveStore()) { jsNow().toLong() }

    var renderer: WorldRenderer? = null
    var glFailed = false
    try {
        renderer = WorldRenderer(WebGl(world), Atlas.build()).also { it.init() }
    } catch (t: Throwable) {
        consoleError("World renderer failed; falling back to Canvas: ${t.message}")
        glFailed = true
    }

    var latest: WorldFrame? = null
    val platform = object : GamePlatform {
        override val session = session
        override var musicOn: Boolean
            get() = WebAudio.musicOn
            set(v) { WebAudio.musicOn = v }
        override var soundOn: Boolean
            get() = WebAudio.soundOn
            set(v) { WebAudio.soundOn = v }
        override fun askName(current: String, onResult: (String) -> Unit) {
            jsAskName(current, onResult)
        }
        override fun submitWorld(frame: WorldFrame?) { latest = frame }
        override fun play(id: SoundId) = WebAudio.play(id)
        override fun setMusic(track: TrackId?) = WebAudio.setMusic(track)
        override fun formatSaveTime(savedAt: Long) = jsFormatTime(savedAt.toDouble())
        override fun nowMs() = jsNow().toLong()
    }
    val ui = GameUi(platform)
    if (glFailed) ui.useCanvasWorld()

    fun resize() {
        val size = jsResize(world, uiCanvas)
        val parts = size.split(",")
        val w = parts[0].toInt()
        val h = parts[1].toInt()
        html.resize(w, h)
        ui.resize(w, h)
    }
    resize()
    window.addEventListener("resize", { resize() })

    fun canvasPoint(ev: PointerEvent): Pair<Float, Float> {
        val rect = uiCanvas.getBoundingClientRect()
        val x = ((ev.clientX - rect.left) * uiCanvas.width / rect.width).toFloat()
        val y = ((ev.clientY - rect.top) * uiCanvas.height / rect.height).toFloat()
        return x to y
    }

    uiCanvas.addEventListener("pointerdown", { e ->
        val ev = e as PointerEvent
        ev.preventDefault()
        WebAudio.start()
        jsHideHint()
        val (x, y) = canvasPoint(ev)
        ui.pointerDown(x, y)
    })
    uiCanvas.addEventListener("pointerup", { e ->
        val ev = e as PointerEvent
        ev.preventDefault()
        val (x, y) = canvasPoint(ev)
        ui.pointerUp(x, y)
    })
    window.addEventListener("keydown", { e ->
        val ev = e as KeyboardEvent
        if (ev.key == " " || ev.key.startsWith("Arrow")) ev.preventDefault()
        WebAudio.start()
        jsHideHint()
        ui.key(ev.key)
    })
    window.addEventListener("beforeunload", { _: Event -> session.autosave() })
    document.addEventListener("visibilitychange", {
        if (document.asDynamicVisibilityHidden()) session.autosave()
    })

    fun loop(ts: Double) {
        ui.frame(ts.toLong())
        val frame = latest
        val r = renderer
        if (r != null && !glFailed) {
            try {
                r.clear(world.width, world.height)
                if (frame != null) r.render(frame)
            } catch (t: Throwable) {
                consoleError("World renderer failed; falling back to Canvas: ${t.message}")
                glFailed = true
                ui.useCanvasWorld()
            }
        }
        html.clear()
        ui.draw(html)
        window.requestAnimationFrame(::loop)
    }
    window.requestAnimationFrame(::loop)
}

private fun jsResize(world: HTMLCanvasElement, ui: HTMLCanvasElement): String =
    js("DungeonDelver.resizeCanvases(world, ui)")

private fun jsAskName(current: String, cb: (String) -> Unit) {
    js("DungeonDelver.askName(current, cb)")
}

private fun jsHideHint() {
    js("DungeonDelver.hideHint()")
}

private fun consoleError(message: String) {
    js("console.error(message)")
}

private fun DocumentHidden(): Boolean = js("document.hidden")

private fun org.w3c.dom.Document.asDynamicVisibilityHidden(): Boolean = DocumentHidden()
