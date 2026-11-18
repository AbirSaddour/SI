package tn.esprit.autoloc;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Disabled("Tests des anciens ateliers (nécessitent la base MariaDB)")
@SpringBootTest
class Chapitre9Test {

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IEquipementService equipementService;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    @Test
     void testChapitre9FlowPart1_DesaffectationAndAffectation() {
        // Create Agence
        Agence agence = new Agence();
        agence.setNom("Agence Test");
        agence.setVille("Tunis");
        agence.setAdresse("Rue de la République");
        agence.setTelephone("71000000");
        agence = agenceService.create(agence);
        assertNotNull(agence.getIdAgence());

        // Create Vehicule with Agence
        Vehicule v = new Vehicule();
        v.setImmatriculation("T" + (System.currentTimeMillis() % 1000000000));
        v.setMarque("Renault");
        v.setModele("Clio");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("90.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setAgence(agence);
        v = vehiculeService.create(v);
        assertNotNull(v.getIdVehicule());
        assertNotNull(v.getAgence());

        // Step 1 & 3: Desaffecter vehicule
        vehiculeService.desaffecter(v.getIdVehicule());
        Vehicule vDesaffecte = vehiculeService.findById(v.getIdVehicule());
        assertNull(vDesaffecte.getAgence(), "Vehicule doit être sans parent après désaffectation");

        // Step 4 & 5: Affecter agence
        vehiculeService.affecterAgence(v.getIdVehicule(), agence.getIdAgence());
        Vehicule vAffecte = vehiculeService.findById(v.getIdVehicule());
        assertNotNull(vAffecte.getAgence(), "Vehicule doit avoir une agence");
        assertEquals(agence.getIdAgence(), vAffecte.getAgence().getIdAgence());
    }

    @Test
    void testStep8_SupprimerVehiculeAvecEquipement_ThrowsException() {
        // Step 6 & 7: Affecter équipement à véhicule
        Vehicule v = new Vehicule();
        v.setImmatriculation("T8-" + (System.currentTimeMillis() % 100000000));
        v.setMarque("Renault");
        v.setModele("Megane");
        v.setCategorie(CategorieVehicule.BERLINE);
        v.setTarifJournalier(new BigDecimal("120.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v = vehiculeService.create(v);

        Equipement eq = new Equipement();
        eq.setLibelle("GPS Navigation " + System.currentTimeMillis());
        eq = equipementService.create(eq);

        vehiculeService.affecterEquipement(v.getIdVehicule(), eq.getIdEquipement());

        // Step 8: Supprimer le véhicule et vérifier qu'il y a exception
        final Long vId = v.getIdVehicule();
        assertThrows(Exception.class,
                () -> vehiculeService.deleteById(vId), // S5778: une seule invocation dans le lambda
                "La suppression du véhicule avec équipement associé doit lever une exception");
    }

    @Test
     void testStep9_SupprimerEquipement_NoError() {
        Vehicule v = new Vehicule();
        v.setImmatriculation("T9-" + (System.currentTimeMillis() % 100000000));
        v.setMarque("Peugeot");
        v.setModele("208");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(new BigDecimal("80.00"));
        v.setStatut(StatutVehicule.DISPONIBLE);
        v = vehiculeService.create(v);

        Equipement eq = new Equipement();
        eq.setLibelle("Climatisation " + System.currentTimeMillis());
        eq = equipementService.create(eq);

        vehiculeService.affecterEquipement(v.getIdVehicule(), eq.getIdEquipement());

        // Step 9: Supprimer l'équipement et vérifier qu'il n'y a aucun problème
        final Long eqId = eq.getIdEquipement();
        assertDoesNotThrow(
                () -> equipementService.deleteById(eqId), // S5778: une seule invocation dans le lambda
                "La suppression de l'équipement doit se faire sans aucun problème");
    }

    @Autowired
    private IEmployeService employeService;

    @Autowired
    private IEmployeRepository employeRepository;

    @Test
     void testStep10_SymetrisationAgenceEmploye() {
        Agence agence = new Agence();
        agence.setNom("Agence Nabeul");
        agence.setVille("Nabeul");
        agence.setAdresse("Avenue Habib Thameur");
        agence.setTelephone("72000000");
        agence = agenceService.create(agence);

        Employe emp = new Employe();
        emp.setNom("Ben Mahmoud");
        emp.setPrenom("Yassine");
        emp.setRole(RoleEmploye.AGENT);

        // Tester la symétrie via addEmploye côté agence
        agence.addEmploye(emp);
        assertEquals(agence, emp.getAgence());
        assertTrue(agence.getEmployes().contains(emp));

        // Tester la symétrie via setAgenceSymetrique côté employé
        Agence agence2 = new Agence();
        agence2.setNom("Agence Bizerte");
        agence2.setVille("Bizerte");
        agence2.setAdresse("Port de Bizerte");
        agence2.setTelephone("72111111");
        agence2 = agenceService.create(agence2);

        emp.setAgenceSymetrique(agence2);
        assertEquals(agence2, emp.getAgence());
        assertTrue(agence2.getEmployes().contains(emp));
        assertFalse(agence.getEmployes().contains(emp));
    }

    @Test
     void testStep12To18_AjouterEmployes_TransactionalSecurity() {
        Agence agence = new Agence();
        agence.setNom("Agence Sfax");
        agence.setVille("Sfax");
        agence.setAdresse("Route de Teniour");
        agence.setTelephone("74000000");
        agence = agenceService.create(agence);
        final Long agenceId = agence.getIdAgence();

        // 13 & 14: Tester avec 2 nouveaux employés valides
        Employe emp1 = new Employe();
        emp1.setNom("Trabelsi");
        emp1.setPrenom("Amine");
        emp1.setRole(RoleEmploye.AGENT);

        Employe emp2 = new Employe();
        emp2.setNom("Gharbi");
        emp2.setPrenom("Salma");
        emp2.setRole(RoleEmploye.MANAGER);

        Agence updated = agenceService.ajouterEmployes(agenceId, List.of(emp1, emp2));
        assertNotNull(updated);
        assertEquals(2, updated.getEffectif(), "L'effectif doit être mis à jour à 2");

        List<Employe> employes = employeService.findAll().stream()
                .filter(e -> e.getAgence() != null && agenceId.equals(e.getAgence().getIdAgence()))
                .toList();
        assertEquals(2, employes.size(), "Les deux employés doivent être insérés");

        // 15 & 16 & 17: Tester avec le deuxième employé invalide (nom vide)
        Employe empValide = new Employe();
        empValide.setNom("Jlassi");
        empValide.setPrenom("Karim");
        empValide.setRole(RoleEmploye.AGENT);

        Employe empInvalide = new Employe();
        empInvalide.setNom(""); // Invalide !
        empInvalide.setPrenom("Inconnu");
        empInvalide.setRole(RoleEmploye.AGENT);

        // L'appel doit lever une IllegalArgumentException
        List<Employe> employesInvalides = List.of(empValide, empInvalide);
        assertThrows(IllegalArgumentException.class,
                () -> agenceService.ajouterEmployes(agenceId, employesInvalides));

        // 17: Vérifier le rollback grâce à @Transactional : empValide ne doit PAS avoir été persisté
        List<Employe> employesApresEchec = employeService.findAll().stream()
                .filter(e -> e.getAgence() != null && agenceId.equals(e.getAgence().getIdAgence()))
                .toList();
        assertEquals(2, employesApresEchec.size(), "Aucun nouvel employé ne doit être inséré suite à l'échec transactionnel (Rollback)");

        // 18: Rendre à nouveau les données du test valides et exécuter
        Employe empValide1 = new Employe();
        empValide1.setNom("Jlassi");
        empValide1.setPrenom("Karim");
        empValide1.setRole(RoleEmploye.AGENT);

        Employe empValide2 = new Employe();
        empValide2.setNom("Mansour");
        empValide2.setPrenom("Inconnu");
        empValide2.setRole(RoleEmploye.AGENT);

        Agence finalAgence = agenceService.ajouterEmployes(agenceId, List.of(empValide1, empValide2));
        assertNotNull(finalAgence);
        assertEquals(2, finalAgence.getEffectif());

        List<Employe> employesFinaux = employeService.findAll().stream()
                .filter(e -> e.getAgence() != null && agenceId.equals(e.getAgence().getIdAgence()))
                .toList();
        assertEquals(4, employesFinaux.size(), "Les 4 employés doivent être présents");
    }
}
