package gestionClients;

import gestionReservations.Reservation;
import exceptions.DonneesInvalidesException;
import interfaces.ISauvegardable;

import java.util.*;
import java.io.Serializable;

/**
 * Classe abstraite représentant un client de l'hôtel.
 *
 * Démarche pédagogique :
 *  - Classe abstraite : on ne peut pas instancier un "Client" générique, seulement
 *    des types concrets (Standard, VIP, Entreprise).
 *  - Héritage : trois sous-classes concrètes étendent Client.
 *  - Polymorphisme : getType() et getReduction() sont redéfinies dans chaque type.
 *  - Collections : l'historique des réservations est une List.
 *  - Implémente ISauvegardable (interface) et Serializable.
 */
public abstract class Client implements ISauvegardable, Serializable {
    private static final long serialVersionUID = 1L;

    protected String identifiant;  // unique
    protected String nom;
    protected String prenom;
    protected String email;
    protected List<Reservation> historique;

    public Client(String identifiant, String nom, String prenom, String email)
            throws DonneesInvalidesException {
        if (identifiant == null || identifiant.trim().isEmpty()) {
            throw new DonneesInvalidesException("L'identifiant du client est obligatoire.");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new DonneesInvalidesException("Le nom du client est obligatoire.");
        }
        this.identifiant = identifiant.trim();
        this.nom = nom.trim();
        this.prenom = (prenom == null) ? "" : prenom.trim();
        this.email = (email == null) ? "" : email.trim();
        this.historique = new ArrayList<>();
    }

    public String getIdentifiant() { return identifiant; }
    public void setIdentifiant(String identifiant) { this.identifiant = identifiant; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<Reservation> getHistorique() { return historique; }
    public void ajouterReservation(Reservation r) { if (r != null) historique.add(r); }
    public void supprimerReservation(Reservation r) { historique.remove(r); }

    /**
     * Type du client (Standard / VIP / Entreprise) — polymorphisme.
     */
    public abstract String getType();

    /**
     * Taux de réduction appliqué au montant des réservations (en %) — polymorphisme.
     */
    public abstract double getReduction();

    public int getNbReservations() { return historique.size(); }

    @Override
    public String toString() {
        return String.format("[%s] %s %s %s | identifiant=%s | email=%s | réduction=%.0f%% | réservations=%d",
                getType(), prenom, nom, getNomComplet(), identifiant, email, getReduction(), getNbReservations());
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    /**
     * Affiche l'historique détaillé des réservations du client.
     */
    public void afficherHistorique() {
        System.out.println("=== Historique des réservations de " + getNomComplet() + " (" + identifiant + ") ===");
        if (historique.isEmpty()) {
            System.out.println("(aucune réservation)");
            return;
        }
        for (Reservation r : historique) {
            System.out.println(r);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client c = (Client) o;
        return identifiant != null && identifiant.equals(c.identifiant);
    }

    @Override
    public int hashCode() {
        return identifiant == null ? 0 : identifiant.hashCode();
    }

    @Override
    public String getId() {
        return identifiant;
    }
}
