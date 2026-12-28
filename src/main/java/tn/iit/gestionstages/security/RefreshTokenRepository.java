package tn.iit.gestionstages.security;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByEmpreinte(String empreinte);

    /** Atomique : renvoie 0 si le token a déjà été utilisé. */
    @Modifying
    @Query("update RefreshToken t set t.utilise = true where t.id = ?1 and t.utilise = false and t.revoque = false")
    int consommer(Long id);

    @Modifying
    @Query("update RefreshToken t set t.revoque = true where t.famille = ?1")
    void revoquerFamille(String famille);

    @Modifying
    @Query("update RefreshToken t set t.revoque = true where t.role = ?1 and t.personneId = ?2")
    void revoquerPersonne(Role role, Long personneId);
}
