package tn.iit.gestionstages.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** S'exécute après DataInitializer. */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class ComptesDemo {

    private final CompteService comptes;

    @Value("${app.security.demo-password}")
    private String motDePasse;

    @EventListener(ApplicationReadyEvent.class)
    public void creer() {
        comptes.creerComptesManquants(motDePasse);
    }
}
