package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.enums.StatutReunion;

public record ReunionResponse(
        Long id,
        Long stageId,
        LocalDateTime dateReunion,
        String lieu,
        String ordreDuJour,
        String compteRendu,
        StatutReunion statut) {

    public static ReunionResponse from(Reunion e) {
        return new ReunionResponse(
                e.getId(),
                e.getStage().getId(),
                e.getDateReunion(),
                e.getLieu(),
                e.getOrdreDuJour(),
                e.getCompteRendu(),
                e.getStatut());
    }
}
