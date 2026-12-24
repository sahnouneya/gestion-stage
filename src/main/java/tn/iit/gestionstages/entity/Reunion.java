package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import tn.iit.gestionstages.entity.enums.StatutReunion;

import java.time.LocalDateTime;

/**
 * Reunion de suivi planifiee par l'encadrant.
 */
@Entity
@Table(name = "reunions")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Reunion extends BaseEntity {

    @NotNull
    @Column(name = "date_reunion", nullable = false)
    private LocalDateTime dateReunion;

    /** Salle ou lien de visioconference. */
    @Size(max = 200)
    @Column(length = 200)
    private String lieu;

    @Size(max = 1000)
    @Column(name = "ordre_du_jour", length = 1000)
    private String ordreDuJour;

    @Size(max = 4000)
    @Column(name = "compte_rendu", length = 4000)
    private String compteRendu;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutReunion statut = StatutReunion.PLANIFIEE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;
}
