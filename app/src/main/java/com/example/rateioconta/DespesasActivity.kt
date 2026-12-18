package com.example.rateioconta

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.rateioconta.database.ContaRepository
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa

class DespesasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_despesas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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
            val valorTexto = etValor.text.toString()
            val valor = valorTexto.toDoubleOrNull()

            if (valor == null || valor <= 0) {
                Toast.makeText(this, "Imforme um valor", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val eCompartilhada = cbCompartilhada.isChecked
            var quemPaga: Pessoa? = null

            if (!eCompartilhada) {
                val posicaoSelecionada = spinnerQuemPaga.selectedItemPosition
                if (posicaoSelecionada != Spinner.INVALID_POSITION && listaPessoas.isNotEmpty()) {
                    quemPaga = listaPessoas[posicaoSelecionada]
                } else {
                    Toast.makeText(this, "Selecione a pessoa", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            try {
                val novaDespesa =
                    Despesa(valor = valor, compartilhada = eCompartilhada, quemPaga = quemPaga)
                repository.adicionarDespesa(novaDespesa)

                Toast.makeText(this, "Produto lancado com sucesso!", Toast.LENGTH_SHORT).show()
                etValor.text.clear()
            } catch (e: Exception) {
                Toast.makeText(this, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}