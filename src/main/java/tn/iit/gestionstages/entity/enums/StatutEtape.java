package tn.iit.gestionstages.entity.enums;

public enum StatutEtape {
    A_FAIRE("A faire"),
    EN_COURS("En cours"),
    SOUMISE("Soumise a validation"),
    VALIDEE("Validee"),
    REJETEE("Rejetee");

    private final String libelle;

    StatutEtape(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
