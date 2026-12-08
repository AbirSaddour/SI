package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository repository;

    @InjectMocks
    private ContratServiceImpl service;

    @Test
    void check() {
        Contrat c = new Contrat();
        c.setDateSignature(LocalDate.now(ZoneId.systemDefault()));
        c.setMontantTotal(new BigDecimal("500.00"));
        assertTrue(service.check(c, true));

        c.setMontantTotal(null);
        assertFalse(service.check(c, true));
    }

    @Test
    void findContratsAnneeEnCours() {
        Contrat c = new Contrat();
        c.setIdContrat(1L);
        c.setDateSignature(LocalDate.now(ZoneId.systemDefault()));
        c.setMontantTotal(new BigDecimal("450.00"));
        c.setValide(true);
        when(repository.findContratsAnneeEnCours()).thenReturn(List.of(c));

        List<Contrat> result = service.findContratsAnneeEnCours();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getIdContrat());
    }
}
