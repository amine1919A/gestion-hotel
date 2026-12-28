package gestionClients;

import exceptions.DonneesInvalidesException;

/**
 * Client VIP : bénéficie d'une réduction de 10 % sur ses réservations.
 */
public class ClientVIP extends Client {
    private static final double REDUCTION_VIP = 10.0;

    public ClientVIP(String identifiant, String nom, String prenom, String email)
            throws DonneesInvalidesException {
        super(identifiant, nom, prenom, email);
    }

    @Override
    public String getType() { return "VIP"; }

    @Override
    public double getReduction() { return REDUCTION_VIP; }
}
