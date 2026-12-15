package com.example.rateioconta

import android.os.Bundle
import android.util.Log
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

        val repo = SqliteContaRepository(this)
        Log.d("TESTE", "Ana nova? ${repo.cadastrarPessoa("Ana")}")
        Log.d("TESTE", "ana de novo? ${repo.cadastrarPessoa("ana")}")
        repo.cadastrarPessoa("José Pereira")
        Log.d("TESTE", "sugestões 'jo': ${repo.buscarSugestoes("jo")}")
        val jose = repo.listarPessoasRateio().first { it.nome == "José Pereira" }
        repo.adicionarDespesa(Despesa(45.0, true))
        repo.adicionarDespesa(Despesa(10.0, false, jose))
        Log.d("TESTE", "pessoas: ${repo.listarPessoasRateio()}")
    }
}