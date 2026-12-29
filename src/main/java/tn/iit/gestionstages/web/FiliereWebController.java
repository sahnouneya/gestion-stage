package tn.iit.gestionstages.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.service.FiliereService;

/** Accès réservé à l'administrateur par la règle /admin/** de SecurityWeb. */
@Controller
@RequestMapping("/admin/filieres")
public class FiliereWebController {

    private final FiliereService filieres;

    public FiliereWebController(FiliereService filieres) {
        this.filieres = filieres;
    }

    @GetMapping
    public String lister() {
        return "admin/filieres";
    }

    @PostMapping
    public String ajouter(@RequestParam String nom) {
        filieres.creer(nom);
        return "redirect:/admin/filieres";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @RequestParam String nom) {
        filieres.renommer(id, nom);
        return "redirect:/admin/filieres";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        filieres.supprimer(id);
        return "redirect:/admin/filieres";
    }
}
