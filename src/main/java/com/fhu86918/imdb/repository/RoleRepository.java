package com.fhu86918.imdb.repository;

import com.fhu86918.imdb.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    List<Role> findByMovieIdOrderByActorLastNameAsc(Integer movieId);

    List<Role> findByActorFirstNameAndActorLastNameOrderByMovieYearAsc(String firstName, String lastName);

    long countByMovieId(Integer movieId);
}