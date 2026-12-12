package com.example.info_ciudadana.ui.configuracion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.data.preferencias.PreferenciasApp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConfiguracion(alVolver: () -> Unit) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val modelo: ConfiguracionViewModel = viewModel(key = "configuracion-$usuarioId") {
        ConfiguracionViewModel(
            aplicacion.conversacionRepositorio,
            aplicacion.preferenciasApp,
            usuarioId
        )
    }
    val estado by modelo.estado.collectAsState()
    val escala by modelo.escalaTexto.collectAsState()
    var confirmarBorrado by remember { mutableStateOf(false) }
    val porcentaje = (escala * 100).roundToInt()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tamaño del texto",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Ajusta el tamaño del texto de toda la aplicación.",
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = modelo::disminuirTexto,
                    enabled = escala > PreferenciasApp.MINIMA
                ) {
                    Text("A-")
                }
                Text(
                    text = "$porcentaje%",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = modelo::aumentarTexto,
                    enabled = escala < PreferenciasApp.MAXIMA
                ) {
                    Text("A+")
                }
            }

            Text(
                text = "Este es un ejemplo del tamaño del texto.",
                style = MaterialTheme.typography.bodyLarge
            )

            TextButton(
                onClick = modelo::restablecerTexto,
                enabled = escala != PreferenciasApp.DEFECTO
            ) {
                Text("Restablecer tamaño")
            }

            HorizontalDivider()

            Text(
                text = "Datos",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Borra todas tus conversaciones y sus mensajes de este dispositivo.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(
                onClick = { confirmarBorrado = true },
                enabled = !estado.borrando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(if (estado.borrando) "Borrando..." else "Borrar historial")
            }

            if (estado.historialBorrado) {
                Text(
                    text = "Historial borrado correctamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            estado.error?.let { mensaje ->
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider()

            Text(
                text = "Acerca de la aplicación",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Información Ciudadana de Bogotá\n" +
                    "Proyecto Integrador Móviles II\n" +
                    "Versión 1.0",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("Borrar historial") },
            text = {
                Text("Se borrarán todas tus conversaciones y sus mensajes. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        modelo.borrarHistorial()
                        confirmarBorrado = false
                    }
                ) {
                    Text("Borrar historial")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
