package exceptions;

/**
 * Exception levée lorsqu'on tente de supprimer un client qui possède encore
 * des réservations (contrainte liée aux réservations).
 */
public class ClientAvecReservationsException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ClientAvecReservationsException(String identifiant, int nbReservations) {
        super("Impossible de supprimer le client \"" + identifiant + "\" : il possède encore "
                + nbReservations + " réservation(s). Annulez-les d'abord.");
    }
}
