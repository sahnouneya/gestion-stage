package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class ReunionController {

    private final ReunionService reunionService;
    private final StageService stageService;

    public ReunionController(ReunionService reunionService, StageService stageService) {
        this.reunionService = reunionService;
        this.stageService = stageService;
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionResponse> lister(@PathVariable Long stageId) {
        stageService.findById(stageId);
        return reunionService.findByStage(stageId).stream().map(ReunionResponse::from).toList();
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionResponse planifier(@PathVariable Long stageId, @UtilisateurId Long enseignantId, @Valid @RequestBody ReunionRequest r) {
        return ReunionResponse.from(reunionService.planifier(stageId, enseignantId, r.toEntity()));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PutMapping("/reunions/{id}")
    public ReunionResponse modifier(@PathVariable Long id, @UtilisateurId Long enseignantId, @Valid @RequestBody ReunionRequest r) {
        return ReunionResponse.from(reunionService.update(id, enseignantId, r.toEntity()));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PatchMapping("/reunions/{id}/realisee")
    public ReunionResponse realisee(@PathVariable Long id, @UtilisateurId Long enseignantId, @RequestParam(required = false) String compteRendu) {
        return ReunionResponse.from(reunionService.marquerRealisee(id, enseignantId, compteRendu));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PatchMapping("/reunions/{id}/annulation")
    public ReunionResponse annuler(@PathVariable Long id, @UtilisateurId Long enseignantId) {
        return ReunionResponse.from(reunionService.annuler(id, enseignantId));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @UtilisateurId Long enseignantId) {
        reunionService.delete(id, enseignantId);
    }
}
