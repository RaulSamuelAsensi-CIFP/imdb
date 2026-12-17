package org.fhu86918.imdb.dto;

import java.util.List;

public record ActorDetail(Integer id, String firstName, String lastName, List<FilmographyItem> roles) {
}