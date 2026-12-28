package tn.iit.gestionstages.dto;

import java.time.LocalDate;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutStage;

public record StageResponse(
        Long id,
        String sujet,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        String tuteurEntreprise,
        StatutStage statut,
        int tauxAvancement,
        Long etudiantId,
        String etudiantNom,
        Long entrepriseId,
        String entrepriseNom,
        Long encadrantId,
        String encadrantNom) {

    public static StageResponse from(Stage e) {
        return new StageResponse(
                e.getId(),
                e.getSujet(),
                e.getDescription(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getTuteurEntreprise(),
                e.getStatut(),
                e.getTauxAvancement(),
                e.getEtudiant().getId(),
                e.getEtudiant().getNomComplet(),
                e.getEntreprise().getId(),
                e.getEntreprise().getRaisonSociale(),
                e.getEncadrant() == null ? null : e.getEncadrant().getId(),
                e.getEncadrant() == null ? null : e.getEncadrant().getNomComplet());
    }
}
