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
import org.hibernate.validator.constraints.URL;
import tn.iit.gestionstages.entity.enums.TypeLivrable;

import java.time.LocalDateTime;

/**
 * Livrable depose par l'etudiant : on stocke les informations et un lien (Drive, GitHub...),
 * pas le fichier lui-meme.
 */
@Entity
@Table(name = "livrables")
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

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public TypeLivrable getType() {
        return type;
    }

    public void setType(TypeLivrable type) {
        this.type = type;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public EtapeStage getEtape() {
        return etape;
    }

    public void setEtape(EtapeStage etape) {
        this.etape = etape;
    }
}
