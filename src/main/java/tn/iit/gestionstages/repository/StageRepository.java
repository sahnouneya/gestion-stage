package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.entity.enums.StatutStage;

import java.util.List;
import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {


    @EntityGraph(attributePaths = {"etudiant", "etudiant.encadrant", "entreprise"})
    @Query("select s from Stage s order by s.dateDebut desc")
    List<Stage> findAllAvecDetails();

    @EntityGraph(attributePaths = {"etudiant", "etudiant.encadrant", "entreprise"})
    Optional<Stage> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"etudiant", "etudiant.encadrant", "entreprise"})
    Optional<Stage> findByEtudiantId(Long etudiantId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByEtudiantEncadrantIdOrderByDateDebutDesc(Long enseignantId);

    @EntityGraph(attributePaths = {"etudiant", "etudiant.encadrant", "entreprise"})
    List<Stage> findByStatutOrderByDateDebutDesc(StatutStage statut);

    @EntityGraph(attributePaths = {"etudiant", "etudiant.encadrant"})
    List<Stage> findByEntrepriseIdOrderByDateDebutDesc(Long entrepriseId);

    long countByStatut(StatutStage statut);

    // ---------- Statistiques ----------

    /** [StatutStage, nombre] */
    @Query("select s.statut, count(s) from Stage s group by s.statut")
    List<Object[]> compterParStatut();

    /** [raison sociale, nombre] */
    @Query("""
            select e.raisonSociale, count(s)
            from Stage s join s.entreprise e
            group by e.id, e.raisonSociale
            order by count(s) desc
            """)
    List<Object[]> compterParEntreprise();

    /** Par stage ayant des etapes : [id stage, nb etapes, nb etapes au statut donne]. */
    @Query("""
            select s.id, count(et), sum(case when et.statut = :statut then 1 else 0 end)
            from Stage s join s.etapes et
            group by s.id
            """)
    List<Object[]> compterEtapesParStage(@Param("statut") StatutEtape statut);
}
