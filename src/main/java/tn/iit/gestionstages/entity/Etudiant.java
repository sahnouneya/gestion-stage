package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Etudiant stagiaire. L'encadrant (enseignant) lui est affecte par l'administrateur.
 * Le stage est accessible via StageService#findByEtudiant (relation 1-1 portee par Stage).
 */
@Entity
@Table(name = "etudiants")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Etudiant extends Personne {

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String matricule;

    @Size(max = 80)
    @Column(length = 80)
    private String filiere;

    @Size(max = 30)
    @Column(length = 30)
    private String niveau;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Enseignant encadrant;
}
