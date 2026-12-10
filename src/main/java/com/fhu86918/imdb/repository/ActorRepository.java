package com.fhu86918.imdb.repository;

import com.fhu86918.imdb.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActorRepository extends JpaRepository<Actor, Integer> {

    Optional<Actor> findByFirstNameAndLastName(String firstName, String lastName);
}