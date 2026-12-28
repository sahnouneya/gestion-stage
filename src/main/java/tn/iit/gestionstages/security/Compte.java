package tn.iit.gestionstages.security;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Mot de passe (haché) d'une personne, identifiée par son rôle et son id. */
@Entity
@Table(name = "comptes", uniqueConstraints = @UniqueConstraint(columnNames = {"role", "personne_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "personne_id", nullable = false)
    private Long personneId;

    @Column(nullable = false, length = 100)
    private String motDePasse;
}
