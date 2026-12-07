package com.yourapp.examples

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourapp.ui.components.isGlassSupported
import com.yourapp.ui.icons.AppIcons

/**
 * Reusable Settings / Personalization toggle card for opting into Liquid Glass.
 * Automatically disables on Android < 12 (API < 31) with an explanatory caption.
 *
 * Persist the boolean flag in Jetpack DataStore (`LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")`)
 * defaulting to `false` so low-end devices start with the zero-overhead FloatingBottomBar.
 */
@Composable
fun LiquidGlassSettingsCard(
    liquidGlassEnabled: Boolean,
    onToggleLiquidGlass: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassSupported = remember { isGlassSupported() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = AppIcons.LiquidGlass,
                contentDescription = null,
                tint = if (glassSupported) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                modifier = Modifier.size(24.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Barra Liquid Glass",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (glassSupported) {
                        "Efecto cristal estilo iOS en la barra inferior. Desactívalo si notas poca fluidez."
                    } else {
                        "Requiere Android 12 o superior."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = liquidGlassEnabled && glassSupported,
                onCheckedChange = onToggleLiquidGlass,
                enabled = glassSupported,
            )
        }
    }
}
