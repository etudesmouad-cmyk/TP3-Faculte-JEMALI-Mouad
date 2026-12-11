package ma.uae.faculte.etudiant.exception;

public class EtudiantNotFoundException extends RuntimeException {
    public EtudiantNotFoundException(Long id) {
        super("Etudiant introuvable avec l'identifiant : " + id);
    }
}
