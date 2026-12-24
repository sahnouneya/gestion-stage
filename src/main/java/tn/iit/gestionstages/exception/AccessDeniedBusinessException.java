package tn.iit.gestionstages.exception;

/** L'acteur n'est pas autorise sur cette ressource (ex. enseignant non encadrant) : HTTP 403. */
public class AccessDeniedBusinessException extends BusinessException {

    public AccessDeniedBusinessException(String message) {
        super(message);
    }
}
