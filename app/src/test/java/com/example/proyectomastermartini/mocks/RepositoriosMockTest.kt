package com.example.proyectomastermartini.mocks

import com.example.proyectomastermartini.data.AdminContentEntity
import com.example.proyectomastermartini.data.AdminContentRepository
import com.example.proyectomastermartini.data.model.MealListResponse
import com.example.proyectomastermartini.data.model.RecetaServidorDto
import com.example.proyectomastermartini.data.remote.ApiService
import com.example.proyectomastermartini.data.remote.CursosServiceApi
import com.example.proyectomastermartini.data.remote.RecetasServiceApi
import com.example.proyectomastermartini.model.content.ContentType
import com.example.proyectomastermartini.model.servidor.ResultadoGuardado
import com.example.proyectomastermartini.repository.ContenidoServidorRepository
import com.example.proyectomastermartini.repository.RecetasApiRepository
import com.example.proyectomastermartini.util.toMensajeUsuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Categoría 3 · MOCKS con MockK.
 * Se reemplazan Retrofit (ApiService y los microservicios) y Room (AdminContentRepository)
 * por objetos simulados para probar los repositorios sin red ni base de datos real.
 */
class RepositoriosMockTest : StringSpec({

    val receta = AdminContentEntity(
        type = ContentType.Recipe.name, title = "Brownie húmedo", category = "Chocolatería",
        description = "Brownie denso y húmedo para vitrina.", imageName = "brownie", minutes = 45,
        difficulty = "Fácil", servings = 16, ingredients = "Chocolate: 200 g\nHuevos: 4", steps = "Mezclar\nHornear"
    )

    /** Error HTTP con el mismo cuerpo JSON que arma el ManejadorErrores de Spring Boot. */
    fun errorHttp(code: Int, json: String) =
        HttpException(Response.error<Any>(code, json.toResponseBody("application/json".toMediaType())))

    /** Room simulado: acepta guardar, actualizar y borrar. */
    fun roomSimulado(): AdminContentRepository = mockk<AdminContentRepository>().also {
        coEvery { it.add(any()) } returns 1L
        coEvery { it.update(any()) } just Runs
        coEvery { it.delete(any()) } just Runs
    }

    // TheMealDB responde {"meals": null} cuando no hay resultados: la app no debe caerse.
    "RecetasApiRepository: si la API devuelve meals null entrega una lista vacía" {
        val api = mockk<ApiService>()
        coEvery { api.getRecetasPorCategoria(any()) } returns MealListResponse(null)

        runTest {
            RecetasApiRepository(api).obtenerPostres().getOrThrow().shouldBeEmpty()
        }
        coVerify(exactly = 1) { api.getRecetasPorCategoria("Dessert") }
    }

    // POST exitoso: lo que el servidor guardó se copia en Room con su id remoto.
    "ContenidoServidorRepository: tras un POST exitoso guarda la receta en Room con el id del servidor" {
        val room = roomSimulado()
        val recetasApi = mockk<RecetasServiceApi>()
        coEvery { recetasApi.crear(any()) } returns RecetaServidorDto(
            id = 5, titulo = "Brownie húmedo", categoria = "Chocolatería", descripcion = "Brownie denso y húmedo para vitrina.",
            imagen = "brownie", dificultad = "Fácil", minutos = 45, porciones = 16, ingredientes = "Chocolate: 200 g", pasos = "Hornear"
        )

        runTest {
            ContenidoServidorRepository(room, recetasApi, mockk()).guardar(receta) shouldBe ResultadoGuardado.EnServidor
        }
        coVerify { room.add(match { it.remoteId == 5L && it.title == "Brownie húmedo" }) }
    }

    // Sin conexión (IOException) la receta no se pierde: queda en Room sin id remoto, "pendiente de subir".
    "ContenidoServidorRepository: sin conexión guarda en Room como pendiente de subir" {
        val room = roomSimulado()
        val recetasApi = mockk<RecetasServiceApi>()
        coEvery { recetasApi.crear(any()) } throws IOException("sin red")

        runTest {
            ContenidoServidorRepository(room, recetasApi, mockk()).guardar(receta)
                .shouldBeInstanceOf<ResultadoGuardado.EnTelefono>()
        }
        coVerify(exactly = 1) { room.add(match { it.remoteId == null }) }
    }

    // 400 del servidor: se muestra el mensaje de validación del backend y NO se guarda nada en Room.
    "ContenidoServidorRepository: si el servidor responde 400 devuelve su mensaje y no guarda en Room" {
        val room = roomSimulado()
        val recetasApi = mockk<RecetasServiceApi>()
        coEvery { recetasApi.crear(any()) } throws errorHttp(
            400, """{"status":400,"mensaje":"Revisa los datos enviados.","errores":{"titulo":"El título es obligatorio."}}"""
        )

        runTest {
            ContenidoServidorRepository(room, recetasApi, mockk()).guardar(receta) shouldBe
                ResultadoGuardado.Error("El título es obligatorio.")
        }
        coVerify(exactly = 0) { room.add(any()) }
    }

    // 404 al inscribirse en un curso que ya no existe: el error trae el mensaje del servidor.
    "ContenidoServidorRepository: inscribirse en un curso inexistente (404) falla con el mensaje del servidor" {
        val cursosApi = mockk<CursosServiceApi>()
        coEvery { cursosApi.inscribir(99, any()) } throws errorHttp(
            404, """{"status":404,"mensaje":"No existe el curso con id 99."}"""
        )

        runTest {
            val resultado = ContenidoServidorRepository(roomSimulado(), mockk(), cursosApi).inscribir(99, "Ana", "ana@correo.cl")
            resultado.exceptionOrNull()?.toMensajeUsuario() shouldBe "No existe el curso con id 99."
        }
    }
})
