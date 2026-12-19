package com.example.rateioconta

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.rateioconta.domain.reais
import com.example.rateioconta.entity.Despesa
import org.hamcrest.Matchers.anything
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DespesasActivityTest {

    private fun abrir() = ActivityScenario.launch(DespesasActivity::class.java)

    private fun escolherPessoa(posicao: Int) {
        onView(withId(R.id.spinner)).perform(click())
        onData(anything()).inRoot(isPlatformPopup()).atPosition(posicao).perform(click())
    }

    @Test
    fun semPessoas_bloqueiaOsCamposELevaAoCadastro() {
        novaMesa()
        abrir().use {
            onView(withId(R.id.txtSemPessoas)).check(matches(isDisplayed()))
            onView(withId(R.id.etValor)).check(matches(isNotEnabled()))
            onView(withId(R.id.checkBox)).check(matches(isNotEnabled()))
            onView(withId(R.id.spinner)).check(matches(isNotEnabled()))
            onView(withId(R.id.button)).check(matches(withText(R.string.cadastro))).perform(click())

            onView(withId(R.id.etNome)).perform(replaceText("Ana"))
            onView(withId(R.id.btnCadastrar)).perform(click())
            onView(withId(R.id.voltar)).perform(click())

            // De volta do cadastro, a tela libera os campos sem precisar reabrir.
            onView(withId(R.id.txtSemPessoas)).check(matches(not(isDisplayed())))
            onView(withId(R.id.etValor)).check(matches(isEnabled()))
            onView(withId(R.id.spinner)).check(matches(withSpinnerText("Ana")))
            onView(withId(R.id.button)).check(matches(withText(R.string.adicionar_despesa)))
        }
    }

    @Test
    fun valorVazioZeroOuMalformado_naoLancaDespesa() {
        val banco = novaMesa("Ana")
        abrir().use {
            for (valor in listOf("", "0", "0,00", ",", ".", "1,2,3")) {
                onView(withId(R.id.etValor)).perform(replaceText(valor))
                onView(withId(R.id.button)).perform(click())
            }
            assertEquals(emptyList<Despesa>(), banco.listarDespesas())
        }
    }

    @Test
    fun valorComVirgula_lancaCompartilhadaELimpaOCampo() {
        val banco = novaMesa("Ana", "Bia")
        abrir().use {
            onView(withId(R.id.etValor)).perform(replaceText("12,5"))
            onView(withId(R.id.checkBox)).perform(click())
            onView(withId(R.id.apoio))
                .check(matches(withText(it.texto(R.string.divisao, 2, reais(6.25)))))
            onView(withId(R.id.button)).perform(click())

            onView(withId(R.id.etValor)).check(matches(withText("")))
            assertEquals(listOf(Despesa(12.5, true)), banco.listarDespesas())
        }
    }

    @Test
    fun compartilhadaDesativaQuemPaga_eIndividualVaiParaAPessoaEscolhida() {
        val banco = novaMesa("Maria", "João", "José")
        abrir().use {
            onView(withId(R.id.checkBox)).perform(click())
            onView(withId(R.id.spinner)).check(matches(isNotEnabled()))
            onView(withId(R.id.checkBox)).perform(click())
            onView(withId(R.id.spinner)).check(matches(isEnabled()))

            escolherPessoa(2)
            onView(withId(R.id.apoio)).check(matches(withText(it.texto(R.string.individual, "José"))))
            onView(withId(R.id.etValor)).perform(replaceText("10"))
            onView(withId(R.id.button)).perform(click())

            val jose = banco.listarPessoasRateio()[2]
            assertEquals(listOf(Despesa(10.0, false, jose)), banco.listarDespesas())
        }
    }

    @Test
    fun umaPessoaSo_compartilhadaAvisaQueElaPagaTudo() {
        novaMesa("Ana")
        abrir().use {
            onView(withId(R.id.etValor)).perform(replaceText("7"))
            onView(withId(R.id.checkBox)).perform(click())
            onView(withId(R.id.apoio)).check(matches(withText(it.texto(R.string.sozinho, reais(7.0)))))
        }
    }

    @Test
    fun recriarATela_mantemValorQuemPagaECaixaMarcada() {
        novaMesa("Maria", "João", "José")
        abrir().use {
            onView(withId(R.id.etValor)).perform(replaceText("12,5"))
            escolherPessoa(1)
            it.recreate()
            onView(withId(R.id.etValor)).check(matches(withText("12,5")))
            onView(withId(R.id.spinner)).check(matches(withSpinnerText("João")))
            onView(withId(R.id.spinner)).check(matches(isEnabled()))

            onView(withId(R.id.checkBox)).perform(click())
            it.recreate()
            onView(withId(R.id.checkBox)).check(matches(isChecked()))
            onView(withId(R.id.spinner)).check(matches(isNotEnabled()))
        }
    }
}
