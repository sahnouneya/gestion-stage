package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.entity.Entreprise;

import java.util.List;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    List<Entreprise> findAllByOrderByRaisonSocialeAsc();

    boolean existsByRaisonSocialeIgnoreCase(String raisonSociale);

    boolean existsByRaisonSocialeIgnoreCaseAndIdNot(String raisonSociale, Long id);

    List<Entreprise> findByVilleIgnoreCaseOrderByRaisonSocialeAsc(String ville);

    List<Entreprise> findByRaisonSocialeContainingIgnoreCaseOrSecteurActiviteContainingIgnoreCaseOrderByRaisonSocialeAsc(
            String raisonSociale, String secteur);
}
