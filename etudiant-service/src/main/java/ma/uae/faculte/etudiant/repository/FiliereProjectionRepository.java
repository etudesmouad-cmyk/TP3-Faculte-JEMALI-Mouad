package ma.uae.faculte.etudiant.repository;

import ma.uae.faculte.etudiant.entity.FiliereProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FiliereProjectionRepository
        extends JpaRepository<FiliereProjection, String> {

    List<FiliereProjection> findByActiveTrue();
}
