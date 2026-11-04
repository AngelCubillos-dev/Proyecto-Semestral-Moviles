package com.example.proyectomastermartini.util

import com.example.proyectomastermartini.model.admin.AdminFormErrors
import com.example.proyectomastermartini.model.admin.AdminFormState
import com.example.proyectomastermartini.model.content.ContentType

/**
 * Valida el formulario completo del modo administrador según el tipo de contenido.
 * Solo se validan los campos que corresponden al tipo elegido (receta, video o curso).
 */
object AdminContentValidator {

    fun validate(s: AdminFormState): AdminFormErrors {
        val common = AdminFormErrors(
            title = Validators.contentTitle(s.title),
            category = Validators.required(s.category, "Selecciona una categoría."),
            description = Validators.contentDescription(s.description),
            image = Validators.required(s.imageName, "Elige una imagen de portada.")
        )
        return when (s.type) {
            ContentType.Recipe -> common.copy(
                difficulty = Validators.required(s.difficulty, "Selecciona la dificultad."),
                minutes = minutes(s),
                servings = Validators.wholeNumber(s.servings, "las porciones", 1, 100),
                ingredients = Validators.ingredients(s.ingredients),
                steps = Validators.steps(s.steps)
            )
            ContentType.Video -> common.copy(
                videoUrl = Validators.youtubeUrl(s.videoUrl),
                minutes = minutes(s)
            )
            ContentType.Course -> common.copy(
                level = Validators.required(s.level, "Selecciona el nivel del curso."),
                minutes = minutes(s),
                seats = Validators.wholeNumber(s.seats, "los cupos", 1, 200),
                modalities = Validators.atLeastOne(s.modalities, "Selecciona al menos una modalidad."),
                lessons = Validators.atLeastOne(s.lessonIds, "Selecciona al menos un video como lección.")
            )
        }
    }
        //24hrs, 3hrs y 40hrs
    fun minutes(s: AdminFormState): String? = when (s.type) {
        ContentType.Recipe -> Validators.wholeNumber(s.minutes, "los minutos de preparación", 1, 1440)
        ContentType.Video -> Validators.wholeNumber(s.minutes, "la duración en minutos", 1, 180)
        ContentType.Course -> Validators.wholeNumber(s.minutes, "la duración total en minutos", 10, 2400)
    }
}
