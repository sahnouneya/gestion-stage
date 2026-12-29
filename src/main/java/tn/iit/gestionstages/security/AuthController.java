package tn.iit.gestionstages.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.util.WebUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@RestController
public class AuthController {

    private final CompteService comptes;
    private final JwtEncoder encodeur;
    private final SessionService sessions;
    private final CsrfSigne csrf;

    @Value("${app.jwt.cookie-secure:true}")
    private boolean cookieSecure;

    public AuthController(CompteService comptes, JwtEncoder encodeur, SessionService sessions, CsrfSigne csrf) {
        this.comptes = comptes;
        this.encodeur = encodeur;
        this.sessions = sessions;
        this.csrf = csrf;
    }

    public record Connexion(@NotBlank String email, @NotBlank String motDePasse) {
    }

    public record Session(Long id, Role role, String nom) {
    }

    public record NouveauMotDePasse(@NotBlank @Size(min = 8, max = 72) String motDePasse) {
    }

    public record Changement(@NotBlank String ancien, @NotBlank @Size(min = 8, max = 72) String nouveau) {
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody Connexion c) {
        var identite = comptes.authentifier(c.email(), c.motDePasse());
        if (identite.isEmpty()) {
            return refus("Email ou mot de passe incorrect");
        }
        var emission = sessions.ouvrir(identite.get());
        return reponse(emission)
                .header(HttpHeaders.SET_COOKIE, cookie("XSRF-TOKEN", csrf.creer(emission.famille()),
                        "/", SessionService.DUREE_REFRESH, false))
                .body(session(emission));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest requete) {
        var ancien = WebUtils.getCookie(requete, "refresh");
        var emission = ancien == null ? null : sessions.renouveler(ancien.getValue()).orElse(null);
        if (emission == null) {
            return refus("Session expiree");
        }
        return reponse(emission).body(session(emission));
    }

    /** Le cookie refresh (Path=/auth/refresh) n'arrive pas ici : la famille est lue dans l'access token. */
    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        sessions.revoquer(jwt.getClaimAsString("fam"));
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE,
                        cookie("access", "", "/", Duration.ZERO, true),
                        cookie("refresh", "", "/auth/refresh", Duration.ZERO, true),
                        cookie("XSRF-TOKEN", "", "/", Duration.ZERO, false))
                .build();
    }

    @PostMapping("/auth/mot-de-passe")
    public ResponseEntity<Void> changer(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Changement c) {
        var identite = comptes.authentifier(jwt.getSubject(), c.ancien());
        if (identite.isEmpty() || !identite.get().id().equals(jwt.getClaim("uid"))
                || !identite.get().role().name().equals(jwt.getClaimAsString("role"))) {
            return ResponseEntity.badRequest().build();
        }
        comptes.definirMotDePasse(identite.get().role(), identite.get().id(), c.nouveau());
        sessions.revoquer(identite.get().role(), identite.get().id());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/comptes/{role}/{personneId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> definir(@PathVariable Role role, @PathVariable Long personneId,
                                        @Valid @RequestBody NouveauMotDePasse r) {
        comptes.definirMotDePasse(role, personneId, r.motDePasse());
        sessions.revoquer(role, personneId);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> refus(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("status", 401, "message", message));
    }

    private Session session(SessionService.Emission e) {
        return new Session(e.identite().id(), e.identite().role(), e.identite().nom());
    }

    /** Pose les cookies access (15 min) et refresh. */
    private ResponseEntity.BodyBuilder reponse(SessionService.Emission e) {
        var i = e.identite();
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(i.email())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(Duration.ofMinutes(15)))
                .claim("uid", i.id())
                .claim("role", i.role().name())
                .claim("fam", e.famille())
                .build();
        String access = encodeur.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,
                cookie("access", access, "/", Duration.ofMinutes(15), true),
                cookie("refresh", e.refresh(), "/auth/refresh", SessionService.DUREE_REFRESH, true));
    }

    private String cookie(String nom, String valeur, String chemin, Duration duree, boolean httpOnly) {
        return ResponseCookie.from(nom, valeur)
                .httpOnly(httpOnly)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path(chemin)
                .maxAge(duree)
                .build()
                .toString();
    }
}
