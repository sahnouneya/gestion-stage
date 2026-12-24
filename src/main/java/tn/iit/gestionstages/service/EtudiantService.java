package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Etudiant;

import java.util.List;

public interface EtudiantService {

    List<Etudiant> findAll();

    Etudiant findById(Long id);

    Etudiant findByEmail(String email);

    /** Recherche sur nom, prenom, matricule, email (tous si motCle vide). */
    List<Etudiant> rechercher(String motCle);

    List<Etudiant> findSansEncadrant();

    List<Etudiant> findSansStage();

    Etudiant create(Etudiant etudiant);

    Etudiant update(Long id, Etudiant etudiant);

    void delete(Long id);

    /** Administrateur : affecte un enseignant encadrant a un etudiant. */
    Etudiant affecterEncadrant(Long etudiantId, Long enseignantId);

    Etudiant retirerEncadrant(Long etudiantId);
}
