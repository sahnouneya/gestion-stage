
package tn.iit.gestionstages.web;
import tn.iit.gestionstages.exception.BusinessException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.service.EtudiantService;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.service.EntrepriseService;

import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.entity.enums.StatutStage;
import java.util.List;

import tn.iit.gestionstages.exception.BusinessException;

@Controller
public class AdminWebController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    public AdminWebController(EtudiantService etudiantService,
                              EnseignantService enseignantService,
                              EntrepriseService entrepriseService,
                              StageService stageService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
    }



    // ==========================================
    // 1. TABLEAU DE BORD ADMINISTRATEUR
    // ==========================================

    @GetMapping("/admin/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }


    // ==========================================
    // 2. AFFICHER TOUS LES ETUDIANTS
    // ==========================================

    @GetMapping("/admin/etudiants")
    public String afficherEtudiants(
            @RequestParam(required = false) String motCle,
            Model model) {

        if (motCle != null && !motCle.trim().isEmpty()) {
            model.addAttribute("etudiants",
                    etudiantService.rechercher(motCle.trim()));
        } else {
            model.addAttribute("etudiants",
                    etudiantService.findAll());
        }

        // Charger tous les enseignants
        model.addAttribute("enseignants", enseignantService.findAll());

        model.addAttribute("motCle", motCle);

        return "admin/etudiants";
    }


    // ==========================================
    // 3. FORMULAIRE D'AJOUT
    // ==========================================

    @GetMapping("/admin/etudiants/ajouter")
    public String formulaireAjout(Model model) {

        model.addAttribute("etudiant", new Etudiant());

        model.addAttribute(
                "formAction",
                "/admin/etudiants/ajouter"
        );

        return "admin/etudiant-form";
    }


    // ==========================================
    // 4. ENREGISTRER UN ETUDIANT
    // ==========================================

    @PostMapping("/admin/etudiants/ajouter")
    public String ajouterEtudiant(
            @ModelAttribute("etudiant") Etudiant etudiant,
            RedirectAttributes redirectAttributes) {

        etudiantService.create(etudiant);

        redirectAttributes.addFlashAttribute(
                "message",
                "Etudiant ajouté avec succès !"
        );

        return "redirect:/admin/etudiants";
    }


    // ==========================================
    // 5. FORMULAIRE DE MODIFICATION
    // ==========================================

    @GetMapping("/admin/etudiants/modifier/{id}")
    public String formulaireModification(
            @PathVariable Long id,
            Model model) {

        Etudiant etudiant = etudiantService.findById(id);

        model.addAttribute("etudiant", etudiant);

        model.addAttribute(
                "formAction",
                "/admin/etudiants/modifier/" + id
        );

        return "admin/etudiant-form";
    }


    // ==========================================
    // 6. MODIFIER UN ETUDIANT
    // ==========================================

    @PostMapping("/admin/etudiants/modifier/{id}")
    public String modifierEtudiant(
            @PathVariable Long id,
            @ModelAttribute("etudiant") Etudiant etudiant,
            RedirectAttributes redirectAttributes) {

        etudiantService.update(id, etudiant);

        redirectAttributes.addFlashAttribute(
                "message",
                "Etudiant modifié avec succès !"
        );

        return "redirect:/admin/etudiants";
    }


    // ==========================================
    // 7. SUPPRIMER UN ETUDIANT
    // ==========================================



    @PostMapping("/admin/etudiants/supprimer/{id}")
    public String supprimerEtudiant(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            etudiantService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "message",
                    "Etudiant supprimé avec succès !"
            );

        } catch (BusinessException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/etudiants";
    }




    // ==========================================
    // 8. ETUDIANTS SANS ENCADRANT
    // ==========================================

    @GetMapping("/admin/etudiants/sans-encadrant")
    public String afficherSansEncadrant(Model model) {

        model.addAttribute(
                "etudiants",
                etudiantService.findSansEncadrant()
        );

        return "admin/etudiants";
    }


    // ==========================================
    // 9. ETUDIANTS SANS STAGE
    // ==========================================

    @GetMapping("/admin/etudiants/sans-stage")
    public String afficherSansStage(Model model) {

        model.addAttribute(
                "etudiants",
                etudiantService.findSansStage()
        );

        return "admin/etudiants";
    }


    // ==========================================
    // 10. AFFECTER UN ENCADRANT
    // ==========================================

    @PostMapping("/admin/etudiants/{etudiantId}/affecter-encadrant")
    public String affecterEncadrant(
            @PathVariable Long etudiantId,
            @RequestParam Long enseignantId,
            RedirectAttributes redirectAttributes) {

        etudiantService.affecterEncadrant(
                etudiantId,
                enseignantId
        );

        redirectAttributes.addFlashAttribute(
                "message",
                "Encadrant affecté avec succès !"
        );

        return "redirect:/admin/etudiants";
    }


    // ==========================================
    // 11. RETIRER UN ENCADRANT
    // ==========================================

    @PostMapping("/admin/etudiants/{etudiantId}/retirer-encadrant")
    public String retirerEncadrant(
            @PathVariable Long etudiantId,
            RedirectAttributes redirectAttributes) {

        etudiantService.retirerEncadrant(etudiantId);

        redirectAttributes.addFlashAttribute(
                "message",
                "Encadrant retiré avec succès !"
        );

        return "redirect:/admin/etudiants";
    }



    // ==================== GESTION DES ENSEIGNANTS ====================

    // Afficher la liste des enseignants
    @GetMapping("/admin/enseignants")
    public String afficherEnseignants(
            @RequestParam(required = false) String motCle,
            Model model) {

        if (motCle != null && !motCle.trim().isEmpty()) {
            model.addAttribute("enseignants",
                    enseignantService.rechercher(motCle.trim()));
        } else {
            model.addAttribute("enseignants",
                    enseignantService.findAll());
        }

        model.addAttribute("motCle", motCle);
        return "admin/enseignants";
    }

    // Afficher le formulaire d'ajout
    @GetMapping("/admin/enseignants/ajouter")
    public String formulaireAjoutEnseignant(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        model.addAttribute("formAction", "/admin/enseignants/ajouter");

        return "admin/enseignant-form";
    }

    // Enregistrer un nouvel enseignant
    @PostMapping("/admin/enseignants/ajouter")
    public String ajouterEnseignant(
            @ModelAttribute("enseignant") Enseignant enseignant,
            RedirectAttributes redirectAttributes) {

        enseignantService.create(enseignant);

        redirectAttributes.addFlashAttribute(
                "message", "Enseignant ajouté avec succès !");

        return "redirect:/admin/enseignants";
    }

    // Afficher le formulaire de modification
    @GetMapping("/admin/enseignants/modifier/{id}")
    public String formulaireModificationEnseignant(
            @PathVariable Long id,
            Model model) {

        Enseignant enseignant = enseignantService.findById(id);

        model.addAttribute("enseignant", enseignant);
        model.addAttribute("formAction",
                "/admin/enseignants/modifier/" + id);

        return "admin/enseignant-form";
    }

    // Enregistrer les modifications
    @PostMapping("/admin/enseignants/modifier/{id}")
    public String modifierEnseignant(
            @PathVariable Long id,
            @ModelAttribute("enseignant") Enseignant enseignant,
            RedirectAttributes redirectAttributes) {

        enseignantService.update(id, enseignant);

        redirectAttributes.addFlashAttribute(
                "message", "Enseignant modifié avec succès !");

        return "redirect:/admin/enseignants";
    }

    // Supprimer un enseignant
    @PostMapping("/admin/enseignants/supprimer/{id}")
    public String supprimerEnseignant(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            enseignantService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "message", "Enseignant supprimé avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/enseignants";
    }

    // Consulter les étudiants affectés à un enseignant
    @GetMapping("/admin/enseignants/{id}/etudiants")
    public String afficherEtudiantsAffectes(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("enseignant",
                enseignantService.findById(id));

        model.addAttribute("etudiants",
                enseignantService.findEtudiantsAffectes(id));

        return "admin/enseignant-etudiants";
    }

    // ==================== GESTION DES ENTREPRISES ====================

    // Afficher la liste des entreprises
    @GetMapping("/admin/entreprises")
    public String afficherEntreprises(
            @RequestParam(required = false) String motCle,
            Model model) {

        if (motCle != null && !motCle.trim().isEmpty()) {
            model.addAttribute("entreprises",
                    entrepriseService.rechercher(motCle.trim()));
        } else {
            model.addAttribute("entreprises",
                    entrepriseService.findAll());
        }

        model.addAttribute("motCle", motCle);

        return "admin/entreprises";
    }

    // Formulaire d'ajout
    @GetMapping("/admin/entreprises/ajouter")
    public String formulaireAjoutEntreprise(Model model) {

        model.addAttribute("entreprise", new Entreprise());
        model.addAttribute("formAction", "/admin/entreprises/ajouter");

        return "admin/entreprise-form";
    }

    // Enregistrer une entreprise
    @PostMapping("/admin/entreprises/ajouter")
    public String ajouterEntreprise(
            @ModelAttribute("entreprise") Entreprise entreprise,
            RedirectAttributes redirectAttributes) {

        entrepriseService.create(entreprise);

        redirectAttributes.addFlashAttribute(
                "message", "Entreprise ajoutée avec succès !");

        return "redirect:/admin/entreprises";
    }

    // Formulaire de modification
    @GetMapping("/admin/entreprises/modifier/{id}")
    public String formulaireModificationEntreprise(
            @PathVariable Long id,
            Model model) {

        Entreprise entreprise = entrepriseService.findById(id);

        model.addAttribute("entreprise", entreprise);
        model.addAttribute("formAction",
                "/admin/entreprises/modifier/" + id);

        return "admin/entreprise-form";
    }

    // Enregistrer les modifications
    @PostMapping("/admin/entreprises/modifier/{id}")
    public String modifierEntreprise(
            @PathVariable Long id,
            @ModelAttribute("entreprise") Entreprise entreprise,
            RedirectAttributes redirectAttributes) {

        entrepriseService.update(id, entreprise);

        redirectAttributes.addFlashAttribute(
                "message", "Entreprise modifiée avec succès !");

        return "redirect:/admin/entreprises";
    }

    // Supprimer une entreprise
    @PostMapping("/admin/entreprises/supprimer/{id}")
    public String supprimerEntreprise(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            entrepriseService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "message", "Entreprise supprimée avec succès !");

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/entreprises";
    }

    // ==================== CONSULTATION DES STAGES ====================

    @GetMapping("/admin/stages")
    public String afficherStages(
            @RequestParam(required = false) StatutStage statut,
            Model model) {

        List<Stage> stages;

        if (statut != null) {
            stages = stageService.findByStatut(statut);
        } else {
            stages = stageService.findAll();
        }

        model.addAttribute("stages", stages);
        model.addAttribute("statuts", StatutStage.values());
        model.addAttribute("statutSelectionne", statut);

        return "admin/stages";
    }

    // ==================== STATISTIQUES DES STAGES ====================

    @GetMapping("/admin/statistiques")
    public String afficherStatistiques(Model model) {

        List<Stage> stages = stageService.findAll();

        model.addAttribute("totalStages", stages.size());

        model.addAttribute("enAttente",
                stageService.findByStatut(StatutStage.EN_ATTENTE).size());

        model.addAttribute("enCours",
                stageService.findByStatut(StatutStage.EN_COURS).size());

        model.addAttribute("termines",
                stageService.findByStatut(StatutStage.TERMINE).size());

        model.addAttribute("valides",
                stageService.findByStatut(StatutStage.VALIDE).size());

        model.addAttribute("annules",
                stageService.findByStatut(StatutStage.ANNULE).size());

        return "admin/statistiques";
    }
}
