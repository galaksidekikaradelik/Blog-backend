package az.itbrains.api.dtos.post;

import az.itbrains.api.enums.PostStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

public record PostRequest(
        @NotNull(message = "category_id mütləqdir.") UUID categoryId,
        @NotBlank(message = "Başlıq boş ola bilməz.")
        @Size(min = 3, max = 255, message = "Başlıq 3-255 simvol arasında olmalıdır.") String title,
        @NotBlank(message = "Məqalə mətni boş ola bilməz.") String content,
        @Size(max = 100, message = "Müəllif adı maksimum 100 simvol ola bilər.") String authorName,
        @Size(max = 500, message = "Cover image URL maksimum 500 simvol ola bilər.") String coverImageUrl,
        PostStatus status,
        String slug,
        Set<UUID> tagIds
) {}
