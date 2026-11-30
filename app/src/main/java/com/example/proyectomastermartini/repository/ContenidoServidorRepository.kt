package com.example.proyectomastermartini.repository

import com.example.proyectomastermartini.data.AdminContentEntity
import com.example.proyectomastermartini.data.AdminContentRepository
import com.example.proyectomastermartini.data.model.InscripcionDto
import com.example.proyectomastermartini.data.model.InscripcionRequestDto
import com.example.proyectomastermartini.data.model.toCursoDto
import com.example.proyectomastermartini.data.model.toEntity
import com.example.proyectomastermartini.data.model.toRecetaDto
import com.example.proyectomastermartini.data.remote.CursosServiceApi
import com.example.proyectomastermartini.data.remote.MicroserviciosInstance
import com.example.proyectomastermartini.data.remote.RecetasServiceApi
import com.example.proyectomastermartini.model.content.ContentType
import com.example.proyectomastermartini.model.servidor.ResultadoGuardado
import com.example.proyectomastermartini.util.resultadoDe
import com.example.proyectomastermartini.util.toMensajeUsuario
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Une los microservicios (fuente principal) con Room (copia local para usar la app sin conexión).
 *
 * - Recetas y cursos: se crean, editan y borran en el servidor; la copia local se actualiza después.
 * - Sin conexión: lo creado queda en el teléfono y se sube en la próxima sincronización.
 *   Editar o borrar algo del servidor necesita conexión (para no perder cambios).
 * - Videos: solo existen en el teléfono (no tienen microservicio).
 *
 * Las APIs llegan por constructor para poder usar mocks en las pruebas.
 */
class ContenidoServidorRepository(
    private val local: AdminContentRepository,
    private val recetasApi: RecetasServiceApi = MicroserviciosInstance.recetasApi,
    private val cursosApi: CursosServiceApi = MicroserviciosInstance.cursosApi
) {

    /** Sube lo pendiente y luego deja Room igual al servidor. Devuelve cuántas recetas + cursos hay. */
    suspend fun sincronizar(): Result<Int> = resultadoDe {
        subirPendientes()
        val recetas = recetasApi.listar().map { it.toEntity() }
        val cursos = cursosApi.listar().map { it.toEntity() }
        local.replaceFromServer(ContentType.Recipe, recetas)
        local.replaceFromServer(ContentType.Course, cursos)
        recetas.size + cursos.size
    }

    private suspend fun subirPendientes() {
        local.pending(ContentType.Recipe).forEach { local.update(it.copy(remoteId = recetasApi.crear(it.toRecetaDto()).id)) }
        local.pending(ContentType.Course).forEach { local.update(it.copy(remoteId = cursosApi.crear(it.toCursoDto()).id)) }
    }

    /** Crea (id = 0) o edita una receta, video o curso. */
    suspend fun guardar(entity: AdminContentEntity): ResultadoGuardado {
        if (entity.type == ContentType.Video.name) {
            guardarLocal(entity)
            return ResultadoGuardado.EnTelefono("Los videos se guardan en el teléfono.")
        }
        return try {
            guardarLocal(entity.copy(remoteId = enviar(entity)))
            ResultadoGuardado.EnServidor
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            if (entity.remoteId == null) {
                // Aún no existe en el servidor: se guarda en el teléfono y se sube al sincronizar.
                guardarLocal(entity)
                ResultadoGuardado.EnTelefono("Sin conexión con el servidor: se guardó en el teléfono y se subirá al sincronizar.")
            } else {
                ResultadoGuardado.Error("Sin conexión con el servidor: no se pudo editar. Inténtalo cuando vuelva la conexión.")
            }
        } catch (e: Exception) {
            // 400 (datos inválidos), 404 o 409: el servidor lo rechazó y no se guarda nada.
            ResultadoGuardado.Error(e.toMensajeUsuario())
        }
    }

    /** POST si es nuevo en el servidor, PUT si ya tiene id remoto. Devuelve el id del servidor. */
    private suspend fun enviar(entity: AdminContentEntity): Long? {
        val remoteId = entity.remoteId
        return if (entity.type == ContentType.Recipe.name) {
            val dto = entity.toRecetaDto()
            (if (remoteId == null) recetasApi.crear(dto) else recetasApi.actualizar(remoteId, dto)).id
        } else {
            val dto = entity.toCursoDto()
            (if (remoteId == null) cursosApi.crear(dto) else cursosApi.actualizar(remoteId, dto)).id
        }
    }

    private suspend fun guardarLocal(entity: AdminContentEntity) {
        if (entity.id == 0L) local.add(entity) else local.update(entity)
    }

    /** Borra en el servidor (si estaba allá) y luego en el teléfono. Un 404 se toma como "ya borrado". */
    suspend fun eliminar(contentId: String): Result<Unit> = resultadoDe {
        val entity = local.get(contentId)
        val remoteId = entity?.remoteId
        if (entity != null && remoteId != null) {
            val respuesta = if (entity.type == ContentType.Recipe.name) recetasApi.eliminar(remoteId)
            else cursosApi.eliminar(remoteId)
            if (!respuesta.isSuccessful && respuesta.code() != 404) throw HttpException(respuesta)
        }
        local.delete(contentId)
    }

    /** Inscribe a una persona en un curso del servidor. */
    suspend fun inscribir(cursoRemoteId: Long, nombre: String, email: String): Result<InscripcionDto> = resultadoDe {
        cursosApi.inscribir(cursoRemoteId, InscripcionRequestDto(nombre.trim(), email.trim()))
    }
}
