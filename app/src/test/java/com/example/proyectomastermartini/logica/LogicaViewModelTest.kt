package com.example.proyectomastermartini.logica

import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.model.api.RecetasApiUiState
import com.example.proyectomastermartini.model.servidor.EstadoServidor
import com.example.proyectomastermartini.repository.ContenidoServidorRepository
import com.example.proyectomastermartini.repository.RecetasApiRepository
import com.example.proyectomastermartini.soporte.MainDispatcherListener
import com.example.proyectomastermartini.viewmodel.InscripcionViewModel
import com.example.proyectomastermartini.viewmodel.RecetasApiViewModel
import com.example.proyectomastermartini.viewmodel.SincronizacionViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Categoría 1 · LÓGICA DE NEGOCIO (ViewModel) — Kotest + MockK + kotlinx-coroutines-test.
 * Verifica las decisiones que toman los ViewModels: qué estado ve la pantalla según
 * lo que responde el repositorio, y que el formulario se valide antes de usar la red.
 */
class LogicaViewModelTest : StringSpec({

    val main = MainDispatcherListener()
    extension(main)

    val recetas = listOf(RecetaApi("52768", "Apple Frangipan Tart", "https://img/1.jpg"))

    // Si la API responde bien, la pantalla debe mostrar la lista (no quedarse cargando).
    "RecetasApiViewModel: con respuesta exitosa el estado pasa a Exito con las recetas" {
        val repo = mockk<RecetasApiRepository>()
        coEvery { repo.obtenerPostres() } returns Result.success(recetas)

        runTest(main.dispatcher) {
            val viewModel = RecetasApiViewModel(repo)
            advanceUntilIdle()
            viewModel.uiState.value shouldBe RecetasApiUiState.Exito(recetas)
        }
    }

    // Sin internet el usuario debe ver un mensaje entendible, no un error técnico.
    "RecetasApiViewModel: sin internet el estado es Error con un mensaje para el usuario" {
        val repo = mockk<RecetasApiRepository>()
        coEvery { repo.obtenerPostres() } returns Result.failure(IOException("timeout"))

        runTest(main.dispatcher) {
            val viewModel = RecetasApiViewModel(repo)
            advanceUntilIdle()
            viewModel.uiState.value shouldBe
                RecetasApiUiState.Error("Sin conexión a internet. Revisa tu red e inténtalo de nuevo.")
        }
    }

    // Formulario validado: con datos inválidos no se debe gastar una llamada al servidor.
    "InscripcionViewModel: con nombre y correo inválidos marca los errores y no llama al servidor" {
        val repo = mockk<ContenidoServidorRepository>()
        val viewModel = InscripcionViewModel(repo)

        viewModel.onNombre("")
        viewModel.onEmail("no-es-correo")
        viewModel.inscribir(cursoRemoteId = 2, tituloCurso = "Chocolatería profesional")

        viewModel.state.value.nombreError shouldNotBe null
        viewModel.state.value.emailError shouldNotBe null
        coVerify(exactly = 0) { repo.inscribir(any(), any(), any()) }
    }

    // El 409 del microservicio (correo ya inscrito) debe llegar al usuario con el texto del servidor.
    "InscripcionViewModel: si el correo ya está inscrito (409) muestra el mensaje del servidor" {
        val repo = mockk<ContenidoServidorRepository>()
        val repetido = HttpException(
            Response.error<Any>(409, """{"status":409,"mensaje":"Ese correo ya está inscrito en este curso."}"""
                .toResponseBody("application/json".toMediaType()))
        )
        coEvery { repo.inscribir(any(), any(), any()) } returns Result.failure(repetido)

        runTest(main.dispatcher) {
            val viewModel = InscripcionViewModel(repo)
            viewModel.precargar("Ana Pérez", "ana@correo.cl")
            viewModel.inscribir(2, "Chocolatería profesional")
            advanceUntilIdle()

            viewModel.state.value.error shouldBe "Ese correo ya está inscrito en este curso."
            viewModel.state.value.exito shouldBe null
        }
    }

    // Al sincronizar bien, el aviso de Inicio/Admin debe decir cuántas recetas y cursos llegaron.
    "SincronizacionViewModel: al sincronizar con éxito queda Conectado con la cantidad recibida" {
        val repo = mockk<ContenidoServidorRepository>()
        coEvery { repo.sincronizar() } returns Result.success(5)

        runTest(main.dispatcher) {
            val viewModel = SincronizacionViewModel(repo)
            advanceUntilIdle()
            viewModel.estado.value shouldBe EstadoServidor.Conectado(5)
        }
    }
})
