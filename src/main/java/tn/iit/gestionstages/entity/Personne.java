package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Attributs communs aux acteurs humains (etudiant, enseignant, administrateur).
 * MappedSuperclass : chaque acteur a sa propre table (pas de jointure couteuse).
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class Personne extends BaseEntity {

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String nom;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String prenom;

    @NotBlank
    @Email
    @Size(max = 120)
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
