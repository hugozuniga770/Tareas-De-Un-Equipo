# 10 · Guía de defensa

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Guía de defensa |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Antes de entrar

- [ ] XAMPP con Apache y MySQL en verde.
- [ ] Tabla `tarea` vacía (phpMyAdmin → tarea → **Vaciar**), para cargar las dos tareas en vivo.
- [ ] Proyecto corriendo y <http://localhost:8080> abierto.
- [ ] phpMyAdmin abierto en otra pestaña, en la tabla `tarea`.
- [ ] `TareaControlador.java` abierto en el IDE, en `filtrarPorEstado`.

## 2. Guion (unos 5 minutos)

| Paso | Quién | Qué hace y qué dice |
| :-- | :-- | :-- |
| 1 | Integrante A | Carga dos tareas. «El controlador valida que los dos campos estén llenos y el repositorio hace el INSERT con estado PENDIENTE» |
| 2 | Integrante A | Intenta guardar con un campo vacío: no deja |
| 3 | Integrante A | «Marcar como terminada» en una. «Llama a `cambiarEstado(id)`, el repositorio hace el UPDATE con JdbcTemplate y devuelve true porque actualizó una fila; después se recarga el listado» |
| 4 | Integrante A | phpMyAdmin → tabla `tarea` → F5: el estado cambió a TERMINADA |
| 5 | Integrante B | Filtro PENDIENTE, TERMINADA y Todos |
| 6 | Integrante B | Explica el `for` (§3) en el código |

## 3. Explicar el `for`

```java
ArrayList<Tarea> coincidencias = new ArrayList<>();
for (int i = 0; i < registros.size(); i++) {
    Tarea tarea = registros.get(i);
    if (tarea.getEstado().equals(estado)) {
        coincidencias.add(tarea);
    }
}
return coincidencias;
```

Para decirlo en voz alta:

> «`listar` primero le pide al repositorio todas las tareas en un ArrayList. Si el filtro es Todos, la devuelve tal cual. Si es PENDIENTE o TERMINADA, llama a `filtrarPorEstado`. Ahí creamos otro ArrayList vacío, `coincidencias`. El `for` empieza con `i` en 0, que es la primera posición, y sigue mientras `i` sea menor que `size()`, porque la última posición es `size()` menos uno. En cada vuelta sacamos la tarea de la posición `i` con `get(i)` y comparamos su estado con `equals`, porque los String en Java se comparan con `equals` y no con `==`. Si coincide, la agregamos con `add`. Al final devolvemos la lista nueva, y la original queda igual.»

Ejemplo con tres tareas (1 PENDIENTE, 2 TERMINADA, 3 PENDIENTE) y filtro PENDIENTE: `i = 0` entra la 1, `i = 1` no entra la 2, `i = 2` entra la 3, `i = 3` ya no es menor que 3 y termina. Resultado [1, 3].

## 4. Preguntas probables

| Pregunta | Respuesta |
| :-- | :-- |
| ¿Por qué `i < size()` y no `<=`? | Las posiciones van de 0 a `size() - 1`; con `<=` el último `get(i)` daría `IndexOutOfBoundsException` |
| ¿Por qué `equals` y no `==`? | `==` compara si son el mismo objeto en memoria; `equals` compara el texto |
| ¿Por qué otro ArrayList y no borrar de la misma lista? | El enunciado lo pide, y borrar mientras se recorre por índice se salta elementos; así la lista original no cambia |
| ¿Qué pasa con «Todos»? | No se filtra: `listar` devuelve la lista completa del repositorio |
| ¿Por qué `filtrarPorEstado` es privado? | Solo lo usa `listar` dentro del controlador (el «−» del diagrama) |
| ¿Cómo sabe `cambiarEstado` si actualizó? | `jdbc.update(...)` devuelve cuántas filas cambió; si es mayor que 0 devuelve `true` |
| ¿Y si marco una que ya estaba terminada? | El UPDATE tiene `AND estado = 'PENDIENTE'`, no cambia ninguna fila y devuelve `false` |
| ¿Qué es JdbcTemplate? | La clase de Spring que ejecuta el SQL: abre y cierra la conexión y pasa los parámetros `?`. `update` para INSERT/UPDATE y `query` para SELECT |
| ¿Por qué `?` en el SQL? | Son parámetros: JdbcTemplate los envía aparte del SQL y así se evita la inyección SQL |
| ¿Dónde se «crea» `Tarea`? | En `TareaRepositorio.listar`: por cada fila del SELECT se hace `new Tarea(...)` |
| ¿Dónde se valida? | En `TareaControlador.registrar`, antes de llamar al repositorio |
| ¿Dónde se asigna PENDIENTE? | En `TareaRepositorio.insertar`, en el INSERT |
| ¿Quién crea el `JdbcTemplate`? | Spring Boot, con los datos de `application.properties`, y se lo pasa al constructor del repositorio |
| ¿Qué es `TareaWeb`? | La clase que atiende la página: recibe lo del navegador y llama al controlador. Así el controlador queda igual al diagrama |
