# Tareas de un equipo

| Campo | Valor |
| :-- | :-- |
| Materia | Programación II · Temas 8 y 9 |
| Grupo | 10 |
| Integrantes | Rodrigo Sanchez |
| Proyecto | Saber quién quedó a cargo de cada tarea de un trabajo en grupo y cuáles faltan terminar |
| Tecnología | Java 17, Spring Boot 4.1 (JdbcTemplate + Thymeleaf), MariaDB de XAMPP, Maven |
| Versión | 1.0 |
| Fecha | 09/12/2026 |
| Estado | Terminado: 12 pruebas automáticas en verde y probado contra MariaDB |

## 1. Qué hace

| Parte | Qué hace |
| :-- | :-- |
| **Formulario** | Pide el nombre de la tarea y el responsable. Los dos campos son obligatorios. Al guardar, la tarea queda en estado **PENDIENTE** |
| **Listado** | Muestra id, tarea, responsable y estado. El botón **«Marcar como terminada»** pasa la tarea de PENDIENTE a TERMINADA y vuelve a cargar el listado |
| **Filtro** | **Todos**, **PENDIENTE** y **TERMINADA**. Con Todos se ve la lista completa; con un estado, el controlador recorre el ArrayList del repositorio con un `for` con índice y copia las coincidencias a otro ArrayList |
| **Base de datos** | Tabla `tarea` en MariaDB de XAMPP: `id` INT autoincremental (clave primaria), `nombre_tarea` VARCHAR(100), `responsable` VARCHAR(100), `estado` VARCHAR(20) |

## 2. Diagrama de clases

```mermaid
classDiagram
    class TareaControlador {
        -TareaRepositorio repositorio
        +TareaControlador(repositorio: TareaRepositorio)
        +listar(estado: String) ArrayList~Tarea~
        +registrar(nombreTarea: String, responsable: String) void
        +cambiarEstado(id: int) boolean
        -filtrarPorEstado(registros: ArrayList~Tarea~, estado: String) ArrayList~Tarea~
    }
    class TareaRepositorio {
        -JdbcTemplate jdbc
        +TareaRepositorio(jdbc: JdbcTemplate)
        +insertar(nombreTarea: String, responsable: String) void
        +listar() ArrayList~Tarea~
        +cambiarEstado(id: int) boolean
    }
    class Tarea {
        -int id
        -String nombreTarea
        -String responsable
        -String estado
        +Tarea(id, nombreTarea, responsable, estado)
        +getId() int
        +getNombreTarea() String
        +getResponsable() String
        +getEstado() String
    }
    TareaControlador ..> TareaRepositorio : llama al repositorio
    TareaControlador ..> Tarea : usa el modelo
    TareaRepositorio ..> Tarea : crea
```

Las tres clases son exactamente las del enunciado. `TareaWeb` es solo la pantalla: recibe lo que escribe el usuario y llama a `TareaControlador` (detalle en [03 · Arquitectura](documentacion/03-arquitectura.md)).

## 3. Cómo ejecutarlo

**Necesitan:** JDK 17 o más nuevo, XAMPP e IntelliJ IDEA (Community sirve) o NetBeans. Maven no hace falta instalarlo: el proyecto trae `mvnw`.

1. **XAMPP:** abran el Panel de control y den **Start** a **Apache** y **MySQL**.
2. **Base de datos:** entren a <http://localhost/phpmyadmin>, pestaña **SQL**, peguen el contenido de [`sql/tareas_equipo.sql`](sql/tareas_equipo.sql) y den **Continuar**. Se crea la base `tareas_equipo` con la tabla `tarea`.
3. **Abrir el proyecto:** en IntelliJ, **File → Open** y elijan la carpeta del proyecto (la que tiene `pom.xml`). Esperen a que descargue las dependencias (barra de abajo).
4. **Ejecutar:** abran `src/main/java/com/grupo10/tareas/TareasApplication.java` y den al ▶ verde junto a `main`.
5. **Usar:** abran <http://localhost:8080> en el navegador.

Desde la terminal, en vez de los pasos 3 y 4:

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

**Usuario y contraseña de MariaDB:** por defecto usa `root` sin contraseña, como viene XAMPP. Si le pusieron contraseña, cámbienla en `src/main/resources/application.properties` (`spring.datasource.password`).

**Pruebas automáticas** (no necesitan XAMPP, usan una base H2 en memoria):

```bash
./mvnw test                     # Windows: mvnw.cmd test
```

Si algo falla, miren [05 · Operación](documentacion/05-operacion.md) §3.

## 4. Para la defensa

1. Carguen **dos tareas** desde el formulario.
2. Den **«Marcar como terminada»** a una y miren cómo se recarga el listado.
3. Uno muestra el cambio en **phpMyAdmin**: base `tareas_equipo` → tabla `tarea` → **Examinar** (el estado pasó a TERMINADA).
4. El otro prueba el **filtro** (Todos, PENDIENTE, TERMINADA) y explica el `for` de `filtrarPorEstado`.

Para estudiar a fondo: **[DEFENSA.md](DEFENSA.md)** (cómo se hizo, cómo se conecta, cómo se corre, el `for` paso a paso y banco de preguntas). Guion corto: [10 · Guía de defensa](documentacion/10-guia-de-defensa.md).

## 5. Estructura

```
pom.xml                         dependencias (Spring Boot, JdbcTemplate, Thymeleaf, driver MariaDB)
mvnw, mvnw.cmd, .mvn/           Maven incluido: no hace falta instalarlo
sql/tareas_equipo.sql           script de la base y la tabla
src/main/java/com/grupo10/tareas/
  TareasApplication.java        punto de entrada (main)
  modelo/Tarea.java             el modelo
  repositorio/TareaRepositorio.java   SQL con JdbcTemplate
  controlador/TareaControlador.java   valida, llama al repositorio y filtra con el for
  web/TareaWeb.java             la pantalla: rutas / , /tareas y /tareas/{id}/terminar
src/main/resources/
  application.properties        conexión a MariaDB de XAMPP
  templates/index.html          formulario, filtro y listado (Thymeleaf)
  static/estilo.css             estilos
src/test/                       12 pruebas (JUnit 5 + H2)
documentacion/                  01 a 10
```

## 6. Documentación

| Documento | Contenido |
| :-- | :-- |
| [01 · Visión y alcance](documentacion/01-vision-y-alcance.md) | Problema, objetivo, alcance y lo que no se hace |
| [02 · Requisitos](documentacion/02-requisitos.md) | Requisitos funcionales (TAR-RF) y técnicos (TAR-RT) |
| [03 · Arquitectura](documentacion/03-arquitectura.md) | Capas, clases, base de datos, flujo de cada acción, decisiones |
| [04 · Seguridad](documentacion/04-seguridad.md) | Validaciones y SQL con parámetros |
| [05 · Operación](documentacion/05-operacion.md) | Instalar, ejecutar, entregar y qué hacer si algo falla |
| [06 · Manual de usuario](documentacion/06-manual-de-usuario.md) | La pantalla, paso a paso |
| [07 · Pruebas](documentacion/07-pruebas.md) | Pruebas automáticas, prueba manual y trazabilidad |
| [08 · Registro de cambios](documentacion/08-registro-de-cambios.md) | Historial |
| [09 · Glosario](documentacion/09-glosario.md) | Términos |
| [10 · Guía de defensa](documentacion/10-guia-de-defensa.md) | Guion, explicación del `for` y preguntas probables |
| [DEFENSA.md](DEFENSA.md) | **Guía de estudio completa:** cómo se hizo, cómo se conecta, cómo se corre, el `for` paso a paso y banco de preguntas |

## 7. Trabajar en grupo con Git

```bash
git clone <url-del-repositorio>
git pull                        # antes de empezar, traer lo último
git add . && git commit -m "Qué cambió"
git push                        # subir
```

Cada uno hace `git pull` antes de tocar algo y `git push` al terminar, para no pisarse.
