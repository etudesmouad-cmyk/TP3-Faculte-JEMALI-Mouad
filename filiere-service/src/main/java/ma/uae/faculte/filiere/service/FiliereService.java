package ma.uae.faculte.filiere.service;

import ma.uae.faculte.filiere.dto.FiliereRequest;
import ma.uae.faculte.filiere.dto.FiliereResponse;
import ma.uae.faculte.filiere.dto.FiliereUpdateRequest;
import ma.uae.faculte.filiere.entity.Filiere;
import ma.uae.faculte.filiere.exception.DuplicateFiliereCodeException;
import ma.uae.faculte.filiere.exception.FiliereNotFoundException;
import ma.uae.faculte.filiere.repository.FiliereRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FiliereService {

    private final FiliereRepository repository;
    private final FiliereEventPublisher eventPublisher;

    public FiliereService(
            FiliereRepository repository,
            FiliereEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public FiliereResponse create(FiliereRequest request) {
        String code = request.code().trim().toUpperCase();

        if (repository.existsByCode(code)) {
            throw new DuplicateFiliereCodeException(code);
        }

        Filiere filiere = new Filiere(
                code,
                request.nom().trim(),
                request.description()
        );

        Filiere saved = repository.save(filiere);
        eventPublisher.publish("FILIERE_CREATED", saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FiliereResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FiliereResponse findById(Long id) {
        return toResponse(getFiliere(id));
    }

    public FiliereResponse update(Long id, FiliereUpdateRequest request) {
        Filiere filiere = getFiliere(id);
        filiere.setNom(request.nom().trim());
        filiere.setDescription(request.description());

        Filiere updated = repository.save(filiere);
        eventPublisher.publish("FILIERE_UPDATED", updated);

        return toResponse(updated);
    }

    public void delete(Long id) {
        Filiere filiere = getFiliere(id);
        repository.delete(filiere);
        eventPublisher.publish("FILIERE_DELETED", filiere);
    }

    private Filiere getFiliere(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new FiliereNotFoundException(id));
    }

    private FiliereResponse toResponse(Filiere filiere) {
        return new FiliereResponse(
                filiere.getId(),
                filiere.getCode(),
                filiere.getNom(),
                filiere.getDescription(),
                filiere.getDateCreation()
        );
    }
}
