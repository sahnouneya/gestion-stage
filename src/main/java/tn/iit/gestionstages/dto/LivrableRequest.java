package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.enums.TypeLivrable;
import org.hibernate.validator.constraints.URL;

public record LivrableRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @NotBlank @URL @Size(max = 500) String lien,
        TypeLivrable type,
        Long etapeId) {

    public Livrable toEntity() {
        Livrable e = new Livrable();
        e.setTitre(titre);
        e.setDescription(description);
        e.setLien(lien);
        if (type != null) {
            e.setType(type);
        }
        return e;
    }
}
