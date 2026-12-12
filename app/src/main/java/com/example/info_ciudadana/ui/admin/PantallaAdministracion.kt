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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.info_ciudadana.data.entidad.Pregunta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdministracion(
    alVolver: () -> Unit,
    alNueva: () -> Unit,
    alEditar: (Long) -> Unit,
    alRespuestas: (Long) -> Unit
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val modelo: AdministracionViewModel = viewModel(key = "admin-$usuarioId") {
        AdministracionViewModel(
            aplicacion.contenidoRepositorio,
            aplicacion.usuarioRepositorio,
            usuarioId
        )
    }
    val estado by modelo.estado.collectAsState()
    var aEliminar by remember { mutableStateOf<Pregunta?>(null) }
    val nombresCategoria = estado.categorias.associate { it.id to it.nombre }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administración") },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Text("Volver")
                    }
                },
                actions = {
                    if (estado.esAdministrador) {
                        TextButton(onClick = alNueva) {
                            Text("Nueva")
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
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "filtro-todas") {
                                FilterChip(
                                    selected = estado.filtroCategoriaId == null,
                                    onClick = { modelo.filtrarPorCategoria(null) },
                                    label = { Text("Todas") }
                                )
                            }
                            items(estado.categorias, key = { "filtro-${it.id}" }) { categoria ->
                                FilterChip(
                                    selected = estado.filtroCategoriaId == categoria.id,
                                    onClick = { modelo.filtrarPorCategoria(categoria.id) },
                                    label = { Text(categoria.nombre) }
                                )
                            }
                        }

                        estado.error?.let { mensaje ->
                            Text(
                                text = mensaje,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        if (estado.preguntasFiltradas.isEmpty()) {
                            Text(
                                text = "No hay preguntas en esta categoría.",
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
                                items(
                                    estado.preguntasFiltradas,
                                    key = { "admin-preg-${it.id}" }
                                ) { pregunta ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = pregunta.texto,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "Categoría: " +
                                                    (nombresCategoria[pregunta.categoriaId] ?: "Sin categoría"),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                TextButton(onClick = { alRespuestas(pregunta.id) }) {
                                                    Text("Respuestas")
                                                }
                                                TextButton(onClick = { alEditar(pregunta.id) }) {
                                                    Text("Editar")
                                                }
                                                TextButton(onClick = { aEliminar = pregunta }) {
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

    val preguntaEliminar = aEliminar
    if (preguntaEliminar != null) {
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar pregunta") },
            text = {
                Text("Se eliminará la pregunta y todas sus respuestas. Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        modelo.eliminar(preguntaEliminar)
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
