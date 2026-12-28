package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.DemandeStage;

import java.util.List;

public interface DemandeStageRepository extends JpaRepository<DemandeStage, Long> {
    List<DemandeStage> findAllByOrderByIdDesc();

    List<DemandeStage> findByEtudiantIdOrderByIdDesc(Long etudiantId);

    boolean existsByEtudiantIdAndStatut(Long etudiantId, DemandeStage.Statut statut);
}
