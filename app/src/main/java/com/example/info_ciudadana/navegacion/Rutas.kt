package com.example.info_ciudadana.navegacion

sealed class Rutas(val ruta: String) {
    data object Splash : Rutas("splash")
    data object Login : Rutas("login")
    data object Registro : Rutas("registro")
    data object Inicio : Rutas("inicio")

    data object Conversacion : Rutas("conversacion?preguntaId={preguntaId}") {
        fun crear(preguntaId: Long? = null) =
            if (preguntaId == null) "conversacion" else "conversacion?preguntaId=$preguntaId"
    }

    data object Historial : Rutas("historial")

    data object DetalleConversacion : Rutas("detalle/{conversacionId}") {
        fun crear(conversacionId: Long) = "detalle/$conversacionId"
    }

    data object Administracion : Rutas("administracion")

    data object Configuracion : Rutas("configuracion")

    data object FormularioPregunta : Rutas("pregunta?preguntaId={preguntaId}") {
        fun crear(preguntaId: Long? = null) =
            if (preguntaId == null) "pregunta" else "pregunta?preguntaId=$preguntaId"
    }

    data object Respuestas : Rutas("respuestas/{preguntaId}") {
        fun crear(preguntaId: Long) = "respuestas/$preguntaId"
    }
}
