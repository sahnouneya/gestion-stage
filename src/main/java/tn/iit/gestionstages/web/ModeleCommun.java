package tn.iit.gestionstages.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.WebUtils;

/** Jeton CSRF et rôle disponibles dans toutes les pages. */
@ControllerAdvice(basePackages = "tn.iit.gestionstages.web")
public class ModeleCommun {

    private final tn.iit.gestionstages.service.FiliereService filieres;

    public ModeleCommun(tn.iit.gestionstages.service.FiliereService filieres) {
        this.filieres = filieres;
    }

    @ModelAttribute("filieres")
    public java.util.List<tn.iit.gestionstages.entity.Filiere> filieres() {
        return filieres.findAll();
    }

    @ModelAttribute("csrf")
    public String csrf(HttpServletRequest requete) {
        var cookie = WebUtils.getCookie(requete, "XSRF-TOKEN");
        return cookie == null ? "" : cookie.getValue();
    }

    @ModelAttribute("role")
    public String role(HttpServletRequest requete) {
        for (String r : new String[]{"ADMIN", "ENSEIGNANT", "ETUDIANT"}) {
            if (requete.isUserInRole(r)) {
                return r;
            }
        }
        return null;
    }
}
