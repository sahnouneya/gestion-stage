package tn.iit.gestionstages;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;

import java.time.LocalDate;

/** Fabriques d'entites pour les tests. */
public final class TestData {

    private TestData() {
    }

    public static Etudiant etudiant(String matricule) {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(matricule);
        etudiant.setNom("Nom" + matricule);
        etudiant.setPrenom("Prenom");
        etudiant.setEmail(matricule.toLowerCase() + "@iit.tn");
        etudiant.setFiliere("GL");
        etudiant.setNiveau("3");
        return etudiant;
    }

    public static Enseignant enseignant(String code) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Ens" + code);
        enseignant.setPrenom("Prof");
        enseignant.setEmail("ens" + code.toLowerCase() + "@iit.tn");
        enseignant.setDepartement("Informatique");
        return enseignant;
    }

    public static Entreprise entreprise(String nom) {
        Entreprise entreprise = new Entreprise();
        entreprise.setRaisonSociale(nom);
        entreprise.setVille("Tunis");
        entreprise.setSecteurActivite("IT");
        return entreprise;
    }

    public static Stage stage(Etudiant etudiant, Entreprise entreprise) {
        Stage stage = new Stage();
        stage.setSujet("Sujet " + etudiant.getMatricule());
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 30));
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        return stage;
    }
}
