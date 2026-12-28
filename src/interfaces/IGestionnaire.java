package interfaces;

import java.util.List;

/**
 * Interface générique de gestion d'une collection d'objets.
 *
 * @param <T>   type des éléments gérés
 * @param <ID>  type de l'identifiant d'un élément
 *
 * Démarche pédagogique : généricité. Une seule interface type sert à définir
 * les opérations CRUD communes aux gestionnaires de chambres, clients et
 * réservations, évitant la duplication de code.
 */
public interface IGestionnaire<T, ID> {

    /**
     * Ajoute un élément.
     *
     * @param element l'élément à ajouter
     * @throws Exception si l'élément existe déjà ou est invalide
     */
    void ajouter(T element) throws Exception;

    /**
     * Recherche un élément par son identifiant.
     *
     * @param id l'identifiant recherché
     * @return l'élément trouvé
     * @throws Exception si l'élément est introuvable
     */
    T rechercher(ID id) throws Exception;

    /**
     * Modifie un élément existant.
     *
     * @param element l'élément avec ses nouvelles valeurs
     * @throws Exception si l'élément est introuvable
     */
    void modifier(T element) throws Exception;

    /**
     * Supprime un élément par son identifiant.
     *
     * @param id l'identifiant de l'élément à supprimer
     * @throws Exception si l'élément est introuvable ou protégé
     */
    void supprimer(ID id) throws Exception;

    /**
     * Vérifie l'existence d'un élément.
     *
     * @param id l'identifiant à tester
     * @return true si l'élément existe
     */
    boolean existe(ID id);

    /**
     * Retourne la liste de tous les éléments.
     *
     * @return liste des éléments
     */
    List<T> listerTous();
}
