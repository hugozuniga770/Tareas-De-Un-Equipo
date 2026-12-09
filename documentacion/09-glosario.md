# 09 · Glosario

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Glosario |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

| Término | Significado |
| :-- | :-- |
| **ArrayList** | Lista de Java que crece sola; se recorre con `get(i)` y `size()` |
| **for con índice** | `for (int i = 0; i < lista.size(); i++)`: recorre la lista por posición, de 0 a `size() - 1` |
| **JdbcTemplate** | Clase de Spring que ejecuta SQL: abre y cierra la conexión, pasa los parámetros `?` y convierte el resultado. `update` para INSERT/UPDATE (devuelve filas afectadas) y `query` para SELECT |
| **RowMapper** | La función que convierte una fila del `ResultSet` en un objeto (aquí, `new Tarea(...)`) |
| **JDBC** | La forma estándar de Java de hablar con una base de datos; el driver de MariaDB la implementa |
| **MariaDB** | La base de datos que trae XAMPP (en el panel aparece como «MySQL») |
| **phpMyAdmin** | Página de XAMPP para ver y editar la base desde el navegador |
| **Spring Boot** | Arma la aplicación: crea los objetos, los conecta y levanta el servidor web en el puerto 8080 |
| **Inyección de dependencias** | Spring pasa por el constructor lo que cada clase necesita (`JdbcTemplate` al repositorio, el repositorio al controlador) |
| **Thymeleaf** | Plantillas HTML con atributos `th:` que Spring llena con los datos |
| **PENDIENTE / TERMINADA** | Los dos estados de una tarea. Toda tarea nace PENDIENTE |
| **Maven / mvnw** | Herramienta que descarga las librerías del `pom.xml` y compila; `mvnw` la trae incluida |
| **H2** | Base de datos en memoria que se usa solo en las pruebas |
