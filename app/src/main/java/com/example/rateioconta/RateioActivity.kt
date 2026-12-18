package com.example.rateioconta

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.example.rateioconta.adapter.RateioAdapter
import com.example.rateioconta.database.ContaRepository

class RateioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_rateio)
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

        mostrarRateio()
    }

    private fun mostrarRateio() {
        val listaRateio = findViewById<ListView>(R.id.listaRateio)
        val txtAviso = findViewById<TextView>(R.id.txtAviso)

        val rateio = ContaRepository.getInstance(this).ratear()

        if (rateio.isEmpty()) {
            listaRateio.visibility = View.GONE
            txtAviso.visibility = View.VISIBLE
            return
        }

        listaRateio.adapter = RateioAdapter(this, rateio)
    }


}