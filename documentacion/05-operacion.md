# 05 · Operación

| Campo | Valor |
| :-- | :-- |
| Proyecto | Tareas de un equipo (Grupo 10, Programación II) |
| Documento | Instalación, ejecución y entrega |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Responsable | Rodrigo Sanchez |

## 1. Requisitos

| Programa | Versión | Para qué |
| :-- | :-- | :-- |
| JDK | 17 o más nuevo | Compilar y ejecutar |
| XAMPP | Cualquiera reciente (trae MariaDB 10.4 o más) | La base de datos y phpMyAdmin |
| IntelliJ IDEA Community o NetBeans | — | Abrir y ejecutar el proyecto |
| Maven | No hace falta | El proyecto trae `mvnw` / `mvnw.cmd` |

## 2. Instalar y ejecutar

1. XAMPP → **Start** en Apache y MySQL.
2. phpMyAdmin (<http://localhost/phpmyadmin>) → pestaña **SQL** → pegar `sql/tareas_equipo.sql` → **Continuar**. También sirve **Importar** y elegir el archivo.
3. IntelliJ → **File → Open** → la carpeta con `pom.xml` → esperar que termine de cargar Maven.
4. Ejecutar `TareasApplication` (▶ junto a `main`). En la consola debe salir `Started TareasApplication`.
5. Navegador: <http://localhost:8080>.

Terminal: `mvnw.cmd spring-boot:run` (Windows) o `./mvnw spring-boot:run` (Mac/Linux).

## 3. Si algo falla

| Síntoma | Causa | Qué hacer |
| :-- | :-- | :-- |
| `Could not connect` / `Connection refused` / `Socket fail to connect to localhost` | MySQL de XAMPP apagado | Start en MySQL |
| `Unknown database 'tareas_equipo'` | No se corrió el script | Paso 2 |
| `Table 'tareas_equipo.tarea' doesn't exist` | Script incompleto | Correr de nuevo `sql/tareas_equipo.sql` |
| `Access denied for user 'root'` | root tiene contraseña | Ponerla en `spring.datasource.password` de `application.properties` |
| `Port 8080 was already in use` | Otra app usa el 8080 (otra copia del proyecto o Tomcat de XAMPP) | Detener la otra, o cambiar `server.port=8081` y abrir <http://localhost:8081> |
| MySQL de XAMPP no arranca | Otro MySQL usa el puerto 3306 | Detener el otro servicio, o cambiar el puerto en XAMPP y en `spring.datasource.url` |
| IntelliJ marca todo en rojo | Maven no terminó de cargar | Clic derecho en `pom.xml` → **Maven → Reload project** |
| `release version 17 not supported` | JDK viejo | **File → Project Structure → SDK** y elegir 17 o más |

## 4. Entrega

El docente pide el proyecto comprimido con el SQL y el README. El .zip tiene: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `src/`, `sql/`, `documentacion/` y `README.md` (sin `target/` ni `.idea/`).

Para armarlo de nuevo desde el repositorio: **Code → Download ZIP** en GitHub, o comprimir la carpeta después de borrar `target/` y `.idea/`.
