package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import tn.iit.gestionstages.entity.Enseignant;

public record EnseignantRequest(
        @NotBlank @Size(max = 60) String nom,
        @NotBlank @Size(max = 60) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telephone,
        @Size(max = 50) String grade,
        @Size(max = 80) String departement,
        @Size(max = 120) String specialite) {

    public Enseignant toEntity() {
        Enseignant e = new Enseignant();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setTelephone(telephone);
        e.setGrade(grade);
        e.setDepartement(departement);
        e.setSpecialite(specialite);
        return e;
    }
}
