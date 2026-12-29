package tn.iit.gestionstages.security;

import jakarta.persistence.*;

/** Mot de passe (haché) d'une personne, identifiée par son rôle et son id. */
@Entity
@Table(name = "comptes", uniqueConstraints = @UniqueConstraint(columnNames = {"role", "personne_id"}))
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getPersonneId() {
        return personneId;
    }

    public void setPersonneId(Long personneId) {
        this.personneId = personneId;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
