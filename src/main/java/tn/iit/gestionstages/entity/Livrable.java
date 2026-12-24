package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.validator.constraints.URL;
import tn.iit.gestionstages.entity.enums.TypeLivrable;

import java.time.LocalDateTime;

/**
 * Livrable depose par l'etudiant : on stocke les informations et un lien (Drive, GitHub...),
 * pas le fichier lui-meme.
 */
@Entity
@Table(name = "livrables")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Livrable extends BaseEntity {

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    @NotBlank
    @URL
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String lien;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private TypeLivrable type = TypeLivrable.AUTRE;

    @Column(name = "date_depot", nullable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etape_id")
    private EtapeStage etape;

    @PrePersist
    void prePersist() {
        if (dateDepot == null) {
            dateDepot = LocalDateTime.now();
        }
    }
}
