package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("LONGUE_DUREE")
public class OffreLongueDuree implements IOffreStrategy {

    @Override
    public double calculer(double tarifJournalier, int nbJours) {
        // Tarif journalier réduit de 25%
        double total = tarifJournalier * 0.75 * nbJours;
        // Réduction de 5% si total > 2000
        if (total > 2000) {
            total = total * 0.95;
        }
        return total;
    }
}
