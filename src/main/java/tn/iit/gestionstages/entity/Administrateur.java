package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

/**
 * Administrateur pedagogique.
 */
@Entity
@Table(name = "administrateurs")
public class Administrateur extends Personne {

    @Size(max = 80)
    @Column(length = 80)
    private String fonction;

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }
}
