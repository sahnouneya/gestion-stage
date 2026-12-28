package tn.iit.gestionstages;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.iit.gestionstages.service.StatistiquesService;

import static org.assertj.core.api.Assertions.assertThat;

/** Demarre le contexte avec le profil par defaut et le seed active : verifie le jeu de donnees de demonstration. */
@SpringBootTest(properties = "app.seed.enabled=true")
class GestionStagesApplicationTests {

    @Autowired
    private StatistiquesService statistiquesService;

    @Test
    void contexteEtDonneesDeDemo() {
        var stats = statistiquesService.getStatistiques();
        assertThat(stats.nombreEtudiants()).isEqualTo(4);
        assertThat(stats.nombreStages()).isEqualTo(3);
        assertThat(stats.etudiantsSansStage()).isEqualTo(1);
    }
}
