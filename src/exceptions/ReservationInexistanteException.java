package exceptions;

/**
 * Exception levée lorsqu'une réservation demandée est introuvable.
 */
public class ReservationInexistanteException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ReservationInexistanteException(String idReservation) {
        super("Aucune réservation d'identifiant \"" + idReservation + "\" n'existe.");
    }
}
