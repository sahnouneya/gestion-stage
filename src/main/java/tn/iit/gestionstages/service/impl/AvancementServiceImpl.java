package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.support.StageAccessChecker;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AvancementServiceImpl implements AvancementService {

    private final AvancementRepository avancementRepository;
    private final StageRepository stageRepository;
    private final EtapeStageRepository etapeRepository;
    private final StageAccessChecker accessChecker;

    public AvancementServiceImpl(AvancementRepository avancementRepository,
                                 StageRepository stageRepository,
                                 EtapeStageRepository etapeRepository,
                                 StageAccessChecker accessChecker) {
        this.avancementRepository = avancementRepository;
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.accessChecker = accessChecker;
    }

    @Override
    public List<Avancement> findByStage(Long stageId) {
        return avancementRepository.findByStageIdOrderByDateDeclarationDesc(stageId);
    }

    @Override
    public Optional<Avancement> findDernier(Long stageId) {
        return avancementRepository.findFirstByStageIdOrderByDateDeclarationDesc(stageId);
    }

    @Override
    @Transactional
    public Avancement declarer(Long stageId, Long etudiantId, Avancement avancement, Long etapeId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        accessChecker.verifierEtudiant(stage, etudiantId);
        accessChecker.verifierModifiable(stage);

        avancement.setId(null);
        avancement.setDateDeclaration(null);
        if (etapeId != null) {
            EtapeStage etape = etapeRepository.findById(etapeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Etape", etapeId));
            if (!Objects.equals(etape.getStage().getId(), stageId)) {
                throw new BusinessException("L'etape " + etapeId + " n'appartient pas a ce stage");
            }
            if (etape.getStatut() == StatutEtape.A_FAIRE) {
                etape.setStatut(StatutEtape.EN_COURS);
            }
            avancement.setEtape(etape);
        }
        EtapeStageServiceImpl.demarrerStageSiEnAttente(stage);
        stage.ajouterAvancement(avancement);
        return avancementRepository.save(avancement);
    }

    @Override
    @Transactional
    public void delete(Long id, Long etudiantId) {
        Avancement avancement = avancementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avancement", id));
        Stage stage = avancement.getStage();
        accessChecker.verifierEtudiant(stage, etudiantId);
        accessChecker.verifierModifiable(stage);
        stage.getAvancements().remove(avancement);
    }
}
