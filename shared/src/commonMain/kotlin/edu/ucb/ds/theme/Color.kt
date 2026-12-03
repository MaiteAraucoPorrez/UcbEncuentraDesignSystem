package edu.ucb.ds.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Token de colores del Design System. Base de la guía de clase (Primary, Secondary, Background, Error)
 * extendida con los roles que usa el Figma de UCB Encuentra.
 */
@Immutable
data class DsColors(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceContainer: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val success: Color,
    val warning: Color,
    val neutral: Color
)

/**
 * Paleta "moderna" (estilo 2026): azul UCB más vivo, fondos claros casi blancos, tarjetas blancas con sombra suave y
 * bordes muy tenues. El azul marino del Figma (#002341) queda como [primaryDark] para el degradado de los headers.
 */
val LightDsColors = DsColors(
    primary = Color(0xFF1E4DB7),          // botones, FAB, íconos activos
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFDCE6FF),        // pastilla seleccionada del bottom nav, chips seleccionados
    onSecondary = Color(0xFF1E4DB7),      // ícono y texto sobre la pastilla
    tertiary = Color(0xFF2563EB),         // links ("Ver todos", "Contacta a Sistemas UCB")
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F6FB),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),          // tarjetas, inputs, barra inferior
    onSurface = Color(0xFF111827),        // texto principal
    surfaceContainer = Color(0xFFEEF2FA), // tarjetas "Filled" (Home, Matching), tiles
    surfaceVariant = Color(0xFFE8EDF6),   // fondo de íconos y miniaturas
    onSurfaceVariant = Color(0xFF4B5563), // texto secundario, labels del bottom nav
    outline = Color(0xFF8A93A3),          // placeholder, fechas
    outlineVariant = Color(0xFFE1E6EF),   // bordes de inputs y tarjetas, divisores
    error = Color(0xFFEF4444),            // "Por vencer", punto de alerta
    onError = Color(0xFFFFFFFF),
    success = Color(0xFF16A34A),          // score >= 80
    warning = Color(0xFFF59E0B),          // score 50-79
    neutral = Color(0xFF8A93A3)           // score < 50
)

/** Modo oscuro (propuesta): fondos grafito y el mismo azul, más claro para que contraste. */
val DarkDsColors = DsColors(
    primary = Color(0xFF8FB2FF),
    onPrimary = Color(0xFF0B1B3F),
    secondary = Color(0xFF243B6B),
    onSecondary = Color(0xFFDCE6FF),
    tertiary = Color(0xFF9DBBFF),
    onTertiary = Color(0xFF0B1B3F),
    background = Color(0xFF0F1115),
    onBackground = Color(0xFFE5E7EB),
    surface = Color(0xFF181B21),
    onSurface = Color(0xFFE5E7EB),
    surfaceContainer = Color(0xFF20242C),
    surfaceVariant = Color(0xFF2A2F38),
    onSurfaceVariant = Color(0xFFB4BCC8),
    outline = Color(0xFF7C8594),
    outlineVariant = Color(0xFF2E333C),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    neutral = Color(0xFF7C8594)
)

/** Azul marino de la marca UCB: inicio del degradado de los headers (en oscuro, un azul muy profundo). */
val DsColors.primaryDark: Color
    get() = if (background.luminanceApprox() < 0.5f) Color(0xFF0B1B3F) else Color(0xFF0A2463)

private fun Color.luminanceApprox(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** Color del score de coincidencia: verde >= 80, naranja 50-79, gris < 50. */
fun DsColors.scoreColor(score: Int): Color = when {
    score >= 80 -> success
    score >= 50 -> warning
    else -> neutral
}
