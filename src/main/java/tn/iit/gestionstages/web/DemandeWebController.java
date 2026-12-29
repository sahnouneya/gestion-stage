package tn.iit.gestionstages.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.security.UtilisateurId;
import tn.iit.gestionstages.service.DemandeStageService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;

import java.time.LocalDate;

/** Accès limité par rôle grâce aux règles /etudiant/** et /admin/** de SecurityWeb. */
@Controller
public class DemandeWebController {

    private final DemandeStageService demandes;
    private final EntrepriseService entreprises;
    private final EnseignantService enseignantService;

    public DemandeWebController(DemandeStageService demandes,
                                EntrepriseService entreprises,
                                EnseignantService enseignantService) {
        this.demandes = demandes;
        this.entreprises = entreprises;
        this.enseignantService = enseignantService;
    }

    @GetMapping("/etudiant/demande")
    public String formulaire(@UtilisateurId Long etudiantId, Model model) {
        model.addAttribute("aUnStage", demandes.aUnStage(etudiantId));
        model.addAttribute("demandes", demandes.deLEtudiant(etudiantId));
        model.addAttribute("entreprises", entreprises.findAll());
        model.addAttribute("enseignants", enseignantService.findAll());
        return "etudiant/demande";
    }

    @PostMapping("/etudiant/demande")
    public String proposer(@UtilisateurId Long etudiantId, @RequestParam Long entrepriseId,
                           @RequestParam String sujet, @RequestParam(required = false) String description,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                           @RequestParam(required = false) String tuteurEntreprise,
                           @RequestParam(required = false) Long enseignantId, RedirectAttributes flash) {
        demandes.proposer(etudiantId, new DemandeStageService.Saisie(entrepriseId, sujet, description,
                dateDebut, dateFin, tuteurEntreprise, enseignantId));
        flash.addFlashAttribute("succes", "Demande envoyée à l'administrateur");
        return "redirect:/etudiant/demande";
    }

    @GetMapping("/admin/demandes")
    public String liste(Model model) {
        model.addAttribute("demandes", demandes.toutes());
        model.addAttribute("enseignants", enseignantService.findAll());
        return "admin/demandes";
    }

    @PostMapping("/admin/demandes/{id}/approuver")
    public String approuver(@PathVariable Long id, @RequestParam(required = false) Long enseignantId,
                            RedirectAttributes flash) {
        demandes.approuver(id, enseignantId);
        flash.addFlashAttribute("succes", "Demande approuvée : stage créé et encadrant affecté");
        return "redirect:/admin/demandes";
    }

    @PostMapping("/admin/demandes/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(required = false) String motif) {
        demandes.refuser(id, motif);
        return "redirect:/admin/demandes";
    }
}
