package com.example.proyectomastermartini.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomastermartini.MasterMartiniApp
import com.example.proyectomastermartini.model.servidor.ResultadoGuardado
import com.example.proyectomastermartini.util.toMensajeUsuario
import com.example.proyectomastermartini.data.AdminContentEntity
import com.example.proyectomastermartini.data.AdminContentMapper
import com.example.proyectomastermartini.util.AdminContentValidator
import com.example.proyectomastermartini.util.Validators
import com.example.proyectomastermartini.model.admin.AdminFormErrors
import com.example.proyectomastermartini.model.admin.AdminFormState
import com.example.proyectomastermartini.model.content.ContentCatalog
import com.example.proyectomastermartini.model.content.ContentItem
import com.example.proyectomastermartini.model.content.ContentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Formulario del modo administrador: crea, edita y elimina recetas, videos y cursos.
 * Recetas y cursos se envían a los microservicios (POST/PUT/DELETE) y se copian en Room;
 * los videos se guardan solo en Room. Cada campo se valida en tiempo real mientras se escribe.
 */
class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as MasterMartiniApp).adminContentRepository
    private val servidor = (application as MasterMartiniApp).contenidoServidorRepository

    var state by mutableStateOf(AdminFormState())
        private set

    /** Contenido añadido por el administrador (más reciente primero). */
    val addedItems: StateFlow<List<ContentItem>> = repository.observeItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Videos disponibles para usarlos como lecciones de un curso (catálogo + añadidos). */
    val availableVideos: StateFlow<List<ContentItem>> = repository.observeItems()
        .map { added -> (added + ContentCatalog.items).filter { it.type == ContentType.Video } }
        .stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            ContentCatalog.items.filter { it.type == ContentType.Video }
        )

    /** Aplica el cambio y recalcula solo el error del campo editado (validación en tiempo real). */
    private fun update(next: AdminFormState, pick: (full: AdminFormErrors, current: AdminFormErrors) -> AdminFormErrors) {
        val full = AdminContentValidator.validate(next)
        state = next.copy(errors = pick(full, next.errors))
    }

    fun onType(type: ContentType) {
        // Al editar no se cambia el tipo (una receta no puede pasar a ser un curso).
        if (type == state.type || state.editingId != null) return
        val e = state.errors
        // Se conservan los errores de los campos comunes; los específicos del tipo se limpian.
        state = state.copy(
            type = type,
            errors = AdminFormErrors(title = e.title, category = e.category, description = e.description, image = e.image)
        )
    }

    fun onTitle(v: String) = update(state.copy(title = v.take(Validators.TITLE_MAX + 10))) { f, c -> c.copy(title = f.title) }
    fun onCategory(v: String) = update(state.copy(category = v)) { f, c -> c.copy(category = f.category) }
    fun onDescription(v: String) =
        update(state.copy(description = v.take(Validators.DESCRIPTION_MAX + 20))) { f, c -> c.copy(description = f.description) }
    fun onImage(v: String) = update(state.copy(imageName = v)) { f, c -> c.copy(image = f.image) }

    fun onDifficulty(v: String) = update(state.copy(difficulty = v)) { f, c -> c.copy(difficulty = f.difficulty) }
    fun onMinutes(v: String) = update(state.copy(minutes = v.filter { it.isDigit() }.take(5))) { f, c -> c.copy(minutes = f.minutes) }
    fun onServings(v: String) = update(state.copy(servings = v.filter { it.isDigit() }.take(4))) { f, c -> c.copy(servings = f.servings) }
    fun onIngredients(v: String) = update(state.copy(ingredients = v)) { f, c -> c.copy(ingredients = f.ingredients) }
    fun onSteps(v: String) = update(state.copy(steps = v)) { f, c -> c.copy(steps = f.steps) }

    fun onVideoUrl(v: String) = update(state.copy(videoUrl = v.trim())) { f, c -> c.copy(videoUrl = f.videoUrl) }

    fun onLevel(v: String) = update(state.copy(level = v)) { f, c -> c.copy(level = f.level) }
    fun onSeats(v: String) = update(state.copy(seats = v.filter { it.isDigit() }.take(4))) { f, c -> c.copy(seats = f.seats) }

    fun toggleModality(v: String) {
        val next = if (v in state.modalities) state.modalities - v else state.modalities + v
        update(state.copy(modalities = next)) { f, c -> c.copy(modalities = f.modalities) }
    }

    fun toggleLesson(videoId: String) {
        val next = if (videoId in state.lessonIds) state.lessonIds - videoId else state.lessonIds + videoId
        update(state.copy(lessonIds = next)) { f, c -> c.copy(lessons = f.lessons) }
    }

    fun dismissSaved() { state = state.copy(savedTitle = null) }
    fun dismissNotice() { state = state.copy(notice = null) }

    /** Carga un contenido en el formulario para editarlo. */
    fun edit(item: ContentItem) {
        viewModelScope.launch {
            val entity = repository.get(item.id) ?: return@launch
            state = entity.toFormState().copy(editingId = item.id)
        }
    }

    fun cancelEdit() { state = AdminFormState(type = state.type) }

    fun save() {
        val s = state
        val errors = AdminContentValidator.validate(s)
        state = s.copy(errors = errors)
        if (errors.hasErrors()) return

        state = state.copy(saving = true)
        viewModelScope.launch {
            delay(300) // pequeña espera para que se note el indicador de carga
            // Al editar se conservan el id local, el id del servidor y la fecha de creación.
            val original = s.editingId?.let { repository.get(it) }
            val entity = s.toEntity().let {
                if (original == null) it else it.copy(id = original.id, remoteId = original.remoteId, createdAt = original.createdAt)
            }
            val title = s.title.trim()
            when (val result = servidor.guardar(entity)) {
                is ResultadoGuardado.Error -> state = state.copy(saving = false, notice = result.mensaje)
                else -> {
                    val where = when {
                        result is ResultadoGuardado.EnTelefono && s.type != ContentType.Video -> result.mensaje
                        s.editingId != null -> "Los cambios de «$title» ya se ven en la app."
                        else -> "«$title» ya está disponible en Inicio y Explorar."
                    }
                    // Se limpia el formulario, pero se mantiene el tipo elegido para cargar varios seguidos.
                    state = AdminFormState(type = s.type, savedTitle = title, savedMessage = where)
                }
            }
        }
    }

    fun delete(item: ContentItem) {
        // Si el video eliminado estaba elegido como lección en el formulario, se quita.
        if (item.id in state.lessonIds) state = state.copy(lessonIds = state.lessonIds - item.id)
        if (item.id == state.editingId) cancelEdit()
        viewModelScope.launch {
            state = servidor.eliminar(item.id).fold(
                onSuccess = { state.copy(notice = "«${item.title}» se eliminó del catálogo") },
                onFailure = { state.copy(notice = "No se pudo eliminar «${item.title}»: ${it.toMensajeUsuario()}") }
            )
        }
    }

    /** Fila de Room → formulario (los números vuelven a texto, las listas a conjuntos). */
    private fun AdminContentEntity.toFormState() = AdminFormState(
        type = ContentType.entries.firstOrNull { it.name == type } ?: ContentType.Recipe,
        title = title,
        category = category,
        description = description,
        imageName = imageName,
        minutes = minutes.toString(),
        difficulty = difficulty,
        servings = if (servings > 0) servings.toString() else "",
        ingredients = ingredients,
        steps = steps,
        videoUrl = videoUrl,
        level = level,
        seats = if (seats > 0) seats.toString() else "",
        modalities = AdminContentMapper.splitCsv(modalities).toSet(),
        lessonIds = AdminContentMapper.splitCsv(lessonIds).toSet()
    )

    private fun AdminFormState.toEntity(): AdminContentEntity {
        val base = AdminContentEntity(
            type = type.name,
            title = title.trim(),
            category = category,
            description = description.trim(),
            imageName = imageName,
            minutes = minutes.trim().toInt()
        )
        return when (type) {
            ContentType.Recipe -> base.copy(
                difficulty = difficulty,
                servings = servings.trim().toInt(),
                ingredients = AdminContentMapper.parseIngredients(ingredients)
                    .joinToString("\n") { "${it.name}: ${it.amount}" },
                steps = AdminContentMapper.lines(steps).joinToString("\n")
            )
            ContentType.Video -> base.copy(videoUrl = videoUrl.trim())
            ContentType.Course -> base.copy(
                level = level,
                seats = seats.trim().toInt(),
                modalities = modalities.joinToString(","),
                lessonIds = lessonIds.joinToString(",")
            )
        }
    }
}
