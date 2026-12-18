package com.example.rateioconta

import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.rateioconta.adapter.RateioAdapter
import com.example.rateioconta.database.ContaRepository

class RateioActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rateio)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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