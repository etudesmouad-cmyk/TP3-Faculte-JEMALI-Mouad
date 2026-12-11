package ma.uae.faculte.filiere.exception;

public class DuplicateFiliereCodeException extends RuntimeException {

    public DuplicateFiliereCodeException(String code) {
        super("Ce code de filière existe déjà : " + code);
    }
}
