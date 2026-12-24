package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Avancement;

import java.util.List;
import java.util.Optional;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {

    List<Avancement> findByStageIdOrderByDateDeclarationDesc(Long stageId);

    Optional<Avancement> findFirstByStageIdOrderByDateDeclarationDesc(Long stageId);

    /** Detache les declarations d'une etape avant sa suppression. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Avancement a set a.etape = null where a.etape.id = :etapeId")
    int detacherEtape(@Param("etapeId") Long etapeId);
}
