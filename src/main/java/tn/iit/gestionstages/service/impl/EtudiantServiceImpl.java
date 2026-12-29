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
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EtudiantService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final StageRepository stageRepository;
    private final tn.iit.gestionstages.repository.FiliereRepository filiereRepository;

    public EtudiantServiceImpl(EtudiantRepository etudiantRepository,
                               EnseignantRepository enseignantRepository,
                               StageRepository stageRepository,
                               tn.iit.gestionstages.repository.FiliereRepository filiereRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.stageRepository = stageRepository;
        this.filiereRepository = filiereRepository;
    }

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAllByOrderByNomAscPrenomAsc();
    }

    @Override
    public Etudiant findById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
    }

    @Override
    public Etudiant findByEmail(String email) {
        return etudiantRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun etudiant avec l'email " + email));
    }

    @Override
    public List<Etudiant> rechercher(String motCle) {
        return StringUtils.hasText(motCle) ? etudiantRepository.rechercher(motCle.trim()) : findAll();
    }

    @Override
    public List<Etudiant> findSansEncadrant() {
        return etudiantRepository.findByEncadrantIsNullOrderByNomAscPrenomAsc();
    }

    @Override
    public List<Etudiant> findSansStage() {
        return etudiantRepository.findSansStage();
    }

    @Override
    @Transactional
    public Etudiant create(Etudiant etudiant) {
        if (etudiantRepository.existsByEmailIgnoreCase(etudiant.getEmail())) {
            throw new DuplicateResourceException("Un etudiant avec l'email " + etudiant.getEmail() + " existe deja");
        }
        if (etudiantRepository.existsByMatricule(etudiant.getMatricule())) {
            throw new DuplicateResourceException("Le matricule " + etudiant.getMatricule() + " existe deja");
        }
        verifierFiliere(etudiant.getFiliere());
        etudiant.setId(null);
        etudiant.setEncadrant(resoudreEncadrant(etudiant.getEncadrant()));
        return etudiantRepository.save(etudiant);
    }

    @Override
    @Transactional
    public Etudiant update(Long id, Etudiant donnees) {
        Etudiant etudiant = findById(id);
        if (etudiantRepository.existsByEmailIgnoreCaseAndIdNot(donnees.getEmail(), id)) {
            throw new DuplicateResourceException("Un etudiant avec l'email " + donnees.getEmail() + " existe deja");
        }
        if (etudiantRepository.existsByMatriculeAndIdNot(donnees.getMatricule(), id)) {
            throw new DuplicateResourceException("Le matricule " + donnees.getMatricule() + " existe deja");
        }
        verifierFiliere(donnees.getFiliere());
        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        etudiant.setTelephone(donnees.getTelephone());
        etudiant.setMatricule(donnees.getMatricule());
        etudiant.setFiliere(donnees.getFiliere());
        etudiant.setNiveau(donnees.getNiveau());
        if (donnees.getEncadrant() != null) {
            etudiant.setEncadrant(resoudreEncadrant(donnees.getEncadrant()));
        }
        return etudiant;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Etudiant etudiant = findById(id);
        if (stageRepository.existsByEtudiantId(id)) {
            throw new BusinessException("Impossible de supprimer l'etudiant : un stage lui est associe");
        }
        etudiantRepository.delete(etudiant);
    }

    @Override
    @Transactional
    public Etudiant affecterEncadrant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = findById(etudiantId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));
        etudiant.setEncadrant(enseignant);
        return etudiant;
    }

    @Override
    @Transactional
    public Etudiant retirerEncadrant(Long etudiantId) {
        Etudiant etudiant = findById(etudiantId);
        etudiant.setEncadrant(null);
        return etudiant;
    }

    /** Liste vide (premier démarrage, tests) : pas encore de contrôle. */
    private void verifierFiliere(String filiere) {
        if (filiereRepository.count() > 0 && (filiere == null || !filiereRepository.existsByNom(filiere))) {
            throw new BusinessException("Choisissez une filière dans la liste");
        }
    }

    private Enseignant resoudreEncadrant(Enseignant encadrant) {
        if (encadrant == null || encadrant.getId() == null) {
            return null;
        }
        return enseignantRepository.findById(encadrant.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", encadrant.getId()));
    }
}
