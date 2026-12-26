package az.itbrains.api.dtos.post;

import az.itbrains.api.enums.PostStatus;
import az.itbrains.api.dtos.tag.TagResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PostDetailResponse(
        UUID id, String title, String slug, String content, String authorName,
        String coverImageUrl, PostStatus status, Integer viewsCount,
        UUID categoryId, String categoryName, List<TagResponse> tags,
        Instant publishedAt, Instant createdAt, Instant updatedAt
) {}
