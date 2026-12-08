package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.GlobalExceptionHandler;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class VehiculeControllerTest {

    @Mock
    private IVehiculeService vehiculeService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        VehiculeMapper mapper = Mappers.getMapper(VehiculeMapper.class);
        VehiculeController controller = new VehiculeController(vehiculeService, mapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static Vehicule vehicule(Long id, String immat, String tarif) {
        Vehicule v = new Vehicule();
        v.setIdVehicule(id);
        v.setImmatriculation(immat);
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal(tarif));
        v.setStatut(StatutVehicule.DISPONIBLE);
        return v;
    }

    @Test
    void findByTarifJournalierMin() throws Exception {
        when(vehiculeService.findByTarifJournalierMin(new BigDecimal("100")))
                .thenReturn(List.of(vehicule(1L, "123TU4567", "150")));

        mockMvc.perform(get("/vehicules/tarif-min").param("tarif", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier").value(150));
    }

    @Test
    void findByImmatriculationTrouve() throws Exception {
        when(vehiculeService.findByImmatriculation("123TU4567"))
                .thenReturn(vehicule(1L, "123TU4567", "100"));

        mockMvc.perform(get("/vehicules/immatriculation/123TU4567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value("123TU4567"));
    }

    @Test
    void findByImmatriculationIntrouvable() throws Exception {
        when(vehiculeService.findByImmatriculation("INCONNUE"))
                .thenThrow(new ResourceNotFoundException("Vehicule", "immatriculation", "INCONNUE"));

        mockMvc.perform(get("/vehicules/immatriculation/INCONNUE"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByAgenceEffectifMin() throws Exception {
        when(vehiculeService.findByAgenceEffectifMin(5))
                .thenReturn(List.of(vehicule(1L, "123TU4567", "100")));

        mockMvc.perform(get("/vehicules/agence-effectif").param("effectif", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].immatriculation").value("123TU4567"));
    }

    @Test
    void findAllMarques() throws Exception {
        when(vehiculeService.findAllMarques()).thenReturn(List.of("Peugeot", "Renault"));

        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Peugeot"))
                .andExpect(jsonPath("$[1]").value("Renault"));
    }

    @Test
    void findByTarifSuperieurMoyenne() throws Exception {
        when(vehiculeService.findByTarifSuperieurMoyenne())
                .thenReturn(List.of(vehicule(1L, "123TU4567", "200")));

        mockMvc.perform(get("/vehicules/tarif-superieur-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tarifJournalier").value(200));
    }

    @Test
    void createDefaultVehicule() throws Exception {
        when(vehiculeService.createDefaultVehicule())
                .thenReturn(vehicule(1L, "DEF-20261208-191500", "80.00"));

        mockMvc.perform(post("/vehicules/default"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.immatriculation").value("DEF-20261208-191500"));
    }
}
