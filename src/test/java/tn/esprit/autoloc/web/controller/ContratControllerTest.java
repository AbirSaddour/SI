package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.GlobalExceptionHandler;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ContratControllerTest {

    @Mock
    private IContratService contratService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ContratMapper mapper = Mappers.getMapper(ContratMapper.class);
        ContratController controller = new ContratController(contratService, mapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findContratsAnneeEnCours() throws Exception {
        Contrat c = new Contrat();
        c.setIdContrat(1L);
        c.setDateSignature(LocalDate.now(ZoneId.systemDefault()));
        c.setMontantTotal(new BigDecimal("450.00"));
        c.setValide(true);
        when(contratService.findContratsAnneeEnCours()).thenReturn(List.of(c));

        mockMvc.perform(get("/contrats/annee-en-cours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idContrat").value(1));
    }
}
