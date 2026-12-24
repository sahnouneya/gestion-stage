package tn.iit.gestionstages.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.entity.enums.StatutStage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Agregat central : un stage appartient a un etudiant (1-1) et se deroule dans une entreprise.
 * Il compose ses etapes, reunions, observations, declarations d'avancement et livrables
 * (cascade ALL + orphanRemoval : supprimer le stage supprime tout son suivi).
 */
@Entity
@Table(name = "stages")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Stage extends BaseEntity {

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String sujet;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @NotNull
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Size(max = 120)
    @Column(name = "tuteur_entreprise", length = 120)
    private String tuteurEntreprise;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutStage statut = StatutStage.EN_ATTENTE;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false, unique = true)
    private Etudiant etudiant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    @Builder.Default
    private List<EtapeStage> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateReunion DESC")
    @Builder.Default
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateCreation DESC")
    @Builder.Default
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDeclaration DESC")
    @Builder.Default
    private List<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDepot DESC")
    @Builder.Default
    private List<Livrable> livrables = new ArrayList<>();

    // ---------- Methodes de gestion des associations bidirectionnelles ----------

    public void ajouterEtape(EtapeStage etape) {
        etapes.add(etape);
        etape.setStage(this);
    }

    public void retirerEtape(EtapeStage etape) {
        etapes.remove(etape);
        etape.setStage(null);
    }

    public void ajouterReunion(Reunion reunion) {
        reunions.add(reunion);
        reunion.setStage(this);
    }

    public void ajouterObservation(Observation observation) {
        observations.add(observation);
        observation.setStage(this);
    }

    public void ajouterAvancement(Avancement avancement) {
        avancements.add(avancement);
        avancement.setStage(this);
    }

    public void ajouterLivrable(Livrable livrable) {
        livrables.add(livrable);
        livrable.setStage(this);
    }

    // ---------- Logique metier portee par l'entite ----------

    /** L'encadrant du stage est celui affecte a l'etudiant. */
    public Enseignant getEncadrant() {
        return etudiant != null ? etudiant.getEncadrant() : null;
    }

    /** Pourcentage d'etapes validees (0 si aucune etape). */
    public int getTauxAvancement() {
        if (etapes.isEmpty()) {
            return 0;
        }
        long validees = etapes.stream().filter(e -> e.getStatut() == StatutEtape.VALIDEE).count();
        return (int) Math.round(validees * 100.0 / etapes.size());
    }

    public boolean toutesEtapesValidees() {
        return !etapes.isEmpty() && etapes.stream().allMatch(e -> e.getStatut() == StatutEtape.VALIDEE);
    }
}
