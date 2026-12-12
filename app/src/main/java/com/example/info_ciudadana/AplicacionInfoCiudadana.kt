package com.example.info_ciudadana

import android.app.Application
import com.example.info_ciudadana.data.basedatos.AppBaseDatos
import com.example.info_ciudadana.data.preferencias.PreferenciasApp
import com.example.info_ciudadana.data.repositorio.ContenidoRepositorio
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import com.example.info_ciudadana.data.repositorio.UsuarioRepositorio
import com.example.info_ciudadana.data.sesion.SesionUsuario

class AplicacionInfoCiudadana : Application() {

    val baseDatos: AppBaseDatos by lazy { AppBaseDatos.obtener(this) }

    val usuarioRepositorio: UsuarioRepositorio by lazy {
        UsuarioRepositorio(baseDatos.usuarioDao())
    }

    val contenidoRepositorio: ContenidoRepositorio by lazy {
        ContenidoRepositorio(
            baseDatos.categoriaDao(),
            baseDatos.preguntaDao(),
            baseDatos.respuestaDao()
        )
    }

    val conversacionRepositorio: ConversacionRepositorio by lazy {
        ConversacionRepositorio(
            baseDatos,
            baseDatos.conversacionDao(),
            baseDatos.mensajeDao(),
            baseDatos.categoriaDao(),
            baseDatos.preguntaDao(),
            baseDatos.respuestaDao()
        )
    }

    val sesionUsuario: SesionUsuario by lazy { SesionUsuario(this) }

    val preferenciasApp: PreferenciasApp by lazy { PreferenciasApp(this) }
}
