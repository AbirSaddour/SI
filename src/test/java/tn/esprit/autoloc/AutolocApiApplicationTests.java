package tn.esprit.autoloc;

import org.junit.jupiter.api.Disabled;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Tests des anciens ateliers — désactivés (nécessitent la base MariaDB).
 * Tous les cas de test ont été migrés dans les tests unitaires Mockito
 * du package tn.esprit.autoloc.service.
 */
@Disabled("Tests des anciens ateliers (nécessitent la base MariaDB)")
@SpringBootTest
class AgenceRepositoryTest {

    // Étape 11 : annotation bean sur le mock
    @Repository
    interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
        // mock repo pour les tests d'intégration (désactivés)
    }

    @TestConfiguration
    @EnableJpaRepositories(considerNestedRepositories = true)
    static class RepoConfig {
        // configuration de test (désactivée)
    }

    @Autowired
    AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    @Autowired
    private IAgenceService agenceService;

    // Tests migrés vers tn.esprit.autoloc.service.AgenceServiceImplTest
}