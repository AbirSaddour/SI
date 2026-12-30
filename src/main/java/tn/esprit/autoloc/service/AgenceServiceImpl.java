package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import org.springframework.scheduling.annotation.Scheduled;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;
    private final IAgenceRepository agenceRepository;

    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(repository);
        this.agenceRepository = repository;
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
        if (employes != null) {
            for (Employe employe : employes) {
                employe.setAgence(agence);
                employeService.create(employe);
                agence.getEmployes().add(employe);
            }
            // 3. Mettre à jour l'effectif
            agence.setEffectif(employes.size());
            repository.save(agence);
        }
        return agence;
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Agence agence) {
        if (agence.getIdAgence() == null) {
            throw new IllegalArgumentException("L'identifiant de l'agence ne peut pas être vide");
        }
        // 1. Mettre à jour d'abord l'agence
        Agence existing = findById(agence.getIdAgence());
        if (Utils.isNotEmpty(agence.getNom())) existing.setNom(agence.getNom());
        if (Utils.isNotEmpty(agence.getVille())) existing.setVille(agence.getVille());
        if (Utils.isNotEmpty(agence.getAdresse())) existing.setAdresse(agence.getAdresse());
        if (agence.getTelephone() != null) existing.setTelephone(agence.getTelephone());
        repository.save(existing);

        // 2. Utiliser le service des employés pour insérer les employés
        List<Employe> employes = agence.getEmployes();
        if (employes != null) {
            for (Employe employe : employes) {
                employe.setAgence(existing);
                employeService.create(employe);
                existing.getEmployes().add(employe);
            }
            // 3. Mettre à jour le champ créé précédemment en utilisant la taille de la liste des employés
            existing.setEffectif(employes.size());
            repository.save(existing);
        }
        return existing;
    }

    @Override
    public Agence findByNom(String nom) {
        List<Agence> agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "nom", nom);
        }
        if (agences.size() > 1) {
            throw new MultipleChoicesException(getEntityName(), "nom", nom);
        }
        return agences.get(0);
    }

    @Override
    public List<Agence> findByAdresseContaining(String adresse) {
        return agenceRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceVehiculeCountDTO> getAgencesWithVehiculeCount() {
        return agenceRepository.countVehiculesByAgence();
    }
    @Scheduled(fixedRate = 15000)
    @ReportBehavior(type = ReportType.LOGGER)
    @Override
    public void checkEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("verification de l effectif ");

        for (AgenceVehiculeCountDTO dto : agenceRepository.countVehiculesByAgence()) {
            int declare = dto.effectif() == null ? 0 : dto.effectif();
            long reel = dto.nbEmployes();
            if (declare != reel) {
                reporter.putEffectif("Incohérence agence " + dto.nom()
                        + " : effectif déclaré = " + declare
                        + ", employés réels = " + reel);
            }
        }
    }
}
