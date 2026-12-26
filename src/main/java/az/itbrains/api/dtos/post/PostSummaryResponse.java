package az.itbrains.api.dtos.post;

import az.itbrains.api.enums.PostStatus;
import java.time.Instant;
import java.util.UUID;

public record PostSummaryResponse(
        UUID id, String title, String slug, String excerpt, String authorName,
        String coverImageUrl, PostStatus status, Integer viewsCount,
        UUID categoryId, String categoryName, Instant publishedAt, Instant createdAt
) {}
