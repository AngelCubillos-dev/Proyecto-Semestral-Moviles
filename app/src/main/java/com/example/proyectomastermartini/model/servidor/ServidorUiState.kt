package com.example.proyectomastermartini.model.servidor

/** Estado de la conexión con los microservicios (lo expone SincronizacionViewModel). */
sealed class EstadoServidor {
    data object Sincronizando : EstadoServidor()
    /** Datos al día con el servidor; [elementos] = recetas + cursos recibidos. */
    data class Conectado(val elementos: Int) : EstadoServidor()
    /** No se pudo conectar: la app muestra lo guardado en Room. */
    data class SinConexion(val mensaje: String) : EstadoServidor()
}

/** Resultado de guardar una receta o curso desde el modo administrador. */
sealed class ResultadoGuardado {
    /** Se guardó en el microservicio y en la copia local. */
    data object EnServidor : ResultadoGuardado()
    /** Se guardó solo en el teléfono (videos, o recetas/cursos creados sin conexión). */
    data class EnTelefono(val mensaje: String) : ResultadoGuardado()
    /** El servidor lo rechazó o no se pudo editar/borrar sin conexión: no se guardó nada. */
    data class Error(val mensaje: String) : ResultadoGuardado()
}

/** Formulario de inscripción a un curso del servidor. */
data class InscripcionFormState(
    val nombre: String = "",
    val email: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val enviando: Boolean = false,
    /** Mensaje de éxito para el diálogo (null = no mostrar). */
    val exito: String? = null,
    /** Error del servidor o de red (null = sin error). */
    val error: String? = null
)
