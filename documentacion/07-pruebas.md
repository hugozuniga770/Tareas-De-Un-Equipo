# 07 · Pruebas

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Pruebas y trazabilidad |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Pruebas automáticas

`mvnw.cmd test` (Windows) o `./mvnw test`. Usan una base H2 en memoria en modo MariaDB con la misma tabla (`src/test/resources/schema.sql`), así que no hace falta XAMPP.

| Prueba | Qué comprueba | Requisito |
| :-- | :-- | :-- |
| `TareaControladorTest.registrarGuardaComoPendiente` | Guarda, quita espacios y queda PENDIENTE | TAR-RF-01, 03 |
| `registrarExigeLosDosCampos` | Rechaza vacío, solo espacios, `null` y más de 100 caracteres; no guarda nada | TAR-RF-02 |
| `cambiarEstadoDevuelveTrueSiActualizoLaFila` | `true` y la fila queda TERMINADA en la base | TAR-RF-05, 06 |
| `cambiarEstadoDevuelveFalseSiNoExisteOYaEstabaTerminada` | `false` con id inexistente y la segunda vez | TAR-RF-06 |
| `filtroTodosDevuelveLaListaCompleta` | Todos → 1, 2, 3 | TAR-RF-07 |
| `filtroPendiente` / `filtroTerminada` | PENDIENTE → 1, 3; TERMINADA → 2 | TAR-RF-08 |
| `filtroRechazaUnEstadoDesconocido` | Estado inventado → error | TAR-RF-07 |
| `repositorioUsaParametrosYNoArmaElSqlConTexto` | Un intento de inyección SQL se guarda como texto | 04 · Seguridad |
| `TareaWebTest.flujoDeLaDefensa` | Pantalla completa: dos tareas, marcar una, filtrar | TAR-RF-01, 04, 05, 08 |
| `avisaSiFaltaUnCampo` | Aviso en rojo con el motivo | TAR-RF-02 |
| `filtroVacioMuestraMensaje` | «No hay tareas con estado TERMINADA.» | TAR-RF-08 |

## 2. Resultados

| Fecha | Qué | Resultado |
| :-- | :-- | :-- |
| 09/12/2026 | `mvn test` (Java 21, Spring Boot 4.1.3) | 12 de 12 en verde |
| 09/12/2026 | Aplicación real contra MariaDB 10.11: script SQL, dos tareas desde el formulario, marcar la 1, ver la tabla y filtrar PENDIENTE | Correcto: la tabla muestra la 1 TERMINADA y la 2 PENDIENTE; el filtro muestra solo la 2 |

## 3. Prueba manual (la de la defensa)

| Paso | Esperado |
| :-- | :-- |
| Guardar «Diagrama de clases» / «Ana» | Aviso verde; fila 1 PENDIENTE |
| Guardar «Script SQL» / «Luis» | Fila 2 PENDIENTE |
| Guardar con el responsable vacío | El navegador pide llenarlo (y si se fuerza, aviso rojo) |
| «Marcar como terminada» en la 1 | Aviso verde; la 1 en TERMINADA y sin botón |
| phpMyAdmin → tarea → Examinar | id 1 con estado TERMINADA |
| Filtro PENDIENTE | Solo la 2 |
| Filtro TERMINADA | Solo la 1 |
| Filtro Todos | Las dos |
