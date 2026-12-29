package tn.iit.gestionstages.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@Transactional
public class SessionService {
    public static final Duration DUREE_REFRESH = Duration.ofDays(7);
    private final RefreshTokenRepository depot;
    private final SecureRandom alea = new SecureRandom();

    public SessionService(RefreshTokenRepository depot) {
        this.depot = depot;
    }

    public record Emission(String refresh, String famille, CompteService.Identite identite) {
    }

    public Emission ouvrir(CompteService.Identite i) {
        return emettre(i, UUID.randomUUID().toString(), Instant.now().plus(DUREE_REFRESH));
    }

    /** Aucune exception ici : la révocation de la famille doit être enregistrée. */
    public Optional<Emission> renouveler(String valeur) {
        RefreshToken t = depot.findByEmpreinte(empreinte(valeur)).orElse(null);
        if (t == null || t.getExpiration().isBefore(Instant.now())) {
            return Optional.empty();
        }
        if (depot.consommer(t.getId()) == 0) {
            depot.revoquerFamille(t.getFamille());
            return Optional.empty();
        }
        var i = new CompteService.Identite(t.getPersonneId(), t.getRole(), t.getEmail(), t.getNom());
        return Optional.of(emettre(i, t.getFamille(), t.getExpiration()));
    }

    public void revoquer(String famille) {
        depot.revoquerFamille(famille);
    }

    public void revoquer(Role role, Long personneId) {
        depot.revoquerPersonne(role, personneId);
    }

    private Emission emettre(CompteService.Identite i, String famille, Instant expiration) {
        byte[] octets = new byte[32];
        alea.nextBytes(octets);
        String valeur = famille + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        RefreshToken t = new RefreshToken();
        t.setEmpreinte(empreinte(valeur));
        t.setFamille(famille);
        t.setRole(i.role());
        t.setPersonneId(i.id());
        t.setEmail(i.email());
        t.setNom(i.nom());
        t.setExpiration(expiration);
        depot.save(t);
        return new Emission(valeur, famille, i);
    }

    private static String empreinte(String valeur) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(valeur.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
