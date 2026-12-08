package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long>
        implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final Map<String, IOffreStrategy> offreStrategies;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    public VehiculeServiceImpl(IVehiculeRepository repository,
                               Map<String, IOffreStrategy> offreStrategies,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository) {
        super(repository);
        this.vehiculeRepository = repository;
        this.offreStrategies = offreStrategies;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        return vehicule != null
                && Utils.isNotEmpty(vehicule.getImmatriculation())
                && Utils.isNotEmpty(vehicule.getMarque())
                && Utils.isNotEmpty(vehicule.getModele())
                && vehicule.getCategorie() != null
                && vehicule.getTarifJournalier() != null
                && vehicule.getStatut() != null;
    }

    /**
     * Calcule le tarif d'un véhicule via la stratégie correspondant à l'offre.
     * Les stratégies sont injectées par Spring IoC via @Component("STANDARD"), etc.
     */
    @Override
    public double calculTarif(Long vehiculeId, int nbJours, VehiculeOffre offre) {
        Vehicule vehicule = findById(vehiculeId);
        double tarifJour = vehicule.getTarifJournalier().doubleValue();

        IOffreStrategy strategy = offreStrategies.get(offre.getBeanName());
        if (strategy == null) {
            throw new IllegalArgumentException("Aucune stratégie pour l'offre : " + offre);
        }
        return strategy.calculer(tarifJour, nbJours);
    }

    @Override
    @Transactional
    public void desaffecter(Long vehiculeId) {
        findById(vehiculeId).setAgence(null);
    }

    @Override
    @Transactional
    public void affecterAgence(Long vehiculeId, Long agenceId) {
        findById(vehiculeId).setAgence(agenceRepository.findById(agenceId).orElseThrow());
    }

    @Override
    @Transactional
    public void affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = findById(vehiculeId);
        Equipement equipement = equipementRepository.findById(equipementId).orElseThrow();
        equipement.getVehicules().add(vehicule);
        vehicule.getEquipements().add(equipement);
    }

    @Override
    public List<Vehicule> findByTarifJournalierMin(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif);
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return vehiculeRepository.findByImmatriculationJpql(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        getEntityName(), "immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> findByAgenceEffectifMin(Integer effectif) {
        return vehiculeRepository.findByAgenceEffectifGreaterThanEqual(effectif);
    }

    @Override
    public List<String> findAllMarques() {
        return vehiculeRepository.findAllMarques();
    }

    @Override
    public List<Vehicule> findByTarifSuperieurMoyenne() {
        return vehiculeRepository.findByTarifSuperieurMoyenne();
    }

    @Override
    public Vehicule createDefaultVehicule() {
        String datePart = LocalDateTime.now(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + datePart);
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("80.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return vehiculeRepository.save(vehicule);
    }
}