package tn.iit.gestionstages.entity.enums;

public enum StatutEtape {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    SOUMISE("Soumise à validation"),
    VALIDEE("Validée"),
    REJETEE("Rejetée");

    private final String libelle;

    StatutEtape(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
