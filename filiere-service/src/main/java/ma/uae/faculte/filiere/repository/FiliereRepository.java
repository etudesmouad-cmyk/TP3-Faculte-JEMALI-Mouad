package ma.uae.faculte.filiere.repository;

import ma.uae.faculte.filiere.entity.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {

    boolean existsByCode(String code);

    Optional<Filiere> findByCode(String code);
}
