package com.pokelly.componente
/**
 * Lógica de negocio para el componente botón de favoritos de Pokelly.
 * Gestiona el estado de selección, los colores invertidos, el grosor del borde
 * y el contador de pulsaciones sin depender del framework de Android.
 *
 * @property colorPrincipal Color corporativo principal (por defecto rosa Pokelly #E91E63 (#f07098)).
 * @property colorSecundario Color secundario de contraste (por defecto blanco #FFFFFF, #f0ebe0).
 */
class FavoritoBoton(
    esFavoritoInicial: Boolean = false,
    colorPrincipal: Int = 0xFFE91E63.toInt(),
    colorSecundario: Int = 0xFFFFFFFF.toInt(),
    grosorBordeInicial: Int = 6
)
{
        /** Estado actual de favorito (true si está guardado, false si no). */
        var esFavorito: Boolean = esFavoritoInicial
            private set

        /** Color principal (no puede ser transparente ni igual al secundario). */
        var colorPrincipal: Int = colorPrincipal
            set(value) {
                require(value != 0) { "El color principal no puede ser transparente (0)." }
                require(value != colorSecundario) { "El color principal y el secundario deben ser distintos." }
                field = value
            }

        /** Color secundario (no puede ser transparente ni igual al principal). */
        var colorSecundario: Int = colorSecundario
            set(value) {
                require(value != 0) { "El color secundario no puede ser transparente (0)." }
                require(value != colorPrincipal) { "El color secundario y el principal deben ser distintos." }
                field = value
            }

        /** Grosor del borde en píxeles. */
        var grosorBorde: Int = grosorBordeInicial.coerceIn(MIN_GROSOR, MAX_GROSOR)
            set(value) {
                field = value.coerceIn(MIN_GROSOR, MAX_GROSOR)
            }

        /** Número total de veces que el usuario ha pulsado el botón. */
        var contadorPulsaciones: Int = 0
            private set

        init {
            require(colorPrincipal != 0 && colorSecundario != 0) { "Los colores no pueden ser transparentes." }
            require(colorPrincipal != colorSecundario) { "Los colores principal y secundario no pueden ser iguales." }
        }

        /**
         * Alterna el estado de favorito (invierte true/false) y suma una pulsación al contador.
         *
         * @return El nuevo estado de favorito tras la pulsación.
         */
        fun alternarEstado(): Boolean {
            esFavorito = !esFavorito
            contadorPulsaciones++
            return esFavorito
        }

        /**
         * Actualiza el estado de favorito directamente (al restaurar pantalla)
         * sin incrementar el contador de pulsaciones.
         *
         * @param nuevoEstado Nuevo valor booleano de favorito.
         */
        fun establecerEstado(nuevoEstado: Boolean) {
            esFavorito = nuevoEstado
        }

        /**
         * Calcula el color que debe pintarse en el fondo del botón según el estado actual.
         *
         * @return Color principal si es favorito; color secundario si no lo es.
         */
        fun obtenerColorFondo(): Int {
            return if (esFavorito) colorPrincipal else colorSecundario
        }

        /**
         * Calcula qué color debe pintarse en el borde y el corazón según el estado actual.
         *
         * @return Color secundario si es favorito; color principal si no lo es.
         */
        fun obtenerColorContenido(): Int {
            return if (esFavorito) colorSecundario else colorPrincipal
        }

        /** Constantes de límites válidos para el diseño del botón. */
        companion object {
            /** Grosor mínimo permitido para el borde del botón. */
            const val MIN_GROSOR = 2

            /** Grosor máximo permitido para el borde del botón. */
            const val MAX_GROSOR = 20
        }
    }