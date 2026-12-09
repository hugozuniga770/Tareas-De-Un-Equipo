-- Tareas de un equipo · Programación II · Grupo 10
-- Ejecutar en phpMyAdmin de XAMPP (pestaña SQL) o con:  mysql -u root < sql/tareas_equipo.sql   (desde C:\xampp\mysql\bin)

CREATE DATABASE IF NOT EXISTS tareas_equipo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE tareas_equipo;

CREATE TABLE IF NOT EXISTS tarea (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nombre_tarea VARCHAR(100) NOT NULL,
  responsable  VARCHAR(100) NOT NULL,
  estado       VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE'
);

-- Para la defensa: las dos tareas se cargan desde el formulario.
-- Si quieren datos de prueba, quiten los dos guiones de estas líneas:
-- INSERT INTO tarea (nombre_tarea, responsable, estado) VALUES ('Diagrama de clases', 'Ana', 'PENDIENTE');
-- INSERT INTO tarea (nombre_tarea, responsable, estado) VALUES ('Script SQL', 'Luis', 'TERMINADA');
