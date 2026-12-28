package gestionClients;

import exceptions.*;
import interfaces.IGestionnaire;

import java.util.*;
import java.io.Serializable;

/**
 * Gère l'ensemble des clients de l'hôtel.
 *
 * Démarche pédagogique :
 *  - Map : les clients sont indexés par identifiant (unicité garantie, accès rapide).
 *  - Implémente l'interface générique IGestionnaire<Client, String>.
 *  - Polymorphisme : stocke des Client mais peut contenir des ClientStandard,
 *    ClientVIP et ClientEntreprise.
 *  - Serializable pour la persistance.
 */
public class GestionClients implements IGestionnaire<Client, String>, Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Client> clients;

    public GestionClients() {
        this.clients = new HashMap<>();
    }

    @Override
    public void ajouter(Client c) throws Exception {
        if (c == null) throw new DonneesInvalidesException("Le client ne peut pas être nulle.");
        if (clients.containsKey(c.getIdentifiant())) {
            throw new ClientExisteException(c.getIdentifiant());
        }
        clients.put(c.getIdentifiant(), c);
    }

    @Override
    public Client rechercher(String identifiant) throws Exception {
        Client c = clients.get(identifiant);
        if (c == null) throw new ClientInexistantException(identifiant);
        return c;
    }

    @Override
    public void modifier(Client c) throws Exception {
        if (c == null) throw new DonneesInvalidesException("Le client ne peut pas être nulle.");
        if (!clients.containsKey(c.getIdentifiant())) {
            throw new ClientInexistantException(c.getIdentifiant());
        }
        clients.put(c.getIdentifiant(), c);
    }

    @Override
    public void supprimer(String identifiant) throws Exception {
        if (!clients.containsKey(identifiant)) {
            throw new ClientInexistantException(identifiant);
        }
        clients.remove(identifiant);
    }

    @Override
    public boolean existe(String identifiant) {
        return clients.containsKey(identifiant);
    }

    @Override
    public List<Client> listerTous() {
        return new ArrayList<>(clients.values());
    }

    public Client get(String identifiant) {
        return clients.get(identifiant);
    }

    public int getNbClients() {
        return clients.size();
    }

    /**
     * Vérifie si le client possède des réservations (utilisé avant suppression).
     */
    public boolean aReservations(Client c) {
        return c != null && c.getNbReservations() > 0;
    }

    public void afficherTous() {
        if (clients.isEmpty()) {
            System.out.println("Aucun client enregistré.");
            return;
        }
        for (Client c : clients.values()) {
            System.out.println(c);
        }
    }
}
