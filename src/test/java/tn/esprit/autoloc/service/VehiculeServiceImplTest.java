package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.OffreLongueDuree;
import tn.esprit.autoloc.calcul.OffreStandard;
import tn.esprit.autoloc.calcul.OffreWeekend;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository repository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IEquipementRepository equipementRepository;

    private VehiculeServiceImpl service;

    @BeforeEach
    void setUp() {
        // Mêmes noms de beans que les @Component des stratégies
        service = new VehiculeServiceImpl(repository,
                Map.of("standard", new OffreStandard(),
                        "weekend", new OffreWeekend(),
                        "longueDuree", new OffreLongueDuree()),
                agenceRepository, equipementRepository);
    }

    private static Vehicule vehicule(Long id, String tarif) {
        Vehicule v = new Vehicule();
        v.setIdVehicule(id);
        v.setImmatriculation("123TU4567");
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setStatut(StatutVehicule.DISPONIBLE);
        return v;
    }

    @Test
    void check() {
        assertTrue(service.check(vehicule(null, "100"), true));
        Vehicule sansStatut = vehicule(null, "100");
        sansStatut.setStatut(null);
        assertFalse(service.check(sansStatut, true));
        Vehicule sansTarif = vehicule(null, "100");
        sansTarif.setTarifJournalier(null);
        assertFalse(service.check(sansTarif, true));
    }

    @Test
    void calculTarifSelonOffre() {
        when(repository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "100")));
        assertEquals(500.0, service.calculTarif(1L, 5, VehiculeOffre.STANDARD), 0.001);
        assertEquals(400.0, service.calculTarif(1L, 5, VehiculeOffre.WEEKEND), 0.001);
        assertEquals(375.0, service.calculTarif(1L, 5, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void calculTarifLongueDureeRemiseAuDela2000() {
        when(repository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "100")));
        // 100 * 0.75 * 30 = 2250 > 2000 => * 0.95
        assertEquals(2137.5, service.calculTarif(1L, 30, VehiculeOffre.LONGUE_DUREE), 0.001);
    }

    @Test
    void calculTarifSansStrategie() {
        service = new VehiculeServiceImpl(repository, Map.of(), agenceRepository, equipementRepository);
        when(repository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "100")));
        assertThrows(IllegalArgumentException.class, () -> service.calculTarif(1L, 2, VehiculeOffre.STANDARD));
    }

    @Test
    void desaffecter() {
        Vehicule v = vehicule(1L, "100");
        v.setAgence(new Agence());
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        service.desaffecter(1L);
        assertNull(v.getAgence());
    }

    @Test
    void affecterAgence() {
        Vehicule v = vehicule(1L, "100");
        Agence a = new Agence();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(a));
        service.affecterAgence(1L, 2L);
        assertSame(a, v.getAgence());
    }

    @Test
    void affecterAgenceIntrouvable() {
        when(repository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "100")));
        when(agenceRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.affecterAgence(1L, 2L));
    }

    @Test
    void affecterEquipementDesDeuxCotes() {
        Vehicule v = vehicule(1L, "100");
        Equipement e = new Equipement();
        when(repository.findById(1L)).thenReturn(Optional.of(v));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(e));

        service.affecterEquipement(1L, 3L);

        assertTrue(v.getEquipements().contains(e));
        assertTrue(e.getVehicules().contains(v));
    }

    @Test
    void findByTarifJournalierMin() {
        Vehicule v1 = vehicule(1L, "150");
        Vehicule v2 = vehicule(2L, "100");
        BigDecimal min = new BigDecimal("100");
        when(repository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(min))
                .thenReturn(List.of(v1, v2));

        List<Vehicule> result = service.findByTarifJournalierMin(min);

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("150"), result.get(0).getTarifJournalier());
        assertEquals(new BigDecimal("100"), result.get(1).getTarifJournalier());
    }

    @Test
    void findByImmatriculationTrouve() {
        Vehicule v = vehicule(1L, "100");
        when(repository.findByImmatriculationJpql("123TU4567")).thenReturn(Optional.of(v));

        Vehicule result = service.findByImmatriculation("123TU4567");

        assertEquals("123TU4567", result.getImmatriculation());
    }

    @Test
    void findByImmatriculationIntrouvable() {
        when(repository.findByImmatriculationJpql("INCONNUE")).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findByImmatriculation("INCONNUE")
        );
        assertTrue(ex.getMessage().contains("immatriculation = INCONNUE"));
    }

    @Test
    void findByAgenceEffectifMin() {
        Vehicule v = vehicule(1L, "100");
        when(repository.findByAgenceEffectifGreaterThanEqual(5)).thenReturn(List.of(v));

        List<Vehicule> result = service.findByAgenceEffectifMin(5);

        assertEquals(1, result.size());
    }

    @Test
    void findAllMarques() {
        when(repository.findAllMarques()).thenReturn(List.of("Peugeot", "Renault"));

        List<String> marques = service.findAllMarques();

        assertEquals(List.of("Peugeot", "Renault"), marques);
    }

    @Test
    void findByTarifSuperieurMoyenne() {
        Vehicule v = vehicule(1L, "200");
        when(repository.findByTarifSuperieurMoyenne()).thenReturn(List.of(v));

        List<Vehicule> result = service.findByTarifSuperieurMoyenne();

        assertEquals(1, result.size());
        assertEquals(new BigDecimal("200"), result.get(0).getTarifJournalier());
    }

    @Test
    void createDefaultVehicule() {
        when(repository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicule created = service.createDefaultVehicule();

        assertNotNull(created.getImmatriculation());
        assertTrue(created.getImmatriculation().startsWith("DEF-"));
        assertTrue(created.getImmatriculation().length() <= 20);
        assertEquals("Renault", created.getMarque());
        assertEquals("Clio", created.getModele());
        assertEquals(CategorieVehicule.CITADINE, created.getCategorie());
        assertEquals(StatutVehicule.DISPONIBLE, created.getStatut());
    }
}
