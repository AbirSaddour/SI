package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("WEEKEND")
public class OffreWeekend implements IOffreStrategy {

    @Override
    public double calculer(double tarifJournalier, int nbJours) {
        // Tarif journalier réduit de 20%
        return tarifJournalier * 0.80 * nbJours;
    }
}
