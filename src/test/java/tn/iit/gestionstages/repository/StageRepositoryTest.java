package tn.iit.gestionstages.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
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
import tn.iit.gestionstages.entity.enums.StatutStage;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static tn.iit.gestionstages.TestData.enseignant;
import static tn.iit.gestionstages.TestData.entreprise;
import static tn.iit.gestionstages.TestData.etudiant;
import static tn.iit.gestionstages.TestData.stage;

@DataJpaTest
class StageRepositoryTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private EtapeStageRepository etapeRepository;
    @Autowired
    private ObservationRepository observationRepository;
    @Autowired
    private AvancementRepository avancementRepository;

    private Enseignant encadrant;
    private Entreprise entreprise;
    private Etudiant etudiant;

    @BeforeEach
    void setUp() {
        encadrant = em.persist(enseignant("A"));
        entreprise = em.persist(entreprise("Vermeg"));
        etudiant = etudiant("ET1");
        etudiant.setEncadrant(encadrant);
        em.persist(etudiant);
    }

    @Test
    void statutParDefautEtRelationUnAUn() {
        Stage s = stageRepository.saveAndFlush(stage(etudiant, entreprise));
        em.clear();

        Stage charge = stageRepository.findByEtudiantId(etudiant.getId()).orElseThrow();
        assertThat(charge.getId()).isEqualTo(s.getId());
        assertThat(charge.getStatut()).isEqualTo(StatutStage.EN_ATTENTE);
        assertThat(charge.getEncadrant().getId()).isEqualTo(encadrant.getId());
        assertThat(charge.getEntreprise().getRaisonSociale()).isEqualTo("Vermeg");
    }

    @Test
    void unSeulStageParEtudiant() {
        stageRepository.saveAndFlush(stage(etudiant, entreprise));

        assertThatThrownBy(() -> stageRepository.saveAndFlush(stage(etudiant, entreprise)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void cascadeEtOrphanRemovalSurLeSuivi() {
        Stage s = stage(etudiant, entreprise);
        EtapeStage conception = new EtapeStage();
        conception.setTitre("Conception");
        conception.setOrdre(1);
        s.ajouterEtape(conception);
        EtapeStage realisation = new EtapeStage();
        realisation.setTitre("Realisation");
        realisation.setOrdre(2);
        s.ajouterEtape(realisation);
        Reunion r = new Reunion();
        r.setDateReunion(LocalDateTime.now());
        s.ajouterReunion(r);
        Observation observation = new Observation();
        observation.setContenu("RAS");
        observation.setAuteur(encadrant);
        observation.setReunion(r);
        s.ajouterObservation(observation);
        Avancement avancement = new Avancement();
        avancement.setDescription("Debut");
        avancement.setPourcentage(10);
        s.ajouterAvancement(avancement);
        Livrable livrable = new Livrable();
        livrable.setTitre("Repo");
        livrable.setLien("https://github.com/x/y");
        s.ajouterLivrable(livrable);
        stageRepository.saveAndFlush(s);
        em.clear();

        Stage charge = stageRepository.findById(s.getId()).orElseThrow();
        assertThat(charge.getEtapes()).extracting(EtapeStage::getTitre).containsExactly("Conception", "Realisation");
        assertThat(charge.getReunions()).hasSize(1);
        assertThat(charge.getObservations()).hasSize(1);
        assertThat(charge.getAvancements().get(0).getDateDeclaration()).isNotNull();
        assertThat(charge.getLivrables().get(0).getDateDepot()).isNotNull();

        // orphanRemoval : retirer une etape de la collection la supprime en base
        charge.retirerEtape(charge.getEtapes().get(0));
        em.flush();
        assertThat(etapeRepository.countByStageId(s.getId())).isEqualTo(1);

        // suppression du stage -> tout le suivi est supprime
        stageRepository.delete(charge);
        em.flush();
        assertThat(etapeRepository.count()).isZero();
        assertThat(observationRepository.count()).isZero();
        assertThat(avancementRepository.count()).isZero();
        assertThat(em.find(Etudiant.class, etudiant.getId())).isNotNull();
    }

    @Test
    void ordreEtapeUniqueParStage() {
        Stage s = stage(etudiant, entreprise);
        EtapeStage etapeA = new EtapeStage();
        etapeA.setTitre("A");
        etapeA.setOrdre(1);
        s.ajouterEtape(etapeA);
        EtapeStage etapeB = new EtapeStage();
        etapeB.setTitre("B");
        etapeB.setOrdre(1);
        s.ajouterEtape(etapeB);

        assertThatThrownBy(() -> stageRepository.saveAndFlush(s))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void tauxAvancementCalculeParLEntite() {
        Stage s = stage(etudiant, entreprise);
        EtapeStage etapeA = new EtapeStage();
        etapeA.setTitre("A");
        etapeA.setOrdre(1);
        etapeA.setStatut(StatutEtape.VALIDEE);
        s.ajouterEtape(etapeA);
        EtapeStage etapeB = new EtapeStage();
        etapeB.setTitre("B");
        etapeB.setOrdre(2);
        s.ajouterEtape(etapeB);
        EtapeStage etapeC = new EtapeStage();
        etapeC.setTitre("C");
        etapeC.setOrdre(3);
        s.ajouterEtape(etapeC);

        assertThat(s.getTauxAvancement()).isEqualTo(33);
        assertThat(s.toutesEtapesValidees()).isFalse();
    }

    @Test
    void requetesStatistiques() {
        Stage s1 = stage(etudiant, entreprise);
        EtapeStage etapeA = new EtapeStage();
        etapeA.setTitre("A");
        etapeA.setOrdre(1);
        etapeA.setStatut(StatutEtape.VALIDEE);
        s1.ajouterEtape(etapeA);
        EtapeStage etapeB = new EtapeStage();
        etapeB.setTitre("B");
        etapeB.setOrdre(2);
        s1.ajouterEtape(etapeB);
        stageRepository.save(s1);

        Etudiant e2 = em.persist(etudiant("ET2"));
        Stage s2 = stage(e2, entreprise);
        s2.setStatut(StatutStage.EN_COURS);
        stageRepository.save(s2);
        em.flush();

        assertThat(stageRepository.countByStatut(StatutStage.EN_COURS)).isEqualTo(1);
        assertThat(stageRepository.findByEtudiantEncadrantIdOrderByDateDebutDesc(encadrant.getId())).containsExactly(s1);

        List<Object[]> parStatut = stageRepository.compterParStatut();
        assertThat(parStatut).hasSize(2);

        List<Object[]> parEntreprise = stageRepository.compterParEntreprise();
        assertThat(parEntreprise.get(0)).containsExactly("Vermeg", 2L);

        List<Object[]> etapes = stageRepository.compterEtapesParStage(StatutEtape.VALIDEE);
        assertThat(etapes).hasSize(1);
        assertThat(((Number) etapes.get(0)[1]).longValue()).isEqualTo(2);
        assertThat(((Number) etapes.get(0)[2]).longValue()).isEqualTo(1);
    }

    @Test
    void detacherReunionConserveLesObservations() {
        Stage s = stage(etudiant, entreprise);
        Reunion r = new Reunion();
        r.setDateReunion(LocalDateTime.now());
        s.ajouterReunion(r);
        Observation observation = new Observation();
        observation.setContenu("Note");
        observation.setAuteur(encadrant);
        observation.setReunion(r);
        s.ajouterObservation(observation);
        stageRepository.saveAndFlush(s);

        int maj = observationRepository.detacherReunion(r.getId());

        assertThat(maj).isEqualTo(1);
        assertThat(observationRepository.findByReunionId(r.getId())).isEmpty();
        assertThat(observationRepository.findByStageIdOrderByDateCreationDesc(s.getId())).hasSize(1);
    }
}
