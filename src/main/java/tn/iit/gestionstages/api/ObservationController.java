package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.entity.enums.TypeObservation;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class ObservationController {

    private final ObservationService observationService;
    private final StageService stageService;

    public ObservationController(ObservationService observationService, StageService stageService) {
        this.observationService = observationService;
        this.stageService = stageService;
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationResponse> lister(@PathVariable Long stageId,
                                            @RequestParam(required = false) TypeObservation type) {
        stageService.findById(stageId);
        var observations = type == null
                ? observationService.findByStage(stageId)
                : observationService.findByStageAndType(stageId, type);
        return observations.stream().map(ObservationResponse::from).toList();
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse ajouter(@PathVariable Long stageId, @UtilisateurId Long enseignantId, @Valid @RequestBody ObservationRequest r) {
        return ObservationResponse.from(observationService.ajouter(stageId, enseignantId, r.toEntity(), r.reunionId()));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PutMapping("/observations/{id}")
    public ObservationResponse modifier(@PathVariable Long id, @UtilisateurId Long enseignantId, @Valid @RequestBody ObservationRequest r) {
        return ObservationResponse.from(observationService.update(id, enseignantId, r.toEntity()));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @DeleteMapping("/observations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @UtilisateurId Long enseignantId) {
        observationService.delete(id, enseignantId);
    }
}
