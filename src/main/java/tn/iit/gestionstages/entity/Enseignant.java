package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Enseignant encadrant : suit les etudiants qui lui sont affectes.
 */
@Entity
@Table(name = "enseignants")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Enseignant extends Personne {

    @Size(max = 50)
    @Column(length = 50)
    private String grade;

    @Size(max = 80)
    @Column(length = 80)
    private String departement;

    @Size(max = 120)
    @Column(length = 120)
    private String specialite;

    @OneToMany(mappedBy = "encadrant")
    @OrderBy("nom ASC")
    @Builder.Default
    private List<Etudiant> etudiants = new ArrayList<>();
}
