package com.example.rateioconta

import android.animation.ValueAnimator
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.rateioconta.domain.indiceCor
import com.example.rateioconta.domain.iniciais
import kotlin.math.roundToInt

fun AppCompatActivity.prepararTela(layout: Int) {
    enableEdgeToEdge()
    if (!ValueAnimator.areAnimatorsEnabled()) window.setWindowAnimations(0)
    setContentView(layout)
    findViewById<View>(R.id.main).aplicarPesos()
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
        view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
    findViewById<View>(R.id.voltar)?.setOnClickListener { finish() }
}

fun View.dp(valor: Int) = (valor * resources.displayMetrics.density).roundToInt()

private val cores = listOf(R.color.rosa, R.color.azul, R.color.lima, R.color.laranja, R.color.amarelo)
private val blocos = listOf(R.drawable.bg_bloco_rosa, R.drawable.bg_bloco_azul,
    R.drawable.bg_bloco_lima, R.drawable.bg_bloco_laranja, R.drawable.bg_bloco_amarelo)

fun View.corPessoa(posicao: Int) = context.getColor(cores[indiceCor(posicao)])

fun View.blocoPessoa(posicao: Int) = setBackgroundResource(blocos[indiceCor(posicao)])

fun TextView.avatar(nome: String, posicao: Int) {
    text = iniciais(nome)
    (background.mutate() as GradientDrawable).setColor(corPessoa(posicao))
}

fun View.pular(inicio: Float = 0.6f) {
    animate().cancel()
    val animar = ValueAnimator.areAnimatorsEnabled()
    scaleX = if (animar) inicio else 1f
    scaleY = scaleX
    if (animar) animate().scaleX(1f).scaleY(1f).setDuration(330)
        .setInterpolator(OvershootInterpolator()).start()
}

// No Android 8 a função já existe, mas o atributo XML só chegou na API 28.
fun View.aplicarPesos() {
    if (Build.VERSION.SDK_INT >= 28) return
    if (this is ViewGroup) {
        for (i in 0 until childCount) getChildAt(i).aplicarPesos()
    } else if (this is TextView) {
        when (tag) {
            "peso500" -> setFontVariationSettings("'wght' 500")
            "peso700" -> setFontVariationSettings("'wght' 700")
            "peso800" -> setFontVariationSettings("'wght' 800")
        }
    }
}
