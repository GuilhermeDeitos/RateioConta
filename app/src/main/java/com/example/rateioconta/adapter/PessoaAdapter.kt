package com.example.rateioconta.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.rateioconta.R
import com.example.rateioconta.avatar
import com.example.rateioconta.aplicarPesos
import com.example.rateioconta.entity.Pessoa

class PessoaAdapter(context: Context, pessoas: List<Pessoa>) :
    ArrayAdapter<Pessoa>(context, R.layout.item_spinner_pessoa, pessoas) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_spinner_pessoa, parent, false).apply { aplicarPesos() }
        val nome = getItem(position)!!.nome
        item.findViewById<TextView>(R.id.nome).text = nome
        item.findViewById<TextView>(R.id.avatar).avatar(nome, position)
        return item
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup) =
        getView(position, convertView, parent)
}
