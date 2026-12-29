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
    private List<EtapeStage> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateReunion DESC")
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateCreation DESC")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDeclaration DESC")
    private List<Avancement> avancements = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDepot DESC")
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

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getTuteurEntreprise() {
        return tuteurEntreprise;
    }

    public void setTuteurEntreprise(String tuteurEntreprise) {
        this.tuteurEntreprise = tuteurEntreprise;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public List<EtapeStage> getEtapes() {
        return etapes;
    }

    public void setEtapes(List<EtapeStage> etapes) {
        this.etapes = etapes;
    }

    public List<Reunion> getReunions() {
        return reunions;
    }

    public void setReunions(List<Reunion> reunions) {
        this.reunions = reunions;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }

    public List<Avancement> getAvancements() {
        return avancements;
    }

    public void setAvancements(List<Avancement> avancements) {
        this.avancements = avancements;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }
}
