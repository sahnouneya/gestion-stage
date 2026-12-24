package tn.iit.gestionstages.entity.enums;

public enum TypeObservation {
    OBSERVATION("Observation"),
    RECOMMANDATION("Recommandation");

    private final String libelle;

    TypeObservation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
