package com.example.info_ciudadana.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedTextField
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
import com.example.info_ciudadana.data.entidad.Respuesta
import com.example.info_ciudadana.domain.validacion.ValidadorContenido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRespuestas(
    preguntaId: Long,
    alVolver: () -> Unit
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val clave = "respuestas-$usuarioId-$preguntaId"
    val modelo: RespuestasViewModel = viewModel(key = clave) {
        RespuestasViewModel(
            aplicacion.contenidoRepositorio,
            aplicacion.usuarioRepositorio,
            usuarioId,
            preguntaId
        )
    }
    val estado by modelo.estado.collectAsState()
    var aEliminar by remember { mutableStateOf<Respuesta?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Respuestas") },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Text("Volver")
                    }
                },
                actions = {
                    if (estado.esAdministrador) {
                        TextButton(onClick = modelo::abrirAgregar) {
                            Text("Agregar")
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

                !estado.esAdministrador -> {
                    Text(
                        text = "Esta sección es solo para administradores.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = estado.pregunta?.texto.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(16.dp)
                        )

                        estado.error?.let { mensaje ->
                            Text(
                                text = mensaje,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        if (estado.respuestas.isEmpty()) {
                            Text(
                                text = "Esta pregunta no tiene respuestas. Agrega una para que el asistente pueda responder.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(24.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .weight(1f),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(estado.respuestas, key = { "resp-${it.id}" }) { respuesta ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = respuesta.texto,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                TextButton(onClick = { modelo.abrirEditar(respuesta) }) {
                                                    Text("Editar")
                                                }
                                                TextButton(onClick = { aEliminar = respuesta }) {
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
            }
        }
    }

    if (estado.dialogoAbierto) {
        AlertDialog(
            onDismissRequest = modelo::cerrarDialogo,
            title = {
                Text(if (estado.esEdicion) "Editar respuesta" else "Agregar respuesta")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = estado.texto,
                        onValueChange = modelo::cambiarTexto,
                        label = { Text("Respuesta") },
                        minLines = 3,
                        maxLines = 6,
                        supportingText = if (estado.texto.length > 400) {
                            {
                                Text("${estado.texto.length}/${ValidadorContenido.MAX_TEXTO}")
                            }
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    estado.errorDialogo?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = modelo::guardar,
                    enabled = !estado.guardando
                ) {
                    Text(if (estado.esEdicion) "Guardar" else "Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = modelo::cerrarDialogo) {
                    Text("Cancelar")
                }
            }
        )
    }

    val respuestaEliminar = aEliminar
    if (respuestaEliminar != null) {
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar respuesta") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        modelo.eliminar(respuestaEliminar)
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
}
