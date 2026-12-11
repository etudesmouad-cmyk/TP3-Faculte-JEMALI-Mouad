package ma.uae.faculte.etudiant.service;

import ma.uae.faculte.etudiant.dto.EtudiantRequest;
import ma.uae.faculte.etudiant.dto.EtudiantResponse;
import ma.uae.faculte.etudiant.dto.EtudiantUpdateRequest;
import ma.uae.faculte.etudiant.entity.Etudiant;
import ma.uae.faculte.etudiant.entity.FiliereProjection;
import ma.uae.faculte.etudiant.exception.DuplicateEtudiantException;
import ma.uae.faculte.etudiant.exception.EtudiantNotFoundException;
import ma.uae.faculte.etudiant.exception.FiliereIndisponibleException;
import ma.uae.faculte.etudiant.repository.EtudiantRepository;
import ma.uae.faculte.etudiant.repository.FiliereProjectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final FiliereProjectionRepository filiereRepository;

    public EtudiantService(
            EtudiantRepository etudiantRepository,
            FiliereProjectionRepository filiereRepository) {
        this.etudiantRepository = etudiantRepository;
        this.filiereRepository = filiereRepository;
    }

    @Transactional(readOnly = true)
    public List<EtudiantResponse> findAll() {
        return etudiantRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EtudiantResponse findById(Long id) {
        return toResponse(getEtudiant(id));
    }

    public EtudiantResponse create(EtudiantRequest request) {

        if (etudiantRepository.existsByCodeEtudiant(request.codeEtudiant())) {
            throw new DuplicateEtudiantException(
                    "Ce code etudiant existe deja : " + request.codeEtudiant());
        }

        if (etudiantRepository.existsByEmail(request.email())) {
            throw new DuplicateEtudiantException(
                    "Cette adresse email existe deja : " + request.email());
        }

        verifierFiliereActive(request.filiereCode());

        Etudiant etudiant = new Etudiant();
        etudiant.setCodeEtudiant(request.codeEtudiant());
        etudiant.setNom(request.nom());
        etudiant.setPrenom(request.prenom());
        etudiant.setEmail(request.email());
        etudiant.setFiliereCode(request.filiereCode());

        return toResponse(etudiantRepository.save(etudiant));
    }

    public EtudiantResponse update(Long id, EtudiantUpdateRequest request) {

        Etudiant etudiant = getEtudiant(id);

        if (etudiantRepository.existsByEmail(request.email())
                && !etudiant.getEmail().equalsIgnoreCase(request.email())) {
            throw new DuplicateEtudiantException(
                    "Cette adresse email existe deja : " + request.email());
        }

        verifierFiliereActive(request.filiereCode());

        etudiant.setNom(request.nom());
        etudiant.setPrenom(request.prenom());
        etudiant.setEmail(request.email());
        etudiant.setFiliereCode(request.filiereCode());

        return toResponse(etudiantRepository.save(etudiant));
    }

    public void delete(Long id) {
        Etudiant etudiant = getEtudiant(id);
        etudiantRepository.delete(etudiant);
    }

    private Etudiant getEtudiant(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new EtudiantNotFoundException(id));
    }

    private void verifierFiliereActive(String code) {

        FiliereProjection filiere = filiereRepository.findById(code)
                .orElseThrow(() -> new FiliereIndisponibleException(
                        "Filiere inexistante dans le catalogue : " + code));

        if (!filiere.isActive()) {
            throw new FiliereIndisponibleException(
                    "La filiere est inactive : " + code);
        }
    }

    private EtudiantResponse toResponse(Etudiant etudiant) {
        return new EtudiantResponse(
                etudiant.getId(),
                etudiant.getCodeEtudiant(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getEmail(),
                etudiant.getFiliereCode(),
                etudiant.getDateCreation()
        );
    }
}
