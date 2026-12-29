package tn.iit.gestionstages.entity.enums;

public enum TypeLivrable {
    CAHIER_DES_CHARGES("Cahier des charges"),
    RAPPORT("Rapport"),
    CODE_SOURCE("Code source"),
    PRESENTATION("Présentation"),
    AUTRE("Autre");

    private final String libelle;

    TypeLivrable(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
