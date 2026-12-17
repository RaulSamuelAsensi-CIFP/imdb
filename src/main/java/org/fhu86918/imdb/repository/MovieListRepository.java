package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.MovieList;
import org.fhu86918.imdb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieListRepository extends JpaRepository<MovieList, Long> {

    Optional<MovieList> findByOwnerIdAndName(Long userId, String name);

    List<MovieList> findByMoviesId(Integer movieId);
}