package tn.iit.gestionstages.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Filiere;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.FiliereRepository;

import java.util.List;

@Service
@Transactional
public class FiliereService {

    private final FiliereRepository filieres;

    public FiliereService(FiliereRepository filieres) {
        this.filieres = filieres;
    }

    @Transactional(readOnly = true)
    public List<Filiere> findAll() {
        return filieres.findAllByOrderByNomAsc();
    }

    public Filiere creer(String nom) {
        return filieres.save(new Filiere(verifier(nom)));
    }

    /** Le nouveau nom est reporté sur les étudiants concernés. */
    public Filiere renommer(Long id, String nom) {
        Filiere filiere = trouver(id);
        String ancien = filiere.getNom();
        if (nom != null && ancien.equalsIgnoreCase(nom.trim())) {
            filiere.setNom(nom.trim());
        } else {
            filiere.setNom(verifier(nom));
        }
        filieres.renommerChezEtudiants(ancien, filiere.getNom());
        return filiere;
    }

    public void supprimer(Long id) {
        Filiere filiere = trouver(id);
        if (filieres.compterEtudiants(filiere.getNom()) > 0) {
            throw new BusinessException("Impossible de supprimer : des étudiants sont inscrits dans cette filière");
        }
        filieres.delete(filiere);
    }

    /** Au premier démarrage, reprend les filières déjà saisies. */
    @EventListener(ApplicationReadyEvent.class)
    public void importer() {
        if (filieres.count() == 0) {
            filieres.filieresDesEtudiants().forEach(nom -> filieres.save(new Filiere(nom)));
        }
    }

    private Filiere trouver(Long id) {
        return filieres.findById(id).orElseThrow(() -> new ResourceNotFoundException("Filiere", id));
    }

    private String verifier(String nom) {
        if (nom == null || nom.isBlank() || nom.trim().length() > 80) {
            throw new BusinessException("Le nom de la filière est obligatoire (80 caractères maximum)");
        }
        if (filieres.existsByNomIgnoreCase(nom.trim())) {
            throw new DuplicateResourceException("La filière " + nom.trim() + " existe déjà");
        }
        return nom.trim();
    }
}
