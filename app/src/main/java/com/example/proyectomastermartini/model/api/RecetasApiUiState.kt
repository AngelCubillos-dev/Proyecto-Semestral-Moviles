package com.example.proyectomastermartini.model.api

import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.data.model.RecetaApiDetalle

/** Estado de la lista de postres que se obtiene de la API (lo expone RecetasApiViewModel). */
sealed class RecetasApiUiState {
    data object Cargando : RecetasApiUiState()
    data class Exito(val recetas: List<RecetaApi>) : RecetasApiUiState()
    data class Error(val mensaje: String) : RecetasApiUiState()
}

/** Estado del detalle de una receta de la API. */
sealed class RecetaDetalleUiState {
    data object Cargando : RecetaDetalleUiState()
    data class Exito(val receta: RecetaApiDetalle) : RecetaDetalleUiState()
    data class Error(val mensaje: String) : RecetaDetalleUiState()
}
