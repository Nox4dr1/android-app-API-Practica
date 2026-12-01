package com.example.api_practica.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FavoritoGenEntity::class, GenCacheEntity::class, SecuenciaCacheEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoritoGen(): FavoritoGenDao
    abstract fun especieCacheDao(): EspecieCacheDao

    abstract fun ensemblCacheDao(): EnsemblCacheDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null
        /** v1 -> v2: agrega las tablas de caché de Ensembl sin borrar los favoritos guardados. */
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `genes_cache` (`consultaEspecie` TEXT NOT NULL, `consultaSimbolo` TEXT NOT NULL, `id` TEXT, `simbolo` TEXT, `descripcion` TEXT, `especie` TEXT, `tipoBiologico` TEXT, `cromosoma` TEXT, `inicio` INTEGER, `fin` INTEGER, `hebra` INTEGER, `ensamblaje` TEXT, `guardadoEn` INTEGER NOT NULL, PRIMARY KEY(`consultaEspecie`, `consultaSimbolo`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `secuencias_cache` (`idGen` TEXT NOT NULL, `idTranscrito` TEXT, `bases` TEXT, `molecula` TEXT, PRIMARY KEY(`idGen`))")
            }
        }

        fun obtener(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "biologia.db"
                )
                    .addMigrations(MIGRACION_1_2)
                    .build()
                    .also { instancia = it }            }

    }
}