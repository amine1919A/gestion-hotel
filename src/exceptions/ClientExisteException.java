package exceptions;

/**
 * Exception levée lorsqu'on tente d'ajouter un client dont l'identifiant existe déjà.
 */
public class ClientExisteException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ClientExisteException(String identifiant) {
        super("Le client d'identifiant \"" + identifiant + "\" existe déjà.");
    }
}
