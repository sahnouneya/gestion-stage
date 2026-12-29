package tn.iit.gestionstages.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.entity.Avancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.TypeLivrable;
import tn.iit.gestionstages.entity.enums.TypeObservation;
import tn.iit.gestionstages.repository.AdministrateurRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeStageService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Jeu de donnees de demonstration, insere au demarrage si la base est vide.
 * Desactivable avec app.seed.enabled=false. Passe par les services pour respecter les regles metier.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final EtudiantRepository etudiantRepository;
    private final AdministrateurRepository administrateurRepository;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final EtapeStageService etapeService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;
    private final ReunionService reunionService;
    private final ObservationService observationService;

    public DataInitializer(EtudiantRepository etudiantRepository,
                           AdministrateurRepository administrateurRepository,
                           EtudiantService etudiantService,
                           EnseignantService enseignantService,
                           EntrepriseService entrepriseService,
                           StageService stageService,
                           EtapeStageService etapeService,
                           AvancementService avancementService,
                           LivrableService livrableService,
                           ReunionService reunionService,
                           ObservationService observationService) {
        this.etudiantRepository = etudiantRepository;
        this.administrateurRepository = administrateurRepository;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
        this.reunionService = reunionService;
        this.observationService = observationService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() > 0) {
            log.info("Base deja initialisee : pas de donnees de demonstration");
            return;
        }

        Administrateur administrateur = new Administrateur();
        administrateur.setNom("Admin");
        administrateur.setPrenom("Pedagogique");
        administrateur.setEmail("admin@iit.tn");
        administrateur.setFonction("Responsable des stages");
        administrateurRepository.save(administrateur);

        Enseignant enseignant1 = new Enseignant();
        enseignant1.setNom("Zayani");
        enseignant1.setPrenom("Mohamed");
        enseignant1.setEmail("m.zayani@iit.tn");
        enseignant1.setGrade("Maitre assistant");
        enseignant1.setDepartement("Informatique");
        enseignant1.setSpecialite("Genie logiciel");
        Enseignant ens1 = enseignantService.create(enseignant1);
        Enseignant enseignant2 = new Enseignant();
        enseignant2.setNom("Trabelsi");
        enseignant2.setPrenom("Sana");
        enseignant2.setEmail("s.trabelsi@iit.tn");
        enseignant2.setGrade("Maitre de conferences");
        enseignant2.setDepartement("Informatique");
        enseignant2.setSpecialite("Bases de donnees");
        Enseignant ens2 = enseignantService.create(enseignant2);

        Entreprise entreprise1 = new Entreprise();
        entreprise1.setRaisonSociale("Sofrecom Tunisie");
        entreprise1.setSecteurActivite("Telecommunications");
        entreprise1.setVille("Tunis");
        entreprise1.setEmail("rh@sofrecom.tn");
        Entreprise ent1 = entrepriseService.create(entreprise1);
        Entreprise entreprise2 = new Entreprise();
        entreprise2.setRaisonSociale("Vermeg");
        entreprise2.setSecteurActivite("Edition logicielle");
        entreprise2.setVille("Tunis");
        entreprise2.setEmail("stages@vermeg.com");
        Entreprise ent2 = entrepriseService.create(entreprise2);
        Entreprise entreprise3 = new Entreprise();
        entreprise3.setRaisonSociale("Telnet");
        entreprise3.setSecteurActivite("Ingenierie");
        entreprise3.setVille("Sfax");
        entrepriseService.create(entreprise3);

        Etudiant e1 = etudiantService.create(etudiant("ET2026001", "Ben Ali", "Amine", "amine.benali@iit.tn"));
        Etudiant e2 = etudiantService.create(etudiant("ET2026002", "Gharbi", "Yasmine", "yasmine.gharbi@iit.tn"));
        Etudiant e3 = etudiantService.create(etudiant("ET2026003", "Mansour", "Karim", "karim.mansour@iit.tn"));
        etudiantService.create(etudiant("ET2026004", "Jaziri", "Nour", "nour.jaziri@iit.tn"));

        etudiantService.affecterEncadrant(e1.getId(), ens1.getId());
        etudiantService.affecterEncadrant(e2.getId(), ens1.getId());
        etudiantService.affecterEncadrant(e3.getId(), ens2.getId());

        Stage stage1 = new Stage();
        stage1.setSujet("Plateforme de gestion des conges");
        stage1.setDescription("Application web Spring Boot / Angular");
        stage1.setTuteurEntreprise("Mme Hela Ferchichi");
        stage1.setDateDebut(LocalDate.now().minusWeeks(6));
        stage1.setDateFin(LocalDate.now().plusWeeks(10));
        Stage s1 = stageService.create(stage1, e1.getId(), ent1.getId());
        Stage stage2 = new Stage();
        stage2.setSujet("Tableau de bord de suivi des risques");
        stage2.setTuteurEntreprise("M. Walid Saidi");
        stage2.setDateDebut(LocalDate.now().minusWeeks(2));
        stage2.setDateFin(LocalDate.now().plusWeeks(14));
        Stage s2 = stageService.create(stage2, e2.getId(), ent2.getId());
        Stage stage3 = new Stage();
        stage3.setSujet("Migration d'une application vers les microservices");
        stage3.setDateDebut(LocalDate.now().plusWeeks(1));
        stage3.setDateFin(LocalDate.now().plusWeeks(17));
        stageService.create(stage3, e3.getId(), ent1.getId());

        // Suivi du stage 1
        List<EtapeStage> etapes = etapeService.initialiserEtapesParDefaut(s1.getId());
        Avancement avancement1 = new Avancement();
        avancement1.setDescription("Cahier des charges redige et valide par le tuteur");
        avancement1.setPourcentage(100);
        avancementService.declarer(s1.getId(), e1.getId(), avancement1, etapes.get(0).getId());
        etapeService.soumettre(etapes.get(0).getId(), e1.getId());
        etapeService.valider(etapes.get(0).getId(), ens1.getId(), "Bon cahier des charges");
        Avancement avancement2 = new Avancement();
        avancement2.setDescription("Diagrammes de classes et de sequence en cours");
        avancement2.setPourcentage(40);
        avancement2.setDifficultes("Choix de l'architecture front");
        avancementService.declarer(s1.getId(), e1.getId(), avancement2, etapes.get(1).getId());
        Livrable livrable1 = new Livrable();
        livrable1.setTitre("Cahier des charges v1");
        livrable1.setLien("https://drive.google.com/file/d/exemple-cdc");
        livrable1.setType(TypeLivrable.CAHIER_DES_CHARGES);
        livrableService.deposer(s1.getId(), e1.getId(), livrable1, etapes.get(0).getId());
        Livrable livrable2 = new Livrable();
        livrable2.setTitre("Depot GitHub");
        livrable2.setLien("https://github.com/exemple/gestion-conges");
        livrable2.setType(TypeLivrable.CODE_SOURCE);
        livrableService.deposer(s1.getId(), e1.getId(), livrable2, null);

        Reunion reunion1 = new Reunion();
        reunion1.setDateReunion(LocalDateTime.now().minusWeeks(1));
        reunion1.setLieu("Salle B12");
        reunion1.setOrdreDuJour("Revue du cahier des charges");
        Reunion r1 = reunionService.planifier(s1.getId(), ens1.getId(), reunion1);
        reunionService.marquerRealisee(r1.getId(), ens1.getId(), "Cahier des charges valide, debut de la conception");
        Reunion reunion2 = new Reunion();
        reunion2.setDateReunion(LocalDateTime.now().plusDays(5));
        reunion2.setLieu("https://meet.google.com/exemple");
        reunion2.setOrdreDuJour("Revue de la conception UML");
        reunionService.planifier(s1.getId(), ens1.getId(), reunion2);
        Observation observation1 = new Observation();
        observation1.setContenu("Bonne implication, respect des delais");
        observation1.setType(TypeObservation.OBSERVATION);
        observationService.ajouter(s1.getId(), ens1.getId(), observation1, r1.getId());
        Observation observation2 = new Observation();
        observation2.setContenu("Ajouter un diagramme de deploiement au rapport");
        observation2.setType(TypeObservation.RECOMMANDATION);
        observationService.ajouter(s1.getId(), ens1.getId(), observation2, null);

        // Suivi du stage 2
        etapeService.initialiserEtapesParDefaut(s2.getId());

        log.info("Donnees de demonstration inserees");
    }

    private static Etudiant etudiant(String matricule, String nom, String prenom, String email) {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(matricule);
        etudiant.setNom(nom);
        etudiant.setPrenom(prenom);
        etudiant.setEmail(email);
        etudiant.setFiliere("Genie logiciel");
        etudiant.setNiveau("3eme annee");
        return etudiant;
    }
}
