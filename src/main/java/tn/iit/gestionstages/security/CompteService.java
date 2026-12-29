package tn.iit.gestionstages.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.Personne;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AdministrateurRepository;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;

import java.util.Optional;

@Service
@Transactional
public class CompteService {

    private final CompteRepository comptes;
    private final AdministrateurRepository administrateurs;
    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;
    private final PasswordEncoder encodeur;

    public CompteService(CompteRepository comptes,
                         AdministrateurRepository administrateurs,
                         EnseignantRepository enseignants,
                         EtudiantRepository etudiants,
                         PasswordEncoder encodeur) {
        this.comptes = comptes;
        this.administrateurs = administrateurs;
        this.enseignants = enseignants;
        this.etudiants = etudiants;
        this.encodeur = encodeur;
    }

    public record Identite(Long id, Role role, String email, String nom) {
    }

    /** L'email n'est unique que par type d'acteur : on essaie chaque rôle. */
    @Transactional(readOnly = true)
    public Optional<Identite> authentifier(String email, String motDePasse) {
        for (Role role : Role.values()) {
            Optional<? extends Personne> personne = switch (role) {
                case ADMIN -> administrateurs.findByEmailIgnoreCase(email);
                case ENSEIGNANT -> enseignants.findByEmailIgnoreCase(email);
                case ETUDIANT -> etudiants.findByEmailIgnoreCase(email);
            };
            if (personne.isEmpty()) {
                continue;
            }
            Personne p = personne.get();
            boolean valide = comptes.findByRoleAndPersonneId(role, p.getId())
                    .map(c -> encodeur.matches(motDePasse, c.getMotDePasse()))
                    .orElse(false);
            if (valide) {
                return Optional.of(new Identite(p.getId(), role, p.getEmail(), p.getNomComplet()));
            }
        }
        return Optional.empty();
    }

    public void definirMotDePasse(Role role, Long personneId, String motDePasse) {
        boolean existe = switch (role) {
            case ADMIN -> administrateurs.existsById(personneId);
            case ENSEIGNANT -> enseignants.existsById(personneId);
            case ETUDIANT -> etudiants.existsById(personneId);
        };
        if (!existe) {
            throw new ResourceNotFoundException("Personne introuvable : " + personneId);
        }
        Compte compte = comptes.findByRoleAndPersonneId(role, personneId).orElseGet(Compte::new);
        compte.setRole(role);
        compte.setPersonneId(personneId);
        compte.setMotDePasse(encodeur.encode(motDePasse));
        comptes.save(compte);
    }

    /** Comptes de démonstration : ne remplace jamais un mot de passe existant. */
    public void creerComptesManquants(String motDePasse) {
        administrateurs.findAll().forEach(p -> creerSiAbsent(Role.ADMIN, p.getId(), motDePasse));
        enseignants.findAll().forEach(p -> creerSiAbsent(Role.ENSEIGNANT, p.getId(), motDePasse));
        etudiants.findAll().forEach(p -> creerSiAbsent(Role.ETUDIANT, p.getId(), motDePasse));
    }

    private void creerSiAbsent(Role role, Long id, String motDePasse) {
        if (comptes.findByRoleAndPersonneId(role, id).isEmpty()) {
            definirMotDePasse(role, id, motDePasse);
        }
    }
}
