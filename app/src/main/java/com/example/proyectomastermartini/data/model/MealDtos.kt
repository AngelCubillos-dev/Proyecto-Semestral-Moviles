package com.example.proyectomastermartini.data.model

/**
 * Modelos (DTO) de las respuestas de TheMealDB. Gson los llena por nombre de campo.
 * Ojo: la API devuelve "meals": null cuando no hay resultados, por eso la lista es nullable.
 */
data class MealResumenDto(
    val idMeal: String,
    val strMeal: String,
    val strMealThumb: String?
)

data class MealListResponse(val meals: List<MealResumenDto>?)

/**
 * El detalle trae los ingredientes en campos sueltos (strIngredient1..20 y strMeasure1..20),
 * así que se recibe como mapa clave → valor y se convierte con [toDetalle].
 */
data class MealDetalleResponse(val meals: List<Map<String, String?>>?)

/** Receta resumida que muestra la lista. */
data class RecetaApi(
    val id: String,
    val nombre: String,
    val imagenUrl: String
)

/** Receta completa con instrucciones e ingredientes ("medida ingrediente"). */
data class RecetaApiDetalle(
    val id: String,
    val nombre: String,
    val imagenUrl: String,
    val origen: String,
    val instrucciones: String,
    val ingredientes: List<String>
)

fun MealResumenDto.toReceta() = RecetaApi(
    id = idMeal,
    nombre = strMeal,
    imagenUrl = strMealThumb.orEmpty()
)

/** Cantidad máxima de pares ingrediente/medida que entrega la API. */
private const val MAX_INGREDIENTES = 20

fun Map<String, String?>.toDetalle() = RecetaApiDetalle(
    id = this["idMeal"].orEmpty(),
    nombre = this["strMeal"].orEmpty(),
    imagenUrl = this["strMealThumb"].orEmpty(),
    origen = this["strArea"].orEmpty(),
    instrucciones = this["strInstructions"].orEmpty().trim(),
    // Se descartan los campos vacíos; la medida va delante del ingrediente si existe.
    ingredientes = (1..MAX_INGREDIENTES).mapNotNull { i ->
        val ingrediente = this["strIngredient$i"]?.trim()
        if (ingrediente.isNullOrEmpty()) null
        else "${this["strMeasure$i"]?.trim().orEmpty()} $ingrediente".trim()
    }
)
