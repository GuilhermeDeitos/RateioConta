package com.example.rateioconta.domain

import com.example.rateioconta.entity.Pessoa
import java.text.NumberFormat
import java.util.Locale

fun iniciais(nome: String): String {
    val partes = nome.trim().split(Regex("\\s+"))
    val primeira = partes.first().take(1)
    val ultima = if (partes.size > 1) partes.last().take(1) else ""
    return (primeira + ultima).uppercase().take(2)
}

fun indiceCor(posicao: Int) = posicao % 5

fun todosPagaram(pessoas: List<Pessoa>, pagos: Set<Long>) =
    pessoas.isNotEmpty() && pessoas.all { it.id in pagos }

fun reais(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor)

fun textoRateio(
    rateio: List<Pair<Pessoa, Double>>,
    pagos: Set<Long>,
    titulo: String,
    linha: String,
    linhaPaga: String
): String = buildString {
    append(titulo.format(reais(rateio.sumOf { it.second })))
    for ((pessoa, valor) in rateio) {
        val modelo = if (pessoa.id in pagos) linhaPaga else linha
        append('\n').append(modelo.format(pessoa.nome, reais(valor)))
    }
}
