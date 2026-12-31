package com.rpg1.web

import com.rpg1.ui.GameCanvas
import com.rpg1.ui.TextAlign
import org.khronos.webgl.Int32Array
import org.khronos.webgl.set
import org.w3c.dom.HTMLCanvasElement

class HtmlCanvas(canvas: HTMLCanvasElement) : GameCanvas {
    override var width = 1
        private set
    override var height = 1
        private set
    private val keys = HashMap<IntArray, String>()
    private var nextKey = 1

    init {
        jsInitUi(canvas)
    }

    fun resize(w: Int, h: Int) {
        width = w
        height = h
    }

    fun clear() = jsClearUi()

    override fun drawColor(color: Int) = jsDrawColor(color)
    override fun fillRect(left: Float, top: Float, right: Float, bottom: Float, color: Int) =
        jsFillRect(left, top, right, bottom, color)
    override fun strokeRect(left: Float, top: Float, right: Float, bottom: Float, color: Int, strokeWidth: Float) =
        jsStrokeRect(left, top, right, bottom, color, strokeWidth)
    override fun drawText(text: String, x: Float, y: Float, size: Float, color: Int, align: TextAlign) =
        jsDrawText(text, x, y, size, color, when (align) {
            TextAlign.LEFT -> "left"
            TextAlign.CENTER -> "center"
            TextAlign.RIGHT -> "right"
        })
    override fun measureText(text: String, size: Float) = jsMeasureText(text, size)
    override fun breakText(text: String, size: Float, maxWidth: Float) = jsBreakText(text, size, maxWidth)
    override fun drawSprite(pixels: IntArray, srcW: Int, srcH: Int, left: Float, top: Float, right: Float, bottom: Float) {
        val key = keys.getOrPut(pixels) { "s${nextKey++}" }
        jsDrawSprite(key, pixels.toInt32(), srcW, srcH, left, top, right, bottom)
    }
    override fun save() = jsSave()
    override fun restore() = jsRestore()
    override fun clipRect(left: Float, top: Float, right: Float, bottom: Float) = jsClipRect(left, top, right, bottom)
    override fun rotate(degrees: Float, px: Float, py: Float) = jsRotate(degrees, px, py)
}

private fun IntArray.toInt32(): Int32Array {
    val out = Int32Array(size)
    for (i in indices) out[i] = this[i]
    return out
}

private fun jsInitUi(canvas: HTMLCanvasElement) { js("DungeonDelver.initUi(canvas)") }
private fun jsClearUi() { js("DungeonDelver.clearUi()") }
private fun jsDrawColor(color: Int) { js("DungeonDelver.drawColor(color)") }
private fun jsFillRect(l: Float, t: Float, r: Float, b: Float, color: Int) { js("DungeonDelver.fillRect(l, t, r, b, color)") }
private fun jsStrokeRect(l: Float, t: Float, r: Float, b: Float, color: Int, sw: Float) { js("DungeonDelver.strokeRect(l, t, r, b, color, sw)") }
private fun jsDrawText(text: String, x: Float, y: Float, size: Float, color: Int, align: String) {
    js("DungeonDelver.drawText(text, x, y, size, color, align)")
}
private fun jsMeasureText(text: String, size: Float): Float = js("DungeonDelver.measureText(text, size)")
private fun jsBreakText(text: String, size: Float, maxWidth: Float): Int = js("DungeonDelver.breakText(text, size, maxWidth)")
private fun jsDrawSprite(key: String, pixels: Int32Array, w: Int, h: Int, l: Float, t: Float, r: Float, b: Float) {
    js("DungeonDelver.drawSprite(key, pixels, w, h, l, t, r, b)")
}
private fun jsSave() { js("DungeonDelver.save()") }
private fun jsRestore() { js("DungeonDelver.restore()") }
private fun jsClipRect(l: Float, t: Float, r: Float, b: Float) { js("DungeonDelver.clipRect(l, t, r, b)") }
private fun jsRotate(deg: Float, px: Float, py: Float) { js("DungeonDelver.rotate(deg, px, py)") }
