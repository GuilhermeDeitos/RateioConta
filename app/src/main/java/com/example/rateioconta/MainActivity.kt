package com.example.rateioconta

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)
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

        val btnCadastro = findViewById<Button>(R.id.btnCadastroPessoas)
        val btnDespesas = findViewById<Button>(R.id.btnLancarDespesas)
        val btnRateio = findViewById<Button>(R.id.btnRatearConta)

        btnCadastro.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }

        btnDespesas.setOnClickListener {
            val intent = Intent(this, DespesasActivity::class.java)
            startActivity(intent)
        }

        btnRateio.setOnClickListener {
            val intent = Intent(this, RateioActivity::class.java)
            startActivity(intent)
        }
    }
}