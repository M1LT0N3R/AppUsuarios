package com.m1lt0n3r.appusuarios.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RojoVivo = Color(0xFFFF2E3B)
val RojoSuave = Color(0xFFFF6B74)
val NegroProfundo = Color(0xFF0B0B0D)
val NegroCard = Color(0xFF16161A)
val NegroElevado = Color(0xFF1F1F25)
val BordeSutil = Color(0xFF2E2E36)
val TextoBlanco = Color(0xFFFAFAFC)
val TextoGris = Color(0xFFB0B0BA)

private val EsquemaRojoNegroLimpio = darkColorScheme(
    primary = RojoVivo,
    onPrimary = Color.White,
    primaryContainer = RojoVivo,
    onPrimaryContainer = Color.White,
    secondary = RojoSuave,
    onSecondary = Color.Black,
    background = NegroProfundo,
    onBackground = TextoBlanco,
    surface = NegroCard,
    onSurface = TextoBlanco,
    surfaceVariant = NegroElevado,
    onSurfaceVariant = TextoGris,
    outline = BordeSutil,
    error = Color(0xFFFF4D5A),
    onError = Color.White
)

@Composable
fun AppUsuariosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaRojoNegroLimpio,
        content = content
    )
}