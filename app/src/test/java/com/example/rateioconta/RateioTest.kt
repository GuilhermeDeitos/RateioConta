package com.example.rateioconta

import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa
import com.example.rateioconta.domain.Rateio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RateioTest {

    private val ana = Pessoa(1, "Ana")
    private val bruno = Pessoa(2, "Bruno")
    private val jose = Pessoa(3, "José Pereira")

    // Exemplo do enunciado: jantar 45 + bebida da mesa 15 (compartilhadas) + bebida do José 10
    @Test
    fun exemploDoEnunciado() {
        val despesas = listOf(
            Despesa(45.0, true),
            Despesa(15.0, true),
            Despesa(10.0, false, jose)
        )

        val resultado = Rateio.calcular(listOf(ana, bruno, jose), despesas)

        assertEquals(listOf(ana, bruno, jose), resultado.map { it.first })
        assertEquals(20.0, resultado[0].second, 0.001) // 0.001 = margem de erro do Double
        assertEquals(20.0, resultado[1].second, 0.001)
        assertEquals(30.0, resultado[2].second, 0.001)
    }

    @Test
    fun semPessoasDevolveListaVazia() {
        assertTrue(Rateio.calcular(emptyList(), listOf(Despesa(45.0, true))).isEmpty())
    }

    @Test
    fun semDespesasTodosPagamZero() {
        val resultado = Rateio.calcular(listOf(ana, bruno), emptyList())
        assertEquals(0.0, resultado[0].second, 0.001)
        assertEquals(0.0, resultado[1].second, 0.001)
    }
}