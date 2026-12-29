
package tn.iit.gestionstages.web;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tn.iit.gestionstages.service.ReunionService;

import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.service.StageService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.exception.BusinessException;

import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.enums.TypeObservation;
import java.util.Arrays;
import tn.iit.gestionstages.entity.Observation;

import tn.iit.gestionstages.service.EtapeStageService;
import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import tn.iit.gestionstages.entity.EtapeStage;

@Controller
public class EnseignantWebController {

    private final ReunionService reunionService;
    private final StageService stageService;
    private final ObservationService observationService;
    private final EtapeStageService etapeStageService;

    public EnseignantWebController(ReunionService reunionService,
                                   StageService stageService,
                                   ObservationService observationService,
                                   EtapeStageService etapeStageService) {
        this.reunionService = reunionService;
        this.stageService = stageService;
        this.observationService = observationService;
        this.etapeStageService = etapeStageService;
    }

    @GetMapping("/enseignant/dashboard")
    public String dashboard() {
        return "enseignant/dashboard";
    }

    // Consulter les étudiants affectés à un enseignant
    @GetMapping("/enseignant/etudiants")
    public String afficherEtudiants(
            @UtilisateurId Long enseignantId,
            Model model) {

        List<Stage> stages = stageService.findByEncadrant(enseignantId);

        model.addAttribute("stages", stages);
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/etudiants";
    }

    // Gérer les réunions de suivi
    @GetMapping("/enseignant/reunions")
    public String afficherReunions(
            @UtilisateurId Long enseignantId,
            Model model) {

        model.addAttribute("reunions",
                reunionService.findByEnseignant(enseignantId));

        model.addAttribute("reunionsAVenir",
                reunionService.findAVenir(enseignantId));

        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/reunions";
    }

    // Consulter les observations
    @GetMapping("/enseignant/observations")
    public String afficherObservations(
            @UtilisateurId Long enseignantId,
            Model model) {

        model.addAttribute(
                "stages",
                stageService.findByEncadrant(enseignantId)
        );

        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/observations";
    }



    @GetMapping("/enseignant/reunions/ajouter")
    public String formulaireReunion(@UtilisateurId Long enseignantId, Model model) {
        model.addAttribute("stages", stageService.findByEncadrant(enseignantId));
        model.addAttribute("enseignantId", enseignantId);
        return "enseignant/reunion-form";
    }

    @PostMapping("/enseignant/reunions/ajouter")
    public String ajouterReunion(
            @UtilisateurId Long enseignantId,
            @RequestParam Long stageId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateReunion,
            @RequestParam(required = false) String lieu,
            @RequestParam(required = false) String ordreDuJour) {

        Reunion reunion = new Reunion();

        reunion.setDateReunion(dateReunion);
        reunion.setLieu(lieu);
        reunion.setOrdreDuJour(ordreDuJour);

        reunionService.planifier(stageId, enseignantId, reunion);

        return "redirect:/enseignant/reunions";
    }

    @GetMapping("/enseignant/reunions/modifier/{id}")
    public String formulaireModification(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            Model model) {

        Reunion reunion = reunionService.findByEnseignant(enseignantId)
                .stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Réunion introuvable pour cet enseignant"));

        model.addAttribute("reunion", reunion);
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/reunion-modifier";
    }

    @PostMapping("/enseignant/reunions/modifier/{id}")
    public String modifierReunion(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            @ModelAttribute Reunion reunion,
            RedirectAttributes redirectAttributes) {

        try {
            reunionService.update(id, enseignantId, reunion);

            redirectAttributes.addFlashAttribute(
                    "message", "Réunion modifiée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/reunions";
    }

    @PostMapping("/enseignant/reunions/annuler/{id}")
    public String annulerReunion(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            RedirectAttributes redirectAttributes) {

        try {
            reunionService.annuler(id, enseignantId);

            redirectAttributes.addFlashAttribute(
                    "message", "Réunion annulée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/reunions";
    }

    @PostMapping("/enseignant/reunions/supprimer/{id}")
    public String supprimerReunion(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            RedirectAttributes redirectAttributes) {

        try {
            reunionService.delete(id, enseignantId);

            redirectAttributes.addFlashAttribute(
                    "message", "Réunion supprimée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/reunions";
    }

    // Marquer une réunion comme réalisée
    @PostMapping("/enseignant/reunions/realiser/{id}")
    public String marquerReunionRealisee(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            @RequestParam(required = false) String compteRendu,
            RedirectAttributes redirectAttributes) {

        try {
            reunionService.marquerRealisee(id, enseignantId, compteRendu);

            redirectAttributes.addFlashAttribute(
                    "message", "Réunion marquée comme réalisée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/reunions";
    }

    // Consulter les observations d'un stage
    @GetMapping("/enseignant/observations/stage/{id}")
    public String afficherObservationsStage(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            Model model) {

        // Vérifier que le stage appartient bien à cet enseignant
        Stage stage = stageService.findByEncadrant(enseignantId)
                .stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Stage introuvable pour cet enseignant"));

        // Récupérer les observations du stage
        model.addAttribute(
                "observations",
                observationService.findByStage(id)
        );

        model.addAttribute("stage", stage);
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/observations-stage";
    }
    // Afficher le formulaire d'ajout
    @GetMapping("/enseignant/observations/ajouter")
    public String formulaireAjouterObservation(
            @RequestParam Long stageId,
            @UtilisateurId Long enseignantId,
            Model model) {

        Stage stage = stageService.findByEncadrant(enseignantId)
                .stream()
                .filter(s -> s.getId().equals(stageId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Stage introuvable pour cet enseignant"));

        model.addAttribute("stage", stage);
        model.addAttribute("observation", new Observation());
        model.addAttribute("types", Arrays.asList(TypeObservation.values()));
        model.addAttribute("reunions", reunionService.findByStage(stageId));
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/observation-form";
    }

    // Enregistrer une observation
    @PostMapping("/enseignant/observations/ajouter")
    public String ajouterObservation(
            @RequestParam Long stageId,
            @UtilisateurId Long enseignantId,
            @RequestParam(required = false) Long reunionId,
            @ModelAttribute Observation observation,
            RedirectAttributes redirectAttributes) {

        try {
            observationService.ajouter(
                    stageId, enseignantId, observation, reunionId);

            redirectAttributes.addFlashAttribute(
                    "message", "Observation ajoutée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/observations/stage/"
                + stageId;
    }

    // Afficher le formulaire de modification
    @GetMapping("/enseignant/observations/modifier/{id}")
    public String formulaireModifierObservation(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            Model model) {

        Observation observation = observationService.findById(id);

        if (!observation.getAuteur().getId().equals(enseignantId)) {
            throw new IllegalArgumentException(
                    "Vous ne pouvez pas modifier cette observation");
        }

        model.addAttribute("observation", observation);
        model.addAttribute("types", Arrays.asList(TypeObservation.values()));
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/observation-modifier";
    }

    // Enregistrer les modifications
    @PostMapping("/enseignant/observations/modifier/{id}")
    public String modifierObservation(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            @ModelAttribute Observation observation,
            RedirectAttributes redirectAttributes) {

        try {
            observationService.update(id, enseignantId, observation);

            redirectAttributes.addFlashAttribute(
                    "message", "Observation modifiée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        Observation ancienne = observationService.findById(id);

        return "redirect:/enseignant/observations/stage/"
                + ancienne.getStage().getId();
    }

    // Supprimer une observation
    @PostMapping("/enseignant/observations/supprimer/{id}")
    public String supprimerObservation(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            RedirectAttributes redirectAttributes) {

        Observation observation = observationService.findById(id);
        Long stageId = observation.getStage().getId();

        try {
            observationService.delete(id, enseignantId);

            redirectAttributes.addFlashAttribute(
                    "message", "Observation supprimée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/enseignant/observations/stage/"
                + stageId;
    }

    // Consulter les étapes des stages encadrés
    @GetMapping("/enseignant/etapes")
    public String afficherEtapes(
            @UtilisateurId Long enseignantId,
            Model model) {

        List<Stage> stages = stageService.findByEncadrant(enseignantId);

        model.addAttribute("stages", stages);
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/etapes";
    }

    // Consulter les étapes d'un stage précis
    @PreAuthorize("@acces.encadreStage(#stageId)")
    @GetMapping("/enseignant/etapes/stage/{stageId}")
    public String afficherEtapesStage(
            @PathVariable Long stageId,
            @UtilisateurId Long enseignantId,
            Model model) {

        Stage stage = stageService.findById(stageId);

        List<EtapeStage> etapes = etapeStageService.findByStage(stageId);

        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapes);
        model.addAttribute("enseignantId", enseignantId);

        return "enseignant/etapes-stage";
    }

    // Valider une étape
    @PostMapping("/enseignant/etapes/valider/{id}")
    public String validerEtape(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            @RequestParam(required = false) String commentaire) {

        etapeStageService.valider(id, enseignantId, commentaire);

        Long stageId = etapeStageService.findById(id).getStage().getId();

        return "redirect:/enseignant/etapes/stage/"
                + stageId;
    }


    // Rejeter une étape
    @PostMapping("/enseignant/etapes/rejeter/{id}")
    public String rejeterEtape(
            @PathVariable Long id,
            @UtilisateurId Long enseignantId,
            @RequestParam(required = false) String commentaire) {

        etapeStageService.rejeter(id, enseignantId, commentaire);

        Long stageId = etapeStageService.findById(id).getStage().getId();

        return "redirect:/enseignant/etapes/stage/"
                + stageId;
    }
}
