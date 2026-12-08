package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.GlobalExceptionHandler;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AgenceControllerTest {

    @Mock
    private IAgenceService agenceService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AgenceMapper mapper = Mappers.getMapper(AgenceMapper.class);
        AgenceController controller = new AgenceController(agenceService, mapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findByNomRetourne200() throws Exception {
        Agence a = new Agence();
        a.setIdAgence(1L);
        a.setNom("Agence Tunis");
        a.setVille("Tunis");
        a.setAdresse("Rue de Marseille");
        when(agenceService.findByNom("Agence Tunis")).thenReturn(a);

        mockMvc.perform(get("/agences/nom/Agence Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Agence Tunis"));
    }

    @Test
    void findByNomIntrouvableRetourne404() throws Exception {
        when(agenceService.findByNom("Inconnue"))
                .thenThrow(new ResourceNotFoundException("Agence", "nom", "Inconnue"));

        mockMvc.perform(get("/agences/nom/Inconnue"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Agence introuvable avec nom = Inconnue"));
    }

    @Test
    void findByNomNonUniqueRetourne300() throws Exception {
        when(agenceService.findByNom("Agence Tunis"))
                .thenThrow(new MultipleChoicesException("Agence", "nom", "Agence Tunis"));

        mockMvc.perform(get("/agences/nom/Agence Tunis"))
                .andExpect(status().isMultipleChoices())
                .andExpect(jsonPath("$.status").value(300))
                .andExpect(jsonPath("$.error").value("Multiple Choices"));
    }

    @Test
    void findByAdresseContainingRetourne200() throws Exception {
        Agence a = new Agence();
        a.setIdAgence(1L);
        a.setNom("Agence Tunis");
        a.setAdresse("Avenue Habib Bourguiba");
        when(agenceService.findByAdresseContaining("Bourguiba")).thenReturn(List.of(a));

        mockMvc.perform(get("/agences/adresse").param("adresse", "Bourguiba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].adresse").value("Avenue Habib Bourguiba"));
    }

    @Test
    void getAgencesWithVehiculeCount() throws Exception {
        when(agenceService.getAgencesWithVehiculeCount())
                .thenReturn(List.of(new AgenceVehiculeCountDTO(1L, "Agence Tunis", 2L)));

        mockMvc.perform(get("/agences/vehicules-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomAgence").value("Agence Tunis"))
                .andExpect(jsonPath("$[0].nombreVehicules").value(2));
    }
}
