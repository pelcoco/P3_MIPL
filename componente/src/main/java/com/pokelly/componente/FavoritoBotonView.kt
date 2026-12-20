package com.pokelly.componente

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

/**
 * Componente visual personalizado de Pokelly que dibuja un botón redondeado con un corazón
 * central que invierte sus colores al pulsarlo para guardar o quitar prendas de favoritos.
 *
 * @constructor Crea una instancia de [FavoritoBotonView] desde código o desde un layout XML.
 * @param context Contexto de la aplicación o actividad.
 * @param attrs Conjunto de atributos definidos en XML.
 * @param defStyleAttr Atributo de estilo por defecto del tema.
 */
class FavoritoBotonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var logica: FavoritoBoton
    private val rectFondo = RectF()
    private val pathCorazon = Path()

    private val paintFondo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val paintBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val paintCorazon = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Callback que notifica al exterior cada vez que el usuario cambia el estado de favorito. */
    var onFavoritoCambiado: ((Boolean) -> Unit)? = null

    /** Indica o modifica si el botón está marcado actualmente como favorito. */
    var esFavorito: Boolean
        get() = logica.esFavorito
        set(value) {
            logica.establecerEstado(value)
            invalidate()
        }

    /** Color principal del botón (borde y corazón en reposo; fondo cuando es favorito). */
    var colorPrincipal: Int
        get() = logica.colorPrincipal
        set(value) {
            logica.colorPrincipal = value
            invalidate()
        }

    /** Color secundario del botón (fondo en reposo; borde y corazón cuando es favorito). */
    var colorSecundario: Int
        get() = logica.colorSecundario
        set(value) {
            logica.colorSecundario = value
            invalidate()
        }

    /** Grosor en píxeles del contorno del botón y del corazón sin rellenar. */
    var grosorBorde: Int
        get() = logica.grosorBorde
        set(value) {
            logica.grosorBorde = value
            invalidate()
        }

    init {
        var colorP = Color.parseColor("#E91E63")
        var colorS = Color.WHITE
        var inicialFav = false
        var grosor = 6

        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.FavoritoBotonView, 0, 0)
            colorP = typedArray.getColor(R.styleable.FavoritoBotonView_colorPrincipal, colorP)
            colorS = typedArray.getColor(R.styleable.FavoritoBotonView_colorSecundario, colorS)
            inicialFav = typedArray.getBoolean(R.styleable.FavoritoBotonView_esFavorito, false)
            grosor = typedArray.getInt(R.styleable.FavoritoBotonView_grosorBorde, 6)
            typedArray.recycle()
        }

        logica = FavoritoBoton(inicialFav, colorP, colorS, grosor)
        isClickable = true

        if (contentDescription.isNullOrEmpty()) {
            contentDescription = if (inicialFav) "Quitar de favoritos" else "Añadir a favoritos"
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val deseadoAncho = (120 * resources.displayMetrics.density).toInt()
        val deseadoAlto = (64 * resources.displayMetrics.density).toInt()

        val ancho = resolveSize(deseadoAncho, widthMeasureSpec)
        val alto = resolveSize(deseadoAlto, heightMeasureSpec)
        setMeasuredDimension(ancho, alto)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val grosorActual = logica.grosorBorde.toFloat()
        paintBorde.strokeWidth = grosorActual

        val margen = grosorActual / 2f
        rectFondo.set(margen, margen, width - margen, height - margen)
        val radioEsquinas = height / 2f

        // 1. Pintar fondo
        paintFondo.color = logica.obtenerColorFondo()
        canvas.drawRoundRect(rectFondo, radioEsquinas, radioEsquinas, paintFondo)

        // 2. Pintar borde
        paintBorde.color = logica.colorPrincipal
        canvas.drawRoundRect(rectFondo, radioEsquinas, radioEsquinas, paintBorde)

        // 3. Pintar corazón (contorno si no es favorito, relleno si es favorito)
        paintCorazon.color = logica.obtenerColorContenido()
        if (logica.esFavorito) {
            paintCorazon.style = Paint.Style.FILL
        } else {
            paintCorazon.style = Paint.Style.STROKE
            paintCorazon.strokeWidth = grosorActual
        }

        dibujarCorazon(canvas)
    }

    private fun dibujarCorazon(canvas: Canvas) {
        val tamano = min(width, height) * 0.45f
        val cx = width / 2f
        val cy = height / 2f - tamano * 0.1f

        pathCorazon.reset()
        pathCorazon.moveTo(cx, cy + tamano * 0.45f)
        pathCorazon.cubicTo(
            cx - tamano * 0.7f, cy - tamano * 0.05f,
            cx - tamano * 0.35f, cy - tamano * 0.55f,
            cx, cy - tamano * 0.18f
        )
        pathCorazon.cubicTo(
            cx + tamano * 0.35f, cy - tamano * 0.55f,
            cx + tamano * 0.7f, cy - tamano * 0.05f,
            cx, cy + tamano * 0.45f
        )
        pathCorazon.close()
        canvas.drawPath(pathCorazon, paintCorazon)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        if (event.action == MotionEvent.ACTION_UP) {
            val nuevoEstado = logica.alternarEstado()
            contentDescription = if (nuevoEstado) "Quitar de favoritos" else "Añadir a favoritos"

            invalidate()
            onFavoritoCambiado?.invoke(nuevoEstado)
            performClick()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onSaveInstanceState(): Parcelable {
        val bundle = Bundle()
        bundle.putParcelable("superState", super.onSaveInstanceState())
        bundle.putBoolean("esFavorito", logica.esFavorito)
        return bundle
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is Bundle) {
            logica.establecerEstado(state.getBoolean("esFavorito", false))
            super.onRestoreInstanceState(state.getParcelable("superState"))
            invalidate()
        } else {
            super.onRestoreInstanceState(state)
        }
    }
}
