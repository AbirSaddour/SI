package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Paiement;

public interface IPaiementService extends IGenericService<Paiement, Long> {
    @Override
    default void deleteById(Long id) {
        throw new UnsupportedOperationException("La suppression d'un paiement n'est pas autorisée");
    }
}
