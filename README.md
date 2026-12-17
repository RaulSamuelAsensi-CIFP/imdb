# imdb_dwes

Proyecto del módulo **Desarrollo Web en Entorno Servidor** (2.º DAW). Versión reducida de IMDb con Spring Boot, JPA, Thymeleaf y MariaDB.

**Autor:** Raúl Samuel Asensi González

**Entrega actual:** `entrega-ut3`

## Modelo de clases

Este es el modelo de clases del enunciado general. IntelliJ y GitHub lo dibujan a partir de este bloque.

```mermaid
classDiagram
  direction LR
  class Movie {
    Integer id
    String name
    Integer year
    Float rating
    String posterUrl
  }
  class Director {
    Integer id
    String firstName
    String lastName
  }
  class Genre {
    Integer id
    String name
  }
  class Actor {
    Integer id
    String firstName
    String lastName
    Gender gender
  }
  class Role {
    Integer id
    String characterName
  }
  class Gender {
    <<enumeration>>
    M
    F
  }
  class User {
    Long id
    String username
    String email
    String password
    UserRole userRole
    boolean active
    LocalDateTime createdAt
  }
  class UserRole {
    <<enumeration>>
    USER
    ADMIN
  }
  class Comment {
    Long id
    String text
    LocalDateTime createdAt
    LocalDateTime updatedAt
  }
  class MovieList {
    Long id
    String name
    String description
    LocalDateTime createdAt
  }
  Movie "1..*" -- "1..*" Director : dirigida por
  Movie "*" -- "1..*" Genre : clasificada en
  Actor "1" -- "*" Role : interpreta
  Movie "1" -- "*" Role : reparto
  Actor ..> Gender
  User ..> UserRole
  User "1" -- "*" Comment : escribe
  Movie "1" -- "*" Comment : recibe
  User "1" -- "*" MovieList : crea
  MovieList "*" --> "*" Movie : contiene
```

## Cómo arrancar

1. Requisitos: Java 21, MariaDB arrancado en `localhost:3306` e IntelliJ IDEA.
2. Ejecuta `imdb_dwes_entidades.sql` en HeidiSQL o en el panel *Database* de IntelliJ para crear la base de datos `imdb_dwes` desde cero.
3. Revisa `src/main/resources/application.properties` y ajusta `spring.datasource.username` y `spring.datasource.password` a tu MariaDB local.
4. Arranca la clase principal `org.fhu86918.imdb.ImdbApplication` una vez: Hibernate crea las tablas restantes (`users`, `comments`, `movie_lists`, `movie_lists_movies` y tablas intermedias) y Spring carga automáticamente `src/main/resources/imdb_dwes_relaciones.sql`.
5. Ejecuta `imdb_dwes_pruebas.sql` en tu cliente de MariaDB para cargar los usuarios, comentarios y listas de prueba.
6. Con la aplicación en marcha, abre `http://localhost:8080/` en el navegador.

## Qué hace

### Entrega 1 · UT2

- Modelo de datos mapeado con Spring Data JPA y repositorios de acceso a datos sobre MariaDB.

### Entrega 2 · UT3 y UT4

| Ruta | Descripción |
| :--- | :--- |
| `GET /` | Portada con el Top 10 de películas mejor valoradas (CU-01) |
| `GET /movies/{id}` | Ficha de película con cartel, datos, géneros, directores, reparto y comentarios (CU-03) |
| `GET /actors/{id}` | Ficha de actor con su filmografía ordenada por año y el papel en cada película (CU-04) |
| `GET /directors/{id}` | Ficha de director con las películas que dirigió ordenadas por año (CU-05) |
| `GET /lists/{id}` | Detalle de una lista por su id con su descripción, dueño y películas ordenadas por título (CU-12) |

## Cómo se prueba

Comprobaciones realizadas en el navegador con **F12 › Red** sobre una base de datos recién creada con `imdb_dwes_entidades.sql`, primer arranque e `imdb_dwes_pruebas.sql`:

| N.º | Abre | Resultado esperado | Resultado |
| :---: | :--- | :--- | :---: |
| 1 | `/` | 10 películas, de *Godfather, The* (9.0) a *Garden State* (8.3); *Reservoir Dogs* (8.3) queda fuera por el desempate y las dos sin nota no aparecen | OK |
| 2 | `/movies/207992` | *Matrix, The* (1999, 8.5), Action, Sci-Fi y Thriller, Andy y Larry Wachowski enlazados, 36 papeles y 3 comentarios en orden: `luis` (editado), «Usuario dado de baja» y `ana` con `<b>Imprescindible</b>` visible tal cual | OK |
| 3 | `/movies/30959` | *Batman Begins* (2005), «Sin nota» y mensaje de que no hay comentarios | OK |
| 4 | `/actors/22591` | Kevin Bacon: 9 películas de *Animal House* (1978, Chip Diller) a *Mystic River* (2003, Sean Devine) | OK |
| 5 | `/directors/78273` | Quentin Tarantino: *Reservoir Dogs* (1992), *Pulp Fiction* (1994), *Kill Bill: Vol. 1* (2003) y *Kill Bill: Vol. 2* (2004) | OK |
| 6 | `/lists/1` | «Ciencia ficción» de `ana`, con su descripción y 6 películas de *Aliens* a *Vanilla Sky* | OK |
| 7 | `/movies/9999`, `/actors/9999`, `/lists/999`, `/no/existe` y `/movies/abc` | Códigos 404, 404, 404, 404 y 400 en F12 › Red, cada uno con su página de error propia, cabecera y pie | OK |

## Decisiones y limitaciones

### 1. El viaje de `GET /movies/9999` hasta el 404

El navegador envía `GET /movies/9999`, que el `DispatcherServlet` dirige a `MovieController.detail(9999, model)`. Este llama a `MovieService.findDetail(9999)` (`MovieServiceImpl`), que busca en `MovieRepository.findById(9999)` y, al obtener un `Optional` vacío, lanza `NoEncontradoException`. La excepción la intercepta `ManejadorErrores.noEncontrado()` (`@ControllerAdvice`), que fija el código HTTP 404 con `@ResponseStatus(HttpStatus.NOT_FOUND)` y devuelve la plantilla `error/404`.

### 2. DTO en lugar de entidades en el controlador

Los controladores solo reciben DTO (`record` del paquete `org.fhu86918.imdb.dto`) para desacoplar la capa web del modelo de base de datos y pasar a Thymeleaf solo los datos ya preparados. Si el controlador pusiera la entidad `Movie` en el `Model` con `spring.jpa.open-in-view=false`, al renderizar la plantilla e intentar acceder a relaciones `LAZY` (como géneros, directores, reparto o comentarios) la sesión de Hibernate ya estaría cerrada y lanzaría `LazyInitializationException`.

### 3. Dónde se leen el reparto y los comentarios

El reparto y los comentarios se leen dentro de `MovieServiceImpl.findDetail(Integer id)` mediante `RoleRepository.findByMovieIdOrderByActorLastNameAsc(id)` y `CommentRepository.findByMovieIdOrderByCreatedAtDesc(id)`, accediendo a `r.getActor()` y `c.getUser()` para construir `RoleSummary` y `CommentSummary`. No se produce `LazyInitializationException` porque el método lleva `@Transactional(readOnly = true)`, manteniendo abierta la sesión de Hibernate hasta construir el DTO completo.

### 4. Interfaz, implementación e inyección por constructor

Dividir cada servicio en interfaz (`MovieService`, `ActorService`, `DirectorService`, `MovieListService`) e implementación `@Service` (`*ServiceImpl`) hace que los controladores dependan de un contrato y no de una clase concreta, facilitando cambios futuros o pruebas aisladas. Pasar los repositorios por el constructor a atributos `final` garantiza que el servicio no puede instanciarse sin sus dependencias y deja explícito todo lo que necesita.

### 5. El comentario con `<b>`: `th:text` frente a `th:utext`

En la ficha de Matrix, el comentario de `ana` muestra literalmente `<b>Imprescindible</b>` porque `templates/movies/detail.html` pinta el texto con `th:text`, que escapa automáticamente los caracteres especiales de HTML. Si se utilizase `th:utext`, el navegador interpretaría el HTML y pondría la palabra en negrita; si cualquier usuario pudiera escribir comentarios, eso abriría una vulnerabilidad XSS que permitiría inyectar código `<script>` ejecutable en el navegador de otros usuarios.

### 6. Fragmentos y cómo añadir un enlace al menú

En `templates/fragmentos.html` se definen tres fragmentos usados en todas las plantillas mediante `th:replace`: `cabeza(titulo)` (el único que recibe parámetro, para personalizar el `<title>`), `cabecera` y `pie`. Si mañana hubiera que añadir un enlace *Mis listas* al menú de navegación de toda la aplicación, solo habría que modificar un único fichero: `templates/fragmentos.html`, dentro del fragmento `cabecera`.

### Limitaciones

- Ninguna dentro del alcance de la entrega 2: las cinco páginas de consulta, los fragmentos y las páginas de error funcionan según las comprobaciones.

## Uso de IA

<!-- Indica aquí tu declaración de uso de IA conforme a las normas de la profesora y borra este comentario. -->

## Uso de IA

He utilizado la IA en primer lugar, para resolver errores que no tenían que ver con código mal aplicado, como sale en algunos commits de 'fix', por ejemplo, y en segundo lugar para toda la documentación textual(básicamente el README.md).