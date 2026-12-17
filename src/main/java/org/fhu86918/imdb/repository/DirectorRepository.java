package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DirectorRepository extends JpaRepository<Director, Integer> {

    List<Director> findByMoviesIdOrderByLastNameAscFirstNameAsc(Integer movieId);
}