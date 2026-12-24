package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Reunion;

import java.util.List;

public interface ReunionService {

    List<Reunion> findByStage(Long stageId);

    List<Reunion> findByEnseignant(Long enseignantId);

    List<Reunion> findAVenir(Long enseignantId);

    Reunion findById(Long id);

    Reunion planifier(Long stageId, Long enseignantId, Reunion reunion);

    Reunion update(Long id, Long enseignantId, Reunion reunion);

    Reunion marquerRealisee(Long id, Long enseignantId, String compteRendu);

    Reunion annuler(Long id, Long enseignantId);

    void delete(Long id, Long enseignantId);
}
