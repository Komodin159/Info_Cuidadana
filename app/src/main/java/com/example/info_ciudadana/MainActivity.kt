package com.example.info_ciudadana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.info_ciudadana.navegacion.GrafoNavegacion
import com.example.info_ciudadana.ui.tema.TemaInfoCiudadana

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val aplicacion = application as AplicacionInfoCiudadana
        setContent {
            val escalaTexto by aplicacion.preferenciasApp.escalaTexto.collectAsState()
            TemaInfoCiudadana(escalaTexto = escalaTexto) {
                GrafoNavegacion()
            }
        }
    }
}
