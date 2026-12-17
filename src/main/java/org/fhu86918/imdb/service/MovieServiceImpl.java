package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.*;
import org.fhu86918.imdb.model.*;
import org.fhu86918.imdb.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final DirectorRepository directorRepository;
    private final RoleRepository roleRepository;
    private final CommentRepository commentRepository;

    public MovieServiceImpl(MovieRepository movieRepository,
                            GenreRepository genreRepository,
                            DirectorRepository directorRepository,
                            RoleRepository roleRepository,
                            CommentRepository commentRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.directorRepository = directorRepository;
        this.roleRepository = roleRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieSummary> findTop10() {
        List<MovieSummary> resultado = new ArrayList<>();
        for (Movie movie : movieRepository.findTop10ByRatingIsNotNullOrderByRatingDescNameAsc()) {
            resultado.add(new MovieSummary(
                    movie.getId(), movie.getName(), movie.getYear(), movie.getRating(), movie.getPosterUrl()));
        }
        return resultado;
    }

    @Override
    @Transactional(readOnly = true)
    public MovieDetail findDetail(Integer id) {
        Optional<Movie> encontrada = movieRepository.findById(id);
        if (encontrada.isEmpty()) {
            throw new NoEncontradoException("No existe la película " + id);
        }
        Movie movie = encontrada.get();

        List<String> genres = new ArrayList<>();
        for (Genre g : genreRepository.findByMoviesIdOrderByNameAsc(id)) {
            genres.add(g.getName());
        }

        List<DirectorSummary> directors = new ArrayList<>();
        for (Director d : directorRepository.findByMoviesIdOrderByLastNameAscFirstNameAsc(id)) {
            directors.add(new DirectorSummary(d.getId(), d.getFirstName(), d.getLastName()));
        }

        List<RoleSummary> cast = new ArrayList<>();
        for (Role r : roleRepository.findByMovieIdOrderByActorLastNameAsc(id)) {
            Actor a = r.getActor();
            cast.add(new RoleSummary(a.getId(), a.getFirstName(), a.getLastName(), r.getCharacterName()));
        }

        List<CommentSummary> comments = new ArrayList<>();
        for (Comment c : commentRepository.findByMovieIdOrderByCreatedAtDesc(id)) {
            User u = c.getAuthor();
            String author = u.isActive() ? u.getUsername() : "Usuario dado de baja";
            boolean edited = c.getUpdatedAt() != null;
            comments.add(new CommentSummary(c.getId(), author, c.getText(), c.getCreatedAt(), edited));
        }

        return new MovieDetail(
                movie.getId(), movie.getName(), movie.getYear(), movie.getRating(),
                movie.getPosterUrl(), genres, directors, cast, comments);
    }
}