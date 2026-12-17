package org.fhu86918.imdb.dto;

import java.util.List;

public record MovieDetail(
        Integer id,
        String name,
        Integer year,
        Float rating,
        String posterUrl,
        List<String> genres,
        List<DirectorSummary> directors,
        List<RoleSummary> cast,
        List<CommentSummary> comments
) {
}