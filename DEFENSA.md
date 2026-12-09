# DEFENSA — Tareas de un equipo

> Guía de estudio completa para la defensa. Léanla de arriba a abajo **dos veces**, abran cada archivo que se menciona y practiquen en voz alta las partes marcadas con 🎤.
> Si solo tienen 10 minutos: lean §0, §6 (el `for`) y §10 (preguntas).

---

## 0. Resumen en 30 segundos 🎤

> «Hicimos una aplicación web en **Java con Spring Boot** que guarda las tareas de un trabajo en grupo en **MariaDB de XAMPP**. Tiene un **formulario** que pide la tarea y el responsable, un **listado** con el estado y el botón **Marcar como terminada**, y un **filtro** Todos / PENDIENTE / TERMINADA. Respetamos el diagrama: **Tarea** es el modelo, **TareaRepositorio** hace el SQL con **JdbcTemplate** y **TareaControlador** valida, llama al repositorio y filtra con un **for con índice** que copia las coincidencias a otro **ArrayList**.»

Apréndanse esto de memoria. Es la respuesta a «cuéntenme qué hicieron».

---

## 1. Qué pedía el enunciado y dónde está cada cosa

| Pedido del docente | Dónde lo hicimos | Cómo lo demuestran |
| :-- | :-- | :-- |
| Formulario con nombre de tarea y responsable | `templates/index.html` (tarjeta «Nueva tarea») | Lo llenan en vivo |
| Todos los campos obligatorios | `TareaControlador.registrar` (y `required` en el HTML) | Intentan guardar vacío: no deja |
| Al guardar, estado PENDIENTE | `TareaRepositorio.insertar` (el INSERT pone `PENDIENTE`) | Aparece amarillo en el listado |
| Listado con datos y estado | `index.html` (tabla) | Se ve en pantalla |
| Botón «Marcar como terminada» que cambia a TERMINADA y actualiza | `TareaWeb.terminar` → `TareaControlador.cambiarEstado` → `TareaRepositorio.cambiarEstado` | Lo tocan y se recarga |
| Filtro Todos, PENDIENTE, TERMINADA | `TareaControlador.listar` | Tocan los tres botones |
| Con un estado: `for` con índice sobre el ArrayList y coincidencias en otro ArrayList | `TareaControlador.filtrarPorEstado` | Lo explican (§6) |
| Tabla `tarea` en MariaDB de XAMPP con las 4 columnas | `sql/tareas_equipo.sql` | phpMyAdmin → Estructura |
| Clases del diagrama | `modelo/Tarea`, `repositorio/TareaRepositorio`, `controlador/TareaControlador` | Abren los archivos |
| El controlador valida y llama al repositorio | `TareaControlador.registrar` | Lo muestran en el código |
| El repositorio usa JdbcTemplate; `cambiarEstado` devuelve true si actualizó | `TareaRepositorio` | Lo muestran en el código |
| Proyecto comprimido + SQL + README con nombres y pasos | El .zip, `sql/`, `README.md` | Se entrega |

---

## 2. Cómo lo hicimos (el proceso, por si preguntan)

1. **Leímos el enunciado y el diagrama** y anotamos qué método hace qué (§1).
2. **Base de datos primero:** escribimos `sql/tareas_equipo.sql` con la tabla exacta del enunciado y lo corrimos en phpMyAdmin.
3. **Proyecto Spring Boot con Maven:** dependencias en `pom.xml`: `spring-boot-starter-web` (servidor web), `spring-boot-starter-thymeleaf` (páginas HTML), `spring-boot-starter-jdbc` (trae **JdbcTemplate**) y `mariadb-java-client` (el driver para hablar con MariaDB).
4. **Conexión:** pusimos la URL, el usuario y la contraseña de la base en `application.properties` (§4).
5. **Clases del diagrama, de abajo hacia arriba:**
   - `Tarea` (el modelo, solo datos y getters),
   - `TareaRepositorio` (el SQL),
   - `TareaControlador` (validar, llamar al repositorio, filtrar).
6. **Pantalla:** `TareaWeb` (recibe lo del navegador) + `index.html` + `estilo.css`.
7. **Pruebas automáticas:** 12 pruebas con JUnit 5 sobre una base H2 en memoria (§9).
8. **Prueba real:** cargamos tareas, marcamos una, la vimos cambiar en phpMyAdmin y probamos el filtro.
9. **Arreglo que encontramos probando:** la primera vez que se guardaba, el servidor ponía la sesión en la dirección (`/;jsessionid=…`) y salía un error 500. Lo arreglamos con `server.servlet.session.tracking-modes=cookie` en `application.properties`. (Si preguntan «¿tuvieron algún problema?», cuenten este. Queda muy bien.)
10. **Documentación** en `documentacion/` y subida a GitHub para trabajar en grupo.

---

## 3. Las capas: quién hace qué 🎤

```
Navegador
   │  (formulario, botón, filtro)
   ▼
TareaWeb ............ la pantalla: recibe y responde. NO valida, NO hace SQL
   │
   ▼
TareaControlador .... VALIDA, llama al repositorio y FILTRA con el for
   │
   ▼
TareaRepositorio .... hace el SQL con JdbcTemplate y CREA objetos Tarea
   │
   ▼
MariaDB (XAMPP) ..... base tareas_equipo, tabla tarea
```

**Para decirlo:** «Cada clase tiene una sola responsabilidad. La pantalla no sabe de SQL, el controlador no sabe de SQL y el repositorio no valida. Así, si mañana cambiamos la base de datos, solo tocamos el repositorio.»

**¿Por qué hay una clase `TareaWeb` que no está en el diagrama?**
> «Porque en Spring la clase que atiende las páginas tiene que devolver el nombre de la página (`"index"`), y el diagrama pide que `TareaControlador.listar` devuelva un `ArrayList<Tarea>`. Para que el controlador quede **exactamente** como el diagrama, separamos la parte web en `TareaWeb`.»

---

## 4. Cómo se conecta a la base de datos 🎤

### 4.1 El archivo de conexión

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/tareas_equipo
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=org.mariadb.jdbc.Driver
server.servlet.session.tracking-modes=cookie
```

| Parte | Significa |
| :-- | :-- |
| `jdbc:mariadb://` | Protocolo JDBC con el driver de MariaDB |
| `localhost` | La base está en la misma computadora |
| `3306` | El puerto de MySQL/MariaDB (el que muestra XAMPP) |
| `tareas_equipo` | El nombre de la base que crea el script |
| `root` y contraseña vacía | El usuario que trae XAMPP por defecto |

### 4.2 Quién crea el JdbcTemplate

Nosotros **no** hacemos `new JdbcTemplate(...)`. Spring Boot:

1. lee `application.properties`,
2. crea un **DataSource** (el «grifo» de conexiones, se llama HikariCP),
3. crea un **JdbcTemplate** con ese DataSource,
4. ve que `TareaRepositorio` tiene `@Repository` y un constructor que pide un `JdbcTemplate` → hace `new TareaRepositorio(jdbc)`,
5. ve que `TareaControlador` tiene `@Component` y pide un `TareaRepositorio` → hace `new TareaControlador(repositorio)`,
6. ve que `TareaWeb` tiene `@Controller` y pide un `TareaControlador` → hace `new TareaWeb(controlador)`.

Eso se llama **inyección de dependencias por constructor**. Es exactamente lo que dibuja el diagrama: `TareaRepositorio(jdbc: JdbcTemplate)` y `TareaControlador(repositorio: TareaRepositorio)`.

**Para decirlo:** «Spring lee la conexión de `application.properties`, arma el JdbcTemplate y se lo pasa al constructor del repositorio; el repositorio se lo pasa al controlador. Nosotros solo declaramos qué necesita cada clase.»

### 4.3 Si usan Laragon en vez de XAMPP

Es lo mismo: Laragon también tiene MySQL en el puerto 3306 con `root` sin contraseña. El código no cambia. Para la defensa el enunciado dice **XAMPP y phpMyAdmin**, así que ese día usen XAMPP (y apaguen Laragon para que no choquen en el 3306).

---

## 5. Recorrido por el código, archivo por archivo

### 5.1 `Tarea.java` (modelo)

```java
public class Tarea {
    private int id;
    private String nombreTarea;
    private String responsable;
    private String estado;

    public Tarea(int id, String nombreTarea, String responsable, String estado) { ... }
    public int getId() { return id; }
    public String getNombreTarea() { ... }
    public String getResponsable() { ... }
    public String getEstado() { ... }
}
```

- Atributos `private` = el «−» del diagrama. Métodos `public` = el «+».
- Solo tiene **getters**: una tarea no se modifica en memoria; el estado cambia en la base con un UPDATE y después se vuelve a leer.

### 5.2 `TareaRepositorio.java` (SQL con JdbcTemplate)

```java
@Repository
public class TareaRepositorio {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String TERMINADA = "TERMINADA";
    private JdbcTemplate jdbc;

    public TareaRepositorio(JdbcTemplate jdbc) { this.jdbc = jdbc; }
```

**insertar**
```java
public void insertar(String nombreTarea, String responsable) {
    jdbc.update("INSERT INTO tarea (nombre_tarea, responsable, estado) VALUES (?, ?, ?)",
            nombreTarea, responsable, PENDIENTE);
}
```
- `jdbc.update(...)` sirve para INSERT, UPDATE y DELETE.
- Los `?` se reemplazan, en orden, por `nombreTarea`, `responsable` y `"PENDIENTE"`.
- **Aquí** es donde se asigna PENDIENTE (lo pide el enunciado).
- No mandamos el `id`: lo pone la base sola por `AUTO_INCREMENT`.

**listar**
```java
public ArrayList<Tarea> listar() {
    List<Tarea> filas = jdbc.query(
            "SELECT id, nombre_tarea, responsable, estado FROM tarea ORDER BY id",
            (rs, numeroFila) -> new Tarea(
                    rs.getInt("id"),
                    rs.getString("nombre_tarea"),
                    rs.getString("responsable"),
                    rs.getString("estado")));
    return new ArrayList<>(filas);
}
```
- `jdbc.query(sql, rowMapper)` ejecuta el SELECT y, **por cada fila**, llama al `rowMapper`.
- El `rowMapper` es la lambda `(rs, numeroFila) -> new Tarea(...)`: lee las columnas del `ResultSet` (`rs`) y **crea** una `Tarea`. Esa es la flecha «crea» del diagrama.
- `jdbc.query` devuelve un `List`; lo pasamos a `ArrayList` porque el diagrama dice `ArrayList<Tarea>`.

**cambiarEstado**
```java
public boolean cambiarEstado(int id) {
    int filasActualizadas = jdbc.update(
            "UPDATE tarea SET estado = ? WHERE id = ? AND estado = ?",
            TERMINADA, id, PENDIENTE);
    return filasActualizadas > 0;
}
```
- `jdbc.update` **devuelve un int**: cuántas filas cambió.
- Si cambió 1 → `true`. Si cambió 0 → `false`. Así cumplimos «devuelve true si actualizó la fila».
- El `AND estado = 'PENDIENTE'` hace que una tarea ya terminada no se «actualice» otra vez: devuelve `false`.

### 5.3 `TareaControlador.java` (validar, llamar, filtrar)

**registrar** (valida)
```java
public void registrar(String nombreTarea, String responsable) {
    if (nombreTarea == null || nombreTarea.trim().isEmpty())
        throw new IllegalArgumentException("El nombre de la tarea es obligatorio.");
    if (responsable == null || responsable.trim().isEmpty())
        throw new IllegalArgumentException("El nombre del responsable es obligatorio.");
    if (nombreTarea.trim().length() > 100 || responsable.trim().length() > 100)
        throw new IllegalArgumentException("Cada campo admite hasta 100 caracteres.");
    repositorio.insertar(nombreTarea.trim(), responsable.trim());
}
```
- `trim()` quita los espacios de los extremos: así «   » cuenta como vacío.
- 100 caracteres porque las columnas son `VARCHAR(100)`.
- Si algo está mal **lanza una excepción** con el motivo; `TareaWeb` la atrapa y muestra el aviso rojo. Si está bien, **llama al repositorio**.

**listar(estado)**
```java
public ArrayList<Tarea> listar(String estado) {
    ArrayList<Tarea> registros = repositorio.listar();
    if (estado == null || estado.equals(TODOS)) return registros;
    if (!estado.equals("PENDIENTE") && !estado.equals("TERMINADA"))
        throw new IllegalArgumentException("Estado desconocido: ...");
    return filtrarPorEstado(registros, estado);
}
```
- Siempre pide **todas** al repositorio.
- Con «Todos» devuelve la lista completa, **sin filtrar** (lo pide el enunciado).
- Con un estado válido llama al filtro privado.

**cambiarEstado(id)**
```java
public boolean cambiarEstado(int id) {
    if (id <= 0) return false;
    return repositorio.cambiarEstado(id);
}
```

### 5.4 `TareaWeb.java` (la pantalla)

| Ruta | Método | Qué hace |
| :-- | :-- | :-- |
| `GET /` (y `/?estado=PENDIENTE`) | `inicio` | Llama a `controlador.listar(estado)`, calcula los contadores y muestra `index.html` |
| `POST /tareas` | `registrar` | Llama a `controlador.registrar(...)`; aviso verde o rojo; vuelve a `/` |
| `POST /tareas/{id}/terminar` | `terminar` | Llama a `controlador.cambiarEstado(id)`; aviso; vuelve a `/` con el mismo filtro |

Después de un POST siempre **redirige** a `/` (patrón Post-Redirect-Get): así, si apretan F5, no se guarda dos veces.

### 5.5 `index.html` (Thymeleaf)

- `th:each="t : ${tareas}"` → repite la fila por cada tarea.
- `th:text="${t.nombreTarea}"` → llama a `getNombreTarea()`.
- `th:if="${t.estado == 'PENDIENTE'}"` → el botón solo aparece en las pendientes.
- `th:text` escapa el texto: si alguien escribe `<script>`, se ve como texto y no se ejecuta.

---

## 6. EL FOR (lo más importante de la defensa) 🎤🎤🎤

```java
private ArrayList<Tarea> filtrarPorEstado(ArrayList<Tarea> registros, String estado) {
    ArrayList<Tarea> coincidencias = new ArrayList<>();      // 1
    for (int i = 0; i < registros.size(); i++) {             // 2
        Tarea tarea = registros.get(i);                      // 3
        if (tarea.getEstado().equals(estado)) {              // 4
            coincidencias.add(tarea);                        // 5
        }
    }
    return coincidencias;                                    // 6
}
```

### 6.1 Línea por línea

1. **Creo otro ArrayList vacío** para guardar las que coinciden. La lista original no se toca.
2. **El for con índice** tiene tres partes:
   - `int i = 0` → empiezo en la posición 0 (la primera).
   - `i < registros.size()` → sigo mientras `i` sea menor que la cantidad. Si hay 3 tareas, las posiciones son 0, 1 y 2.
   - `i++` → al final de cada vuelta, `i` sube en 1.
3. **`registros.get(i)`** → saco la tarea que está en la posición `i`.
4. **Comparo** su estado con el elegido usando **`equals`**.
5. **Si coincide**, la agrego con `add` al ArrayList nuevo.
6. Al terminar el for, **devuelvo** la lista nueva.

### 6.2 Prueba de escritorio (háganla en la pizarra)

`registros = [ T1 PENDIENTE, T2 TERMINADA, T3 PENDIENTE ]`, `estado = "PENDIENTE"`, `registros.size() = 3`

| Vuelta | `i` | ¿`i < 3`? | `registros.get(i)` | `getEstado().equals("PENDIENTE")` | `coincidencias` |
| :-: | :-: | :-: | :-- | :-: | :-- |
| 1 | 0 | sí | T1 · PENDIENTE | **true** → add | [T1] |
| 2 | 1 | sí | T2 · TERMINADA | false | [T1] |
| 3 | 2 | sí | T3 · PENDIENTE | **true** → add | [T1, T3] |
| — | 3 | **no** → sale del for | — | — | **[T1, T3]** |

Con `estado = "TERMINADA"` el resultado es `[T2]`. Con «Todos» **no se entra** a este método.

### 6.3 Lo que van a decir 🎤

> «Cuando el usuario elige PENDIENTE o TERMINADA, `listar` pide todas las tareas al repositorio y llama a `filtrarPorEstado`. Ahí creamos un ArrayList nuevo vacío. El for empieza con `i` en cero porque las posiciones de un ArrayList empiezan en cero, y sigue mientras `i` sea menor que `size()`, porque la última posición es `size()` menos uno. En cada vuelta sacamos la tarea de la posición `i` con `get(i)` y comparamos su estado con el elegido usando `equals`, porque en Java los String se comparan por contenido con `equals` y no con `==`. Si coincide, la agregamos con `add`. Al final devolvemos la lista nueva y la original queda igual. Con Todos no se filtra: se devuelve la lista completa.»

### 6.4 Preguntas trampa sobre el for

| Pregunta | Respuesta |
| :-- | :-- |
| ¿Por qué `<` y no `<=`? | Con `<=` la última vuelta haría `get(3)` en una lista de 3 → `IndexOutOfBoundsException` |
| ¿Por qué empieza en 0? | Las posiciones de un ArrayList empiezan en 0 |
| ¿Qué pasa si la lista está vacía? | `size()` es 0, la condición `0 < 0` es falsa desde el inicio y devuelve la lista vacía. En pantalla dice «No hay tareas con estado …» |
| ¿Y con `==`? | `==` compara si son el **mismo objeto** en memoria; dos textos iguales pueden ser objetos distintos y daría `false`. `equals` compara las letras |
| ¿Por qué otro ArrayList y no borrar de la lista original? | Lo pide el enunciado; además, si borras mientras recorres por índice, los elementos se corren y te saltas uno |
| ¿Por qué no un for-each? | El enunciado pide **for con índice** |
| ¿Podrían filtrar con SQL (`WHERE estado = ?`)? | Sí, sería más eficiente, pero el enunciado pide recorrer el ArrayList con un for |
| ¿Por qué `filtrarPorEstado` es `private`? | Solo lo usa `listar`, dentro de la misma clase (el «−» del diagrama) |
| ¿Qué complejidad tiene? | O(n): recorre cada tarea una vez |
| ¿Cómo lo escribirían con for-each? | `for (Tarea tarea : registros) { if (...) coincidencias.add(tarea); }` (pero no es lo que pidieron) |

---

## 7. Qué pasa al apretar cada botón (de punta a punta) 🎤

### 7.1 Guardar
1. El navegador manda `POST /tareas` con `nombreTarea` y `responsable`.
2. `TareaWeb.registrar` llama a `controlador.registrar(nombreTarea, responsable)`.
3. El controlador **valida**. Si falla → excepción → aviso rojo.
4. Si está bien → `repositorio.insertar(...)` → `INSERT ... VALUES (?, ?, 'PENDIENTE')`.
5. `TareaWeb` redirige a `/` con el aviso «Tarea guardada como PENDIENTE.».
6. `GET /` → `controlador.listar("Todos")` → `repositorio.listar()` → SELECT → la tabla muestra la tarea nueva.

### 7.2 Marcar como terminada
1. `POST /tareas/5/terminar`.
2. `controlador.cambiarEstado(5)` → `repositorio.cambiarEstado(5)`.
3. `UPDATE tarea SET estado='TERMINADA' WHERE id=5 AND estado='PENDIENTE'` → 1 fila → `true`.
4. Aviso «Tarea marcada como TERMINADA.» y se **recarga** el listado (eso es «actualiza el listado»).
5. En phpMyAdmin, F5 en la tabla `tarea` → la fila 5 dice TERMINADA.

### 7.3 Filtrar
1. Clic en PENDIENTE → `GET /?estado=PENDIENTE`.
2. `controlador.listar("PENDIENTE")` → todas del repositorio → `filtrarPorEstado` → solo las pendientes.

---

## 8. Cómo correrlo (para el día de la defensa)

### 8.1 Antes de salir de casa
- [ ] Proyecto en la laptop que van a llevar: `git pull` para tener lo último.
- [ ] JDK 17 o más (IntelliJ trae uno: **File → Project Structure → SDK**, elijan el 21).
- [ ] XAMPP instalado. Si tienen Laragon, apáguenlo (los dos usan el puerto 3306).
- [ ] Probar todo una vez completo con XAMPP.

### 8.2 En la defensa, paso a paso
1. **XAMPP** → Start en **Apache** y **MySQL** (los dos en verde).
2. **phpMyAdmin** (<http://localhost/phpmyadmin>) → pestaña **SQL** → pegar `sql/tareas_equipo.sql` → **Continuar**.
   - Si la base ya existe y tiene datos de prueba: tabla `tarea` → **Operaciones → Vaciar la tabla (TRUNCATE)**, para que los id empiecen en 1.
3. **IntelliJ** → abrir `TareasApplication.java` → ▶ junto a `main`. En la consola debe salir `Started TareasApplication`.
4. Navegador → <http://localhost:8080>.
5. Dejen abiertas tres cosas: la app, phpMyAdmin en la tabla `tarea` y `TareaControlador.java` en el método `filtrarPorEstado`.

### 8.3 Si algo falla en vivo
| Ven esto | Hagan esto |
| :-- | :-- |
| `Connection refused` / `Socket fail to connect` | MySQL apagado → Start en XAMPP |
| `Unknown database 'tareas_equipo'` | Corran el script SQL |
| `Access denied for user 'root'` | Pongan la contraseña en `spring.datasource.password` |
| `Port 8080 was already in use` | Ya hay otra copia corriendo: deténganla (■ rojo en IntelliJ) |
| MySQL de XAMPP no arranca | Laragon u otro MySQL usa el 3306: apáguenlo |
| Todo en rojo en IntelliJ | Clic derecho en `pom.xml` → **Maven → Reload project** |
| Página «Whitelabel Error Page» | Miren la consola de IntelliJ: la primera línea con `Caused by` dice el motivo |

---

## 9. Las pruebas automáticas

- Se corren con `mvnw.cmd test` o, en IntelliJ, clic derecho en `src/test/java` → **Run 'All Tests'**.
- Usan **H2**, una base en memoria que imita a MariaDB, así que no necesitan XAMPP.
- **12 pruebas**: validación de campos, PENDIENTE al guardar, `cambiarEstado` true y false, filtro Todos/PENDIENTE/TERMINADA, estado inventado, inyección SQL, y la pantalla completa con el flujo de la defensa.

**Para decirlo:** «Además de probarlo a mano, tenemos 12 pruebas automáticas. Por ejemplo, `filtroPendiente` carga tres tareas, termina la segunda y comprueba que el filtro devuelve la 1 y la 3.»

---

## 10. Banco de preguntas (con respuesta)

### Java y POO
| Pregunta | Respuesta |
| :-- | :-- |
| ¿Qué es un constructor? | El método que se ejecuta al hacer `new`; inicializa los atributos. Se llama igual que la clase y no devuelve nada |
| ¿Por qué los atributos son `private`? | Encapsulamiento: solo se leen con los getters, nadie los cambia desde afuera |
| ¿Qué es un ArrayList? | Una lista que crece sola. `add` agrega, `get(i)` lee la posición `i`, `size()` da la cantidad |
| ¿Diferencia entre `List` y `ArrayList`? | `List` es la interfaz; `ArrayList` es una implementación. `jdbc.query` devuelve `List` y lo convertimos a `ArrayList` |
| ¿Qué es una excepción? | Un error que corta el método. Usamos `IllegalArgumentException` para avisar que un dato está mal |
| ¿Qué es una lambda? | Una función corta sin nombre. `(rs, numeroFila) -> new Tarea(...)` es el RowMapper |
| ¿Qué significa `static final`? | Constante: `PENDIENTE` y `TERMINADA` no cambian y son de la clase |

### JdbcTemplate y base de datos
| Pregunta | Respuesta |
| :-- | :-- |
| ¿Qué es JdbcTemplate? | Clase de Spring que ejecuta SQL por nosotros: abre la conexión, prepara la sentencia con los `?`, ejecuta, cierra y convierte el resultado |
| ¿Diferencia entre `update` y `query`? | `update` para INSERT/UPDATE/DELETE y devuelve filas afectadas; `query` para SELECT y devuelve una lista |
| ¿Qué es un RowMapper? | La función que convierte cada fila del resultado en un objeto `Tarea` |
| ¿Qué es JDBC? | El estándar de Java para hablar con bases de datos. El driver de MariaDB lo implementa |
| ¿Qué es el driver? | La librería `mariadb-java-client` que sabe hablar el protocolo de MariaDB |
| ¿Por qué `?` y no concatenar el texto? | Para evitar **inyección SQL**: los valores viajan aparte y nunca se interpretan como SQL |
| ¿Qué es inyección SQL? | Escribir SQL en un campo para que la base lo ejecute, por ejemplo `'); DROP TABLE tarea; --`. Con `?` se guarda como texto |
| ¿Qué hace `AUTO_INCREMENT`? | La base pone el id sola: 1, 2, 3… |
| ¿Qué es una clave primaria? | La columna que identifica cada fila sin repetirse: `id` |
| ¿Por qué `VARCHAR(100)`? | Texto de hasta 100 caracteres. Por eso validamos 100 en el controlador |
| ¿Dónde se guarda la conexión? | `application.properties` |
| ¿Qué es phpMyAdmin? | La página de XAMPP para ver y editar la base desde el navegador |
| ¿MariaDB o MySQL? | XAMPP trae MariaDB, que es un derivado de MySQL y compatible. En el panel aparece como «MySQL» |

### Spring
| Pregunta | Respuesta |
| :-- | :-- |
| ¿Qué es Spring Boot? | Un framework que arma la aplicación: crea los objetos, los conecta, configura la base y levanta un servidor web (Tomcat) en el puerto 8080 |
| ¿Qué hacen `@Repository`, `@Component`, `@Controller`? | Le dicen a Spring que cree un objeto de esa clase y lo inyecte donde se necesite |
| ¿Qué es la inyección de dependencias? | Que cada clase reciba por el constructor lo que necesita en vez de crearlo ella |
| ¿Qué es Thymeleaf? | Plantillas HTML con atributos `th:` que Spring llena con los datos |
| ¿Qué es `@GetMapping` / `@PostMapping`? | Qué método atiende cada dirección: GET para ver, POST para enviar datos |
| ¿Por qué redirigen después de guardar? | Patrón Post-Redirect-Get: si recargan la página no se vuelve a guardar |
| ¿Qué es Maven? | La herramienta que descarga las librerías del `pom.xml` y compila. `mvnw` la trae incluida |

### Del proyecto
| Pregunta | Respuesta |
| :-- | :-- |
| ¿Dónde se valida? | `TareaControlador.registrar` |
| ¿Dónde se pone PENDIENTE? | `TareaRepositorio.insertar` |
| ¿Dónde se crea `Tarea`? | `TareaRepositorio.listar`, en el RowMapper |
| ¿Qué devuelve `cambiarEstado` si la tarea ya estaba terminada? | `false`, porque el UPDATE tiene `AND estado = 'PENDIENTE'` y no cambia ninguna fila |
| ¿Qué pasa si escribo solo espacios? | `trim()` los quita, queda vacío y se rechaza |
| ¿Y si tocan el botón dos veces rápido? | La segunda vez el UPDATE no cambia filas y sale «No se cambió…» |
| ¿Se puede volver una tarea a PENDIENTE? | No está pedido. Se haría con otro UPDATE en el repositorio y otro método en el controlador |
| ¿Cómo agregarían «eliminar»? | `jdbc.update("DELETE FROM tarea WHERE id = ?", id)` en el repositorio, un método en el controlador y un botón |
| ¿Qué tuvieron difícil? | El error 500 al guardar por el `;jsessionid` en la dirección (§2 punto 9) |

---

## 11. Reparto y guion de la demostración (5 minutos)

| Min | Quién | Qué hace | Qué dice 🎤 |
| :-- | :-- | :-- | :-- |
| 0:00 | A | Presenta | El resumen de §0 |
| 0:40 | A | Carga «Diagrama de clases» / «Ana» | «El controlador valida los dos campos y el repositorio hace el INSERT con estado PENDIENTE» |
| 1:10 | A | Carga «Script SQL» / «Luis» | «Ya tenemos dos tareas pendientes» |
| 1:30 | A | Intenta guardar vacío | «Los dos campos son obligatorios» |
| 1:50 | A | «Marcar como terminada» en la 1 | «cambiarEstado hace el UPDATE con JdbcTemplate; devuelve true porque actualizó una fila, y se recarga el listado» |
| 2:20 | A | phpMyAdmin → `tarea` → F5 | «Aquí se ve en la base: la tarea 1 pasó a TERMINADA» |
| 2:50 | B | Filtro PENDIENTE, TERMINADA, Todos | «Con Todos se ve la lista completa; con un estado recorremos el ArrayList con un for con índice» |
| 3:20 | B | Abre `filtrarPorEstado` | Explicación de §6.3 + la prueba de escritorio de §6.2 |
| 4:30 | Los dos | Preguntas | §10 |

**Regla de oro:** si no saben algo, digan qué parte del código lo hace y ábranla. Mostrar el código vale más que adivinar.

---

## 12. Ejercicios para practicar (háganlos antes)

1. Sin mirar, escriban el `for` de `filtrarPorEstado` en un papel.
2. Hagan la prueba de escritorio con `[T1 TERMINADA, T2 TERMINADA, T3 PENDIENTE, T4 TERMINADA]` y filtro TERMINADA. (Resultado: `[T1, T2, T4]`.)
3. Cambien `<` por `<=`, ejecuten, filtren y miren el error en la consola. Vuelvan a dejarlo como estaba.
4. Cambien `.equals(estado)` por `== estado` y prueben el filtro. ¿Qué pasa? (Puede no encontrar nada: compara objetos, no texto.) Vuelvan a dejarlo.
5. En phpMyAdmin hagan a mano `UPDATE tarea SET estado='PENDIENTE' WHERE id=1;` y recarguen la app.
6. Expliquen en voz alta, sin leer, qué pasa desde que tocan «Guardar» hasta que aparece la fila (§7.1).
7. Escriban en papel el UPDATE de `cambiarEstado` y expliquen por qué tiene `AND estado = 'PENDIENTE'`.
8. Digan qué hace cada línea de `application.properties`.

---

## 13. Chuleta de una página

- **Clases:** `Tarea` (datos) · `TareaRepositorio` (SQL, JdbcTemplate) · `TareaControlador` (valida, filtra) · `TareaWeb` (pantalla).
- **SQL:** INSERT con PENDIENTE · SELECT con RowMapper → `new Tarea` · UPDATE … `WHERE id=? AND estado='PENDIENTE'` → `filas > 0`.
- **For:** lista nueva → `for (int i = 0; i < size(); i++)` → `get(i)` → `equals` → `add` → return. Todos = sin filtrar.
- **Conexión:** `application.properties` → Spring crea JdbcTemplate → constructor del repositorio → constructor del controlador.
- **Correr:** XAMPP MySQL → script SQL → ▶ TareasApplication → localhost:8080.
- **Seguridad:** `?` contra inyección SQL · `trim` y 100 caracteres · Thymeleaf escapa el HTML.
- **Pruebas:** 12, JUnit 5 + H2.
