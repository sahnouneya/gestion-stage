package tn.iit.gestionstages.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.util.UriUtils;
import org.springframework.web.util.WebUtils;

import java.nio.charset.StandardCharsets;

/** Pages Thymeleaf : mêmes cookies JWT, même CSRF signé, CSP stricte. */
@Configuration
public class SecurityWeb {

    @Bean
    @Order(1)
    SecurityFilterChain pages(HttpSecurity http, JwtDecoder decodeur,
                              JwtAuthenticationConverter convertisseur, CsrfSigne csrfSigne) throws Exception {
        AuthenticationEntryPoint versRefresh = (req, rep, erreur) -> {
            String retour = req.getMethod().equals("GET") ? req.getRequestURI() : "/";
            rep.sendRedirect("/auth/refresh/web?retour=" + UriUtils.encode(retour, StandardCharsets.UTF_8));
        };
        JwtAuthenticationProvider fournisseur = new JwtAuthenticationProvider(decodeur);
        fournisseur.setJwtAuthenticationConverter(convertisseur);
        BearerTokenAuthenticationFilter filtreJwt =
                new BearerTokenAuthenticationFilter(new ProviderManager(fournisseur));
        filtreJwt.setBearerTokenResolver(SecurityWeb::lireCookie);
        filtreJwt.setAuthenticationEntryPoint(versRefresh);

        return http
                .securityMatcher(req -> {
                    String p = req.getRequestURI();
                    return p.equals("/auth/refresh/web") || !(p.startsWith("/api/")
                            || p.startsWith("/auth/") || p.startsWith("/h2-console"));
                })
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h
                        .contentSecurityPolicy(c -> c.policyDirectives("default-src 'self'; object-src 'none'; "
                                + "base-uri 'self'; form-action 'self'; frame-ancestors 'none'"))
                        .referrerPolicy(r -> r.policy(ReferrerPolicy.SAME_ORIGIN)))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/connexion", "/auth/refresh/web", "/web.css", "/confirm.js",
                                "/logo-iit.png", "/error", "/actuator/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(versRefresh))
                .addFilterBefore(filtreJwt, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(csrfSigne.filtre(), BearerTokenAuthenticationFilter.class)
                .build();
    }

    private static String lireCookie(HttpServletRequest req) {
        String p = req.getRequestURI();
        if (p.equals("/connexion") || p.equals("/auth/refresh/web")) {
            return null;
        }
        Cookie cookie = WebUtils.getCookie(req, "access");
        return cookie == null ? null : cookie.getValue();
    }
}
