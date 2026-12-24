package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;

import java.util.List;

public interface EnseignantService {

    List<Enseignant> findAll();

    Enseignant findById(Long id);

    Enseignant findByEmail(String email);

    List<Enseignant> rechercher(String motCle);

    Enseignant create(Enseignant enseignant);

    Enseignant update(Long id, Enseignant enseignant);

    void delete(Long id);

    /** Enseignant : consulter les etudiants qui lui sont affectes. */
    List<Etudiant> findEtudiantsAffectes(Long enseignantId);
}
