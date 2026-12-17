package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Movie;
import org.fhu86918.imdb.model.MovieList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MovieListRepository extends JpaRepository<MovieList, Long> {

    @Query("select m from MovieList l join l.movies m where l.id = :listId order by m.name asc")
    List<Movie> findMoviesByListIdOrderByName(@Param("listId") Long listId);
}