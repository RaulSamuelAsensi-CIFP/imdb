package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Comment;
import org.fhu86918.imdb.model.Movie;
import org.fhu86918.imdb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByMovieId(Integer movieId);

    boolean existsByAuthorIdAndMovieId(Long OwnerId, Integer movieId);

    long countByMovieId(Integer movieId);
}