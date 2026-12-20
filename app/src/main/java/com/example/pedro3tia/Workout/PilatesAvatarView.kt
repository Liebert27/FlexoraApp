package com.example.pedro3tia.Workout

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.example.pedro3tia.R
import kotlin.math.min

/**
 * Daftar gerakan pilates. Tiap gerakan punya 2 gambar avatar (posisi awal & posisi akhir).
 * holdMs = lama diam di tiap posisi, fadeMs = lama perpindahan antar posisi.
 */
enum class PilatesMove(
    @param:DrawableRes val frameStart: Int,
    @param:DrawableRes val frameEnd: Int,
    val holdMs: Long,
    val fadeMs: Long
) {
    HUNDRED(R.drawable.pilates_hundred_1, R.drawable.pilates_hundred_2, 250L, 200L),
    ROLL_UP(R.drawable.pilates_roll_up_1, R.drawable.pilates_roll_up_2, 700L, 600L),
    LEG_CIRCLE(R.drawable.pilates_leg_circle_1, R.drawable.pilates_leg_circle_2, 450L, 450L),
    SHOULDER_BRIDGE(R.drawable.pilates_bridge_1, R.drawable.pilates_bridge_2, 700L, 600L),
    SWIMMING(R.drawable.pilates_swimming_1, R.drawable.pilates_swimming_2, 300L, 250L),
    PUSH_UP(R.drawable.calis_pushup_1, R.drawable.calis_pushup_2, 550L, 450L),
    SQUAT(R.drawable.calis_squat_1, R.drawable.calis_squat_2, 550L, 450L),
    PLANK(R.drawable.calis_plank_1, R.drawable.calis_plank_2, 650L, 500L),
    SIT_UP(R.drawable.calis_situp_1, R.drawable.calis_situp_2, 600L, 500L),
    JUMPING_JACK(R.drawable.calis_jumping_jack_1, R.drawable.calis_jumping_jack_2, 260L, 200L)
}

/**
 * Avatar pilates bergerak: dua gambar pose (dari res/drawable) ditampilkan bergantian
 * dengan transisi memudar (crossfade) menggunakan ValueAnimator.
 * Panggil setMove() untuk memilih gerakan, lalu start() / stop().
 */
class PilatesAvatarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var move: PilatesMove = PilatesMove.HUNDRED
    private var startImage: Drawable? = null
    private var endImage: Drawable? = null
    private var progress = 0f // 0 = posisi awal, 1 = posisi akhir
    private var animator: ValueAnimator? = null

    val isPlaying: Boolean
        get() = animator?.isRunning == true

    init {
        loadImages()
    }

    fun setMove(newMove: PilatesMove) {
        val wasPlaying = isPlaying
        stop()
        move = newMove
        loadImages()
        if (wasPlaying) start()
    }

    fun start() {
        stop()
        // Satu siklus: diam di awal -> pindah ke akhir -> diam di akhir -> kembali ke awal
        val cycle = (move.holdMs + move.fadeMs) * 2
        animator = ValueAnimator.ofFloat(0f, cycle.toFloat()).apply {
            duration = cycle
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val time = it.animatedValue as Float
                val hold = move.holdMs.toFloat()
                val fade = move.fadeMs.toFloat()
                progress = when {
                    time < hold -> 0f
                    time < hold + fade -> smooth((time - hold) / fade)
                    time < hold * 2 + fade -> 1f
                    else -> 1f - smooth((time - hold * 2 - fade) / fade)
                }
                invalidate()
            }
            start()
        }
    }

    fun stop() {
        animator?.cancel()
        animator = null
        progress = 0f
        invalidate()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawImage(canvas, startImage, 1f - progress)
        drawImage(canvas, endImage, progress)
    }

    private fun loadImages() {
        // mutate() supaya pengaturan alpha tidak ikut mengubah gambar yang sama di view lain
        startImage = ContextCompat.getDrawable(context, move.frameStart)?.mutate()
        endImage = ContextCompat.getDrawable(context, move.frameEnd)?.mutate()
        progress = 0f
        invalidate()
    }

    // Gambar ditaruh di tengah view dan diperkecil sesuai ukuran (seperti scaleType fitCenter)
    private fun drawImage(canvas: Canvas, image: Drawable?, alpha: Float) {
        if (image == null || alpha <= 0f) return
        val areaWidth = width - paddingLeft - paddingRight
        val areaHeight = height - paddingTop - paddingBottom
        val scale = min(
            areaWidth.toFloat() / image.intrinsicWidth,
            areaHeight.toFloat() / image.intrinsicHeight
        )
        val imageWidth = (image.intrinsicWidth * scale).toInt()
        val imageHeight = (image.intrinsicHeight * scale).toInt()
        val left = paddingLeft + (areaWidth - imageWidth) / 2
        val top = paddingTop + (areaHeight - imageHeight) / 2
        image.setBounds(left, top, left + imageWidth, top + imageHeight)
        image.setAlpha((alpha * 255).toInt())
        image.draw(canvas)
    }

    // Perlambat di awal & akhir perpindahan supaya transisi terlihat halus
    private fun smooth(t: Float) = t * t * (3f - 2f * t)
}
