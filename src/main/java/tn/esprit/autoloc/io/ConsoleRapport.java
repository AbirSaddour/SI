package tn.esprit.autoloc.io;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("consoleRapport")
public class ConsoleRapport implements ISimulationRapport {

    @Override
    public double afficher(String rapport) {
        // Affiche l'entête (4 premières lignes) via le logger
        String[] lignes = rapport.split("\n");
        log.info("=== ENTÊTE DU RAPPORT ===");
        for (int i = 0; i < Math.min(4, lignes.length); i++) {
            log.info("{}", lignes[i]);
        }

        // Extrait le total depuis la ligne qui commence par "Total"
        double total = 0.0;
        for (String ligne : lignes) {
            if (ligne.startsWith("Total")) {
                String[] parts = ligne.split(":");
                if (parts.length > 1) {
                    total = parseMontant(parts[1]);
                }
            }
        }
        return total;
    }

    private static double parseMontant(String valeur) {
        try {
            return Double.parseDouble(valeur.trim().replace(" TND", "").replace(",", "."));
        } catch (NumberFormatException e) {
            log.warn("Total illisible dans le rapport : {}", valeur);
            return 0.0;
        }
    }
}
