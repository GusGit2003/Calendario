package com.example.avendanoguevaragustavoadolfo_parcial2ej1

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.time.LocalDate

class MainActivity : AppCompatActivity() {
    private var mensaje: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val calendarioC = findViewById<CalendarioControl>(R.id.ctrlCalendario)
        calendarioC.setFecha(23, 3, 2003)

        calendarioC.setOnDateChangeListener(object: OnDateChangeListener {
            override fun onDateChange(dia: String?, mes: String?, anio: String?) {
                if(mensaje != null) mensaje!!.cancel()
                mensaje = Toast.makeText(this@MainActivity, "$dia de $mes de $anio", Toast.LENGTH_LONG)
                mensaje!!.show()
            }
        })
    }
}