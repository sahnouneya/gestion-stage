package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.entity.Enseignant;

public record EnseignantResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String grade,
        String departement,
        String specialite) {

    public static EnseignantResponse from(Enseignant e) {
        return new EnseignantResponse(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getTelephone(),
                e.getGrade(),
                e.getDepartement(),
                e.getSpecialite());
    }
}
