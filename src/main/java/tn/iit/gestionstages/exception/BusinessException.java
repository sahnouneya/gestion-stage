package tn.iit.gestionstages.exception;

/** Violation d'une regle metier : a traduire en HTTP 400/409 par la couche web. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
