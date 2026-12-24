package tn.iit.gestionstages.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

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

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() > 0) {
            log.info("Base deja initialisee : pas de donnees de demonstration");
            return;
        }

        administrateurRepository.save(Administrateur.builder()
                .nom("Admin").prenom("Pedagogique").email("admin@iit.tn").fonction("Responsable des stages").build());

        Enseignant ens1 = enseignantService.create(Enseignant.builder().nom("Zayani").prenom("Mohamed")
                .email("m.zayani@iit.tn").grade("Maitre assistant").departement("Informatique")
                .specialite("Genie logiciel").build());
        Enseignant ens2 = enseignantService.create(Enseignant.builder().nom("Trabelsi").prenom("Sana")
                .email("s.trabelsi@iit.tn").grade("Maitre de conferences").departement("Informatique")
                .specialite("Bases de donnees").build());

        Entreprise ent1 = entrepriseService.create(Entreprise.builder().raisonSociale("Sofrecom Tunisie")
                .secteurActivite("Telecommunications").ville("Tunis").email("rh@sofrecom.tn").build());
        Entreprise ent2 = entrepriseService.create(Entreprise.builder().raisonSociale("Vermeg")
                .secteurActivite("Edition logicielle").ville("Tunis").email("stages@vermeg.com").build());
        entrepriseService.create(Entreprise.builder().raisonSociale("Telnet")
                .secteurActivite("Ingenierie").ville("Sfax").build());

        Etudiant e1 = etudiantService.create(etudiant("ET2026001", "Ben Ali", "Amine", "amine.benali@iit.tn"));
        Etudiant e2 = etudiantService.create(etudiant("ET2026002", "Gharbi", "Yasmine", "yasmine.gharbi@iit.tn"));
        Etudiant e3 = etudiantService.create(etudiant("ET2026003", "Mansour", "Karim", "karim.mansour@iit.tn"));
        etudiantService.create(etudiant("ET2026004", "Jaziri", "Nour", "nour.jaziri@iit.tn"));

        etudiantService.affecterEncadrant(e1.getId(), ens1.getId());
        etudiantService.affecterEncadrant(e2.getId(), ens1.getId());
        etudiantService.affecterEncadrant(e3.getId(), ens2.getId());

        Stage s1 = stageService.create(Stage.builder().sujet("Plateforme de gestion des conges")
                .description("Application web Spring Boot / Angular").tuteurEntreprise("Mme Hela Ferchichi")
                .dateDebut(LocalDate.now().minusWeeks(6)).dateFin(LocalDate.now().plusWeeks(10)).build(),
                e1.getId(), ent1.getId());
        Stage s2 = stageService.create(Stage.builder().sujet("Tableau de bord de suivi des risques")
                .tuteurEntreprise("M. Walid Saidi")
                .dateDebut(LocalDate.now().minusWeeks(2)).dateFin(LocalDate.now().plusWeeks(14)).build(),
                e2.getId(), ent2.getId());
        stageService.create(Stage.builder().sujet("Migration d'une application vers les microservices")
                .dateDebut(LocalDate.now().plusWeeks(1)).dateFin(LocalDate.now().plusWeeks(17)).build(),
                e3.getId(), ent1.getId());

        // Suivi du stage 1
        List<EtapeStage> etapes = etapeService.initialiserEtapesParDefaut(s1.getId());
        avancementService.declarer(s1.getId(), e1.getId(), Avancement.builder()
                .description("Cahier des charges redige et valide par le tuteur").pourcentage(100).build(),
                etapes.get(0).getId());
        etapeService.soumettre(etapes.get(0).getId(), e1.getId());
        etapeService.valider(etapes.get(0).getId(), ens1.getId(), "Bon cahier des charges");
        avancementService.declarer(s1.getId(), e1.getId(), Avancement.builder()
                .description("Diagrammes de classes et de sequence en cours").pourcentage(40)
                .difficultes("Choix de l'architecture front").build(), etapes.get(1).getId());
        livrableService.deposer(s1.getId(), e1.getId(), Livrable.builder().titre("Cahier des charges v1")
                .lien("https://drive.google.com/file/d/exemple-cdc").type(TypeLivrable.CAHIER_DES_CHARGES).build(),
                etapes.get(0).getId());
        livrableService.deposer(s1.getId(), e1.getId(), Livrable.builder().titre("Depot GitHub")
                .lien("https://github.com/exemple/gestion-conges").type(TypeLivrable.CODE_SOURCE).build(), null);

        Reunion r1 = reunionService.planifier(s1.getId(), ens1.getId(), Reunion.builder()
                .dateReunion(LocalDateTime.now().minusWeeks(1)).lieu("Salle B12")
                .ordreDuJour("Revue du cahier des charges").build());
        reunionService.marquerRealisee(r1.getId(), ens1.getId(), "Cahier des charges valide, debut de la conception");
        reunionService.planifier(s1.getId(), ens1.getId(), Reunion.builder()
                .dateReunion(LocalDateTime.now().plusDays(5)).lieu("https://meet.google.com/exemple")
                .ordreDuJour("Revue de la conception UML").build());
        observationService.ajouter(s1.getId(), ens1.getId(), Observation.builder()
                .contenu("Bonne implication, respect des delais").type(TypeObservation.OBSERVATION).build(), r1.getId());
        observationService.ajouter(s1.getId(), ens1.getId(), Observation.builder()
                .contenu("Ajouter un diagramme de deploiement au rapport").type(TypeObservation.RECOMMANDATION).build(), null);

        // Suivi du stage 2
        etapeService.initialiserEtapesParDefaut(s2.getId());

        log.info("Donnees de demonstration inserees");
    }

    private static Etudiant etudiant(String matricule, String nom, String prenom, String email) {
        return Etudiant.builder().matricule(matricule).nom(nom).prenom(prenom).email(email)
                .filiere("Genie logiciel").niveau("3eme annee").build();
    }
}
