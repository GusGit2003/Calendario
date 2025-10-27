package com.example.avendanoguevaragustavoadolfo_parcial2ej1

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate

class CalendarioControl : LinearLayout {
    private var dia: Int? = null
    private lateinit var lienzoC: CLienzo
    private lateinit var datosMeses: Array<String>
    private lateinit var cmbMeses: Spinner
    private lateinit var txtAnio: TextView

    private lateinit var imgAumentarMes: ImageView
    private lateinit var imgDisminuirMes: ImageView
    private lateinit var imgAumentarAnio: ImageView
    private lateinit var imgDisminuirAnio: ImageView

    var listener: OnDateChangeListener? = null
    fun setOnDateChangeListener(l: OnDateChangeListener) {
        listener = l
    }

    constructor(context: Context?) : super(context) {
        inicializar()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        inicializar()
        val a = getContext().obtainStyledAttributes(attrs, R.styleable.CalendarioControl)
        val dia = a.getString(R.styleable.CalendarioControl_dia_text)
        val mes = a.getString(R.styleable.CalendarioControl_mes_text)
        val anio = a.getString(R.styleable.CalendarioControl_anio_text)
        //Asignar Fecha desde XML
        if(dia != null) {
            setDia(dia.toInt())
        }
        if(mes != null) {
            setMes(mes.toInt()-1) //0=Enero, 11=Diciembre
        }
        if(anio != null) {
            setAnio(anio.toInt())
        }
        a.recycle()
    }

    fun inicializar() {
        var li = LayoutInflater.from(context)
        li.inflate(R.layout.calendario_control, this, true)

        //Lienzo
        lienzoC = findViewById(R.id.ctrlLienzo)
        lienzoC.setOnDayChangeListener(object: OnDayChangeListener {
            override fun onDayChange(dia: String?) {
                setDia(dia!!.toInt())
                //Toast.makeText(context, "Día: "+dia, Toast.LENGTH_LONG).show()
                mostrarFecha()
            }
        })

        //Spinner para los Meses
        //Creación del Adaptador
        datosMeses = arrayOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
                            "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre")
        val adaptadorMeses: ArrayAdapter<String> =
                            ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, datosMeses)
        cmbMeses = findViewById(R.id.cmbMeses)
        adaptadorMeses.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        cmbMeses.adapter = adaptadorMeses
        cmbMeses.setOnItemSelectedListener(eventoSpinner)

        txtAnio = findViewById(R.id.txtAnio)

        imgAumentarMes = findViewById(R.id.aumentarMes)
        imgDisminuirMes = findViewById(R.id.disminuirMes)
        imgAumentarAnio = findViewById(R.id.aumentarAnio)
        imgDisminuirAnio = findViewById(R.id.disminuirAnio)

        imgAumentarMes.setOnClickListener(eventoImageView)
        imgDisminuirMes.setOnClickListener(eventoImageView)
        imgAumentarAnio.setOnClickListener(eventoImageView)
        imgDisminuirAnio.setOnClickListener(eventoImageView)
    }

    private val eventoSpinner: AdapterView.OnItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View, i: Int, l: Long) {
            //Toast.makeText(context, ""+datosMeses[i], Toast.LENGTH_SHORT).show()
            setMes(i)
            mostrarFecha()
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {
            Toast.makeText(context, "Sin selección Spinner Meses", Toast.LENGTH_SHORT).show()
        }
    }

    private val eventoImageView = OnClickListener { v ->
        var mes: Int = cmbMeses.selectedItemPosition
        var anio: Int = txtAnio.text.toString().toInt()

        if(v == imgAumentarMes) {
            mes++
            setMes(mes)
            mostrarFecha()
        }

        if(v == imgDisminuirMes) {
            mes--
            setMes(mes)
            mostrarFecha()
        }

        if(v == imgAumentarAnio) {
            anio++
            setAnio(anio)
            mostrarFecha()
        }

        if(v == imgDisminuirAnio) {
            anio--
            setAnio(anio)
            mostrarFecha()
        }
    }

    fun setDia(dia: Int) {
        this.dia = dia
        lienzoC.setDia(dia)
    }

    fun setMes(mes: Int) {
        if(mes >= 0 && mes <= 11) {
            cmbMeses.setSelection(mes)
            lienzoC.setMes(mes+1)
        }
        else if(mes < 0) {
            cmbMeses.setSelection(11)
            lienzoC.setMes(12) //Diciembre
            setAnio(txtAnio.text.toString().toInt()-1)
        }
        else if(mes > 11) {
            cmbMeses.setSelection(0)
            lienzoC.setMes(1) //Enero
            setAnio(txtAnio.text.toString().toInt()+1)
        }
    }

    fun setAnio(anio: Int) {
        if(anio >= 0) {
            txtAnio.text = anio.toString()
            lienzoC.setAnio(anio)
        }
    }

    fun setFecha(dia: Int, mes: Int, anio: Int) {
        setDia(dia)
        setMes(mes-1) //0=Enero, 11=Diciembre
        setAnio(anio)
    }

    fun mostrarFecha() {
        val fecha = LocalDate.of(txtAnio.text.toString().toInt(), cmbMeses.selectedItemPosition+1, dia!!)
        //1=Lunes, 2=Martes, 3=Miércoles, 4=Jueves, 5=Viernes, 6=Sábado, 7=Domingo
        val diaSemana = getDiaSemana(fecha.dayOfWeek.value)

        val dia: String = diaSemana + ", " + this.dia!!.toString()
        val mes: String = getMes(cmbMeses.selectedItemPosition+1)
        val anio: String = txtAnio.text.toString()
        listener!!.onDateChange(dia, mes, anio)
    }

    fun getMes(mes: Int): String {
        return when (mes) {
            1 -> "Enero"
            2 -> "Febrero"
            3 -> "Marzo"
            4 -> "Abril"
            5 -> "Mayo"
            6 -> "Junio"
            7 -> "Julio"
            8 -> "Agosto"
            9 -> "Septiembre"
            10 -> "Octubre"
            11 -> "Noviembre"
            12 -> "Diciembre"
            else -> "Mes no encontrado"
        }
    }

    fun getDiaSemana(diaSemana: Int): String {
        return when (diaSemana) {
            1 -> "Lunes"
            2 -> "Martes"
            3 -> "Miércoles"
            4 -> "Jueves"
            5 -> "Viernes"
            6 -> "Sábado"
            7 -> "Domingo"
            else -> "Día de la semana no encontrado"
        }
    }
}