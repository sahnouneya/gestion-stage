package tn.iit.gestionstages.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "demandes_stage")
@Getter
@Setter
public class DemandeStage {

    public enum Statut { EN_ATTENTE, APPROUVEE, REFUSEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Entreprise entreprise;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Enseignant enseignantSouhaite;

    @NotBlank @Size(max = 200)
    private String sujet;
    @Size(max = 2000) @Column(length = 2000)
    private String description;
    @NotNull
    private LocalDate dateDebut;
    @NotNull
    private LocalDate dateFin;
    @Size(max = 120)
    private String tuteurEntreprise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.EN_ATTENTE;
    private String motifRefus;
}
