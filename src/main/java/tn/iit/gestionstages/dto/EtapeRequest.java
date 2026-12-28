package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import tn.iit.gestionstages.entity.EtapeStage;

public record EtapeRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @Min(1) Integer ordre,
        LocalDate dateLimite) {

    public EtapeStage toEntity() {
        EtapeStage e = new EtapeStage();
        e.setTitre(titre);
        e.setDescription(description);
        e.setOrdre(ordre);
        e.setDateLimite(dateLimite);
        return e;
    }
}
