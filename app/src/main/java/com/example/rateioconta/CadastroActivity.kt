package com.example.rateioconta

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.rateioconta.database.ContaRepository

class CadastroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cadastro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val repository = ContaRepository.getInstance(this)

        val etNome = findViewById<EditText>(R.id.etNome)
        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)

        btnCadastrar.setOnClickListener {
            val nome = etNome.text.toString().trim()

            if (nome.isEmpty()) {
                Toast.makeText(this, "Por favor, digite um nome", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val inseriu = repository.cadastrarPessoa(nome)
                if (inseriu) {
                    Toast.makeText(this, "Pessoa cadastrada com sucesso!", Toast.LENGTH_SHORT)
                        .show()
                    etNome.text.clear() // Limpa o campo
                } else {
                    Toast.makeText(this, "Nome já cadastrado!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}