package tn.iit.gestionstages.api;

import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.service.EtapeStageService;
import tn.iit.gestionstages.service.ReunionService;

import java.util.List;

@RestController
@RequestMapping("/api/enseignants")
@PreAuthorize("hasRole('ADMIN')")
public class EnseignantController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final EtapeStageService etapeStageService;
    private final ReunionService reunionService;

    public EnseignantController(EnseignantService enseignantService,
                                StageService stageService,
                                EtapeStageService etapeStageService,
                                ReunionService reunionService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.etapeStageService = etapeStageService;
        this.reunionService = reunionService;
    }

    @GetMapping
    public List<EnseignantResponse> lister(@RequestParam(required = false) String q) {
        return enseignantService.rechercher(q).stream().map(EnseignantResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}")
    public EnseignantResponse consulter(@PathVariable Long id) {
        return EnseignantResponse.from(enseignantService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantResponse creer(@Valid @RequestBody EnseignantRequest requete) {
        return EnseignantResponse.from(enseignantService.create(requete.toEntity()));
    }

    @PutMapping("/{id}")
    public EnseignantResponse modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequest requete) {
        return EnseignantResponse.from(enseignantService.update(id, requete.toEntity()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        enseignantService.delete(id);
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}/etudiants")
    public List<EtudiantResponse> etudiants(@PathVariable Long id) {
        return enseignantService.findEtudiantsAffectes(id).stream().map(EtudiantResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}/stages")
    public List<StageResponse> stages(@PathVariable Long id) {
        enseignantService.findById(id);
        return stageService.findByEncadrant(id).stream().map(StageResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}/etapes-en-attente")
    public List<EtapeResponse> etapesEnAttente(@PathVariable Long id) {
        enseignantService.findById(id);
        return etapeStageService.findEnAttenteValidation(id).stream().map(EtapeResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}/reunions")
    public List<ReunionResponse> reunions(@PathVariable Long id) {
        enseignantService.findById(id);
        return reunionService.findByEnseignant(id).stream().map(ReunionResponse::from).toList();
    }

    @PreAuthorize("hasRole('ADMIN') or @acces.enseignant(#id)")
    @GetMapping("/{id}/reunions/a-venir")
    public List<ReunionResponse> reunionsAVenir(@PathVariable Long id) {
        enseignantService.findById(id);
        return reunionService.findAVenir(id).stream().map(ReunionResponse::from).toList();
    }
}
