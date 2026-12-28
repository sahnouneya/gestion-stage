package tn.iit.gestionstages.api.error;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.gestionstages.exception.AccessDeniedBusinessException;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/** Limite au paquetage api : les pages Thymeleaf ne sont pas concernees. */
@RestControllerAdvice(basePackages = "tn.iit.gestionstages.api")
public class RestExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurResponse> introuvable(ResourceNotFoundException ex) {
        return erreur(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErreurResponse> doublon(DuplicateResourceException ex) {
        return erreur(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(AccessDeniedBusinessException.class)
    public ResponseEntity<ErreurResponse> interdit(AccessDeniedBusinessException ex) {
        return erreur(HttpStatus.FORBIDDEN, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErreurResponse> regleMetier(BusinessException ex) {
        return erreur(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> validation(MethodArgumentNotValidException ex) {
        Map<String, String> champs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(f -> champs.put(f.getField(), f.getDefaultMessage()));
        return erreur(HttpStatus.BAD_REQUEST, "Donnees invalides", champs);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurResponse> contrainte(ConstraintViolationException ex) {
        return erreur(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErreurResponse> requeteIllisible(Exception ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Requete mal formee (JSON ou parametre invalide)", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurResponse> integrite(DataIntegrityViolationException ex) {
        return erreur(HttpStatus.CONFLICT, "Operation refusee par la base de donnees", Map.of());
    }

    private ResponseEntity<ErreurResponse> erreur(HttpStatus statut, String message, Map<String, String> champs) {
        return ResponseEntity.status(statut).body(new ErreurResponse(statut.value(), message, champs));
    }
}
