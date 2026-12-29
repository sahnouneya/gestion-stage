package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api/entreprises")
@PreAuthorize("hasRole('ADMIN')")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    public EntrepriseController(EntrepriseService entrepriseService, StageService stageService) {
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
    }

    @GetMapping
    public List<EntrepriseResponse> lister(@RequestParam(required = false) String q) {
        return entrepriseService.rechercher(q).stream().map(EntrepriseResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseResponse consulter(@PathVariable Long id) {
        return EntrepriseResponse.from(entrepriseService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseResponse creer(@Valid @RequestBody EntrepriseRequest requete) {
        return EntrepriseResponse.from(entrepriseService.create(requete.toEntity()));
    }

    @PutMapping("/{id}")
    public EntrepriseResponse modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest requete) {
        return EntrepriseResponse.from(entrepriseService.update(id, requete.toEntity()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.delete(id);
    }

    @GetMapping("/{id}/stages")
    public List<StageResponse> stages(@PathVariable Long id) {
        entrepriseService.findById(id);
        return stageService.findByEntreprise(id).stream().map(StageResponse::from).toList();
    }
}
