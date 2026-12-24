package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import tn.iit.gestionstages.entity.enums.StatutEtape;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Etape de progression d'un stage (ex. cahier des charges, conception, realisation...).
 * Validee par l'enseignant encadrant.
 */
@Entity
@Table(name = "etapes_stage",
        uniqueConstraints = @UniqueConstraint(name = "uk_etape_stage_ordre", columnNames = {"stage_id", "ordre"}))
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class EtapeStage extends BaseEntity {

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer ordre;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutEtape statut = StatutEtape.A_FAIRE;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @Size(max = 1000)
    @Column(name = "commentaire_validation", length = 1000)
    private String commentaireValidation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
}
