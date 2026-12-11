package ma.uae.faculte.filiere.dto;

import java.time.Instant;

public record FiliereEvent(
        String eventType,
        Long filiereId,
        String code,
        String nom,
        String description,
        Instant occurredAt
) {}
