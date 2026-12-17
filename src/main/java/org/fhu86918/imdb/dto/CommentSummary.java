package org.fhu86918.imdb.dto;

import java.time.LocalDateTime;

public record CommentSummary(Long id, String author, String text, LocalDateTime createdAt, boolean edited) {
}