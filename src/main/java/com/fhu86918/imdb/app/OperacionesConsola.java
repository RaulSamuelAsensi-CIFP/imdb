package com.fhu86918.imdb.app;

import com.fhu86918.imdb.model.*;
import com.fhu86918.imdb.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OperacionesConsola {

    private final MovieRepository movieRepository;
    private final DirectorRepository directorRepository;
    private final GenreRepository genreRepository;
    private final ActorRepository actorRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final MovieListRepository movieListRepository;

    // COMPROBACIÓN 1: Ficha de la película 207992 (con colecciones LAZY)
    @Transactional(readOnly = true)
    public void comprobacion1FichaMatrix() {
        System.out.println("== 1 · Ficha de la película 207992 ==");
        Movie movie = movieRepository.findById(207992).orElseThrow();
        System.out.println("Título: " + movie.getName() + " (" + movie.getYear() + ") · Nota: " + movie.getRating());

        System.out.print("Géneros: ");
        boolean primero = true;
        for (Genre g : movie.getGenres()) {
            if (!primero) System.out.print(", ");
            System.out.print(g.getName());
            primero = false;
        }
        System.out.println();

        System.out.print("Directores: ");
        primero = true;
        for (Director d : movie.getDirectors()) {
            if (!primero) System.out.print(", ");
            System.out.print(d.getFirstName() + " " + d.getLastName());
            primero = false;
        }
        System.out.println("\n");
    }

    // COMPROBACIÓN 9 (alta si no existe): usuario prueba, comentario y lista
    @Transactional
    public void comprobacion9CrearDatos() {
        System.out.println("== 9 · Crear y releer datos de prueba ==");

        User user = userRepository.findByUsername("prueba").orElseGet(() -> {
            User u = new User();
            u.setUsername("prueba");
            u.setEmail("prueba@imdb.local");
            u.setPassword("12345678");
            u.setUserRole(UserRole.USER);
            u.setActive(true);
            u.setCreatedAt(LocalDateTime.now());
            return userRepository.save(u);
        });

        Movie matrix = movieRepository.findById(207992).orElseThrow();

        if (!commentRepository.existsByUserAndMovie(user, matrix)) {
            Comment comment = new Comment();
            comment.setText("Película imprescindible de ciencia ficción.");
            comment.setCreatedAt(LocalDateTime.now());
            comment.setUser(user);
            comment.setMovie(matrix);
            commentRepository.save(comment);
        }

        Optional<MovieList> listaOpt = movieListRepository.findByUserAndName(user, "Ciencia ficción");
        if (listaOpt.isEmpty()) {
            MovieList lista = new MovieList();
            lista.setName("Ciencia ficción");
            lista.setDescription("Películas del género Sci-Fi");
            lista.setCreatedAt(LocalDateTime.now());
            lista.setUser(user);
            lista.getMovies().addAll(movieRepository.findByGenresNameOrderByRatingDesc("Sci-Fi"));
            movieListRepository.save(lista);
        }
    }

    // COMPROBACIÓN 9 (lectura de verificación desde BD)
    @Transactional(readOnly = true)
    public void comprobacion9ReleerDatos() {
        User user = userRepository.findByUsername("prueba").orElseThrow();
        MovieList lista = movieListRepository.findByUserAndName(user, "Ciencia ficción").orElseThrow();
        List<Comment> comentarios = commentRepository.findByMovieId(207992);

        System.out.println("Usuario: " + user.getUsername() + " (" + user.getUserRole() + ")");
        System.out.println("Lista «" + lista.getName() + "»: " + lista.getMovies().size() + " películas");
        System.out.println("Comentarios en película 207992: " + comentarios.size());
        System.out.println();
    }

    // COMPROBACIÓN 10 (alta): película de prueba + director + género + papel + comentario + lista
    @Transactional
    public Integer comprobacion10CrearPelicula() {
        Director director = directorRepository.findByFirstNameAndLastName("Quentin", "Tarantino").orElseThrow();
        Genre genre = genreRepository.findByName("Sci-Fi").orElseThrow();
        Actor kevinBacon = actorRepository.findByFirstNameAndLastName("Kevin", "Bacon").orElseThrow();
        User user = userRepository.findByUsername("prueba").orElseThrow();
        MovieList lista = movieListRepository.findByUserAndName(user, "Ciencia ficción").orElseThrow();

        Movie nueva = new Movie();
        nueva.setName("Película de prueba UT2");
        nueva.setYear(2026);
        nueva.setRating(7.5f);
        nueva.getDirectors().add(director);
        nueva.getGenres().add(genre);
        nueva = movieRepository.save(nueva);

        Role role = new Role();
        role.setActor(kevinBacon);
        role.setMovie(nueva);
        role.setCharacterName("Protagonista de prueba");
        roleRepository.save(role);

        Comment comment = new Comment();
        comment.setText("Comentario de prueba para borrado en cascada.");
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUser(user);
        comment.setMovie(nueva);
        commentRepository.save(comment);

        lista.getMovies().add(nueva);
        movieListRepository.save(lista);

        return nueva.getId();
    }

    // COMPROBACIÓN 10 (verificación antes y después del borrado)
    @Transactional(readOnly = true)
    public void comprobacion10MostrarEstado(String momento, Integer movieId) {
        User user = userRepository.findByUsername("prueba").orElseThrow();
        MovieList lista = movieListRepository.findByUserAndName(user, "Ciencia ficción").orElseThrow();
        int peliculasKevin = roleRepository
                .findByActorFirstNameAndActorLastNameOrderByMovieYearAsc("Kevin", "Bacon").size();
        long papelesPrueba = roleRepository.countByMovieId(movieId);
        long comentariosPrueba = commentRepository.countByMovieId(movieId);

        System.out.println(momento + " -> Kevin Bacon: " + peliculasKevin
                + " películas | Lista «Ciencia ficción»: " + lista.getMovies().size()
                + " películas | Papeles en película de prueba: " + papelesPrueba
                + " | Comentarios en película de prueba: " + comentariosPrueba);
    }

    // COMPROBACIÓN 10 (borrado en cascada + limpieza de listas)
    @Transactional
    public void comprobacion10BorrarPelicula(Integer movieId) {
        List<MovieList> listas = movieListRepository.findByMoviesId(movieId);
        Movie pelicula = movieRepository.findById(movieId).orElseThrow();
        for (MovieList lista : listas) {
            lista.getMovies().remove(pelicula);
            movieListRepository.save(lista);
        }
        movieListRepository.flush();
        movieRepository.delete(pelicula);
    }
}