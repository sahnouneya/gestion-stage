package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.entity.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EtapeStageService;
import tn.iit.gestionstages.service.support.StageAccessChecker;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EtapeStageServiceImpl implements EtapeStageService {

    /** Jalonnement standard propose a la creation d'un stage. */
    static final List<String[]> ETAPES_PAR_DEFAUT = List.of(
            new String[]{"Cahier des charges", "Analyse du besoin et redaction du cahier des charges"},
            new String[]{"Conception", "Architecture et modelisation UML"},
            new String[]{"Realisation", "Developpement et tests"},
            new String[]{"Rapport de stage", "Redaction et depot du rapport final"},
            new String[]{"Soutenance", "Preparation et presentation de la soutenance"}
    );

    private static final EnumSet<StatutEtape> SOUMISSIBLES =
            EnumSet.of(StatutEtape.A_FAIRE, StatutEtape.EN_COURS, StatutEtape.REJETEE);
    private static final EnumSet<StatutEtape> VALIDABLES =
            EnumSet.of(StatutEtape.EN_COURS, StatutEtape.SOUMISE);

    private final EtapeStageRepository etapeRepository;
    private final StageRepository stageRepository;
    private final AvancementRepository avancementRepository;
    private final LivrableRepository livrableRepository;
    private final StageAccessChecker accessChecker;

    public EtapeStageServiceImpl(EtapeStageRepository etapeRepository,
                                 StageRepository stageRepository,
                                 AvancementRepository avancementRepository,
                                 LivrableRepository livrableRepository,
                                 StageAccessChecker accessChecker) {
        this.etapeRepository = etapeRepository;
        this.stageRepository = stageRepository;
        this.avancementRepository = avancementRepository;
        this.livrableRepository = livrableRepository;
        this.accessChecker = accessChecker;
    }

    @Override
    public List<EtapeStage> findByStage(Long stageId) {
        return etapeRepository.findByStageIdOrderByOrdreAsc(stageId);
    }

    @Override
    public EtapeStage findById(Long id) {
        return etapeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", id));
    }

    @Override
    public List<EtapeStage> findEnAttenteValidation(Long enseignantId) {
        return etapeRepository.findByEncadrantAndStatut(enseignantId, StatutEtape.SOUMISE);
    }

    @Override
    @Transactional
    public EtapeStage ajouter(Long stageId, EtapeStage etape) {
        Stage stage = chargerStage(stageId);
        accessChecker.verifierModifiable(stage);
        if (etape.getOrdre() == null) {
            etape.setOrdre(etapeRepository.findMaxOrdre(stageId) + 1);
        } else if (etapeRepository.existsByStageIdAndOrdre(stageId, etape.getOrdre())) {
            throw new BusinessException("Une etape d'ordre " + etape.getOrdre() + " existe deja pour ce stage");
        }
        etape.setId(null);
        etape.setStatut(StatutEtape.A_FAIRE);
        etape.setDateValidation(null);
        stage.ajouterEtape(etape);
        return etapeRepository.save(etape);
    }

    @Override
    @Transactional
    public List<EtapeStage> initialiserEtapesParDefaut(Long stageId) {
        Stage stage = chargerStage(stageId);
        accessChecker.verifierModifiable(stage);
        if (etapeRepository.countByStageId(stageId) > 0) {
            throw new BusinessException("Le stage possede deja des etapes");
        }
        int ordre = 1;
        for (String[] modele : ETAPES_PAR_DEFAUT) {
            EtapeStage etape = new EtapeStage();
            etape.setTitre(modele[0]);
            etape.setDescription(modele[1]);
            etape.setOrdre(ordre++);
            stage.ajouterEtape(etape);
        }
        stageRepository.flush();
        return findByStage(stageId);
    }

    @Override
    @Transactional
    public EtapeStage update(Long id, EtapeStage donnees) {
        EtapeStage etape = findById(id);
        Long stageId = etape.getStage().getId();
        accessChecker.verifierModifiable(etape.getStage());
        if (donnees.getOrdre() != null && etapeRepository.existsByStageIdAndOrdreAndIdNot(stageId, donnees.getOrdre(), id)) {
            throw new BusinessException("Une etape d'ordre " + donnees.getOrdre() + " existe deja pour ce stage");
        }
        etape.setTitre(donnees.getTitre());
        etape.setDescription(donnees.getDescription());
        etape.setDateLimite(donnees.getDateLimite());
        if (donnees.getOrdre() != null) {
            etape.setOrdre(donnees.getOrdre());
        }
        return etape;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        EtapeStage etape = findById(id);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Une etape validee ne peut pas etre supprimee");
        }
        accessChecker.verifierModifiable(etape.getStage());
        // Les requetes de detachement vident le contexte de persistance : on recharge ensuite.
        avancementRepository.detacherEtape(id);
        livrableRepository.detacherEtape(id);
        EtapeStage aSupprimer = findById(id);
        aSupprimer.getStage().retirerEtape(aSupprimer);
    }

    @Override
    @Transactional
    public EtapeStage soumettre(Long etapeId, Long etudiantId) {
        EtapeStage etape = findById(etapeId);
        Stage stage = etape.getStage();
        accessChecker.verifierEtudiant(stage, etudiantId);
        accessChecker.verifierModifiable(stage);
        if (!SOUMISSIBLES.contains(etape.getStatut())) {
            throw new BusinessException("Une etape " + etape.getStatut().getLibelle().toLowerCase() + " ne peut pas etre soumise");
        }
        etape.setStatut(StatutEtape.SOUMISE);
        demarrerStageSiEnAttente(stage);
        return etape;
    }

    @Override
    @Transactional
    public EtapeStage valider(Long etapeId, Long enseignantId, String commentaire) {
        EtapeStage etape = findById(etapeId);
        Stage stage = etape.getStage();
        accessChecker.verifierEncadrant(stage, enseignantId);
        accessChecker.verifierModifiable(stage);
        if (!VALIDABLES.contains(etape.getStatut())) {
            throw new BusinessException("Seule une etape en cours ou soumise peut etre validee (statut actuel : "
                    + etape.getStatut().getLibelle() + ")");
        }
        etape.setStatut(StatutEtape.VALIDEE);
        etape.setDateValidation(LocalDateTime.now());
        etape.setCommentaireValidation(commentaire);

        demarrerStageSiEnAttente(stage);
        // Toutes les etapes validees : le stage passe automatiquement a TERMINE.
        if (stage.getStatut() == StatutStage.EN_COURS && stage.toutesEtapesValidees()) {
            stage.setStatut(StatutStage.TERMINE);
        }
        return etape;
    }

    @Override
    @Transactional
    public EtapeStage rejeter(Long etapeId, Long enseignantId, String commentaire) {
        EtapeStage etape = findById(etapeId);
        Stage stage = etape.getStage();
        accessChecker.verifierEncadrant(stage, enseignantId);
        accessChecker.verifierModifiable(stage);
        if (etape.getStatut() != StatutEtape.SOUMISE) {
            throw new BusinessException("Seule une etape soumise peut etre rejetee");
        }
        etape.setStatut(StatutEtape.REJETEE);
        etape.setCommentaireValidation(commentaire);
        return etape;
    }

    private Stage chargerStage(Long stageId) {
        return stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", stageId));
    }

    static void demarrerStageSiEnAttente(Stage stage) {
        if (stage.getStatut() == StatutStage.EN_ATTENTE) {
            stage.setStatut(StatutStage.EN_COURS);
        }
    }
}
