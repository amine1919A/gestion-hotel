package exceptions;

/**
 * Exception levée lorsque des données saisies sont incohérentes
 * (dates inversées, identifiant vide, prix négatif…).
 */
public class DonneesInvalidesException extends GestionException {
    private static final long serialVersionUID = 1L;

    public DonneesInvalidesException(String message) {
        super("Données invalides : " + message);
    }
}
