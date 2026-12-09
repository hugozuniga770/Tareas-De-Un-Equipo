# 06 · Manual de usuario

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Manual de usuario |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

La aplicación es una sola página en <http://localhost:8080> con dos partes.

## 1. Nueva tarea

1. Escriban el **nombre de la tarea** (por ejemplo, «Diagrama de clases»).
2. Escriban el **responsable** (por ejemplo, «Ana»).
3. **Guardar.**

Sale en verde «Tarea guardada como PENDIENTE.» y la tarea aparece en el listado. Si falta un campo, sale en rojo el motivo (por ejemplo, «El nombre del responsable es obligatorio.») y no se guarda nada.

## 2. Listado

Arriba hay tres contadores: total de tareas, pendientes y terminadas.

Cada fila muestra **ID**, **Tarea**, **Responsable** y **Estado** (amarillo PENDIENTE, verde TERMINADA).

- **Marcar como terminada:** aparece solo en las pendientes. Al tocarlo, la tarea pasa a TERMINADA y la página se recarga.
- **Filtro** (los tres botones arriba a la derecha del listado): **Todos** muestra todas; **PENDIENTE** solo las que faltan; **TERMINADA** solo las hechas. Si no hay ninguna, dice «No hay tareas con estado …».

## 3. Ver los datos en phpMyAdmin

<http://localhost/phpmyadmin> → base **tareas_equipo** → tabla **tarea** → **Examinar**. Después de marcar una tarea, recarguen (F5) y verán su `estado` en TERMINADA.
