package ma.uae.faculte.etudiant.repository;

import ma.uae.faculte.etudiant.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByCodeEtudiant(String codeEtudiant);

    boolean existsByEmail(String email);

    Optional<Etudiant> findByCodeEtudiant(String codeEtudiant);
}
