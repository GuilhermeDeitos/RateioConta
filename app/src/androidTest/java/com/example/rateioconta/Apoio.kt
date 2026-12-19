package com.example.rateioconta

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.example.rateioconta.database.BancoHelper
import com.example.rateioconta.database.ContaRepository

val contexto: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

/** Esvazia o banco do aparelho de teste e senta as pessoas dadas à mesa. */
fun novaMesa(vararg nomes: String): ContaRepository {
    BancoHelper.getInstance(contexto).writableDatabase.run {
        delete("despesas", null, null)
        delete("rateio", null, null)
        delete("pessoa", null, null)
    }
    return ContaRepository.getInstance(contexto).also { banco ->
        nomes.forEach { banco.cadastrarPessoa(it) }
    }
}

/** Texto no idioma em que a tela está, para o teste não depender do idioma do aparelho. */
fun <A : Activity> ActivityScenario<A>.texto(id: Int, vararg argumentos: Any): String {
    var texto = ""
    onActivity { texto = it.getString(id, *argumentos) }
    return texto
}
