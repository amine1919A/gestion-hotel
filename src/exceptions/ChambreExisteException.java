package exceptions;

/**
 * Exception levée lorsqu'on tente d'ajouter une chambre dont le numéro existe déjà.
 */
public class ChambreExisteException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ChambreExisteException(String numero) {
        super("La chambre de numéro \"" + numero + "\" existe déjà dans l'hôtel.");
    }
}
