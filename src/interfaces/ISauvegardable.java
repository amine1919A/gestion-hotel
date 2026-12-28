package interfaces;

import java.io.Serializable;

/**
 * Contrat pour tout objet dont l'état peut être persisté sur disque.
 * Démarche pédagogique : utilisation d'une interface pour découpler la
 * logique de sauvegarde du modèle métier (polymorphisme sur la sérialisation).
 */
public interface ISauvegardable extends Serializable {
    /**
     * Identifiant unique de l'objet, utilisé comme clé dans les collections/Map.
     *
     * @return l'identifiant de l'objet
     */
    String getId();
}
