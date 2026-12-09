# 08 · Registro de cambios

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Registro de cambios |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

| ID | Fecha | Qué cambia | Motivo | Afecta |
| :-- | :-- | :-- | :-- | :-- |
| C-01 | 09/12/2026 | Versión 1.0: formulario, listado con «Marcar como terminada», filtro con `for` con índice, tabla `tarea` en MariaDB, 12 pruebas y documentación 01 a 10 | Enunciado del Grupo 10 (Programación II, temas 8 y 9) | Todo el repositorio |
| C-02 | 09/12/2026 | Pantalla con tema oscuro, gris y minimalista; contadores de total, pendientes y terminadas; filtro con botones | Que se vea más prolija | `index.html`, `estilo.css`, `TareaWeb` |
| C-03 | 09/12/2026 | La sesión viaja solo por cookie (`server.servlet.session.tracking-modes=cookie`) | Al guardar la primera tarea, el navegador volvía a `/;jsessionid=…`, esa dirección no llegaba a `TareaWeb` y salía «Whitelabel Error Page» (500) | `application.properties`, `index.html` |
