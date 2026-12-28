package tn.iit.gestionstages.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.jsoup.safety.Safelist;
import org.springframework.validation.BindException;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.gestionstages.exception.BusinessException;

import java.beans.PropertyEditorSupport;
import java.net.URI;

@ControllerAdvice(assignableTypes = {AdminWebController.class, EnseignantWebController.class,
        EtudiantWebController.class, HomeController.class, FiliereWebController.class, DemandeWebController.class})
public class WebAdvice {

    /** Anti affectation de masse, et suppression du HTML dans les champs de formulaire. */
    @InitBinder
    public void proteger(WebDataBinder binder) {
        binder.setDisallowedFields("id", "*.id", "encadrant*", "stage", "stage.*", "auteur*",
                "statut", "reunion", "reunion.*", "dateCreation");
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String texte) {
                if (texte == null || texte.indexOf('<') < 0) {
                    setValue(texte);
                    return;
                }
                String propre = Jsoup.clean(texte, "", Safelist.none(),
                        new Document.OutputSettings().prettyPrint(false));
                setValue(Parser.unescapeEntities(propre, false));
            }
        });
    }

    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class,
            ConstraintViolationException.class, BindException.class})
    public String erreur(Exception ex, HttpServletRequest requete, RedirectAttributes flash) {
        flash.addFlashAttribute("erreur", ex instanceof BindException ? "Données invalides" : ex.getMessage());
        String referer = requete.getHeader("Referer");
        String chemin = referer == null ? "/" : URI.create(referer).getRawPath();
        return "redirect:" + (chemin.startsWith("//") ? "/" : chemin);
    }
}
