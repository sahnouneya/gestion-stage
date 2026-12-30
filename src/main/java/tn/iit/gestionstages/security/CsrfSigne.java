package tn.iit.gestionstages.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

/** Double submit cookie signé : HMAC lié à la famille de session. */
@Component
public class CsrfSigne {
    private final byte[] cle;
    private final JwtDecoder decodeur;

    public CsrfSigne(@Value("${app.csrf.secret}") String secret, JwtDecoder decodeur) {
        if (secret.length() < 32) {
            throw new IllegalStateException("CSRF_SECRET : 32 caracteres minimum");
        }
        this.cle = secret.getBytes(StandardCharsets.UTF_8);
        this.decodeur = decodeur;
    }

    public String creer(String famille) {
        String alea = UUID.randomUUID().toString();
        return alea + "." + signer(famille + "|" + alea);
    }

    /** Déclaré sans @Component pour n'agir que dans la chaîne de sécurité. */
    public OncePerRequestFilter filtre() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse rep, FilterChain suite)
                    throws ServletException, IOException {
                boolean lecture = req.getMethod().matches("GET|HEAD|OPTIONS");
                // connexion : une ancienne session ne doit pas empecher de se reconnecter
                boolean connexion = req.getRequestURI().endsWith("/auth/login")
                        || req.getRequestURI().equals("/connexion");
                if (lecture || connexion || valide(req)) {
                    suite.doFilter(req, rep);
                } else {
                    rep.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton CSRF invalide");
                }
            }
        };
    }

    private boolean valide(HttpServletRequest req) {
        Cookie cookie = WebUtils.getCookie(req, "XSRF-TOKEN");
        String entete = req.getHeader("X-XSRF-TOKEN");
        if (entete == null) {
            entete = req.getParameter("_csrf"); // formulaires Thymeleaf
        }
        String famille = famille(req);
        if (famille == null) {
            return true; // aucune session valide : l'authentification répondra 401
        }
        if (cookie == null || entete == null || !egal(cookie.getValue(), entete)) {
            return false;
        }
        String[] parties = entete.split("\\.", 2);
        return parties.length == 2 && egal(signer(famille + "|" + parties[0]), parties[1]);
    }

    private String famille(HttpServletRequest req) {
        Cookie refresh = WebUtils.getCookie(req, "refresh");
        if (refresh != null) {
            return refresh.getValue().split("\\.", 2)[0];
        }
        Cookie access = WebUtils.getCookie(req, "access");
        try {
            return access == null ? null : decodeur.decode(access.getValue()).getClaimAsString("fam");
        } catch (JwtException e) {
            return null;
        }
    }

    private String signer(String texte) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(cle, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(texte.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean egal(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
