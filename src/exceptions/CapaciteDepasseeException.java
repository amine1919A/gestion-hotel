package exceptions;

/**
 * Exception levée lorsque la capacité maximale de l'hôtel est atteinte.
 */
public class CapaciteDepasseeException extends GestionException {
    private static final long serialVersionUID = 1L;

    public CapaciteDepasseeException(int capacite) {
        super("Capacité maximale de l'hôtel (" + capacite + " chambres) atteinte. Impossible d'ajouter une chambre.");
    }
}
