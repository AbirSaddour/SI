package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceAvecEmployesDTO;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    public AgenceDTO findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toDto(agenceService.create(agence));
    }

    @PutMapping("/{id}")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toDto(agenceService.update(id, agence));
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
    public AgenceDTO ajouterEmployes(@PathVariable Long id,
                                     @RequestBody List<EmployeDTO> employes) {
        return agenceMapper.toDto(agenceService.ajouterEmployes(id, agenceMapper.toEmployeEntityList(employes)));
    }

    /**
     * Structure imbriquée (Question 13) :
     * PUT /agences/{id}/avec-employes ou PUT /agences/avec-employes
     */
    @PutMapping({ "/{id}/avec-employes", "/avec-employes" })
    public AgenceDTO ajouterEmployesStructureImbriquee(@PathVariable(required = false) Long id,
                                                       @RequestBody AgenceAvecEmployesDTO dto) {
        Agence agence = agenceMapper.toEntity(dto);
        if (id != null) {
            agence.setIdAgence(id);
        }
        return agenceMapper.toDto(agenceService.ajouterEmployes(agence));
    }

    @GetMapping("/nom/{nom}")
    public AgenceDTO findByNom(@PathVariable String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    @GetMapping("/adresse")
    public List<AgenceDTO> findByAdresseContaining(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresseContaining(adresse));
    }

    @GetMapping("/vehicules-count")
    public List<AgenceVehiculeCountDTO> getAgencesWithVehiculeCount() {
        return agenceService.getAgencesWithVehiculeCount();
    }
}
