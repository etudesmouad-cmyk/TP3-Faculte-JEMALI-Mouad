package ma.uae.faculte.etudiant.exception;

public class FiliereProjectionNotFoundException extends RuntimeException {
    public FiliereProjectionNotFoundException(String code) {
        super("Filiere active introuvable : " + code);
    }
}
