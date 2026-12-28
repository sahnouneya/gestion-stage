package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.entity.Entreprise;

public record EntrepriseResponse(
        Long id,
        String raisonSociale,
        String secteurActivite,
        String adresse,
        String ville,
        String email,
        String telephone,
        String siteWeb) {

    public static EntrepriseResponse from(Entreprise e) {
        return new EntrepriseResponse(
                e.getId(),
                e.getRaisonSociale(),
                e.getSecteurActivite(),
                e.getAdresse(),
                e.getVille(),
                e.getEmail(),
                e.getTelephone(),
                e.getSiteWeb());
    }
}
