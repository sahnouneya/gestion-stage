package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import tn.iit.gestionstages.entity.Reunion;

public record ReunionRequest(
        @NotNull LocalDateTime dateReunion,
        @Size(max = 200) String lieu,
        @Size(max = 1000) String ordreDuJour,
        @Size(max = 4000) String compteRendu) {

    public Reunion toEntity() {
        Reunion e = new Reunion();
        e.setDateReunion(dateReunion);
        e.setLieu(lieu);
        e.setOrdreDuJour(ordreDuJour);
        e.setCompteRendu(compteRendu);
        return e;
    }
}
