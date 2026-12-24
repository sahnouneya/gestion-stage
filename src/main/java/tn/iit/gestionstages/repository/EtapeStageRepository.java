package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.enums.StatutEtape;

import java.util.List;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {

    List<EtapeStage> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStageId(Long stageId);

    long countByStageIdAndStatut(Long stageId, StatutEtape statut);

    long countByStatut(StatutEtape statut);

    boolean existsByStageIdAndOrdre(Long stageId, Integer ordre);

    boolean existsByStageIdAndOrdreAndIdNot(Long stageId, Integer ordre, Long id);

    @Query("select coalesce(max(e.ordre), 0) from EtapeStage e where e.stage.id = :stageId")
    int findMaxOrdre(@Param("stageId") Long stageId);

    /** Etapes soumises en attente de validation chez un encadrant. */
    @Query("""
            select e from EtapeStage e join fetch e.stage s join fetch s.etudiant et
            where et.encadrant.id = :enseignantId and e.statut = :statut
            order by e.dateModification
            """)
    List<EtapeStage> findByEncadrantAndStatut(@Param("enseignantId") Long enseignantId,
                                              @Param("statut") StatutEtape statut);
}
