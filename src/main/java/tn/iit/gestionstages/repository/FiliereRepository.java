package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import tn.iit.gestionstages.entity.Filiere;

import java.util.List;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {

    List<Filiere> findAllByOrderByNomAsc();

    boolean existsByNomIgnoreCase(String nom);

    boolean existsByNom(String nom);

    @Query("select count(e) from Etudiant e where e.filiere = ?1")
    long compterEtudiants(String nom);

    @Modifying
    @Query("update Etudiant e set e.filiere = ?2 where e.filiere = ?1")
    void renommerChezEtudiants(String ancien, String nouveau);

    @Query("select distinct e.filiere from Etudiant e where e.filiere is not null and e.filiere <> ''")
    List<String> filieresDesEtudiants();
}
