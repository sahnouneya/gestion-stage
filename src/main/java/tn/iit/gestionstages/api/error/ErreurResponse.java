package tn.iit.gestionstages.api.error;

import java.util.Map;

public record ErreurResponse(int status, String message, Map<String, String> champs) {
}
