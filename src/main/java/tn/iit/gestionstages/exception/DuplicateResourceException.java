package tn.iit.gestionstages.exception;

/** Contrainte d'unicite violee (email, matricule, raison sociale...) : HTTP 409. */
public class DuplicateResourceException extends BusinessException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
