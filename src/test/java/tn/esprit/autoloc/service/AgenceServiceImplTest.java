package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository repository;
    @Mock
    private IVehiculeService vehiculeService;
    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl service;

    private static Agence agence(Long id) {
        Agence a = new Agence();
        a.setIdAgence(id);
        a.setNom("Agence Tunis");
        a.setVille("Tunis");
        a.setAdresse("Rue de Marseille");
        a.setTelephone("71000000");
        return a;
    }

    private static Employe employe(String nom) {
        Employe e = new Employe();
        e.setNom(nom);
        e.setPrenom("Prenom");
        e.setRole(RoleEmploye.AGENT);
        return e;
    }

    @Test
    void check() {
        assertTrue(service.check(agence(null), true));
        Agence sansAdresse = agence(null);
        sansAdresse.setAdresse(" ");
        assertFalse(service.check(sansAdresse, true));
    }

    @Test
    void updateCopieLesChamps() {
        Agence existante = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        when(repository.save(existante)).thenReturn(existante);
        Agence modif = agence(null);
        modif.setVille("Sousse");
        modif.setTelephone("73000000");

        Agence result = service.update(1L, modif);

        assertEquals("Sousse", result.getVille());
        assertEquals("73000000", result.getTelephone());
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
    void simulerSommeLesTarifs() {
        Agence a = agence(1L);
        Vehicule v1 = new Vehicule();
        v1.setIdVehicule(10L);
        Vehicule v2 = new Vehicule();
        v2.setIdVehicule(11L);
        a.getVehicules().addAll(List.of(v1, v2));
        when(repository.findById(1L)).thenReturn(Optional.of(a));
        when(vehiculeService.calculTarif(10L, 3, VehiculeOffre.WEEKEND)).thenReturn(100.0);
        when(vehiculeService.calculTarif(11L, 3, VehiculeOffre.WEEKEND)).thenReturn(50.5);

        String rapport = service.simuler(1L, 3, VehiculeOffre.WEEKEND);

        assertTrue(rapport.contains("Agence Tunis"));
        assertTrue(rapport.matches("(?s).*Total {2}: 150[.,]50 TND.*"), rapport);
        assertTrue(rapport.contains("Offre : WEEKEND"));
    }

    @Test
    void ajouterEmployesParId() {
        Agence a = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(a));
        List<Employe> employes = List.of(employe("A"), employe("B"));

        Agence result = service.ajouterEmployes(1L, employes);

        assertEquals(2, result.getEffectif());
        assertEquals(2, result.getEmployes().size());
        employes.forEach(e -> assertSame(a, e.getAgence()));
        verify(employeService, times(2)).create(any());
    }

    @Test
    void ajouterEmployesPropageErreurEmployeInvalide() {
        when(repository.findById(1L)).thenReturn(Optional.of(agence(1L)));
        when(employeService.create(any())).thenReturn(null)
                .thenThrow(new IllegalArgumentException("Employe invalide"));
        List<Employe> employes = List.of(employe("A"), employe(""));

        assertThrows(IllegalArgumentException.class, () -> service.ajouterEmployes(1L, employes));
    }

    @Test
    void ajouterEmployesListeNulle() {
        Agence a = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(a));
        assertNull(service.ajouterEmployes(1L, null).getEffectif());
        verifyNoInteractions(employeService);
    }

    @Test
    void ajouterEmployesStructureImbriquee() {
        Agence existante = agence(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existante));
        Agence entree = new Agence();
        entree.setIdAgence(1L);
        entree.setNom("Nouveau nom");
        entree.setEmployes(List.of(employe("A")));

        Agence result = service.ajouterEmployes(entree);

        assertEquals("Nouveau nom", result.getNom());
        assertEquals("Tunis", result.getVille(), "Les champs vides ne doivent pas écraser l'existant");
        assertEquals(1, result.getEffectif());
        verify(employeService).create(any());
    }

    @Test
    void ajouterEmployesStructureImbriqueeSansId() {
        Agence sansId = new Agence();
        assertThrows(IllegalArgumentException.class, () -> service.ajouterEmployes(sansId));
    }

    @Test
    void findByNomTrouvee() {
        Agence a = agence(1L);
        when(repository.findByNom("Agence Tunis")).thenReturn(List.of(a));

        Agence result = service.findByNom("Agence Tunis");

        assertEquals("Agence Tunis", result.getNom());
    }

    @Test
    void findByNomIntrouvable() {
        when(repository.findByNom("Inconnue")).thenReturn(List.of());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findByNom("Inconnue")
        );
        assertTrue(ex.getMessage().contains("nom = Inconnue"));
    }

    @Test
    void findByNomMultipleChoices() {
        when(repository.findByNom("Agence Tunis")).thenReturn(List.of(agence(1L), agence(2L)));

        assertThrows(MultipleChoicesException.class, () -> service.findByNom("Agence Tunis"));
    }

    @Test
    void findByAdresseContaining() {
        Agence a = agence(1L);
        when(repository.findByAdresseContainingIgnoreCase("Marseille")).thenReturn(List.of(a));

        List<Agence> results = service.findByAdresseContaining("Marseille");

        assertEquals(1, results.size());
        assertEquals("Rue de Marseille", results.get(0).getAdresse());
    }

    @Test
    void getAgencesWithVehiculeCount() {
        List<AgenceVehiculeCountDTO> expected = List.of(
                new AgenceVehiculeCountDTO(1L, "Agence Tunis", 3L, 5, 2L),
                new AgenceVehiculeCountDTO(2L, "Agence Sousse", 0L, 0, 0L)
        );
        when(repository.countVehiculesByAgence()).thenReturn(expected);

        List<AgenceVehiculeCountDTO> result = service.getAgencesWithVehiculeCount();

        assertEquals(2, result.size());
        assertEquals(3L, result.get(0).nbVehicules());
    }
}
