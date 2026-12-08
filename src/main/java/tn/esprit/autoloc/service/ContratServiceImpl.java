package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.util.List;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long>
        implements IContratService {

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository repository) {
        super(repository);
        this.contratRepository = repository;
    }

    @Override
    protected String getEntityName() {
        return "Contrat";
    }

    @Override
    protected Long getId(Contrat contrat) {
        return contrat.getIdContrat();
    }

    @Override
    protected void setFields(Contrat source, Contrat target) {
        target.setDateSignature(source.getDateSignature());
        target.setMontantTotal(source.getMontantTotal());
        target.setValide(source.isValide());
    }

    @Override
    public boolean check(Contrat contrat, boolean isNew) {
        return contrat != null
                && contrat.getDateSignature() != null
                && contrat.getMontantTotal() != null;
    }

    @Override
    public List<Contrat> findContratsAnneeEnCours() {
        return contratRepository.findContratsAnneeEnCours();
    }
}
