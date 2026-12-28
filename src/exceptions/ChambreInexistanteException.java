package exceptions;

/**
 * Exception levée lorsqu'une chambre demandée est introuvable.
 */
public class ChambreInexistanteException extends GestionException {
    private static final long serialVersionUID = 1L;

    public ChambreInexistanteException(String numero) {
        super("Aucune chambre de numéro \"" + numero + "\" n'existe dans l'hôtel.");
    }
}
