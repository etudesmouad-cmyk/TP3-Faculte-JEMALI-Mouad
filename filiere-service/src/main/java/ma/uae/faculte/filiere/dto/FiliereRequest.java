package ma.uae.faculte.filiere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FiliereRequest(
        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 20)
        String code,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String nom,

        @Size(max = 500)
        String description
) {}
