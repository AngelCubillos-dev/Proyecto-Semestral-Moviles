package com.example.proyectomastermartini.corrutinas

import com.example.proyectomastermartini.data.model.InscripcionDto
import com.example.proyectomastermartini.data.model.RecetaApi
import com.example.proyectomastermartini.model.api.RecetasApiUiState
import com.example.proyectomastermartini.model.servidor.EstadoServidor
import com.example.proyectomastermartini.repository.ContenidoServidorRepository
import com.example.proyectomastermartini.repository.RecetasApiRepository
import com.example.proyectomastermartini.soporte.MainDispatcherListener
import com.example.proyectomastermartini.util.resultadoDe
import com.example.proyectomastermartini.viewmodel.InscripcionViewModel
import com.example.proyectomastermartini.viewmodel.RecetasApiViewModel
import com.example.proyectomastermartini.viewmodel.SincronizacionViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import java.io.IOException

/**
 * Categoría 4 · CORRUTINAS con kotlinx-coroutines-test.
 * runTest usa tiempo virtual: los delay() no esperan de verdad, así que se puede probar
 * en milisegundos lo que en la app tarda segundos. MainDispatcherListener cambia y
 * restaura Dispatchers.Main en cada prueba.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CorrutinasTest : StringSpec({

    val main = MainDispatcherListener()
    extension(main)

    val recetas = listOf(RecetaApi("52768", "Apple Frangipan Tart", ""))

    // El StateFlow debe emitir en orden Cargando → Exito (la pantalla muestra primero el indicador).
    "el StateFlow de recetas emite Cargando y después Exito" {
        val repo = mockk<RecetasApiRepository>()
        coEvery { repo.obtenerPostres() } returns Result.success(recetas)

        runTest(main.dispatcher) {
            val estados = mutableListOf<RecetasApiUiState>()
            val viewModel = RecetasApiViewModel(repo)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.toList(estados) }
            advanceUntilIdle()

            estados shouldBe listOf(RecetasApiUiState.Cargando, RecetasApiUiState.Exito(recetas))
        }
    }

    // Tiempo virtual: una respuesta lenta (5 s) sigue en Cargando a los 4 s y termina a los 5 s, sin esperar de verdad.
    "con una respuesta lenta sigue Cargando hasta que pasa el tiempo virtual" {
        val repo = mockk<RecetasApiRepository>()
        coEvery { repo.obtenerPostres() } coAnswers { delay(5_000); Result.success(recetas) }

        runTest(main.dispatcher) {
            val viewModel = RecetasApiViewModel(repo)
            advanceTimeBy(4_000)
            viewModel.uiState.value shouldBe RecetasApiUiState.Cargando

            advanceUntilIdle()
            viewModel.uiState.value shouldBe RecetasApiUiState.Exito(recetas)
            currentTime shouldBe 5_000
        }
    }

    // Reintentar: después de un error, volver a sincronizar lanza otra corrutina y recupera el estado.
    "después de un error, Reintentar vuelve a llamar al servidor y queda Conectado" {
        val repo = mockk<ContenidoServidorRepository>()
        coEvery { repo.sincronizar() } returns Result.failure(IOException("sin red")) andThen Result.success(3)

        runTest(main.dispatcher) {
            val viewModel = SincronizacionViewModel(repo)
            advanceUntilIdle()
            viewModel.estado.value shouldBe EstadoServidor.SinConexion(SincronizacionViewModel.MENSAJE_SIN_CONEXION)

            viewModel.sincronizar()
            advanceUntilIdle()
            viewModel.estado.value shouldBe EstadoServidor.Conectado(3)
        }
        coVerify(exactly = 2) { repo.sincronizar() }
    }

    // Mientras la inscripción viaja al servidor el botón muestra "enviando"; al responder se apaga.
    "la inscripción marca enviando mientras espera al servidor y lo apaga al terminar" {
        val repo = mockk<ContenidoServidorRepository>()
        coEvery { repo.inscribir(any(), any(), any()) } coAnswers {
            delay(2_000)
            Result.success(InscripcionDto(1, 2, "Ana Pérez", "ana@correo.cl", "2026-11-29T10:00"))
        }

        runTest(main.dispatcher) {
            val viewModel = InscripcionViewModel(repo)
            viewModel.precargar("Ana Pérez", "ana@correo.cl")
            viewModel.inscribir(2, "Chocolatería profesional")

            advanceTimeBy(1_000)
            viewModel.state.value.enviando shouldBe true

            advanceUntilIdle()
            viewModel.state.value.enviando shouldBe false
            viewModel.state.value.exito shouldNotBe null
        }
    }

    // Si se cancela la corrutina (por ejemplo, el usuario sale de la pantalla), resultadoDe no debe
    // convertir la cancelación en un "error": la corrutina se cancela y no se entrega ningún resultado.
    "resultadoDe respeta la cancelación de la corrutina" {
        runTest {
            var resultado: Result<String>? = null
            val trabajo = launch { resultado = resultadoDe { delay(10_000); "listo" } }

            advanceTimeBy(1_000)
            trabajo.cancel()
            advanceUntilIdle()

            trabajo.isCancelled shouldBe true
            resultado shouldBe null
        }
    }
})
