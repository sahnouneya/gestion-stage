package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.enums.TypeLivrable;

import java.util.List;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

    List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);

    List<Livrable> findByStageIdAndTypeOrderByDateDepotDesc(Long stageId, TypeLivrable type);

    long countByStageId(Long stageId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Livrable l set l.etape = null where l.etape.id = :etapeId")
    int detacherEtape(@Param("etapeId") Long etapeId);
}
