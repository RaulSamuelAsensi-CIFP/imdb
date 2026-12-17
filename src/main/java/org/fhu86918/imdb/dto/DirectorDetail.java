package org.fhu86918.imdb.dto;

import java.util.List;

public record DirectorDetail(Integer id, String firstName, String lastName, List<MovieSummary> movies) {
}