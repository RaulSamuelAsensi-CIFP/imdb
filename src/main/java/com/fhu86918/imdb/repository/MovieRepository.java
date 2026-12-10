package com.fhu86918.imdb.repository;

import com.fhu86918.imdb.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Integer> {

    List<Movie> findByDirectorsFirstNameAndDirectorsLastNameOrderByYearAsc(String firstName, String lastName);

    List<Movie> findByGenresNameOrderByRatingDesc(String genreName);

    List<Movie> findTop10ByRatingIsNotNullOrderByRatingDescNameAsc();

    List<Movie> findByRatingIsNull();

    List<Movie> findByNameContainingIgnoreCase(String text);
}