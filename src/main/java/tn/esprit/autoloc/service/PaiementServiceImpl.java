package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IPaiementRepository;

@Service
public class PaiementServiceImpl extends GenericServiceImpl<Paiement, Long>
        implements IPaiementService {

    public PaiementServiceImpl(IPaiementRepository repository) {
        super(repository);
    }

    @Override
    protected String getEntityName() {
        return "Paiement";
    }

    @Override
    protected Long getId(Paiement paiement) {
        return paiement.getIdPaiement();   // adaptez au nom réel du getter
    }

    @Override
    protected void setFields(Paiement source, Paiement target) {
        // Un paiement n'est pas modifiable : on ne copie rien
    }

    @Override
    public boolean check(Paiement paiement, boolean isNew) {
        return paiement != null;
    }

    // Une méthode de classe (GenericServiceImpl) l'emporte sur une méthode default d'interface :
    // la redéfinition doit donc se faire ici.
    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("La suppression d'un paiement n'est pas autorisée");
    }
}
