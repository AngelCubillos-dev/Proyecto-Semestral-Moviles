package com.example.proyectomastermartini.soporte

import io.kotest.core.listeners.TestListener
import io.kotest.core.test.TestCase
import io.kotest.core.test.TestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * Equivalente en Kotest de la "MainDispatcherRule" de JUnit.
 * viewModelScope usa Dispatchers.Main, que no existe en la JVM: antes de cada prueba se
 * reemplaza por un dispatcher de prueba (con tiempo virtual) y al terminar se restaura.
 * Se registra en cada spec con: extension(main)
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherListener : TestListener {

    /** Dispatcher de la prueba en curso; se pasa a runTest(main.dispatcher) para compartir el reloj virtual. */
    lateinit var dispatcher: TestDispatcher
        private set

    override suspend fun beforeTest(testCase: TestCase) {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
    }

    override suspend fun afterTest(testCase: TestCase, result: TestResult) {
        Dispatchers.resetMain()
    }
}
