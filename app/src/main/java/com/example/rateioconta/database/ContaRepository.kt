package com.example.rateioconta.database

import android.content.Context
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa

interface ContaRepository {

    fun cadastrarPessoa(nome: String): Boolean
    fun buscarSugestoes(texto: String): List<String>
    fun listarPessoasRateio(): List<Pessoa>
    fun adicionarDespesa(despesa: Despesa)
    fun ratear(): List<Pair<Pessoa, Double>>

    companion object {
        // Único lugar para trocar o banco do app
        fun getInstance(context: Context): ContaRepository = SqliteContaRepository(context)
    }

}