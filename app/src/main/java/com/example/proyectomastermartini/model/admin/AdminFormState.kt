package com.example.proyectomastermartini.model.admin

import com.example.proyectomastermartini.model.content.ContentType

/*
 * Modelo del formulario del modo administrador.
 * (Este archivo partió como el borrador "AppRecipe"; ahora agrupa el estado del
 * formulario para añadir recetas, videos y cursos al catálogo.)
 */

/** Opciones fijas que usa el formulario del administrador. */
object AdminOptions {
    val difficulties = listOf("Fácil", "Media", "Difícil")
    val levels = listOf("Nivel inicial", "Nivel intermedio", "Nivel avanzado")
    val modalities = listOf("Presencial", "Online", "Híbrido")
}

/** Errores de validación del formulario: null significa "campo válido". */
data class AdminFormErrors(
    val title: String? = null,
    val category: String? = null,
    val description: String? = null,
    val image: String? = null,
    // Receta
    val difficulty: String? = null,
    val minutes: String? = null,
    val servings: String? = null,
    val ingredients: String? = null,
    val steps: String? = null,
    // Video
    val videoUrl: String? = null,
    // Curso
    val level: String? = null,
    val seats: String? = null,
    val modalities: String? = null,
    val lessons: String? = null
) {
    fun hasErrors(): Boolean = listOf(
        title, category, description, image, difficulty, minutes, servings,
        ingredients, steps, videoUrl, level, seats, modalities, lessons
    ).any { it != null }
}

/**
 * Estado del formulario. Los números se guardan como texto (tal como los escribe
 * el usuario) y se validan antes de convertirlos.
 */
data class AdminFormState(
    val type: ContentType = ContentType.Recipe,
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val imageName: String = "",
    // Receta
    val difficulty: String = "",
    val minutes: String = "",
    val servings: String = "",
    /** Un ingrediente por línea con el formato "Ingrediente: cantidad". */
    val ingredients: String = "",
    /** Un paso por línea. */
    val steps: String = "",
    // Video
    val videoUrl: String = "",
    // Curso
    val level: String = "",
    val seats: String = "",
    val modalities: Set<String> = emptySet(),
    val lessonIds: Set<String> = emptySet(),
    // Estado de la pantalla
    val errors: AdminFormErrors = AdminFormErrors(),
    val saving: Boolean = false,
    /** Título del último contenido guardado (para mostrar el diálogo de éxito). */
    val savedTitle: String? = null,
    /** Texto del diálogo de éxito (dónde quedó guardado). */
    val savedMessage: String = "",
    /** Id del contenido que se está editando ("admin-5"); null = se está creando uno nuevo. */
    val editingId: String? = null,
    /** Aviso breve para el snackbar (error del servidor, sin conexión, contenido eliminado). */
    val notice: String? = null
)
