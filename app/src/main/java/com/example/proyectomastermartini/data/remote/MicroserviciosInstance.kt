package com.example.proyectomastermartini.data.remote

import com.example.proyectomastermartini.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Clientes Retrofit de los microservicios Spring Boot.
 *
 * El host sale de BACKEND_HOST en gradle.properties:
 *  - Emulador: 10.0.2.2 (así el emulador ve el "localhost" del PC).
 *  - Celular físico: la IP del PC en la misma red Wi-Fi (ej: 192.168.1.50).
 *    Esa IP también debe agregarse en res/xml/network_security_config.xml.
 */
object MicroserviciosInstance {

    const val PUERTO_RECETAS = 8081
    const val PUERTO_CURSOS = 8082

    val urlRecetas = "http://${BuildConfig.BACKEND_HOST}:$PUERTO_RECETAS/"
    val urlCursos = "http://${BuildConfig.BACKEND_HOST}:$PUERTO_CURSOS/"

    /** Tiempos cortos: si el servidor no está encendido, la app cae rápido a los datos guardados en Room. */
    private val cliente by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val recetasApi: RecetasServiceApi by lazy { retrofit(urlRecetas).create(RecetasServiceApi::class.java) }
    val cursosApi: CursosServiceApi by lazy { retrofit(urlCursos).create(CursosServiceApi::class.java) }
}
