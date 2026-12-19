package com.example.rateioconta

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class ConfeteView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progresso = 1f
    private val queda = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2000
        addUpdateListener {
            progresso = it.animatedFraction
            invalidate()
        }
    }

    fun cair() = queda.start()

    fun parar() {
        queda.cancel()
        progresso = 1f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        if (progresso >= 1f) return
        val raio = dp(6).toFloat()
        repeat(24) { i ->
            val x = width * ((i * 37 + 4) % 100) / 100f
            val y = height * (progresso * 1.5f - (i % 7) * 0.08f)
            pincel.color = corPessoa(i)
            // Opaco durante a queda; some só no fim.
            pincel.alpha = ((1 - progresso) / 0.3f * 255).toInt().coerceAtMost(255)
            canvas.save()
            canvas.rotate(240 * progresso, x, y)
            if (i % 2 == 0) canvas.drawCircle(x, y, raio, pincel)
            else canvas.drawRect(x - raio, y - raio, x + raio, y + raio, pincel)
            canvas.restore()
        }
    }

    override fun onDetachedFromWindow() {
        parar()
        super.onDetachedFromWindow()
    }
}
