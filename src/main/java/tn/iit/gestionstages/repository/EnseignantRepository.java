package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Enseignant;

import java.util.List;
import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {

    List<Enseignant> findAllByOrderByNomAscPrenomAsc();

    Optional<Enseignant> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Enseignant> findByDepartementIgnoreCaseOrderByNomAsc(String departement);

    List<Enseignant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc(String nom, String prenom);
}
