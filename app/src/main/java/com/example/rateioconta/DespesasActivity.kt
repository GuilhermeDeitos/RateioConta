package com.example.rateioconta

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.rateioconta.adapter.PessoaAdapter
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.domain.reais
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa

class DespesasActivity : AppCompatActivity() {
    private val banco by lazy { ContaRepository.getInstance(this) }
    private lateinit var valor: EditText
    private lateinit var compartilhada: CheckBox
    private lateinit var spinner: Spinner
    private var pessoas = emptyList<Pessoa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepararTela(R.layout.activity_despesas)
        valor = findViewById(R.id.etValor)
        compartilhada = findViewById(R.id.checkBox)
        spinner = findViewById(R.id.spinner)
        carregarPessoas()
        valor.doAfterTextChanged { atualizarApoio() }
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            private var anterior: Int? = null

            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (anterior != null && anterior != position) view?.findViewById<View>(R.id.avatar)?.pular()
                anterior = position
                atualizarApoio()
            }

            override fun onNothingSelected(parent: AdapterView<*>) = atualizarApoio()
        }
        findViewById<Button>(R.id.button).setOnClickListener {
            if (pessoas.isEmpty()) startActivity(Intent(this, CadastroActivity::class.java))
            else adicionar()
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        atualizarSpinner(false)
        compartilhada.setOnCheckedChangeListener { _, _ -> atualizarSpinner(true) }
    }

    override fun onResume() {
        super.onResume()
        if (pessoas.isEmpty()) carregarPessoas()
    }

    private fun carregarPessoas() {
        pessoas = banco.listarPessoasRateio()
        val vazio = pessoas.isEmpty()
        findViewById<View>(R.id.txtSemPessoas).visibility = if (vazio) View.VISIBLE else View.GONE
        findViewById<View>(R.id.campos).alpha = if (vazio) 0.45f else 1f
        valor.isEnabled = !vazio
        compartilhada.isEnabled = !vazio
        spinner.adapter = PessoaAdapter(this, pessoas)
        findViewById<Button>(R.id.button).apply {
            setText(if (vazio) R.string.cadastro else R.string.adicionar_despesa)
            setBackgroundResource(if (vazio) R.drawable.bg_bloco_rosa else R.drawable.bg_bloco_lima)
        }
        atualizarSpinner(false)
    }

    private fun atualizarSpinner(animar: Boolean) {
        spinner.isEnabled = pessoas.isNotEmpty() && !compartilhada.isChecked
        val caixa = findViewById<View>(R.id.caixaSpinner)
        val opacidade = if (compartilhada.isChecked) 0.45f else 1f
        caixa.animate().cancel()
        if (animar && ValueAnimator.areAnimatorsEnabled()) {
            caixa.animate().alpha(opacidade).setDuration(150).start()
        } else caixa.alpha = opacidade
        atualizarApoio()
    }

    private fun lerValor() = valor.text.toString().replace(',', '.').toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0 }

    private fun atualizarApoio() {
        val pessoa = spinner.selectedItem as? Pessoa
        val parte = if (pessoas.isEmpty()) 0.0 else (lerValor() ?: 0.0) / pessoas.size
        findViewById<TextView>(R.id.apoio).text = when {
            pessoas.isEmpty() -> null
            compartilhada.isChecked && pessoas.size == 1 -> getString(R.string.sozinho, reais(parte))
            compartilhada.isChecked -> getString(R.string.divisao, pessoas.size, reais(parte))
            pessoa != null -> getString(R.string.individual, pessoa.nome.substringBefore(' '))
            else -> null
        }
    }

    private fun adicionar() {
        val quantia = lerValor()
        val pessoa = if (compartilhada.isChecked) null else spinner.selectedItem as? Pessoa
        if (quantia == null || (!compartilhada.isChecked && pessoa == null)) {
            val aviso = if (quantia == null) R.string.msg_informe_valor else R.string.msg_selecione_pessoa
            Toast.makeText(this, aviso, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            banco.adicionarDespesa(Despesa(quantia, compartilhada.isChecked, pessoa))
            valor.text.clear()
            Toast.makeText(this, R.string.msg_despesa_lancada, Toast.LENGTH_SHORT).show()
        } catch (_: android.database.SQLException) {
            Toast.makeText(this, R.string.msg_erro, Toast.LENGTH_SHORT).show()
        }
    }
}
