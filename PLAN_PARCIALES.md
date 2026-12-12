# PLAN DE CORRECCIÓN DE REQUISITOS PARCIALES

Documento para ejecutar con otro modelo. No requiere decisiones adicionales: cada paso trae el código completo o el reemplazo exacto.

---

## 0. Reglas para quien ejecute

- Proyecto Android en Kotlin con Jetpack Compose y Room.
- Paquete base: `com.example.info_ciudadana`.
- Arquitectura en capas: `ui` -> `domain` -> `data`. La UI no accede a DAOs; los ViewModels usan repositorios.
- NO agregar dependencias. NO cambiar la versión de la base de datos (sigue en 1, sin migraciones).
- NO leer ni modificar `build/`, `.gradle/`, `.idea/`.
- Toda la interfaz y los mensajes al usuario van en español.
- Un ViewModel por pantalla con `StateFlow` y `MutableStateFlow`.
- Nombres existentes que se deben conservar: `AplicacionInfoCiudadana`, `ConversacionRepositorio`, `MotorConversacion`, `AutoresMensaje`, `Rutas`, `GrafoNavegacion`, `ValidadorUsuario`.
- Verificación final: compilar con Android Studio. Si el entorno lo permite, `./gradlew :app:compileDebugKotlin` sobre una copia del proyecto.

## 1. Alcance

Se corrigen solo los requisitos que quedaron parciales:

| Requisito | Qué falta |
|---|---|
| RF-03 | Etapas de seguimiento y recomendación, cierre con "¿necesitas algo más?" |
| RF-04 | Opciones sugeridas (chips) además del texto libre |
| RF-07 / HU-01 | Tocar una pregunta en Inicio debe responderla en el chat |
| RF-09 | Borrar todo el historial |
| RF-12 | Validadores de pregunta, respuesta y categoría; límite de largo de mensaje |
| RF-02 | Mostrar Administración solo al rol administrador y agregar Configuración |
| RNF-08 | Evitar cierres por entradas inválidas o errores de guardado |

Además se corrige un defecto detectado: se crean conversaciones vacías al abrir el chat sin escribir.

Fuera de alcance: pantalla de Administración (hito 6), pantalla de Configuración (hito 7), documentación y APK.

## 2. Orden de ejecución

1. Dominio del asistente (nuevos archivos y refactor de `MotorConversacion`).
2. Repositorio y DAO.
3. `ConversacionViewModel` y pantalla de conversación.
4. Rutas, navegación e Inicio.
5. Historial: borrar todo.
6. Validadores de contenido y límite de mensaje.
7. Rol en Inicio y accesos de Administración/Configuración (solo cuando existan esas pantallas).

Cada paso deja el proyecto compilando. No hay cambios de esquema de base de datos.

---

## 3. Paso 1: dominio del asistente

### 3.1 Crear `domain/chat/EstadoAsistente.kt`

Ruta completa: `app/src/main/java/com/example/info_ciudadana/domain/chat/EstadoAsistente.kt`

```kotlin
package com.example.info_ciudadana.domain.chat

enum class EtapaConversacion {
    SALUDO,
    IDENTIFICAR_NECESIDAD,
    SEGUIMIENTO,
    RECOMENDACION
}

data class EstadoAsistente(
    val etapa: EtapaConversacion = EtapaConversacion.SALUDO,
    val preguntaPendienteId: Long? = null
)

data class RespuestaAsistente(
    val texto: String,
    val estado: EstadoAsistente,
    val sugerencias: List<String> = emptyList()
)
```

### 3.2 Reemplazar `domain/chat/MotorConversacion.kt`

Se elimina `responder()` y la generación de textos; el motor queda solo con la coincidencia. El archivo completo debe quedar así:

```kotlin
package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Pregunta
import java.text.Normalizer

object MotorConversacion {

    private const val PUNTAJE_PALABRA_CLAVE = 3
    private const val PUNTAJE_PALABRA_TEXTO = 1

    data class Coincidencia(val pregunta: Pregunta, val puntaje: Int)

    fun buscar(consulta: String, preguntas: List<Pregunta>): Coincidencia? {
        val normalizada = normalizar(consulta)
        if (normalizada.isBlank()) return null

        val tokensConsulta = normalizada.split(' ').toSet()
        var mejor: Coincidencia? = null

        preguntas.forEach { pregunta ->
            var puntaje = 0

            clavesDe(pregunta.palabrasClave).forEach { clave ->
                if (normalizada.contains(clave)) {
                    puntaje += PUNTAJE_PALABRA_CLAVE
                }
            }

            val tokensPregunta = normalizar(pregunta.texto)
                .split(' ')
                .filter { it.length > 3 }
            puntaje += tokensPregunta.count { it in tokensConsulta } * PUNTAJE_PALABRA_TEXTO

            if (puntaje > 0 && (mejor == null || puntaje > mejor!!.puntaje)) {
                mejor = Coincidencia(pregunta, puntaje)
            }
        }

        return mejor
    }

    fun normalizar(texto: String): String {
        val sinTildes = Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
        return sinTildes
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    private fun clavesDe(palabrasClave: String): List<String> =
        palabrasClave
            .split(',')
            .map { normalizar(it) }
            .filter { it.isNotBlank() }
}
```

Importante: los llamadores actuales de `MotorConversacion.responder(...)` deben actualizarse en el paso 4 (`ConversacionRepositorio`).

### 3.3 Crear `domain/chat/SeguimientoPorCategoria.kt`

Ruta: `app/src/main/java/com/example/info_ciudadana/domain/chat/SeguimientoPorCategoria.kt`

```kotlin
package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Categoria

object SeguimientoPorCategoria {

    private const val GENERICO = "Cuéntame un poco más para darte la respuesta correcta."

    private val POR_NOMBRE = mapOf(
        "Trámites y documentos" to "¿Es la primera vez que haces este trámite?",
        "Transporte" to "¿La consulta es para ti o para un vehículo?",
        "Salud" to "¿Es una urgencia o una cita programada?",
        "Impuestos y pagos" to "¿El trámite es para una persona natural o para una empresa?",
        "Servicios públicos" to "¿El problema es dentro de tu vivienda o en la calle?"
    )

    fun textoPara(categoriaId: Long, categorias: List<Categoria>): String {
        val nombre = categorias.firstOrNull { it.id == categoriaId }?.nombre ?: return GENERICO
        return POR_NOMBRE[nombre] ?: GENERICO
    }
}
```

Los nombres deben coincidir exactamente con `DatosBogota.kt`. Si se agregan categorías nuevas en la semilla, el fallback `GENERICO` evita fallos.

### 3.4 Crear `domain/chat/AsistenteConversacional.kt`

Ruta: `app/src/main/java/com/example/info_ciudadana/domain/chat/AsistenteConversacional.kt`

```kotlin
package com.example.info_ciudadana.domain.chat

import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.data.entidad.Respuesta

object AsistenteConversacional {

    const val BIENVENIDA = "¡Hola! Soy tu asistente de información ciudadana de Bogotá. " +
        "¿Qué necesitas consultar? Escribe tu pregunta o toca una de las opciones."

    private const val SIN_RESULTADO = "No encontré una respuesta para eso. " +
        "Intenta con otras palabras o elige una categoría."

    private const val CIERRE = "Con gusto. Si tienes otra duda, escríbela cuando quieras."

    private const val PREGUNTA_FINAL = "¿Necesitas algo más?"

    private val DESPEDIDAS = setOf(
        "no", "nada", "gracias", "muchas gracias", "no gracias",
        "eso es todo", "listo", "ya", "ninguna"
    )

    private val SALUDOS = setOf(
        "hola", "buenas", "buenos dias", "buenas tardes",
        "buenas noches", "hey", "que tal"
    )

    fun iniciar(categorias: List<Categoria>): RespuestaAsistente =
        RespuestaAsistente(
            texto = BIENVENIDA,
            estado = EstadoAsistente(EtapaConversacion.SALUDO),
            sugerencias = categorias.map { it.nombre }
        )

    fun responder(
        entrada: String,
        estado: EstadoAsistente,
        preguntas: List<Pregunta>,
        respuestas: Map<Long, List<Respuesta>>,
        categorias: List<Categoria>
    ): RespuestaAsistente {
        val texto = MotorConversacion.normalizar(entrada)
        if (texto.isBlank()) {
            return RespuestaAsistente(
                texto = "Escribe tu pregunta para poder ayudarte.",
                estado = estado
            )
        }

        if (texto in SALUDOS) {
            return iniciar(categorias)
        }

        if (estado.etapa == EtapaConversacion.SEGUIMIENTO) {
            val pregunta = preguntas.firstOrNull { it.id == estado.preguntaPendienteId }
            if (pregunta != null) {
                return recomendar(pregunta, respuestas)
            }
        }

        if (estado.etapa == EtapaConversacion.RECOMENDACION && texto in DESPEDIDAS) {
            return RespuestaAsistente(
                texto = CIERRE,
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD)
            )
        }

        return identificar(entrada, preguntas, respuestas, categorias)
    }

    fun recomendar(
        pregunta: Pregunta,
        respuestas: Map<Long, List<Respuesta>>
    ): RespuestaAsistente {
        val textos = respuestas[pregunta.id].orEmpty().map { it.texto }
        val cuerpo = if (textos.isEmpty()) {
            "Todavía no hay una respuesta registrada para esta pregunta."
        } else {
            textos.joinToString("\n\n")
        }
        return RespuestaAsistente(
            texto = "$cuerpo\n\n$PREGUNTA_FINAL",
            estado = EstadoAsistente(EtapaConversacion.RECOMENDACION)
        )
    }

    private fun identificar(
        entrada: String,
        preguntas: List<Pregunta>,
        respuestas: Map<Long, List<Respuesta>>,
        categorias: List<Categoria>
    ): RespuestaAsistente {
        val normalizada = MotorConversacion.normalizar(entrada)

        val preguntaExacta = preguntas.firstOrNull {
            MotorConversacion.normalizar(it.texto) == normalizada
        }
        if (preguntaExacta != null) {
            return recomendar(preguntaExacta, respuestas)
        }

        val categoriaExacta = categorias.firstOrNull {
            MotorConversacion.normalizar(it.nombre) == normalizada
        }
        if (categoriaExacta != null) {
            val textos = preguntas
                .filter { it.categoriaId == categoriaExacta.id }
                .map { it.texto }
            return RespuestaAsistente(
                texto = "Estas son las preguntas frecuentes de ${categoriaExacta.nombre}. Elige una:",
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = textos
            )
        }

        val coincidencia = MotorConversacion.buscar(entrada, preguntas)
        if (coincidencia == null) {
            return RespuestaAsistente(
                texto = SIN_RESULTADO,
                estado = EstadoAsistente(EtapaConversacion.IDENTIFICAR_NECESIDAD),
                sugerencias = categorias.map { it.nombre }
            )
        }

        val seguimiento = SeguimientoPorCategoria.textoPara(
            coincidencia.pregunta.categoriaId,
            categorias
        )
        return RespuestaAsistente(
            texto = seguimiento,
            estado = EstadoAsistente(
                etapa = EtapaConversacion.SEGUIMIENTO,
                preguntaPendienteId = coincidencia.pregunta.id
            )
        )
    }
}
```

Comportamiento resultante:

- Primer mensaje "hola" -> bienvenida + chips de categorías.
- "Transporte" (o tocar el chip) -> lista las preguntas de esa categoría como chips.
- Tocar una pregunta exacta -> respuesta directa + "¿Necesitas algo más?".
- Texto libre con coincidencia -> pregunta de seguimiento según la categoría.
- Siguiente mensaje -> respuesta + "¿Necesitas algo más?".
- "no" o "gracias" -> cierre y vuelve a identificar necesidad.
- Sin coincidencia -> mensaje con chips de categorías.

---

## 4. Paso 2: repositorio y DAO

### 4.1 Agregar `buscarPorId` a `PreguntaDao`

En `data/dao/PreguntaDao.kt`, después de `obtenerTodas()`:

```kotlin
    @Query("SELECT * FROM preguntas WHERE id = :id")
    suspend fun buscarPorId(id: Long): Pregunta?
```

### 4.2 Reemplazar el contenido de `ConversacionRepositorio`

Archivo completo: `app/src/main/java/com/example/info_ciudadana/data/repositorio/ConversacionRepositorio.kt`

```kotlin
package com.example.info_ciudadana.data.repositorio

import com.example.info_ciudadana.data.dao.CategoriaDao
import com.example.info_ciudadana.data.dao.ConversacionDao
import com.example.info_ciudadana.data.dao.MensajeDao
import com.example.info_ciudadana.data.dao.PreguntaDao
import com.example.info_ciudadana.data.dao.RespuestaDao
import com.example.info_ciudadana.data.entidad.Categoria
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.entidad.Pregunta
import com.example.info_ciudadana.domain.chat.AsistenteConversacional
import com.example.info_ciudadana.domain.chat.EstadoAsistente
import com.example.info_ciudadana.domain.chat.RespuestaAsistente
import kotlinx.coroutines.flow.Flow

class ConversacionRepositorio(
    private val conversacionDao: ConversacionDao,
    private val mensajeDao: MensajeDao,
    private val categoriaDao: CategoriaDao,
    private val preguntaDao: PreguntaDao,
    private val respuestaDao: RespuestaDao
) {

    suspend fun crear(usuarioId: Long, titulo: String): Long {
        val ahora = System.currentTimeMillis()
        return conversacionDao.insertar(
            Conversacion(
                usuarioId = usuarioId,
                titulo = titulo,
                fechaCreacion = ahora,
                fechaUltimoMensaje = ahora
            )
        )
    }

    fun observarMensajes(conversacionId: Long): Flow<List<Mensaje>> =
        mensajeDao.observarPorConversacion(conversacionId)

    fun observarConversaciones(usuarioId: Long): Flow<List<Conversacion>> =
        conversacionDao.observarPorUsuario(usuarioId)

    suspend fun obtenerConversacion(id: Long): Conversacion? =
        conversacionDao.buscarPorId(id)

    suspend fun eliminar(conversacion: Conversacion) {
        conversacionDao.eliminar(conversacion)
    }

    suspend fun eliminarTodas(usuarioId: Long) {
        conversacionDao.eliminarPorUsuario(usuarioId)
    }

    suspend fun guardarMensaje(conversacionId: Long, autor: String, texto: String) {
        val ahora = System.currentTimeMillis()
        mensajeDao.insertar(
            Mensaje(
                conversacionId = conversacionId,
                autor = autor,
                texto = texto,
                fecha = ahora
            )
        )
        conversacionDao.buscarPorId(conversacionId)?.let { conversacion ->
            conversacionDao.actualizar(conversacion.copy(fechaUltimoMensaje = ahora))
        }
    }

    suspend fun obtenerCategorias(): List<Categoria> = categoriaDao.obtenerTodas()

    suspend fun obtenerPregunta(id: Long): Pregunta? = preguntaDao.buscarPorId(id)

    suspend fun iniciarAsistente(): RespuestaAsistente {
        val categorias = categoriaDao.obtenerTodas()
        return AsistenteConversacional.iniciar(categorias)
    }

    suspend fun responderAsistente(
        entrada: String,
        estado: EstadoAsistente
    ): RespuestaAsistente {
        val preguntas = preguntaDao.obtenerTodas()
        val respuestas = respuestaDao.obtenerTodas().groupBy { it.preguntaId }
        val categorias = categoriaDao.obtenerTodas()
        return AsistenteConversacional.responder(
            entrada = entrada,
            estado = estado,
            preguntas = preguntas,
            respuestas = respuestas,
            categorias = categorias
        )
    }

    suspend fun respuestaDirecta(
        preguntaId: Long,
        estado: EstadoAsistente
    ): RespuestaAsistente {
        val pregunta = preguntaDao.buscarPorId(preguntaId)
            ?: return AsistenteConversacional.responder(
                entrada = "",
                estado = estado,
                preguntas = emptyList(),
                respuestas = emptyMap(),
                categorias = emptyList()
            )
        val respuestas = respuestaDao.obtenerTodas().groupBy { it.preguntaId }
        return AsistenteConversacional.recomendar(pregunta, respuestas)
    }
}
```

Se elimina el método `responder(consulta)` anterior. Ya no se importa `MotorConversacion` aquí.

---

## 5. Paso 3: conversación

### 5.1 Reemplazar `ConversacionViewModel.kt`

Archivo completo: `app/src/main/java/com/example/info_ciudadana/ui/conversacion/ConversacionViewModel.kt`

```kotlin
package com.example.info_ciudadana.ui.conversacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import com.example.info_ciudadana.domain.chat.AsistenteConversacional
import com.example.info_ciudadana.domain.chat.EstadoAsistente
import com.example.info_ciudadana.domain.modelo.AutoresMensaje
import com.example.info_ciudadana.domain.validacion.ValidadorContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoConversacion(
    val conversacionId: Long? = null,
    val mensajes: List<Mensaje> = emptyList(),
    val texto: String = "",
    val enviando: Boolean = false,
    val sugerencias: List<String> = emptyList(),
    val error: String? = null
)

class ConversacionViewModel(
    private val repositorio: ConversacionRepositorio,
    private val usuarioId: Long,
    private val preguntaInicialId: Long? = null
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoConversacion())
    val estado: StateFlow<EstadoConversacion> = _estado.asStateFlow()

    private var estadoAsistente = EstadoAsistente()

    init {
        viewModelScope.launch {
            val inicio = repositorio.iniciarAsistente()
            estadoAsistente = inicio.estado
            _estado.update { it.copy(sugerencias = inicio.sugerencias) }

            if (preguntaInicialId != null) {
                responderPreguntaInicial(preguntaInicialId)
            }
        }
    }

    fun cambiarTexto(valor: String) {
        _estado.update { it.copy(texto = valor, error = null) }
    }

    fun enviar() {
        enviarTexto(_estado.value.texto.trim())
    }

    fun enviarSugerencia(texto: String) {
        enviarTexto(texto)
    }

    private fun enviarTexto(texto: String) {
        if (texto.isEmpty() || _estado.value.enviando) return

        if (texto.length > ValidadorContenido.MAX_TEXTO) {
            _estado.update {
                it.copy(error = "El mensaje no puede superar ${ValidadorContenido.MAX_TEXTO} caracteres")
            }
            return
        }

        _estado.update {
            it.copy(texto = "", enviando = true, error = null, sugerencias = emptyList())
        }

        viewModelScope.launch {
            try {
                val conversacionId = asegurarConversacion(texto)
                repositorio.guardarMensaje(conversacionId, AutoresMensaje.USUARIO, texto)

                val respuesta = repositorio.responderAsistente(texto, estadoAsistente)
                estadoAsistente = respuesta.estado
                repositorio.guardarMensaje(conversacionId, AutoresMensaje.BOT, respuesta.texto)

                _estado.update {
                    it.copy(enviando = false, sugerencias = respuesta.sugerencias)
                }
            } catch (error: Exception) {
                _estado.update {
                    it.copy(
                        enviando = false,
                        error = "No se pudo guardar el mensaje. Intenta de nuevo."
                    )
                }
            }
        }
    }

    private suspend fun responderPreguntaInicial(preguntaId: Long) {
        val pregunta = repositorio.obtenerPregunta(preguntaId) ?: return

        val conversacionId = asegurarConversacion(pregunta.texto)
        repositorio.guardarMensaje(conversacionId, AutoresMensaje.USUARIO, pregunta.texto)

        val respuesta = repositorio.respuestaDirecta(pregunta.id, estadoAsistente)
        estadoAsistente = respuesta.estado
        repositorio.guardarMensaje(conversacionId, AutoresMensaje.BOT, respuesta.texto)

        _estado.update { it.copy(sugerencias = respuesta.sugerencias) }
    }

    private suspend fun asegurarConversacion(primerTexto: String): Long {
        _estado.value.conversacionId?.let { return it }

        val titulo = primerTexto.take(40).ifBlank { "Conversación" }
        val conversacionId = repositorio.crear(usuarioId, titulo)
        repositorio.guardarMensaje(
            conversacionId,
            AutoresMensaje.BOT,
            AsistenteConversacional.BIENVENIDA
        )
        _estado.update { it.copy(conversacionId = conversacionId) }

        viewModelScope.launch {
            repositorio.observarMensajes(conversacionId).collect { mensajes ->
                _estado.update { it.copy(mensajes = mensajes) }
            }
        }

        return conversacionId
    }
}
```

Cambios de comportamiento:

- Ya no se crea conversación al abrir la pantalla. Se crea con el primer mensaje, incluida la pregunta inicial. Esto elimina las conversaciones vacías.
- El estado del asistente vive en el ViewModel. Si el proceso muere, vuelve a `SALUDO`; es aceptable y no requiere base de datos.
- Error de guardado controlado con `try/catch` (RNF-08).
- Límite de 500 caracteres por mensaje (RNF-08).

### 5.2 Reemplazar `ui/conversacion/BurbujaMensaje.kt`

Archivo completo:

```kotlin
package com.example.info_ciudadana.ui.conversacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.info_ciudadana.data.entidad.Mensaje
import com.example.info_ciudadana.domain.modelo.AutoresMensaje

@Composable
fun BurbujaMensaje(mensaje: Mensaje) {
    BurbujaTexto(
        texto = mensaje.texto,
        esUsuario = mensaje.autor == AutoresMensaje.USUARIO
    )
}

@Composable
fun BurbujaTexto(texto: String, esUsuario: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (esUsuario) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier.widthIn(max = 300.dp),
            colors = if (esUsuario) {
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                CardDefaults.cardColors()
            }
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
```

### 5.3 Reemplazar `ui/conversacion/PantallaConversacion.kt`

Archivo completo:

```kotlin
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.info_ciudadana.AplicacionInfoCiudadana
import com.example.info_ciudadana.domain.chat.AsistenteConversacional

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
            preguntaInicialId
        )
    }
    val estado by modelo.estado.collectAsState()
    val estadoLista = rememberLazyListState()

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
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = modelo::enviar,
                    enabled = estado.texto.isNotBlank() && !estado.enviando
                ) {
                    Text("Enviar")
                }
            }
        }
    }
}
```

---

## 6. Paso 4: rutas, navegación e Inicio

### 6.1 Reemplazar `navegacion/Rutas.kt`

```kotlin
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
}
```

### 6.2 Editar `navegacion/GrafoNavegacion.kt`

Agregar imports:

```kotlin
import androidx.navigation.NavType
import androidx.navigation.navArgument
```

Reemplazar el bloque `composable(Rutas.Inicio.ruta)` y el de `Rutas.Conversacion.ruta` por:

```kotlin
        composable(Rutas.Inicio.ruta) {
            PantallaInicio(
                alAbrirConversacion = { preguntaId ->
                    controlador.navigate(Rutas.Conversacion.crear(preguntaId))
                },
                alAbrirHistorial = { controlador.navigate(Rutas.Historial.ruta) },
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
```

No cambiar el resto del grafo.

### 6.3 Editar `ui/inicio/PantallaInicio.kt`

Tres cambios puntuales.

1. Firma: `alAbrirConversacion` pasa a recibir un `Long?`.

```kotlin
fun PantallaInicio(
    alAbrirConversacion: (Long?) -> Unit,
    alAbrirHistorial: () -> Unit,
    alCerrarSesion: () -> Unit
) {
```

2. Botón "Conversar":

```kotlin
                    Button(
                        onClick = { alAbrirConversacion(null) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Conversar")
                    }
```

3. Tarjeta de pregunta y su llamada:

```kotlin
                    items(estado.preguntas, key = { "preg-${it.pregunta.id}" }) { item ->
                        TarjetaPregunta(
                            item = item,
                            alTocar = { alAbrirConversacion(item.pregunta.id) }
                        )
                    }
```

Y la función:

```kotlin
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
```

Con esto se cumple HU-01: categoría -> preguntas -> tocar pregunta -> el asistente responde en la conversación.

---

## 7. Paso 5: borrar todo el historial (RF-09)

### 7.1 `HistorialViewModel.kt`

Guardar `usuarioId` como propiedad y agregar `borrarTodo()`. El archivo completo:

```kotlin
package com.example.info_ciudadana.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.info_ciudadana.data.entidad.Conversacion
import com.example.info_ciudadana.data.repositorio.ConversacionRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoHistorial(
    val conversaciones: List<Conversacion> = emptyList(),
    val cargando: Boolean = true
)

class HistorialViewModel(
    private val repositorio: ConversacionRepositorio,
    private val usuarioId: Long
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoHistorial())
    val estado: StateFlow<EstadoHistorial> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.observarConversaciones(usuarioId).collect { conversaciones ->
                _estado.value = EstadoHistorial(
                    conversaciones = conversaciones,
                    cargando = false
                )
            }
        }
    }

    fun eliminar(conversacion: Conversacion) {
        viewModelScope.launch {
            repositorio.eliminar(conversacion)
        }
    }

    fun borrarTodo() {
        viewModelScope.launch {
            repositorio.eliminarTodas(usuarioId)
        }
    }
}
```

### 7.2 `PantallaHistorial.kt`

Agregar en el `TopAppBar` la acción y un diálogo. Cambios exactos:

1. Nuevo estado local junto a `aEliminar`:

```kotlin
    var aEliminar by remember { mutableStateOf<Conversacion?>(null) }
    var confirmarBorrarTodo by remember { mutableStateOf(false) }
```

2. En `TopAppBar`, después de `navigationIcon`:

```kotlin
                actions = {
                    if (estado.conversaciones.isNotEmpty()) {
                        TextButton(onClick = { confirmarBorrarTodo = true }) {
                            Text("Borrar todo")
                        }
                    }
                }
```

3. Después del `AlertDialog` de eliminación individual, agregar:

```kotlin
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
```

---

## 8. Paso 6: validadores de contenido (RF-12)

### 8.1 Crear `domain/validacion/ValidadorContenido.kt`

Ruta: `app/src/main/java/com/example/info_ciudadana/domain/validacion/ValidadorContenido.kt`

```kotlin
package com.example.info_ciudadana.domain.validacion

object ValidadorContenido {

    const val MIN_PREGUNTA = 5
    const val MIN_RESPUESTA = 10
    const val MIN_PALABRAS_CLAVE = 2
    const val MAX_TEXTO = 500

    fun validarPregunta(texto: String): String? = when {
        texto.isBlank() -> "La pregunta es obligatoria"
        texto.trim().length < MIN_PREGUNTA ->
            "La pregunta debe tener al menos $MIN_PREGUNTA caracteres"
        texto.trim().length > MAX_TEXTO ->
            "La pregunta no puede superar $MAX_TEXTO caracteres"
        else -> null
    }

    fun validarRespuesta(texto: String): String? = when {
        texto.isBlank() -> "La respuesta es obligatoria"
        texto.trim().length < MIN_RESPUESTA ->
            "La respuesta debe tener al menos $MIN_RESPUESTA caracteres"
        texto.trim().length > MAX_TEXTO ->
            "La respuesta no puede superar $MAX_TEXTO caracteres"
        else -> null
    }

    fun validarPalabrasClave(texto: String): String? {
        val claves = texto.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return when {
            claves.isEmpty() -> "Las palabras clave son obligatorias"
            claves.size < MIN_PALABRAS_CLAVE ->
                "Escribe al menos $MIN_PALABRAS_CLAVE palabras clave separadas por coma"
            else -> null
        }
    }

    fun validarCategoria(nombre: String, descripcion: String): String? = when {
        nombre.isBlank() -> "El nombre de la categoría es obligatorio"
        nombre.trim().length < 3 ->
            "El nombre de la categoría debe tener al menos 3 caracteres"
        descripcion.isBlank() -> "La descripción es obligatoria"
        else -> null
    }
}
```

Este validador se usará en el hito 6 (formulario de preguntas). El límite `MAX_TEXTO` ya se usa en el chat desde el paso 5.

Nota para el hito 6: además de validar el texto, se debe comprobar duplicados consultando la base antes de insertar (pregunta por `texto` y categoría por `nombre`), porque los índices únicos están definidos en Room.

---

## 9. Paso 7: rol en Inicio y accesos (RF-02)

Este paso solo se puede completar cuando existan `PantallaAdministracion` y `PantallaConfiguracion` (hitos 6 y 7). Mientras no existan, no agregar botones para no romper la compilación.

Cuando existan, aplicar exactamente esto:

1. En `PantallaInicio.kt`, importar `Roles`:

```kotlin
import com.example.info_ciudadana.data.entidad.Roles
```

2. Agregar parámetros:

```kotlin
fun PantallaInicio(
    alAbrirConversacion: (Long?) -> Unit,
    alAbrirHistorial: () -> Unit,
    alAbrirAdministracion: () -> Unit,
    alAbrirConfiguracion: () -> Unit,
    alCerrarSesion: () -> Unit
) {
```

3. Después del `Row` de Conversar/Historial, agregar:

```kotlin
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
```

4. En `GrafoNavegacion.kt`, pasar las dos lambdas nuevas hacia las rutas correspondientes. La verificación del rol debe repetirse dentro del ViewModel de Administración (no confiar solo en ocultar el botón).

---

## 10. Pruebas manuales

Instalar sobre la app existente; no hace falta borrar datos.

### RF-03 y RF-04
1. Entrar a "Conversar". Se ve la bienvenida y chips con las 5 categorías.
2. Escribir `quiero pagar el predial`.
   - Debe responder: `¿El trámite es para una persona natural o para una empresa?`
3. Escribir `persona natural`.
   - Debe entregar la respuesta del predial y terminar con `¿Necesitas algo más?`
4. Escribir `no`.
   - Debe cerrar con `Con gusto...` y volver a mostrar categorías como chips.
5. Escribir `hola`.
   - Debe repetir la bienvenida con chips.

### RF-07 y HU-01
6. Volver a Inicio y tocar una categoría, por ejemplo "Transporte".
7. Tocar una pregunta, por ejemplo "¿Cómo recargo mi tarjeta TuLlave?".
8. Debe abrir la conversación con la pregunta del usuario y la respuesta del asistente, sin pedir seguimiento.

### RF-04 con chips
9. Tocar el chip "Transporte": debe listar las preguntas de esa categoría como chips.
10. Tocar el chip de una pregunta: debe responderla directamente.

### RF-09
11. Ir a Historial. Debe existir el botón "Borrar todo".
12. Confirmar. La lista queda vacía y no deben quedar conversaciones ni mensajes (al volver a Inicio y entrar de nuevo, el historial sigue vacío).

### Conversaciones vacías
13. Entrar a "Conversar" y salir con "Volver" sin escribir nada.
14. Historial: no debe aparecer ninguna conversación nueva.

### RF-12 y RNF-08
15. Escribir un mensaje de más de 500 caracteres: debe mostrarse el error y no enviarse.
16. Escribir solo espacios: el botón Enviar permanece deshabilitado.
17. Repetir el flujo normal: los mensajes se siguen guardando.

### Regresión
18. Login, registro, cierre de sesión y detalle de historial deben seguir funcionando.
19. Abrir una conversación del historial: solo lectura, con burbujas correctas.
20. Eliminar una conversación individual desde el historial y desde el detalle.

## 11. Criterios de aceptación

- `./gradlew :app:compileDebugKotlin` (o la compilación de Android Studio) termina sin errores.
- Ninguna conversación se crea sin al menos un mensaje del usuario.
- Toda respuesta del asistente termina la etapa con `¿Necesitas algo más?` salvo el cierre.
- Tocar una pregunta en Inicio abre el chat con la respuesta ya dada.
- El historial se puede borrar completo y por conversación.
- Los errores de entrada se muestran en pantalla; la app no se cierra.
- No se agregaron dependencias ni se cambió la versión de la base de datos.

## 12. Riesgos y decisiones ya tomadas

- **Estado del asistente en memoria:** si Android mata el proceso, la conversación visible se conserva (está en Room) pero la etapa vuelve a `SALUDO`. No se resuelve en este plan.
- **Sugerencias no persistidas:** los chips se recalculan según la etapa actual; al reabrir una conversación antigua no aparecen. Es correcto porque el detalle es de solo lectura.
- **Seguimiento por nombre de categoría:** si se renombra una categoría en la semilla, cae al texto genérico. No rompe.
- **Sin migración de base:** no se tocaron entidades ni versiones; no hay riesgo de pérdida de datos.
- **Duplicados en administración:** se validan en el hito 6 con consultas a Room, no con `try/catch` de la excepción de índice único.
