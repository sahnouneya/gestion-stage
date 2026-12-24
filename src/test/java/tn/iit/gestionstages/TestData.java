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
        return Etudiant.builder().matricule(matricule).nom("Nom" + matricule).prenom("Prenom")
                .email(matricule.toLowerCase() + "@iit.tn").filiere("GL").niveau("3").build();
    }

    public static Enseignant enseignant(String code) {
        return Enseignant.builder().nom("Ens" + code).prenom("Prof")
                .email("ens" + code.toLowerCase() + "@iit.tn").departement("Informatique").build();
    }

    public static Entreprise entreprise(String nom) {
        return Entreprise.builder().raisonSociale(nom).ville("Tunis").secteurActivite("IT").build();
    }

    public static Stage stage(Etudiant etudiant, Entreprise entreprise) {
        return Stage.builder().sujet("Sujet " + etudiant.getMatricule())
                .dateDebut(LocalDate.of(2027, 2, 1)).dateFin(LocalDate.of(2027, 6, 30))
                .etudiant(etudiant).entreprise(entreprise).build();
    }
}
