package com.example.rateioconta

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.domain.iniciais

class CadastroActivity : AppCompatActivity() {
    private val repository by lazy { ContaRepository.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepararTela(R.layout.activity_cadastro)
        mostrarPessoas()

        val etNome = findViewById<AutoCompleteTextView>(R.id.etNome)
        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)

        // O AutoCompleteTextView chama o filtro a cada letra, fora da thread principal; o filtro consulta o banco
        etNome.setAdapter(object : ArrayAdapter<String>(this, R.layout.item_sugestao) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup) =
                super.getView(position, convertView, parent).apply { aplicarPesos() }

            override fun getFilter() = object : Filter() {
                override fun performFiltering(texto: CharSequence?) = FilterResults().apply {
                    val sugestoes = repository.buscarSugestoes(texto?.toString().orEmpty())
                    values = sugestoes
                    count = sugestoes.size
                }

                @Suppress("UNCHECKED_CAST")
                override fun publishResults(texto: CharSequence?, resultados: FilterResults) {
                    clear()
                    addAll(resultados.values as List<String>)
                }
            }
        })

        btnCadastrar.setOnClickListener {
            val nome = etNome.text.toString().trim()

            if (nome.isEmpty()) {
                Toast.makeText(this, R.string.msg_digite_nome, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val inseriu = repository.cadastrarPessoa(nome)
                if (inseriu) {
                    Toast.makeText(this, R.string.msg_pessoa_cadastrada, Toast.LENGTH_SHORT)
                        .show()
                    etNome.text.clear()
                    mostrarPessoas(nova = true)
                } else {
                    Toast.makeText(this, R.string.msg_nome_duplicado, Toast.LENGTH_SHORT).show()
                }
            } catch (_: android.database.SQLException) {
                Toast.makeText(this, R.string.msg_erro, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrarPessoas(nova: Boolean = false) {
        val grade = findViewById<GridLayout>(R.id.grade)
        val pessoas = repository.listarPessoasRateio()
        findViewById<TextView>(R.id.naMesa).text = getString(R.string.na_mesa, pessoas.size)
        grade.removeAllViews()
        pessoas.forEachIndexed { posicao, pessoa ->
            val cartao = layoutInflater.inflate(R.layout.item_pessoa, grade, false).apply { aplicarPesos() }
            cartao.blocoPessoa(posicao)
            cartao.findViewById<TextView>(R.id.avatar).text = iniciais(pessoa.nome)
            cartao.findViewById<TextView>(R.id.nome).text = pessoa.nome
            grade.addView(cartao)
            if (nova && posicao == pessoas.lastIndex) cartao.pular()
        }
        val vazio = layoutInflater.inflate(R.layout.item_pessoa, grade, false).apply { aplicarPesos() } as LinearLayout
        vazio.setBackgroundResource(R.drawable.bg_vago)
        vazio.findViewById<View>(R.id.avatar).visibility = View.GONE
        vazio.gravity = android.view.Gravity.CENTER
        vazio.findViewById<TextView>(R.id.nome).apply {
            setText(R.string.lugar)
            setTextColor(getColor(R.color.texto_suave))
            gravity = android.view.Gravity.CENTER
        }
        grade.addView(vazio)
    }
}
