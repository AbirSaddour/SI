package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository repository;

    @InjectMocks
    private PaiementServiceImpl service;

    @Test
    void check() {
        assertTrue(service.check(new Paiement(), true));
        assertFalse(service.check(null, true));
    }

    @Test
    void createSauvegarde() {
        Paiement p = new Paiement();
        when(repository.save(p)).thenReturn(p);
        assertSame(p, service.create(p));
    }

    @Test
    void updateNeModifieRien() {
        Paiement existant = new Paiement();
        existant.setIdPaiement(1L);
        existant.setMontant(new BigDecimal("100.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Paiement modif = new Paiement();
        modif.setMontant(new BigDecimal("999.00"));

        assertEquals(new BigDecimal("100.00"), service.update(1L, modif).getMontant());
    }

    @Test
    void deleteInterdit() {
        assertThrows(UnsupportedOperationException.class, () -> service.deleteById(1L));
        verify(repository, never()).deleteById(any());
    }
}
