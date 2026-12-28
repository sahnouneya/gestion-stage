package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import tn.iit.gestionstages.entity.Avancement;

public record AvancementRequest(
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Min(0) @Max(100) Integer pourcentage,
        @Size(max = 1000) String difficultes,
        Long etapeId) {

    public Avancement toEntity() {
        Avancement e = new Avancement();
        e.setDescription(description);
        e.setPourcentage(pourcentage);
        e.setDifficultes(difficultes);
        return e;
    }
}
