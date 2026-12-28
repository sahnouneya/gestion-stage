package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.entity.DemandeStage;
import tn.iit.gestionstages.security.UtilisateurId;
import tn.iit.gestionstages.service.DemandeStageService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/demandes")
public class DemandeController {

    private final DemandeStageService demandes;
    private final EntrepriseService entreprises;
    private final EnseignantService enseignants;

    public DemandeController(DemandeStageService demandes, EntrepriseService entreprises,
                             EnseignantService enseignants) {
        this.demandes = demandes;
        this.entreprises = entreprises;
        this.enseignants = enseignants;
    }

    public record Option(Long id, String nom) {
    }

    public record Choix(boolean aUnStage, List<Option> entreprises, List<Option> enseignants) {
    }

    public record Vue(Long id, String etudiant, String entreprise, String sujet, LocalDate dateDebut,
                      LocalDate dateFin, Long enseignantId, String enseignant, String statut, String motifRefus) {
        static Vue de(DemandeStage d) {
            var e = d.getEnseignantSouhaite();
            return new Vue(d.getId(), d.getEtudiant().getNomComplet(), d.getEntreprise().getRaisonSociale(),
                    d.getSujet(), d.getDateDebut(), d.getDateFin(), e == null ? null : e.getId(),
                    e == null ? null : e.getNomComplet(), d.getStatut().name(), d.getMotifRefus());
        }
    }

    /** Listes limitées à id et nom : l'étudiant n'a pas accès aux fiches complètes. */
    @GetMapping("/choix")
    @PreAuthorize("hasRole('ETUDIANT')")
    public Choix choix(@UtilisateurId Long etudiantId) {
        return new Choix(demandes.aUnStage(etudiantId),
                entreprises.findAll().stream().map(e -> new Option(e.getId(), e.getRaisonSociale())).toList(),
                enseignants.findAll().stream().map(e -> new Option(e.getId(), e.getNomComplet())).toList());
    }

    @GetMapping("/miennes")
    @PreAuthorize("hasRole('ETUDIANT')")
    public List<Vue> miennes(@UtilisateurId Long etudiantId) {
        return demandes.deLEtudiant(etudiantId).stream().map(Vue::de).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT')")
    public Vue proposer(@UtilisateurId Long etudiantId, @RequestBody DemandeStageService.Saisie saisie) {
        return Vue.de(demandes.proposer(etudiantId, saisie));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Vue> toutes() {
        return demandes.toutes().stream().map(Vue::de).toList();
    }

    @PatchMapping("/{id}/approbation")
    @PreAuthorize("hasRole('ADMIN')")
    public Vue approuver(@PathVariable Long id, @RequestParam(required = false) Long enseignantId) {
        return Vue.de(demandes.approuver(id, enseignantId));
    }

    @PatchMapping("/{id}/refus")
    @PreAuthorize("hasRole('ADMIN')")
    public Vue refuser(@PathVariable Long id, @RequestParam(required = false) String motif) {
        return Vue.de(demandes.refuser(id, motif));
    }
}
