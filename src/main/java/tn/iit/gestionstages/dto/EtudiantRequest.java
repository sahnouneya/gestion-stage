package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import tn.iit.gestionstages.entity.Etudiant;

public record EtudiantRequest(
        @NotBlank @Size(max = 60) String nom,
        @NotBlank @Size(max = 60) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 20) String telephone,
        @NotBlank @Size(max = 20) String matricule,
        @Size(max = 80) String filiere,
        @Size(max = 30) String niveau) {

    public Etudiant toEntity() {
        Etudiant e = new Etudiant();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setTelephone(telephone);
        e.setMatricule(matricule);
        e.setFiliere(filiere);
        e.setNiveau(niveau);
        return e;
    }
}
