package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.iit.gestionstages.entity.Etudiant;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    @EntityGraph(attributePaths = "encadrant")
    List<Etudiant> findAllByOrderByNomAscPrenomAsc();

    Optional<Etudiant> findByMatricule(String matricule);

    Optional<Etudiant> findByEmailIgnoreCase(String email);

    boolean existsByMatricule(String matricule);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Etudiant> findByEncadrantIdOrderByNomAscPrenomAsc(Long enseignantId);

    List<Etudiant> findByEncadrantIsNullOrderByNomAscPrenomAsc();

    boolean existsByEncadrantId(Long enseignantId);

    long countByEncadrantIsNull();

    @EntityGraph(attributePaths = "encadrant")
    @Query("""
            select e from Etudiant e
            where lower(e.nom) like lower(concat('%', :motCle, '%'))
               or lower(e.prenom) like lower(concat('%', :motCle, '%'))
               or lower(e.matricule) like lower(concat('%', :motCle, '%'))
               or lower(e.email) like lower(concat('%', :motCle, '%'))
            order by e.nom, e.prenom
            """)
    List<Etudiant> rechercher(@Param("motCle") String motCle);

    /** Etudiants qui n'ont pas encore de stage. */
    @Query("select e from Etudiant e where not exists (select s from Stage s where s.etudiant = e) order by e.nom")
    List<Etudiant> findSansStage();

    @Query("select count(e) from Etudiant e where not exists (select s from Stage s where s.etudiant = e)")
    long countSansStage();

    /** Nombre d'etudiants par encadrant : [nom complet, nombre]. */
    @Query("""
            select concat(en.prenom, ' ', en.nom), count(e)
            from Etudiant e join e.encadrant en
            group by en.id, en.prenom, en.nom
            order by count(e) desc
            """)
    List<Object[]> compterParEncadrant();
}
