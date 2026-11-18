package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;

    @InjectMocks
    private BasicAgenceServiceImpl service;

    private static Agence agence(Long id) {
        Agence a = new Agence();
        a.setIdAgence(id);
        a.setNom("Agence Tunis");
        a.setVille("Tunis");
        a.setAdresse("Rue de Marseille");
        a.setTelephone("71000000");
        return a;
    }

    @Test
    void check() {
        assertTrue(service.check(agence(null), true));
        Agence sansVille = agence(null);
        sansVille.setVille("");
        assertFalse(service.check(sansVille, true));
        assertFalse(service.check(null, true));
    }

    @Test
    void create() {
        Agence a = agence(null);
        when(repository.save(a)).thenReturn(a);
        assertSame(a, service.create(a));
    }

    @Test
    void createRefuseIdOuInvalide() {
        Agence avecId = agence(1L);
        Agence invalide = agence(null);
        invalide.setNom(null);
        assertThrows(IllegalArgumentException.class, () -> service.create(avecId));
        assertThrows(IllegalArgumentException.class, () -> service.create(invalide));
        verify(repository, never()).save(any());
    }

    @Test
    void findById() {
        Agence a = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(a));
        assertSame(a, service.findById(1L));
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(2L));
    }

    @Test
    void findAll() {
        List<Agence> all = List.of(agence(1L));
        when(repository.findAll()).thenReturn(all);
        assertEquals(all, service.findAll());
    }

    @Test
    void update() {
        Agence existante = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);
        Agence modif = agence(null);
        modif.setNom("Agence Sousse");

        assertEquals("Agence Sousse", service.update(1L, modif).getNom());
    }

    @Test
    void deleteById() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);

        when(repository.existsById(2L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(2L));
    }

    @Test
    void hasVehicules() {
        Agence a = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(a));
        assertFalse(service.hasVehicules(1L));
        a.getVehicules().add(new Vehicule());
        assertTrue(service.hasVehicules(1L));
    }

    @Test
    void operationsNonImplementees() {
        Agence a = agence(1L);
        List<tn.esprit.autoloc.domain.Employe> employes = List.of();
        assertThrows(UnsupportedOperationException.class, () -> service.simuler(1L, 3, VehiculeOffre.STANDARD));
        assertThrows(UnsupportedOperationException.class, () -> service.ajouterEmployes(1L, employes));
        assertThrows(UnsupportedOperationException.class, () -> service.ajouterEmployes(a));
    }
}
