package ma.uae.faculte.etudiant.controller;

import ma.uae.faculte.etudiant.dto.EtudiantRequest;
import ma.uae.faculte.etudiant.dto.EtudiantResponse;
import ma.uae.faculte.etudiant.dto.EtudiantUpdateRequest;
import ma.uae.faculte.etudiant.service.EtudiantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public List<EtudiantResponse> findAll() {
        return etudiantService.findAll();
    }

    @GetMapping("/{id}")
    public EtudiantResponse findById(@PathVariable("id") Long id) {
        return etudiantService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse create(
            @Valid @RequestBody EtudiantRequest request) {
        return etudiantService.create(request);
    }

    @PutMapping("/{id}")
    public EtudiantResponse update(
            @PathVariable("id") Long id,
            @Valid @RequestBody EtudiantUpdateRequest request) {
        return etudiantService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        etudiantService.delete(id);
    }
}
