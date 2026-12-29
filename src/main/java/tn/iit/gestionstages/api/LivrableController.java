package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class LivrableController {

    private final LivrableService livrableService;
    private final StageService stageService;

    public LivrableController(LivrableService livrableService, StageService stageService) {
        this.livrableService = livrableService;
        this.stageService = stageService;
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableResponse> lister(@PathVariable Long stageId) {
        stageService.findById(stageId);
        return livrableService.findByStage(stageId).stream().map(LivrableResponse::from).toList();
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @PostMapping("/stages/{stageId}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableResponse deposer(@PathVariable Long stageId, @UtilisateurId Long etudiantId, @Valid @RequestBody LivrableRequest r) {
        return LivrableResponse.from(livrableService.deposer(stageId, etudiantId, r.toEntity(), r.etapeId()));
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @PutMapping("/livrables/{id}")
    public LivrableResponse modifier(@PathVariable Long id, @UtilisateurId Long etudiantId, @Valid @RequestBody LivrableRequest r) {
        return LivrableResponse.from(livrableService.update(id, etudiantId, r.toEntity()));
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, @UtilisateurId Long etudiantId) {
        livrableService.delete(id, etudiantId);
    }
}
