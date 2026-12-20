package com.pokelly.app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val btnFavorito = findViewById<com.pokelly.componente.FavoritoBotonView>(R.id.btnFavorito)
        val tvEstado = findViewById<android.widget.TextView>(R.id.tvEstado)

        btnFavorito.onFavoritoCambiado = { esFavorito ->
            tvEstado.text = if (esFavorito) {
                "Estado: Guardado en Favoritos ❤️"
            } else {
                "Estado: No guardado en favoritos"
            }
        }

    }
}