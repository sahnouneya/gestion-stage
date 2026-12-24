package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Declaration d'avancement faite par l'etudiant (eventuellement rattachee a une etape).
 */
@Entity
@Table(name = "avancements")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Avancement extends BaseEntity {

    @NotBlank
    @Size(max = 2000)
    @Column(nullable = false, length = 2000)
    private String description;

    @NotNull
    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private Integer pourcentage;

    @Size(max = 1000)
    @Column(length = 1000)
    private String difficultes;

    @Column(name = "date_declaration", nullable = false)
    private LocalDateTime dateDeclaration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_id")
    private EtapeStage etape;

    @PrePersist
    void prePersist() {
        if (dateDeclaration == null) {
            dateDeclaration = LocalDateTime.now();
        }
    }
}
