package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.StageCreationRequest;
import tn.iit.gestionstages.dto.StageUpdateRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.entity.enums.StatutStage;

import java.util.List;

@RestController
@RequestMapping("/api/stages")
@PreAuthorize("hasRole('ADMIN')")
public class StageController {

    private final StageService stageService;

    public StageController(StageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping
    public List<StageResponse> lister(@RequestParam(required = false) StatutStage statut) {
        var stages = statut == null ? stageService.findAll() : stageService.findByStatut(statut);
        return stages.stream().map(StageResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#id)")
    @GetMapping("/{id}")
    public StageResponse consulter(@PathVariable Long id) {
        return StageResponse.from(stageService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageResponse creer(@Valid @RequestBody StageCreationRequest r) {
        return StageResponse.from(stageService.create(r.toEntity(), r.etudiantId(), r.entrepriseId()));
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable Long id, @Valid @RequestBody StageUpdateRequest r) {
        return StageResponse.from(stageService.update(id, r.toEntity(), r.entrepriseId()));
    }

    @PatchMapping("/{id}/statut")
    public StageResponse changerStatut(@PathVariable Long id, @RequestParam StatutStage statut) {
        return StageResponse.from(stageService.changerStatut(id, statut));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.delete(id);
    }
}
