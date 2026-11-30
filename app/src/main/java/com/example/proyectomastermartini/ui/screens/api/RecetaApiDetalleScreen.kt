package com.example.proyectomastermartini.ui.screens.api

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.proyectomastermartini.data.model.RecetaApiDetalle
import com.example.proyectomastermartini.model.api.RecetaDetalleUiState
import com.example.proyectomastermartini.ui.components.AppTopBar
import com.example.proyectomastermartini.ui.components.SectionHeader
import com.example.proyectomastermartini.ui.theme.MasterMartiniTheme
import com.example.proyectomastermartini.viewmodel.RecetasApiViewModel

/** Detalle de una receta de la API (endpoint lookup.php). */
@Composable
fun RecetaApiDetalleScreen(
    id: String,
    viewModel: RecetasApiViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    val state by viewModel.detalleState.collectAsState()
    RecetaApiDetalleContent(state = state, onRetry = { viewModel.cargarDetalle(id) }, onBack = onBack)
}

@Composable
fun RecetaApiDetalleContent(
    state: RecetaDetalleUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar((state as? RecetaDetalleUiState.Exito)?.receta?.nombre ?: "Receta", onBack = onBack)
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "estadoDetalleApi"
        ) { s ->
            when (s) {
                RecetaDetalleUiState.Cargando -> CargandoBox()
                is RecetaDetalleUiState.Error -> ErrorConReintento(s.mensaje, onRetry)
                is RecetaDetalleUiState.Exito -> DetalleReceta(s.receta)
            }
        }
    }
}

@Composable
private fun DetalleReceta(receta: RecetaApiDetalle) {
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AsyncImage(
                model = receta.imagenUrl,
                contentDescription = receta.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(MaterialTheme.shapes.medium)
            )
        }
        if (receta.origen.isNotBlank()) {
            item { AssistChip(onClick = {}, label = { Text("Cocina: ${receta.origen}") }) }
        }
        item { SectionHeader("Ingredientes") }
        items(receta.ingredientes) { ingrediente ->
            Text("• $ingrediente", style = MaterialTheme.typography.bodyLarge)
        }
        item { SectionHeader("Preparación") }
        item { Text(receta.instrucciones, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Preview(showBackground = true)
@Composable
fun RecetaApiDetallePreview() {
    MasterMartiniTheme {
        RecetaApiDetalleContent(
            state = RecetaDetalleUiState.Exito(
                RecetaApiDetalle(
                    id = "1", nombre = "Bakewell tart", imagenUrl = "", origen = "British",
                    instrucciones = "Preheat the oven...", ingredientes = listOf("175g Plain Flour", "75g Butter")
                )
            ),
            onRetry = {}, onBack = {}
        )
    }
}
