# Guía: caché con Room para tu API

La base ya está en `main`: Room 2.8.5 + KSP y `AppDatabase` (archivo `biologia.db`).
A cada uno le toca **la caché de su API**: si ya buscaste algo, la app lo muestra desde Room aunque no haya internet.

| API | Responsable | Modelo | Tabla | Clave del ítem | Ojo |
|---|---|---|---|---|---|
| GBIF | Ana | `Especie` | `especies_cache` | `id: Long` | Su ViewModel usa un *Factory*: ver paso 6 |
| Crossref | Willy | `Articulo` | `articulos_cache` | `doi: String` | Room **no guarda listas**: ver paso 1 |
| iNaturalist | Yerko | `Taxon` | `taxones_cache` | `id: Int` | `foto` es un objeto: se guarda en 2 columnas |

> Ajusten los nombres si el reparto cambió.

## 0. Rama

```bash
git checkout main
git pull
git checkout -b feature/cache-<tu-api>     # ej.: feature/cache-inaturalist
```

## 1. Entity: `data/local/<Modelo>CacheEntity.kt`

La caché se guarda **por consulta**: la clave es lo que escribió el usuario **+** el id de cada resultado (una búsqueda devuelve varios ítems).

```kotlin
@Entity(tableName = "taxones_cache", primaryKeys = ["consulta", "id"])
data class TaxonCacheEntity(
    val consulta: String,          // lo que buscó el usuario, normalizado
    val id: Int,                   // la clave NO puede ser null
    val orden: Int,                // para devolverlos en el mismo orden que la API
    val nombreCientifico: String?,
    val nombreComun: String?,
    // ... el resto de campos del modelo
    val fotoUrl: String?,          // Taxon.foto (objeto) se aplana en dos columnas
    val fotoAutoria: String?
)
```

- Copien **todos** los campos del modelo para poder reconstruirlo y reutilizar sus funciones `...Texto()`.
- **Crossref:** Room no guarda `List<...>`. Guarden `titulo: String?` (primer título), `revista: String?` (primera revista) y `autores: String?` (el resultado de `autoresTexto()`). Al reconstruir: `listOfNotNull(titulo)`, `listOfNotNull(revista)` y `listOf(Autor(autores, null))`.

## 2. DAO: `data/local/<Modelo>CacheDao.kt`

```kotlin
@Dao
interface TaxonCacheDao {

    @Query("SELECT * FROM taxones_cache WHERE consulta = :consulta ORDER BY orden")
    suspend fun buscar(consulta: String): List<TaxonCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<TaxonCacheEntity>)
}
```

`suspend` y no `Flow`: la búsqueda se hace **una vez** cuando el usuario toca Buscar.

## 3. Mapper: `data/local/<Modelo>CacheMapper.kt`

Dos funciones de extensión, en su propio archivo (así no chocamos en Git):

```kotlin
/** Modelo -> fila de caché. Null si el ítem no trae id (no puede ser clave). */
fun Taxon.aEntidadCache(consulta: String, orden: Int): TaxonCacheEntity? {
    val idSeguro = id ?: return null
    return TaxonCacheEntity(consulta, idSeguro, orden, nombreCientifico, /* ... */)
}

/** Fila de caché -> modelo, para que la pantalla no cambie. */
fun TaxonCacheEntity.aTaxon(): Taxon = Taxon(id, nombreCientifico, /* ... */)
```

## 4. Repositorio con caché: en `data/<Api>Repository.kt`

**No modifiquen** la clase `...Remoto`. Creen una nueva que **implementa la misma interfaz** y usa la remota por dentro (SOLID O: abierto a extensión, cerrado a modificación).

```kotlin
class TaxonRepositoryConCache(
    private val dao: TaxonCacheDao,
    private val remoto: TaxonRepository = TaxonRepositoryRemoto()
) : TaxonRepository {

    override suspend fun buscarTaxones(consulta: String): Resultado<List<Taxon>> {
        val clave = consulta.trim().lowercase()        // "Jaguar " y "jaguar" = misma búsqueda

        val guardados = dao.buscar(clave)
        if (guardados.isNotEmpty()) {
            return Resultado.Exito(guardados.map { it.aTaxon() })   // 1) ya estaba: sin internet
        }

        val resultado = remoto.buscarTaxones(consulta)               // 2) no estaba: va a la API
        if (resultado is Resultado.Exito) {
            dao.insertarTodos(
                resultado.datos.mapIndexedNotNull { i, t -> t.aEntidadCache(clave, i) }
            )                                                        // 3) la guarda para la próxima
        }
        return resultado
    }
}
```

## 5. `AppDatabase.kt`: dos líneas

```kotlin
@Database(
    entities = [
        FavoritoGenEntity::class,
        TaxonCacheEntity::class,      // <- agregas tu Entity
    ],
    version = 1,                      // <- NO la cambien
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritoGen(): FavoritoGenDao
    abstract fun taxonCacheDao(): TaxonCacheDao   // <- agregas tu DAO
```

- **No toquen `version` ni escriban migración**: Adriana arma una sola migración 1 → 2 al final con todas las tablas.
- Si la app **se cierra al abrir** con *"Room cannot verify the data integrity"*: **desinstalen la app** del emulador y vuelvan a correrla.
- Para la migración, copien en la descripción de su PR la línea `CREATE TABLE IF NOT EXISTS \`<su_tabla>\` ...` que Room genera en
  `app/build/generated/ksp/debug/kotlin/com/example/api_practica/data/local/AppDatabase_Impl.kt` (búsquenla con Ctrl + F).

## 6. ViewModel: que use el repositorio con caché

Room necesita un `Context`, así que el ViewModel pasa a `AndroidViewModel`:

```kotlin
class TaxonViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio: TaxonRepository = TaxonRepositoryConCache(
        AppDatabase.obtener(application).taxonCacheDao()
    )
    // ... el resto igual
}
```

**GBIF (usa Factory):** no cambien el ViewModel; cambien lo que recibe el Factory en `EspeciesScreen`:

```kotlin
val contexto = LocalContext.current
viewModel: EspeciesViewModel = viewModel(
    factory = EspeciesViewModelFactory(
        GbifRepositoryConCache(AppDatabase.obtener(contexto).especieCacheDao())
    )
)
```

## 7. Cómo probar

1. Con internet: busquen algo (p. ej. "jaguar"). Debe aparecer como siempre.
2. Activen **modo avión** en el emulador.
3. Busquen **lo mismo** → debe aparecer igual (viene de Room).
4. Busquen algo **nuevo** → debe salir el mensaje de error de siempre.

## 8. Entrega

Commits en 3.ª persona, uno por archivo, por ejemplo:

```
feat: agrega TaxonCacheEntity para la caché de iNaturalist
feat: agrega TaxonCacheDao
feat: agrega mapeadores de caché de Taxon
feat: agrega TaxonRepositoryConCache con estrategia cache-first
feat: conecta TaxonViewModel al repositorio con caché
```

```bash
git push --set-upstream origin feature/cache-<tu-api>
```

Abran el PR hacia `main` **hasta las 21:00**, con la línea `CREATE TABLE` en la descripción.
