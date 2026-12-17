package org.fhu86918.imdb.service;

import org.fhu86918.imdb.dto.ActorDetail;

public interface ActorService {

    ActorDetail findDetail(Integer id);
}