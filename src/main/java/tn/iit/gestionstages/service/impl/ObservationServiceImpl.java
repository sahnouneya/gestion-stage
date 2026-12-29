package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.TypeObservation;
import tn.iit.gestionstages.exception.AccessDeniedBusinessException;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.support.StageAccessChecker;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final StageRepository stageRepository;
    private final ReunionRepository reunionRepository;
    private final StageAccessChecker accessChecker;

    public ObservationServiceImpl(ObservationRepository observationRepository,
                                  StageRepository stageRepository,
                                  ReunionRepository reunionRepository,
                                  StageAccessChecker accessChecker) {
        this.observationRepository = observationRepository;
        this.stageRepository = stageRepository;
        this.reunionRepository = reunionRepository;
        this.accessChecker = accessChecker;
    }

    @Override
    public List<Observation> findByStage(Long stageId) {
        return observationRepository.findByStageIdOrderByDateCreationDesc(stageId);
    }

    @Override
    public List<Observation> findByStageAndType(Long stageId, TypeObservation type) {
        return observationRepository.findByStageIdAndTypeOrderByDateCreationDesc(stageId, type);
    }

    @Override
    public Observation findById(Long id) {
        return observationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", id));
    }

    @Override
    @Transactional
    public Observation ajouter(Long stageId, Long enseignantId, Observation observation, Long reunionId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
        accessChecker.verifierEncadrant(stage, enseignantId);
        accessChecker.verifierModifiable(stage);

        observation.setId(null);
        observation.setAuteur(stage.getEncadrant());
        if (observation.getType() == null) {
            observation.setType(TypeObservation.OBSERVATION);
        }
        if (reunionId != null) {
            Reunion reunion = reunionRepository.findById(reunionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Reunion", reunionId));
            if (!Objects.equals(reunion.getStage().getId(), stageId)) {
                throw new BusinessException("La reunion " + reunionId + " n'appartient pas a ce stage");
            }
            observation.setReunion(reunion);
        }
        stage.ajouterObservation(observation);
        return observationRepository.save(observation);
    }

    @Override
    @Transactional
    public Observation update(Long id, Long enseignantId, Observation donnees) {
        Observation observation = chargerPourAuteur(id, enseignantId);
        observation.setContenu(donnees.getContenu());
        if (donnees.getType() != null) {
            observation.setType(donnees.getType());
        }
        return observation;
    }

    @Override
    @Transactional
    public void delete(Long id, Long enseignantId) {
        Observation observation = chargerPourAuteur(id, enseignantId);
        observation.getStage().getObservations().remove(observation);
    }

    private Observation chargerPourAuteur(Long id, Long enseignantId) {
        Observation observation = findById(id);
        Enseignant auteur = observation.getAuteur();
        if (!Objects.equals(auteur.getId(), enseignantId)) {
            throw new AccessDeniedBusinessException("Seul l'auteur peut modifier ou supprimer cette observation");
        }
        accessChecker.verifierModifiable(observation.getStage());
        return observation;
    }
}
