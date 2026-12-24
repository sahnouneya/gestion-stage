package tn.iit.gestionstages.service.support;

import org.springframework.stereotype.Component;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.AccessDeniedBusinessException;
import tn.iit.gestionstages.exception.BusinessException;

import java.util.Objects;

/**
 * Regles d'acces transverses au suivi d'un stage (factorisees pour tous les services de suivi).
 */
@Component
public class StageAccessChecker {

    /** Seul l'encadrant de l'etudiant peut agir sur le suivi pedagogique. */
    public void verifierEncadrant(Stage stage, Long enseignantId) {
        Enseignant encadrant = stage.getEncadrant();
        if (encadrant == null || !Objects.equals(encadrant.getId(), enseignantId)) {
            throw new AccessDeniedBusinessException(
                    "L'enseignant " + enseignantId + " n'est pas l'encadrant de ce stage");
        }
    }

    /** Seul l'etudiant titulaire du stage peut declarer son avancement / deposer ses livrables. */
    public void verifierEtudiant(Stage stage, Long etudiantId) {
        if (!Objects.equals(stage.getEtudiant().getId(), etudiantId)) {
            throw new AccessDeniedBusinessException(
                    "L'etudiant " + etudiantId + " n'est pas titulaire de ce stage");
        }
    }

    /** Un stage valide ou annule n'accepte plus de modification de suivi. */
    public void verifierModifiable(Stage stage) {
        if (stage.getStatut().estCloture()) {
            throw new BusinessException("Le stage est " + stage.getStatut().getLibelle().toLowerCase()
                    + " : aucune modification du suivi n'est possible");
        }
    }
}
