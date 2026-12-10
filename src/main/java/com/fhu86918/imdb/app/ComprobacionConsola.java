package com.fhu86918.imdb.app;

import com.fhu86918.imdb.model.Movie;
import com.fhu86918.imdb.model.Role;
import com.fhu86918.imdb.repository.MovieRepository;
import com.fhu86918.imdb.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ComprobacionConsola implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final RoleRepository roleRepository;
    private final OperacionesConsola operaciones;

    @Override
    public void run(String... args) {
        // COMPROBACIÓN 1
        operaciones.comprobacion1FichaMatrix();

        // COMPROBACIÓN 2
        System.out.println("== 2 · Reparto de la película 207992 ==");
        List<Role> reparto = roleRepository.findByMovieIdOrderByActorLastNameAsc(207992);
        System.out.println("Total papeles: " + reparto.size());
        for (Role r : reparto) {
            System.out.println(" - " + r.getActor().getFirstName() + " " + r.getActor().getLastName()
                    + " -> " + r.getCharacterName());
        }
        System.out.println();

        // COMPROBACIÓN 3
        System.out.println("== 3 · Filmografía de Kevin Bacon ==");
        List<Role> kevin = roleRepository
                .findByActorFirstNameAndActorLastNameOrderByMovieYearAsc("Kevin", "Bacon");
        System.out.println("Total películas: " + kevin.size());
        for (Role r : kevin) {
            System.out.println(" - " + r.getMovie().getYear() + " · " + r.getMovie().getName()
                    + " (" + r.getCharacterName() + ")");
        }
        System.out.println();

        // COMPROBACIÓN 4
        System.out.println("== 4 · Películas de Quentin Tarantino ==");
        for (Movie m : movieRepository
                .findByDirectorsFirstNameAndDirectorsLastNameOrderByYearAsc("Quentin", "Tarantino")) {
            System.out.println(" - " + m.getYear() + " · " + m.getName());
        }
        System.out.println();

        // COMPROBACIÓN 5
        System.out.println("== 5 · Películas del género Sci-Fi ==");
        List<Movie> scifi = movieRepository.findByGenresNameOrderByRatingDesc("Sci-Fi");
        System.out.println("Total: " + scifi.size());
        for (Movie m : scifi) {
            System.out.println(" - " + m.getName() + " (" + m.getRating() + ")");
        }
        System.out.println();

        // COMPROBACIÓN 6
        System.out.println("== 6 · Top 10 películas con mejor nota ==");
        for (Movie m : movieRepository.findTop10ByRatingIsNotNullOrderByRatingDescNameAsc()) {
            System.out.println(" - " + m.getRating() + " · " + m.getName());
        }
        System.out.println();

        // COMPROBACIÓN 7
        System.out.println("== 7 · Películas sin nota ==");
        for (Movie m : movieRepository.findByRatingIsNull()) {
            System.out.println(" - " + m.getName() + " (" + m.getYear() + ")");
        }
        System.out.println();

        // COMPROBACIÓN 8
        System.out.println("== 8 · Películas cuyo título contiene «the» ==");
        List<Movie> conThe = movieRepository.findByNameContainingIgnoreCase("the");
        System.out.println("Total: " + conThe.size());
        for (Movie m : conThe) {
            System.out.println(" - " + m.getName());
        }
        System.out.println();

        // COMPROBACIÓN 9
        operaciones.comprobacion9CrearDatos();
        operaciones.comprobacion9ReleerDatos();

        // COMPROBACIÓN 10
        System.out.println("== 10 · Alta y borrado en cascada de película de prueba ==");
        Integer idPrueba = operaciones.comprobacion10CrearPelicula();
        operaciones.comprobacion10MostrarEstado("Antes del borrado", idPrueba);
        operaciones.comprobacion10BorrarPelicula(idPrueba);
        operaciones.comprobacion10MostrarEstado("Después del borrado", idPrueba);
    }
}