package ma.uae.faculte.filiere.dto;

import java.time.LocalDateTime;

public record FiliereResponse(
        Long id,
        String code,
        String nom,
        String description,
        LocalDateTime dateCreation
) {}
