package tn.iit.gestionstages.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.enums.StatutEtape;

public record EtapeResponse(
        Long id,
        Long stageId,
        String titre,
        String description,
        Integer ordre,
        LocalDate dateLimite,
        StatutEtape statut,
        LocalDateTime dateValidation,
        String commentaireValidation) {

    public static EtapeResponse from(EtapeStage e) {
        return new EtapeResponse(
                e.getId(),
                e.getStage().getId(),
                e.getTitre(),
                e.getDescription(),
                e.getOrdre(),
                e.getDateLimite(),
                e.getStatut(),
                e.getDateValidation(),
                e.getCommentaireValidation());
    }
}
