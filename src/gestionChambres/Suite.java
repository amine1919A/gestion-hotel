package gestionChambres;

import exceptions.DonneesInvalidesException;

/**
 * Représente une suite de luxe.
 *
 * Démarche pédagogique : héritage (étend Chambre) et polymorphisme (redéfinition
 * de toString() et de revenuNet()).
 */
public class Suite extends Chambre {
    protected double superficie;   // en m²
    protected double supplement;   // supplément de service par nuit

    public Suite(String numero, int etage, String categorie, double prixNuit,
                 double fraisMenage, double superficie, double supplement)
            throws DonneesInvalidesException {
        super(numero, etage, categorie, prixNuit, fraisMenage);
        if (superficie < 0 || supplement < 0) {
            throw new DonneesInvalidesException("La superficie et le supplément doivent être positifs.");
        }
        this.superficie = superficie;
        this.supplement = supplement;
    }

    public double getSuperficie() { return superficie; }
    public void setSuperficie(double superficie) { this.superficie = superficie; }

    public double getSupplement() { return supplement; }
    public void setSupplement(double supplement) { this.supplement = supplement; }

    /**
     * Ajoute les informations de superficie et de supplément à la description.
     */
    @Override
    public String toString() {
        return super.toString()
                + String.format(" | type=Suite | superficie=%.2f m² | supplément/nuit=%.2f €",
                superficie, supplement);
    }

    /**
     * Revenu net = revenu net de la chambre + (supplément × nbNuits).
     */
    @Override
    public double revenuNet() {
        return super.revenuNet() + supplement * nbNuits;
    }
}
