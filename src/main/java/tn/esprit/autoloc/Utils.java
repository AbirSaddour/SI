package tn.esprit.autoloc;

public class Utils {

    // Renvoie true si la chaîne est valide (non null et non vide)
    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}