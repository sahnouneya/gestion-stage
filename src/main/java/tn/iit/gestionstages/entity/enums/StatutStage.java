package tn.iit.gestionstages.entity.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'un stage. Les transitions autorisees sont definies ici
 * (regle metier centralisee, verifiee par StageService#changerStatut).
 */
public enum StatutStage {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    TERMINE("Terminé"),
    VALIDE("Validé"),
    ANNULE("Annulé");

    private final String libelle;

    StatutStage(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public Set<StatutStage> transitionsPossibles() {
        return switch (this) {
            case EN_ATTENTE -> EnumSet.of(EN_COURS, ANNULE);
            case EN_COURS -> EnumSet.of(TERMINE, ANNULE);
            case TERMINE -> EnumSet.of(VALIDE, EN_COURS);
            case ANNULE -> EnumSet.of(EN_ATTENTE);
            case VALIDE -> EnumSet.noneOf(StatutStage.class);
        };
    }

    public boolean peutPasserA(StatutStage cible) {
        return transitionsPossibles().contains(cible);
    }

    /** Un stage cloture (valide ou annule) n'accepte plus de suivi. */
    public boolean estCloture() {
        return this == VALIDE || this == ANNULE;
    }
}
