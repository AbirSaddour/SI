package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;

@Component("consoleRapport")
public class ConsoleRapport implements ISimulationRapport {

    @Override
    public double afficher(String rapport) {
        // Affiche l'entête sur la console
        String[] lignes = rapport.split("\n");
        System.out.println("=== ENTÊTE DU RAPPORT ===");
        // Les 4 premières lignes sont l'entête
        for (int i = 0; i < Math.min(4, lignes.length); i++) {
            System.out.println(lignes[i]);
        }

        // Extrait le total depuis la ligne qui commence par "Total"
        double total = 0.0;
        for (String ligne : lignes) {
            if (ligne.startsWith("Total")) {
                try {
                    String[] parts = ligne.split(":");
                    if (parts.length > 1) {
                        total = Double.parseDouble(parts[1].trim().replace(" TND", "").replace(",", "."));
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return total;
    }
}
