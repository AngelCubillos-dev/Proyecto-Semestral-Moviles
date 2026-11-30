package com.example.proyectomastermartini.repository

import com.example.proyectomastermartini.data.remote.ApiService
import com.example.proyectomastermartini.data.remote.RetrofitInstance
import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.data.model.RecetaApiDetalle
import com.example.proyectomastermartini.data.model.toDetalle
import com.example.proyectomastermartini.data.model.toReceta
import com.example.proyectomastermartini.util.resultadoDe

/**
 * Fuente de datos remota de recetas. Recibe el [ApiService] por constructor
 * para poder reemplazarlo por un mock en las pruebas unitarias.
 */
class RecetasApiRepository(private val api: ApiService = RetrofitInstance.api) {

    /** Postres de la API; si "meals" viene null se devuelve una lista vacía. */
    suspend fun obtenerPostres(): Result<List<RecetaApi>> = resultadoDe {
        api.getRecetasPorCategoria().meals.orEmpty().map { it.toReceta() }
    }

    /** Detalle de una receta; falla si la API no encuentra el id. */
    suspend fun obtenerDetalle(id: String): Result<RecetaApiDetalle> = resultadoDe {
        api.getDetalleReceta(id).meals?.firstOrNull()?.toDetalle()
            ?: throw NoSuchElementException("No se encontró la receta solicitada.")
    }
}
