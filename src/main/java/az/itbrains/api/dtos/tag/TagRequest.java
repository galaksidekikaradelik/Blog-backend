package az.itbrains.api.dtos.tag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TagRequest(
        @NotBlank(message = "Teq adı boş ola bilməz.")
        @Size(max = 50, message = "Teq adı maksimum 50 simvol ola bilər.") String name,
        @Size(max = 60, message = "Slug maksimum 60 simvol ola bilər.") String slug
) {}
