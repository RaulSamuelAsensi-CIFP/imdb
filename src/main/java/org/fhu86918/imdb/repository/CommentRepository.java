package org.fhu86918.imdb.repository;

import org.fhu86918.imdb.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByMovieIdOrderByCreatedAtDesc(Integer movieId);
}