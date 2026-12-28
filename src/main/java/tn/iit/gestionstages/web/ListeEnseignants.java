package tn.iit.gestionstages.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

import java.util.List;

@ControllerAdvice(assignableTypes = AdminWebController.class)
public class ListeEnseignants {

    private final EnseignantService enseignantService;

    public ListeEnseignants(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @ModelAttribute("enseignants")
    public List<Enseignant> enseignants() {
        return enseignantService.findAll();
    }
}