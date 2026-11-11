package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import org.springframework.data.domain.Sort;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@SpringBootTest
class AgenceRepositoryTest {

    // Étape 11 : annotation bean sur le mock
    @Repository
    interface AgenceRepositoryMock extends CrudRepository<Agence, Long> {
    }

    @TestConfiguration
    @EnableJpaRepositories(considerNestedRepositories = true)
    static class RepoConfig {
    }

    @Autowired
    AgenceRepositoryMock basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    // Étape 12
    @Autowired
    private IAgenceService agenceService;

    // Étape 13
    @Test
    public void createAgence() {
        Agence agence = new Agence();
        agence.setNom("Agence Sousse");
        agence.setVille("Sousse");
        agence.setAdresse("5 Avenue de la Corniche");
        agence.setTelephone("73000000");

        Agence saved = agenceService.create(agence);

        assertNotNull(saved);
        assertNotNull(saved.getIdAgence());
    }

    // ... le reste de ta classe reste identique :
    // addAgence, basicAddAgence, fullAddAgence, loadAgence,
    // basicLoadAgence, fullLoadAgence, loadSortedAgences, loadPagedAgences
}