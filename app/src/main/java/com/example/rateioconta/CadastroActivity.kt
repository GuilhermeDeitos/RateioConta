package com.example.rateioconta

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.example.rateioconta.database.ContaRepository

class CadastroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_cadastro)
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

        val etNome = findViewById<EditText>(R.id.etNome)
        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)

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
                    etNome.text.clear() // Limpa o campo
                } else {
                    Toast.makeText(this, R.string.msg_nome_duplicado, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.msg_erro, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
}