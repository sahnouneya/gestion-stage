package tn.iit.gestionstages.api;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.service.StatistiquesService;
import tn.iit.gestionstages.service.model.StatistiquesStages;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    @GetMapping
    public StatistiquesStages consulter() {
        return statistiquesService.getStatistiques();
    }
}
