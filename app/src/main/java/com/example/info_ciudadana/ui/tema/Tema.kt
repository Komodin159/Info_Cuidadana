package com.example.info_ciudadana.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val AzulInstitucional = Color(0xFF0B4F8A)
private val AzulClaro = Color(0xFFE3EEF8)
private val AmarilloBogota = Color(0xFFF2C230)
private val TextoOscuro = Color(0xFF1B1B1F)

private val EsquemaClaro = lightColorScheme(
    primary = AzulInstitucional,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = TextoOscuro,
    secondary = AmarilloBogota,
    onSecondary = TextoOscuro
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF9CCBF5),
    onPrimary = Color(0xFF00325A),
    secondary = AmarilloBogota,
    onSecondary = TextoOscuro
)

@Composable
fun TemaInfoCiudadana(
    oscuro: Boolean = isSystemInDarkTheme(),
    escalaTexto: Float = 1f,
    contenido: @Composable () -> Unit
) {
    val densidad = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = densidad.density * escalaTexto,
            fontScale = densidad.fontScale
        )
    ) {
        MaterialTheme(
            colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
            content = contenido
        )
    }
}
