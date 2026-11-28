package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository repository;

    @InjectMocks
    private EmployeServiceImpl service;

    private static Employe employe(String nom, String prenom, RoleEmploye role) {
        Employe e = new Employe();
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setRole(role);
        return e;
    }

    @Test
    void check() {
        assertTrue(service.check(employe("Ben Ali", "Sami", RoleEmploye.AGENT), true));
        assertFalse(service.check(employe("", "Sami", RoleEmploye.AGENT), true));
        assertFalse(service.check(employe("Ben Ali", null, RoleEmploye.AGENT), true));
        assertFalse(service.check(employe("Ben Ali", "Sami", null), true));
    }

    @Test
    void createValide() {
        Employe e = employe("Ben Ali", "Sami", RoleEmploye.AGENT);
        when(repository.save(e)).thenReturn(e);
        assertSame(e, service.create(e));
    }

    @Test
    void createInvalide() {
        Employe e = employe("", "Sami", RoleEmploye.AGENT);
        assertThrows(IllegalArgumentException.class, () -> service.create(e));
    }

    @Test
    void updateCopieTousLesChamps() {
        Employe existant = employe("A", "B", RoleEmploye.AGENT);
        existant.setIdEmploye(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Agence agence = new Agence();
        Employe modif = employe("Trabelsi", "Rim", RoleEmploye.MANAGER);
        modif.setAgence(agence);
        Employe result = service.update(1L, modif);

        assertEquals("Trabelsi", result.getNom());
        assertEquals("Rim", result.getPrenom());
        assertEquals(RoleEmploye.MANAGER, result.getRole());
        assertSame(agence, result.getAgence());
    }

    @Test
    void findAllDelegue() {
        List<Employe> tous = List.of(employe("Ben Ali", "Sami", RoleEmploye.AGENT));
        when(repository.findAll()).thenReturn(tous);
        assertEquals(tous, service.findAll());
    }
}
