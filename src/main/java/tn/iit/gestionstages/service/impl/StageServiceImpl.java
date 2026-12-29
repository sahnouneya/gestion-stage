package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EntrepriseRepository entrepriseRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
    }

    @Override
    public List<Stage> findAll() {
        return stageRepository.findAllAvecDetails();
    }

    @Override
    public List<Stage> findByStatut(StatutStage statut) {
        return stageRepository.findByStatutOrderByDateDebutDesc(statut);
    }

    @Override
    public Stage findById(Long id) {
        return stageRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    @Override
    public Stage findByEtudiant(Long etudiantId) {
        return findOptionalByEtudiant(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun stage pour l'etudiant " + etudiantId));
    }

    @Override
    public Optional<Stage> findOptionalByEtudiant(Long etudiantId) {
        return stageRepository.findByEtudiantId(etudiantId);
    }

    @Override
    public List<Stage> findByEncadrant(Long enseignantId) {
        return stageRepository.findByEtudiantEncadrantIdOrderByDateDebutDesc(enseignantId);
    }

    @Override
    public List<Stage> findByEntreprise(Long entrepriseId) {
        return stageRepository.findByEntrepriseIdOrderByDateDebutDesc(entrepriseId);
    }

    @Override
    @Transactional
    public Stage create(Stage stage, Long etudiantId, Long entrepriseId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", etudiantId));
        if (stageRepository.existsByEtudiantId(etudiantId)) {
            throw new BusinessException("L'etudiant " + etudiant.getNomComplet() + " a deja un stage");
        }
        verifierPeriode(stage.getDateDebut(), stage.getDateFin());

        stage.setId(null);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(chargerEntreprise(entrepriseId));
        stage.setStatut(StatutStage.EN_ATTENTE);
        return stageRepository.save(stage);
    }

    @Override
    @Transactional
    public Stage update(Long id, Stage donnees, Long entrepriseId) {
        Stage stage = findById(id);
        if (stage.getStatut().estCloture()) {
            throw new BusinessException("Un stage " + stage.getStatut().getLibelle().toLowerCase() + " ne peut plus etre modifie");
        }
        verifierPeriode(donnees.getDateDebut(), donnees.getDateFin());
        stage.setSujet(donnees.getSujet());
        stage.setDescription(donnees.getDescription());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.setTuteurEntreprise(donnees.getTuteurEntreprise());
        if (entrepriseId != null) {
            stage.setEntreprise(chargerEntreprise(entrepriseId));
        }
        return stage;
    }

    @Override
    @Transactional
    public Stage changerStatut(Long id, StatutStage nouveauStatut) {
        Stage stage = findById(id);
        if (!stage.getStatut().peutPasserA(nouveauStatut)) {
            throw new BusinessException("Transition interdite : " + stage.getStatut().getLibelle()
                    + " -> " + nouveauStatut.getLibelle());
        }
        if (nouveauStatut == StatutStage.VALIDE && !stage.toutesEtapesValidees()) {
            throw new BusinessException("Le stage ne peut etre valide que si toutes ses etapes sont validees");
        }
        stage.setStatut(nouveauStatut);
        return stage;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Stage stage = stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        stageRepository.delete(stage);
    }

    private Entreprise chargerEntreprise(Long entrepriseId) {
        if (entrepriseId == null) {
            throw new BusinessException("L'entreprise d'accueil est obligatoire");
        }
        return entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", entrepriseId));
    }

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new BusinessException("Les dates de debut et de fin sont obligatoires");
        }
        if (!fin.isAfter(debut)) {
            throw new BusinessException("La date de fin doit etre posterieure a la date de debut");
        }
    }
}
