package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutReunion;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.support.StageAccessChecker;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageRepository stageRepository;
    private final ObservationRepository observationRepository;
    private final StageAccessChecker accessChecker;

    public ReunionServiceImpl(ReunionRepository reunionRepository,
                              StageRepository stageRepository,
                              ObservationRepository observationRepository,
                              StageAccessChecker accessChecker) {
        this.reunionRepository = reunionRepository;
        this.stageRepository = stageRepository;
        this.observationRepository = observationRepository;
        this.accessChecker = accessChecker;
    }

    @Override
    public List<Reunion> findByStage(Long stageId) {
        return reunionRepository.findByStageIdOrderByDateReunionDesc(stageId);
    }

    @Override
    public List<Reunion> findByEnseignant(Long enseignantId) {
        return reunionRepository.findByStageEtudiantEncadrantIdOrderByDateReunionDesc(enseignantId);
    }

    @Override
    public List<Reunion> findAVenir(Long enseignantId) {
        return reunionRepository.findByStageEtudiantEncadrantIdAndStatutAndDateReunionAfterOrderByDateReunionAsc(
                enseignantId, StatutReunion.PLANIFIEE, LocalDateTime.now());
    }

    @Override
    public Reunion findById(Long id) {
        return reunionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reunion", id));
    }

    @Override
    @Transactional
    public Reunion planifier(Long stageId, Long enseignantId, Reunion reunion) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        accessChecker.verifierEncadrant(stage, enseignantId);
        accessChecker.verifierModifiable(stage);
        if (reunion.getDateReunion() == null) {
            throw new BusinessException("La date de la reunion est obligatoire");
        }
        reunion.setId(null);
        reunion.setStatut(StatutReunion.PLANIFIEE);
        stage.ajouterReunion(reunion);
        return reunionRepository.save(reunion);
    }

    @Override
    @Transactional
    public Reunion update(Long id, Long enseignantId, Reunion donnees) {
        Reunion reunion = chargerPourEncadrant(id, enseignantId);
        if (reunion.getStatut() == StatutReunion.ANNULEE) {
            throw new BusinessException("Une reunion annulee ne peut plus etre modifiee");
        }
        if (donnees.getDateReunion() != null) {
            reunion.setDateReunion(donnees.getDateReunion());
        }
        reunion.setLieu(donnees.getLieu());
        reunion.setOrdreDuJour(donnees.getOrdreDuJour());
        reunion.setCompteRendu(donnees.getCompteRendu());
        return reunion;
    }

    @Override
    @Transactional
    public Reunion marquerRealisee(Long id, Long enseignantId, String compteRendu) {
        Reunion reunion = chargerPourEncadrant(id, enseignantId);
        if (reunion.getStatut() != StatutReunion.PLANIFIEE) {
            throw new BusinessException("Seule une reunion planifiee peut etre marquee comme realisee");
        }
        reunion.setStatut(StatutReunion.REALISEE);
        reunion.setCompteRendu(compteRendu);
        return reunion;
    }

    @Override
    @Transactional
    public Reunion annuler(Long id, Long enseignantId) {
        Reunion reunion = chargerPourEncadrant(id, enseignantId);
        if (reunion.getStatut() != StatutReunion.PLANIFIEE) {
            throw new BusinessException("Seule une reunion planifiee peut etre annulee");
        }
        reunion.setStatut(StatutReunion.ANNULEE);
        return reunion;
    }

    @Override
    @Transactional
    public void delete(Long id, Long enseignantId) {
        chargerPourEncadrant(id, enseignantId);
        // Les observations liees sont conservees mais detachees de la reunion.
        observationRepository.detacherReunion(id);
        Reunion reunion = findById(id);
        reunion.getStage().getReunions().remove(reunion);
    }

    private Reunion chargerPourEncadrant(Long id, Long enseignantId) {
        Reunion reunion = findById(id);
        accessChecker.verifierEncadrant(reunion.getStage(), enseignantId);
        accessChecker.verifierModifiable(reunion.getStage());
        return reunion;
    }
}
