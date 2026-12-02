package com.example.api_practica.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoritoGenEntity::class,
        GenCacheEntity::class,
        SecuenciaCacheEntity::class,
        EspecieCacheEntity::class,
        ArticuloCacheEntity::class,
        TaxonCacheEntity::class

    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoritoGen(): FavoritoGenDao
    abstract fun especieCacheDao(): EspecieCacheDao
    abstract fun ensemblCacheDao(): EnsemblCacheDao
    abstract fun articuloCacheDao(): ArticuloCacheDao

    abstract fun taxonCacheDao(): TaxonCacheDao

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

        /** v2 -> v3: agrega la tabla de caché de GBIF. */
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `especies_cache` (`consulta` TEXT NOT NULL, `id` INTEGER NOT NULL, `orden` INTEGER NOT NULL, `nombreCientifico` TEXT, `rango` TEXT, `reino` TEXT, `clase` TEXT, `familia` TEXT, PRIMARY KEY(`consulta`, `id`))")
            }
        }
        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `articulos_cache` (`consulta` TEXT NOT NULL, `doi` TEXT NOT NULL, `orden` INTEGER NOT NULL, `titulo` TEXT, `editorial` TEXT, `tipo` TEXT, `revista` TEXT, `autores` TEXT, PRIMARY KEY(`consulta`, `doi`))")
            }
        }

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "biologia.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                    .build()
                    .also { instancia = it }
            }
    }
}
