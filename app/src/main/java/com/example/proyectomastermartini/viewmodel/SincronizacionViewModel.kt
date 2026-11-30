package com.example.proyectomastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectomastermartini.MasterMartiniApp
import com.example.proyectomastermartini.model.servidor.EstadoServidor
import com.example.proyectomastermartini.repository.ContenidoServidorRepository
import com.example.proyectomastermartini.util.toMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Sincroniza recetas y cursos con los microservicios al abrir la app y cuando el usuario lo pide.
 * Si el servidor no responde, la app sigue mostrando lo guardado en Room.
 */
class SincronizacionViewModel(private val repository: ContenidoServidorRepository) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoServidor>(EstadoServidor.Sincronizando)
    val estado: StateFlow<EstadoServidor> = _estado.asStateFlow()

    init {
        sincronizar()
    }

    fun sincronizar() {
        _estado.value = EstadoServidor.Sincronizando
        viewModelScope.launch {
            _estado.value = repository.sincronizar().fold(
                onSuccess = { EstadoServidor.Conectado(it) },
                onFailure = { error ->
                    // Sin red se explica que se usan los datos guardados; otros errores muestran el mensaje del servidor.
                    if (error is IOException) EstadoServidor.SinConexion(MENSAJE_SIN_CONEXION)
                    else EstadoServidor.SinConexion(error.toMensajeUsuario())
                }
            )
        }
    }

    companion object {
        const val MENSAJE_SIN_CONEXION = "No hay conexión con el servidor: se muestran los datos guardados en el teléfono."

        /** Crea el ViewModel con el repositorio del contenedor de la app (MasterMartiniApp). */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MasterMartiniApp
                SincronizacionViewModel(app.contenidoServidorRepository)
            }
        }
    }
}
