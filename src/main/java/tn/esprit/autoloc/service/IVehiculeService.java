package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Long vehiculeId, int nbJours, VehiculeOffre offre);

    void desaffecter(Long vehiculeId);
    void affecterAgence(Long vehiculeId, Long agenceId);
    void affecterEquipement(Long vehiculeId, Long equipementId);
}