package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class AvancementController {

    private final AvancementService avancementService;
    private final StageService stageService;

    public AvancementController(AvancementService avancementService, StageService stageService) {
        this.avancementService = avancementService;
        this.stageService = stageService;
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/avancements")
    public List<AvancementResponse> lister(@PathVariable Long stageId) {
        stageService.findById(stageId);
        return avancementService.findByStage(stageId).stream().map(AvancementResponse::from).toList();
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @PostMapping("/stages/{stageId}/avancements")
    @ResponseStatus(HttpStatus.CREATED)
    public AvancementResponse declarer(@PathVariable Long stageId, @UtilisateurId Long etudiantId, @Valid @RequestBody AvancementRequest r) {
        return AvancementResponse.from(avancementService.declarer(stageId, etudiantId, r.toEntity(), r.etapeId()));
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @DeleteMapping("/avancements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @UtilisateurId Long etudiantId) {
        avancementService.delete(id, etudiantId);
    }
}
