package gestionChambres;

import exceptions.DonneesInvalidesException;
import interfaces.ISauvegardable;

/**
 * Représente une chambre d'hôtel.
 *
 * Démarche pédagogique :
 *  - Héritage : classe mère de Suite (et indirectement de SuiteFamiliale).
 *  - Attributs déclarés protected pour être accessibles aux sous-classes.
 *  - Polymorphisme : toString(), revenuNet() et equals() sont redéfinies dans les sous-classes.
 *  - Implémente ISauvegardable (interface) et Serializable pour la persistance.
 */
public class Chambre implements ISauvegardable, java.io.Serializable {
    private static final long serialVersionUID = 1L;

    protected String numero;      // identifiant unique
    protected int etage;
    protected String categorie;
    protected int nbNuits;        // nombre total de nuits réservées depuis l'ouverture
    protected double prixNuit;
    protected double fraisMenage; // coût d'un ménage complet

    public Chambre(String numero, int etage, String categorie,
                   double prixNuit, double fraisMenage) throws DonneesInvalidesException {
        if (numero == null || numero.trim().isEmpty()) {
            throw new DonneesInvalidesException("Le numéro de chambre est obligatoire.");
        }
        if (prixNuit < 0 || fraisMenage < 0) {
            throw new DonneesInvalidesException("Le prix de la nuit et les frais de ménage doivent être positifs.");
        }
        this.numero = numero.trim();
        this.etage = etage;
        this.categorie = (categorie == null) ? "Standard" : categorie.trim();
        this.nbNuits = 0;
        this.prixNuit = prixNuit;
        this.fraisMenage = fraisMenage;
    }

    // Accesseurs et mutateurs
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public int getEtage() { return etage; }
    public void setEtage(int etage) { this.etage = etage; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public int getNbNuits() { return nbNuits; }
    public void setNbNuits(int nbNuits) { this.nbNuits = nbNuits; }
    public void ajouterNuits(int n) { this.nbNuits += n; }

    public double getPrixNuit() { return prixNuit; }
    public void setPrixNuit(double prixNuit) { this.prixNuit = prixNuit; }

    public double getFraisMenage() { return fraisMenage; }
    public void setFraisMenage(double fraisMenage) { this.fraisMenage = fraisMenage; }

    /**
     * Retourne une chaîne décrivant les caractéristiques de la chambre.
     */
    @Override
    public String toString() {
        return String.format("[Chambre] numéro=%s | étage=%d | catégorie=%s | nuits=%d | prix/nuit=%.2f € | ménage=%.2f €",
                numero, etage, categorie, nbNuits, prixNuit, fraisMenage);
    }

    /**
     * Vérifie si deux chambres appartiennent à la même catégorie.
     */
    public boolean memeCategorie(Chambre C) {
        if (C == null) return false;
        return this.categorie.equalsIgnoreCase(C.categorie);
    }

    /**
     * Revenu net = (nbNuits × prixNuit) − (coût des ménages).
     * Un ménage complet est effectué toutes les 3 nuits réservées.
     */
    public double revenuNet() {
        int nbMenages = nbNuits / 3;
        return nbNuits * prixNuit - nbMenages * fraisMenage;
    }

    /**
     * Vérifie si deux chambres possèdent le même numéro.
     */
    public boolean equals(Chambre C) {
        return C != null && this.numero.equals(C.numero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Chambre)) return false;
        return equals((Chambre) o);
    }

    @Override
    public int hashCode() {
        return numero == null ? 0 : numero.hashCode();
    }

    @Override
    public String getId() {
        return numero;
    }
}
