package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.DirectorDetail;
import org.fhu86918.imdb.dto.MovieSummary;
import org.fhu86918.imdb.model.Director;
import org.fhu86918.imdb.model.Movie;
import org.fhu86918.imdb.repository.DirectorRepository;
import org.fhu86918.imdb.repository.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DirectorServiceImpl implements DirectorService {

    private final DirectorRepository directorRepository;
    private final MovieRepository movieRepository;

    public DirectorServiceImpl(DirectorRepository directorRepository, MovieRepository movieRepository) {
        this.directorRepository = directorRepository;
        this.movieRepository = movieRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DirectorDetail findDetail(Integer id) {
        Optional<Director> encontrado = directorRepository.findById(id);
        if (encontrado.isEmpty()) {
            throw new NoEncontradoException("No existe el director " + id);
        }
        Director director = encontrado.get();

        List<MovieSummary> movies = new ArrayList<>();
        for (Movie m : movieRepository.findByDirectorsIdOrderByYearAsc(id)) {
            movies.add(new MovieSummary(m.getId(), m.getName(), m.getYear(), m.getRating(), m.getPosterUrl()));
        }

        return new DirectorDetail(director.getId(), director.getFirstName(), director.getLastName(), movies);
    }
}