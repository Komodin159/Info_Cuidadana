package com.example.info_ciudadana.ui.historial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.ui.comun.formatearFecha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHistorial(
    alAbrirConversacion: (Long) -> Unit,
    alVolver: () -> Unit
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val modelo: HistorialViewModel = viewModel(key = "historial-$usuarioId") {
        HistorialViewModel(aplicacion.conversacionRepositorio, usuarioId)
    }
    val estado by modelo.estado.collectAsState()
    var aEliminar by remember { mutableStateOf<Conversacion?>(null) }
    var confirmarBorrarTodo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial") },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Text("Volver")
                    }
                },
                actions = {
                    if (estado.conversaciones.isNotEmpty()) {
                        TextButton(onClick = { confirmarBorrarTodo = true }) {
                            Text("Borrar todo")
                        }
                    }
                }
            )
        }
    ) { relleno ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
        ) {
            when {
                estado.cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                estado.conversaciones.isEmpty() -> {
                    Text(
                        text = "Aún no tienes conversaciones guardadas.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(estado.conversaciones, key = { it.id }) { conversacion ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { alAbrirConversacion(conversacion.id) }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = conversacion.titulo,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Último mensaje: ${formatearFecha(conversacion.fechaUltimoMensaje)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    TextButton(
                                        onClick = { aEliminar = conversacion },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val conversacion = aEliminar
    if (conversacion != null) {
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar conversación") },
            text = { Text("Se borrarán también sus mensajes. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        modelo.eliminar(conversacion)
                        aEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { aEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (confirmarBorrarTodo) {
        AlertDialog(
            onDismissRequest = { confirmarBorrarTodo = false },
            title = { Text("Borrar todo el historial") },
            text = { Text("Se borrarán todas tus conversaciones y sus mensajes. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        modelo.borrarTodo()
                        confirmarBorrarTodo = false
                    }
                ) {
                    Text("Borrar todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrarTodo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
