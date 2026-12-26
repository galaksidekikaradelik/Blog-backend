package az.itbrains.api.dtos.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Kateqoriya adı boş ola bilməz.")
        @Size(max = 100, message = "Kateqoriya adı maksimum 100 simvol ola bilər.")
        String name,
        @Size(max = 120, message = "Slug maksimum 120 simvol ola bilər.")
        String slug,
        String description
) {}
