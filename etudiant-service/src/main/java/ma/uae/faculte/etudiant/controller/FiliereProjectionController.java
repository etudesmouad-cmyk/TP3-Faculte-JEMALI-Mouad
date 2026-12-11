package ma.uae.faculte.etudiant.controller;

import ma.uae.faculte.etudiant.entity.FiliereProjection;
import ma.uae.faculte.etudiant.repository.FiliereProjectionRepository;
import ma.uae.faculte.etudiant.exception.FiliereProjectionNotFoundException;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
public class FiliereProjectionController {

    private final FiliereProjectionRepository repository;

    public FiliereProjectionController(
            FiliereProjectionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<FiliereProjection> findAll() {
        return repository.findByActiveTrue();
    }

    @GetMapping("/{code}")
    public FiliereProjection findByCode(@PathVariable("code") String code) {
        return repository.findById(code)
                .filter(FiliereProjection::isActive)
                .orElseThrow(() -> new FiliereProjectionNotFoundException(code));
    }
}
