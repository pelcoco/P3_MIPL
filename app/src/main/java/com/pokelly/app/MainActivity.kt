package com.pokelly.app

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.pokelly.componente.FavoritoBotonView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnFavorito = findViewById<FavoritoBotonView>(R.id.btnFavorito)
        val tvEstado = findViewById<TextView>(R.id.tvEstado)

        // Sincroniza el texto inicial (útil también al girar la pantalla)
        tvEstado.text = if (btnFavorito.esFavorito) {
            getString(R.string.estado_favorito)
        } else {
            getString(R.string.estado_no_favorito)
        }

        btnFavorito.onFavoritoCambiado = { esFavorito ->
            tvEstado.text = if (esFavorito) {
                getString(R.string.estado_favorito)
            } else {
                getString(R.string.estado_no_favorito)
            }
        }
    }
}