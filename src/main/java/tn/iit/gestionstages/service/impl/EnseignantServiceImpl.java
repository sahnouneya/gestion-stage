package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.service.EnseignantService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final ObservationRepository observationRepository;

    public EnseignantServiceImpl(EnseignantRepository enseignantRepository,
                                 EtudiantRepository etudiantRepository,
                                 ObservationRepository observationRepository) {
        this.enseignantRepository = enseignantRepository;
        this.etudiantRepository = etudiantRepository;
        this.observationRepository = observationRepository;
    }

    @Override
    public List<Enseignant> findAll() {
        return enseignantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    public Enseignant findById(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    public Enseignant findByEmail(String email) {
        return enseignantRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun enseignant avec l'email " + email));
    }

    @Override
    public List<Enseignant> rechercher(String motCle) {
        if (!StringUtils.hasText(motCle)) {
            return findAll();
        }
        String k = motCle.trim();
        return enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrderByNomAsc(k, k);
    }

    @Override
    @Transactional
    public Enseignant create(Enseignant enseignant) {
        if (enseignantRepository.existsByEmailIgnoreCase(enseignant.getEmail())) {
            throw new DuplicateResourceException("Un enseignant avec l'email " + enseignant.getEmail() + " existe deja");
        }
        enseignant.setId(null);
        return enseignantRepository.save(enseignant);
    }

    @Override
    @Transactional
    public Enseignant update(Long id, Enseignant donnees) {
        Enseignant enseignant = findById(id);
        if (enseignantRepository.existsByEmailIgnoreCaseAndIdNot(donnees.getEmail(), id)) {
            throw new DuplicateResourceException("Un enseignant avec l'email " + donnees.getEmail() + " existe deja");
        }
        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(donnees.getEmail());
        enseignant.setTelephone(donnees.getTelephone());
        enseignant.setGrade(donnees.getGrade());
        enseignant.setDepartement(donnees.getDepartement());
        enseignant.setSpecialite(donnees.getSpecialite());
        return enseignant;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Enseignant enseignant = findById(id);
        if (etudiantRepository.existsByEncadrantId(id)) {
            throw new BusinessException("Impossible de supprimer l'enseignant : des etudiants lui sont affectes");
        }
        if (observationRepository.existsByAuteurId(id)) {
            throw new BusinessException("Impossible de supprimer l'enseignant : il est l'auteur d'observations");
        }
        enseignantRepository.delete(enseignant);
    }

    @Override
    public List<Etudiant> findEtudiantsAffectes(Long enseignantId) {
        findById(enseignantId);
        return etudiantRepository.findByEncadrantIdOrderByNomAscPrenomAsc(enseignantId);
    }
}
