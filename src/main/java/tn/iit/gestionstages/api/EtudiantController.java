package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
@PreAuthorize("hasRole('ADMIN')")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final StageService stageService;

    public EtudiantController(EtudiantService etudiantService, StageService stageService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
    }

    @GetMapping
    public List<EtudiantResponse> lister(@RequestParam(required = false) String q) {
        return etudiantService.rechercher(q).stream().map(EtudiantResponse::from).toList();
    }

    @GetMapping("/sans-encadrant")
    public List<EtudiantResponse> sansEncadrant() {
        return etudiantService.findSansEncadrant().stream().map(EtudiantResponse::from).toList();
    }

    @GetMapping("/sans-stage")
    public List<EtudiantResponse> sansStage() {
        return etudiantService.findSansStage().stream().map(EtudiantResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.etudiant(#id)")
    @GetMapping("/{id}")
    public EtudiantResponse consulter(@PathVariable Long id) {
        return EtudiantResponse.from(etudiantService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse creer(@Valid @RequestBody EtudiantRequest requete) {
        return EtudiantResponse.from(etudiantService.create(requete.toEntity()));
    }

    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequest requete) {
        return EtudiantResponse.from(etudiantService.update(id, requete.toEntity()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etudiantService.delete(id);
    }

    @PutMapping("/{id}/encadrant/{enseignantId}")
    public EtudiantResponse affecter(@PathVariable Long id, @PathVariable Long enseignantId) {
        return EtudiantResponse.from(etudiantService.affecterEncadrant(id, enseignantId));
    }

    @DeleteMapping("/{id}/encadrant")
    public EtudiantResponse retirer(@PathVariable Long id) {
        return EtudiantResponse.from(etudiantService.retirerEncadrant(id));
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.etudiant(#id)")
    @GetMapping("/{id}/stage")
    public StageResponse stage(@PathVariable Long id) {
        return StageResponse.from(stageService.findByEtudiant(id));
    }
}
