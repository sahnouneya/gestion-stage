package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EntrepriseService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository, StageRepository stageRepository) {
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<Entreprise> findAll() {
        return entrepriseRepository.findAllByOrderByRaisonSocialeAsc();
    }

    @Override
    public Entreprise findById(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    @Override
    public List<Entreprise> rechercher(String motCle) {
        if (!StringUtils.hasText(motCle)) {
            return findAll();
        }
        String k = motCle.trim();
        return entrepriseRepository
                .findByRaisonSocialeContainingIgnoreCaseOrSecteurActiviteContainingIgnoreCaseOrderByRaisonSocialeAsc(k, k);
    }

    @Override
    @Transactional
    public Entreprise create(Entreprise entreprise) {
        if (entrepriseRepository.existsByRaisonSocialeIgnoreCase(entreprise.getRaisonSociale())) {
            throw new DuplicateResourceException("L'entreprise " + entreprise.getRaisonSociale() + " existe deja");
        }
        entreprise.setId(null);
        return entrepriseRepository.save(entreprise);
    }

    @Override
    @Transactional
    public Entreprise update(Long id, Entreprise donnees) {
        Entreprise entreprise = findById(id);
        if (entrepriseRepository.existsByRaisonSocialeIgnoreCaseAndIdNot(donnees.getRaisonSociale(), id)) {
            throw new DuplicateResourceException("L'entreprise " + donnees.getRaisonSociale() + " existe deja");
        }
        entreprise.setRaisonSociale(donnees.getRaisonSociale());
        entreprise.setSecteurActivite(donnees.getSecteurActivite());
        entreprise.setAdresse(donnees.getAdresse());
        entreprise.setVille(donnees.getVille());
        entreprise.setEmail(donnees.getEmail());
        entreprise.setTelephone(donnees.getTelephone());
        entreprise.setSiteWeb(donnees.getSiteWeb());
        return entreprise;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Entreprise entreprise = findById(id);
        if (stageRepository.existsByEntrepriseId(id)) {
            throw new BusinessException("Impossible de supprimer l'entreprise : elle accueille des stages");
        }
        entrepriseRepository.delete(entreprise);
    }
}
