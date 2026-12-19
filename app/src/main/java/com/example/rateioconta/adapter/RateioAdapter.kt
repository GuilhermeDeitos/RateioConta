package com.example.rateioconta.adapter

import android.animation.ValueAnimator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import com.example.rateioconta.*
import com.example.rateioconta.domain.reais
import com.example.rateioconta.entity.Pessoa

class RateioAdapter(
    private val context: Context,
    private val registros: List<Pair<Pessoa, Double>>,
    private val pagos: Set<Long>,
    private val entrada: Boolean,
    private val marcar: (Long, Boolean) -> Unit
) : BaseAdapter() {
    private val maior = registros.maxOfOrNull { it.second } ?: 0.0
    private val exibidos = mutableSetOf<Long>()

    override fun getCount() = registros.size
    override fun getItem(position: Int) = registros[position]
    override fun getItemId(position: Int) = registros[position].first.id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val linha = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.elemento_rateio, parent, false).apply { aplicarPesos() }
        val (pessoa, valor) = registros[position]
        val pago = pessoa.id in pagos
        val nome = linha.findViewById<TextView>(R.id.tvNomeElementoRateio)
        nome.text = if (pago) context.getString(R.string.pago, pessoa.nome) else pessoa.nome
        linha.findViewById<TextView>(R.id.tvValorElementoRateio).text = reais(valor)

        val barra = linha.findViewById<View>(R.id.barra)
        barra.blocoPessoa(position)
        // Reserva espaço para ler o valor mesmo quando a parte da pessoa é zero.
        val parte = if (maior > 0) (valor / maior).toFloat().coerceAtLeast(0.40f) else 0.40f
        (barra.layoutParams as LinearLayout.LayoutParams).weight = parte
        (linha.findViewById<View>(R.id.resto).layoutParams as LinearLayout.LayoutParams).weight = 1f - parte
        barra.animate().cancel()
        barra.scaleX = 1f
        if (entrada && exibidos.add(pessoa.id) && ValueAnimator.areAnimatorsEnabled()) {
            barra.pivotX = 0f
            barra.scaleX = 0.2f
            barra.animate().scaleX(1f).setStartDelay(position.coerceAtMost(6) * 80L)
                .setDuration(400).start()
        }

        val visto = linha.findViewById<ImageButton>(R.id.visto)
        visto.setBackgroundResource(if (pago) R.drawable.bg_pago else R.drawable.bg_avatar)
        visto.setColorFilter(context.getColor(if (pago) R.color.superficie else R.color.texto_suave))
        visto.imageAlpha = if (pago) 255 else 100
        visto.contentDescription = context.getString(
            if (pago) R.string.desmarcar else R.string.marcar, pessoa.nome)
        visto.setOnClickListener {
            val novo = pessoa.id !in pagos
            marcar(pessoa.id, novo)
            notifyDataSetChanged()
            if (novo) visto.pular()
        }
        return linha
    }
}
