package com.example.rateioconta

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.TextSwitcher
import android.view.animation.AlphaAnimation
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.rateioconta.adapter.RateioAdapter
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.domain.textoRateio
import com.example.rateioconta.domain.todosPagaram

class RateioActivity : AppCompatActivity() {
    private val banco by lazy { ContaRepository.getInstance(this) }
    private val rateio by lazy { banco.ratear() }
    private val pagos by lazy { banco.pessoasQuePagaram().toMutableSet() }
    private lateinit var topo: View
    private lateinit var rodape: View
    private var dialogo: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepararTela(R.layout.activity_rateio)
        val lista = findViewById<ListView>(R.id.listaRateio)
        topo = layoutInflater.inflate(R.layout.topo_rateio, lista, false).apply { aplicarPesos() }
        rodape = layoutInflater.inflate(R.layout.rodape_rateio, lista, false).apply { aplicarPesos() }
        lista.addHeaderView(topo, null, false)
        lista.addFooterView(rodape, null, false)
        topo.findViewById<View>(R.id.voltar).setOnClickListener { finish() }
        rodape.findViewById<View>(R.id.outra).setOnClickListener { confirmar() }
        rodape.findViewById<View>(R.id.compartilhar).setOnClickListener { compartilhar() }
        val entrada = savedInstanceState == null
        lista.adapter = RateioAdapter(this, rateio, pagos, entrada) { id, pago ->
            banco.marcarPago(id, pago)
            if (pago) pagos.add(id) else pagos.remove(id)
            atualizar(true)
        }
        atualizar(entrada)
        if (savedInstanceState?.getBoolean("confirmando") == true) confirmar()
    }

    private fun atualizar(animar: Boolean) {
        val vazio = rateio.isEmpty()
        val fechada = todosPagaram(rateio.map { it.first }, pagos)
        val movimento = animar && ValueAnimator.areAnimatorsEnabled()
        topo.findViewById<TextView>(R.id.titulo).setText(if (fechada) R.string.fechada else R.string.cada)
        topo.findViewById<View>(R.id.txtAviso).isVisible = vazio
        rodape.findViewById<View>(R.id.compartilhar).isVisible = !vazio
        rodape.findViewById<View>(R.id.outra).isVisible = fechada

        val nota = topo.findViewById<ImageView>(R.id.nota)
        nota.setImageResource(when {
            vazio -> R.drawable.mascote_nota_atencao
            fechada -> R.drawable.mascote_nota_comemorando
            else -> R.drawable.mascote_nota_neutro
        })
        nota.importantForAccessibility = if (vazio || fechada) View.IMPORTANT_FOR_ACCESSIBILITY_YES
            else View.IMPORTANT_FOR_ACCESSIBILITY_NO
        nota.contentDescription = getString(if (vazio) R.string.nota_aviso else R.string.nota_feliz)
        val tamanho = nota.dp(if (fechada) 96 else 64)
        nota.layoutParams = nota.layoutParams.apply { width = tamanho; height = tamanho }
        val confete = findViewById<ConfeteView>(R.id.confete)
        if (fechada && movimento) {
            nota.pular()
            confete.cair()
        } else confete.parar()

        val pilula = topo.findViewById<TextSwitcher>(R.id.progresso)
        pilula.isVisible = !vazio
        val texto = if (pagos.size == 1) getString(R.string.um_pago, rateio.size)
            else getString(R.string.progresso, pagos.size, rateio.size)
        if (movimento && (pilula.currentView as TextView).text.isNotEmpty()) {
            pilula.inAnimation = AlphaAnimation(0f, 1f).apply { duration = 180 }
            pilula.outAnimation = AlphaAnimation(1f, 0f).apply { duration = 180 }
            pilula.setText(texto)
        } else pilula.setCurrentText(texto)
    }

    private fun compartilhar() {
        val texto = textoRateio(rateio, pagos, getString(R.string.resumo),
            getString(R.string.linha), getString(R.string.linha_paga))
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        startActivity(Intent.createChooser(enviar, getString(R.string.compartilhar)))
    }

    private fun confirmar() {
        dialogo = AlertDialog.Builder(this)
            .setTitle(R.string.outra)
            .setMessage(R.string.confirmar)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.outra) { _, _ ->
                banco.fecharConta()
                finish()
            }.show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("confirmando", dialogo?.isShowing == true)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        dialogo?.dismiss()
        super.onDestroy()
    }
}
