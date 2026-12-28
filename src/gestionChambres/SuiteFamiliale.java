package gestionChambres;

import exceptions.DonneesInvalidesException;

/**
 * Représente une suite familiale destinée à accueillir une famille.
 *
 * Démarche pédagogique :
 *  - Héritage multi-niveaux (Chambre → Suite → SuiteFamiliale).
 *  - Attribut privé nbLits encapsulé.
 *  - Constante de classe SupplementParLit.
 *  - Polymorphisme : redéfinition de toString() et de revenuNet().
 */
public class SuiteFamiliale extends Suite {
    private int nbLits;
    public static final double SupplementParLit = 35.0; // supplément par lit et par nuit

    public SuiteFamiliale(String numero, int etage, String categorie, double prixNuit,
                          double fraisMenage, double superficie, double supplement, int nbLits)
            throws DonneesInvalidesException {
        super(numero, etage, categorie, prixNuit, fraisMenage, superficie, supplement);
        if (nbLits <= 0) {
            throw new DonneesInvalidesException("Une suite familiale doit posséder au moins un lit.");
        }
        this.nbLits = nbLits;
    }

    public int getNbLits() { return nbLits; }
    public void setNbLits(int nbLits) { this.nbLits = nbLits; }

    /**
     * Ajoute l'information sur le nombre de lits à la description.
     */
    @Override
    public String toString() {
        return super.toString()
                + String.format(" | type=SuiteFamiliale | nbLits=%d | supplément/lit/nuit=%.2f €",
                nbLits, SupplementParLit);
    }

    /**
     * Revenu net = revenu net de la suite + (nbLits × SupplementParLit × nbNuits).
     */
    @Override
    public double revenuNet() {
        return super.revenuNet() + nbLits * SupplementParLit * nbNuits;
    }
}
