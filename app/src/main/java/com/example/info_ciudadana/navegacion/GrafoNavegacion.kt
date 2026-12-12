package com.example.info_ciudadana.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.ui.admin.PantallaAdministracion
import com.example.info_ciudadana.ui.admin.PantallaFormularioPregunta
import com.example.info_ciudadana.ui.admin.PantallaRespuestas
import com.example.info_ciudadana.ui.configuracion.PantallaConfiguracion
import com.example.info_ciudadana.ui.conversacion.PantallaConversacion
import com.example.info_ciudadana.ui.historial.PantallaDetalleConversacion
import com.example.info_ciudadana.ui.historial.PantallaHistorial
import com.example.info_ciudadana.ui.inicio.PantallaInicio
import com.example.info_ciudadana.ui.login.PantallaLogin
import com.example.info_ciudadana.ui.registro.PantallaRegistro
import com.example.info_ciudadana.ui.splash.PantallaSplash

@Composable
fun GrafoNavegacion() {
    val controlador = rememberNavController()
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana

    NavHost(
        navController = controlador,
        startDestination = Rutas.Splash.ruta
    ) {
        composable(Rutas.Splash.ruta) {
            PantallaSplash(
                alTerminar = {
                    val destino = if (aplicacion.sesionUsuario.obtenerUsuarioId() != null) {
                        Rutas.Inicio.ruta
                    } else {
                        Rutas.Login.ruta
                    }
                    controlador.navigate(destino) {
                        popUpTo(Rutas.Splash.ruta) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.Login.ruta) {
            PantallaLogin(
                alEntrar = {
                    controlador.navigate(Rutas.Inicio.ruta) {
                        popUpTo(Rutas.Login.ruta) { inclusive = true }
                    }
                },
                alRegistrarse = { controlador.navigate(Rutas.Registro.ruta) }
            )
        }

        composable(Rutas.Registro.ruta) {
            PantallaRegistro(
                alRegistrar = {
                    controlador.navigate(Rutas.Inicio.ruta) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                alVolver = { controlador.popBackStack() }
            )
        }

        composable(Rutas.Inicio.ruta) {
            PantallaInicio(
                alAbrirConversacion = { preguntaId ->
                    controlador.navigate(Rutas.Conversacion.crear(preguntaId))
                },
                alAbrirHistorial = { controlador.navigate(Rutas.Historial.ruta) },
                alAbrirAdministracion = {
                    controlador.navigate(Rutas.Administracion.ruta)
                },
                alAbrirConfiguracion = {
                    controlador.navigate(Rutas.Configuracion.ruta)
                },
                alCerrarSesion = {
                    controlador.navigate(Rutas.Login.ruta) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Rutas.Conversacion.ruta,
            arguments = listOf(
                navArgument("preguntaId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { entrada ->
            val preguntaInicialId = entrada.arguments
                ?.getLong("preguntaId")
                ?.takeIf { it > 0 }
            PantallaConversacion(
                alVolver = { controlador.popBackStack() },
                preguntaInicialId = preguntaInicialId
            )
        }

        composable(Rutas.Historial.ruta) {
            PantallaHistorial(
                alAbrirConversacion = { conversacionId ->
                    controlador.navigate(Rutas.DetalleConversacion.crear(conversacionId))
                },
                alVolver = { controlador.popBackStack() }
            )
        }

        composable(Rutas.DetalleConversacion.ruta) { entrada ->
            val conversacionId = entrada.arguments
                ?.getString("conversacionId")
                ?.toLongOrNull()
            if (conversacionId == null) {
                controlador.popBackStack()
            } else {
                PantallaDetalleConversacion(
                    conversacionId = conversacionId,
                    alVolver = { controlador.popBackStack() }
                )
            }
        }

        composable(Rutas.Administracion.ruta) {
            PantallaAdministracion(
                alVolver = { controlador.popBackStack() },
                alNueva = {
                    controlador.navigate(Rutas.FormularioPregunta.crear())
                },
                alEditar = { preguntaId ->
                    controlador.navigate(Rutas.FormularioPregunta.crear(preguntaId))
                },
                alRespuestas = { preguntaId ->
                    controlador.navigate(Rutas.Respuestas.crear(preguntaId))
                }
            )
        }

        composable(Rutas.Configuracion.ruta) {
            PantallaConfiguracion(
                alVolver = { controlador.popBackStack() }
            )
        }

        composable(
            route = Rutas.FormularioPregunta.ruta,
            arguments = listOf(
                navArgument("preguntaId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { entrada ->
            val preguntaId = entrada.arguments
                ?.getLong("preguntaId")
                ?.takeIf { it > 0 }
            PantallaFormularioPregunta(
                preguntaId = preguntaId,
                alVolver = { controlador.popBackStack() },
                alGuardar = { controlador.popBackStack() }
            )
        }

        composable(
            route = Rutas.Respuestas.ruta,
            arguments = listOf(
                navArgument("preguntaId") {
                    type = NavType.LongType
                }
            )
        ) { entrada ->
            val preguntaId = entrada.arguments?.getLong("preguntaId")
            if (preguntaId == null || preguntaId <= 0) {
                controlador.popBackStack()
            } else {
                PantallaRespuestas(
                    preguntaId = preguntaId,
                    alVolver = { controlador.popBackStack() }
                )
            }
        }
    }
}
