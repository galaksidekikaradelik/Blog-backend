package az.itbrains.api.dtos.comment;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Müəllif adı boş ola bilməz.")
        @Size(max = 100, message = "Müəllif adı maksimum 100 simvol ola bilər.") String authorName,
        @NotBlank(message = "Email boş ola bilməz.")
        @Email(message = "Email formatı yanlışdır.")
        @Size(min = 2, max = 150, message = "Email 2-150 simvol arasında olmalıdır.") String authorEmail,
        @NotBlank(message = "Şərh mətni boş ola bilməz.")
        @Size(min = 2, max = 1000, message = "Şərh 2-1000 simvol arasında olmalıdır.") String content
) {}
