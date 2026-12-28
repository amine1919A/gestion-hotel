package gestionClients;

import exceptions.DonneesInvalidesException;

/**
 * Client entreprise : réduction de 5 %, identifié par le nom de son entreprise.
 */
public class ClientEntreprise extends Client {
    private static final double REDUCTION_ENTREPRISE = 5.0;
    private String nomEntreprise;

    public ClientEntreprise(String identifiant, String nom, String prenom, String email,
                            String nomEntreprise) throws DonneesInvalidesException {
        super(identifiant, nom, prenom, email);
        this.nomEntreprise = (nomEntreprise == null) ? "" : nomEntreprise.trim();
    }

    public String getNomEntreprise() { return nomEntreprise; }
    public void setNomEntreprise(String nomEntreprise) { this.nomEntreprise = nomEntreprise; }

    @Override
    public String getType() { return "Entreprise"; }

    @Override
    public double getReduction() { return REDUCTION_ENTREPRISE; }

    @Override
    public String toString() {
        return super.toString() + " | entreprise=" + nomEntreprise;
    }
}
