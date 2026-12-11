package ma.uae.faculte.etudiant.dto;

import java.time.LocalDateTime;

public record EtudiantResponse(
        Long id,
        String codeEtudiant,
        String nom,
        String prenom,
        String email,
        String filiereCode,
        LocalDateTime dateCreation
) {}
