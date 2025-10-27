package com.example.avendanoguevaragustavoadolfo_parcial2ej1

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.time.LocalDate
import java.time.temporal.IsoFields
import java.time.temporal.WeekFields
import java.util.Locale

class CLienzo : View {
    private var dia: Int? = null
    private var mes: Int? = null
    private var anio: Int? = null
    private var semanasDelMes = 0 //Filas del Calendario-1

    private lateinit var diasSemana: Array<String>
    private var ancho = 0 //Ancho de cada casilla del Calendario
    private var alto = 0 //Alto de cada casilla del Calendario

    //Objetos Paint
    var paintDia: Paint = Paint()
    var paintDiaFondo: Paint = Paint()
    var paintBorde: Paint = Paint()
    val esquinas = 10f

    var paintDia_Seleccion: Paint = Paint()
    var paintDiaFondo_Seleccion: Paint = Paint()

    var paintDiaSemana: Paint = Paint()
    var paintDiaSemanaFondo: Paint = Paint()

    var paintNumeroSemana: Paint = Paint()

    var listener: OnDayChangeListener? = null
    fun setOnDayChangeListener(l: OnDayChangeListener) {
        listener = l
    }

    constructor(context: Context?) : super(context) {
        inicializa()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        inicializa()
    }

    fun inicializa() {
        diasSemana = arrayOf("", "lun", "mar", "mié", "jue", "vie", "sáb", "dom")
        //Días
        paintDia.color = Color.BLACK
        paintDia.isAntiAlias = true
        paintDia.isDither = true
        paintDia.style = Paint.Style.FILL
        paintDia.textSize = 50f
        paintDia.typeface = Typeface.DEFAULT_BOLD
        //Borde
        paintBorde.color = Color.GRAY
        paintBorde.isAntiAlias = true
        paintBorde.style = Paint.Style.STROKE
        paintBorde.strokeWidth = 5f
        //Fondo
        paintDiaFondo.color = Color.WHITE
        paintDiaFondo.isAntiAlias = true
        paintDiaFondo.isDither = true
        paintDiaFondo.style = Paint.Style.FILL
        paintDiaFondo.strokeJoin = Paint.Join.ROUND
        paintDiaFondo.strokeCap = Paint.Cap.ROUND
        paintDiaFondo.strokeWidth = 8f
        //Día de la Semana
        paintDiaSemana.color = Color.parseColor("#1E73BE")
        paintDiaSemana.isAntiAlias = true
        paintDiaSemana.typeface = Typeface.DEFAULT_BOLD
        paintDiaSemana.textSize = 50f
        //Fondo Día de la Semana
        paintDiaSemanaFondo.color = Color.parseColor("#D8EAF5")
        paintDiaSemanaFondo.isAntiAlias = true
        paintDiaSemanaFondo.style = Paint.Style.FILL
        //Número de la Semana
        paintNumeroSemana.color = Color.parseColor("#4A4A4A")
        paintNumeroSemana.isAntiAlias = true
        paintNumeroSemana.typeface = Typeface.DEFAULT
        paintNumeroSemana.textSize = 50f
        //Día Seleccionado
        paintDia_Seleccion.color = Color.RED
        paintDia_Seleccion.isAntiAlias = true
        paintDia_Seleccion.isDither = true
        paintDia_Seleccion.style = Paint.Style.FILL
        paintDia_Seleccion.textSize = 50f
        paintDia_Seleccion.typeface = Typeface.DEFAULT_BOLD
        //Fondo del día seleccionado
        paintDiaFondo_Seleccion.color = Color.parseColor("#a49ea0")
        paintDiaFondo_Seleccion.isAntiAlias = true
        paintDiaFondo_Seleccion.isDither = true
        paintDiaFondo_Seleccion.style = Paint.Style.FILL
        paintDiaFondo_Seleccion.strokeJoin = Paint.Join.ROUND
        paintDiaFondo_Seleccion.strokeCap = Paint.Cap.ROUND
        paintDiaFondo_Seleccion.strokeWidth = 8f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val fecha: LocalDate = LocalDate.of(anio!!, mes!!, 1)
        //canvas.drawText("Fecha Incial del Mes: "+fecha.dayOfMonth+"/"+fecha.monthValue+"/"+fecha.year, 200f, 1800f, paintDia)
        val diaSemanaIncial: Int = fecha.dayOfWeek.value //1=Lunes, 2=Martes, 3=Miércoles, 4=Jueves, 5=Viernes, 6=Sábado, 7=Domingo
        val diasDelMes: Int = fecha.lengthOfMonth()
        val diaMesFinal: LocalDate = fecha.withDayOfMonth(diasDelMes)

        val semanaMesIncial: Int = fecha.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear())
        val semanaMesFinal: Int = diaMesFinal.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear())
        semanasDelMes = semanaMesFinal-semanaMesIncial+1
        if(diaMesFinal.dayOfWeek.value == 7) { semanasDelMes-- } //7=Domingo
        if(diaSemanaIncial == 7) { semanasDelMes++ }
        //canvas.drawText("Semanas del Mes: "+semanasDelMes, 200f, 1800f, paintDia)

        val semanasDelAnio: Long = IsoFields.WEEK_OF_WEEK_BASED_YEAR.range().maximum
        //En diciembre puede ocurrir que la semana final del mes sea menor que la semana inicial del mes
        if(semanaMesFinal < semanaMesIncial) semanasDelMes = (semanaMesFinal+semanasDelAnio-semanaMesIncial).toInt()

        //Ancho entre 8 columnas del calendario
        ancho = this.width/8
        //La Mitad de Altura entre 7 u 8 filas del calendario
        alto = this.height/2/(semanasDelMes+1) //El total de número de semanas del mes más la fila de días de la semana

        for(i in diasSemana.indices) {
            val xDiaSemana = (i*ancho).toFloat()
            val yDiaSemana = (alto/2).toFloat()
            canvas.drawRoundRect(xDiaSemana, 0f, xDiaSemana+ancho, alto.toFloat(), esquinas, esquinas, paintDiaSemanaFondo)
            canvas.drawText(diasSemana[i], xDiaSemana+ancho/4, yDiaSemana, paintDiaSemana)
        }

        //Casillas del Calendario
        var diaActual = 1
        var semanaActual = semanaMesIncial
        for(i in 1 until semanasDelMes+1) { //Filas del Calendario
            //Primer Columna: Número de Semana
            canvas.drawRoundRect(0f, i*alto.toFloat(), ancho.toFloat(), (i*alto.toFloat())+alto, esquinas, esquinas, paintDiaSemanaFondo) //Agrega los dos argumentos que faltan
            canvas.drawText(semanaActual.toString(), (ancho/4).toFloat(), (i*alto+alto/1.5f), paintNumeroSemana)

            //Columnas del Calendario
            for(j in 1 until 8) {
                if(i==1 && j<diaSemanaIncial) continue //Saltar Ciclo
                if(diaActual > diasDelMes) break //Romper Ciclo

                val x1: Float = j*ancho.toFloat()
                val y1: Float = i*alto.toFloat()
                val x2: Float = x1+ancho
                val y2: Float = y1+alto

                canvas.drawRoundRect(x1, y1, x2, y2, esquinas, esquinas, paintBorde) //Borde
                if(diaActual == this.dia) {
                    canvas.drawRoundRect(x1, y1, x2, y2, esquinas, esquinas, paintDiaFondo_Seleccion) //Fondo
                    canvas.drawText(diaActual.toString(), x1+ancho/4, y1+alto/1.5f, paintDia_Seleccion)
                }
                else {
                    canvas.drawRoundRect(x1, y1, x2, y2, esquinas, esquinas, paintDiaFondo) //Fondo
                    canvas.drawText(diaActual.toString(), x1+ancho/4, y1+alto/1.5f, paintDia)
                }

                diaActual++
            }
            semanaActual++
        }

        //canvas.drawText("Fecha: $dia / $mes / $anio", 100f, 1500f, paintDia)
    }

    //Posiciones X y Y
    private var motionTouchEventX = 0f
    private var motionTouchEventY = 0f
    override fun onTouchEvent(event: MotionEvent): Boolean {
        motionTouchEventX = event.x
        motionTouchEventY = event.y

        if(event.action == MotionEvent.ACTION_DOWN) {

            val columna = (motionTouchEventX / ancho).toInt()
            val fila = (motionTouchEventY / alto).toInt()

            if(columna in 1..7 && fila in 1 until semanasDelMes+1) {
                val fechaInicio = LocalDate.of(anio!!, mes!!, 1)
                val diaSemanaInicial = fechaInicio.dayOfWeek.value
                val diaSeleccionado = (fila - 1) * 7 + columna - diaSemanaInicial + 1

                if(diaSeleccionado in 1..fechaInicio.lengthOfMonth()) {
                    this.dia = diaSeleccionado
                    listener!!.onDayChange(this.dia.toString())
                    invalidate() //Redibujar la vista
                }
            }
        }
        return true
    }

    fun setDia(dia: Int) {
        this.dia = dia
        invalidate()
    }

    fun setMes(mes: Int) {
        this.mes = mes
        invalidate()
    }

    fun setAnio(anio: Int) {
        this.anio = anio
        invalidate()
    }
}