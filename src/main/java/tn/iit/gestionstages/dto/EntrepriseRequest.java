package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import tn.iit.gestionstages.entity.Entreprise;

public record EntrepriseRequest(
        @NotBlank @Size(max = 150) String raisonSociale,
        @Size(max = 100) String secteurActivite,
        @Size(max = 200) String adresse,
        @Size(max = 80) String ville,
        @Email @Size(max = 120) String email,
        @Size(max = 20) String telephone,
        @Size(max = 200) String siteWeb) {

    public Entreprise toEntity() {
        Entreprise e = new Entreprise();
        e.setRaisonSociale(raisonSociale);
        e.setSecteurActivite(secteurActivite);
        e.setAdresse(adresse);
        e.setVille(ville);
        e.setEmail(email);
        e.setTelephone(telephone);
        e.setSiteWeb(siteWeb);
        return e;
    }
}
