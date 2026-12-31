package com.rpg1.ui

/** Axis-aligned rectangle used for layout and hit testing. */
class UiRect(var left: Float, var top: Float, var right: Float, var bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
    val centerX get() = (left + right) / 2f
    val centerY get() = (top + bottom) / 2f
    fun contains(x: Float, y: Float) = x >= left && x < right && y >= top && y < bottom
    fun copy() = UiRect(left, top, right, bottom)
}

enum class TextAlign { LEFT, CENTER, RIGHT }

/**
 * Immediate-mode 2D drawing used by the shared game UI.
 * Android implements this with android.graphics.Canvas; the browser uses HTML Canvas 2D.
 */
interface GameCanvas {
    val width: Int
    val height: Int

    fun drawColor(color: Int)
    fun fillRect(left: Float, top: Float, right: Float, bottom: Float, color: Int)
    fun strokeRect(left: Float, top: Float, right: Float, bottom: Float, color: Int, strokeWidth: Float)
    fun drawText(text: String, x: Float, y: Float, size: Float, color: Int, align: TextAlign)
    fun measureText(text: String, size: Float): Float
    /** Number of characters from [text] that fit in [maxWidth] at [size]. */
    fun breakText(text: String, size: Float, maxWidth: Float): Int
    fun drawSprite(pixels: IntArray, srcW: Int, srcH: Int, left: Float, top: Float, right: Float, bottom: Float)
    fun save()
    fun restore()
    fun clipRect(left: Float, top: Float, right: Float, bottom: Float)
    fun rotate(degrees: Float, px: Float, py: Float)
}

fun GameCanvas.fillRect(r: UiRect, color: Int) = fillRect(r.left, r.top, r.right, r.bottom, color)
fun GameCanvas.strokeRect(r: UiRect, color: Int, strokeWidth: Float) =
    strokeRect(r.left, r.top, r.right, r.bottom, color, strokeWidth)
