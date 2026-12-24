package tn.iit.gestionstages.entity.enums;

public enum StatutReunion {
    PLANIFIEE("Planifiee"),
    REALISEE("Realisee"),
    ANNULEE("Annulee");

    private final String libelle;

    StatutReunion(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
