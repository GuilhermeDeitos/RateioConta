package com.example.rateioconta

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.domain.reais
import com.example.rateioconta.entity.Pessoa
import kotlin.math.*

class MainActivity : AppCompatActivity() {
    private val movimentos = mutableListOf<ValueAnimator>()
    private var totalAnterior: Double? = null
    private var entrada = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepararTela(R.layout.activity_main)
        entrada = savedInstanceState == null
        findViewById<View>(R.id.btnCadastroPessoas).setOnClickListener { cadastrar() }
        findViewById<View>(R.id.adicionar).setOnClickListener { cadastrar() }
        findViewById<View>(R.id.btnLancarDespesas).setOnClickListener {
            startActivity(Intent(this, DespesasActivity::class.java))
        }
        findViewById<View>(R.id.btnRatearConta).setOnClickListener {
            startActivity(Intent(this, RateioActivity::class.java))
        }
    }

    private fun cadastrar() = startActivity(Intent(this, CadastroActivity::class.java))

    override fun onResume() {
        super.onResume()
        val banco = ContaRepository.getInstance(this)
        val pessoas = banco.listarPessoasRateio()
        val despesas = banco.listarDespesas()
        val ativa = pessoas.isNotEmpty()
        findViewById<View>(R.id.mesaVazia).isVisible = !ativa
        findViewById<View>(R.id.acoesVazias).isVisible = !ativa
        findViewById<View>(R.id.nota).isVisible = ativa
        findViewById<View>(R.id.mesaAtiva).isVisible = ativa
        findViewById<View>(R.id.acoes).isVisible = ativa
        val total = despesas.sumOf { it.valor }
        if (ativa) {
            findViewById<TextView>(R.id.quantidade).text = if (despesas.size == 1)
                getString(R.string.uma_despesa) else getString(R.string.despesas, despesas.size)
            mostrarTotal(total)
            mostrarLugares(pessoas)
        }
        totalAnterior = total
        entrada = false
    }

    private fun mostrarTotal(total: Double) {
        val texto = findViewById<TextView>(R.id.total)
        texto.text = reais(total)
        val mudou = totalAnterior != null && totalAnterior != total
        if ((!entrada && !mudou) || !ValueAnimator.areAnimatorsEnabled()) return
        if (mudou) findViewById<View>(R.id.mesa).pular(0.9f)
        val contador = ValueAnimator.ofFloat(0f, 1f)
        contador.duration = 600
        contador.addUpdateListener { texto.text = reais(total * it.animatedFraction) }
        movimentos.add(contador)
        contador.start()
    }

    private fun mostrarLugares(pessoas: List<Pessoa>) {
        val lugares = findViewById<FrameLayout>(R.id.lugares)
        lugares.removeAllViews()
        val quantidade = min(6, pessoas.size)
        for (i in 0..quantidade) {
            val lugar = layoutInflater.inflate(R.layout.item_lugar, lugares, false).apply { aplicarPesos() }
            val avatar = lugar.findViewById<TextView>(R.id.avatar)
            val nome = lugar.findViewById<TextView>(R.id.nome)
            if (i == quantidade) {
                nome.setText(R.string.vago)
                avatar.setBackgroundResource(R.drawable.bg_lugar)
                avatar.setTextColor(getColor(R.color.tinta))
                avatar.setText(R.string.sinal_mais)
                avatar.contentDescription = getString(R.string.adicionar_um)
                avatar.setOnClickListener { cadastrar() }
            } else {
                avatar.avatar(pessoas[i].nome, i)
                nome.text = pessoas[i].nome.substringBefore(' ')
                if (i == 5 && pessoas.size > 6) {
                    avatar.text = getString(R.string.mais, pessoas.size - 5)
                    nome.text = null
                }
                if (ValueAnimator.areAnimatorsEnabled()) flutuar(lugar, i)
            }
            // Começa de modo que os lugares fiquem simétricos em relação ao centro da mesa.
            val total = quantidade + 1
            val angulo = -PI / 2 - PI / total + 2 * PI * i / total
            val params = lugar.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER
            params.topMargin = (lugares.dp(130) * sin(angulo)).roundToInt()
            lugares.addView(lugar)
            lugares.doOnLayout {
                // A elipse encolhe em tela estreita para os lugares não saírem da cena.
                val raioX = (it.width / 2f - it.dp(34)).coerceIn(0f, it.dp(140).toFloat())
                lugar.translationX = (raioX * cos(angulo)).toFloat()
            }
        }
    }

    private fun flutuar(lugar: View, posicao: Int) {
        val movimento = ObjectAnimator.ofFloat(lugar,
            View.TRANSLATION_Y, 0f, -lugar.dp(8).toFloat())
        movimento.duration = 1600
        movimento.startDelay = posicao * 350L
        movimento.repeatMode = ValueAnimator.REVERSE
        movimento.repeatCount = ValueAnimator.INFINITE
        movimentos.add(movimento)
        movimento.start()
    }

    override fun onPause() {
        movimentos.forEach { it.cancel() }
        movimentos.clear()
        super.onPause()
    }
}
