# 03 · Arquitectura

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Arquitectura y decisiones |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Vista general

```mermaid
flowchart LR
    N[Navegador] -->|HTTP| W[TareaWeb<br/>pantalla]
    W --> C[TareaControlador<br/>valida y filtra]
    C --> R[TareaRepositorio<br/>SQL con JdbcTemplate]
    R -->|JDBC| M[(MariaDB de XAMPP<br/>tareas_equipo.tarea)]
    R -. crea .-> T[Tarea]
```

## 2. Capas

| Clase | Paquete | Hace | No hace |
| :-- | :-- | :-- | :-- |
| `TareaWeb` | `web` | Recibe el formulario, el botón y el filtro; llama al controlador y muestra la página o el aviso | No valida ni escribe SQL |
| `TareaControlador` | `controlador` | Valida los datos, llama al repositorio y filtra con el `for` | No escribe SQL |
| `TareaRepositorio` | `repositorio` | Ejecuta el SQL con `JdbcTemplate` y convierte cada fila en `Tarea` | No valida |
| `Tarea` | `modelo` | Guarda los datos de una tarea; solo getters | — |

`TareaWeb` no está en el diagrama del enunciado: es la clase de Spring que atiende las páginas. Se separó para que `TareaControlador` quede **exactamente** como el diagrama (sus métodos devuelven `ArrayList<Tarea>`, `void` y `boolean`, no páginas).

Spring crea los objetos y los conecta por el constructor (inyección de dependencias): arma un `JdbcTemplate` con los datos de `application.properties`, se lo pasa a `new TareaRepositorio(jdbc)`, y ese repositorio a `new TareaControlador(repositorio)`. Por eso las clases tienen las anotaciones `@Repository`, `@Component` y `@Controller`.

## 3. Clases

Ver el diagrama en el [README](../README.md) §2.

| Diagrama | Código |
| :-- | :-- |
| `TareaControlador(repositorio)` | Constructor; Spring le pasa el repositorio |
| `listar(estado)` | Pide `repositorio.listar()`; si `estado` es `"Todos"` (o no viene) devuelve la lista completa; si es PENDIENTE o TERMINADA llama a `filtrarPorEstado`; otro valor lanza `IllegalArgumentException` |
| `registrar(nombreTarea, responsable)` | Quita espacios de los extremos, exige los dos campos y máximo 100 caracteres; si algo falla lanza `IllegalArgumentException` con el motivo; si está bien llama a `repositorio.insertar` |
| `cambiarEstado(id)` | Si el id es 0 o negativo devuelve `false`; si no, devuelve lo que diga el repositorio |
| `filtrarPorEstado(registros, estado)` (privado) | `for` con índice que copia las coincidencias a un ArrayList nuevo (ver §5) |
| `TareaRepositorio.insertar` | `INSERT INTO tarea (nombre_tarea, responsable, estado) VALUES (?, ?, ?)` con estado `PENDIENTE` |
| `TareaRepositorio.listar` | `SELECT id, nombre_tarea, responsable, estado FROM tarea ORDER BY id`; un `RowMapper` crea un `new Tarea(...)` por fila |
| `TareaRepositorio.cambiarEstado` | `UPDATE tarea SET estado = 'TERMINADA' WHERE id = ? AND estado = 'PENDIENTE'`; `jdbc.update` devuelve cuántas filas cambió y el método devuelve `filas > 0` |

## 4. Base de datos

```mermaid
erDiagram
    tarea {
        INT id PK "AUTO_INCREMENT"
        VARCHAR(100) nombre_tarea "NOT NULL"
        VARCHAR(100) responsable "NOT NULL"
        VARCHAR(20) estado "PENDIENTE o TERMINADA"
    }
```

Script: [`sql/tareas_equipo.sql`](../sql/tareas_equipo.sql). La base se llama `tareas_equipo`.

## 5. El filtro con `for`

```java
private ArrayList<Tarea> filtrarPorEstado(ArrayList<Tarea> registros, String estado) {
    ArrayList<Tarea> coincidencias = new ArrayList<>();      // 1
    for (int i = 0; i < registros.size(); i++) {             // 2
        Tarea tarea = registros.get(i);                      // 3
        if (tarea.getEstado().equals(estado)) {              // 4
            coincidencias.add(tarea);                        // 5
        }
    }
    return coincidencias;                                    // 6
}
```

1. Se crea **otro** ArrayList, vacío, para las coincidencias. La lista original no se toca.
2. `for` con índice: `i` empieza en 0 (la primera posición), avanza de uno en uno y termina antes de `size()`, porque la última posición es `size() - 1`.
3. `registros.get(i)` saca la tarea de la posición `i`.
4. Se compara su estado con el elegido usando `equals` (en Java los `String` se comparan con `equals`, no con `==`).
5. Si coincide, se agrega al ArrayList nuevo.
6. Se devuelve la lista nueva.

**Ejemplo:** registros = [1 PENDIENTE, 2 TERMINADA, 3 PENDIENTE], estado = PENDIENTE.

| i | `registros.get(i)` | ¿Coincide? | coincidencias |
| :-- | :-- | :-- | :-- |
| 0 | 1 · PENDIENTE | sí | [1] |
| 1 | 2 · TERMINADA | no | [1] |
| 2 | 3 · PENDIENTE | sí | [1, 3] |
| 3 | — (3 no es menor que `size()` = 3) | termina | [1, 3] |

Con **Todos** no se llama a este método: `listar` devuelve directamente la lista del repositorio.

## 6. Cada acción paso a paso

**Guardar:** formulario → `POST /tareas` → `TareaWeb.registrar` → `TareaControlador.registrar` (valida) → `TareaRepositorio.insertar` (INSERT con PENDIENTE) → vuelve a `/` con «Tarea guardada como PENDIENTE.» o con el motivo del error.

**Marcar como terminada:** botón → `POST /tareas/{id}/terminar` → `TareaControlador.cambiarEstado(id)` → `TareaRepositorio.cambiarEstado(id)` (UPDATE) → `true`: «Tarea marcada como TERMINADA.»; `false`: «No se cambió…» → vuelve a `/` con el mismo filtro y el listado recargado.

**Filtrar:** los botones del filtro → `GET /?estado=PENDIENTE` → `TareaControlador.listar("PENDIENTE")` → `repositorio.listar()` + `filtrarPorEstado` → la página muestra solo esas.

## 7. Decisiones

| ID | Decisión | Por qué |
| :-- | :-- | :-- |
| D-01 | Spring Boot con pantalla web (Thymeleaf) | JdbcTemplate es de Spring; Spring Boot configura la conexión solo con `application.properties` |
| D-02 | Clase `TareaWeb` aparte del `TareaControlador` | Que el controlador quede igual al diagrama y se pueda probar sin pantalla |
| D-03 | El UPDATE incluye `AND estado = 'PENDIENTE'` | Así `cambiarEstado` devuelve `false` si la tarea ya estaba terminada o no existe: «true si actualizó la fila» |
| D-04 | SQL siempre con `?` (parámetros) | Evita inyección SQL; ver 04 · Seguridad |
| D-05 | Validación en el controlador y también `required` en el formulario | El enunciado pide que valide el controlador; el `required` solo ayuda al usuario |
| D-06 | Maven con `mvnw` y Java 17 | Abre directo en IntelliJ o NetBeans sin instalar Maven |
| D-07 | Pruebas con H2 en memoria en modo MariaDB | Se prueban sin prender XAMPP |
