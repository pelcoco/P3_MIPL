package com.pokelly.componente

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritoBotonTest {

    // 1. Valor por defecto
    @Test
    fun valoresPorDefecto_sonCorrectos() {
        val boton = FavoritoBoton()
        assertFalse(boton.esFavorito)
        assertEquals(0xFFE91E63.toInt(), boton.colorPrincipal)
        assertEquals(0xFFFFFFFF.toInt(), boton.colorSecundario)
        assertEquals(6, boton.grosorBorde)
        assertEquals(0, boton.contadorPulsaciones)
    }

    // 2. Valores límite (mínimo y máximo de grosor)
    @Test
    fun grosorBorde_respetaValoresLimiteMinimoYMaximo() {
        val boton = FavoritoBoton(grosorBordeInicial = 0) // Por debajo del mínimo (2)
        assertEquals(FavoritoBoton.MIN_GROSOR, boton.grosorBorde)

        boton.grosorBorde = 50 // Por encima del máximo (20)
        assertEquals(FavoritoBoton.MAX_GROSOR, boton.grosorBorde)
    }

    // 3. Validación de regla propia (no permite colores iguales)
    @Test(expected = IllegalArgumentException::class)
    fun coloresIguales_lanzaExcepcionPorReglaPropia() {
        val mismoColor = 0xFFE91E63.toInt()
        FavoritoBoton(colorPrincipal = mismoColor, colorSecundario = mismoColor)
    }

    // 4. Regla propia: alternar estado invierte boolean y suma pulsación
    @Test
    fun alternarEstado_cambiaEstadoYSumaPulsacion() {
        val boton = FavoritoBoton(esFavoritoInicial = false)
        val nuevoEstado = boton.alternarEstado()
        assertTrue(nuevoEstado)
        assertTrue(boton.esFavorito)
        assertEquals(1, boton.contadorPulsaciones)
    }

    // 5. Regla propia: doble pulsación devuelve al estado inicial
    @Test
    fun alternarEstadoDosVeces_vuelveAFalso() {
        val boton = FavoritoBoton(esFavoritoInicial = false)
        boton.alternarEstado()
        boton.alternarEstado()
        assertFalse(boton.esFavorito)
        assertEquals(2, boton.contadorPulsaciones)
    }

    // 6. Regla propia: inversión de colores según estado
    @Test
    fun colores_seInviertenAlCambiarDeFavorito() {
        val rosa = 0xFFE91E63.toInt()
        val blanco = 0xFFFFFFFF.toInt()
        val boton = FavoritoBoton(esFavoritoInicial = false, colorPrincipal = rosa, colorSecundario = blanco)

        // Estado inicial (no favorito): fondo blanco, contenido rosa
        assertEquals(blanco, boton.obtenerColorFondo())
        assertEquals(rosa, boton.obtenerColorContenido())

        // Al pulsar (favorito): fondo rosa, contenido blanco
        boton.alternarEstado()
        assertEquals(rosa, boton.obtenerColorFondo())
        assertEquals(blanco, boton.obtenerColorContenido())
    }

    // 7. Restauración de estado sin contar pulsación de usuario
    @Test
    fun establecerEstado_actualizaSinIncrementarContador() {
        val boton = FavoritoBoton(esFavoritoInicial = false)
        boton.establecerEstado(true)
        assertTrue(boton.esFavorito)
        assertEquals(0, boton.contadorPulsaciones)
    }
}
