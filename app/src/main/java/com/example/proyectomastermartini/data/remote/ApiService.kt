package com.example.proyectomastermartini.data.remote

import com.example.proyectomastermartini.data.model.MealDetalleResponse
import com.example.proyectomastermartini.data.model.MealListResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoints de TheMealDB (API pública, sin API key). Las funciones suspend se llaman desde corrutinas. */
interface ApiService {

    /** Lista de recetas de una categoría (por defecto, postres). */
    @GET("filter.php")
    suspend fun getRecetasPorCategoria(@Query("c") categoria: String = "Dessert"): MealListResponse

    /** Detalle de una receta por su id. */
    @GET("lookup.php")
    suspend fun getDetalleReceta(@Query("i") id: String): MealDetalleResponse
}
