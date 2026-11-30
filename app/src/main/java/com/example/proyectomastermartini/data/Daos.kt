package com.example.proyectomastermartini.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserEntity?

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface FavoriteDao {
    @Query("SELECT contentId FROM favorites WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeIds(userId: Long): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND contentId = :contentId")
    suspend fun delete(userId: Long, contentId: String)

    /** Quita un contenido de los favoritos de todos los usuarios (al eliminarlo del catálogo). */
    @Query("DELETE FROM favorites WHERE contentId = :contentId")
    suspend fun deleteByContent(contentId: String)
}

@Dao
interface ContactDao {
    @Insert
    suspend fun insert(message: ContactMessageEntity): Long

    @Query("SELECT * FROM contact_messages WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeByUser(userId: Long): Flow<List<ContactMessageEntity>>
}

@Dao
interface AdminContentDao {
    @Query("SELECT * FROM admin_content ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AdminContentEntity>>

    @Insert
    suspend fun insert(content: AdminContentEntity): Long

    @Query("DELETE FROM admin_content WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM admin_content WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): AdminContentEntity?

    @Update
    suspend fun update(content: AdminContentEntity)

    /** Copia local de un elemento del servidor (por tipo, porque cada microservicio tiene sus propios ids). */
    @Query("SELECT * FROM admin_content WHERE type = :type AND remoteId = :remoteId LIMIT 1")
    suspend fun findByRemote(type: String, remoteId: Long): AdminContentEntity?

    /** Elementos de un tipo que vinieron del servidor (tienen remoteId). */
    @Query("SELECT * FROM admin_content WHERE type = :type AND remoteId IS NOT NULL")
    suspend fun findFromServer(type: String): List<AdminContentEntity>

    /** Recetas o cursos creados sin conexión que todavía no se suben al servidor. */
    @Query("SELECT * FROM admin_content WHERE type = :type AND remoteId IS NULL")
    suspend fun findPending(type: String): List<AdminContentEntity>
}
