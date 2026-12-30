package tn.iit.gestionstages.web;

import tn.iit.gestionstages.security.UtilisateurId;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.StageService;

import tn.iit.gestionstages.service.AvancementService;
import org.springframework.web.bind.annotation.PostMapping;
import tn.iit.gestionstages.entity.Avancement;

import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.entity.Livrable;

import org.springframework.web.bind.annotation.PostMapping;
import tn.iit.gestionstages.entity.enums.TypeLivrable;

import tn.iit.gestionstages.service.ObservationService;

@Controller
public class EtudiantWebController {

    private final StageService stageService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;
    private final ObservationService observationService;

    public EtudiantWebController(StageService stageService,
                                 AvancementService avancementService,
                                 LivrableService livrableService,
                                 ObservationService observationService) {
        this.stageService = stageService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
        this.observationService = observationService;
    }

    // Pas encore de stage (ou element introuvable) : message au lieu d'une erreur 500
    @ExceptionHandler(ResourceNotFoundException.class)
    public String introuvable(ResourceNotFoundException ex, RedirectAttributes flash) {
        flash.addFlashAttribute("erreur", ex.getMessage());
        return "redirect:/etudiant/dashboard";
    }

    @GetMapping("/etudiant/dashboard")
    public String dashboard() {
        return "etudiant/dashboard";
    }

    // Consulter les informations du stage
    @GetMapping("/etudiant/stage")
    public String afficherStage(
            @UtilisateurId Long etudiantId,
            Model model) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantId", etudiantId);

        return "etudiant/stage";
    }

    // Consulter l'avancement des travaux
    @GetMapping("/etudiant/avancement")
    public String afficherAvancement(
            @UtilisateurId Long etudiantId,
            Model model) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantId", etudiantId);

        model.addAttribute(
                "avancements",
                avancementService.findByStage(stage.getId())
        );

        return "etudiant/avancement";
    }

    @GetMapping("/etudiant/livrables")
    public String afficherLivrables(
            @UtilisateurId Long etudiantId,
            Model model) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantId", etudiantId);
        model.addAttribute("livrables",
                livrableService.findByStage(stage.getId()));

        model.addAttribute("livrable", new Livrable());

        model.addAttribute("typesLivrables",
                tn.iit.gestionstages.entity.enums.TypeLivrable.values());

        return "etudiant/livrables";
    }


    @PostMapping("/etudiant/avancement")
    public String declarerAvancement(
            @RequestParam Integer pourcentage,
            @UtilisateurId Long etudiantId,
            @RequestParam(required = false) Long etapeId,
            @RequestParam String description) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        Avancement avancement = new Avancement();
        avancement.setDescription(description);
        avancement.setPourcentage(pourcentage);

        avancementService.declarer(
                stage.getId(),
                etudiantId,
                avancement,
                etapeId
        );

        return "redirect:/etudiant/avancement";
    }

    @PostMapping("/etudiant/livrables")
    public String deposerLivrable(
            @UtilisateurId Long etudiantId,
            @RequestParam String titre,
            @RequestParam(required = false) String description,
            @RequestParam String lien,
            @RequestParam TypeLivrable type,
            @RequestParam(required = false) Long etapeId) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        Livrable livrable = new Livrable();
        livrable.setTitre(titre);
        livrable.setDescription(description);
        livrable.setLien(lien);
        livrable.setType(type);

        livrableService.deposer(
                stage.getId(),
                etudiantId,
                livrable,
                etapeId
        );

        return "redirect:/etudiant/livrables";
    }

    @GetMapping("/etudiant/observations")
    public String afficherObservations(
            @UtilisateurId Long etudiantId,
            Model model) {

        Stage stage = stageService.findByEtudiant(etudiantId);

        model.addAttribute("stage", stage);
        model.addAttribute("etudiantId", etudiantId);

        model.addAttribute("observations",
                observationService.findByStage(stage.getId()));

        return "etudiant/observations";
    }
}