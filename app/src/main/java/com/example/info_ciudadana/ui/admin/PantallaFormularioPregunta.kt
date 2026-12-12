package com.example.info_ciudadana.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioPregunta(
    preguntaId: Long?,
    alVolver: () -> Unit,
    alGuardar: () -> Unit
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val clave = "formulario-$usuarioId-${preguntaId ?: 0}"
    val modelo: FormularioPreguntaViewModel = viewModel(key = clave) {
        FormularioPreguntaViewModel(
            aplicacion.contenidoRepositorio,
            aplicacion.usuarioRepositorio,
            usuarioId,
            preguntaId
        )
    }
    val estado by modelo.estado.collectAsState()
    var menuAbierto by remember { mutableStateOf(false) }

    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            alGuardar()
        }
    }

    val titulo = if (estado.esEdicion) "Editar pregunta" else "Nueva pregunta"
    val nombreCategoria = estado.categorias
        .firstOrNull { it.id == estado.categoriaId }
        ?.nombre
        ?: "Selecciona una categoría"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    TextButton(onClick = alVolver) {
                        Text("Volver")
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { menuAbierto = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Categoría: $nombreCategoria")
                            }
                            DropdownMenu(
                                expanded = menuAbierto,
                                onDismissRequest = { menuAbierto = false }
                            ) {
                                estado.categorias.forEach { categoria ->
                                    DropdownMenuItem(
                                        text = { Text(categoria.nombre) },
                                        onClick = {
                                            modelo.cambiarCategoria(categoria.id)
                                            menuAbierto = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = estado.texto,
                            onValueChange = modelo::cambiarTexto,
                            label = { Text("Pregunta") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.palabrasClave,
                            onValueChange = modelo::cambiarPalabrasClave,
                            label = { Text("Palabras clave") },
                            supportingText = { Text("Sepáralas con coma") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = estado.respuesta,
                            onValueChange = modelo::cambiarRespuesta,
                            label = { Text("Respuesta") },
                            supportingText = {
                                Text(
                                    if (estado.esEdicion) {
                                        "Edita la primera respuesta. Las demás se gestionan en Respuestas."
                                    } else {
                                        "Se guarda como primera respuesta de la pregunta."
                                    }
                                )
                            },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )

                        estado.error?.let { mensaje ->
                            Text(
                                text = mensaje,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = modelo::guardar,
                            enabled = !estado.guardando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (estado.esEdicion) "Guardar cambios" else "Guardar")
                        }

                        TextButton(
                            onClick = alVolver,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}
