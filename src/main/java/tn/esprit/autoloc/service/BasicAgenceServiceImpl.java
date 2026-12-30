package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse());
    }

    // Étape 7
    @Override
    public Agence create(Agence agence) {
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        if (!check(agence, true)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        return agenceRepository.save(agence);
    }

    // Étape 8
    @Override
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(id)));
    }

    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    // Étape 9
    @Override
    public Agence update(Long id, Agence agence) {
        Agence existante = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Agence invalide");
        }
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return agenceRepository.save(existante);
    }

    // Étape 10 : existsById évite de charger les données
    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", String.valueOf(id));
        }
        agenceRepository.deleteById(id);
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    public String simuler(Long agenceId, int nbJours, VehiculeOffre offre) {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public Agence ajouterEmployes(Long agenceId, List<Employe> employes) {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public Agence ajouterEmployes(Agence agence) {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public Agence findByNom(String nom) {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public List<AgenceVehiculeCountDTO> getAgencesWithVehiculeCount() {
        throw new UnsupportedOperationException("Non implémenté");
    }

    @Override
    public void checkEffectif() {
        throw new UnsupportedOperationException("Non implémenté");
    }
}
