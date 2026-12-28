package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Avancement;

public record AvancementResponse(
        Long id,
        Long stageId,
        Long etapeId,
        String description,
        Integer pourcentage,
        String difficultes,
        LocalDateTime dateDeclaration) {

    public static AvancementResponse from(Avancement e) {
        return new AvancementResponse(
                e.getId(),
                e.getStage().getId(),
                e.getEtape() == null ? null : e.getEtape().getId(),
                e.getDescription(),
                e.getPourcentage(),
                e.getDifficultes(),
                e.getDateDeclaration());
    }
}
