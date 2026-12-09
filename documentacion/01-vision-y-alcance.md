# 01 · Visión y alcance

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Visión y alcance |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Problema

En un trabajo de grupo hace falta saber quién quedó a cargo de cada tarea y cuáles faltan terminar. Si eso se lleva de palabra o en un chat, se pierde.

## 2. Objetivo

Una aplicación web sencilla, en Java con Spring JdbcTemplate y MariaDB de XAMPP, donde el equipo:

- registra cada tarea con su responsable,
- ve la lista con el estado de cada una,
- marca una tarea como terminada,
- filtra por estado para ver solo lo pendiente o solo lo terminado.

## 3. Alcance

| Incluido | No incluido |
| :-- | :-- |
| Formulario de alta con validación | Usuarios y contraseñas |
| Listado con estado y botón «Marcar como terminada» | Editar o borrar tareas |
| Filtro Todos / PENDIENTE / TERMINADA | Fechas de entrega, prioridades |
| Tabla `tarea` en MariaDB de XAMPP | Publicarlo en internet |
| Pruebas automáticas y documentación | Volver una tarea terminada a pendiente |

## 4. Usuarios

Los integrantes del grupo, desde el navegador de la misma computadora donde corre la aplicación.
