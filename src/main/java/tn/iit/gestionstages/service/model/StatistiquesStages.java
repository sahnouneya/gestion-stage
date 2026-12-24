package tn.iit.gestionstages.service.model;

import tn.iit.gestionstages.entity.enums.StatutStage;

import java.util.Map;

/**
 * Tableau de bord de l'administrateur pedagogique (objet de lecture immuable).
 */
public record StatistiquesStages(
        long nombreEtudiants,
        long nombreEnseignants,
        long nombreEntreprises,
        long nombreStages,
        long etudiantsSansEncadrant,
        long etudiantsSansStage,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        Map<String, Long> etudiantsParEncadrant,
        double tauxMoyenAvancement,
        long reunionsPlanifiees,
        long etapesEnAttenteValidation
) {
}
