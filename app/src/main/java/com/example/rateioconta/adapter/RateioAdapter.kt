package com.example.rateioconta.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.rateioconta.R
import com.example.rateioconta.entity.Pessoa
import java.text.NumberFormat
import java.util.Locale

// Só exibe: recebe o rateio já calculado e desenha uma linha por pessoa
class RateioAdapter(
    private val context: Context,
    private val registros: List<Pair<Pessoa, Double>>,
) : BaseAdapter() {

    // Arredonda só na exibição: "R$ 20,00"
    private val moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    override fun getCount(): Int = registros.size

    override fun getItem(position: Int): Any = registros[position]

    override fun getItemId(position: Int): Long = registros[position].first.id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        // Reaproveita a linha que saiu da tela em vez de inflar uma nova a cada rolagem
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.elemento_rateio, parent, false)

        val (pessoa, valor) = registros[position]
        view.findViewById<TextView>(R.id.tvNomeElementoRateio).text = pessoa.nome
        view.findViewById<TextView>(R.id.tvValorElementoRateio).text = moeda.format(valor)

        return view
    }
}