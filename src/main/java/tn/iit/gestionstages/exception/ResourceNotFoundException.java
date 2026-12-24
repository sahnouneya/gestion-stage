package tn.iit.gestionstages.exception;

/** Ressource introuvable : a traduire en HTTP 404 par la couche web. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String ressource, Object id) {
        super(ressource + " introuvable (id = " + id + ")");
    }
}
