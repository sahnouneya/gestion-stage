package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.service.StatistiquesService;
import tn.iit.gestionstages.service.model.StatistiquesStages;

@RestController
@RequestMapping("/api/statistiques")
@PreAuthorize("hasRole('ADMIN')")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    public StatistiquesController(StatistiquesService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    @GetMapping
    public StatistiquesStages consulter() {
        return statistiquesService.getStatistiques();
    }
}
