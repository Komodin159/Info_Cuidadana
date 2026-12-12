package com.example.info_ciudadana.ui.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Roles
import com.example.info_ciudadana.domain.modelo.PreguntaConRespuesta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    alAbrirConversacion: (Long?) -> Unit,
    alAbrirHistorial: () -> Unit,
    alAbrirAdministracion: () -> Unit,
    alAbrirConfiguracion: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alCerrarSesion() }
        return
    }

    val modelo: InicioViewModel = viewModel(key = "inicio-$usuarioId") {
        InicioViewModel(
            aplicacion.usuarioRepositorio,
            aplicacion.contenidoRepositorio,
            usuarioId
        )
    }
    val estado by modelo.estado.collectAsState()
    var confirmarSalida by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Información Ciudadana") },
                actions = {
                    TextButton(onClick = { confirmarSalida = true }) {
                        Text("Salir")
                    }
                }
            )
        }
    ) { relleno ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Hola, ${estado.usuario?.nombre ?: ""}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Consulta la información de Bogotá por categoría.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { alAbrirConversacion(null) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Conversar")
                    }
                    OutlinedButton(
                        onClick = alAbrirHistorial,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Historial")
                    }
                }
            }

            if (estado.usuario != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (estado.usuario?.rol == Roles.ADMINISTRADOR) {
                            OutlinedButton(
                                onClick = alAbrirAdministracion,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Administración")
                            }
                        }
                        OutlinedButton(
                            onClick = alAbrirConfiguracion,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Configuración")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Categorías",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(estado.categorias, key = { "cat-${it.id}" }) { categoria ->
                TarjetaCategoria(
                    categoria = categoria,
                    seleccionada = estado.categoriaSeleccionada?.id == categoria.id,
                    alTocar = { modelo.seleccionarCategoria(categoria) }
                )
            }

            val seleccionada = estado.categoriaSeleccionada
            if (seleccionada != null) {
                item {
                    Text(
                        text = "Preguntas frecuentes: ${seleccionada.nombre}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (estado.cargandoPreguntas) {
                    item {
                        CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                    }
                } else if (estado.preguntas.isEmpty()) {
                    item {
                        Text(
                            text = "Todavía no hay preguntas en esta categoría.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    items(estado.preguntas, key = { "preg-${it.pregunta.id}" }) { item ->
                        TarjetaPregunta(
                            item = item,
                            alTocar = { alAbrirConversacion(item.pregunta.id) }
                        )
                    }
                }
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarSalida = false
                        aplicacion.sesionUsuario.cerrar()
                        alCerrarSesion()
                    }
                ) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaCategoria(
    categoria: Categoria,
    seleccionada: Boolean,
    alTocar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alTocar),
        colors = if (seleccionada) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = categoria.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = categoria.descripcion,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TarjetaPregunta(
    item: PreguntaConRespuesta,
    alTocar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alTocar)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.pregunta.texto,
                style = MaterialTheme.typography.titleSmall
            )
            item.respuestas.forEach { respuesta ->
                Text(
                    text = respuesta.texto,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Text(
                text = "Tocar para preguntar al asistente",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
