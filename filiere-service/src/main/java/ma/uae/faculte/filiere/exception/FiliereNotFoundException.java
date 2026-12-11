package ma.uae.faculte.filiere.exception;

public class FiliereNotFoundException extends RuntimeException {

    public FiliereNotFoundException(Long id) {
        super("Filière introuvable avec l'identifiant : " + id);
    }
}
