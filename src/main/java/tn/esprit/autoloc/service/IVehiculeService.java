package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Long vehiculeId, int nbJours, VehiculeOffre offre);

    void desaffecter(Long vehiculeId);
    void affecterAgence(Long vehiculeId, Long agenceId);
    void affecterEquipement(Long vehiculeId, Long equipementId);

    List<Vehicule> findByTarifJournalierMin(BigDecimal tarif);

    Vehicule findByImmatriculation(String immatriculation);

    List<Vehicule> findByAgenceEffectifMin(Integer effectif);

    List<String> findAllMarques();

    List<Vehicule> findByTarifSuperieurMoyenne();

    Vehicule createDefaultVehicule();
}