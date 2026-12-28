package exceptions;

/**
 * Exception levée lorsqu'un client demandé est introuvable.
 */
public class ClientInexistantException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ClientInexistantException(String identifiant) {
        super("Aucun client d'identifiant \"" + identifiant + "\" n'est enregistré.");
    }
}
