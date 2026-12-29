package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Entreprise d'accueil des stagiaires.
 */
@Entity
@Table(name = "entreprises")
public class Entreprise extends BaseEntity {

    @NotBlank
    @Size(max = 150)
    @Column(name = "raison_sociale", nullable = false, unique = true, length = 150)
    private String raisonSociale;

    @Size(max = 100)
    @Column(name = "secteur_activite", length = 100)
    private String secteurActivite;

    @Size(max = 200)
    @Column(length = 200)
    private String adresse;

    @Size(max = 80)
    @Column(length = 80)
    private String ville;

    @Email
    @Size(max = 120)
    @Column(length = 120)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    @Size(max = 200)
    @Column(name = "site_web", length = 200)
    private String siteWeb;

    @OneToMany(mappedBy = "entreprise")
    private List<Stage> stages = new ArrayList<>();

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public void setRaisonSociale(String raisonSociale) {
        this.raisonSociale = raisonSociale;
    }

    public String getSecteurActivite() {
        return secteurActivite;
    }

    public void setSecteurActivite(String secteurActivite) {
        this.secteurActivite = secteurActivite;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSiteWeb() {
        return siteWeb;
    }

    public void setSiteWeb(String siteWeb) {
        this.siteWeb = siteWeb;
    }

    public List<Stage> getStages() {
        return stages;
    }

    public void setStages(List<Stage> stages) {
        this.stages = stages;
    }
}
