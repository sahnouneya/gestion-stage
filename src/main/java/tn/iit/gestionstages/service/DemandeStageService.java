package tn.iit.gestionstages.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.DemandeStage;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.DemandeStageRepository;

import java.time.LocalDate;
import java.util.List;

/** L'étudiant propose, l'administrateur approuve : le stage n'est créé qu'à l'approbation. */
@Service
@Transactional
public class DemandeStageService {

    private final DemandeStageRepository demandes;
    private final EtudiantService etudiants;
    private final EnseignantService enseignants;
    private final EntrepriseService entreprises;
    private final StageService stages;

    public DemandeStageService(DemandeStageRepository demandes,
                               EtudiantService etudiants,
                               EnseignantService enseignants,
                               EntrepriseService entreprises,
                               StageService stages) {
        this.demandes = demandes;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
    }

    public record Saisie(Long entrepriseId, String sujet, String description, LocalDate dateDebut,
                         LocalDate dateFin, String tuteurEntreprise, Long enseignantId) {
    }

    public List<DemandeStage> toutes() {
        return demandes.findAllByOrderByIdDesc();
    }

    public List<DemandeStage> deLEtudiant(Long etudiantId) {
        return demandes.findByEtudiantIdOrderByIdDesc(etudiantId);
    }

    public boolean aUnStage(Long etudiantId) {
        return stages.findOptionalByEtudiant(etudiantId).isPresent();
    }

    public DemandeStage proposer(Long etudiantId, Saisie s) {
        if (aUnStage(etudiantId)) {
            throw new BusinessException("Vous avez déjà un stage");
        }
        if (demandes.existsByEtudiantIdAndStatut(etudiantId, DemandeStage.Statut.EN_ATTENTE)) {
            throw new BusinessException("Une demande est déjà en attente");
        }
        if (s.entrepriseId() == null || s.dateDebut() == null || s.dateFin() == null
                || !s.dateFin().isAfter(s.dateDebut())) {
            throw new BusinessException("Entreprise et dates obligatoires, la fin après le début");
        }
        DemandeStage d = new DemandeStage();
        d.setEtudiant(etudiants.findById(etudiantId));
        d.setEntreprise(entreprises.findById(s.entrepriseId()));
        if (s.enseignantId() != null) {
            d.setEnseignantSouhaite(enseignants.findById(s.enseignantId()));
        }
        d.setSujet(s.sujet());
        d.setDescription(s.description());
        d.setDateDebut(s.dateDebut());
        d.setDateFin(s.dateFin());
        d.setTuteurEntreprise(s.tuteurEntreprise());
        return demandes.save(d);
    }

    /** Affecte l'encadrant et crée le stage dans la même transaction. */
    public DemandeStage approuver(Long id, Long enseignantId) {
        DemandeStage d = enAttente(id);
        Long encadrant = enseignantId != null ? enseignantId
                : d.getEnseignantSouhaite() == null ? null : d.getEnseignantSouhaite().getId();
        if (encadrant == null) {
            throw new BusinessException("Choisissez un encadrant avant d'approuver");
        }
        Long etudiantId = d.getEtudiant().getId();
        etudiants.affecterEncadrant(etudiantId, encadrant);
        Stage stage = new Stage();
        stage.setSujet(d.getSujet());
        stage.setDescription(d.getDescription());
        stage.setDateDebut(d.getDateDebut());
        stage.setDateFin(d.getDateFin());
        stage.setTuteurEntreprise(d.getTuteurEntreprise());
        stages.create(stage, etudiantId, d.getEntreprise().getId());
        d.setStatut(DemandeStage.Statut.APPROUVEE);
        return d;
    }

    public DemandeStage refuser(Long id, String motif) {
        DemandeStage d = enAttente(id);
        d.setStatut(DemandeStage.Statut.REFUSEE);
        d.setMotifRefus(motif == null || motif.length() <= 255 ? motif : motif.substring(0, 255));
        return d;
    }

    private DemandeStage enAttente(Long id) {
        DemandeStage d = demandes.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Demande", id));
        if (d.getStatut() != DemandeStage.Statut.EN_ATTENTE) {
            throw new BusinessException("Cette demande est déjà traitée");
        }
        return d;
    }
}
