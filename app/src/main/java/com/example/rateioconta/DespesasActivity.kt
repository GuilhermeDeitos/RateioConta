package com.example.rateioconta

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa

class DespesasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_despesas)
        val toolbar = findViewById<View>(R.id.toolbar)
        val alturaToolbar = toolbar.minimumHeight
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            // minHeight conta o padding: soma o topo para a barra ter a mesma altura com ou sem botão voltar
            toolbar.setPadding(0, systemBars.top, 0, 0)
            toolbar.minimumHeight = alturaToolbar + systemBars.top
            insets
        }
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }
        val repository = ContaRepository.getInstance(this)

        val etValor = findViewById<EditText>(R.id.etValor)
        val cbCompartilhada = findViewById<CheckBox>(R.id.checkBox)
        val spinnerQuemPaga = findViewById<Spinner>(R.id.spinner)
        val btnAdicionar = findViewById<Button>(R.id.button)

        val listaPessoas = repository.listarPessoasRateio()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listaPessoas.map { it.nome }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerQuemPaga.adapter = adapter

        cbCompartilhada.setOnCheckedChangeListener { _, isChecked ->
            spinnerQuemPaga.isEnabled = !isChecked
        }

        btnAdicionar.setOnClickListener {
            // Aceita vírgula (padrão pt-BR) além do ponto
            val valorTexto = etValor.text.toString().replace(",", ".")
            val valor = valorTexto.toDoubleOrNull()

            if (valor == null || valor <= 0) {
                Toast.makeText(this, R.string.msg_informe_valor, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val eCompartilhada = cbCompartilhada.isChecked
            var quemPaga: Pessoa? = null

            if (!eCompartilhada) {
                val posicaoSelecionada = spinnerQuemPaga.selectedItemPosition
                if (posicaoSelecionada != Spinner.INVALID_POSITION && listaPessoas.isNotEmpty()) {
                    quemPaga = listaPessoas[posicaoSelecionada]
                } else {
                    Toast.makeText(this, R.string.msg_selecione_pessoa, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            try {
                val novaDespesa =
                    Despesa(valor = valor, compartilhada = eCompartilhada, quemPaga = quemPaga)
                repository.adicionarDespesa(novaDespesa)

                Toast.makeText(this, R.string.msg_despesa_lancada, Toast.LENGTH_SHORT).show()
                etValor.text.clear()
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.msg_erro, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
}