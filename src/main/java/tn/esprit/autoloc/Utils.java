package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
        // classe utilitaire : ne doit pas être instanciée
    }

    // Renvoie true si la chaîne est valide (non null et non vide)
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}