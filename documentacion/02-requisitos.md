# 02 · Requisitos

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Requisitos |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Requisitos funcionales

| ID | Requisito | Dónde se cumple | Prueba |
| :-- | :-- | :-- | :-- |
| TAR-RF-01 | El formulario pide el nombre de la tarea y el nombre del responsable | `index.html`, `TareaWeb.registrar` | `flujoDeLaDefensa` |
| TAR-RF-02 | Los dos campos son obligatorios (se rechaza vacío o solo espacios; máximo 100 caracteres) | `TareaControlador.registrar` | `registrarExigeLosDosCampos`, `avisaSiFaltaUnCampo` |
| TAR-RF-03 | Al guardar, la tarea queda en estado PENDIENTE | `TareaRepositorio.insertar` | `registrarGuardaComoPendiente` |
| TAR-RF-04 | El listado muestra los datos y el estado de cada tarea | `index.html` | `flujoDeLaDefensa` |
| TAR-RF-05 | «Marcar como terminada» cambia PENDIENTE a TERMINADA y actualiza el listado | `TareaWeb.terminar` → `TareaControlador.cambiarEstado` → `TareaRepositorio.cambiarEstado` | `cambiarEstadoDevuelveTrueSiActualizoLaFila`, `flujoDeLaDefensa` |
| TAR-RF-06 | `cambiarEstado` devuelve `true` si actualizó la fila y `false` si no (no existe o ya estaba terminada) | `TareaRepositorio.cambiarEstado` | `cambiarEstadoDevuelveFalseSiNoExisteOYaEstabaTerminada` |
| TAR-RF-07 | El filtro ofrece Todos, PENDIENTE y TERMINADA; con Todos se ve la lista completa | `TareaControlador.listar` | `filtroTodosDevuelveLaListaCompleta` |
| TAR-RF-08 | Al elegir un estado, se recorre el ArrayList del repositorio con un `for` con índice y las coincidencias se guardan en otro ArrayList | `TareaControlador.filtrarPorEstado` | `filtroPendiente`, `filtroTerminada`, `filtroVacioMuestraMensaje` |

## 2. Requisitos técnicos

| ID | Requisito | Cómo |
| :-- | :-- | :-- |
| TAR-RT-01 | Java y Spring JdbcTemplate | Spring Boot 4.1, `spring-boot-starter-jdbc` |
| TAR-RT-02 | MariaDB de XAMPP | Driver `mariadb-java-client`; conexión en `application.properties` |
| TAR-RT-03 | Tabla `tarea`: `id` INT autoincremental PK, `nombre_tarea` VARCHAR(100), `responsable` VARCHAR(100), `estado` VARCHAR(20) | `sql/tareas_equipo.sql` |
| TAR-RT-04 | Clases y métodos exactamente como el diagrama de clases | `Tarea`, `TareaRepositorio`, `TareaControlador` |
| TAR-RT-05 | El controlador valida y llama al repositorio; el repositorio usa JdbcTemplate | Ver 03 · Arquitectura |
| TAR-RT-06 | Entrega comprimida con el SQL y un README con los nombres y los pasos para ejecutarlo | `README.md`, `sql/`, el .zip |
