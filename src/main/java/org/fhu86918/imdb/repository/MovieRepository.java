package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    List<Movie> findTop10ByRatingIsNotNullOrderByRatingDescNameAsc();

    List<Movie> findByDirectorsIdOrderByYearAsc(Integer directorId);
}