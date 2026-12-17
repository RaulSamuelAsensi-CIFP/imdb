package org.fhu86918.imdb.dto;

import java.util.List;

public record MovieListDetail(Long id, String name, String description, String ownerUsername, List<MovieSummary> movies) {
}