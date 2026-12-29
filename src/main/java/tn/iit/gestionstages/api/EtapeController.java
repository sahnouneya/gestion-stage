package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import tn.iit.gestionstages.security.UtilisateurId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.service.EtapeStageService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('ADMIN')")
public class EtapeController {

    private final EtapeStageService etapeStageService;
    private final StageService stageService;

    public EtapeController(EtapeStageService etapeStageService, StageService stageService) {
        this.etapeStageService = etapeStageService;
        this.stageService = stageService;
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.stage(#stageId)")
    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeResponse> lister(@PathVariable Long stageId) {
        stageService.findById(stageId);
        return etapeStageService.findByStage(stageId).stream().map(EtapeResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.encadreStage(#stageId)")
    @PostMapping("/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeResponse ajouter(@PathVariable Long stageId, @Valid @RequestBody EtapeRequest r) {
        return EtapeResponse.from(etapeStageService.ajouter(stageId, r.toEntity()));
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.encadreStage(#stageId)")
    @PostMapping("/stages/{stageId}/etapes/initialisation")
    @ResponseStatus(HttpStatus.CREATED)
    public List<EtapeResponse> initialiser(@PathVariable Long stageId) {
        return etapeStageService.initialiserEtapesParDefaut(stageId).stream().map(EtapeResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.encadreEtape(#id)")
    @PutMapping("/etapes/{id}")
    public EtapeResponse modifier(@PathVariable Long id, @Valid @RequestBody EtapeRequest r) {
        return EtapeResponse.from(etapeStageService.update(id, r.toEntity()));
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @PatchMapping("/etapes/{id}/soumission")
    public EtapeResponse soumettre(@PathVariable Long id, @UtilisateurId Long etudiantId) {
        return EtapeResponse.from(etapeStageService.soumettre(id, etudiantId));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PatchMapping("/etapes/{id}/validation")
    public EtapeResponse valider(@PathVariable Long id, @UtilisateurId Long enseignantId, @RequestParam(required = false) String commentaire) {
        return EtapeResponse.from(etapeStageService.valider(id, enseignantId, commentaire));
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @PatchMapping("/etapes/{id}/rejet")
    public EtapeResponse rejeter(@PathVariable Long id, @UtilisateurId Long enseignantId, @RequestParam(required = false) String commentaire) {
        return EtapeResponse.from(etapeStageService.rejeter(id, enseignantId, commentaire));
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.encadreEtape(#id)")
    @DeleteMapping("/etapes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etapeStageService.delete(id);
    }
}
