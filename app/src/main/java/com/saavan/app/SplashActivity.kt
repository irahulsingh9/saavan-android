package com.saavan.app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import kotlin.math.min
import kotlin.math.sin

class SplashActivity : Activity() {

    private lateinit var splashView: SplashView
    private var animator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        splashView = SplashView(this)
        setContentView(splashView)

        animator = ValueAnimator.ofFloat(0f, 5f).apply {
            duration = 5000
            addUpdateListener { splashView.time = it.animatedValue as Float; splashView.invalidate() }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) { openNext() }
            })
            start()
        }
    }

    private fun openNext() {
        if (isFinishing) return
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        animator?.cancel()
        super.onDestroy()
    }
}

class SplashView(context: Activity) : View(context) {

    var time: Float = 0f

    private val teal = Color.parseColor("#34d399")
    private val bg = Color.parseColor("#1a1a3a")
    private val streakColor = Color.parseColor("#6b6bff")

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val streaks = mutableListOf<Streak>()

    private data class Streak(val x: Float, val y: Float, val length: Float)

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (streaks.isEmpty() && w > 0 && h > 0) {
            val rnd = java.util.Random(42)
            val count = 18
            for (i in 0 until count) {
                streaks.add(
                    Streak(
                        x = rnd.nextFloat() * w,
                        y = rnd.nextFloat() * h * 0.85f,
                        length = h * (0.02f + rnd.nextFloat() * 0.05f)
                    )
                )
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w == 0f || h == 0f) return

        canvas.drawColor(bg)

        // Rain streaks
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = streakColor
        paint.alpha = 90
        for (s in streaks) {
            canvas.drawLine(s.x, s.y, s.x, s.y + s.length, paint)
        }
        paint.alpha = 255

        val cx = w / 2f
        val iconY = h * 0.34f
        val r = min(w, h) * 0.13f

        // Outer rings
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.color = teal
        canvas.drawCircle(cx, iconY, r, paint)
        canvas.drawCircle(cx, iconY, r * 0.82f, paint)

        // Inner fill
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#262664")
        canvas.drawCircle(cx, iconY, r * 0.7f, paint)

        // Droplet
        val dropW = r * 0.55f
        val dropH = r * 0.65f
        val dropTop = iconY - dropH * 0.45f
        val path = Path()
        path.moveTo(cx, dropTop)
        path.cubicTo(cx + dropW / 2f, dropTop + dropH / 3f, cx + dropW / 2f, dropTop + 2f * dropH / 3f, cx, dropTop + dropH)
        path.cubicTo(cx - dropW / 2f, dropTop + 2f * dropH / 3f, cx - dropW / 2f, dropTop + dropH / 3f, cx, dropTop)
        path.close()
        paint.color = teal
        paint.style = Paint.Style.FILL
        canvas.drawPath(path, paint)

        // Musical note inside droplet
        paint.color = Color.parseColor("#262664")
        paint.textSize = dropH * 0.55f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("\u266A", cx, dropTop + dropH * 0.62f, paint)

        // Smile arc
        paint.color = teal
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        val smileRect = RectF(cx - dropW * 0.85f, dropTop + dropH * 0.75f, cx + dropW * 0.85f, dropTop + dropH * 1.25f)
        canvas.drawArc(smileRect, 25f, 130f, false, paint)

        // Waveform (appears after 0.5s)
        val waveBaseY = iconY + r + h * 0.03f
        if (time >= 0.5f) {
            val barCount = 9
            val barWidth = w * 0.022f
            val gap = w * 0.016f
            val totalWidth = barCount * barWidth + (barCount - 1) * gap
            val startX = cx - totalWidth / 2f
            val heights = floatArrayOf(0.4f, 0.8f, 0.3f, 0.9f, 0.5f, 0.7f, 0.6f, 0.8f, 0.4f)
            paint.style = Paint.Style.FILL
            paint.color = teal
            for (i in 0 until barCount) {
                val anim = (sin((time * 4.0 + i).toDouble()) * 0.25 + 1.0).toFloat().coerceIn(0.6f, 1.4f)
                val bh = h * 0.06f * heights[i] * anim
                val left = startX + i * (barWidth + gap)
                val rect = RectF(left, waveBaseY - bh, left + barWidth, waveBaseY)
                canvas.drawRoundRect(rect, barWidth / 2f, barWidth / 2f, paint)
            }
        }

        // Text (appears after 2s)
        val textBaseY = waveBaseY + h * 0.1f
        if (time >= 2f) {
            val alpha = ((time - 2f) / 0.5f).coerceIn(0f, 1f)
            paint.alpha = (alpha * 255f).toInt().coerceIn(0, 255)
            paint.color = Color.WHITE
            paint.textSize = w * 0.12f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.shader = android.graphics.LinearGradient(
                cx - w * 0.12f, textBaseY, cx + w * 0.12f, textBaseY,
                Color.WHITE, Color.parseColor("#6b6bff"), android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawText("saavan", cx, textBaseY, paint)
            paint.shader = null

            paint.color = teal
            paint.textSize = w * 0.045f
            paint.typeface = Typeface.DEFAULT
            paint.letterSpacing = 0.35f
            canvas.drawText("MUSIC", cx, textBaseY + h * 0.06f, paint)
            paint.letterSpacing = 0f
            paint.alpha = 255
        }

        // Dots
        val dotY = h * 0.78f
        val dotRadius = w * 0.012f
        val dotGap = w * 0.04f
        val totalDotWidth = 7 * dotRadius * 2 + 6 * dotGap
        val dotStartX = cx - totalDotWidth / 2f + dotRadius
        val progress = if (time >= 2.5f) ((time - 2.5f) / 1.5f * 7f).coerceIn(0f, 7f) else 0f
        for (i in 0 until 7) {
            val x = dotStartX + i * (dotRadius * 2 + dotGap)
            paint.style = Paint.Style.FILL
            if (i < progress.toInt()) {
                paint.color = teal
                canvas.drawCircle(x, dotY, dotRadius, paint)
            } else if (i == progress.toInt()) {
                val frac = progress - progress.toInt()
                val rr = dotRadius * (1f + 0.4f * frac)
                paint.color = teal
                canvas.drawCircle(x, dotY, rr, paint)
            } else {
                paint.color = Color.parseColor("#555577")
                canvas.drawCircle(x, dotY, dotRadius, paint)
            }
        }

        // Footer
        paint.color = Color.WHITE
        paint.textSize = w * 0.04f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("7 Layers Protection", cx, h * 0.92f, paint)
    }
}
