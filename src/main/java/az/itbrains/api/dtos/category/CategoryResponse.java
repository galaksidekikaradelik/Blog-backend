package az.itbrains.api.dtos.category;

import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(
        UUID id, String name, String slug, String description,
        long postsCount, Instant createdAt, Instant updatedAt
) {}
