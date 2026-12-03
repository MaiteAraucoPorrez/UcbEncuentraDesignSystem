package edu.ucb.ds.components.header

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import edu.ucb.ds.components.label.AppBody
import edu.ucb.ds.components.label.AppTitle
import edu.ucb.ds.components.progress.StepProgressBar
import edu.ucb.ds.icons.DsIcons
import edu.ucb.ds.theme.UcbEncuentraTheme
import edu.ucb.ds.theme.primaryDark
import androidx.compose.ui.draw.shadow


/**
 * Máscara del header del Figma: elipse con centro arriba al medio (radios = ancho x alto),
 * opaca hasta el 85 % y transparente en el borde. Da la "curva" que se desvanece abajo.
 */
fun Modifier.headerWaveMask(): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val w = size.width
        // Gradiente circular de radio = ancho, aplastado verticalmente hasta el alto → elipse.
        scale(scaleX = 1f, scaleY = size.height / w, pivot = Offset(w / 2f, 0f)) {
            drawRect(
                brush = Brush.radialGradient(
                    WAVE_SOLID_UNTIL to Color.Black,
                    1f to Color.Transparent,
                    center = Offset(w / 2f, 0f),
                    radius = w
                ),
                size = androidx.compose.ui.geometry.Size(w, w),
                blendMode = BlendMode.DstIn
            )
        }
    }

private const val WAVE_SOLID_UNTIL = 0.85f
private val HEADER_BOTTOM_RADIUS = 32.dp

/** El header siempre es oscuro (degradado azul): texto e íconos blancos en tema claro y oscuro. */
val HeaderContent = Color.White

/** Fin del degradado: el azul primario en claro; en oscuro, un azul profundo (el primario claro no contrasta). */
private val edu.ucb.ds.theme.DsColors.headerEnd: Color
    get() = if (0.2126f * background.red + 0.7152f * background.green + 0.0722f * background.blue < 0.5f) secondary else primary

/**
 * Estilo moderno: degradado diagonal del azul marino UCB al azul primario + dos círculos translúcidos de adorno.
 * Reemplaza a la onda que se desvanecía (se veía "antigua" y opacaba el contenido de abajo).
 */
fun Modifier.headerGradient(dark: Color, primary: Color): Modifier = this
    .background(Brush.linearGradient(listOf(dark, primary), start = Offset.Zero, end = Offset.Infinite))
    .drawWithContent {
        val w = size.width
        drawCircle(Color.White.copy(alpha = 0.07f), radius = w * 0.42f, center = Offset(w * 0.98f, size.height * 0.05f))
        drawCircle(Color.White.copy(alpha = 0.05f), radius = w * 0.22f, center = Offset(w * 0.08f, size.height * 1.05f))
        drawContent()
    }

/** Fondo azul (degradado) con esquinas inferiores redondeadas para contenido libre (header alto del Login). */
@Composable
fun CurvedHeaderContainer(
    modifier: Modifier = Modifier,
    minHeight: Dp = 120.dp,
    roundedBottom: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = if (roundedBottom) {
        RoundedCornerShape(bottomStart = HEADER_BOTTOM_RADIUS, bottomEnd = HEADER_BOTTOM_RADIUS)
    } else {
        RoundedCornerShape(0.dp)
    }
    val colors = UcbEncuentraTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp, shape = shape, spotColor = colors.primary.copy(alpha = 0.35f))
            .clip(shape)
            .headerGradient(colors.primaryDark, colors.headerEnd)
            .windowInsetsPadding(WindowInsets.statusBars)
            // La altura del Figma (120 / 280) es SIN la barra de estado: se mide después de su espacio,
            // así el contenido no cae en la zona donde la onda se desvanece.
            .heightIn(min = minHeight)
            .padding(horizontal = UcbEncuentraTheme.spacing.screenPadding),
        content = content
    )
}

/**
 * Header azul con curva (120 de alto): botón izquierdo (menú o atrás), título, subtítulo y acciones (luna).
 * [bottomContent] va debajo de la fila del título, por ejemplo la StepProgressBar del wizard.
 */
@Composable
fun CurvedHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: ImageVector? = null,
    navigationContentDescription: String? = null,
    onNavigationClick: () -> Unit = {},
    centerTitle: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable () -> Unit)? = null
) {
    val onHeader = HeaderContent
    CurvedHeaderContainer(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
            contentAlignment = Alignment.Center
        ) {
            val titleBlock: @Composable (Modifier) -> Unit = { titleModifier ->
                Column(
                    modifier = titleModifier,
                    horizontalAlignment = if (centerTitle) Alignment.CenterHorizontally else Alignment.Start
                ) {
                    AppTitle(text = title, color = onHeader, textAlign = if (centerTitle) TextAlign.Center else null)
                    if (subtitle != null) {
                        AppBody(text = subtitle, color = onHeader.copy(alpha = SUBTITLE_ALPHA))
                    }
                }
            }
            // Centrado: el título ocupa todo el ancho, así no se corre aunque solo haya botón a un lado.
            if (centerTitle) titleBlock(Modifier.fillMaxWidth().padding(horizontal = 48.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(UcbEncuentraTheme.spacing.medium)
            ) {
                if (navigationIcon != null) {
                    IconButton(onClick = onNavigationClick) {
                        Icon(navigationIcon, contentDescription = navigationContentDescription, tint = onHeader)
                    }
                }
                if (centerTitle) Spacer(Modifier.weight(1f)) else titleBlock(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, content = actions)
            }
        }
        if (bottomContent != null) {
            Box(Modifier.padding(bottom = UcbEncuentraTheme.spacing.large)) { bottomContent() }
        }
    }
}

/** Botón de acción blanco para el header (luna, perfil…). */
@Composable
fun HeaderAction(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = contentDescription, tint = HeaderContent)
    }
}

private const val SUBTITLE_ALPHA = 0.7f

@Preview
@Composable
private fun CurvedHeaderPreview() {
    UcbEncuentraTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            CurvedHeader(
                title = "¡Hola, Mateo!",
                subtitle = "Ingeniería • Sede La Paz",
                navigationIcon = DsIcons.Menu,
                actions = { HeaderAction(DsIcons.DarkMode, "Modo oscuro", onClick = {}) }
            )
            CurvedHeader(
                title = "Reportar objeto",
                navigationIcon = DsIcons.ArrowBack,
                centerTitle = true,
                bottomContent = { StepProgressBar(1, 4, stepName = "Categoría", onDark = true) }
            )
        }
    }
}
