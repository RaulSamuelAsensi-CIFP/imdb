package com.fhu86918.imdb.repository;

import com.fhu86918.imdb.model.Comment;
import com.fhu86918.imdb.model.Movie;
import com.fhu86918.imdb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByMovieId(Integer movieId);

    boolean existsByUserAndMovie(User user, Movie movie);

    long countByMovieId(Integer movieId);
}