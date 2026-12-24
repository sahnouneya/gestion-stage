package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutStage;

import java.util.List;
import java.util.Optional;

public interface StageService {

    List<Stage> findAll();

    List<Stage> findByStatut(StatutStage statut);

    Stage findById(Long id);

    /** Etudiant : consulter son stage (exception si aucun). */
    Stage findByEtudiant(Long etudiantId);

    Optional<Stage> findOptionalByEtudiant(Long etudiantId);

    List<Stage> findByEncadrant(Long enseignantId);

    List<Stage> findByEntreprise(Long entrepriseId);

    Stage create(Stage stage, Long etudiantId, Long entrepriseId);

    /** Met a jour les informations du stage (sujet, dates, tuteur...) et eventuellement l'entreprise. */
    Stage update(Long id, Stage stage, Long entrepriseId);

    /** Change le statut en respectant les transitions autorisees (voir StatutStage). */
    Stage changerStatut(Long id, StatutStage nouveauStatut);

    void delete(Long id);
}
