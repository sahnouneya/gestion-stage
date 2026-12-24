package tn.iit.gestionstages.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static tn.iit.gestionstages.TestData.enseignant;
import static tn.iit.gestionstages.TestData.entreprise;
import static tn.iit.gestionstages.TestData.etudiant;
import static tn.iit.gestionstages.TestData.stage;

@DataJpaTest
class EtudiantRepositoryTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private EtudiantRepository etudiantRepository;

    @Test
    void sauvegardeEtAuditAutomatique() {
        Etudiant saved = etudiantRepository.saveAndFlush(etudiant("ET1"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDateCreation()).isNotNull();
        assertThat(etudiantRepository.findByMatricule("ET1")).isPresent();
        assertThat(etudiantRepository.existsByEmailIgnoreCase("ET1@IIT.TN")).isTrue();
    }

    @Test
    void matriculeUnique() {
        etudiantRepository.saveAndFlush(etudiant("ET1"));
        Etudiant doublon = etudiant("ET1");
        doublon.setEmail("autre@iit.tn");

        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void validationBeanAvantPersistance() {
        Etudiant invalide = etudiant("ET1");
        invalide.setEmail("pas-un-email");

        assertThatThrownBy(() -> etudiantRepository.saveAndFlush(invalide))
                .isInstanceOf(jakarta.validation.ConstraintViolationException.class);
    }

    @Test
    void affectationEncadrantEtRequetes() {
        Enseignant ens = em.persist(enseignant("A"));
        Etudiant e1 = etudiant("ET1");
        e1.setEncadrant(ens);
        Etudiant e2 = etudiant("ET2");
        e2.setEncadrant(ens);
        em.persist(e1);
        em.persist(e2);
        em.persist(etudiant("ET3"));
        em.flush();

        assertThat(etudiantRepository.findByEncadrantIdOrderByNomAscPrenomAsc(ens.getId()))
                .extracting(Etudiant::getMatricule).containsExactly("ET1", "ET2");
        assertThat(etudiantRepository.findByEncadrantIsNullOrderByNomAscPrenomAsc())
                .extracting(Etudiant::getMatricule).containsExactly("ET3");
        assertThat(etudiantRepository.countByEncadrantIsNull()).isEqualTo(1);
        assertThat(etudiantRepository.existsByEncadrantId(ens.getId())).isTrue();

        List<Object[]> parEncadrant = etudiantRepository.compterParEncadrant();
        assertThat(parEncadrant).hasSize(1);
        assertThat(parEncadrant.get(0)[0]).isEqualTo("Prof EnsA");
        assertThat(parEncadrant.get(0)[1]).isEqualTo(2L);
    }

    @Test
    void rechercheEtEtudiantsSansStage() {
        Entreprise ent = em.persist(entreprise("Ent"));
        Etudiant avecStage = em.persist(etudiant("ET1"));
        Etudiant sansStage = em.persist(etudiant("ET2"));
        em.persist(stage(avecStage, ent));
        em.flush();

        assertThat(etudiantRepository.rechercher("et2")).containsExactly(sansStage);
        assertThat(etudiantRepository.findSansStage()).containsExactly(sansStage);
        assertThat(etudiantRepository.countSansStage()).isEqualTo(1);
    }
}
