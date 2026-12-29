package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.support.StageAccessChecker;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;
    private final EtapeStageRepository etapeRepository;
    private final StageAccessChecker accessChecker;

    public LivrableServiceImpl(LivrableRepository livrableRepository,
                               StageRepository stageRepository,
                               EtapeStageRepository etapeRepository,
                               StageAccessChecker accessChecker) {
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.accessChecker = accessChecker;
    }

    @Override
    public List<Livrable> findByStage(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId);
    }

    @Override
    public Livrable findById(Long id) {
        return livrableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", id));
    }

    @Override
    @Transactional
    public Livrable deposer(Long stageId, Long etudiantId, Livrable livrable, Long etapeId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        accessChecker.verifierEtudiant(stage, etudiantId);
        accessChecker.verifierModifiable(stage);

        livrable.setId(null);
        livrable.setDateDepot(null);
        livrable.setEtape(chargerEtape(stageId, etapeId));
        stage.ajouterLivrable(livrable);
        return livrableRepository.save(livrable);
    }

    @Override
    @Transactional
    public Livrable update(Long id, Long etudiantId, Livrable donnees) {
        Livrable livrable = findById(id);
        accessChecker.verifierEtudiant(livrable.getStage(), etudiantId);
        accessChecker.verifierModifiable(livrable.getStage());
        livrable.setTitre(donnees.getTitre());
        livrable.setDescription(donnees.getDescription());
        livrable.setLien(donnees.getLien());
        if (donnees.getType() != null) {
            livrable.setType(donnees.getType());
        }
        return livrable;
    }

    @Override
    @Transactional
    public void delete(Long id, Long etudiantId) {
        Livrable livrable = findById(id);
        Stage stage = livrable.getStage();
        accessChecker.verifierEtudiant(stage, etudiantId);
        accessChecker.verifierModifiable(stage);
        stage.getLivrables().remove(livrable);
    }

    private EtapeStage chargerEtape(Long stageId, Long etapeId) {
        if (etapeId == null) {
            return null;
        }
        EtapeStage etape = etapeRepository.findById(etapeId)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", etapeId));
        if (!Objects.equals(etape.getStage().getId(), stageId)) {
            throw new BusinessException("L'etape " + etapeId + " n'appartient pas a ce stage");
        }
        return etape;
    }
}
