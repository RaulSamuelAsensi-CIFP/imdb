package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.DirectorDetail;

public interface DirectorService {

    DirectorDetail findDetail(Integer id);
}