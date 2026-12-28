package tn.iit.gestionstages.api;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.iit.gestionstages.entity.Filiere;
import tn.iit.gestionstages.service.FiliereService;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
@PreAuthorize("hasRole('ADMIN')")
public class FiliereController {

    private final FiliereService filieres;

    public FiliereController(FiliereService filieres) {
        this.filieres = filieres;
    }

    public record FiliereDto(Long id, String nom) {
    }

    @GetMapping
    public List<FiliereDto> lister(@RequestParam(defaultValue = "") String q) {
        return filieres.findAll().stream()
                .filter(f -> f.getNom().toLowerCase().contains(q.toLowerCase()))
                .map(this::dto).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FiliereDto creer(@RequestBody FiliereDto r) {
        return dto(filieres.creer(r.nom()));
    }

    @PutMapping("/{id}")
    public FiliereDto modifier(@PathVariable Long id, @RequestBody FiliereDto r) {
        return dto(filieres.renommer(id, r.nom()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        filieres.supprimer(id);
    }

    private FiliereDto dto(Filiere f) {
        return new FiliereDto(f.getId(), f.getNom());
    }
}
