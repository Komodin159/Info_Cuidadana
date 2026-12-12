package com.example.info_ciudadana.ui.conversacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.domain.chat.AsistenteConversacional
import com.example.info_ciudadana.domain.validacion.ValidadorContenido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConversacion(
    alVolver: () -> Unit,
    preguntaInicialId: Long? = null
) {
    val aplicacion = LocalContext.current.applicationContext as AplicacionInfoCiudadana
    val usuarioId = aplicacion.sesionUsuario.obtenerUsuarioId()
    if (usuarioId == null) {
        LaunchedEffect(Unit) { alVolver() }
        return
    }

    val clave = "conversacion-$usuarioId-${preguntaInicialId ?: 0}"
    val modelo: ConversacionViewModel = viewModel(key = clave) {
        ConversacionViewModel(
            aplicacion.conversacionRepositorio,
            usuarioId,
            preguntaInicialId,
            createSavedStateHandle()
        )
    }
    val estado by modelo.estado.collectAsState()
    val estadoLista = rememberLazyListState()

    val contadorTexto: (@Composable () -> Unit)? = if (estado.texto.length > 400) {
        {
            Text(
                text = "${estado.texto.length}/${ValidadorContenido.MAX_TEXTO}",
                color = if (estado.texto.length > ValidadorContenido.MAX_TEXTO) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    } else {
        null
    }

    LaunchedEffect(estado.mensajes.size) {
        if (estado.mensajes.isNotEmpty()) {
            estadoLista.animateScrollToItem(estado.mensajes.lastIndex)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conversación") },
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
                .imePadding()
        ) {
            LazyColumn(
                state = estadoLista,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (estado.mensajes.isEmpty() && estado.conversacionId == null) {
                    item(key = "bienvenida") {
                        BurbujaTexto(
                            texto = AsistenteConversacional.BIENVENIDA,
                            esUsuario = false
                        )
                    }
                }

                items(estado.mensajes, key = { it.id }) { mensaje ->
                    BurbujaMensaje(mensaje)
                }
            }

            if (estado.sugerencias.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.sugerencias) { sugerencia ->
                        AssistChip(
                            onClick = { modelo.enviarSugerencia(sugerencia) },
                            label = { Text(sugerencia) }
                        )
                    }
                }
            }

            estado.error?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = estado.texto,
                    onValueChange = modelo::cambiarTexto,
                    placeholder = { Text("Escribe tu pregunta") },
                    maxLines = 3,
                    supportingText = contadorTexto,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = modelo::enviar,
                    enabled = estado.texto.isNotBlank() &&
                        !estado.enviando &&
                        estado.texto.length <= ValidadorContenido.MAX_TEXTO
                ) {
                    Text("Enviar")
                }
            }
        }
    }
}
