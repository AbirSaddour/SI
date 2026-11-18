package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

@SuppressWarnings("java:S4684") // Entités JPA exposées volontairement (pas de DTO dans cet atelier)
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/{id}")
    public Agence findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agence create(@RequestBody Agence agence) {
        return agenceService.create(agence);
    }

    @PutMapping("/{id}")
    public Agence update(@PathVariable Long id, @RequestBody Agence agence) {
        return agenceService.update(id, agence);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        agenceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Simule le tarif d'une agence pour un nombre de jours et une offre donnée.
     * GET /agences/{id}/simuler?nbJours=7&offre=WEEKEND
     */
    @GetMapping("/{id}/simuler")
    public ResponseEntity<String> simuler(
            @PathVariable Long id,
            @RequestParam int nbJours,
            @RequestParam VehiculeOffre offre) {
        String rapport = agenceService.simuler(id, nbJours, offre);
        return ResponseEntity.ok(rapport);
    }

    /**
     * Ajoute des employés à une agence et met à jour l'effectif.
     * PUT /agences/{id}/employes
     * Body: liste JSON d'employés (sans idEmploye)
     *
     * Exemple:
     * [
     *   {"nom":"Ben Ali","prenom":"Sami","role":"GESTIONNAIRE"},
     *   {"nom":"Trabelsi","prenom":"Rim","role":"AGENT"}
     * ]
     */
    @PutMapping("/{id}/employes")
    public Agence ajouterEmployes(@PathVariable Long id,
                                  @RequestBody List<Employe> employes) {
        return agenceService.ajouterEmployes(id, employes);
    }

    /**
     * Structure imbriquée (Question 13) :
     * PUT /agences/{id}/avec-employes ou PUT /agences/avec-employes
     */
    @PutMapping({ "/{id}/avec-employes", "/avec-employes" })
    public Agence ajouterEmployesStructureImbriquee(@PathVariable(required = false) Long id,
                                                    @RequestBody Agence agence) {
        if (id != null) {
            agence.setIdAgence(id);
        }
        return agenceService.ajouterEmployes(agence);
    }
}
