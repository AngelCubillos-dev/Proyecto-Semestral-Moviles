package com.example.proyectomastermartini.data.remote

import com.example.proyectomastermartini.data.model.CursoServidorDto
import com.example.proyectomastermartini.data.model.InscripcionDto
import com.example.proyectomastermartini.data.model.InscripcionRequestDto
import com.example.proyectomastermartini.data.model.RecetaServidorDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints de recetas-service (Spring Boot, puerto 8081): CRUD completo. */
interface RecetasServiceApi {

    @GET("api/recetas")
    suspend fun listar(): List<RecetaServidorDto>

    @POST("api/recetas")
    suspend fun crear(@Body receta: RecetaServidorDto): RecetaServidorDto

    @PUT("api/recetas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body receta: RecetaServidorDto): RecetaServidorDto

    /** Responde 204 sin cuerpo, por eso se usa Response<Unit>. */
    @DELETE("api/recetas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

/** Endpoints de cursos-service (Spring Boot, puerto 8082): CRUD de cursos e inscripciones. */
interface CursosServiceApi {

    @GET("api/cursos")
    suspend fun listar(): List<CursoServidorDto>

    @POST("api/cursos")
    suspend fun crear(@Body curso: CursoServidorDto): CursoServidorDto

    @PUT("api/cursos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body curso: CursoServidorDto): CursoServidorDto

    @DELETE("api/cursos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @POST("api/cursos/{id}/inscripciones")
    suspend fun inscribir(@Path("id") cursoId: Long, @Body datos: InscripcionRequestDto): InscripcionDto
}
