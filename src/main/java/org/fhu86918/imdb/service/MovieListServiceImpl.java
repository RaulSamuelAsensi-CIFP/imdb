package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.MovieListDetail;
import org.fhu86918.imdb.dto.MovieSummary;
import org.fhu86918.imdb.model.Movie;
import org.fhu86918.imdb.model.MovieList;
import org.fhu86918.imdb.repository.MovieListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MovieListServiceImpl implements MovieListService {

    private final MovieListRepository movieListRepository;

    public MovieListServiceImpl(MovieListRepository movieListRepository) {
        this.movieListRepository = movieListRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MovieListDetail findDetail(Long id) {
        Optional<MovieList> encontrada = movieListRepository.findById(id);
        if (encontrada.isEmpty()) {
            throw new NoEncontradoException("No existe la lista " + id);
        }
        MovieList list = encontrada.get();

        List<MovieSummary> movies = new ArrayList<>();
        for (Movie m : movieListRepository.findMoviesByListIdOrderByName(id)) {
            movies.add(new MovieSummary(m.getId(), m.getName(), m.getYear(), m.getRating(), m.getPosterUrl()));
        }

        return new MovieListDetail(
                list.getId(), list.getName(), list.getDescription(), list.getOwner().getUsername(), movies);
    }
}