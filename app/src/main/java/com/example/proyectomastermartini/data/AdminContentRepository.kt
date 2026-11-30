package com.example.proyectomastermartini.data

import com.example.proyectomastermartini.model.content.ContentCatalog
import com.example.proyectomastermartini.model.content.ContentItem
import com.example.proyectomastermartini.model.content.ContentType
import com.example.proyectomastermartini.model.content.Ingredient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Conversión entre la tabla del administrador y el modelo que usa la UI ([ContentItem]). */
object AdminContentMapper {

    /** Prefijo de los ids para no chocar con los ids del catálogo fijo. */
    const val ID_PREFIX = "admin-"

    fun contentId(entityId: Long): String = "$ID_PREFIX$entityId"

    /** Devuelve el id de Room a partir del id de contenido, o null si no es contenido del administrador. */
    fun entityId(contentId: String): Long? =
        if (contentId.startsWith(ID_PREFIX)) contentId.removePrefix(ID_PREFIX).toLongOrNull() else null

    /** Separa un texto en líneas no vacías (pasos, ingredientes). */
    fun lines(text: String): List<String> = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

    /** "Harina: 180 g" → Ingredient("Harina", "180 g"). Las líneas sin ":" se ignoran. */
    fun parseIngredients(text: String): List<Ingredient> = lines(text).mapNotNull { line ->
        val name = line.substringBefore(":", "").trim()
        val amount = line.substringAfter(":", "").trim()
        if (name.isEmpty() || amount.isEmpty()) null else Ingredient(name, amount)
    }

    fun splitCsv(text: String): List<String> = text.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun toContentItem(entity: AdminContentEntity): ContentItem {
        val type = ContentType.entries.firstOrNull { it.name == entity.type } ?: ContentType.Recipe
        val lessons = splitCsv(entity.lessonIds)
        val meta = when (type) {
            ContentType.Recipe -> "${entity.minutes} min · ${entity.servings} porciones · ${entity.difficulty}"
            ContentType.Video -> "${entity.category} · ${entity.minutes} min"
            ContentType.Course -> buildString {
                append("${lessons.size} ${if (lessons.size == 1) "lección" else "lecciones"} · ${entity.minutes} min")
                if (entity.modalities.isNotBlank()) append(" · ${splitCsv(entity.modalities).joinToString("/")}")
                append(" · ${entity.seats} cupos")
            }
        }
        return ContentItem(
            id = contentId(entity.id),
            type = type,
            category = entity.category,
            title = entity.title,
            description = entity.description,
            meta = meta,
            imageRes = ContentCatalog.coverFor(entity.imageName),
            ingredients = parseIngredients(entity.ingredients),
            steps = lines(entity.steps),
            lessonIds = lessons,
            level = entity.level,
            videoUrl = entity.videoUrl.ifBlank { null },
            remoteId = entity.remoteId
        )
    }
}

/** Acceso a la tabla del contenido creado en el modo administrador. */
class AdminContentRepository(
    private val dao: AdminContentDao,
    private val favoriteDao: FavoriteDao
) {
    /** Contenido del administrador ya convertido al modelo de la UI (más reciente primero). */
    fun observeItems(): Flow<List<ContentItem>> =
        dao.observeAll().map { list -> list.map(AdminContentMapper::toContentItem) }

    suspend fun add(content: AdminContentEntity): Long = dao.insert(content)

    suspend fun update(content: AdminContentEntity) = dao.update(content)

    /** Fila de Room a partir del id de contenido ("admin-5"), o null si no es contenido del administrador. */
    suspend fun get(contentId: String): AdminContentEntity? =
        AdminContentMapper.entityId(contentId)?.let { dao.findById(it) }

    /** Recetas o cursos creados sin conexión (aún sin id del servidor). */
    suspend fun pending(type: ContentType): List<AdminContentEntity> = dao.findPending(type.name)

    /**
     * Deja la copia local de un tipo igual a lo que devolvió el servidor:
     * actualiza o inserta cada elemento (por remoteId) y borra los que ya no existen allá.
     * Lo que aún no se ha subido (remoteId null) no se toca.
     */
    suspend fun replaceFromServer(type: ContentType, fromServer: List<AdminContentEntity>) {
        val serverIds = fromServer.mapNotNull { it.remoteId }.toSet()
        fromServer.forEach { remote ->
            val existing = dao.findByRemote(type.name, remote.remoteId ?: return@forEach)
            if (existing == null) dao.insert(remote)
            else dao.update(remote.copy(id = existing.id, createdAt = existing.createdAt))
        }
        dao.findFromServer(type.name)
            .filter { it.remoteId !in serverIds }
            .forEach { delete(AdminContentMapper.contentId(it.id)) }
    }

    /** Elimina el contenido y lo quita de los favoritos de los usuarios. */
    suspend fun delete(contentId: String) {
        val id = AdminContentMapper.entityId(contentId) ?: return
        dao.deleteById(id)
        favoriteDao.deleteByContent(contentId)
    }
}
