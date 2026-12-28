package exceptions;

/**
 * Exception levée lorsqu'une réservation chevauche une réservation existante
 * pour la même chambre sur la même période.
 */
public class ReservationConflitException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ReservationConflitException(String numeroChambre) {
        super("La chambre \"" + numeroChambre + "\" est déjà réservée sur tout ou partie de cette période.");
    }
}
