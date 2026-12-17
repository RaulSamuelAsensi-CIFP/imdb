package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActorRepository extends JpaRepository<Actor, Integer> {
}