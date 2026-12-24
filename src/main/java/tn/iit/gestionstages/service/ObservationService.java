package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.enums.TypeObservation;

import java.util.List;

public interface ObservationService {

    /** Etudiant / enseignant : consulter les observations d'un stage. */
    List<Observation> findByStage(Long stageId);

    List<Observation> findByStageAndType(Long stageId, TypeObservation type);

    Observation findById(Long id);

    /** Enseignant : ajoute une observation ou recommandation (reunionId optionnel). */
    Observation ajouter(Long stageId, Long enseignantId, Observation observation, Long reunionId);

    Observation update(Long id, Long enseignantId, Observation observation);

    void delete(Long id, Long enseignantId);
}
