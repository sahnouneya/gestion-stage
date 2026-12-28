package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.entity.Etudiant;

public record EtudiantResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String matricule,
        String filiere,
        String niveau,
        Long encadrantId,
        String encadrantNom) {

    public static EtudiantResponse from(Etudiant e) {
        return new EtudiantResponse(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getTelephone(),
                e.getMatricule(),
                e.getFiliere(),
                e.getNiveau(),
                e.getEncadrant() == null ? null : e.getEncadrant().getId(),
                e.getEncadrant() == null ? null : e.getEncadrant().getNomComplet());
    }
}
