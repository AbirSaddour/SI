package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(repository);
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse());
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    /**
     * Simule et retourne un rapport textuel sur une agence.
     * En-tête : Id, nom, téléphone
     * Total des tarifs des véhicules pour nbJours et l'offre donnée
     */
    @Override
    public String simuler(Long agenceId, int nbJours, VehiculeOffre offre) {
        Agence agence = findById(agenceId);

        StringBuilder sb = new StringBuilder();
        sb.append("=== Rapport de simulation ===\n");
        sb.append("ID     : ").append(agence.getIdAgence()).append("\n");
        sb.append("Nom    : ").append(agence.getNom()).append("\n");
        sb.append("Tél    : ").append(agence.getTelephone()).append("\n");
        sb.append("-----------------------------\n");

        double totalTarifs = 0.0;
        for (Vehicule v : agence.getVehicules()) {
            double tarif = vehiculeService.calculTarif(v.getIdVehicule(), nbJours, offre);
            sb.append(String.format("  %s %s : %.2f TND%n", v.getMarque(), v.getModele(), tarif));
            totalTarifs += tarif;
        }

        sb.append("-----------------------------\n");
        sb.append(String.format("Total  : %.2f TND%n", totalTarifs));
        sb.append(String.format("Jours  : %d | Offre : %s%n", nbJours, offre));

        return sb.toString();
    }

    /**
     * Met à jour l'agence, insère la liste d'employés via le service des employés,
     * puis met à jour le champ effectif avec la taille de la liste.
     * L'annotation @Transactional garantit l'atomicité : si un employé est invalide,
     * toute la transaction est annulée (step 17 — correction de l'incohérence).
     */
    @Override
    @Transactional
    public Agence ajouterEmployes(Long agenceId, List<Employe> employes) {
        // 1. Mettre à jour l'agence (récupération + persistance)
        Agence agence = findById(agenceId);
        repository.save(agence);

        // 2. Insérer chaque employé via le service des employés
        for (Employe employe : employes) {
            employe.setAgence(agence);
            employeService.create(employe);
        }

        // 3. Mettre à jour l'effectif
        agence.setEffectif(employes.size());
        return repository.save(agence);
    }
}
