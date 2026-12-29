package tn.iit.gestionstages.entity.enums;

public enum StatutReunion {
    PLANIFIEE("Planifiée"),
    REALISEE("Réalisée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutReunion(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
