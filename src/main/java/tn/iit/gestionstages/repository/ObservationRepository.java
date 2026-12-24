package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.enums.TypeObservation;

import java.util.List;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    @EntityGraph(attributePaths = "auteur")
    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

    @EntityGraph(attributePaths = "auteur")
    List<Observation> findByStageIdAndTypeOrderByDateCreationDesc(Long stageId, TypeObservation type);

    List<Observation> findByReunionId(Long reunionId);

    boolean existsByAuteurId(Long enseignantId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Observation o set o.reunion = null where o.reunion.id = :reunionId")
    int detacherReunion(@Param("reunionId") Long reunionId);
}
