package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import tn.iit.gestionstages.entity.Stage;

public record StageCreationRequest(
        @NotBlank @Size(max = 200) String sujet,
        @Size(max = 2000) String description,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @Size(max = 120) String tuteurEntreprise,
        @NotNull Long etudiantId,
        @NotNull Long entrepriseId) {

    public Stage toEntity() {
        Stage e = new Stage();
        e.setSujet(sujet);
        e.setDescription(description);
        e.setDateDebut(dateDebut);
        e.setDateFin(dateFin);
        e.setTuteurEntreprise(tuteurEntreprise);
        return e;
    }
}
