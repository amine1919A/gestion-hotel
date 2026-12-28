package exceptions;

/**
 * Classe de base pour toutes les exceptions métier de l'application.
 *
 * Démarche pédagogique : les exceptions. Hiérarchie d'exceptions permettant
 * de distinguer les erreurs métier (chambre inexistante, conflit de réservation…)
 * des erreurs techniques, et de les traiter de façon fine dans l'interface console.
 */
public class GestionException extends Exception {
    private static final long serialVersionUID = 1L;

    public GestionException(String message) {
        super(message);
    }
}
