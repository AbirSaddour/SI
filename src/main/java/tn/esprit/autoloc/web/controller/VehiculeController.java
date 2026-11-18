package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@SuppressWarnings("java:S4684") // Entités JPA exposées volontairement (pas de DTO dans cet atelier)
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return vehiculeService.create(vehicule);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping({ "/{id}/desaffecter", "/desaffecter/{id}" })
    public ResponseEntity<Void> desaffecter(@PathVariable Long id) {
        vehiculeService.desaffecter(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping({ "/{vehiculeId}/agence/{agenceId}", "/affecter/{vehiculeId}/{agenceId}" })
    public ResponseEntity<Void> affecterAgence(@PathVariable Long vehiculeId,
                                               @PathVariable Long agenceId) {
        vehiculeService.affecterAgence(vehiculeId, agenceId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping({ "/{vehiculeId}/equipement/{equipementId}", "/affecter-equipement/{vehiculeId}/{equipementId}" })
    public ResponseEntity<Void> affecterEquipement(@PathVariable Long vehiculeId,
                                                   @PathVariable Long equipementId) {
        vehiculeService.affecterEquipement(vehiculeId, equipementId);
        return ResponseEntity.noContent().build();
    }
}
