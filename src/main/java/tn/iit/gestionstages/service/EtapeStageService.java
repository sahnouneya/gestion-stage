package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.EtapeStage;

import java.util.List;

public interface EtapeStageService {

    List<EtapeStage> findByStage(Long stageId);

    EtapeStage findById(Long id);

    /** Etapes soumises qui attendent la validation de cet encadrant. */
    List<EtapeStage> findEnAttenteValidation(Long enseignantId);

    EtapeStage ajouter(Long stageId, EtapeStage etape);

    /** Cree le jalonnement standard si le stage n'a encore aucune etape. */
    List<EtapeStage> initialiserEtapesParDefaut(Long stageId);

    EtapeStage update(Long id, EtapeStage etape);

    void delete(Long id);

    /** Etudiant : soumet une etape a la validation de son encadrant. */
    EtapeStage soumettre(Long etapeId, Long etudiantId);

    /** Enseignant : valide une etape de progression. */
    EtapeStage valider(Long etapeId, Long enseignantId, String commentaire);

    /** Enseignant : rejette une etape soumise (l'etudiant pourra la resoumettre). */
    EtapeStage rejeter(Long etapeId, Long enseignantId, String commentaire);
}
