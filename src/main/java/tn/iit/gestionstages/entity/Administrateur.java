package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Administrateur pedagogique.
 */
@Entity
@Table(name = "administrateurs")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Administrateur extends Personne {

    @Size(max = 80)
    @Column(length = 80)
    private String fonction;
}
