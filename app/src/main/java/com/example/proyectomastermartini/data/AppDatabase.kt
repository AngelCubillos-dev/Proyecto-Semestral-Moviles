package com.example.proyectomastermartini.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        UserEntity::class,
        FavoriteEntity::class,
        ContactMessageEntity::class,
        AdminContentEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun contactDao(): ContactDao
    abstract fun adminContentDao(): AdminContentDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Versión 1 → 2: agrega la tabla del contenido del modo administrador.
         * Se usa una migración para no borrar los usuarios, favoritos ni consultas ya guardados.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `admin_content` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `type` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `imageName` TEXT NOT NULL,
                        `minutes` INTEGER NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `servings` INTEGER NOT NULL,
                        `ingredients` TEXT NOT NULL,
                        `steps` TEXT NOT NULL,
                        `videoUrl` TEXT NOT NULL,
                        `level` TEXT NOT NULL,
                        `seats` INTEGER NOT NULL,
                        `modalities` TEXT NOT NULL,
                        `lessonIds` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /** Versión 2 → 3: id del microservicio para usar admin_content como copia local (offline). */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `admin_content` ADD COLUMN `remoteId` INTEGER")
            }
        }

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "master_martini.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                // Respaldo solo si faltara una migración en versiones futuras del prototipo.
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}
