package com.example.rateioconta.domain

import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa

object Rateio {
    fun calcular(pessoas: List<Pessoa>, despesas: List<Despesa>): List<Pair<Pessoa, Double>> {
        if (pessoas.isEmpty()) return emptyList()

        val parteComum = despesas.filter { it.compartilhada }.sumOf { it.valor } / pessoas.size

        return pessoas.map { pessoa ->
            val partePessoa = despesas.filter { it.quemPaga == pessoa }.sumOf { it.valor }
            pessoa to (partePessoa + parteComum)
        }


    }
}