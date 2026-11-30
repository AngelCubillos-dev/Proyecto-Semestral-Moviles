package com.example.proyectomastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomastermartini.repository.RecetasApiRepository
import com.example.proyectomastermartini.model.api.RecetaDetalleUiState
import com.example.proyectomastermartini.model.api.RecetasApiUiState
import com.example.proyectomastermartini.util.toMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MVVM para las recetas de la API: la pantalla observa los StateFlow y llama a [cargar]
 * (también desde el botón "Reintentar") o a [cargarDetalle].
 */
class RecetasApiViewModel(
    private val repository: RecetasApiRepository = RecetasApiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecetasApiUiState>(RecetasApiUiState.Cargando)
    val uiState: StateFlow<RecetasApiUiState> = _uiState.asStateFlow()

    private val _detalleState = MutableStateFlow<RecetaDetalleUiState>(RecetaDetalleUiState.Cargando)
    val detalleState: StateFlow<RecetaDetalleUiState> = _detalleState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.value = RecetasApiUiState.Cargando
        viewModelScope.launch {
            _uiState.value = repository.obtenerPostres().fold(
                onSuccess = { RecetasApiUiState.Exito(it) },
                onFailure = { RecetasApiUiState.Error(it.toMensajeUsuario()) }
            )
        }
    }

    fun cargarDetalle(id: String) {
        _detalleState.value = RecetaDetalleUiState.Cargando
        viewModelScope.launch {
            _detalleState.value = repository.obtenerDetalle(id).fold(
                onSuccess = { RecetaDetalleUiState.Exito(it) },
                onFailure = { RecetaDetalleUiState.Error(it.toMensajeUsuario()) }
            )
        }
    }
}
