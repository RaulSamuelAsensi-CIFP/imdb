package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.MovieDetail;
import org.fhu86918.imdb.dto.MovieSummary;

import java.util.List;

public interface MovieService {

    List<MovieSummary> findTop10();

    MovieDetail findDetail(Integer id);
}