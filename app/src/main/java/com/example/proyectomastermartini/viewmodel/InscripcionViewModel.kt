package com.example.proyectomastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.proyectomastermartini.MasterMartiniApp
import com.example.proyectomastermartini.model.servidor.InscripcionFormState
import com.example.proyectomastermartini.repository.ContenidoServidorRepository
import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.util.toMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formulario validado para inscribirse en un curso del microservicio de cursos. */
class InscripcionViewModel(private val repository: ContenidoServidorRepository) : ViewModel() {

    private val _state = MutableStateFlow(InscripcionFormState())
    val state: StateFlow<InscripcionFormState> = _state.asStateFlow()

    /** Rellena los datos del usuario con sesión, solo si el formulario está vacío. */
    fun precargar(nombre: String, email: String) = _state.update {
        if (it.nombre.isEmpty() && it.email.isEmpty()) it.copy(nombre = nombre, email = email) else it
    }

    fun onNombre(v: String) = _state.update { it.copy(nombre = v, nombreError = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v.trim(), emailError = null) }
    fun cerrarMensajes() = _state.update { it.copy(exito = null, error = null) }

    fun inscribir(cursoRemoteId: Long, tituloCurso: String) {
        val s = _state.value
        val validado = s.copy(nombreError = Validators.name(s.nombre), emailError = Validators.email(s.email))
        _state.value = validado
        if (validado.nombreError != null || validado.emailError != null) return

        _state.value = validado.copy(enviando = true, error = null)
        viewModelScope.launch {
            val resultado = repository.inscribir(cursoRemoteId, s.nombre, s.email)
            _state.update { actual ->
                resultado.fold(
                    onSuccess = { actual.copy(enviando = false, exito = "Quedaste inscrito en «$tituloCurso». Te escribiremos a ${it.email}.") },
                    onFailure = { actual.copy(enviando = false, error = it.toMensajeUsuario()) }
                )
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MasterMartiniApp
                InscripcionViewModel(app.contenidoServidorRepository)
            }
        }
    }
}
