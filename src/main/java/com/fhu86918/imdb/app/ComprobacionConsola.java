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
        // 1. Ficha de Matrix (207992)
        operaciones.comprobacion1FichaMatrix();

        // 2. Reparto de Matrix ordenado por apellido
        System.out.println("== 2 · Reparto de la película 207992 ==");
        List<Role> reparto = roleRepository.findByMovieIdOrderByActorLastNameAsc(207992);
        System.out.println("Total papeles: " + reparto.size());
        for (Role r : reparto) {
            System.out.println(" - " + r.getActor().getFirstName() + " " + r.getActor().getLastName()
                    + " -> " + r.getCharacterName());
        }
        System.out.println();

        // 3. Filmografía de Kevin Bacon ordenada por año
        System.out.println("== 3 · Filmografía de Kevin Bacon ==");
        List<Role> kevin = roleRepository
                .findByActorFirstNameAndActorLastNameOrderByMovieYearAsc("Kevin", "Bacon");
        System.out.println("Total películas: " + kevin.size());
        for (Role r : kevin) {
            System.out.println(" - " + r.getMovie().getYear() + " · " + r.getMovie().getName()
                    + " (" + r.getCharacterName() + ")");
        }
        System.out.println();

        // 4. Películas de Quentin Tarantino ordenadas por año
        System.out.println("== 4 · Películas de Quentin Tarantino ==");
        for (Movie m : movieRepository
                .findByDirectorsFirstNameAndDirectorsLastNameOrderByYearAsc("Quentin", "Tarantino")) {
            System.out.println(" - " + m.getYear() + " · " + m.getName());
        }
        System.out.println();

        // 5. Películas del género Sci-Fi, de mayor a menor nota
        System.out.println("== 5 · Películas del género Sci-Fi ==");
        List<Movie> scifi = movieRepository.findByGenresNameOrderByRatingDesc("Sci-Fi");
        System.out.println("Total: " + scifi.size());
        for (Movie m : scifi) {
            System.out.println(" - " + m.getName() + " (" + m.getRating() + ")");
        }
        System.out.println();

        // 6. Top 10 películas con mejor nota (desempate por título)
        System.out.println("== 6 · Top 10 películas con mejor nota ==");
        for (Movie m : movieRepository.findTop10ByRatingIsNotNullOrderByRatingDescNameAsc()) {
            System.out.println(" - " + m.getRating() + " · " + m.getName());
        }
        System.out.println();

        // 7. Películas sin nota
        System.out.println("== 7 · Películas sin nota ==");
        for (Movie m : movieRepository.findByRatingIsNull()) {
            System.out.println(" - " + m.getName() + " (" + m.getYear() + ")");
        }
        System.out.println();

        // 8. Películas cuyo título contiene "the" (sin distinguir mayúsculas)
        System.out.println("== 8 · Películas cuyo título contiene «the» ==");
        List<Movie> conThe = movieRepository.findByNameContainingIgnoreCase("the");
        System.out.println("Total: " + conThe.size());
        for (Movie m : conThe) {
            System.out.println(" - " + m.getName());
        }
        System.out.println();

        // 9. Crear y releer datos de prueba
        operaciones.comprobacion9DatosDePrueba();
        operaciones.releerComprobacion9();

        // 10. Crear película de prueba y borrarla
        System.out.println("== 10 · Alta y borrado en cascada de película de prueba ==");
        Integer idPrueba = operaciones.crearPeliculaDePrueba();
        operaciones.mostrarEstadoComprobacion10("Antes del borrado", idPrueba);
        operaciones.borrarPeliculaDePrueba(idPrueba);
        operaciones.mostrarEstadoComprobacion10("Después del borrado", idPrueba);
    }
}