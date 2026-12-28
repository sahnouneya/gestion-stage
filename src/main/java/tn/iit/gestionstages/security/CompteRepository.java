package tn.iit.gestionstages.security;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompteRepository extends JpaRepository<Compte, Long> {
    Optional<Compte> findByRoleAndPersonneId(Role role, Long personneId);
}
