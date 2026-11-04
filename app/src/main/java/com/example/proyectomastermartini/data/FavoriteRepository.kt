package com.example.proyectomastermartini.data

import kotlinx.coroutines.flow.Flow

/** Acceso a la tabla de favoritos. Solo lee y escribe; la decisión de agregar o quitar la toma el ViewModel. */
class FavoriteRepository(private val dao: FavoriteDao) {
    fun observeIds(userId: Long): Flow<List<String>> = dao.observeIds(userId)

    suspend fun add(userId: Long, contentId: String) =
        dao.insert(FavoriteEntity(userId = userId, contentId = contentId))

    suspend fun remove(userId: Long, contentId: String) = dao.delete(userId, contentId)
}
