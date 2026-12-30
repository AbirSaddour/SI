package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    String simuler(Long agenceId, int nbJours, VehiculeOffre offre);

    /**
     * Met à jour l'agence, insère la liste d'employés et met à jour l'effectif.
     * L'opération est transactionnelle : si un employé est invalide, tout est annulé.
     */
    Agence ajouterEmployes(Long agenceId, List<Employe> employes);

    /**
     * Met à jour l'agence à partir d'une structure imbriquée (Agence contenant une liste d'employés).
     */
    Agence ajouterEmployes(Agence agence);

    Agence findByNom(String nom);

    List<Agence> findByAdresseContaining(String adresse);

    List<AgenceVehiculeCountDTO> getAgencesWithVehiculeCount();
    void checkEffectif();

}
