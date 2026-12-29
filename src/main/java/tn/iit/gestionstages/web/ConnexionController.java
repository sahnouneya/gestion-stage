package tn.iit.gestionstages.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.security.AuthController;
import tn.iit.gestionstages.security.CompteService;
import tn.iit.gestionstages.security.Role;
import tn.iit.gestionstages.security.SessionService;

/** Réutilise AuthController : une seule logique de session pour Angular et Thymeleaf. */
@Controller
public class ConnexionController {

    private final AuthController auth;
    private final CompteService comptes;
    private final SessionService sessions;

    public ConnexionController(AuthController auth, CompteService comptes, SessionService sessions) {
        this.auth = auth;
        this.comptes = comptes;
        this.sessions = sessions;
    }

    @GetMapping("/connexion")
    public String formulaire() {
        return "connexion";
    }

    @PostMapping("/connexion")
    public String connecter(@RequestParam String email, @RequestParam String motDePasse,
                            @RequestHeader(value = "Sec-Fetch-Site", required = false) String origine,
                            HttpServletResponse reponse, RedirectAttributes flash) {
        ResponseEntity<?> r = "cross-site".equals(origine) ? null
                : auth.login(new AuthController.Connexion(email, motDePasse));
        if (r != null && r.getBody() instanceof AuthController.Session s) {
            poser(r, reponse);
            return "redirect:/" + s.role().name().toLowerCase() + "/dashboard";
        }
        flash.addFlashAttribute("erreur", "Email ou mot de passe incorrect");
        return "redirect:/connexion";
    }

    @GetMapping("/auth/refresh/web")
    public String renouveler(@RequestParam(defaultValue = "/") String retour,
                             HttpServletRequest requete, HttpServletResponse reponse) {
        ResponseEntity<?> r = auth.refresh(requete);
        if (!r.getStatusCode().is2xxSuccessful()) {
            return "redirect:/connexion";
        }
        poser(r, reponse);
        boolean interne = retour.startsWith("/") && !retour.startsWith("//") && !retour.contains("\\");
        return "redirect:" + (interne ? retour : "/");
    }

    @PostMapping("/deconnexion")
    public String deconnecter(@AuthenticationPrincipal Jwt jwt, HttpServletResponse reponse) {
        poser(auth.logout(jwt), reponse);
        return "redirect:/connexion";
    }

    @GetMapping("/admin/comptes")
    public String comptes() {
        return "admin/comptes";
    }

    @PostMapping("/admin/comptes")
    public String definir(@RequestParam Role role, @RequestParam Long personneId,
                          @RequestParam String motDePasse, RedirectAttributes flash) {
        if (motDePasse.length() < 8 || motDePasse.length() > 72) {
            flash.addFlashAttribute("erreur", "Le mot de passe doit contenir de 8 à 72 caractères");
        } else {
            try {
                comptes.definirMotDePasse(role, personneId, motDePasse);
                sessions.revoquer(role, personneId);
                flash.addFlashAttribute("succes", "Mot de passe enregistré");
            } catch (ResourceNotFoundException e) {
                flash.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return "redirect:/admin/comptes";
    }

    private void poser(ResponseEntity<?> source, HttpServletResponse reponse) {
        source.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE)
                .forEach(c -> reponse.addHeader(HttpHeaders.SET_COOKIE, c));
    }
}
