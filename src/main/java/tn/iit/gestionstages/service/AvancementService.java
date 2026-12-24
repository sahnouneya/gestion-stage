package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Avancement;

import java.util.List;
import java.util.Optional;

public interface AvancementService {

    List<Avancement> findByStage(Long stageId);

    Optional<Avancement> findDernier(Long stageId);

    /** Etudiant : declare l'avancement de ses travaux (etapeId optionnel). */
    Avancement declarer(Long stageId, Long etudiantId, Avancement avancement, Long etapeId);

    void delete(Long id, Long etudiantId);
}
