package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Couvre aussi le comportement commun de GenericServiceImpl. */
@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository repository;

    @InjectMocks
    private EquipementServiceImpl service;

    private static Equipement equipement(Long id, String libelle) {
        Equipement e = new Equipement();
        e.setIdEquipement(id);
        e.setLibelle(libelle);
        return e;
    }

    @Test
    void checkValideEtInvalide() {
        assertTrue(service.check(equipement(null, "GPS"), true));
        assertFalse(service.check(equipement(null, " "), true));
        assertFalse(service.check(null, true));
    }

    @Test
    void createSauvegarde() {
        Equipement e = equipement(null, "GPS");
        when(repository.save(e)).thenReturn(e);
        assertSame(e, service.create(e));
    }

    @Test
    void createRefuseIdNonVide() {
        Equipement e = equipement(1L, "GPS");
        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void createRefuseEntiteInvalide() {
        Equipement e = equipement(null, "");
        assertThrows(IllegalArgumentException.class, () -> service.create(e));
        verify(repository, never()).save(any());
    }

    @Test
    void findByIdTrouve() {
        Equipement e = equipement(1L, "GPS");
        when(repository.findById(1L)).thenReturn(Optional.of(e));
        assertSame(e, service.findById(1L));
    }

    @Test
    void findByIdIntrouvable() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(1L));
    }

    @Test
    void findAllDelegue() {
        List<Equipement> all = List.of(equipement(1L, "GPS"));
        when(repository.findAll()).thenReturn(all);
        assertEquals(all, service.findAll());
    }

    @Test
    void updateCopieLesChamps() {
        Equipement existant = equipement(1L, "GPS");
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Equipement result = service.update(1L, equipement(null, "Siège bébé"));

        assertEquals("Siège bébé", result.getLibelle());
    }

    @Test
    void updateRefuseEntiteInvalide() {
        when(repository.findById(1L)).thenReturn(Optional.of(equipement(1L, "GPS")));
        Equipement invalide = equipement(null, "");
        assertThrows(IllegalArgumentException.class, () -> service.update(1L, invalide));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteExistant() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteIntrouvable() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(1L));
        verify(repository, never()).deleteById(any());
    }
}
