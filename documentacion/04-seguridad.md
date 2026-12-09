# 04 · Seguridad

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Seguridad |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

| Riesgo | Control |
| :-- | :-- |
| Inyección SQL (alguien escribe `'); DROP TABLE tarea; --` en el formulario) | Todo el SQL usa `?` y `JdbcTemplate` pasa los valores como parámetros; se guarda como texto. Prueba: `repositorioUsaParametrosYNoArmaElSqlConTexto` |
| Campos vacíos o demasiado largos | `TareaControlador.registrar` rechaza vacío, solo espacios y más de 100 caracteres (la columna es VARCHAR(100)) |
| Código HTML en un campo (`<script>`) | Thymeleaf escapa todo lo que muestra con `th:text` |
| Estado inventado en el filtro (`?estado=OTRO`) | `listar` lo rechaza y la página vuelve a Todos con un aviso |
| Marcar una tarea que no existe o ya terminada | El UPDATE no cambia filas y se muestra «No se cambió…» |
| Contraseña de la base | XAMPP trae `root` sin contraseña, solo para uso local. No se publica en internet |
