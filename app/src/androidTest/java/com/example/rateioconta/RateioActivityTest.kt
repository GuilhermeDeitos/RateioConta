package com.example.rateioconta

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.domain.reais
import com.example.rateioconta.entity.Despesa
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RateioActivityTest {

    private fun abrir() = ActivityScenario.launch(RateioActivity::class.java)

    /** Exemplo do enunciado: 45 e 15 compartilhadas, 10 só do José. */
    private fun mesaDoEnunciado(): ContaRepository = novaMesa("Maria", "João", "José").also {
        it.adicionarDespesa(Despesa(45.0, true))
        it.adicionarDespesa(Despesa(15.0, true))
        it.adicionarDespesa(Despesa(10.0, false, it.listarPessoasRateio()[2]))
    }

    private fun valorDe(nome: String) =
        onView(allOf(withId(R.id.tvValorElementoRateio), hasSibling(withText(nome))))

    private fun ActivityScenario<RateioActivity>.marcar(nome: String) =
        onView(withContentDescription(texto(R.string.marcar, nome))).perform(click())

    @Test
    fun exemploDoEnunciado_mostraTrintaVinteVinte() {
        mesaDoEnunciado()
        abrir().use {
            valorDe("Maria").check(matches(withText(reais(20.0))))
            valorDe("João").check(matches(withText(reais(20.0))))
            valorDe("José").check(matches(withText(reais(30.0))))
            onView(withId(R.id.titulo)).check(matches(withText(R.string.cada)))
            onView(withText(it.texto(R.string.progresso, 0, 3))).check(matches(isDisplayed()))
            onView(withId(R.id.outra)).check(matches(not(isDisplayed())))
        }
    }

    @Test
    fun mesaVazia_mostraAvisoEEscondeCompartilhar() {
        novaMesa()
        abrir().use {
            onView(withId(R.id.txtAviso)).check(matches(isDisplayed()))
            onView(withId(R.id.progresso)).check(matches(not(isDisplayed())))
            onView(withId(R.id.compartilhar)).check(matches(not(isDisplayed())))
            onView(withId(R.id.outra)).check(matches(not(isDisplayed())))
        }
    }

    @Test
    fun pessoasSemDespesa_devemZero() {
        novaMesa("Ana", "Bia")
        abrir().use {
            valorDe("Ana").check(matches(withText(reais(0.0))))
            valorDe("Bia").check(matches(withText(reais(0.0))))
            onView(withId(R.id.txtAviso)).check(matches(not(isDisplayed())))
        }
    }

    @Test
    fun todosPagam_fechaAConta_eDesmarcarReabre() {
        val banco = mesaDoEnunciado()
        abrir().use {
            it.marcar("Maria")
            onView(withText(it.texto(R.string.um_pago, 3))).check(matches(isDisplayed()))
            it.marcar("João")
            it.marcar("José")

            onView(withId(R.id.titulo)).check(matches(withText(R.string.fechada)))
            onView(withId(R.id.outra)).check(matches(isDisplayed()))
            onView(withText(it.texto(R.string.pago, "José"))).check(matches(isDisplayed()))
            assertEquals(3, banco.pessoasQuePagaram().size)

            onView(withContentDescription(it.texto(R.string.desmarcar, "João"))).perform(click())
            onView(withId(R.id.titulo)).check(matches(withText(R.string.cada)))
            onView(withId(R.id.outra)).check(matches(not(isDisplayed())))
            onView(withText(it.texto(R.string.progresso, 2, 3))).check(matches(isDisplayed()))
            assertEquals(2, banco.pessoasQuePagaram().size)
        }
    }

    @Test
    fun pagamentoPersisteAoReabrir_eDespesaNovaZera() {
        val banco = mesaDoEnunciado()
        abrir().use { it.marcar("Maria") }
        abrir().use {
            onView(withText(it.texto(R.string.um_pago, 3))).check(matches(isDisplayed()))
            onView(withContentDescription(it.texto(R.string.desmarcar, "Maria")))
                .check(matches(isDisplayed()))
        }

        // O valor de cada um mudou, então ninguém pode continuar como pago.
        banco.adicionarDespesa(Despesa(3.0, true))
        abrir().use {
            onView(withText(it.texto(R.string.progresso, 0, 3))).check(matches(isDisplayed()))
            valorDe("Maria").check(matches(withText(reais(21.0))))
        }
    }

    @Test
    fun outraConta_cancelarMantem_confirmarEsvaziaEGuardaOsNomes() {
        val banco = mesaDoEnunciado()
        banco.listarPessoasRateio().forEach { banco.marcarPago(it.id, true) }
        abrir().use {
            onView(withId(R.id.outra)).perform(click())
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click())
            assertEquals(3, banco.listarPessoasRateio().size)
            assertEquals(3, banco.listarDespesas().size)

            onView(withId(R.id.outra)).perform(click())
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
            // O onDestroy pode demorar; basta a tela ter pedido para fechar.
            it.onActivity { tela -> assertTrue(tela.isFinishing) }
            assertEquals(0, banco.listarPessoasRateio().size)
            assertEquals(0, banco.listarDespesas().size)
            assertEquals(listOf("Maria"), banco.buscarSugestoes("Ma"))
        }
    }

    @Test
    fun confirmacaoAberta_sobreviveARecriarATela() {
        val banco = mesaDoEnunciado()
        banco.listarPessoasRateio().forEach { banco.marcarPago(it.id, true) }
        abrir().use {
            onView(withId(R.id.outra)).perform(click())
            it.recreate()
            onView(withId(android.R.id.button1)).inRoot(isDialog()).check(matches(isDisplayed()))
            assertEquals(3, banco.listarPessoasRateio().size)
        }
    }
}
