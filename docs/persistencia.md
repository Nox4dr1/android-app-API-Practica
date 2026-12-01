# Persistencia local con Room

La app guarda datos en el teléfono con **Room 2.8.5** (procesado con **KSP 2.3.5**), siguiendo el MANUAL-PERSISTENCIA del curso:

- **Etapa 1 – Base de datos (favoritos):** lo que **el usuario** decide guardar. Sobrevive a cerrar la app.
- **Etapa 2 – Caché:** copia automática de las respuestas de la API. Permite ver datos **sin internet**.

Las dos etapas usan la misma base: `biologia.db`, **versión 3**.

## Tablas

| Tabla | Entity | Tipo | Clave primaria | Módulo | Responsable |
|---|---|---|---|---|---|
| `genes_favoritos` | `FavoritoGenEntity` | Favoritos | `id` (id de Ensembl) | Ensembl | Adriana |
| `genes_cache` | `GenCacheEntity` | Caché | `consultaEspecie` + `consultaSimbolo` | Ensembl | Adriana |
| `secuencias_cache` | `SecuenciaCacheEntity` | Caché | `idGen` | Ensembl | Adriana |
| `especies_cache` | `EspecieCacheEntity` | Caché | `consulta` + `id` | GBIF | Ana |

Las **Entity** son clases aparte de los **modelos** (`Gen`, `Secuencia`, `Especie`): los modelos leen el JSON con Gson y las Entity describen tablas de Room. Los **mapeadores** (`data/local/*Mapper.kt`) convierten entre ambos, así la pantalla sigue usando los modelos y sus funciones `...Texto()`.

### ¿Por qué esas claves?

| Caso | Clave | Razón |
|---|---|---|
| Favorito | `id` del gen | Al tocar el corazón, el gen **ya llegó** de la API y su id es único en Ensembl |
| Caché de genes | Especie + símbolo (**compuesta**) | Es lo que el usuario escribe **antes** de llamar a la API. El símbolo solo no basta: BRCA2 existe en humano, chimpancé, ratón… |
| Caché de secuencias | `idGen` (**simple**) | Es lo que recibe `obtenerSecuenciaCds(idGen)` |
| Caché de GBIF | Consulta + `id` de la especie | Una búsqueda devuelve **varias** especies; `orden` conserva el orden de la API |

> Regla: **la clave de una caché se arma con lo que se sabe antes de llamar a la API.**

## Etapa 1: favoritos de genes

```
FichaGen (♥) ──onFavoritoClick──▶ GenesViewModel.alternarFavorito()
                                        │
                                        ▼
                              FavoritosGenRepository ──▶ FavoritoGenDao ──▶ genes_favoritos
                                        │
              observarIds(): Flow<Set<String>> ◀────────────────┘
                                        │
                     combine(_uiState, ids) ──▶ uiState.esFavorito ──▶ ♥ lleno / vacío
```

| Pieza | Archivo | Qué hace |
|---|---|---|
| Entity | `FavoritoGenEntity.kt` | Copia los 10 campos de `Gen` + `guardadoEn` |
| DAO | `FavoritoGenDao.kt` | `observarFavoritos()` y `observarIdsFavoritos()` son **`Flow`**; `insertar` y `eliminar` son **`suspend`** |
| Mapper | `FavoritoGenMapper.kt` | `Gen.aFavoritoEntity()` (null si no hay id) y `FavoritoGenEntity.aGen()` |
| Repositorio | `FavoritosGenRepository.kt` | Traduce entidades ↔ `Gen`; los ids se entregan como `Set` |
| ViewModel | `GenesViewModel.kt` | `combine` une la búsqueda con los ids favoritos; `favoritosLista` alimenta los chips |
| Vista | `GenesScreen.kt` | Corazón en `FichaGen` y chips "Mis favoritos" |

- **`Flow`** en las lecturas: la pantalla se actualiza sola cuando cambia la tabla.
- **`Set`** para los ids: responde rápido "¿este id está?" y no admite repetidos.
- Tocar un chip llama a `mostrarFavorito(gen)`: el gen se reconstruye desde Room, **sin llamar a la API** (funciona sin internet).

## Etapa 2: caché (cache-first)

```
Usuario busca
     │
     ▼
¿Está en la caché? ──sí──▶ se devuelve desde Room (sin internet)
     │ no
     ▼
Se llama a la API
     ├── Éxito ──▶ se guarda en la caché ──▶ se devuelve
     └── Error ──▶ se devuelve el error (NO se guarda)
```

| Módulo | Repositorio con caché | DAO |
|---|---|---|
| Ensembl | `GenRepositoryConCache` | `EnsemblCacheDao` (genes y secuencias) |
| GBIF | `GbifRepositoryConCache` | `EspecieCacheDao` |

- **SOLID (O):** cada `...ConCache` **implementa la misma interfaz** que la versión remota y la usa por dentro; la clase `...Remoto` no se modificó. El ViewModel sigue dependiendo de la interfaz (**SOLID D**), así que solo cambió la línea donde se crea el repositorio.
- **Normalización:** `"Homo sapiens / brca2"` y `"homo_sapiens / BRCA2"` son la misma búsqueda (`trim`, minúsculas/mayúsculas, espacios → `_`).
- **Los errores no se guardan:** `Resultado.Error` no trae datos, y si se guardara, la caché devolvería el error para siempre aunque vuelva internet.
- El DAO de caché usa **`suspend`** (no `Flow`): se consulta una vez al buscar; nadie la observa.

## Migraciones

| Versión | Cambio | Migración |
|---|---|---|
| 1 | `genes_favoritos` | — |
| 2 | + `genes_cache`, `secuencias_cache` | `MIGRACION_1_2` |
| 3 | + `especies_cache` | `MIGRACION_2_3` |

- Cada versión nueva = **una migración nueva** que solo agrega lo que cambió. Las migraciones antiguas no se editan: ya pudieron ejecutarse en algún teléfono.
- Room **encadena** las migraciones: una app en v1 pasa por 1 → 2 → 3 sin necesidad de una `MIGRACION_1_3`.
- El SQL de cada `CREATE TABLE` se copió del código que genera Room (`app/build/generated/ksp/debug/.../AppDatabase_Impl.kt`), para que coincida exactamente con las Entity.
- Correspondencia Kotlin → SQLite: `String` → `TEXT NOT NULL`, `String?` → `TEXT`, `Long?`/`Int?` → `INTEGER`.

## Detalles de `AppDatabase`

- **Singleton** con `@Volatile` + `synchronized` (doble verificación): una sola base para toda la app.
- **`context.applicationContext`**: la base vive tanto como la app; guardar el contexto de una pantalla causaría una fuga de memoria.
- **`exportSchema = false`**: no se exportan los esquemas a JSON.
- **KSP y no kapt:** con AGP 9 y su Kotlin integrado, kapt no es compatible; KSP 2.2.10-2.0.2 fallaba (`kotlin.sourceSets DSL … not allowed with built-in Kotlin`) y se usó **2.3.5**.

## Cómo probarlo

| Prueba | Pasos | Resultado esperado |
|---|---|---|
| Favoritos persistentes | Buscar BRCA2 → ♥ → cerrar la app por completo → abrir | El chip BRCA2 sigue y el ♥ aparece lleno |
| Favorito sin internet | Modo avión → tocar un chip | Se abre la ficha del gen |
| Caché de Ensembl | Buscar BRCA2 → "Ver secuencia" → modo avión → buscar BRCA2 | Aparecen el gen y la secuencia |
| Caché de GBIF | Buscar "jaguar" → modo avión → buscar "jaguar" | Aparecen las mismas especies |
| Búsqueda nueva sin internet | Modo avión → buscar algo nunca buscado | Mensaje de error de siempre |
| Migración | Actualizar la app sin desinstalar | Se conservación los favoritos |

## Pendiente

| Módulo | Qué falta |
|---|---|
| Crossref | Caché de artículos (`articulos_cache`) |
| iNaturalist | Caché de taxones (`taxones_cache`) e imágenes sin conexión con Coil |

La guía para completarla está en [`guia-cache.md`](guia-cache.md). Cada tabla nueva requiere su propia migración (`MIGRACION_3_4`, …).
