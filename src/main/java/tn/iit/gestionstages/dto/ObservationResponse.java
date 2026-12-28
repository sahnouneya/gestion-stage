package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.enums.TypeObservation;

public record ObservationResponse(
        Long id,
        Long stageId,
        String contenu,
        TypeObservation type,
        Long auteurId,
        String auteurNom,
        Long reunionId,
        LocalDateTime dateCreation) {

    public static ObservationResponse from(Observation e) {
        return new ObservationResponse(
                e.getId(),
                e.getStage().getId(),
                e.getContenu(),
                e.getType(),
                e.getAuteur().getId(),
                e.getAuteur().getNomComplet(),
                e.getReunion() == null ? null : e.getReunion().getId(),
                e.getDateCreation());
    }
}
