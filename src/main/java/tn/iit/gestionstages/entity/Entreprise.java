package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Entreprise d'accueil des stagiaires.
 */
@Entity
@Table(name = "entreprises")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Entreprise extends BaseEntity {

    @NotBlank
    @Size(max = 150)
    @Column(name = "raison_sociale", nullable = false, unique = true, length = 150)
    private String raisonSociale;

    @Size(max = 100)
    @Column(name = "secteur_activite", length = 100)
    private String secteurActivite;

    @Size(max = 200)
    @Column(length = 200)
    private String adresse;

    @Size(max = 80)
    @Column(length = 80)
    private String ville;

    @Email
    @Size(max = 120)
    @Column(length = 120)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    @Size(max = 200)
    @Column(name = "site_web", length = 200)
    private String siteWeb;

    @OneToMany(mappedBy = "entreprise")
    @Builder.Default
    private List<Stage> stages = new ArrayList<>();
}
