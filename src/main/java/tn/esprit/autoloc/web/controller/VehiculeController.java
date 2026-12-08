package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @GetMapping("/{id}")
    public VehiculeDTO findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        return vehiculeMapper.toDto(vehiculeService.create(vehicule));
    }

    @PutMapping("/{id}")
    public VehiculeDTO update(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        return vehiculeMapper.toDto(vehiculeService.update(id, vehicule));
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

    @GetMapping("/tarif-min")
    public List<VehiculeDTO> findByTarifJournalierMin(@RequestParam BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifJournalierMin(tarif));
    }

    @GetMapping("/immatriculation/{immatriculation}")
    public VehiculeDTO findByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }

    @GetMapping("/agence-effectif")
    public List<VehiculeDTO> findByAgenceEffectifMin(@RequestParam Integer effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByAgenceEffectifMin(effectif));
    }

    @GetMapping("/marques")
    public List<String> findAllMarques() {
        return vehiculeService.findAllMarques();
    }

    @GetMapping("/tarif-superieur-moyenne")
    public List<VehiculeDTO> findByTarifSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifSuperieurMoyenne());
    }

    @PostMapping("/default")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO createDefaultVehicule() {
        return vehiculeMapper.toDto(vehiculeService.createDefaultVehicule());
    }
}
