package tn.iit.gestionstages.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.entity.enums.StatutReunion;
import tn.iit.gestionstages.entity.enums.StatutStage;
import tn.iit.gestionstages.entity.enums.TypeObservation;
import tn.iit.gestionstages.exception.AccessDeniedBusinessException;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.model.StatistiquesStages;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static tn.iit.gestionstages.TestData.enseignant;
import static tn.iit.gestionstages.TestData.entreprise;
import static tn.iit.gestionstages.TestData.etudiant;

/**
 * Tests d'integration de la couche metier (services + JPA + H2), un scenario complet de suivi.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SuiviStageServiceIntegrationTest {

    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;
    @Autowired private EtapeStageService etapeService;
    @Autowired private AvancementService avancementService;
    @Autowired private LivrableService livrableService;
    @Autowired private ReunionService reunionService;
    @Autowired private ObservationService observationService;
    @Autowired private StatistiquesService statistiquesService;

    private Enseignant encadrant;
    private Enseignant autreEnseignant;
    private Etudiant etudiant;
    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        encadrant = enseignantService.create(enseignant("A"));
        autreEnseignant = enseignantService.create(enseignant("B"));
        entreprise = entrepriseService.create(entreprise("Sofrecom"));
        etudiant = etudiantService.create(etudiant("ET1"));
        etudiantService.affecterEncadrant(etudiant.getId(), encadrant.getId());
    }

    private Stage creerStage() {
        Stage stage = new Stage();
        stage.setSujet("Sujet");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        return stageService.create(stage, etudiant.getId(), entreprise.getId());
    }

    // ---------- Administrateur ----------

    @Test
    void doublonsRefuses() {
        Etudiant doublon = etudiant("ET2");
        doublon.setEmail(etudiant.getEmail());
        assertThatThrownBy(() -> etudiantService.create(doublon)).isInstanceOf(DuplicateResourceException.class);
        assertThatThrownBy(() -> entrepriseService.create(entreprise("SOFRECOM")))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void affectationEtConsultationDesEtudiantsAffectes() {
        assertThat(enseignantService.findEtudiantsAffectes(encadrant.getId())).containsExactly(etudiant);
        assertThat(etudiantService.findSansEncadrant()).isEmpty();

        etudiantService.retirerEncadrant(etudiant.getId());
        assertThat(enseignantService.findEtudiantsAffectes(encadrant.getId())).isEmpty();
        assertThatThrownBy(() -> etudiantService.affecterEncadrant(etudiant.getId(), 999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void suppressionsProtegees() {
        creerStage();
        assertThatThrownBy(() -> etudiantService.delete(etudiant.getId())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> enseignantService.delete(encadrant.getId())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> entrepriseService.delete(entreprise.getId())).isInstanceOf(BusinessException.class);
        enseignantService.delete(autreEnseignant.getId());
    }

    @Test
    void reglesDeCreationDuStage() {
        Stage stageInvalide = new Stage();
        stageInvalide.setSujet("x");
        stageInvalide.setDateDebut(LocalDate.of(2027, 6, 1));
        stageInvalide.setDateFin(LocalDate.of(2027, 2, 1));
        assertThatThrownBy(() -> stageService.create(stageInvalide, etudiant.getId(), entreprise.getId()))
                .isInstanceOf(BusinessException.class).hasMessageContaining("date de fin");

        creerStage();
        assertThatThrownBy(this::creerStage).isInstanceOf(BusinessException.class).hasMessageContaining("deja un stage");
        assertThat(stageService.findByEtudiant(etudiant.getId()).getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
    }

    @Test
    void transitionsDeStatut() {
        Stage stage = creerStage();
        assertThatThrownBy(() -> stageService.changerStatut(stage.getId(), StatutStage.VALIDE))
                .isInstanceOf(BusinessException.class).hasMessageContaining("Transition interdite");
        stageService.changerStatut(stage.getId(), StatutStage.ANNULE);
        assertThatThrownBy(() -> etapeService.initialiserEtapesParDefaut(stage.getId()))
                .isInstanceOf(BusinessException.class);
    }

    // ---------- Scenario complet de suivi ----------

    @Test
    void scenarioCompletDeSuivi() {
        Stage stage = creerStage();
        List<EtapeStage> etapes = etapeService.initialiserEtapesParDefaut(stage.getId());
        assertThat(etapes).hasSize(5).extracting(EtapeStage::getOrdre).containsExactly(1, 2, 3, 4, 5);

        // Etudiant : declare son avancement -> etape et stage demarrent
        Avancement avancement = new Avancement();
        avancement.setDescription("CDC en cours");
        avancement.setPourcentage(50);
        avancementService.declarer(stage.getId(), etudiant.getId(), avancement, etapes.get(0).getId());
        assertThat(etapeService.findById(etapes.get(0).getId()).getStatut()).isEqualTo(StatutEtape.EN_COURS);
        assertThat(stageService.findById(stage.getId()).getStatut()).isEqualTo(StatutStage.EN_COURS);

        // Etudiant : depose un livrable
        Livrable livrable = new Livrable();
        livrable.setTitre("CDC");
        livrable.setLien("https://drive.google.com/x");
        livrableService.deposer(stage.getId(), etudiant.getId(), livrable, etapes.get(0).getId());
        assertThat(livrableService.findByStage(stage.getId())).hasSize(1);

        // Enseignant : reunion + observation
        Reunion reunionAPlanifier = new Reunion();
        reunionAPlanifier.setDateReunion(LocalDateTime.now().plusDays(2));
        reunionAPlanifier.setLieu("B12");
        Reunion reunion = reunionService.planifier(stage.getId(), encadrant.getId(), reunionAPlanifier);
        assertThat(reunionService.findAVenir(encadrant.getId())).containsExactly(reunion);
        reunionService.marquerRealisee(reunion.getId(), encadrant.getId(), "OK");
        assertThat(reunionService.findById(reunion.getId()).getStatut()).isEqualTo(StatutReunion.REALISEE);

        Observation observation = new Observation();
        observation.setContenu("Detailler les besoins");
        observation.setType(TypeObservation.RECOMMANDATION);
        observationService.ajouter(stage.getId(), encadrant.getId(), observation, reunion.getId());
        List<Observation> obs = observationService.findByStage(stage.getId());
        assertThat(obs).hasSize(1);
        assertThat(obs.get(0).getAuteur()).isEqualTo(encadrant);

        // Soumission / rejet / resoumission / validation
        etapeService.soumettre(etapes.get(0).getId(), etudiant.getId());
        assertThat(etapeService.findEnAttenteValidation(encadrant.getId())).hasSize(1);
        etapeService.rejeter(etapes.get(0).getId(), encadrant.getId(), "A completer");
        etapeService.soumettre(etapes.get(0).getId(), etudiant.getId());
        etapeService.valider(etapes.get(0).getId(), encadrant.getId(), "Valide");
        assertThat(stageService.findById(stage.getId()).getTauxAvancement()).isEqualTo(20);

        // Validation de toutes les etapes -> stage TERMINE, puis VALIDE par l'administrateur
        etapes.stream().skip(1).forEach(e -> {
            etapeService.soumettre(e.getId(), etudiant.getId());
            etapeService.valider(e.getId(), encadrant.getId(), null);
        });
        assertThat(stageService.findById(stage.getId()).getStatut()).isEqualTo(StatutStage.TERMINE);
        stageService.changerStatut(stage.getId(), StatutStage.VALIDE);

        // Stage cloture : plus de suivi possible
        Avancement avancementRefuse = new Avancement();
        avancementRefuse.setDescription("x");
        avancementRefuse.setPourcentage(100);
        assertThatThrownBy(() -> avancementService.declarer(stage.getId(), etudiant.getId(), avancementRefuse, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void controleDAccesSurLeSuivi() {
        Stage stage = creerStage();
        EtapeStage conception = new EtapeStage();
        conception.setTitre("Conception");
        EtapeStage etape = etapeService.ajouter(stage.getId(), conception);
        assertThat(etape.getOrdre()).isEqualTo(1);

        Etudiant intrus = etudiantService.create(etudiant("ET9"));

        assertThatThrownBy(() -> etapeService.valider(etape.getId(), autreEnseignant.getId(), null))
                .isInstanceOf(AccessDeniedBusinessException.class);
        Reunion reunionRefusee = new Reunion();
        reunionRefusee.setDateReunion(LocalDateTime.now());
        assertThatThrownBy(() -> reunionService.planifier(stage.getId(), autreEnseignant.getId(), reunionRefusee))
                .isInstanceOf(AccessDeniedBusinessException.class);
        Avancement avancementRefuse = new Avancement();
        avancementRefuse.setDescription("x");
        avancementRefuse.setPourcentage(1);
        assertThatThrownBy(() -> avancementService.declarer(stage.getId(), intrus.getId(), avancementRefuse, null))
                .isInstanceOf(AccessDeniedBusinessException.class);
        assertThatThrownBy(() -> etapeService.rejeter(etape.getId(), encadrant.getId(), "x"))
                .isInstanceOf(BusinessException.class).hasMessageContaining("soumise");
    }

    @Test
    void suppressionEtapeEtReunionDetacheLesElementsLies() {
        Stage stage = creerStage();
        EtapeStage nouvelleEtape = new EtapeStage();
        nouvelleEtape.setTitre("A");
        EtapeStage etape = etapeService.ajouter(stage.getId(), nouvelleEtape);
        Avancement avancement = new Avancement();
        avancement.setDescription("x");
        avancement.setPourcentage(10);
        avancementService.declarer(stage.getId(), etudiant.getId(), avancement, etape.getId());
        Reunion nouvelleReunion = new Reunion();
        nouvelleReunion.setDateReunion(LocalDateTime.now());
        Reunion reunion = reunionService.planifier(stage.getId(), encadrant.getId(), nouvelleReunion);
        Observation observation = new Observation();
        observation.setContenu("obs");
        observationService.ajouter(stage.getId(), encadrant.getId(), observation, reunion.getId());

        etapeService.delete(etape.getId());
        reunionService.delete(reunion.getId(), encadrant.getId());

        assertThat(etapeService.findByStage(stage.getId())).isEmpty();
        assertThat(avancementService.findByStage(stage.getId())).hasSize(1);
        assertThat(avancementService.findByStage(stage.getId()).get(0).getEtape()).isNull();
        assertThat(reunionService.findByStage(stage.getId())).isEmpty();
        assertThat(observationService.findByStage(stage.getId())).hasSize(1);
    }

    @Test
    void statistiques() {
        Stage stage = creerStage();
        List<EtapeStage> etapes = etapeService.initialiserEtapesParDefaut(stage.getId());
        etapeService.soumettre(etapes.get(0).getId(), etudiant.getId());
        etapeService.valider(etapes.get(0).getId(), encadrant.getId(), null);
        etudiantService.create(etudiant("ET2"));

        StatistiquesStages stats = statistiquesService.getStatistiques();

        assertThat(stats.nombreEtudiants()).isEqualTo(2);
        assertThat(stats.nombreEnseignants()).isEqualTo(2);
        assertThat(stats.nombreStages()).isEqualTo(1);
        assertThat(stats.etudiantsSansEncadrant()).isEqualTo(1);
        assertThat(stats.etudiantsSansStage()).isEqualTo(1);
        assertThat(stats.stagesParStatut()).containsEntry(StatutStage.EN_COURS, 1L).containsEntry(StatutStage.VALIDE, 0L);
        assertThat(stats.stagesParEntreprise()).containsEntry("Sofrecom", 1L);
        assertThat(stats.etudiantsParEncadrant()).containsEntry("Prof EnsA", 1L);
        assertThat(stats.tauxMoyenAvancement()).isEqualTo(20.0);
    }
}
