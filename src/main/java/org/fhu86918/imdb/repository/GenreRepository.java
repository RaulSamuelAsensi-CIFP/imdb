package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    List<Genre> findByMoviesIdOrderByNameAsc(Integer movieId);
}