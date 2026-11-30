package com.example.proyectomastermartini.ui.screens.api

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.model.api.RecetasApiUiState
import com.example.proyectomastermartini.ui.components.AppTopBar
import com.example.proyectomastermartini.ui.components.EmptyState
import com.example.proyectomastermartini.ui.components.SectionHeader
import com.example.proyectomastermartini.ui.theme.MasterMartiniTheme
import com.example.proyectomastermartini.viewmodel.RecetasApiViewModel

/** Pantalla conectada al ViewModel: lista de postres obtenidos de TheMealDB. */
@Composable
fun RecetasApiScreen(
    viewModel: RecetasApiViewModel,
    onOpenReceta: (RecetaApi) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    RecetasApiContent(state = state, onRetry = viewModel::cargar, onOpenReceta = onOpenReceta, onBack = onBack)
}

/** Contenido sin estado propio (se puede previsualizar y probar con un estado fijo). */
@Composable
fun RecetasApiContent(
    state: RecetasApiUiState,
    onRetry: () -> Unit,
    onOpenReceta: (RecetaApi) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Postres del mundo", onBack = onBack)
        // Animación suave al pasar de cargando → lista / error
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "estadoRecetasApi"
        ) { s ->
            when (s) {
                RecetasApiUiState.Cargando -> CargandoBox()
                is RecetasApiUiState.Error -> ErrorConReintento(s.mensaje, onRetry)
                is RecetasApiUiState.Exito ->
                    if (s.recetas.isEmpty()) {
                        EmptyState(
                            icon = Icons.Filled.SearchOff,
                            title = "Sin recetas",
                            message = "La API no devolvió postres por ahora."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                SectionHeader(
                                    "Recetas internacionales",
                                    subtitle = "${s.recetas.size} postres desde TheMealDB"
                                )
                            }
                            items(s.recetas, key = { it.id }) { receta ->
                                RecetaApiCard(receta, onClick = { onOpenReceta(receta) })
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun RecetaApiCard(receta: RecetaApi, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = receta.imagenUrl,
                contentDescription = receta.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                receta.nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** Indicador de carga centrado (lo comparten la lista y el detalle). */
@Composable
internal fun CargandoBox() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Mensaje de error con botón "Reintentar" (por ejemplo, sin internet). */
@Composable
internal fun ErrorConReintento(mensaje: String, onRetry: () -> Unit) {
    EmptyState(
        icon = Icons.Filled.CloudOff,
        title = "No pudimos cargar las recetas",
        message = mensaje,
        action = { Button(onClick = onRetry) { Text("Reintentar") } }
    )
}

@Preview(showBackground = true)
@Composable
fun RecetasApiContentPreview() {
    MasterMartiniTheme {
        RecetasApiContent(
            state = RecetasApiUiState.Exito(
                listOf(RecetaApi("1", "Apple Frangipan Tart", ""), RecetaApi("2", "Bakewell tart", ""))
            ),
            onRetry = {}, onOpenReceta = {}, onBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RecetasApiErrorPreview() {
    MasterMartiniTheme {
        RecetasApiContent(
            state = RecetasApiUiState.Error("Sin conexión a internet. Revisa tu red e inténtalo de nuevo."),
            onRetry = {}, onOpenReceta = {}, onBack = {}
        )
    }
}
