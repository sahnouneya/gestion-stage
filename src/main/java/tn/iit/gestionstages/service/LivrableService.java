package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Livrable;

import java.util.List;

public interface LivrableService {

    List<Livrable> findByStage(Long stageId);

    Livrable findById(Long id);

    /** Etudiant : depose les informations / le lien d'un livrable (etapeId optionnel). */
    Livrable deposer(Long stageId, Long etudiantId, Livrable livrable, Long etapeId);

    Livrable update(Long id, Long etudiantId, Livrable livrable);

    void delete(Long id, Long etudiantId);
}
