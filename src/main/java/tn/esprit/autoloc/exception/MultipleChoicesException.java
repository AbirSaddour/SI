package tn.esprit.autoloc.exception;

public class MultipleChoicesException extends RuntimeException {

    public MultipleChoicesException(String message) {
        super(message);
    }

    public MultipleChoicesException(String ressource, String attribut, Object valeur) {
        super("Plusieurs résultats trouvés pour " + ressource + " avec " + attribut + " = " + valeur);
    }
}
