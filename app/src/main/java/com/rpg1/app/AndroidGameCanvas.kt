package com.rpg1.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import com.rpg1.ui.GameCanvas
import com.rpg1.ui.TextAlign

/** [GameCanvas] backed by an Android [Canvas], matching the original GameView paints. */
class AndroidGameCanvas : GameCanvas {
    private lateinit var canvas: Canvas
    private val pixelPaint = Paint().apply { isFilterBitmap = false; isAntiAlias = false }
    private val fill = Paint().apply { isAntiAlias = false }
    private val stroke = Paint().apply { style = Paint.Style.STROKE; isAntiAlias = false }
    private val text = Paint().apply {
        isAntiAlias = true
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        color = 0xFFFFFFFF.toInt()
    }
    private val src = Rect()
    private val dst = RectF()
    private val sprites = HashMap<IntArray, Bitmap>()

    override var width = 1
        private set
    override var height = 1
        private set

    fun begin(canvas: Canvas, width: Int, height: Int) {
        this.canvas = canvas
        this.width = width
        this.height = height
    }

    override fun drawColor(color: Int) {
        canvas.drawColor(color)
    }

    override fun fillRect(left: Float, top: Float, right: Float, bottom: Float, color: Int) {
        fill.color = color
        canvas.drawRect(left, top, right, bottom, fill)
    }

    override fun strokeRect(left: Float, top: Float, right: Float, bottom: Float, color: Int, strokeWidth: Float) {
        stroke.color = color
        stroke.strokeWidth = strokeWidth
        canvas.drawRect(left, top, right, bottom, stroke)
    }

    override fun drawText(text: String, x: Float, y: Float, size: Float, color: Int, align: TextAlign) {
        this.text.textSize = size
        this.text.color = color
        this.text.textAlign = when (align) {
            TextAlign.LEFT -> Paint.Align.LEFT
            TextAlign.CENTER -> Paint.Align.CENTER
            TextAlign.RIGHT -> Paint.Align.RIGHT
        }
        canvas.drawText(text, x, y, this.text)
    }

    override fun measureText(text: String, size: Float): Float {
        this.text.textSize = size
        return this.text.measureText(text)
    }

    override fun breakText(text: String, size: Float, maxWidth: Float): Int {
        this.text.textSize = size
        return this.text.breakText(text, true, maxWidth, null)
    }

    override fun drawSprite(pixels: IntArray, srcW: Int, srcH: Int, left: Float, top: Float, right: Float, bottom: Float) {
        val bmp = sprites.getOrPut(pixels) { Bitmap.createBitmap(pixels, srcW, srcH, Bitmap.Config.ARGB_8888) }
        src.set(0, 0, srcW, srcH)
        dst.set(left, top, right, bottom)
        canvas.drawBitmap(bmp, src, dst, pixelPaint)
    }

    override fun save() {
        canvas.save()
    }

    override fun restore() {
        canvas.restore()
    }

    override fun clipRect(left: Float, top: Float, right: Float, bottom: Float) {
        canvas.clipRect(left, top, right, bottom)
    }

    override fun rotate(degrees: Float, px: Float, py: Float) {
        canvas.rotate(degrees, px, py)
    }
}
