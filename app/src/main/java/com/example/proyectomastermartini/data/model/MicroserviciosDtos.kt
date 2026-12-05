package com.example.proyectomastermartini.data.model

import com.example.proyectomastermartini.data.AdminContentEntity
import com.example.proyectomastermartini.model.content.ContentType

/*
 * Modelos (DTO) que se envían y reciben de los microservicios Spring Boot.
 * Los nombres de los campos son los mismos del JSON del backend (Gson los asocia por nombre).
 */

/** Receta de recetas-service (/api/recetas). El id es null al crear (lo asigna el servidor). */
data class RecetaServidorDto(
    val id: Long? = null,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val imagen: String,
    val dificultad: String,
    val minutos: Int,
    val porciones: Int,
    /** Un ingrediente por línea: "Ingrediente: cantidad". */
    val ingredientes: String,
    /** Un paso por línea. */
    val pasos: String
)

/** Curso de cursos-service (/api/cursos). inscritos y cuposDisponibles solo vienen en las respuestas. */
data class CursoServidorDto(
    val id: Long? = null,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val imagen: String,
    val nivel: String,
    val minutos: Int,
    val cupos: Int,
    /** Separadas por coma, ej: "Presencial,Online". */
    val modalidades: String,
    /** Ids de los videos de la app, separados por coma. */
    val leccionIds: String = "",
    val inscritos: Long = 0,
    val cuposDisponibles: Long = 0
)

/** Cuerpo de POST /api/cursos/{id}/inscripciones. */
data class InscripcionRequestDto(val nombre: String, val email: String)

/** Respuesta de una inscripción creada. */
data class InscripcionDto(
    val id: Long,
    val cursoId: Long,
    val nombre: String,
    val email: String,
    val fecha: String
)

// ---------- Conversión entre la tabla local (Room) y los DTO del servidor ----------

fun AdminContentEntity.toRecetaDto() = RecetaServidorDto(
    titulo = title, categoria = category, descripcion = description, imagen = imageName,
    dificultad = difficulty, minutos = minutes, porciones = servings,
    ingredientes = ingredients, pasos = steps
)

fun AdminContentEntity.toCursoDto() = CursoServidorDto(
    titulo = title, categoria = category, descripcion = description, imagen = imageName,
    nivel = nivelServidor(level), minutos = minutes, cupos = seats,
    modalidades = modalities, leccionIds = lessonIds
)

fun RecetaServidorDto.toEntity() = AdminContentEntity(
    type = ContentType.Recipe.name,
    title = titulo, category = categoria, description = descripcion, imageName = imagen,
    minutes = minutos, difficulty = dificultad, servings = porciones,
    ingredients = ingredientes, steps = pasos,
    remoteId = id
)

fun CursoServidorDto.toEntity() = AdminContentEntity(
    type = ContentType.Course.name,
    title = titulo, category = categoria, description = descripcion, imageName = imagen,
    minutes = minutos, level = nivel, seats = cupos,
    modalities = modalidades, lessonIds = leccionIds,
    remoteId = id
)

/**
 * cursos-service solo acepta "Básico", "Intermedio" o "Avanzado".
 * Convierte los textos antiguos de la app ("Nivel inicial", "Nivel principiante"...) guardados en el teléfono.
 */
fun nivelServidor(nivel: String): String = when {
    nivel.contains("avanzado", ignoreCase = true) -> "Avanzado"
    nivel.contains("intermedio", ignoreCase = true) -> "Intermedio"
    else -> "Básico"
}
