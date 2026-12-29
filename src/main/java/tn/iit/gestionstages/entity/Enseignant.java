package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Enseignant encadrant : suit les etudiants qui lui sont affectes.
 */
@Entity
@Table(name = "enseignants")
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
    private List<Etudiant> etudiants = new ArrayList<>();

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(List<Etudiant> etudiants) {
        this.etudiants = etudiants;
    }
}
