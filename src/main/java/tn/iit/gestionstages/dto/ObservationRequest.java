package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.enums.TypeObservation;

public record ObservationRequest(
        @NotBlank @Size(max = 2000) String contenu,
        TypeObservation type,
        Long reunionId) {

    public Observation toEntity() {
        Observation e = new Observation();
        e.setContenu(contenu);
        if (type != null) {
            e.setType(type);
        }
        return e;
    }
}
