package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.enums.StatutReunion;

import java.time.LocalDateTime;
import java.util.List;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageIdOrderByDateReunionDesc(Long stageId);

    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    List<Reunion> findByStageEtudiantEncadrantIdOrderByDateReunionDesc(Long enseignantId);

    @EntityGraph(attributePaths = {"stage", "stage.etudiant"})
    List<Reunion> findByStageEtudiantEncadrantIdAndStatutAndDateReunionAfterOrderByDateReunionAsc(
            Long enseignantId, StatutReunion statut, LocalDateTime apres);

    long countByStatut(StatutReunion statut);
}
