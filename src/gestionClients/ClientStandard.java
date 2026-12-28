package gestionClients;

import exceptions.DonneesInvalidesException;

/**
 * Client standard : pas de réduction.
 */
public class ClientStandard extends Client {
    public ClientStandard(String identifiant, String nom, String prenom, String email)
            throws DonneesInvalidesException {
        super(identifiant, nom, prenom, email);
    }

    @Override
    public String getType() { return "Standard"; }

    @Override
    public double getReduction() { return 0.0; }
}
