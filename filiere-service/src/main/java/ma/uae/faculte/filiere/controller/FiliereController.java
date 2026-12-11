package ma.uae.faculte.filiere.controller;

import jakarta.validation.Valid;
import ma.uae.faculte.filiere.dto.FiliereRequest;
import ma.uae.faculte.filiere.dto.FiliereResponse;
import ma.uae.faculte.filiere.dto.FiliereUpdateRequest;
import ma.uae.faculte.filiere.service.FiliereService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
public class FiliereController {

    private final FiliereService service;

    public FiliereController(FiliereService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FiliereResponse> create(
            @Valid @RequestBody FiliereRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<FiliereResponse>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FiliereResponse> findById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FiliereResponse> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody FiliereUpdateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
