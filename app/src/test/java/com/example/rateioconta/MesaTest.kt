package com.example.rateioconta

import com.example.rateioconta.domain.*
import com.example.rateioconta.entity.Pessoa
import org.junit.Assert.*
import org.junit.Test

class MesaTest {
    private val ana = Pessoa(7, "Ana")
    private val jose = Pessoa(10, "José")

    @Test fun usaPrimeiroEUltimoNome() {
        assertEquals("JP", iniciais("  josé de   pereira "))
        assertEquals("Á", iniciais("Ágata"))
        assertEquals("", iniciais(" "))
    }

    @Test fun repeteAsCincoCores() {
        assertEquals(listOf(0, 1, 2, 3, 4, 0, 1), (0..6).map(::indiceCor))
    }

    @Test fun exigeMesaComPessoasETodosOsIdsPagos() {
        val mesa = listOf(ana, jose)
        assertFalse(todosPagaram(emptyList(), emptySet()))
        assertFalse(todosPagaram(mesa, setOf(7L, 9L)))
        assertTrue(todosPagaram(mesa, setOf(7L, 10L)))
    }

    @Test fun compartilhaTotalEIndicaApenasQuemPagou() {
        val texto = textoRateio(listOf(ana to 20.0, jose to 30.0), setOf(10L),
            "Total %s", "%s %s", "%s %s (pago)")
        assertEquals("Total ${reais(50.0)}\nAna ${reais(20.0)}\nJosé ${reais(30.0)} (pago)", texto)
    }
}
