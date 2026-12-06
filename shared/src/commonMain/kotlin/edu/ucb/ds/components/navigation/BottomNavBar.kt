package edu.ucb.ds.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import edu.ucb.ds.icons.DsIcons
import edu.ucb.ds.theme.UcbEncuentraTheme

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
    /** Contador rojo sobre el ícono (p. ej. alertas sin leer). 0 = sin badge; más de 9 se muestra "9+". */
    val badgeCount: Int = 0,
    /** Descripción del contador para lectores de pantalla, ya traducida por la app (i18n). */
    val badgeDescription: String = "$badgeCount sin leer"
)

/** Botón redondo central (FAB "+" para Reportar en la barra del estudiante). */
data class BottomNavCenterAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit
)

/**
 * Barra inferior del Figma. Con [centerAction] el FAB va al medio de los ítems (estudiante: 2 + FAB + 2);
 * sin él, solo ítems (staff: Panel, Inventario, Reclamos, Alertas, Perfil).
 */
@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    modifier: Modifier = Modifier,
    centerAction: BottomNavCenterAction? = null
) {
    // Estilo moderno: barra flotante blanca con esquinas redondeadas y sombra suave, separada del borde.
    val shape = RoundedCornerShape(28.dp)
    val half = items.size / 2
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = UcbEncuentraTheme.spacing.itemGap, vertical = UcbEncuentraTheme.spacing.medium)
            // clip = false: sin esto la sombra recorta el FAB "+" que sobresale por arriba de la barra.
            .shadow(
                elevation = 14.dp,
                shape = shape,
                clip = false,
                spotColor = UcbEncuentraTheme.colors.primary.copy(alpha = 0.25f)
            )

            .background(UcbEncuentraTheme.colors.surface, shape)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT)
                .padding(horizontal = UcbEncuentraTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Cada pestaña mide lo que su texto: así "Inventario" entra en una línea con 5 pestañas.
            items.forEachIndexed { index, item ->
                if (centerAction != null && index == half) CenterButton(centerAction)
                NavItem(item)
            }
        }
    }
}

@Composable
private fun NavItem(item: BottomNavItem) {
    val c = UcbEncuentraTheme.colors
    val contentColor = if (item.selected) c.onSecondary else c.onSurfaceVariant
    Box(contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .clip(UcbEncuentraTheme.shapes.pill)
                .then(if (item.selected) Modifier.background(c.secondary) else Modifier)
                .clickable(onClick = item.onClick)
                .semantics {
                    selected = item.selected
                    role = Role.Tab
                }
                .padding(horizontal = UcbEncuentraTheme.spacing.itemGap, vertical = UcbEncuentraTheme.spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UcbEncuentraTheme.spacing.small)
        ) {
            if (item.badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = c.error,
                            contentColor = c.onError,
                            modifier = Modifier.semantics { contentDescription = item.badgeDescription }
                        ) {
                            Text(if (item.badgeCount > MAX_BADGE) "$MAX_BADGE+" else item.badgeCount.toString())
                        }
                    }
                ) {
                    Icon(item.icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
                }
            } else {
                Icon(item.icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
            }
            Text(
                text = item.label,
                color = contentColor,
                style = UcbEncuentraTheme.typography.label,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CenterButton(action: BottomNavCenterAction) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .offset(y = -FAB_RAISE)
                .size(FAB_SIZE)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .background(UcbEncuentraTheme.colors.primary, CircleShape)
                .clickable(onClick = action.onClick)
                .semantics {
                    contentDescription = action.contentDescription
                    role = Role.Button
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(action.icon, contentDescription = null, tint = UcbEncuentraTheme.colors.onPrimary)
        }
    }
}

private val BAR_HEIGHT = 84.dp
private val FAB_SIZE = 56.dp
private val FAB_RAISE = 24.dp
private const val MAX_BADGE = 9

@Preview
@Composable
private fun BottomNavBarPreview() {
    UcbEncuentraTheme {
        Column(verticalArrangement = Arrangement.spacedBy(32.dp), modifier = Modifier.padding(top = 32.dp)) {
            BottomNavBar(
                items = listOf(
                    BottomNavItem("Inicio", DsIcons.Inbox, selected = true, onClick = {}),
                    BottomNavItem("Buscar", DsIcons.Location, selected = false, onClick = {}),
                    BottomNavItem("Alertas", DsIcons.Error, selected = false, onClick = {}, badgeCount = 3),
                    BottomNavItem("Perfil", DsIcons.Check, selected = false, onClick = {})
                ),
                centerAction = BottomNavCenterAction(DsIcons.Add, "Reportar", onClick = {})
            )
            BottomNavBar(
                items = listOf("Panel", "Inventario", "Reclamos", "Alertas", "Perfil").mapIndexed { i, label ->
                    BottomNavItem(label, DsIcons.Inbox, selected = i == 0, onClick = {})
                }
            )
        }
    }
}
