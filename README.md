# imdb_dwes

Proyecto del módulo **Desarrollo Web en Entorno Servidor** (2.º DAW). Versión reducida de IMDb con Spring Boot, JPA y MariaDB.

**Autor o autora:** <Tu nombre y apellidos>

**Entrega actual:** `entrega-ut2`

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
2. Ejecuta el script `imdb_dwes_entidades.sql` en HeidiSQL o desde el panel *Database* de IntelliJ (*SQL Scripts › Run SQL Script...*) para crear la base de datos `imdb_dwes` con las cuatro tablas iniciales (`actors`, `directors`, `genres` y `movies`).
3. Abre `src/main/resources/application.properties` y ajusta `spring.datasource.username` y `spring.datasource.password` a las credenciales de tu servidor MariaDB local. Asegúrate de que `imdb_dwes_relaciones.sql` está en `src/main/resources/`.
4. Ejecuta la clase principal `com.fhu86918.imdb.ImdbApplication` en IntelliJ. Hibernate creará las tablas restantes, Spring cargará automáticamente `imdb_dwes_relaciones.sql` y la consola imprimirá las 10 comprobaciones numeradas antes de terminar con código 0.

## Qué hace

### Entrega 1 · UT2

- Mapea con Spring Data JPA las 8 entidades del dominio (`Movie`, `Director`, `Genre`, `Actor`, `Role`, `User`, `Comment` y `MovieList`) y los 2 enumerados (`Gender` y `UserRole`) en `com.fhu86918.imdb.model`, con todas sus relaciones, claves `IDENTITY`, colecciones `Set`, restricciones de unicidad, longitudes y cascadas.
- Define un repositorio `JpaRepository` por entidad en `com.fhu86918.imdb.repository` con métodos de consulta derivados.
- Incluye `ComprobacionConsola` (`CommandLineRunner`) y `OperacionesConsola` en `com.fhu86918.imdb.app`, que al arrancar ejecutan de forma automática las 10 comprobaciones de lectura, alta controlada y borrado en cascada sobre `imdb_dwes`.

## Cómo se prueba

- Al ejecutar `ImdbApplication`, `ComprobacionConsola` lanza automáticamente las 10 comprobaciones en la consola de IntelliJ.
- Tras el arranque (y también tras repetir el arranque varias veces), en el cliente de MariaDB las tablas intermedias deben tener exactamente **41** filas en `movies_directors`, **103** en `movies_genres` y **1.989** en `roles`, sin duplicarse y sin columnas añadidas a las cuatro tablas originales.
- La salida completa obtenida tras arrancar sobre una base de datos recién creada se encuentra en el fichero `salida-consola.txt`, en la raíz del proyecto.

## Decisiones y limitaciones

### 1. Lado propietario de cada relación muchos a muchos

En `Movie`–`Director` (`Movie.directors`) y `Movie`–`Genre` (`Movie.genres`), el lado propietario es `Movie` porque en el dominio los directores y géneros se asignan y modifican al dar de alta o editar una película, mientras `Director.movies` y `Genre.movies` actúan como lado inverso (`mappedBy`). En `MovieList`–`Movie` (`MovieList.movies`), al ser unidireccional, `MovieList` es el único lado y por tanto el propietario de la tabla intermedia `movie_lists_movies`.

### 2. Por qué `Role` es una clase y no una relación muchos a muchos

`Role` se modela como entidad propia entre `Actor` y `Movie` porque la asociación tiene un atributo específico: el nombre del personaje (`Role.characterName`, columna `role`). Además, una relación `@ManyToMany` pura no permite almacenar ese dato ni que un mismo actor tenga varios papeles distintos en la misma película, mientras que `Role` sí lo permite manteniendo la unicidad con `@UniqueConstraint` sobre `(actor_id, movie_id, role)`.

### 3. Por qué `MovieList` → `Movie` es unidireccional

Una lista necesita acceder a sus películas (`MovieList.movies`), pero ningún caso de uso necesita navegar desde una película hacia las listas de usuarios que la incluyen. Hacerla bidireccional facilitaría retirar la película de las listas al borrarla, pero a cambio introduciría acoplamiento innecesario en `Movie`, mayor carga en memoria y riesgo de errores de carga `LAZY` o bucles en `toString`.

### 4. Cascadas y efecto en la comprobación 10

Se ha aplicado `cascade = CascadeType.REMOVE` y `orphanRemoval = true` en `Movie.roles` y `Movie.comments`, porque ni los papeles de reparto ni los comentarios tienen sentido sin su película. Si se quitan estas cascadas, el borrado de la película de prueba en la comprobación 10 falla con `Cannot delete or update a parent row: a foreign key constraint fails`, ya que las filas de `roles` y `comments` seguirían apuntando a `movies.id`.

### 5. Cómo se evita `LazyInitializationException` en la consola

Las operaciones que recorren colecciones `LAZY` (como `Movie.genres`, `Movie.directors` en la comprobación 1 o `MovieList.movies` en las comprobaciones 9 y 10) se han colocado en el bean `OperacionesConsola` anotadas con `@Transactional`. Al ser llamadas desde `ComprobacionConsola`, la invocación pasa por el proxy de Spring y la sesión de Hibernate permanece abierta durante todo el método.

### 6. Por qué unos `id` son `Integer` y otros `Long`

Las tablas `movies`, `directors`, `actors` y `genres` ya existen en `imdb_dwes_entidades.sql` con clave primaria `int(11)`, por lo que sus entidades (y `Role`) usan `Integer` para que las claves ajenas generadas por Hibernate coincidan en tipo y MariaDB valide la integridad referencial. En cambio, `users`, `comments` y `movie_lists` las crea Hibernate desde cero con tipo `bigint`, por lo que pueden usar `Long`.

### Limitaciones

- Ninguna: todas las entidades, relaciones, restricciones y las 10 comprobaciones funcionan correctamente.

## Uso de IA

He utilizado la IA en primer lugar, para resolver errores que no tenían que ver con código, por ejemplo, para un error de ruta en los archivos la carpeta 'com.fhu86918.imdb.repository'; y en segundo lugar, para toda la documentación textual (básicamente el README.md).