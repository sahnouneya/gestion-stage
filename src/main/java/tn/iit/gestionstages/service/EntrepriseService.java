package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Entreprise;

import java.util.List;

public interface EntrepriseService {

    List<Entreprise> findAll();

    Entreprise findById(Long id);

    List<Entreprise> rechercher(String motCle);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    void delete(Long id);
}
