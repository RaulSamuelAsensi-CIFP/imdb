package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}