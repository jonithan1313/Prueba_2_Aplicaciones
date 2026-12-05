package cl.esucar.tutorvirtual.ui.stages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Aviso del estado de sincronización: cargando, actualizado o error con botón Reintentar. */
@Composable
fun SyncBanner(state: SyncState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val isError = state is SyncState.Error
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(
            containerColor = if (isError) colors.errorContainer else colors.secondaryContainer,
            contentColor = if (isError) colors.onErrorContainer else colors.onSecondaryContainer
        )
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                SyncState.Loading -> {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Actualizando contenido desde el servidor…", Modifier.weight(1f))
                }
                SyncState.Success ->
                    Text("Contenido actualizado desde el servidor.", Modifier.weight(1f))
                is SyncState.Error -> {
                    Text(state.message + " Se muestra el contenido guardado.", Modifier.weight(1f))
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                }
            }
        }
    }
}