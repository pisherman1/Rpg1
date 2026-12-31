package com.rpg1.app

import android.annotation.SuppressLint
import android.content.Context
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import com.rpg1.core.audio.SoundId
import com.rpg1.core.audio.TrackId
import com.rpg1.render.WorldFrame
import com.rpg1.ui.GamePlatform
import com.rpg1.ui.GameSession
import com.rpg1.ui.GameUi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Android view that hosts the shared [GameUi]. The GL world renders underneath;
 * this view draws the UI on top and leaves the map area clear.
 */
@SuppressLint("ViewConstructor")
class GameView(context: Context, private val host: Host, session: GameSession) : View(context), Choreographer.FrameCallback {

    interface Host {
        fun askName(current: String, onResult: (String) -> Unit)
        fun submitWorld(frame: WorldFrame?)
    }

    private val canvas2d = AndroidGameCanvas()
    private val dateFormat = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    private val platform = object : GamePlatform {
        override val session = session
        override var musicOn: Boolean
            get() = GameAudio.musicOn
            set(v) { GameAudio.musicOn = v }
        override var soundOn: Boolean
            get() = GameAudio.soundOn
            set(v) { GameAudio.soundOn = v }
        override fun askName(current: String, onResult: (String) -> Unit) = host.askName(current, onResult)
        override fun submitWorld(frame: WorldFrame?) = host.submitWorld(frame)
        override fun play(id: SoundId) = GameAudio.play(id)
        override fun setMusic(track: TrackId?) = GameAudio.setMusic(track)
        override fun formatSaveTime(savedAt: Long) = dateFormat.format(Date(savedAt))
        override fun nowMs() = android.os.SystemClock.uptimeMillis()
    }
    private val ui = GameUi(platform)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onDetachedFromWindow() {
        Choreographer.getInstance().removeFrameCallback(this)
        super.onDetachedFromWindow()
    }

    override fun doFrame(frameTimeNanos: Long) {
        ui.frame(frameTimeNanos / 1_000_000)
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun useCanvasWorld() = ui.useCanvasWorld()

    fun handleBack() = ui.handleBack()

    fun autosave() = ui.autosave()

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> ui.pointerDown(e.x, e.y)
            MotionEvent.ACTION_UP -> ui.pointerUp(e.x, e.y)
        }
        return true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        ui.resize(w, h)
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        canvas2d.begin(canvas, width, height)
        ui.draw(canvas2d)
    }
}
