package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.enums.TypeLivrable;

public record LivrableResponse(
        Long id,
        Long stageId,
        Long etapeId,
        String titre,
        String description,
        String lien,
        TypeLivrable type,
        LocalDateTime dateDepot) {

    public static LivrableResponse from(Livrable e) {
        return new LivrableResponse(
                e.getId(),
                e.getStage().getId(),
                e.getEtape() == null ? null : e.getEtape().getId(),
                e.getTitre(),
                e.getDescription(),
                e.getLien(),
                e.getType(),
                e.getDateDepot());
    }
}
