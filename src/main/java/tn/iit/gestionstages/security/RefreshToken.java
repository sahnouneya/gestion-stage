package tn.iit.gestionstages.security;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String empreinte;
    @Column(nullable = false, length = 36)
    private String famille;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    private Long personneId;
    private String email;
    private String nom;
    private Instant expiration;
    private boolean utilise;
    private boolean revoque;
}
