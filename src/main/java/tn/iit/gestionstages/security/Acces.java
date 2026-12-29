package tn.iit.gestionstages.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.EtapeStageService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

/** Règles « qui peut voir quoi », utilisées dans @PreAuthorize. */
@Component("acces")
public class Acces {

    private final StageService stages;
    private final EtapeStageService etapes;
    private final EtudiantService etudiants;

    public Acces(StageService stages, EtapeStageService etapes, EtudiantService etudiants) {
        this.stages = stages;
        this.etapes = etapes;
        this.etudiants = etudiants;
    }

    public boolean enseignant(Long id) {
        return est(Role.ENSEIGNANT, id);
    }

    public boolean etudiant(Long id) {
        if (est(Role.ETUDIANT, id)) {
            return true;
        }
        Enseignant encadrant = etudiants.findById(id).getEncadrant();
        return encadrant != null && est(Role.ENSEIGNANT, encadrant.getId());
    }

    public boolean stage(Long stageId) {
        Stage stage = stages.findById(stageId);
        return est(Role.ETUDIANT, stage.getEtudiant().getId()) || encadre(stage);
    }

    public boolean encadreStage(Long stageId) {
        return encadre(stages.findById(stageId));
    }

    public boolean encadreEtape(Long etapeId) {
        return encadre(etapes.findById(etapeId).getStage());
    }

    private boolean encadre(Stage stage) {
        Enseignant encadrant = stage.getEncadrant();
        return encadrant != null && est(Role.ENSEIGNANT, encadrant.getId());
    }

    private boolean est(Role role, Long id) {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return role.name().equals(jwt.getClaimAsString("role")) && id.equals(jwt.getClaim("uid"));
    }
}
