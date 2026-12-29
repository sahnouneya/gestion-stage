package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.entity.enums.StatutEtape;
import tn.iit.gestionstages.entity.enums.StatutReunion;
import tn.iit.gestionstages.entity.enums.StatutStage;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtapeStageRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.StatistiquesService;
import tn.iit.gestionstages.service.model.StatistiquesStages;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatistiquesServiceImpl implements StatistiquesService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeStageRepository etapeRepository;
    private final ReunionRepository reunionRepository;

    public StatistiquesServiceImpl(EtudiantRepository etudiantRepository,
                                   EnseignantRepository enseignantRepository,
                                   EntrepriseRepository entrepriseRepository,
                                   StageRepository stageRepository,
                                   EtapeStageRepository etapeRepository,
                                   ReunionRepository reunionRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
        this.reunionRepository = reunionRepository;
    }

    @Override
    public StatistiquesStages getStatistiques() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage s : StatutStage.values()) {
            parStatut.put(s, 0L);
        }
        for (Object[] ligne : stageRepository.compterParStatut()) {
            parStatut.put((StatutStage) ligne[0], (Long) ligne[1]);
        }

        return new StatistiquesStages(
                etudiantRepository.count(),
                enseignantRepository.count(),
                entrepriseRepository.count(),
                stageRepository.count(),
                etudiantRepository.countByEncadrantIsNull(),
                etudiantRepository.countSansStage(),
                Collections.unmodifiableMap(parStatut),
                versMap(stageRepository.compterParEntreprise()),
                versMap(etudiantRepository.compterParEncadrant()),
                tauxMoyenAvancement(),
                reunionRepository.countByStatut(StatutReunion.PLANIFIEE),
                etapeRepository.countByStatut(StatutEtape.SOUMISE)
        );
    }

    /** Moyenne, sur les stages ayant des etapes, du pourcentage d'etapes validees (arrondie a 0,1). */
    private double tauxMoyenAvancement() {
        List<Object[]> lignes = stageRepository.compterEtapesParStage(StatutEtape.VALIDEE);
        if (lignes.isEmpty()) {
            return 0.0;
        }
        double somme = 0;
        for (Object[] l : lignes) {
            long total = ((Number) l[1]).longValue();
            long validees = ((Number) l[2]).longValue();
            somme += validees * 100.0 / total;
        }
        return Math.round(somme / lignes.size() * 10) / 10.0;
    }

    private static Map<String, Long> versMap(List<Object[]> lignes) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] l : lignes) {
            map.put((String) l[0], ((Number) l[1]).longValue());
        }
        return Collections.unmodifiableMap(map);
    }
}
