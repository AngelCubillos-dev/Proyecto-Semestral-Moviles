package com.example.proyectomastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomastermartini.MasterMartiniApp
import com.example.proyectomastermartini.model.content.ContentCatalog
import com.example.proyectomastermartini.model.content.ContentItem
import com.example.proyectomastermartini.model.content.ContentType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Búsqueda, filtros y favoritos (persistidos en Room). Compartido entre pantallas.
 * El catálogo que ve la app es la suma del catálogo fijo ([ContentCatalog]) y del
 * contenido añadido en el modo administrador (tabla admin_content, observada como Flow).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ContentViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MasterMartiniApp
    private val favoriteRepository = app.favoriteRepository

    /** Catálogo completo: primero lo añadido por el administrador (más reciente), luego el fijo. */
    val allItems: StateFlow<List<ContentItem>> = app.adminContentRepository.observeItems()
        .map { added -> added + ContentCatalog.items }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ContentCatalog.items)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow<ContentType?>(null)
    val filter: StateFlow<ContentType?> = _filter.asStateFlow()

    val favoriteIds: StateFlow<Set<String>> = app.session.userId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else favoriteRepository.observeIds(id) }
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val favorites: StateFlow<List<ContentItem>> = combine(favoriteIds, allItems) { ids, items ->
        val byId = items.associateBy { it.id }
        ids.mapNotNull { byId[it] }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val results: StateFlow<List<ContentItem>> = combine(_query, _filter, allItems) { q, f, items ->
        val text = q.trim()
        items.filter { item ->
            (f == null || item.type == f) &&
                (text.isEmpty() ||
                    item.title.contains(text, ignoreCase = true) ||
                    item.category.contains(text, ignoreCase = true) ||
                    item.description.contains(text, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ContentCatalog.items)

    fun onQueryChange(value: String) { _query.value = value }
    fun onFilterChange(value: ContentType?) { _filter.value = value }
    fun clearSearch() { _query.value = ""; _filter.value = null }

    fun toggleFavorite(contentId: String) {
        val userId = app.session.userId.value ?: return
        // Si ya es favorito se quita; si no, se agrega.
        val isFavorite = contentId in favoriteIds.value
        viewModelScope.launch {
            if (isFavorite) favoriteRepository.remove(userId, contentId)
            else favoriteRepository.add(userId, contentId)
        }
    }
}

/** Busca un contenido por id dentro de una lista (catálogo fijo + añadido por el administrador). */
fun List<ContentItem>.findContent(id: String): ContentItem? = firstOrNull { it.id == id }

/** Lecciones (videos) de un curso, en el orden definido por el curso. */
fun List<ContentItem>.lessonsOf(course: ContentItem): List<ContentItem> =
    course.lessonIds.mapNotNull { id -> findContent(id) }
