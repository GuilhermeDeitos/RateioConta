package com.example.rateioconta

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.rateioconta.database.SqliteContaRepository
import com.example.rateioconta.entity.Despesa

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnCadastro = findViewById<Button>(R.id.btnCadastroPessoas)
        val btnDespesas = findViewById<Button>(R.id.btnLancarDespesas)
        val btnRateio = findViewById<Button>(R.id.btnRatearConta)

        btnCadastro.setOnClickListener {
            val intent = Intent(this, cadastroActivity::class.java)
            startActivity(intent)
        }

        btnDespesas.setOnClickListener {
            val intent = Intent(this, despesasActivity::class.java)
            startActivity(intent)
        }

        btnRateio.setOnClickListener {
            val intent = Intent(this, rateioActivity::class.java)
            startActivity(intent)
        }
    }
}