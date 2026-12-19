package com.example.rateioconta.database

import android.content.Context
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa
import com.example.rateioconta.domain.Rateio

class SqliteContaRepository(context: Context) : ContaRepository {

    private val banco = BancoHelper.getInstance(context)

    override fun cadastrarPessoa(nome: String): Boolean {
        val limpo = nome.trim()
        require(limpo.isNotEmpty()) { "Nome vazio" }
        return banco.inserirPessoa(limpo)
    }

    override fun buscarSugestoes(texto: String): List<String> =
        if (texto.isBlank()) emptyList() else banco.buscarSugestoes(texto.trim())

    override fun listarPessoasRateio(): List<Pessoa> = banco.listarPessoasRateio()

    override fun adicionarDespesa(despesa: Despesa) {
        require(despesa.valor > 0) { "Valor deve ser maior que zero" }
        if (despesa.compartilhada) {
            require(despesa.quemPaga == null) { "Despesa compartilhada não tem quem paga" }
        } else {
            require(despesa.quemPaga in listarPessoasRateio()) { "Quem paga não está no rateio" }
        }
        banco.adicionarDespesa(despesa)
    }

    override fun listarDespesas(): List<Despesa> = banco.listarDespesas()
    override fun pessoasQuePagaram(): Set<Long> = banco.pessoasQuePagaram()
    override fun marcarPago(pessoaId: Long, pago: Boolean) = banco.marcarPago(pessoaId, pago)
    override fun fecharConta() = banco.fecharConta()

    override fun ratear(): List<Pair<Pessoa, Double>> {
        val despesas = banco.listarDespesas()
        val pessoas = listarPessoasRateio()
        return Rateio.calcular(pessoas, despesas)

    }

}