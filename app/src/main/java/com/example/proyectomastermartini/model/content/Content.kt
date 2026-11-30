package com.example.proyectomastermartini.model.content

import androidx.annotation.DrawableRes

enum class ContentType(val label: String, val badge: String) {
    Recipe("Recetas", "RECETA"),
    Video("Videos", "VIDEO TÉCNICO"),
    Course("Cursos", "CURSO")
}

data class ContentItem(
    val id: String,
    val type: ContentType,
    val category: String,
    val title: String,
    val description: String,
    val meta: String,
    @DrawableRes val imageRes: Int,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val lessonIds: List<String> = emptyList(),
    val relatedVideoId: String? = null,
    val rawVideoName: String? = null,
    val level: String = "",
    val videoUrl: String? = null,
    /** Id en el microservicio (solo recetas y cursos sincronizados con el servidor). */
    val remoteId: Long? = null
)
