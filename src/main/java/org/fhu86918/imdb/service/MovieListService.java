package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.MovieListDetail;

public interface MovieListService {

    MovieListDetail findDetail(Long id);
}