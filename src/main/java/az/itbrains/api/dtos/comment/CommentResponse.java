package az.itbrains.api.dtos.comment;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(UUID id, UUID postId, String authorName, String content, Instant createdAt) {}
